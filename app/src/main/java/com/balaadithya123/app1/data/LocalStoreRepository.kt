package com.balaadithya123.app1.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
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
    val authSession: AuthSession? = null,
    val rememberMe: Boolean = false,
    val rememberedEmail: String = ""
)

fun UserRole.toPreferenceLabel(): String = when (this) {
    UserRole.CUSTOMER -> "Customer"
    UserRole.WORKER -> "Worker"
    UserRole.AGENCY -> "Agency"
}

fun parseUserRolePreference(raw: String?): UserRole = when (raw?.trim()?.lowercase()) {
    "worker" -> UserRole.WORKER
    "agency" -> UserRole.AGENCY
    else -> UserRole.CUSTOMER
}

class LocalStoreRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateJsonKey = stringPreferencesKey("persisted_app_data_v1")
    private val userRoleKey = stringPreferencesKey("user_role_preference")

    val dataFlow: Flow<PersistedAppData> = context.appDataStore.data.map { prefs ->
        val raw = prefs[stateJsonKey]
        if (raw.isNullOrBlank()) {
            PersistedAppData()
        } else {
            runCatching { json.decodeFromString<PersistedAppData>(raw) }
                .getOrElse { PersistedAppData() }
        }
    }

    val userRoleFlow: Flow<UserRole> = context.appDataStore.data.map { prefs ->
        val explicitRole = prefs[userRoleKey]
        if (!explicitRole.isNullOrBlank()) {
            parseUserRolePreference(explicitRole)
        } else {
            val raw = prefs[stateJsonKey]
            val parsed = if (!raw.isNullOrBlank()) {
                runCatching { json.decodeFromString<PersistedAppData>(raw) }.getOrNull()
            } else null
            parsed?.authSession?.role ?: parsed?.activeRole ?: UserRole.CUSTOMER
        }
    }

    suspend fun loadInitial(): PersistedAppData = dataFlow.first()

    suspend fun getSavedUserRole(): UserRole = userRoleFlow.first()

    suspend fun saveUserRole(role: UserRole) {
        context.appDataStore.edit { prefs ->
            prefs[userRoleKey] = role.toPreferenceLabel()
            val current = prefs[stateJsonKey]?.let {
                runCatching { json.decodeFromString<PersistedAppData>(it) }.getOrNull()
            } ?: PersistedAppData()
            prefs[stateJsonKey] = json.encodeToString(current.copy(activeRole = role))
        }
    }

    suspend fun update(transform: (PersistedAppData) -> PersistedAppData) {
        context.appDataStore.edit { prefs ->
            val current = prefs[stateJsonKey]?.let {
                runCatching { json.decodeFromString<PersistedAppData>(it) }.getOrNull()
            } ?: PersistedAppData()
            val updated = transform(current)
            prefs[stateJsonKey] = json.encodeToString(updated)
            prefs[userRoleKey] = updated.activeRole.toPreferenceLabel()
        }
    }
}
