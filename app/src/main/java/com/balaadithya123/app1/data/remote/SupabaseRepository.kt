package com.balaadithya123.app1.data.remote

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.local.*
import com.balaadithya123.app1.data.seed.*
import com.balaadithya123.app1.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

enum class RealtimeConnectionState {
    DISCONNECTED,
    CONNECTING,
    LIVE,
    SYNCING,
    ERROR
}

data class SupabaseSyncStatus(
    val connectionState: RealtimeConnectionState = RealtimeConnectionState.DISCONNECTED,
    val lastSyncedAtMs: Long = 0L,
    val lastEventSummary: String = "",
    val lastError: String? = null
) {
    val isLive: Boolean get() = connectionState == RealtimeConnectionState.LIVE
}

data class ProfileSaveOutcome(
    val ok: Boolean,
    val message: String,
    val reconciledSession: AuthSession? = null
)

sealed interface SupabaseProfileSyncEvent {
    data class WorkerUpdated(
        val workerId: String,
        val name: String,
        val phone: String,
        val category: String,
        val locality: String,
        val experienceYears: Int,
        val servicesCsv: String,
        val about: String,
        val availableToday: Boolean,
        val urgentToday: Boolean,
        val awayFrom: String?,
        val awayUntil: String?
    ) : SupabaseProfileSyncEvent

    data class AgencyUpdated(val agency: Agency) : SupabaseProfileSyncEvent
    data class DirectoryWorkerUpdated(val worker: Worker) : SupabaseProfileSyncEvent
    data class CustomerUpdated(val session: AuthSession) : SupabaseProfileSyncEvent
}

/**
 * Dedicated Supabase repository coordinating real-time WebSocket subscriptions,
 * read-after-write profile reconciliation, and LocalStore consistency using BuildConfig credentials.
 */
