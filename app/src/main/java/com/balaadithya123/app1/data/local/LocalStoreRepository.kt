package com.balaadithya123.app1.data.local

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.domain.*
import com.balaadithya123.app1.data.seed.*
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.appDataStore by preferencesDataStore(name = "builderco_local_store")

@Serializable
data class PersistedAppData(
    val vercelBaseUrl: String = "",
    val selectedLocation: String = "Chennai",
    val darkMode: Boolean? = null,
    val appLanguageCode: String = "en",
    val activeRole: UserRole = UserRole.CUSTOMER,
    val userName: String = "Guest User",
    val savedWorkers: List<SavedWorkerEntry> = listOf(SavedWorkerEntry("w1", "Quick wiring response")),
    val recentlyViewedIds: List<String> = listOf("w1", "w2"),
    val workers: List<Worker> = SeedDirectory.workers,
    val agencies: List<Agency> = SeedDirectory.agencies,
    val suppliers: List<Supplier> = SeedDirectory.suppliers,
    val reminders: List<HomeReminder> = SeedDirectory.defaultReminders,
    val serviceHistory: List<ServiceHistoryEntry> = emptyList(),
    val rates: List<WorkerRate> = SeedDirectory.defaultRates,
    val jobSlips: List<JobSlip> = SeedDirectory.defaultJobSlips,
    val callbacks: List<CallbackRequest> = SeedDirectory.defaultCallbacks,
    val projects: List<AgencyProject> = SeedDirectory.defaultProjects,
    val ratingReviews: List<RatingReview> = emptyList(),
    val authSession: AuthSession? = null,
    val userProfile: UserProfile? = null,
    val rememberMe: Boolean = false,
    val rememberedEmail: String = ""
)

fun UserRole.toPreferenceLabel(): String = when (this) {
    UserRole.CUSTOMER -> "Customer"
    UserRole.WORKER -> "Worker"
    UserRole.AGENCY -> "Agency"
    UserRole.SUPPLIER -> "Supplier"
}

fun parseUserRolePreference(raw: String?): UserRole = when (raw?.trim()?.lowercase()) {
    "worker" -> UserRole.WORKER
    "agency" -> UserRole.AGENCY
    "supplier" -> UserRole.SUPPLIER
    else -> UserRole.CUSTOMER
}

class LocalStoreRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateJsonKey = stringPreferencesKey("persisted_app_data_v1")
    private val userRoleKey = stringPreferencesKey("user_role_preference")

    // Raw JSON and parsed value held in one immutable holder so a reader can never observe
    // a partially-updated pair (which previously returned stale data under contention).
    private data class CachedState(val raw: String?, val data: PersistedAppData)

    @Volatile
    private var cache: CachedState = CachedState(null, PersistedAppData())

    /**
     * Older installs persisted a copy of the seed suppliers, including mismatched
     * city pincodes (Chennai depots listing Bengaluru pins and vice versa). Known
     * seed ids are refreshed from [SeedDirectory]; anything the user added is kept.
     */
    private fun reconcileSeedSuppliers(data: PersistedAppData): PersistedAppData {
        val seedById = SeedDirectory.suppliers.associateBy { it.id }
        if (data.suppliers.none { seedById.containsKey(it.id) }) return data
        val reconciled = data.suppliers.map { seedById[it.id] ?: it }
        return if (reconciled == data.suppliers) data else data.copy(suppliers = reconciled)
    }

    private fun decodeOrCached(raw: String?): PersistedAppData {
        if (raw.isNullOrBlank()) return PersistedAppData()
        val current = cache
        if (raw == current.raw) return current.data
        val decoded = runCatching { json.decodeFromString<PersistedAppData>(raw) }
            .getOrElse { PersistedAppData() }
            .let(::reconcileSeedSuppliers)
        cache = CachedState(raw, decoded)
        return decoded
    }

    val dataFlow: Flow<PersistedAppData> = context.appDataStore.data
        .map { prefs -> decodeOrCached(prefs[stateJsonKey]) }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val userRoleFlow: Flow<UserRole> = context.appDataStore.data
        .map { prefs ->
            val explicitRole = prefs[userRoleKey]
            if (!explicitRole.isNullOrBlank()) {
                parseUserRolePreference(explicitRole)
            } else {
                val parsed = decodeOrCached(prefs[stateJsonKey])
                parsed.authSession?.role ?: parsed.activeRole
            }
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    suspend fun loadInitial(): PersistedAppData = dataFlow.first()

    suspend fun getSavedUserRole(): UserRole = userRoleFlow.first()

    suspend fun saveUserRole(role: UserRole) {
        context.appDataStore.edit { prefs ->
            prefs[userRoleKey] = role.toPreferenceLabel()
            val current = decodeOrCached(prefs[stateJsonKey])
            if (current.activeRole != role) {
                val updated = current.copy(activeRole = role)
                val encoded = json.encodeToString(updated)
                cache = CachedState(encoded, updated)
                prefs[stateJsonKey] = encoded
            }
        }
    }

    suspend fun update(transform: (PersistedAppData) -> PersistedAppData) {
        context.appDataStore.edit { prefs ->
            val current = decodeOrCached(prefs[stateJsonKey])
            val updated = transform(current)
            val encoded = json.encodeToString(updated)
            cache = CachedState(encoded, updated)
            prefs[stateJsonKey] = encoded
            prefs[userRoleKey] = updated.activeRole.toPreferenceLabel()
        }
    }
}
