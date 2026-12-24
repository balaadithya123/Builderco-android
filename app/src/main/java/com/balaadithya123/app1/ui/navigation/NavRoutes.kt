package com.balaadithya123.app1.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
    // Customer / Public App Routes
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Bookings : AppRoute

    @Serializable
    data object Messages : AppRoute

    @Serializable
    data object MoreHub : AppRoute

    @Serializable
    data class Search(
    val category: String = "",
    val initialQuery: String = "",
    val showFilters: Boolean = false
) : AppRoute

    @Serializable
    data class WorkerProfile(val workerId: String) : AppRoute

    @Serializable
    data object SavedWorkers : AppRoute

    @Serializable
    data class Materials(val initialCategory: String = "All") : AppRoute

    @Serializable
    data class SupplierProfile(val supplierId: String, val pincode: String = "") : AppRoute

    @Serializable
    data object RateGuide : AppRoute

    @Serializable
    data object VoiceOnboarding : AppRoute

    @Serializable
    data object PortfolioScreener : AppRoute

    @Serializable
    data object RegisterRole : AppRoute

    @Serializable
    data class Login(val business: Boolean = false, val reason: String = "") : AppRoute

    // Dedicated Worker App Tabs & Screens
    @Serializable
    data object WorkerDashboard : AppRoute

    @Serializable
    data object WorkerLeads : AppRoute

    @Serializable
    data object WorkerPassbook : AppRoute

    @Serializable
    data object WorkerAccount : AppRoute

    // Dedicated Agency App Tabs & Screens
    @Serializable
    data object AgencyDashboard : AppRoute

    @Serializable
    data object AgencyTeam : AppRoute

    @Serializable
    data object AgencyProjects : AppRoute

    @Serializable
    data object AgencyAccount : AppRoute

    @Serializable
    data object AgencyProfile : AppRoute

    // Dedicated Supplier App Tabs & Screens
    @Serializable
    data object SupplierDashboard : AppRoute

    @Serializable
    data object SupplierCatalogue : AppRoute

    @Serializable
    data object SupplierQuotes : AppRoute

    @Serializable
    data object SupplierBusinessProfile : AppRoute
}

sealed interface VoiceNavRequest {
    val stamp: Long

    data class Route(val route: AppRoute, override val stamp: Long = System.currentTimeMillis()) : VoiceNavRequest
    data class Search(val query: String, val category: String, override val stamp: Long = System.currentTimeMillis()) : VoiceNavRequest
    data class WorkerProfile(val workerId: String, override val stamp: Long = System.currentTimeMillis()) : VoiceNavRequest
}
