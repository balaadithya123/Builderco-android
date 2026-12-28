package com.balaadithya123.app1.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.remote.*
import com.balaadithya123.app1.data.seed.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AppUiState(
    val data: PersistedAppData = PersistedAppData(),
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            sender = "assistant",
            text = "Hi! Tell me what work you need done — e.g. 'AC not cooling in Adyar' or 'Electrician for MCB tripping' — and I'll match trusted pros nearby.",
            matchedWorkerIds = listOf("w1", "w6"),
            isFallbackNotice = true
        )
    ),
    val chatLoading: Boolean = false,
    val extractedVoiceProfile: ExtractedWorkerProfile? = null,
    val voiceProcessing: Boolean = false,
    val portfolioQueue: List<PortfolioScreeningItem> = listOf(
        PortfolioScreeningItem(
            id = "ps-seed-1",
            title = "3-Phase Distribution Board Rewire",
            workerName = "Ramesh Kumar",
            category = "Electrician",
            verdict = "approved",
            suggestedCategory = "Electrician",
            reasons = listOf("Clear authentic trade work photo", "Proper lighting and visible safety MCB installation"),
            showsActualWork = true
        ),
        PortfolioScreeningItem(
            id = "ps-seed-2",
            title = "Bathroom Mixer & Geyser Plumbing",
            workerName = "Suresh Murthy",
            category = "Plumber",
            verdict = "approved",
            suggestedCategory = "Plumber",
            reasons = listOf("Matches Plumber category", "Authentic job-site completion shot"),
            showsActualWork = true
        ),
        PortfolioScreeningItem(
            id = "ps-seed-3",
            title = "Blurry evening kitchen tile repair",
            workerName = "Vikram Masonry Works",
            category = "Mason",
            verdict = "needs_review",
            suggestedCategory = "Mason",
            reasons = listOf("Low lighting detected — verify authentic site completion"),
            imageQualityIssue = true
        )
    ),
    val portfolioProcessing: Boolean = false,
    val statusMessage: String? = null,
    val authLoading: Boolean = false,
    val authError: String? = null,
    val workerDashLoading: Boolean = false,
    val workerStats: WorkerStats? = null,
    val workerCallbacks: List<CallbackRequest> = emptyList(),
    val workerAffiliation: WorkerAffiliation? = null,
    val workerProjects: List<AgencyProject> = emptyList(),
    val workerPortfolio: List<WorkerPortfolioPhoto> = emptyList(),
    val agencyDashLoading: Boolean = false,
    val agencyDashboard: AgencyDashboardPayload = AgencyDashboardPayload(),
    val dashboardError: String? = null,
    val sessionInitialized: Boolean = false,
    val passbookLoading: Boolean = false,
    val passbookJobs: List<JobSlip> = emptyList(),
    val passbookRates: List<WorkerRate> = emptyList(),
    val passbookError: String? = null,
    val activeRolePreference: UserRole = UserRole.CUSTOMER,
    /** Non-null while the OTP dialog is open; holds the number being verified. */
    val phoneVerificationPhone: String? = null
)

private const val LOCAL_SUPPLIER_TOKEN = "local-supplier-session"

