package com.balaadithya123.app1.ui.navigation

import com.balaadithya123.app1.ui.theme.BuilderTheme
import com.balaadithya123.app1.ui.design.BuilderBackground
import androidx.navigation.NavDestination
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import com.balaadithya123.app1.ui.design.LocalBarClearance
import com.balaadithya123.app1.ui.design.LocalBackdrop
import com.balaadithya123.app1.ui.design.rememberBackdrop
import com.balaadithya123.app1.ui.design.recordBackdrop
import androidx.compose.foundation.background
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.balaadithya123.app1.ui.*
import com.balaadithya123.app1.ui.components.AgencyBottomNavBar
import com.balaadithya123.app1.ui.components.BuildercoSnackbarHost
import com.balaadithya123.app1.ui.components.SupplierBottomNavBar
import com.balaadithya123.app1.ui.components.WorkerBottomNavBar
import com.balaadithya123.app1.ui.screens.agency.*
import com.balaadithya123.app1.ui.screens.customer.*
import com.balaadithya123.app1.ui.screens.shared.*
import com.balaadithya123.app1.ui.screens.supplier.*
import com.balaadithya123.app1.ui.screens.worker.*

@Composable
fun WorkerAppShell(
    state: AppUiState,
    vm: AppViewModel,
    snackbarHostState: SnackbarHostState,
    pendingVoiceNav: VoiceNavRequest? = null,
    onConsumeVoiceNav: () -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination

    LaunchedEffect(pendingVoiceNav) {
        when (pendingVoiceNav) {
            is VoiceNavRequest.Route -> {
                navController.navigate(pendingVoiceNav.route)
                onConsumeVoiceNav()
            }
            is VoiceNavRequest.Search, is VoiceNavRequest.WorkerProfile -> onConsumeVoiceNav()
            null -> Unit
        }
    }

    val currentTopRoute: AppRoute? = when {
        dest == null -> AppRoute.WorkerDashboard
        dest.hasRoute<AppRoute.WorkerDashboard>() -> AppRoute.WorkerDashboard
        dest.hasRoute<AppRoute.WorkerLeads>() -> AppRoute.WorkerLeads
        dest.hasRoute<AppRoute.WorkerPassbook>() -> AppRoute.WorkerPassbook
        dest.hasRoute<AppRoute.WorkerAccount>() -> AppRoute.WorkerAccount
        else -> null
    }

    val navigateWorkerTab: (AppRoute) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(AppRoute.WorkerDashboard) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val leadsBadge = remember(state.workerCallbacks, state.workerProjects) {
        state.workerCallbacks.count { it.status == "new" } + state.workerProjects.count { it.status != "completed" }
    }

    val backdrop = rememberBackdrop()
    val reduced = BuilderTheme.reducedMotion
    CompositionLocalProvider(LocalBackdrop provides backdrop) {
    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentTopRoute != null) {
                WorkerBottomNavBar(
                    currentRoute = currentTopRoute,
                    leadsCount = leadsBadge,
                    onNavigate = navigateWorkerTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .recordBackdrop(backdrop)
        ) {
            BuilderBackground {}
            CompositionLocalProvider(LocalBarClearance provides innerPadding.calculateBottomPadding()) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.WorkerDashboard,
                enterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                exitTransition = { roleExit(initialState.destination, targetState.destination, reduced) },
                popEnterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                popExitTransition = { roleExit(initialState.destination, targetState.destination, reduced) }
            ) {
                composable<AppRoute.WorkerDashboard> {
                    WorkerDashboardScreen(
                        state = state,
                        onRefresh = vm::refreshWorkerDashboard,
                        onToggleAvailability = vm::toggleWorkerAvailability,
                        onSetAwayWindow = vm::setWorkerAwayWindow,
                        onUploadPortfolioPhoto = { uri -> vm.uploadWorkerPortfolioPhoto(context, uri) },
                        onDeletePortfolioPhoto = vm::deleteWorkerPortfolioPhoto,
                        onJoinAgency = vm::joinAgencyByCode,
                        onLeaveAgency = vm::leaveCurrentAgency,
                        onUpdateProjectStatus = vm::updateWorkerProjectStatus,
                        onOpenLeads = { navigateWorkerTab(AppRoute.WorkerLeads) },
                        onOpenRates = { navigateWorkerTab(AppRoute.WorkerPassbook) },
                        onOpenPassbook = { navigateWorkerTab(AppRoute.WorkerPassbook) },
                        onOpenAccountEdit = { navigateWorkerTab(AppRoute.WorkerAccount) }
                    )
                }

                composable<AppRoute.WorkerPassbook> {
                    WorkerPassbookScreen(
                        state = state,
                        onRefresh = vm::refreshWorkerPassbook,
                        onCreateJobSlip = vm::createWorkerPassbookJob,
                        onCancelJobSlip = vm::cancelWorkerPassbookJob,
                        onSaveRates = vm::saveWorkerPassbookRates
                    )
                }

                composable<AppRoute.WorkerLeads> {
                    WorkerLeadsScreen(
                        state = state,
                        onRefresh = vm::refreshWorkerDashboard,
                        onUpdateCallbackStatus = vm::updateCallbackStatus,
                        onDeleteCallback = vm::deleteWorkerCallback,
                        onUpdateProjectStatus = vm::updateWorkerProjectStatus
                    )
                }

                composable<AppRoute.WorkerPassbook> {
                    WorkerPassbookScreen(
                        state = state,
                        onRefresh = vm::refreshWorkerPassbook,
                        onCreateJobSlip = vm::createWorkerPassbookJob,
                        onCancelJobSlip = vm::cancelWorkerPassbookJob,
                        onSaveRates = vm::saveWorkerPassbookRates
                    )
                }

                composable<AppRoute.WorkerAccount> {
                    WorkerAccountScreen(
                        state = state,
                        onSaveProfile = vm::saveWorkerProfile,
                        onToggleTheme = vm::toggleDarkMode,
                        onSignOut = vm::signOut,
                        onNavigate = { route -> navController.navigate(route) },
                        onOpenRates = { navigateWorkerTab(AppRoute.WorkerPassbook) },
                        onVerifyPhone = vm::startPhoneVerification
                    )
                }

                composable<AppRoute.PortfolioScreener> {
                    PortfolioScreenerScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onScreenPhoto = vm::screenPortfolioPhoto,
                        onAdminOverride = vm::overridePortfolioVerdict
                    )
                }

                composable<AppRoute.RateGuide> {
                    RateGuideScreen(
                        data = state.data,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.Materials> { entry ->
                    val args = entry.toRoute<AppRoute.Materials>()
                    MaterialsScreen(
                        data = state.data,
                        initialCategory = args.initialCategory,
                        onBack = { navController.popBackStack() },
                        onAddSupplier = vm::registerSupplier
                    )
                }
            }
            }
        }
    }
    }
}

