package com.balaadithya123.app1.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    CUSTOMER,
    WORKER,
    AGENCY,
    SUPPLIER
}

@Serializable
data class AuthSession(
    val accessToken: String,
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val userId: String = "",
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val category: String = "",
    val location: String = "",
    val experience: String = "",
    val services: String = "",
    val about: String = "",
    val avatarUrl: String = ""
)

/**
 * One account record shared by every role on app and web (`public.user_profiles`).
 * The login email lives in Supabase Auth; [contactEmail] is display data and may
 * differ. [phoneVerified] is only ever set by the server after a real OTP check.
 */
@Serializable
data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val contactEmail: String = "",
    val addressLine1: String = "",
    val addressLine2: String = "",
    val area: String = "",
    val city: String = "",
    val state: String = "",
    val postalPincode: String = "",
    val phoneVerified: Boolean = false
) {
    val hasAddress: Boolean
        get() = addressLine1.isNotBlank() &&
            city.isNotBlank() &&
            state.isNotBlank() &&
            postalPincode.length == 6
}

@Serializable
enum class RateUnit(val label: String) {
    JOB("per job"),
    DAY("per day"),
    HOUR("per hour")
}

@Serializable
enum class JobStatus {
    PENDING,
    CONFIRMED,
    DECLINED,
    CANCELLED
}

@Serializable
data class Worker(
    val id: String,
    val name: String,
    val category: String,
    val locality: String,
    val experienceYears: Int,
    val rating: Double,
    val reviewsCount: Int,
    val verified: Boolean,
    val availableToday: Boolean,
    val urgentToday: Boolean = false,
    val awayUntil: String? = null,
    val phone: String,
    val dailyRate: Int,
    val about: String,
    val services: List<String>,
    val portfolioLabels: List<String> = emptyList(),
    // Account and address fields. Defaults keep previously stored workers loading unchanged.
    val email: String = "",
    val city: String = "",
    val addressLine1: String = "",
    val addressLine2: String = "",
    val state: String = "",
    val postalPincode: String = "",
    val phoneVerified: Boolean = false,
    val agencyName: String? = null,
    val trustFlagged: Boolean = false,
    val distanceKm: Double = 2.4,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val replyMinutes: Int = 10,
    val whatsappClicks7d: Int = 14,
    val confirmedJobs: Int = 18
)

@Serializable
data class Agency(
    val id: String,
    val name: String,
    val contactPersonName: String,
    val phone: String,
    val email: String,
    val location: String,
    val categories: List<String>,
    val serviceLocations: List<String>,
    val teamSizeBand: String,
    val verified: Boolean,
    val description: String,
    val agencyCode: String,
    val rating: Double = 4.8,
    val reviewsCount: Int = 0,
    val linkedWorkerIds: List<String> = emptyList(),
    val businessRegistrationNumber: String = "",
    val logoUrl: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    // Account and address fields; defaults keep existing saved agencies loading.
    val addressLine1: String = "",
    val addressLine2: String = "",
    val state: String = "",
    val postalPincode: String = "",
    val ownerUserId: String = ""
)

@Serializable
data class AgencyProject(
    val id: String,
    val title: String,
    val clientName: String,
    val workerName: String,
    val service: String,
    val location: String,
    val deadline: String,
    val status: String,
    val workerId: String = "",
    val clientPhone: String = ""
)

@Serializable
data class WorkerStats(
    val profileViewsTotal: Int = 0,
    val profileViewsThisWeek: Int = 0,
    val referralCode: String = "",
    val phoneVerified: Boolean = false,
    val workerId: String = "",
    val workerName: String = "",
    val category: String = "",
    val locality: String = "",
    val availableToday: Boolean = false,
    val urgentToday: Boolean = false,
    val awayFrom: String? = null,
    val awayUntil: String? = null,
    val phone: String = "",
    val about: String = "",
    val services: String = "",
    val experienceYears: Int = 0
)

@Serializable
data class WorkerAffiliation(
    val agencyId: String = "",
    val agencyName: String = "",
    val agencyCode: String = "",
    val agencyLocation: String = "",
    val agencyPhone: String = "",
    val verified: Boolean = false
)