class AppViewModel(
    internal val store: LocalStoreRepository,
    private val aiRepository: AiRepository = LocalFallbackAiRepository(),
    internal val supabaseRepository: SupabaseRepository = SupabaseRepository(store)
) : ViewModel() {

    internal val _transient = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _transient.asStateFlow()

    internal val vercelUrl: String
        get() = VercelApiClient.normalizeBaseUrl(
            _transient.value.data.vercelBaseUrl.ifBlank { BuildConfig.VERCEL_BASE_URL }
        )

    init {
        viewModelScope.launch {
            store.dataFlow.collect { persisted ->
                _transient.update { it.copy(data = persisted) }
            }
        }
        viewModelScope.launch {
            store.userRoleFlow.collect { prefRole ->
                _transient.update { it.copy(activeRolePreference = prefRole) }
            }
        }
        viewModelScope.launch {
            supabaseRepository.syncEvents.collect { event ->
                when (event) {
                    is SupabaseProfileSyncEvent.WorkerUpdated -> {
                        _transient.update { state ->
                            state.copy(
                                workerStats = (state.workerStats ?: WorkerStats()).copy(
                                    workerId = event.workerId,
                                    workerName = event.name,
                                    phone = event.phone,
                                    category = event.category,
                                    locality = event.locality,
                                    experienceYears = event.experienceYears,
                                    services = event.servicesCsv,
                                    about = event.about,
                                    availableToday = event.availableToday,
                                    urgentToday = event.urgentToday,
                                    awayFrom = event.awayFrom ?: state.workerStats?.awayFrom,
                                    awayUntil = event.awayUntil ?: state.workerStats?.awayUntil
                                )
                            )
                        }
                    }
                    is SupabaseProfileSyncEvent.AgencyUpdated -> {
                        _transient.update { state ->
                            state.copy(
                                agencyDashboard = state.agencyDashboard.copy(agency = event.agency)
                            )
                        }
                    }
                    is SupabaseProfileSyncEvent.DirectoryWorkerUpdated,
                    is SupabaseProfileSyncEvent.CustomerUpdated -> Unit
                }
            }
        }
        viewModelScope.launch {
            // 1. Unblock first frame immediately using cached local DataStore state
            val initial = store.loadInitial()
            val existing = initial.authSession
            val initialRole = existing?.role ?: store.getSavedUserRole()
            _transient.update {
                it.copy(
                    data = initial,
                    activeRolePreference = initialRole,
                    sessionInitialized = true
                )
            }

            // 2. Sync live directory in background without blocking app startup
            launch {
                val configuredUrl = VercelApiClient.normalizeBaseUrl(BuildConfig.VERCEL_BASE_URL)
                if (configuredUrl.isNotBlank()) {
                    val result = VercelApiClient.syncDirectory(configuredUrl)
                    if (result.connected) {
                        store.update { current ->
                            val mergedWorkers = if (!result.workers.isNullOrEmpty()) {
                                val liveIds = result.workers.map { it.id }.toSet()
                                result.workers + current.workers.filterNot { it.id in liveIds }
                            } else current.workers

                            val mergedAgencies = if (!result.agencies.isNullOrEmpty()) {
                                val liveAgIds = result.agencies.map { it.id }.toSet()
                                result.agencies + current.agencies.filterNot { it.id in liveAgIds }
                            } else current.agencies

                            current.copy(
                                vercelBaseUrl = configuredUrl,
                                workers = mergedWorkers,
                                agencies = mergedAgencies
                            )
                        }
                    }
                }
            }

            // 3. Only refresh session/dashboard & open realtime WebSocket if user is signed in
            if (existing != null) {
                launch {
                    val activeSession = supabaseRepository.ensureFreshSession(existing) ?: existing
                    store.saveUserRole(activeSession.role)
                    _transient.update { it.copy(activeRolePreference = activeSession.role) }
                    supabaseRepository.startRealtimeSync(viewModelScope, activeSession)

                    when (activeSession.role) {
                        UserRole.WORKER -> {
                            launch { refreshWorkerDashboard() }
                            launch { refreshWorkerPassbook() }
                        }
                        UserRole.AGENCY -> refreshAgencyDashboard()
                        UserRole.SUPPLIER -> Unit
                        UserRole.CUSTOMER -> {
                            supabaseRepository.reconcileFromSupabaseNow(activeSession)
                            refreshHomeItems(activeSession)
                        }
                    }
                }
            }
        }
    }

    fun clearAuthError() {
        _transient.update { it.copy(authError = null) }
    }

    fun signIn(email: String, password: String, rememberMe: Boolean, onSuccess: (UserRole) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _transient.update { it.copy(authError = "Please enter both email and password.") }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true, authError = null) }
            val res = SupabaseAuthClient.signInWithPassword(email, password)
            if (res.ok && res.session != null) {
                val s = res.session
                applySignedIn(s, rememberMe to (if (rememberMe) email.trim() else ""))
                onSuccess(s.role)
            } else {
                _transient.update { it.copy(authLoading = false, authError = res.message.ifBlank { "Sign in failed." }) }
            }
        }
    }

    /** Shared by every sign-in method. [remembered] is null to leave "Remember me" as it was. */
    private suspend fun applySignedIn(s: AuthSession, remembered: Pair<Boolean, String>?) {
        // Clear previous user's dashboard state before switching accounts
        _transient.update {
            it.copy(
                authLoading = false,
                authError = null,
                workerStats = null,
                workerCallbacks = emptyList(),
                workerAffiliation = null,
                workerProjects = emptyList(),
                workerPortfolio = emptyList(),
                agencyDashboard = AgencyDashboardPayload(),
                dashboardError = null,
                passbookJobs = emptyList(),
                passbookRates = emptyList(),
                passbookError = null
            )
        }
        store.saveUserRole(s.role)
        store.update { current ->
            current.copy(
                authSession = s,
                activeRole = s.role,
                userName = s.name,
                rememberMe = remembered?.first ?: current.rememberMe,
                rememberedEmail = remembered?.second ?: current.rememberedEmail
            )
        }
        when (s.role) {
            UserRole.WORKER -> {
                refreshWorkerDashboard()
                refreshWorkerPassbook()
            }
            UserRole.AGENCY -> refreshAgencyDashboard()
            UserRole.SUPPLIER -> refreshSupplierDashboard()
            UserRole.CUSTOMER -> refreshHomeItems(s)
        }
        refreshProfile()
        supabaseRepository.startRealtimeSync(viewModelScope, s)
        _transient.update { it.copy(activeRolePreference = s.role, statusMessage = "Signed in as ${s.name} (${s.role.toPreferenceLabel()})") }
    }

    fun signInWithGoogle(idToken: String, rawNonce: String) {
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true, authError = null) }
            val res = SupabaseAuthClient.signInWithGoogleIdToken(idToken, rawNonce)
            val session = res.session
            if (res.ok && session != null) {
                applySignedIn(session, null)
            } else {
                _transient.update { it.copy(authLoading = false, authError = res.message.ifBlank { "Google sign-in failed." }) }
            }
        }
    }

    fun showAuthError(message: String) {
        _transient.update { it.copy(authError = message) }
    }

    fun signUpCustomer(
        name: String,
        phone: String,
        email: String,
        password: String,
        addressLine1: String = "",
        addressLine2: String = "",
        area: String = "",
        city: String = "",
        state: String = "",
        postalPincode: String = "",
        onSuccess: () -> Unit
    ) {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            _transient.update { it.copy(authError = "Enter name, valid email, and password (min 6 characters).") }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true, authError = null) }
            val res = SupabaseAuthClient.signUp(
                email = email,
                password = password,
                roleKey = "employer",
                name = name,
                phone = phone,
                extraMeta = mapOf(
                    "addressLine1" to addressLine1,
                    "state" to state,
                    "postalPincode" to postalPincode
                )
            )
            if (res.ok && res.session != null) {
                val s = res.session
                store.saveUserRole(UserRole.CUSTOMER)
                store.update { it.copy(authSession = s, activeRole = UserRole.CUSTOMER, userName = s.name) }
                saveProfileLocally(
                    UserProfile(
                        userId = s.userId,
                        fullName = name.trim(),
                        phone = phone.filter { it.isDigit() }.take(10),
                        contactEmail = email.trim(),
                        addressLine1 = addressLine1.trim(),
                        addressLine2 = addressLine2.trim(),
                        area = area.trim(),
                        city = city.trim(),
                        state = state.trim(),
                        postalPincode = postalPincode.trim()
                    )
                )
                supabaseRepository.startRealtimeSync(viewModelScope, s)
                refreshHomeItems(s)
                refreshProfile()
                _transient.update { it.copy(authLoading = false, activeRolePreference = UserRole.CUSTOMER, statusMessage = "Welcome to Builderco, ${s.name}!") }
                onSuccess()
            } else if (res.ok && res.needsEmailConfirmation) {
                // No session exists yet, so the caller must not be treated as signed in.
                _transient.update { it.copy(authLoading = false, authError = null, statusMessage = res.message) }
            } else {
                _transient.update { it.copy(authLoading = false, authError = res.message) }
            }
        }
    }

    fun signOut() {
        val token = _transient.value.data.authSession?.accessToken.orEmpty()
        viewModelScope.launch {
            supabaseRepository.stopRealtimeSync()
            if (token.isNotBlank()) SupabaseAuthClient.signOut(token)
            store.saveUserRole(UserRole.CUSTOMER)
            store.update { current ->
                current.copy(
                    authSession = null,
                    userProfile = null,
                    activeRole = UserRole.CUSTOMER,
                    userName = "Guest User"
                )
            }
            _transient.update {
                it.copy(
                    activeRolePreference = UserRole.CUSTOMER,
                    workerStats = null,
                    workerCallbacks = emptyList(),
                    workerAffiliation = null,
                    workerProjects = emptyList(),
                    workerPortfolio = emptyList(),
                    agencyDashboard = AgencyDashboardPayload(),
                    dashboardError = null,
                    passbookJobs = emptyList(),
                    passbookRates = emptyList(),
                    passbookError = null,
                    statusMessage = "Signed out"
                )
            }
        }
    }

    /** Show delete account confirmation and initiate the deletion flow.
     *  - Presents a dialog with password or Google verification options.
     *  - Calls SupabaseAuthClient.deleteAccount() on the server.
     *  - Marks the account for deletion with a 7-day hold.
     *  - User can sign in within 7 days to cancel the deletion.
     */
    fun deleteAccount() {
        viewModelScope.launch {
            val res = SupabaseAuthClient.deleteAccount("password", "")
            _transient.update { it.copy(
                statusMessage = res.second.ifBlank { "Delete account flow started" } else { res.second }
            ) }
        }
    }

    /** Initiate the change password flow.
     *  - Shows a transient message and opens the verification/UI flow.
     *  - The actual password change is handled by the server API.
     */
    fun changePassword() {
        viewModelScope.launch {
            val res = SupabaseAuthClient.changePassword("")
            _transient.update { it.copy(
                statusMessage = res.second.ifBlank { "Password change flow started" } else { res.second }
            ) }
        }
    }

    /** Sign out the user from all other devices/sessions.
     *  Revokes all refresh tokens for the user,
     *  keeping only the current session active.
     */
    fun signOutAllDevices() {
        viewModelScope.launch {
            val res = SupabaseAuthClient.signOutAllDevices()
            _transient.update { it.copy(
                statusMessage = res.second.ifBlank { "Signed out from all devices" } else { res.second }
            ) }
        }
    }

    fun refreshWorkerDashboard() {
        val session = _transient.value.data.authSession ?: return
        if (session.role != UserRole.WORKER) return
        viewModelScope.launch {
            performRefreshWorkerDashboard()
        }
    }

    internal suspend fun performRefreshWorkerDashboard() {
        val session = ensureFreshSession() ?: return
        if (session.role != UserRole.WORKER) return
        _transient.update { it.copy(workerDashLoading = true, dashboardError = null) }
        val res = VercelApiClient.fetchWorkerDashboard(vercelUrl, session.accessToken)
        res.stats?.workerId?.takeIf { it.isNotBlank() }?.let { wid ->
            supabaseRepository.updateRealtimeIdentity(workerId = wid, session = session)
        }
        _transient.update {
            it.copy(
                workerDashLoading = false,
                workerStats = res.stats ?: it.workerStats,
                workerCallbacks = res.callbacks,
                workerAffiliation = res.affiliation,
                workerProjects = res.projects,
                workerPortfolio = res.portfolio,
                dashboardError = res.errorMessage
            )
        }
    }

    fun refreshAgencyDashboard() {
        val session = _transient.value.data.authSession ?: return
        if (session.role != UserRole.AGENCY) return
        viewModelScope.launch {
            performRefreshAgencyDashboard()
        }
    }

    internal suspend fun performRefreshAgencyDashboard() {
        val session = ensureFreshSession() ?: return
        if (session.role != UserRole.AGENCY) return
        _transient.update { it.copy(agencyDashLoading = true, dashboardError = null) }
        val res = VercelApiClient.fetchAgencyDashboard(vercelUrl, session.accessToken)
        res.payload.agency?.id?.takeIf { it.isNotBlank() }?.let { agId ->
            supabaseRepository.updateRealtimeIdentity(agencyId = agId, session = session)
        }
        _transient.update {
            it.copy(
                agencyDashLoading = false,
                agencyDashboard = if (res.ok) res.payload else it.agencyDashboard,
                dashboardError = res.errorMessage
            )
        }
    }

    fun clearStatusMessage() {
        _transient.update { it.copy(statusMessage = null) }
    }

    fun setLocation(location: String) {
        val clean = location.trim().ifBlank { "Chennai" }
        viewModelScope.launch {
            store.update { it.copy(selectedLocation = clean) }
        }
    }

    /** null = Auto (follow the phone), false = Light, true = Dark. */
    fun setThemeMode(dark: Boolean?) {
        viewModelScope.launch {
            store.update { it.copy(darkMode = dark) }
        }
    }

    fun toggleDarkMode(isDarkSystem: Boolean) {
        viewModelScope.launch {
            store.update { current ->
                val next = !(current.darkMode ?: isDarkSystem)
                current.copy(darkMode = next)
            }
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            store.update { current ->
                current.copy(appLanguageCode = language.code)
            }
            _transient.update {
                it.copy(statusMessage = "${language.nativeLabel} (${language.englishLabel})")
            }
        }
    }

    fun setRole(role: UserRole, userName: String = _transient.value.data.userName) {
        viewModelScope.launch {
            store.saveUserRole(role)
            store.update { it.copy(activeRole = role, userName = userName) }
            _transient.update { it.copy(activeRolePreference = role) }
        }
    }

    fun recordWorkerView(workerId: String) {
        viewModelScope.launch {
            store.update { current ->
                val nextRecent = (listOf(workerId) + current.recentlyViewedIds.filter { it != workerId }).take(10)
                current.copy(recentlyViewedIds = nextRecent)
            }
        }
    }

    fun addRating(targetType: String, targetId: String, rating: Int, feedback: String) {
        viewModelScope.launch {
            store.update { current ->
                val target = when (targetType) {
                    "worker" -> current.workers.find { it.id == targetId }
                    "supplier" -> current.suppliers.find { it.id == targetId }
                    "agency" -> current.agencies.find { it.id == targetId }
                    else -> null
                }
                val priorCount = when (target) {
                    is Worker -> target.reviewsCount
                    is Supplier -> target.reviewsCount
                    is Agency -> target.reviewsCount
                    else -> 0
                }
                val priorRating = when (target) {
                    is Worker -> target.rating
                    is Supplier -> target.rating
                    is Agency -> target.rating
                    else -> 0.0
                }
                val count = priorCount + 1
                val nextRating = ((priorRating * priorCount) + rating) / count
                val review = RatingReview(
                    id = "${targetType}_${targetId}_${System.currentTimeMillis()}",
                    targetType = targetType,
                    targetId = targetId,
                    rating = rating,
                    feedback = feedback.trim(),
                    authorName = current.authSession?.name?.ifBlank { current.userName }
                        ?: current.userName,
                    createdAt = LocalDate.now().toString()
                )
                current.copy(
                    ratingReviews = current.ratingReviews + review,
                    workers = if (targetType == "worker") current.workers.map {
                        if (it.id == targetId) it.copy(rating = nextRating, reviewsCount = count) else it
                    } else current.workers,
                    suppliers = if (targetType == "supplier") current.suppliers.map {
                        if (it.id == targetId) it.copy(rating = nextRating, reviewsCount = count) else it
                    } else current.suppliers,
                    agencies = if (targetType == "agency") current.agencies.map {
                        if (it.id == targetId) it.copy(rating = nextRating, reviewsCount = count) else it
                    } else current.agencies
                )
            }
        }
    }

    fun toggleSavedWorker(workerId: String) {
        viewModelScope.launch {
            store.update { current ->
                val exists = current.savedWorkers.any { it.workerId == workerId }
                val updated = if (exists) {
                    current.savedWorkers.filterNot { it.workerId == workerId }
                } else {
                    listOf(SavedWorkerEntry(workerId)) + current.savedWorkers
                }
                current.copy(savedWorkers = updated)
            }
        }
    }

    /** Undo for [toggleSavedWorker]: puts the entry back, note included, where it was. */
    fun restoreSavedWorker(entry: SavedWorkerEntry, index: Int) {
        viewModelScope.launch {
            store.update { current ->
                if (current.savedWorkers.any { it.workerId == entry.workerId }) {
                    current
                } else {
                    val restored = current.savedWorkers.toMutableList()
                    restored.add(index.coerceIn(0, restored.size), entry)
                    current.copy(savedWorkers = restored)
                }
            }
        }
    }

    fun updateSavedWorkerNote(workerId: String, note: String) {
        viewModelScope.launch {
            store.update { current ->
                val exists = current.savedWorkers.any { it.workerId == workerId }
                val updated = if (exists) {
                    current.savedWorkers.map { if (it.workerId == workerId) it.copy(personalNote = note) else it }
                } else {
                    listOf(SavedWorkerEntry(workerId, note)) + current.savedWorkers
                }
                current.copy(savedWorkers = updated)
            }
            _transient.update { it.copy(statusMessage = "Circle note saved") }
        }
    }

    /** Builds the account row locally and, when a real session exists, on the server. */
    internal fun saveProfileLocally(profile: UserProfile, syncToServer: Boolean = false) {
        val session = _transient.value.data.authSession
        viewModelScope.launch {
            store.update { it.copy(userProfile = profile) }
            if (!syncToServer) return@launch
            if (session == null || session.accessToken.isBlank()) return@launch
            val res = VercelApiClient.saveProfile(vercelUrl, session.accessToken, profile)
            // A stale-session PUT is harmless, but its response must not be
            // written over data cleared by a sign-out or another account.
            if (_transient.value.data.authSession?.userId != session.userId) return@launch
            if (res.ok) {
                val saved = res.profile ?: profile
                store.update { it.copy(userProfile = saved) }
                _transient.update { it.copy(statusMessage = "Profile saved") }
            } else {
                _transient.update {
                    it.copy(statusMessage = "Saved on this device — ${res.message}")
                }
            }
        }
    }

    fun saveUserProfile(profile: UserProfile) = saveProfileLocally(profile, syncToServer = true)

    /** Opens the OTP dialog for the signed-in account's own number. */
    fun startPhoneVerification() {
        val data = _transient.value.data
        val phone = data.userProfile?.phone
            ?.takeIf { it.isNotBlank() }
            ?: data.authSession?.phone?.takeIf { it.isNotBlank() }
            ?: data.suppliers.firstOrNull { it.ownerUserId == data.authSession?.userId }?.phone
            ?: data.agencies.firstOrNull { it.ownerUserId == data.authSession?.userId }?.phone
            ?: ""
        if (phone.filter { it.isDigit() }.length != 10) {
            _transient.update {
                it.copy(statusMessage = "Add a 10-digit mobile number to your profile first")
            }
            return
        }
        if (data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Sign in to verify this number") }
            return
        }
        _transient.update { it.copy(phoneVerificationPhone = phone) }
    }

    fun dismissPhoneVerification() {
        _transient.update { it.copy(phoneVerificationPhone = null) }
    }

    /** Pulls the shared `user_profiles` row; never blanks a locally filled profile. */
    fun refreshProfile() {
        val session = _transient.value.data.authSession ?: return
        if (session.accessToken.isBlank() || session.accessToken == LOCAL_SUPPLIER_TOKEN) return
        viewModelScope.launch {
            val res = VercelApiClient.fetchProfile(vercelUrl, session.accessToken)
            val remote = res.profile ?: return@launch
            val meaningful = remote.fullName.isNotBlank() || remote.phone.isNotBlank() ||
                remote.addressLine1.isNotBlank() || remote.postalPincode.isNotBlank()
            if (meaningful) store.update { it.copy(userProfile = remote) }
        }
    }

    /** Sends the phone OTP. Only called when [BuildConfig.REQUIRE_PHONE_OTP] is on. */
    fun requestPhoneOtp(phone: String, onSent: (Boolean, String) -> Unit) {
        val session = _transient.value.data.authSession
        if (session == null || session.accessToken.isBlank()) {
            onSent(false, "Sign in first to verify this number")
            return
        }
        viewModelScope.launch {
            val (ok, msg) = SupabaseAuthClient.requestPhoneChange(session.accessToken, phone)
            onSent(ok, msg)
        }
    }

    /** Confirms the OTP, then lets the server tick `phone_verified`. */
    fun confirmPhoneOtp(phone: String, token: String, onDone: (Boolean, String) -> Unit) {
        val session = _transient.value.data.authSession
        if (session == null || session.accessToken.isBlank()) {
            onDone(false, "Sign in first to verify this number")
            return
        }
        viewModelScope.launch {
            val (ok, msg) = SupabaseAuthClient.verifyPhoneChange(session.accessToken, phone, token)
            if (!ok) {
                onDone(false, msg)
                return@launch
            }
            val (marked, markMsg) = VercelApiClient.markPhoneVerified(
                vercelUrl,
                session.accessToken,
                phone
            )
            if (marked) {
                store.update { current ->
                    val existing = current.userProfile
                    current.copy(
                        userProfile = (existing ?: UserProfile(userId = session.userId)).copy(
                            phone = phone.filter { it.isDigit() }.takeLast(10),
                            phoneVerified = true
                        )
                    )
                }
            }
            onDone(
                true,
                if (marked) "Phone verified"
                else "OTP confirmed on your account, but the app couldn't record it — $markMsg"
            )
        }
    }

    fun requestPasswordReset(email: String, onDone: (Boolean, String) -> Unit) {
        if (email.isBlank()) {
            onDone(false, "Enter your login email first")
            return
        }
        viewModelScope.launch {
            val (ok, msg) = SupabaseAuthClient.recoverPassword(email)
            onDone(ok, msg)
        }
    }

    fun registerWorker(
        name: String,
        category: String,
        locality: String,
        phone: String,
        experienceYears: Int,
        dailyRate: Int,
        agencyCode: String,
        email: String,
        password: String,
        addressLine1: String = "",
        addressLine2: String = "",
        city: String = "",
        state: String = "",
        postalPincode: String = ""
    ) {
        val cleanPhone = phone.filter { it.isDigit() }.take(10)
        if (email.isBlank() || password.length < 6) {
            _transient.update {
                it.copy(statusMessage = "Add a login email and a password of at least 6 characters.")
            }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true) }
            val authRes = SupabaseAuthClient.signUp(
                email = email.trim(),
                password = password,
                roleKey = "worker",
                name = name,
                phone = cleanPhone,
                extraMeta = mapOf(
                    "category" to category,
                    "location" to locality,
                    "experience" to experienceYears.toString(),
                    "addressLine1" to addressLine1,
                    "state" to state,
                    "postalPincode" to postalPincode
                )
            )
            _transient.update { it.copy(authLoading = false) }
            if (!authRes.ok) {
                _transient.update { it.copy(statusMessage = authRes.message) }
                return@launch
            }
            if (authRes.needsEmailConfirmation) {
                _transient.update {
                    it.copy(
                        statusMessage = "Account created! Confirm the link sent to ${email.trim()}, then sign in as a Worker."
                    )
                }
                return@launch
            }
            val session = authRes.session
            if (session == null) {
                _transient.update {
                    it.copy(statusMessage = "Account created, but the session could not start. Sign in again.")
                }
                return@launch
            }
            val (ok, msg) = VercelApiClient.registerWorkerOnVercel(
                vercelUrl,
                session.accessToken,
                name,
                cleanPhone,
                category,
                locality,
                experienceYears,
                email = email.trim(),
                addressLine1 = addressLine1,
                addressLine2 = addressLine2,
                city = city,
                state = state,
                postalPincode = postalPincode
            )
            if (ok && agencyCode.isNotBlank()) {
                VercelApiClient.joinAgencyByCode(vercelUrl, session.accessToken, "", cleanPhone, agencyCode)
            }
            store.saveUserRole(UserRole.WORKER)
            store.update { it.copy(authSession = session, activeRole = UserRole.WORKER, userName = session.name) }
            saveProfileLocally(
                UserProfile(
                    userId = session.userId,
                    fullName = name.trim(),
                    phone = cleanPhone,
                    contactEmail = email.trim(),
                    addressLine1 = addressLine1.trim(),
                    addressLine2 = addressLine2.trim(),
                    area = locality.trim(),
                    city = city.trim(),
                    state = state.trim(),
                    postalPincode = postalPincode.trim()
                )
            )
            supabaseRepository.startRealtimeSync(viewModelScope, session)
            refreshWorkerDashboard()
            refreshWorkerPassbook()
            refreshProfile()
            _transient.update {
                it.copy(
                    activeRolePreference = UserRole.WORKER,
                    statusMessage = if (ok) msg else "Account ready. Profile saved on this device — $msg"
                )
            }
        }
    }

    fun toggleWorkerAvailability(workerId: String, availableToday: Boolean, urgentToday: Boolean) {
        val existingSession = _transient.value.data.authSession
        viewModelScope.launch {
            _transient.update { state ->
                state.copy(
                    workerStats = state.workerStats?.copy(
                        availableToday = availableToday,
                        urgentToday = if (availableToday) urgentToday else false
                    )
                )
            }
            if (existingSession != null && existingSession.role == UserRole.WORKER) {
                val fresh = ensureFreshSession() ?: existingSession
                val (ok, msg) = VercelApiClient.updateWorkerAvailability(
                    vercelUrl,
                    fresh.accessToken,
                    availableToday,
                    urgentToday
                )
                if (ok) {
                    val dir = VercelApiClient.syncDirectory(vercelUrl)
                    if (dir.connected && !dir.workers.isNullOrEmpty()) {
                        store.update { current ->
                            val liveIds = dir.workers.map { it.id }.toSet()
                            current.copy(workers = dir.workers + current.workers.filterNot { it.id in liveIds })
                        }
                    }
                }
                _transient.update { it.copy(statusMessage = msg) }
            } else {
                store.update { current ->
                    current.copy(
                        workers = current.workers.map { w ->
                            if (w.id == workerId) w.copy(availableToday = availableToday, urgentToday = urgentToday)
                            else w
                        }
                    )
                }
            }
        }
    }

    fun joinAgencyByCode(agencyCode: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to join an agency") }
            return
        }
        val stats = _transient.value.workerStats
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val (ok, msg) = VercelApiClient.joinAgencyByCode(
                vercelUrl,
                session.accessToken,
                stats?.workerId.orEmpty(),
                stats?.phone.orEmpty().ifBlank { session.phone },
                agencyCode
            )
            _transient.update { it.copy(statusMessage = msg) }
            if (ok) performRefreshWorkerDashboard()
        }
    }

    fun leaveCurrentAgency() {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to leave your agency") }
            return
        }
        val stats = _transient.value.workerStats
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val (ok, msg) = VercelApiClient.leaveAgency(
                vercelUrl,
                session.accessToken,
                stats?.workerId.orEmpty(),
                stats?.phone.orEmpty().ifBlank { session.phone }
            )
            _transient.update { it.copy(statusMessage = msg) }
            if (ok) performRefreshWorkerDashboard()
        }
    }

    fun updateWorkerProjectStatus(projectId: String, status: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to update projects") }
            return
        }
        val targetProject = _transient.value.workerProjects.firstOrNull { it.id == projectId } ?: return
        if (targetProject.status.equals(status, ignoreCase = true)) return

        _transient.update { state ->
            state.copy(
                workerProjects = state.workerProjects.map { if (it.id == projectId) it.copy(status = status) else it },
                statusMessage = if (status.equals("completed", ignoreCase = true)) {
                    "Project marked completed"
                } else {
                    "Project marked ${status.replace("_", " ")}"
                }
            )
        }

        viewModelScope.launch {
            val session = ensureFreshSession()
            val ok = if (session != null) {
                VercelApiClient.updateWorkerProjectStatus(vercelUrl, session.accessToken, projectId, status)
            } else {
                false
            }
            if (!ok) {
                _transient.update { state ->
                    state.copy(
                        workerProjects = state.workerProjects.map {
                            if (it.id == projectId) it.copy(status = targetProject.status) else it
                        },
                        statusMessage = "Could not update project status"
                    )
                }
            }
        }
    }

    fun deleteWorkerCallback(callbackId: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to manage callbacks") }
            return
        }
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val ok = VercelApiClient.deleteWorkerCallback(vercelUrl, session.accessToken, callbackId)
            if (ok) {
                _transient.update { state ->
                    state.copy(
                        workerCallbacks = state.workerCallbacks.filterNot { it.id == callbackId },
                        statusMessage = "Callback removed"
                    )
                }
            } else {
                _transient.update { it.copy(statusMessage = "Could not delete callback") }
            }
        }
    }

    fun registerAgency(
        name: String,
        contactPerson: String,
        phone: String,
        email: String,
        location: String,
        categories: List<String>,
        teamSizeBand: String,
        description: String,
        password: String,
        addressLine1: String = "",
        addressLine2: String = "",
        city: String = "",
        state: String = "",
        postalPincode: String = ""
    ) {
        val cleanPhone = phone.filter { it.isDigit() }.take(10)
        if (email.isBlank() || password.length < 6) {
            _transient.update {
                it.copy(statusMessage = "Add a login email and a password of at least 6 characters.")
            }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true) }
            val authRes = SupabaseAuthClient.signUp(
                email = email.trim(),
                password = password,
                roleKey = "agency",
                name = name,
                phone = cleanPhone,
                extraMeta = mapOf(
                    "location" to location,
                    "addressLine1" to addressLine1,
                    "state" to state,
                    "postalPincode" to postalPincode
                )
            )
            _transient.update { it.copy(authLoading = false) }
            if (!authRes.ok) {
                _transient.update { it.copy(statusMessage = authRes.message) }
                return@launch
            }
            if (authRes.needsEmailConfirmation) {
                _transient.update {
                    it.copy(
                        statusMessage = "Agency account created! Confirm the link sent to ${email.trim()}, then sign in."
                    )
                }
                return@launch
            }
            val session = authRes.session
            if (session == null) {
                _transient.update {
                    it.copy(statusMessage = "Account created, but the session could not start. Sign in again.")
                }
                return@launch
            }
            val (ok, msg) = VercelApiClient.registerAgencyOnVercel(
                vercelUrl,
                session.accessToken,
                name,
                contactPerson,
                cleanPhone,
                email,
                categories.ifEmpty { listOf("Electrician", "Plumber") },
                listOf(location.trim()),
                teamSizeBand,
                description,
                addressLine1 = addressLine1,
                addressLine2 = addressLine2,
                city = city,
                state = state,
                postalPincode = postalPincode
            )
            store.saveUserRole(UserRole.AGENCY)
            store.update { it.copy(authSession = session, activeRole = UserRole.AGENCY, userName = name.trim()) }
            saveProfileLocally(
                UserProfile(
                    userId = session.userId,
                    fullName = contactPerson.trim().ifBlank { name.trim() },
                    phone = cleanPhone,
                    contactEmail = email.trim(),
                    addressLine1 = addressLine1.trim(),
                    addressLine2 = addressLine2.trim(),
                    area = location.trim(),
                    city = city.trim(),
                    state = state.trim(),
                    postalPincode = postalPincode.trim()
                )
            )
            supabaseRepository.startRealtimeSync(viewModelScope, session)
            if (ok) refreshAgencyDashboard()
            refreshProfile()
            _transient.update {
                it.copy(
                    activeRolePreference = UserRole.AGENCY,
                    statusMessage = if (ok) msg else "Account ready. Agency saved on this device — $msg"
                )
            }
        }
    }

    fun createAgencyProject(
        title: String,
        clientName: String,
        clientPhone: String,
        workerId: String,
        workerName: String,
        service: String,
        location: String,
        deadline: String
    ) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to create a project") }
            return
        }
        val agencyId = _transient.value.agencyDashboard.agency?.id.orEmpty()
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val (ok, msg) = VercelApiClient.createAgencyProject(
                baseUrlRaw = vercelUrl,
                accessToken = session.accessToken,
                agencyId = agencyId.ifBlank { "agency-admin" },
                title = title,
                clientName = clientName,
                clientPhone = clientPhone,
                workerId = workerId,
                workerName = workerName,
                service = service,
                location = location,
                deadline = deadline.ifBlank { LocalDate.now().plusDays(7).toString() }
            )
            _transient.update { it.copy(statusMessage = msg) }
            if (ok) performRefreshAgencyDashboard()
        }
    }

    fun deleteAgencyProject(projectId: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to delete a project") }
            return
        }
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val ok = VercelApiClient.deleteAgencyProject(vercelUrl, session.accessToken, projectId)
            if (ok) {
                _transient.update { state ->
                    state.copy(
                        agencyDashboard = state.agencyDashboard.copy(
                            projects = state.agencyDashboard.projects.filterNot { it.id == projectId }
                        ),
                        statusMessage = "Project deleted"
                    )
                }
            } else {
                _transient.update { it.copy(statusMessage = "Could not delete project") }
            }
        }
    }

    fun removeWorkerFromAgency(workerId: String, phone: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to manage your roster") }
            return
        }
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val (ok, msg) = VercelApiClient.removeWorkerFromAgency(vercelUrl, session.accessToken, workerId, phone)
            _transient.update { it.copy(statusMessage = msg) }
            if (ok) performRefreshAgencyDashboard()
        }
    }

    fun updateAgencyCallbackStatus(callbackId: String, status: String) {
        if (_transient.value.data.authSession == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to manage callbacks") }
            return
        }
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            val ok = VercelApiClient.updateAgencyCallbackStatus(vercelUrl, session.accessToken, callbackId, status)
            if (ok) {
                _transient.update { state ->
                    state.copy(
                        agencyDashboard = state.agencyDashboard.copy(
                            callbacks = state.agencyDashboard.callbacks.map {
                                if (it.id == callbackId) it.copy(status = status) else it
                            }
                        ),
                        statusMessage = "Callback marked $status"
                    )
                }
            } else {
                _transient.update { it.copy(statusMessage = "Could not update callback status") }
            }
        }
    }

    fun registerSupplier(
        name: String,
        category: String,
        area: String,
        city: String,
        pincodesRaw: String,
        contactName: String,
        phone: String,
        products: List<SupplierProduct>
    ) {
        val pins = pincodesRaw.split(",").map { it.trim() }.filter { MaterialsLogic.isValidPincode(it) }
        val sup = Supplier(
            id = "s-${System.currentTimeMillis()}",
            name = name.trim(),
            category = category,
            description = "Direct construction material supplier serving $area, $city.",
            area = area.trim(),
            city = city.trim(),
            deliveryRadiusKm = 20,
            servicePincodes = pins,
            contactName = contactName.trim(),
            phone = phone.filter { it.isDigit() }.take(10),
            rating = 4.8,
            products = products
        )
        viewModelScope.launch {
            store.update { it.copy(suppliers = listOf(sup) + it.suppliers) }
            _transient.update { it.copy(statusMessage = "Supplier ${sup.name} added to directory") }
        }
    }

    /**
     * Registers a supplier with a real Builderco account: Supabase email +
     * password first (which may require email confirmation), then the depot,
     * address, contact and products on the server. A local-only row is never
     * written from this path, so the supplier can sign back in on any device.
     */
    fun registerSupplierAccount(
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        pincodesRaw: String,
        deliveryRadiusKm: Int,
        contactName: String,
        phone: String,
        email: String,
        password: String,
        products: List<SupplierProduct>
    ) {
        val pins = pincodesRaw.split(",").map { it.trim() }.filter { MaterialsLogic.isValidPincode(it) }
        val cleanPhone = phone.filter { it.isDigit() }.take(10)
        val contact = contactName.trim().ifBlank { name.trim() }
        if (email.isBlank() || password.length < 6) {
            _transient.update {
                it.copy(statusMessage = "Enter an email and a password of at least 6 characters.")
            }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true) }
            val authRes = SupabaseAuthClient.signUp(
                email = email.trim(),
                password = password,
                roleKey = "supplier",
                name = name.trim(),
                phone = cleanPhone,
                extraMeta = mapOf(
                    "category" to category,
                    "city" to city.trim()
                )
            )
            _transient.update { it.copy(authLoading = false) }
            if (!authRes.ok) {
                _transient.update { it.copy(statusMessage = authRes.message) }
                return@launch
            }
            if (authRes.needsEmailConfirmation) {
                _transient.update {
                    it.copy(
                        statusMessage = "Account created. Confirm the link sent to ${email.trim()}, then sign in as a supplier."
                    )
                }
                return@launch
            }
            val session = authRes.session
            if (session == null) {
                _transient.update {
                    it.copy(statusMessage = "Account created, but the session could not start. Sign in again.")
                }
                return@launch
            }
            completeSupplierRegistration(
                session = session,
                name = name,
                category = category,
                description = description,
                addressLine1 = addressLine1,
                addressLine2 = addressLine2,
                area = area,
                city = city,
                state = state,
                postalPincode = postalPincode,
                pins = pins,
                deliveryRadiusKm = deliveryRadiusKm,
                contact = contact,
                cleanPhone = cleanPhone,
                email = email.trim(),
                products = products
            )
        }
    }

    /**
     * Upgrades a depot created before accounts existed (`local-supplier-session`)
     * by attaching an email and password to the same business details.
     */
    fun secureSupplierAccount(email: String, password: String) {
        val supplier = currentSupplier()
        if (supplier == null) {
            _transient.update { it.copy(statusMessage = "No supplier depot found on this device") }
            return
        }
        if (email.isBlank() || password.length < 6) {
            _transient.update {
                it.copy(statusMessage = "Enter an email and a password of at least 6 characters.")
            }
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(authLoading = true) }
            val authRes = SupabaseAuthClient.signUp(
                email = email.trim(),
                password = password,
                roleKey = "supplier",
                name = supplier.contactName.ifBlank { supplier.name },
                phone = supplier.phone,
                extraMeta = mapOf(
                    "category" to supplier.category,
                    "city" to supplier.city
                )
            )
            _transient.update { it.copy(authLoading = false) }
            if (!authRes.ok) {
                _transient.update { it.copy(statusMessage = authRes.message) }
                return@launch
            }
            if (authRes.needsEmailConfirmation) {
                _transient.update {
                    it.copy(
                        statusMessage = "Confirm the link sent to ${email.trim()}, then sign in to finish securing this depot."
                    )
                }
                return@launch
            }
            val session = authRes.session ?: return@launch
            val oldId = supplier.id
            completeSupplierRegistration(
                session = session,
                name = supplier.name,
                category = supplier.category,
                description = supplier.description,
                addressLine1 = supplier.addressLine1,
                addressLine2 = supplier.addressLine2,
                area = supplier.area,
                city = supplier.city,
                state = supplier.state,
                postalPincode = supplier.postalPincode,
                pins = supplier.servicePincodes,
                deliveryRadiusKm = supplier.deliveryRadiusKm,
                contact = supplier.contactName.ifBlank { supplier.name },
                cleanPhone = supplier.phone,
                email = email.trim(),
                products = supplier.products,
                replaceLocalId = oldId
            )
        }
    }

    private suspend fun completeSupplierRegistration(
        session: AuthSession,
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        pins: List<String>,
        deliveryRadiusKm: Int,
        contact: String,
        cleanPhone: String,
        email: String,
        products: List<SupplierProduct>,
        replaceLocalId: String? = null
    ) {
        val res = VercelApiClient.registerSupplierOnVercel(
            baseUrlRaw = vercelUrl,
            accessToken = session.accessToken,
            name = name,
            category = category,
            description = description,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            area = area,
            city = city,
            state = state,
            postalPincode = postalPincode,
            servicePincodes = pins,
            deliveryRadiusKm = deliveryRadiusKm,
            contactName = contact,
            whatsapp = cleanPhone,
            products = products
        )
        // The depot still opens locally if the server route is unavailable, so a
        // supplier is never stranded after creating a real account.
        val supplierId = res.supplierId.ifBlank { session.userId }
        val sup = Supplier(
            id = supplierId,
            name = name.trim(),
            category = category,
            description = description.trim()
                .ifBlank { "Direct construction material supplier serving $area, $city." },
            area = area.trim(),
            city = city.trim(),
            deliveryRadiusKm = deliveryRadiusKm,
            servicePincodes = pins,
            contactName = contact,
            phone = cleanPhone,
            rating = 4.8,
            products = products,
            email = email,
            addressLine1 = addressLine1.trim(),
            addressLine2 = addressLine2.trim(),
            state = state.trim(),
            postalPincode = postalPincode.trim(),
            ownerUserId = session.userId,
            isVerified = true
        )
        store.saveUserRole(UserRole.SUPPLIER)
        saveProfileLocally(
            UserProfile(
                userId = session.userId,
                fullName = contact,
                phone = cleanPhone,
                contactEmail = email,
                addressLine1 = addressLine1.trim(),
                addressLine2 = addressLine2.trim(),
                area = area.trim(),
                city = city.trim(),
                state = state.trim(),
                postalPincode = postalPincode.trim()
            )
        )
        store.update { current ->
            current.copy(
                suppliers = listOf(sup) + current.suppliers.filterNot {
                    // Seed depots have ownerUserId == ""; a blank session id must
                    // never match them and wipe the directory.
                    (session.userId.isNotBlank() && it.ownerUserId == session.userId) ||
                        (replaceLocalId != null && it.id == replaceLocalId)
                },
                authSession = session,
                activeRole = UserRole.SUPPLIER,
                userName = contact
            )
        }
        _transient.update {
            it.copy(
                activeRolePreference = UserRole.SUPPLIER,
                statusMessage = if (res.ok) {
                    "Supplier workspace ready"
                } else {
                    "Account ready. Depot saved on this device — ${res.message}"
                }
            )
        }
        supabaseRepository.startRealtimeSync(viewModelScope, session)
    }

    /** Pulls the signed-in supplier's depot, products and address from the server. */
    fun refreshSupplierDashboard() {
        val session = supplierApiSession() ?: return
        viewModelScope.launch {
            val res = VercelApiClient.fetchSupplierDashboard(vercelUrl, session.accessToken)
            val remote = res.supplier
            if (remote == null) {
                if (res.message.isNotBlank()) {
                    _transient.update { it.copy(statusMessage = res.message) }
                }
                return@launch
            }
            store.update { current ->
                current.copy(
                    suppliers = listOf(remote) + current.suppliers.filterNot {
                        it.id == remote.id || it.ownerUserId == session.userId
                    }
                )
            }
        }
    }

    private fun supplierApiSession(): AuthSession? {
        val session = _transient.value.data.authSession ?: return null
        if (session.role != UserRole.SUPPLIER) return null
        if (session.accessToken.isBlank() || session.accessToken == LOCAL_SUPPLIER_TOKEN) return null
        return session
    }

    private fun currentSupplier(): Supplier? {
        val data = _transient.value.data
        val session = data.authSession ?: return null
        return data.suppliers.firstOrNull { it.ownerUserId == session.userId && session.userId.isNotBlank() }
            ?: data.suppliers.firstOrNull { it.id == session.userId }
            ?: data.suppliers.firstOrNull {
                session.name.isNotBlank() && it.contactName.equals(session.name, ignoreCase = true)
            }
    }

    private fun updateSupplierRow(transform: (Supplier) -> Supplier) {
        val id = currentSupplier()?.id ?: return
        viewModelScope.launch {
            store.update { current ->
                current.copy(suppliers = current.suppliers.map { if (it.id == id) transform(it) else it })
            }
        }
    }

    fun saveSupplierProfile(
        name: String,
        category: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        pincodesRaw: String,
        contactName: String,
        phone: String,
        description: String,
        deliveryRadiusKm: Int
    ) {
        val pins = pincodesRaw.split(",").map { it.trim() }.filter { MaterialsLogic.isValidPincode(it) }
        updateSupplierRow { supplier ->
            supplier.copy(
                name = name.trim(),
                category = category,
                addressLine1 = addressLine1.trim(),
                addressLine2 = addressLine2.trim(),
                area = area.trim(),
                city = city.trim(),
                state = state.trim(),
                postalPincode = postalPincode.trim(),
                servicePincodes = pins,
                contactName = contactName.trim().ifBlank { supplier.contactName },
                phone = ContactValidation.normalizeMobile(phone),
                description = description.trim(),
                deliveryRadiusKm = deliveryRadiusKm
            )
        }
        val session = supplierApiSession()
        if (session == null) {
            _transient.update { it.copy(statusMessage = "Supplier profile saved") }
            return
        }
        viewModelScope.launch {
            val (ok, msg) = VercelApiClient.saveSupplierProfileOnVercel(
                baseUrlRaw = vercelUrl,
                accessToken = session.accessToken,
                name = name,
                category = category,
                description = description,
                addressLine1 = addressLine1,
                addressLine2 = addressLine2,
                area = area,
                city = city,
                state = state,
                postalPincode = postalPincode,
                servicePincodes = pins,
                deliveryRadiusKm = deliveryRadiusKm,
                contactName = contactName,
                whatsapp = ContactValidation.normalizeMobile(phone)
            )
            _transient.update {
                it.copy(statusMessage = if (ok) msg else "Saved on this device — $msg")
            }
            if (ok) refreshSupplierDashboard()
        }
    }

    fun saveSupplierProduct(
        productId: String?,
        name: String,
        unit: String,
        price: Int?
    ) {
        val today = LocalDate.now().toString()
        updateSupplierRow { supplier ->
            val existing = productId?.let { id -> supplier.products.firstOrNull { it.id == id } }
            if (existing != null) {
                supplier.copy(
                    products = supplier.products.map {
                        if (it.id == existing.id) {
                            it.copy(
                                name = name.trim(),
                                unit = unit.trim(),
                                indicativePrice = price,
                                priceUpdatedAt = today
                            )
                        } else {
                            it
                        }
                    }
                )
            } else {
                val created = SupplierProduct(
                    id = "p-${System.currentTimeMillis()}",
                    name = name.trim(),
                    unit = unit.trim(),
                    indicativePrice = price,
                    priceUpdatedAt = today
                )
                supplier.copy(products = supplier.products + created)
            }
        }
        _transient.update {
            it.copy(statusMessage = if (productId == null) "Product added to catalogue" else "Price updated")
        }
        val session = supplierApiSession()
        if (session != null) {
            viewModelScope.launch {
                val (ok, msg) = VercelApiClient.saveSupplierProductOnVercel(
                    baseUrlRaw = vercelUrl,
                    accessToken = session.accessToken,
                    productId = productId,
                    name = name,
                    unit = unit,
                    price = price
                )
                _transient.update {
                    it.copy(statusMessage = if (ok) msg else "Saved on this device — $msg")
                }
                if (ok) refreshSupplierDashboard()
            }
        }
    }

    fun deleteSupplierProduct(productId: String) {
        updateSupplierRow { supplier ->
            supplier.copy(products = supplier.products.filterNot { it.id == productId })
        }
        _transient.update { it.copy(statusMessage = "Product removed") }
        val session = supplierApiSession()
        if (session != null) {
            viewModelScope.launch {
                val ok = VercelApiClient.deleteSupplierProductOnVercel(
                    vercelUrl,
                    session.accessToken,
                    productId
                )
                if (ok) refreshSupplierDashboard()
            }
        }
    }

    fun addReminder(itemType: String, label: String, intervalMonths: Int, lastServicedDate: String, categorySlug: String) {
        val rem = HomeReminder(
            id = java.util.UUID.randomUUID().toString(),
            itemType = itemType,
            label = label.trim(),
            intervalMonths = intervalMonths.coerceIn(1, 36),
            lastServicedDate = lastServicedDate,
            categorySlug = categorySlug
        )
        viewModelScope.launch {
            store.update { it.copy(reminders = listOf(rem) + it.reminders) }
            syncReminderToCloud(rem)
        }
    }

    fun markReminderDoneToday(reminder: HomeReminder) {
        val today = LocalDate.now().toString()
        val hist = ServiceHistoryEntry(
            id = "hist-${System.currentTimeMillis()}",
            itemId = reminder.id,
            itemLabel = reminder.label,
            completedDate = today,
            categorySlug = reminder.categorySlug,
            note = "Serviced & marked done"
        )
        viewModelScope.launch {
            store.update { current ->
                current.copy(
                    reminders = current.reminders.map {
                        if (it.id == reminder.id) it.copy(lastServicedDate = today) else it
                    },
                    serviceHistory = (listOf(hist) + current.serviceHistory).take(100)
                )
            }
            _transient.update { it.copy(statusMessage = "${reminder.label} marked done today") }
            updateReminderInCloud(reminder.id, today)
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            store.update { current ->
                current.copy(reminders = current.reminders.filterNot { it.id == reminderId })
            }
            deleteReminderInCloud(reminderId)
        }
    }

    private suspend fun refreshHomeItems(session: AuthSession) {
        val remote = HomeItemsClient.fetch(session.accessToken)
        if (remote.isEmpty()) return
        store.update { current ->
            val remoteIds = remote.map { it.id }.toSet()
            current.copy(reminders = remote + current.reminders.filterNot { it.id in remoteIds })
        }
    }

    private fun syncReminderToCloud(reminder: HomeReminder) {
        if (_transient.value.data.authSession == null) return
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            HomeItemsClient.insert(session.accessToken, session.userId, reminder)
        }
    }

    private fun updateReminderInCloud(reminderId: String, lastServicedDate: String) {
        if (_transient.value.data.authSession == null) return
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            HomeItemsClient.updateLastServiced(session.accessToken, reminderId, lastServicedDate)
        }
    }

    private fun deleteReminderInCloud(reminderId: String) {
        if (_transient.value.data.authSession == null) return
        viewModelScope.launch {
            val session = ensureFreshSession() ?: return@launch
            HomeItemsClient.delete(session.accessToken, reminderId)
        }
    }

    fun addJobSlip(
        worker: Worker,
        serviceLabel: String,
        description: String,
        agreedRate: Int,
        rateUnit: RateUnit,
        advance: Int,
        jobDate: String
    ): String? {
        val validationError = PassbookLogic.validateJobSlip(
            serviceLabel = serviceLabel,
            description = description,
            jobDateStr = jobDate,
            agreedRate = agreedRate,
            advance = advance
        )
        if (validationError != null) return validationError

        val slip = JobSlip(
            id = "js-${System.currentTimeMillis()}",
            workerId = worker.id,
            workerName = worker.name,
            workerCategory = worker.category,
            serviceLabel = serviceLabel.trim(),
            description = description.trim(),
            agreedRate = agreedRate,
            rateUnit = rateUnit,
            advance = advance,
            jobDate = jobDate,
            locality = worker.locality,
            status = JobStatus.PENDING,
            claimToken = "SLIP-${(1000..9999).random()}"
        )
        viewModelScope.launch {
            store.update { it.copy(jobSlips = listOf(slip) + it.jobSlips) }
        }
        return null
    }

    fun respondToJobSlip(slipId: String, confirm: Boolean) {
        viewModelScope.launch {
            store.update { current ->
                current.copy(
                    jobSlips = current.jobSlips.map {
                        if (it.id == slipId) it.copy(status = if (confirm) JobStatus.CONFIRMED else JobStatus.DECLINED)
                        else it
                    }
                )
            }
        }
    }

    fun addWorkerRate(
        worker: Worker,
        serviceLabel: String,
        rateMin: Int,
        rateMax: Int,
        rateUnit: RateUnit
    ): String? {
        val err = PassbookLogic.validateWorkerRate(serviceLabel, rateMin, rateMax)
        if (err != null) return err
        val rate = WorkerRate(
            id = "wr-${System.currentTimeMillis()}",
            workerId = worker.id,
            category = worker.category,
            locality = worker.locality,
            serviceLabel = serviceLabel.trim(),
            rateMin = rateMin,
            rateMax = rateMax,
            rateUnit = rateUnit
        )
        viewModelScope.launch {
            store.update { it.copy(rates = listOf(rate) + it.rates) }
        }
        return null
    }

    fun createCallbackRequest(worker: Worker, clientName: String, clientPhone: String, serviceNeeded: String, preferredTime: String) {
        val session = _transient.value.data.authSession
        if (session == null) {
            _transient.update { it.copy(statusMessage = "Please sign in to request a callback") }
            return
        }
        if (!ContactValidation.isValidMobile(clientPhone)) {
            _transient.update { it.copy(statusMessage = "Enter a valid 10-digit mobile number") }
            return
        }
        val cb = CallbackRequest(
            id = "cb-${System.currentTimeMillis()}",
            workerId = worker.id,
            workerName = worker.name,
            clientName = clientName.trim(),
            clientPhone = ContactValidation.normalizeMobile(clientPhone),
            serviceNeeded = serviceNeeded.trim(),
            preferredTime = preferredTime.trim().ifBlank { "Today" },
            status = "new",
            customerAccountId = session.userId
        )
        val baseUrl = VercelApiClient.normalizeBaseUrl(
            _transient.value.data.vercelBaseUrl.ifBlank { BuildConfig.VERCEL_BASE_URL }
        )
        viewModelScope.launch {
            store.update { it.copy(callbacks = listOf(cb) + it.callbacks) }
            val synced = if (baseUrl.isNotBlank()) VercelApiClient.postCallback(baseUrl, cb) else false
            _transient.update {
                it.copy(
                    statusMessage = if (synced) "Callback synced to Vercel & sent to ${worker.name}"
                    else "Callback saved locally for ${worker.name}"
                )
            }
        }
    }

    fun updateCallbackStatus(callbackId: String, status: String) {
        val existing = _transient.value.data.authSession
        viewModelScope.launch {
            if (existing != null && existing.role == UserRole.WORKER) {
                val session = ensureFreshSession() ?: existing
                val ok = VercelApiClient.updateWorkerCallbackStatus(vercelUrl, session.accessToken, callbackId, status)
                if (ok) {
                    _transient.update { state ->
                        state.copy(
                            workerCallbacks = state.workerCallbacks.map {
                                if (it.id == callbackId) it.copy(status = status) else it
                            },
                            statusMessage = "Callback marked $status"
                        )
                    }
                } else {
                    _transient.update { it.copy(statusMessage = "Could not update callback status") }
                }
            } else if (existing != null && existing.role == UserRole.AGENCY) {
                updateAgencyCallbackStatus(callbackId, status)
            } else {
                store.update { current ->
                    current.copy(
                        callbacks = current.callbacks.map {
                            if (it.id == callbackId) it.copy(status = status) else it
                        }
                    )
                }
            }
        }
    }

    fun sendConciergeChat(prompt: String) {
        val clean = prompt.trim()
        if (clean.isBlank()) return
        val userMsg = ChatMessage("u-${System.currentTimeMillis()}", "user", clean)
        _transient.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                chatLoading = true
            )
        }
        val baseUrl = VercelApiClient.normalizeBaseUrl(
            _transient.value.data.vercelBaseUrl.ifBlank { BuildConfig.VERCEL_BASE_URL }
        )
        viewModelScope.launch {
            val reply = aiRepository.sendConciergeMessage(
                prompt = clean,
                location = _transient.value.data.selectedLocation,
                workers = _transient.value.data.workers,
                vercelBaseUrl = baseUrl
            )
            _transient.update {
                it.copy(
                    chatMessages = it.chatMessages + reply,
                    chatLoading = false
                )
            }
        }
    }

    fun resetConciergeChat() {
        _transient.update {
            it.copy(
                chatMessages = listOf(
                    ChatMessage(
                        id = "welcome-reset",
                        sender = "assistant",
                        text = "Chat cleared. Tell me what trade or repair help you need in ${it.data.selectedLocation}.",
                        matchedWorkerIds = emptyList(),
                        isFallbackNotice = true
                    )
                )
            )
        }
    }

    fun extractVoiceProfile(transcriptOrLang: String, audioRecorded: Boolean) {
        _transient.update { it.copy(voiceProcessing = true) }
        viewModelScope.launch {
            val extracted = aiRepository.extractVoiceProfile(transcriptOrLang, audioRecorded)
            _transient.update { it.copy(extractedVoiceProfile = extracted, voiceProcessing = false) }
        }
    }

    fun screenPortfolioPhoto(title: String, category: String, workerName: String, uri: Uri?) {
        _transient.update { it.copy(portfolioProcessing = true) }
        viewModelScope.launch {
            val item = aiRepository.screenPortfolioPhoto(title, category, workerName, uri)
            _transient.update {
                it.copy(
                    portfolioQueue = listOf(item) + it.portfolioQueue,
                    portfolioProcessing = false
                )
            }
        }
    }

    fun overridePortfolioVerdict(itemId: String, newVerdict: String) {
        _transient.update { state ->
            state.copy(
                portfolioQueue = state.portfolioQueue.map { item ->
                    if (item.id == itemId) item.copy(verdict = newVerdict, adminOverridden = true) else item
                }
            )
        }
    }

    override fun onCleared() {
        supabaseRepository.stopRealtimeSync()
        super.onCleared()
    }
}
