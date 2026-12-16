package com.balaadithya123.app1.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.viewModelScope
import com.balaadithya123.app1.data.model.AuthSession
import com.balaadithya123.app1.data.model.UserProfile
import com.balaadithya123.app1.data.domain.ContactValidation
import com.balaadithya123.app1.data.domain.PassbookLogic
import com.balaadithya123.app1.data.model.RateUnit
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.data.remote.VercelApiClient
import com.balaadithya123.app1.data.model.WorkerRate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

internal suspend fun AppViewModel.ensureFreshSession(): AuthSession? {
    return supabaseRepository.ensureFreshSession(_transient.value.data.authSession)
}

fun AppViewModel.reconcileProfileNow() {
    val session = _transient.value.data.authSession
    if (session == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to sync your profile") }
        return
    }
    val workerId = _transient.value.workerStats?.workerId.orEmpty()
    val agencyId = _transient.value.agencyDashboard.agency?.id.orEmpty()
    viewModelScope.launch {
        supabaseRepository.reconcileFromSupabaseNow(session, workerId, agencyId)
        when (session.role) {
            UserRole.WORKER -> performRefreshWorkerDashboard()
            UserRole.AGENCY -> performRefreshAgencyDashboard()
            UserRole.SUPPLIER -> Unit
            UserRole.CUSTOMER -> Unit
        }
        _transient.update { it.copy(statusMessage = "Synced latest profile from Supabase") }
    }
}

fun AppViewModel.setWorkerAwayWindow(awayFrom: String?, awayUntil: String?) {
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to update availability") }
        return
    }
    if (existing.role != UserRole.WORKER) return
    val currentStats = _transient.value.workerStats
    val avail = currentStats?.availableToday ?: true
    val urgent = currentStats?.urgentToday ?: false
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        _transient.update { state ->
            state.copy(
                workerStats = state.workerStats?.copy(
                    awayFrom = awayFrom,
                    awayUntil = awayUntil
                )
            )
        }
        val (ok, msg) = VercelApiClient.updateWorkerAvailability(
            baseUrlRaw = vercelUrl,
            accessToken = session.accessToken,
            availableToday = avail,
            urgentToday = urgent,
            awayFrom = awayFrom,
            awayUntil = awayUntil
        )
        _transient.update {
            it.copy(
                statusMessage = if (ok) {
                    if (awayFrom.isNullOrBlank() && awayUntil.isNullOrBlank()) "Away window cleared"
                    else "Away window saved ($awayFrom to $awayUntil)"
                } else msg
            )
        }
        if (ok) performRefreshWorkerDashboard()
    }
}

fun AppViewModel.uploadWorkerPortfolioPhoto(context: Context, uri: Uri) {
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to add portfolio photos") }
        return
    }
    if (existing.role != UserRole.WORKER) return
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        _transient.update { it.copy(workerDashLoading = true) }
        val encoded = withContext(Dispatchers.IO) {
            encodeUriToJpegDataUri(context, uri)
        }
        if (encoded == null) {
            _transient.update {
                it.copy(
                    workerDashLoading = false,
                    statusMessage = "Could not read selected photo"
                )
            }
            return@launch
        }
        val fileName = "work-${System.currentTimeMillis()}.jpg"
        val (ok, photos) = VercelApiClient.uploadWorkerPortfolioPhoto(
            baseUrlRaw = vercelUrl,
            accessToken = session.accessToken,
            dataUri = encoded,
            fileName = fileName
        )
        _transient.update {
            it.copy(
                workerDashLoading = false,
                workerPortfolio = if (ok && photos.isNotEmpty()) photos else it.workerPortfolio,
                statusMessage = if (ok) "Portfolio photo uploaded" else "Upload failed — check connection"
            )
        }
        if (ok) performRefreshWorkerDashboard()
    }
}

fun AppViewModel.deleteWorkerPortfolioPhoto(photoId: String) {
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to manage portfolio photos") }
        return
    }
    if (existing.role != UserRole.WORKER) return
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        val ok = VercelApiClient.deleteWorkerPortfolioPhoto(vercelUrl, session.accessToken, photoId)
        if (ok) {
            _transient.update { state ->
                state.copy(
                    workerPortfolio = state.workerPortfolio.filterNot { it.id == photoId },
                    statusMessage = "Portfolio photo deleted"
                )
            }
        } else {
            _transient.update { it.copy(statusMessage = "Could not delete portfolio photo") }
        }
    }
}

fun AppViewModel.saveWorkerProfile(
    name: String,
    phone: String,
    category: String,
    locality: String,
    experience: String,
    services: String,
    about: String
) {
    if (!ContactValidation.isValidMobile(phone)) {
        _transient.update { it.copy(statusMessage = "Enter a valid 10-digit mobile number") }
        return
    }
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to save your profile") }
        return
    }
    if (existing.role != UserRole.WORKER) return
    val servicesList = services.split(",").map { it.trim() }.filter { it.isNotBlank() }
        .ifEmpty { listOf("General Service") }
    val workerId = _transient.value.workerStats?.workerId.orEmpty()
    val matchPhone = _transient.value.workerStats?.phone?.ifBlank { existing.phone } ?: existing.phone

    viewModelScope.launch {
        _transient.update { it.copy(workerDashLoading = true) }
        val outcome = supabaseRepository.saveWorkerProfileAndReconcile(
            sessionInput = existing,
            workerId = workerId,
            matchPhone = matchPhone,
            name = name,
            phone = phone,
            category = category,
            locality = locality,
            experience = experience,
            servicesList = servicesList,
            about = about
        )
        if (outcome.ok) {
            performRefreshWorkerDashboard()
        }
        _transient.update { it.copy(workerDashLoading = false, statusMessage = outcome.message) }
    }
}