class SupabaseRepository(
    private val store: LocalStoreRepository,
    private val supabaseUrl: String = BuildConfig.SUPABASE_URL.trimEnd('/'),
    private val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
    private val vercelBaseUrl: String = VercelApiClient.normalizeBaseUrl(BuildConfig.VERCEL_BASE_URL)
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient = HttpClientProvider.client

    private val _syncStatus = MutableStateFlow(SupabaseSyncStatus())
    val syncStatus: StateFlow<SupabaseSyncStatus> = _syncStatus.asStateFlow()

    private val _syncEvents = MutableSharedFlow<SupabaseProfileSyncEvent>(extraBufferCapacity = 32)
    val syncEvents: SharedFlow<SupabaseProfileSyncEvent> = _syncEvents.asSharedFlow()

    private var activeSession: AuthSession? = null
    private var activeWorkerId: String = ""
    private var activeAgencyId: String = ""

    private val recordClient = SupabaseRecordClient(httpClient, supabaseUrl, publishableKey, json)

    private val realtimeSocket = SupabaseRealtimeSocket(
        httpClient = httpClient,
        supabaseUrl = supabaseUrl,
        publishableKey = publishableKey,
        json = json,
        onStateChange = { state, error ->
            _syncStatus.update { current ->
                current.copy(
                    connectionState = state,
                    lastError = error,
                    lastSyncedAtMs = if (state == RealtimeConnectionState.LIVE && current.lastSyncedAtMs == 0L) {
                        System.currentTimeMillis()
                    } else current.lastSyncedAtMs
                )
            }
        },
        onPostgresChange = { table, record ->
            when (table) {
                "workers" -> applyRealtimeWorkerRecord(record)
                "agencies" -> applyRealtimeAgencyRecord(record)
            }
        },
        onReconnected = {
            reconcileFromSupabaseNow(activeSession, activeWorkerId, activeAgencyId)
        }
    )

    suspend fun ensureFreshSession(current: AuthSession?): AuthSession? {
        val session = current ?: return null
        val nowSec = System.currentTimeMillis() / 1000L
        if (session.expiresAtEpochSec > 0L &&
            session.expiresAtEpochSec - 60L <= nowSec &&
            session.refreshToken.isNotBlank()
        ) {
            val refreshed = SupabaseAuthClient.refreshSession(session.refreshToken)
            if (refreshed.ok && refreshed.session != null) {
                store.update {
                    it.copy(
                        authSession = refreshed.session,
                        activeRole = refreshed.session.role,
                        userName = refreshed.session.name
                    )
                }
                activeSession = refreshed.session
                realtimeSocket.pushAccessToken(refreshed.session.accessToken)
                return refreshed.session
            }
        }
        return session
    }

    fun startRealtimeSync(
        scope: CoroutineScope,
        session: AuthSession?,
        workerId: String = "",
        agencyId: String = ""
    ) {
        activeSession = session
        if (workerId.isNotBlank()) activeWorkerId = workerId
        if (agencyId.isNotBlank()) activeAgencyId = agencyId
        realtimeSocket.start(
            scope = scope,
            accessToken = session?.accessToken.orEmpty(),
            userId = session?.userId.orEmpty(),
            workerId = activeWorkerId,
            agencyId = activeAgencyId
        )
    }

    fun updateRealtimeIdentity(
        workerId: String = activeWorkerId,
        agencyId: String = activeAgencyId,
        session: AuthSession? = activeSession
    ) {
        activeSession = session
        activeWorkerId = workerId
        activeAgencyId = agencyId
        realtimeSocket.updateSubscription(
            accessToken = session?.accessToken.orEmpty(),
            userId = session?.userId.orEmpty(),
            workerId = activeWorkerId,
            agencyId = activeAgencyId
        )
    }

    fun stopRealtimeSync() {
        activeSession = null
        activeWorkerId = ""
        activeAgencyId = ""
        realtimeSocket.stop()
    }

    suspend fun saveWorkerProfileAndReconcile(
        sessionInput: AuthSession,
        workerId: String,
        matchPhone: String,
        name: String,
        phone: String,
        category: String,
        locality: String,
        experience: String,
        servicesList: List<String>,
        about: String
    ): ProfileSaveOutcome = withContext(Dispatchers.IO) {
        _syncStatus.update { it.copy(connectionState = RealtimeConnectionState.SYNCING, lastError = null) }
        val session = ensureFreshSession(sessionInput)
            ?: return@withContext failOutcome("Session expired. Please sign in again.")

        val cleanName = name.trim()
        val digits = phone.filter { it.isDigit() }
        val cleanPhone = if (digits.length > 10) digits.takeLast(10) else digits
        val cleanCategory = category.trim().ifBlank { "Electrician" }
        val cleanLocality = locality.trim()
        val cleanAbout = about.trim()
        val expDigits = experience.filter { it.isDigit() }
        val expInt = expDigits.toIntOrNull() ?: 1
        val expStr = expDigits.ifBlank { experience.trim().ifBlank { "1" } }
        val cleanServices = servicesList.ifEmpty { listOf("General Service") }
        val servicesCsv = cleanServices.joinToString(", ")

        val (metaOk, metaMsg) = SupabaseAuthClient.updateUserMetadata(
            accessToken = session.accessToken,
            name = cleanName,
            phone = cleanPhone,
            category = cleanCategory,
            location = cleanLocality,
            experience = expStr,
            services = servicesCsv,
            about = cleanAbout
        )

        val (rowOk, rowMsg) = SupabaseAuthClient.updateWorkerProfileRow(
            accessToken = session.accessToken,
            workerId = workerId,
            matchPhone = matchPhone,
            name = cleanName,
            phone = cleanPhone,
            category = cleanCategory,
            locality = cleanLocality,
            experience = expStr,
            services = cleanServices,
            about = cleanAbout
        )

        var vercelOk = false
        var vercelMsg = ""
        if (!rowOk && vercelBaseUrl.isNotBlank()) {
            val res = VercelApiClient.registerWorkerOnVercel(
                baseUrlRaw = vercelBaseUrl,
                accessToken = session.accessToken,
                fullName = cleanName,
                phone = cleanPhone.ifBlank { matchPhone },
                category = cleanCategory,
                location = cleanLocality,
                experience = expInt,
                services = servicesCsv,
                about = cleanAbout
            )
            vercelOk = res.first
            vercelMsg = res.second
        }

        if (!rowOk && !vercelOk) {
            return@withContext failOutcome("Failed to save worker profile: ${vercelMsg.ifBlank { rowMsg }.ifBlank { metaMsg }}")
        }

        val authoritative = recordClient.fetchWorkerRow(
            accessToken = session.accessToken,
            workerId = workerId.ifBlank { cleanPhone },
            phone = cleanPhone.ifBlank { matchPhone }
        )

        val finalName = authoritative?.name?.ifBlank { cleanName } ?: cleanName
        val finalPhone = authoritative?.phone?.ifBlank { cleanPhone } ?: cleanPhone
        val finalCategory = authoritative?.category?.ifBlank { cleanCategory } ?: cleanCategory
        val finalLocality = authoritative?.locality?.ifBlank { cleanLocality } ?: cleanLocality
        val finalExp = authoritative?.experienceYears?.takeIf { it > 0 } ?: expInt
        val finalServices = authoritative?.services?.ifEmpty { cleanServices } ?: cleanServices
        val finalServicesCsv = finalServices.joinToString(", ")
        val finalAbout = authoritative?.about?.ifBlank { cleanAbout } ?: cleanAbout
        val resolvedId = authoritative?.id?.ifBlank { workerId } ?: workerId.ifBlank { finalPhone }

        if (resolvedId.isNotBlank() && resolvedId != activeWorkerId) {
            updateRealtimeIdentity(workerId = resolvedId, session = session)
        }

        val reconciledSession = session.copy(
            name = finalName,
            phone = finalPhone,
            category = finalCategory,
            location = finalLocality,
            experience = finalExp.toString(),
            services = finalServicesCsv,
            about = finalAbout
        )

        persistWorkerLocally(
            session = reconciledSession,
            workerId = resolvedId,
            name = finalName,
            phone = finalPhone,
            category = finalCategory,
            locality = finalLocality,
            expInt = finalExp,
            services = finalServices,
            about = finalAbout,
            availableToday = authoritative?.availableToday,
            urgentToday = authoritative?.urgentToday
        )

        _syncEvents.tryEmit(
            SupabaseProfileSyncEvent.WorkerUpdated(
                workerId = resolvedId,
                name = finalName,
                phone = finalPhone,
                category = finalCategory,
                locality = finalLocality,
                experienceYears = finalExp,
                servicesCsv = finalServicesCsv,
                about = finalAbout,
                availableToday = authoritative?.availableToday ?: true,
                urgentToday = authoritative?.urgentToday ?: false,
                awayFrom = null,
                awayUntil = authoritative?.awayUntil
            )
        )

        markSynced("Worker profile synced to Supabase")
        val msg = if (metaOk) "Worker profile saved & synced with Supabase"
        else "Worker row saved to Supabase (auth metadata warning: $metaMsg)"
        ProfileSaveOutcome(ok = true, message = msg, reconciledSession = reconciledSession)
    }

    suspend fun saveAgencyProfileAndReconcile(
        sessionInput: AuthSession,
        agencyId: String,
        name: String,
        contactPerson: String,
        phone: String,
        email: String,
        categories: List<String>,
        serviceLocations: List<String>,
        teamSizeBand: String,
        regNumber: String,
        description: String
    ): ProfileSaveOutcome = withContext(Dispatchers.IO) {
        _syncStatus.update { it.copy(connectionState = RealtimeConnectionState.SYNCING, lastError = null) }
        val session = ensureFreshSession(sessionInput)
            ?: return@withContext failOutcome("Session expired. Please sign in again.")

        val cleanName = name.trim()
        val cleanContact = contactPerson.trim()
        val digits = phone.filter { it.isDigit() }
        val cleanPhone = if (digits.length > 10) digits.takeLast(10) else digits
        val cleanEmail = email.trim()
        val cleanCategories = categories.ifEmpty { listOf("Electrician") }
        val cleanLocations = serviceLocations.ifEmpty { listOf("Chennai") }
        val cleanBand = teamSizeBand.ifBlank { "2-5" }
        val cleanReg = regNumber.trim()
        val cleanDesc = description.trim()

        val (ok, msg) = SupabaseAuthClient.updateAgencyProfileRow(
            accessToken = session.accessToken,
            userId = session.userId,
            agencyId = agencyId,
            name = cleanName,
            contactPersonName = cleanContact,
            phone = cleanPhone,
            email = cleanEmail,
            categories = cleanCategories,
            serviceLocations = cleanLocations,
            teamSizeBand = cleanBand,
            regNumber = cleanReg,
            description = cleanDesc
        )

        if (!ok) return@withContext failOutcome("Failed to save agency profile: $msg")

        SupabaseAuthClient.updateAgencyAuthMetadata(
            accessToken = session.accessToken,
            name = cleanName,
            phone = cleanPhone,
            location = cleanLocations.firstOrNull().orEmpty()
        )

        val authoritative = recordClient.fetchAgencyRow(session.accessToken, session.userId, agencyId)
        val mergedAgency = authoritative ?: Agency(
            id = agencyId.ifBlank { session.userId },
            name = cleanName,
            contactPersonName = cleanContact.ifBlank { cleanName },
            phone = cleanPhone,
            email = cleanEmail,
            location = cleanLocations.joinToString(", "),
            categories = cleanCategories,
            serviceLocations = cleanLocations,
            teamSizeBand = cleanBand,
            verified = false,
            description = cleanDesc.ifBlank { "Verified service crew on Builderco." },
            agencyCode = "AGN-0000",
            businessRegistrationNumber = cleanReg
        )
        if (mergedAgency.id.isNotBlank() && mergedAgency.id != activeAgencyId) {
            updateRealtimeIdentity(agencyId = mergedAgency.id, session = session)
        }

        val reconciledSession = session.copy(
            name = mergedAgency.name,
            phone = mergedAgency.phone.ifBlank { cleanPhone },
            location = mergedAgency.serviceLocations.firstOrNull() ?: cleanLocations.firstOrNull().orEmpty()
        )

        persistAgencyLocally(reconciledSession, mergedAgency)
        _syncEvents.tryEmit(SupabaseProfileSyncEvent.AgencyUpdated(mergedAgency))
        markSynced("Agency profile synced to Supabase")
        ProfileSaveOutcome(ok = true, message = msg, reconciledSession = reconciledSession)
    }

    suspend fun saveCustomerProfileAndReconcile(
        sessionInput: AuthSession,
        name: String,
        phone: String,
        location: String
    ): ProfileSaveOutcome = withContext(Dispatchers.IO) {
        _syncStatus.update { it.copy(connectionState = RealtimeConnectionState.SYNCING, lastError = null) }
        val session = ensureFreshSession(sessionInput)
            ?: return@withContext failOutcome("Session expired. Please sign in again.")

        val cleanName = name.trim()
        val digits = phone.filter { it.isDigit() }
        val cleanPhone = if (digits.length > 10) digits.takeLast(10) else digits
        val cleanLocation = location.trim()

        val (ok, msg) = SupabaseAuthClient.updateUserMetadata(
            accessToken = session.accessToken,
            name = cleanName,
            phone = cleanPhone,
            category = session.category,
            location = cleanLocation,
            experience = session.experience,
            services = session.services,
            about = session.about
        )
        if (!ok) return@withContext failOutcome(msg)

        val reconciled = session.copy(name = cleanName, phone = cleanPhone, location = cleanLocation)
        store.update { current ->
            current.copy(
                userName = cleanName,
                selectedLocation = cleanLocation.ifBlank { current.selectedLocation },
                authSession = reconciled
            )
        }
        _syncEvents.tryEmit(SupabaseProfileSyncEvent.CustomerUpdated(reconciled))
        markSynced("Customer account synced to Supabase")
        ProfileSaveOutcome(ok = true, message = "Account saved & synced to Supabase", reconciledSession = reconciled)
    }

    suspend fun reconcileFromSupabaseNow(sessionInput: AuthSession?, workerId: String = "", agencyId: String = "") {
        withContext(Dispatchers.IO) {
            val session = ensureFreshSession(sessionInput) ?: return@withContext
            _syncStatus.update { it.copy(connectionState = RealtimeConnectionState.SYNCING, lastError = null) }
            when (session.role) {
                UserRole.WORKER -> {
                    val row = recordClient.fetchWorkerRow(session.accessToken, workerId.ifBlank { activeWorkerId }, session.phone)
                    if (row != null) {
                        val updated = session.copy(
                            name = row.name,
                            phone = row.phone,
                            category = row.category,
                            location = row.locality,
                            experience = row.experienceYears.toString(),
                            services = row.services.joinToString(", "),
                            about = row.about
                        )
                        persistWorkerLocally(
                            updated, row.id, row.name, row.phone, row.category, row.locality,
                            row.experienceYears, row.services, row.about, row.availableToday, row.urgentToday
                        )
                        _syncEvents.tryEmit(
                            SupabaseProfileSyncEvent.WorkerUpdated(
                                row.id, row.name, row.phone, row.category, row.locality,
                                row.experienceYears, row.services.joinToString(", "), row.about,
                                row.availableToday, row.urgentToday, null, row.awayUntil
                            )
                        )
                    }
                }
                UserRole.AGENCY -> {
                    val agency = recordClient.fetchAgencyRow(session.accessToken, session.userId, agencyId.ifBlank { activeAgencyId })
                    if (agency != null) {
                        val updated = session.copy(
                            name = agency.name,
                            phone = agency.phone.ifBlank { session.phone },
                            location = agency.serviceLocations.firstOrNull() ?: session.location
                        )
                        persistAgencyLocally(updated, agency)
                        _syncEvents.tryEmit(SupabaseProfileSyncEvent.AgencyUpdated(agency))
                    }
                }
                UserRole.CUSTOMER -> {
                    val freshMeta = recordClient.fetchCustomerMetadata(session)
                    if (freshMeta != null) {
                        store.update { current ->
                            current.copy(
                                userName = freshMeta.name,
                                selectedLocation = freshMeta.location.ifBlank { current.selectedLocation },
                                authSession = freshMeta
                            )
                        }
                        _syncEvents.tryEmit(SupabaseProfileSyncEvent.CustomerUpdated(freshMeta))
                    }
                }
                UserRole.SUPPLIER -> Unit
            }
            markSynced("Verified sync with Supabase")
        }
    }

    private suspend fun applyRealtimeWorkerRecord(record: JsonObject) {
        val worker = recordClient.parseWorkerRecord(record) ?: return
        val session = activeSession
        val isOwnWorker = session?.role == UserRole.WORKER && (
            (activeWorkerId.isNotBlank() && worker.id == activeWorkerId) ||
                (session.phone.isNotBlank() && worker.phone.endsWith(session.phone.takeLast(10)))
            )

        store.update { current ->
            val exists = current.workers.any { it.id == worker.id }
            val nextWorkers = if (exists) current.workers.map { if (it.id == worker.id) worker else it }
            else listOf(worker) + current.workers
            val nextSession = if (isOwnWorker) {
                current.authSession?.copy(
                    name = worker.name,
                    phone = worker.phone,
                    category = worker.category,
                    location = worker.locality,
                    experience = worker.experienceYears.toString(),
                    services = worker.services.joinToString(", "),
                    about = worker.about
                )
            } else current.authSession
            current.copy(
                workers = nextWorkers,
                authSession = nextSession,
                userName = if (isOwnWorker) worker.name else current.userName
            )
        }

        _syncEvents.emit(SupabaseProfileSyncEvent.DirectoryWorkerUpdated(worker))
        if (isOwnWorker) {
            _syncEvents.emit(
                SupabaseProfileSyncEvent.WorkerUpdated(
                    workerId = worker.id,
                    name = worker.name,
                    phone = worker.phone,
                    category = worker.category,
                    locality = worker.locality,
                    experienceYears = worker.experienceYears,
                    servicesCsv = worker.services.joinToString(", "),
                    about = worker.about,
                    availableToday = worker.availableToday,
                    urgentToday = worker.urgentToday,
                    awayFrom = record["away_from"]?.jsonPrimitive?.contentOrNull,
                    awayUntil = worker.awayUntil
                )
            )
        }
        markSynced("Live update: ${worker.name}")
    }

    private suspend fun applyRealtimeAgencyRecord(record: JsonObject) {
        val agency = recordClient.parseAgencyRecord(record) ?: return
        val session = activeSession
        val rowUserId = record["user_id"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val isOwnAgency = session?.role == UserRole.AGENCY && (
            (activeAgencyId.isNotBlank() && agency.id == activeAgencyId) ||
                (session.userId.isNotBlank() && rowUserId == session.userId)
            )

        store.update { current ->
            val exists = current.agencies.any { it.id == agency.id }
            val nextAgencies = if (exists) current.agencies.map { if (it.id == agency.id) agency else it }
            else listOf(agency) + current.agencies
            val nextSession = if (isOwnAgency) {
                current.authSession?.copy(
                    name = agency.name,
                    phone = agency.phone.ifBlank { current.authSession.phone },
                    location = agency.serviceLocations.firstOrNull() ?: current.authSession.location
                )
            } else current.authSession
            current.copy(
                agencies = nextAgencies,
                authSession = nextSession,
                userName = if (isOwnAgency) agency.name else current.userName
            )
        }

        if (isOwnAgency) {
            _syncEvents.emit(SupabaseProfileSyncEvent.AgencyUpdated(agency))
        }
        markSynced("Live update: ${agency.name}")
    }


    private suspend fun persistWorkerLocally(
        session: AuthSession,
        workerId: String,
        name: String,
        phone: String,
        category: String,
        locality: String,
        expInt: Int,
        services: List<String>,
        about: String,
        availableToday: Boolean?,
        urgentToday: Boolean?
    ) {
        store.update { current ->
            current.copy(
                userName = name,
                authSession = session,
                workers = current.workers.map { w ->
                    if (w.id == workerId || (phone.isNotBlank() && w.phone.endsWith(phone.takeLast(10)))) {
                        w.copy(
                            name = name,
                            phone = phone.ifBlank { w.phone },
                            category = category,
                            locality = locality.ifBlank { w.locality },
                            experienceYears = expInt,
                            services = services,
                            about = about.ifBlank { w.about },
                            availableToday = availableToday ?: w.availableToday,
                            urgentToday = urgentToday ?: w.urgentToday
                        )
                    } else w
                }
            )
        }
    }

    private suspend fun persistAgencyLocally(session: AuthSession, agency: Agency) {
        store.update { current ->
            val exists = current.agencies.any { it.id == agency.id }
            val nextAgencies = if (exists) current.agencies.map { if (it.id == agency.id) agency else it }
            else listOf(agency) + current.agencies
            current.copy(userName = agency.name, authSession = session, agencies = nextAgencies)
        }
    }


    private fun markSynced(summary: String) {
        _syncStatus.update { current ->
            current.copy(
                connectionState = if (realtimeSocket.isSocketLive) RealtimeConnectionState.LIVE else RealtimeConnectionState.DISCONNECTED,
                lastSyncedAtMs = System.currentTimeMillis(),
                lastEventSummary = summary,
                lastError = null
            )
        }
    }

    private fun failOutcome(error: String): ProfileSaveOutcome {
        _syncStatus.update { it.copy(connectionState = RealtimeConnectionState.ERROR, lastError = error) }
        return ProfileSaveOutcome(ok = false, message = error)
    }
}