@Composable
fun AgencyAppShell(
    state: AppUiState,
    vm: AppViewModel,
    snackbarHostState: SnackbarHostState,
    pendingVoiceNav: VoiceNavRequest? = null,
    onConsumeVoiceNav: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination

    LaunchedEffect(pendingVoiceNav) {
        when (pendingVoiceNav) {
            is VoiceNavRequest.Route -> {
                navController.navigate(pendingVoiceNav.route)
                onConsumeVoiceNav()
            }
            is VoiceNavRequest.Search, is VoiceNavRequest.WorkerProfile -> onConsumeVoiceNav()
            null -> Unit
        }
    }

    val currentTopRoute: AppRoute? = when {
        dest == null -> AppRoute.AgencyDashboard
        dest.hasRoute<AppRoute.AgencyDashboard>() -> AppRoute.AgencyDashboard
        dest.hasRoute<AppRoute.AgencyTeam>() -> AppRoute.AgencyTeam
        dest.hasRoute<AppRoute.AgencyProjects>() -> AppRoute.AgencyProjects
        dest.hasRoute<AppRoute.AgencyAccount>() -> AppRoute.AgencyAccount
        dest.hasRoute<AppRoute.AgencyProfile>() -> AppRoute.AgencyProfile
        else -> null
    }

    val navigateAgencyTab: (AppRoute) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(AppRoute.AgencyDashboard) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val callbacksBadge = remember(state.agencyDashboard.callbacks) {
        state.agencyDashboard.callbacks.count { it.status == "new" }
    }

    val backdrop = rememberBackdrop()
    val reduced = BuilderTheme.reducedMotion
    CompositionLocalProvider(LocalBackdrop provides backdrop) {
    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentTopRoute != null) {
                AgencyBottomNavBar(
                    currentRoute = currentTopRoute,
                    callbacksCount = callbacksBadge,
                    onNavigate = navigateAgencyTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .recordBackdrop(backdrop)
        ) {
            BuilderBackground {}
            CompositionLocalProvider(LocalBarClearance provides innerPadding.calculateBottomPadding()) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.AgencyDashboard,
                enterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                exitTransition = { roleExit(initialState.destination, targetState.destination, reduced) },
                popEnterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                popExitTransition = { roleExit(initialState.destination, targetState.destination, reduced) }
            ) {
                composable<AppRoute.AgencyDashboard> {
                    AgencyDashboardScreen(
                        state = state,
                        onRefresh = vm::refreshAgencyDashboard,
                        onOpenTeam = { navigateAgencyTab(AppRoute.AgencyTeam) },
                        onOpenProjects = { navigateAgencyTab(AppRoute.AgencyProjects) },
                        onOpenLeads = { navigateAgencyTab(AppRoute.AgencyAccount) },
                        onOpenProfile = { navigateAgencyTab(AppRoute.AgencyProfile) }
                    )
                }

                composable<AppRoute.AgencyTeam> {
                    AgencyTeamScreen(
                        state = state,
                        onRefresh = vm::refreshAgencyDashboard,
                        onRemoveWorker = vm::removeWorkerFromAgency
                    )
                }

                composable<AppRoute.AgencyProjects> {
                    AgencyProjectsScreen(
                        state = state,
                        onRefresh = vm::refreshAgencyDashboard,
                        onCreateProject = vm::createAgencyProject,
                        onDeleteProject = vm::deleteAgencyProject
                    )
                }

                composable<AppRoute.AgencyAccount> {
                    AgencyAccountScreen(
                        state = state,
                        onRefresh = vm::refreshAgencyDashboard,
                        onUpdateCallbackStatus = vm::updateAgencyCallbackStatus,
                        onSaveAgencyProfile = vm::saveAgencyProfile,
                        onToggleTheme = vm::toggleDarkMode,
                        onSignOut = vm::signOut,
                        onVerifyPhone = vm::startPhoneVerification
                    )
                }

                composable<AppRoute.AgencyProfile> {
                    AgencyAccountScreen(
                        state = state,
                        onRefresh = vm::refreshAgencyDashboard,
                        onUpdateCallbackStatus = vm::updateAgencyCallbackStatus,
                        onSaveAgencyProfile = vm::saveAgencyProfile,
                        onToggleTheme = vm::toggleDarkMode,
                        onSignOut = vm::signOut,
                        onVerifyPhone = vm::startPhoneVerification,
                        section = AgencyAccountSection.Profile
                    )
                }
            }
            }
        }
    }
    }
}