fun AppViewModel.saveCustomerProfile(
    name: String,
    phone: String,
    location: String
) {
    if (!ContactValidation.isValidMobile(phone)) {
        _transient.update { it.copy(statusMessage = "Enter a valid 10-digit mobile number") }
        return
    }
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to save your profile") }
        return
    }
    viewModelScope.launch {
        val outcome = supabaseRepository.saveCustomerProfileAndReconcile(
            sessionInput = existing,
            name = name,
            phone = phone,
            location = location
        )
        val base = _transient.value.data.userProfile ?: UserProfile(userId = existing.userId)
        saveProfileLocally(
            base.copy(
                fullName = name.trim(),
                phone = phone.filter { it.isDigit() }.take(10),
                area = location.trim(),
                city = base.city.ifBlank { location.trim() }
            ),
            syncToServer = true
        )
        _transient.update { it.copy(statusMessage = outcome.message) }
    }
}

fun AppViewModel.refreshWorkerPassbook() {
    val existing = _transient.value.data.authSession ?: return
    if (existing.role != UserRole.WORKER) return
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        _transient.update { it.copy(passbookLoading = true, passbookError = null) }
        val res = VercelApiClient.fetchMyPassbook(vercelUrl, session.accessToken)
        _transient.update {
            it.copy(
                passbookLoading = false,
                passbookJobs = if (res.ok) res.jobs else it.passbookJobs,
                passbookRates = if (res.ok) res.rates else it.passbookRates,
                passbookError = res.errorMessage
            )
        }
    }
}

fun AppViewModel.createWorkerPassbookJob(
    serviceLabel: String,
    description: String,
    jobDate: String,
    agreedRate: Int,
    rateUnit: RateUnit,
    advance: Int
): String? {
    val err = PassbookLogic.validateJobSlip(
        serviceLabel = serviceLabel,
        description = description,
        jobDateStr = jobDate,
        agreedRate = agreedRate,
        advance = advance
    )
    if (err != null) return err

    if (_transient.value.data.authSession == null) return "Not signed in"
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        _transient.update { it.copy(passbookLoading = true) }
        val (ok, msg) = VercelApiClient.createPassbookJob(
            baseUrlRaw = vercelUrl,
            accessToken = session.accessToken,
            serviceLabel = serviceLabel,
            description = description,
            jobDate = jobDate,
            agreedRate = agreedRate,
            rateUnit = rateUnit,
            advance = advance
        )
        _transient.update { it.copy(passbookLoading = false, statusMessage = msg) }
        if (ok) refreshWorkerPassbook()
    }
    return null
}

fun AppViewModel.cancelWorkerPassbookJob(jobId: String) {
    if (_transient.value.data.authSession == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to manage job slips") }
        return
    }
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        val ok = VercelApiClient.cancelPassbookJob(vercelUrl, session.accessToken, jobId)
        if (ok) {
            _transient.update { it.copy(statusMessage = "Job slip cancelled") }
            refreshWorkerPassbook()
        } else {
            _transient.update { it.copy(statusMessage = "Could not cancel job slip") }
        }
    }
}

fun AppViewModel.saveWorkerPassbookRates(rates: List<WorkerRate>) {
    if (_transient.value.data.authSession == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to save rates") }
        return
    }
    viewModelScope.launch {
        val session = ensureFreshSession() ?: return@launch
        _transient.update { it.copy(passbookLoading = true) }
        val (ok, msg) = VercelApiClient.savePassbookRates(vercelUrl, session.accessToken, rates)
        _transient.update { it.copy(passbookLoading = false, statusMessage = msg) }
        if (ok) refreshWorkerPassbook()
    }
}

fun AppViewModel.saveAgencyProfile(
    name: String,
    contactPerson: String,
    phone: String,
    email: String,
    categories: List<String>,
    serviceLocations: List<String>,
    teamSizeBand: String,
    regNumber: String,
    description: String
) {
    if (!ContactValidation.isValidMobile(phone)) {
        _transient.update { it.copy(statusMessage = "Enter a valid 10-digit mobile number") }
        return
    }
    val existing = _transient.value.data.authSession
    if (existing == null) {
        _transient.update { it.copy(statusMessage = "Please sign in to save your agency profile") }
        return
    }
    if (existing.role != UserRole.AGENCY) return
    val currentAgencyId = _transient.value.agencyDashboard.agency?.id.orEmpty()

    viewModelScope.launch {
        _transient.update { it.copy(agencyDashLoading = true) }
        val outcome = supabaseRepository.saveAgencyProfileAndReconcile(
            sessionInput = existing,
            agencyId = currentAgencyId,
            name = name,
            contactPerson = contactPerson,
            phone = phone,
            email = email,
            categories = categories,
            serviceLocations = serviceLocations,
            teamSizeBand = teamSizeBand,
            regNumber = regNumber,
            description = description
        )
        if (outcome.ok) {
            performRefreshAgencyDashboard()
        }
        _transient.update { it.copy(agencyDashLoading = false, statusMessage = outcome.message) }
    }
}

private fun encodeUriToJpegDataUri(context: Context, uri: Uri): String? = runCatching {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val maxDim = 1080
    var sample = 1
    while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
        ?: return@runCatching null
    val out = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 78, out)
    bitmap.recycle()
    val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    "data:image/jpeg;base64,$b64"
}.getOrNull()
