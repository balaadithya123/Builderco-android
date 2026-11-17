package com.balaadithya123.app1.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.balaadithya123.app1.ui.*
import com.balaadithya123.app1.ui.components.AgencyBottomNavBar
import com.balaadithya123.app1.ui.components.BuildercoSnackbarHost
import com.balaadithya123.app1.ui.components.WorkerBottomNavBar
import com.balaadithya123.app1.ui.screens.*
import com.balaadithya123.app1.ui.theme.BrandOrange

@Composable
fun WorkerAppShell(
    state: AppUiState,
    vm: AppViewModel,
    snackbarHostState: SnackbarHostState,
    isExpanded: Boolean,
    pendingVoiceNav: VoiceNavRequest? = null,
    onConsumeVoiceNav: () -> Unit = {}
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current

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

    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!isExpanded && currentTopRoute != null) {
                WorkerBottomNavBar(
                    currentRoute = currentTopRoute,
                    leadsCount = leadsBadge,
                    onNavigate = navigateWorkerTab
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded && currentTopRoute != null) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.WorkerDashboard,
                        onClick = { navigateWorkerTab(AppRoute.WorkerDashboard) },
                        icon = { Icon(Icons.Rounded.Dashboard, contentDescription = s.navDashboard) },
                        label = { Text(s.navDashboard) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.WorkerLeads,
                        onClick = { navigateWorkerTab(AppRoute.WorkerLeads) },
                        icon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = s.navLeads) },
                        label = { Text(s.navLeads) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.WorkerPassbook,
                        onClick = { navigateWorkerTab(AppRoute.WorkerPassbook) },
                        icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = s.navPassbook) },
                        label = { Text(s.navPassbook) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.WorkerAccount,
                        onClick = { navigateWorkerTab(AppRoute.WorkerAccount) },
                        icon = { Icon(Icons.Rounded.Person, contentDescription = s.navProfile) },
                        label = { Text(s.navProfile) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(bottom = if (!isExpanded && currentTopRoute != null) innerPadding.calculateBottomPadding() else 0.dp)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.WorkerDashboard,
                    enterTransition = { fadeIn(animationSpec = tween(150)) },
                    exitTransition = { fadeOut(animationSpec = tween(120)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(150)) },
                    popExitTransition = { fadeOut(animationSpec = tween(120)) }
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
                            onOpenPassbook = { navigateWorkerTab(AppRoute.WorkerPassbook) },
                            onOpenAccountEdit = { navigateWorkerTab(AppRoute.WorkerAccount) }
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
                            onNavigate = { route -> navController.navigate(route) }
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

                    composable<AppRoute.Materials> {
                        MaterialsScreen(
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onAddSupplier = vm::registerSupplier
                        )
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
    isExpanded: Boolean,
    pendingVoiceNav: VoiceNavRequest? = null,
    onConsumeVoiceNav: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current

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

    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!isExpanded && currentTopRoute != null) {
                AgencyBottomNavBar(
                    currentRoute = currentTopRoute,
                    callbacksCount = callbacksBadge,
                    onNavigate = navigateAgencyTab
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded && currentTopRoute != null) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.AgencyDashboard,
                        onClick = { navigateAgencyTab(AppRoute.AgencyDashboard) },
                        icon = { Icon(Icons.Rounded.Apartment, contentDescription = s.navOverview) },
                        label = { Text(s.navOverview) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.AgencyTeam,
                        onClick = { navigateAgencyTab(AppRoute.AgencyTeam) },
                        icon = { Icon(Icons.Rounded.Groups, contentDescription = s.navTeam) },
                        label = { Text(s.navTeam) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.AgencyProjects,
                        onClick = { navigateAgencyTab(AppRoute.AgencyProjects) },
                        icon = { Icon(Icons.Rounded.Assignment, contentDescription = s.navProjects) },
                        label = { Text(s.navProjects) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.AgencyAccount,
                        onClick = { navigateAgencyTab(AppRoute.AgencyAccount) },
                        icon = { Icon(Icons.Rounded.Inbox, contentDescription = s.navLeads) },
                        label = { Text(s.navLeads) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(bottom = if (!isExpanded && currentTopRoute != null) innerPadding.calculateBottomPadding() else 0.dp)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.AgencyDashboard,
                    enterTransition = { fadeIn(animationSpec = tween(150)) },
                    exitTransition = { fadeOut(animationSpec = tween(120)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(150)) },
                    popExitTransition = { fadeOut(animationSpec = tween(120)) }
                ) {
                    composable<AppRoute.AgencyDashboard> {
                        AgencyDashboardScreen(
                            state = state,
                            onRefresh = vm::refreshAgencyDashboard,
                            onOpenTeam = { navigateAgencyTab(AppRoute.AgencyTeam) },
                            onOpenProjects = { navigateAgencyTab(AppRoute.AgencyProjects) },
                            onOpenLeads = { navigateAgencyTab(AppRoute.AgencyAccount) }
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
                            onSignOut = vm::signOut
                        )
                    }
                }
            }
        }
    }
}