@Composable
fun SupplierAppShell(
    state: AppUiState,
    vm: AppViewModel,
    snackbarHostState: SnackbarHostState,
    pendingVoiceNav: VoiceNavRequest? = null,
    onConsumeVoiceNav: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination

    LaunchedEffect(pendingVoiceNav) {
        when (pendingVoiceNav) {
            is VoiceNavRequest.Route -> {
                navController.navigate(pendingVoiceNav.route)
                onConsumeVoiceNav()
            }
            is VoiceNavRequest.Search, is VoiceNavRequest.WorkerProfile -> onConsumeVoiceNav()
            null -> Unit
        }
    }

    val currentTopRoute: AppRoute? = when {
        dest == null -> AppRoute.SupplierDashboard
        dest.hasRoute<AppRoute.SupplierDashboard>() -> AppRoute.SupplierDashboard
        dest.hasRoute<AppRoute.SupplierCatalogue>() -> AppRoute.SupplierCatalogue
        dest.hasRoute<AppRoute.SupplierQuotes>() -> AppRoute.SupplierQuotes
        dest.hasRoute<AppRoute.SupplierBusinessProfile>() -> AppRoute.SupplierBusinessProfile
        else -> null
    }

    val navigateSupplierTab: (AppRoute) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(AppRoute.SupplierDashboard) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val backdrop = rememberBackdrop()
    val reduced = BuilderTheme.reducedMotion
    CompositionLocalProvider(LocalBackdrop provides backdrop) {
    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentTopRoute != null) {
                SupplierBottomNavBar(
                    currentRoute = currentTopRoute,
                    newQuotesCount = 0,
                    onNavigate = navigateSupplierTab
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .recordBackdrop(backdrop)
        ) {
            BuilderBackground {}
            CompositionLocalProvider(LocalBarClearance provides innerPadding.calculateBottomPadding()) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.SupplierDashboard,
                enterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                exitTransition = { roleExit(initialState.destination, targetState.destination, reduced) },
                popEnterTransition = { roleEnter(initialState.destination, targetState.destination, reduced) },
                popExitTransition = { roleExit(initialState.destination, targetState.destination, reduced) }
            ) {
                composable<AppRoute.SupplierDashboard> {
                    SupplierDashboardScreen(
                        state = state,
                        onRefresh = {},
                        onNavigate = navigateSupplierTab
                    )
                }

                composable<AppRoute.SupplierCatalogue> {
                    SupplierCatalogueScreen(
                        state = state,
                        onRefresh = {},
                        onSaveProduct = vm::saveSupplierProduct,
                        onDeleteProduct = vm::deleteSupplierProduct
                    )
                }

                composable<AppRoute.SupplierQuotes> {
                    SupplierQuotesScreen(
                        state = state,
                        onRefresh = {}
                    )
                }

                composable<AppRoute.SupplierBusinessProfile> {
                    SupplierBusinessProfileScreen(
                        state = state,
                        onSignOut = vm::signOut,
                        onVerifyPhone = vm::startPhoneVerification,
                        onSaveProfile = vm::saveSupplierProfile
                    )
                }
            }
            }
        }
    }
    }
}