@Serializable
data class WorkerPortfolioPhoto(
    val id: String,
    val url: String,
    val caption: String = "",
    val moderationStatus: String = "approved"
)

@Serializable
data class AgencyDashboardPayload(
    val agency: Agency? = null,
    val workers: List<Worker> = emptyList(),
    val callbacks: List<CallbackRequest> = emptyList(),
    val projects: List<AgencyProject> = emptyList()
)

@Serializable
data class CallbackRequest(
    val id: String,
    val workerId: String,
    val workerName: String,
    val clientName: String,
    val clientPhone: String,
    val serviceNeeded: String,
    val preferredTime: String,
    val notes: String = "",
    val status: String = "new",
    val customerAccountId: String = ""
)

@Serializable
data class SupplierProduct(
    val id: String,
    val name: String,
    val unit: String,
    val indicativePrice: Int?,
    val priceUpdatedAt: String?
)

@Serializable
data class Supplier(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val area: String,
    val city: String,
    val deliveryRadiusKm: Int,
    val servicePincodes: List<String>,
    val contactName: String,
    val phone: String,
    val rating: Double,
    val products: List<SupplierProduct>,
    val reviewsCount: Int = 0,
    // Account fields. Defaults keep previously stored suppliers loading unchanged.
    val email: String = "",
    val addressLine1: String = "",
    val addressLine2: String = "",
    val state: String = "",
    val postalPincode: String = "",
    val ownerUserId: String = "",
    val isVerified: Boolean = false
)

@Serializable
data class RatingReview(
    val id: String,
    val targetType: String,
    val targetId: String,
    val rating: Int,
    val feedback: String = "",
    val authorName: String = "Builderco customer",
    val createdAt: String = ""
)

@Serializable
data class HomeReminder(
    val id: String,
    val itemType: String,
    val label: String,
    val intervalMonths: Int,
    val lastServicedDate: String,
    val categorySlug: String
)

@Serializable
data class ServiceHistoryEntry(
    val id: String,
    val itemId: String,
    val itemLabel: String,
    val completedDate: String,
    val categorySlug: String,
    val note: String
)

@Serializable
data class MaintenanceCatalogItem(
    val itemType: String,
    val defaultLabel: String,
    val defaultIntervalMonths: Int,
    val categorySlug: String
)

@Serializable
data class WorkerRate(
    val id: String,
    val workerId: String,
    val category: String,
    val locality: String,
    val serviceLabel: String,
    val rateMin: Int,
    val rateMax: Int,
    val rateUnit: RateUnit
)

@Serializable
data class JobSlip(
    val id: String,
    val workerId: String,
    val workerName: String,
    val workerCategory: String,
    val serviceLabel: String,
    val description: String,
    val agreedRate: Int,
    val rateUnit: RateUnit,
    val advance: Int,
    val jobDate: String,
    val locality: String,
    val status: JobStatus,
    val claimToken: String
)

@Serializable
data class SavedWorkerEntry(
    val workerId: String,
    val personalNote: String = ""
)

@Serializable
data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val matchedWorkerIds: List<String> = emptyList(),
    val isFallbackNotice: Boolean = false
)

@Serializable
data class ExtractedWorkerProfile(
    val fullName: String = "",
    val serviceCategories: List<String> = emptyList(),
    val yearsExperience: Int = 0,
    val serviceArea: String = "",
    val languagesSpoken: List<String> = emptyList(),
    val availabilityNote: String = "",
    val rawTranscript: String = "",
    val confidenceFlags: List<String> = emptyList(),
    val isFallbackSample: Boolean = true
)

@Serializable
data class PortfolioScreeningItem(
    val id: String,
    val title: String,
    val workerName: String,
    val category: String,
    val localUriString: String? = null,
    val verdict: String,
    val suggestedCategory: String,
    val reasons: List<String>,
    val isStockPhoto: Boolean = false,
    val isDuplicateStyle: Boolean = false,
    val showsActualWork: Boolean = true,
    val imageQualityIssue: Boolean = false,
    val inappropriateContent: Boolean = false,
    val thirdPartyIdentifiable: Boolean = false,
    val adminOverridden: Boolean = false
)