/** Left-to-right order of the tabs, so a page slides in from the side its tab is on. */
private fun roleTabIndex(d: NavDestination): Int? = when {
    d.hasRoute<AppRoute.WorkerDashboard>() || d.hasRoute<AppRoute.AgencyDashboard>() || d.hasRoute<AppRoute.SupplierDashboard>() -> 0
    d.hasRoute<AppRoute.WorkerLeads>() || d.hasRoute<AppRoute.AgencyTeam>() || d.hasRoute<AppRoute.SupplierCatalogue>() -> 1
    d.hasRoute<AppRoute.WorkerPassbook>() || d.hasRoute<AppRoute.AgencyProjects>() || d.hasRoute<AppRoute.SupplierQuotes>() -> 2
    d.hasRoute<AppRoute.WorkerAccount>() || d.hasRoute<AppRoute.AgencyAccount>() || d.hasRoute<AppRoute.SupplierBusinessProfile>() -> 3
    d.hasRoute<AppRoute.AgencyProfile>() -> 4
    else -> null
}

private fun roleDirection(from: NavDestination, to: NavDestination): Int {
    val a = roleTabIndex(from)
    val b = roleTabIndex(to)
    return if (a != null && b != null && b < a) -1 else 1
}

private fun roleEnter(from: NavDestination, to: NavDestination, reduced: Boolean): EnterTransition {
    if (reduced) return fadeIn(tween(120))
    val direction = roleDirection(from, to)
    return slideInHorizontally(tween(320)) { it / 5 * direction } + fadeIn(tween(240))
}

private fun roleExit(from: NavDestination, to: NavDestination, reduced: Boolean): ExitTransition {
    if (reduced) return fadeOut(tween(90))
    val direction = roleDirection(from, to)
    return slideOutHorizontally(tween(320)) { -it / 5 * direction } + fadeOut(tween(140))
}
