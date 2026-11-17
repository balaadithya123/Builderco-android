package com.balaadithya123.app1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.balaadithya123.app1.data.AppLanguage
import com.balaadithya123.app1.data.HomeRemindersLogic
import com.balaadithya123.app1.data.LocalFallbackAiRepository
import com.balaadithya123.app1.data.LocalStoreRepository
import com.balaadithya123.app1.data.SupabaseRepository
import com.balaadithya123.app1.data.UserRole
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.AppViewModel
import com.balaadithya123.app1.ui.saveCustomerProfile
import com.balaadithya123.app1.ui.components.BuildercoBrandLogo
import com.balaadithya123.app1.ui.components.BuildercoSnackbarHost
import com.balaadithya123.app1.ui.components.LanguageSelectionDialog
import com.balaadithya123.app1.ui.components.MobileBottomNavBar
import com.balaadithya123.app1.ui.components.VoiceAssistantCallSheet
import com.balaadithya123.app1.ui.i18n.GlobalAssistantActions
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.i18n.stringsForLanguage
import com.balaadithya123.app1.ui.navigation.AgencyAppShell
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.navigation.VoiceNavRequest
import com.balaadithya123.app1.ui.navigation.WorkerAppShell
import com.balaadithya123.app1.ui.screens.*
import com.balaadithya123.app1.ui.theme.BrandOrange
import com.balaadithya123.app1.ui.theme.LocalWorkerTheme
import com.balaadithya123.app1.voice.VoiceActionCallbacks

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = LocalStoreRepository(applicationContext)
        val aiRepo = LocalFallbackAiRepository()
        val supabaseRepo = SupabaseRepository(store)

        setContent {
            val vm: AppViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return AppViewModel(store, aiRepo, supabaseRepo) as T
                    }
                }
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = state.data.darkMode ?: systemDark
            val appStrings = remember(state.data.appLanguageCode) {
                stringsForLanguage(state.data.appLanguageCode)
            }

            LocalWorkerTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalAppStrings provides appStrings) {
                    BuildercoAppRoot(state = state, vm = vm)
                }
            }
        }
    }
}

@Composable
private fun BuildercoAppRoot(
    state: AppUiState,
    vm: AppViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showVoiceAssistant by remember { mutableStateOf(false) }
    var pendingVoiceNav by remember { mutableStateOf<VoiceNavRequest?>(null) }
    val currentLanguage = remember(state.data.appLanguageCode) {
        AppLanguage.fromCode(state.data.appLanguageCode)
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    if (!state.sessionInitialized) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BuildercoBrandLogo()
                Spacer(modifier = Modifier.height(18.dp))
                CircularProgressIndicator(color = BrandOrange, strokeWidth = 3.dp)
            }
        }
        return
    }

    val globalActions = remember {
        GlobalAssistantActions(
            onOpenLanguagePicker = { showLanguageDialog = true },
            onOpenVoiceAssistant = { showVoiceAssistant = true }
        )
    }

    val voiceCallbacks = remember(state.activeRolePreference) {
        VoiceActionCallbacks(
            onSwitchLanguage = { lang -> vm.setAppLanguage(lang) },
            onToggleDarkMode = { isSysDark -> vm.toggleDarkMode(isSysDark) },
            onSearchWorkers = { query, cat ->
                pendingVoiceNav = VoiceNavRequest.Search(query = query, category = cat)
            },
            onOpenWorkerProfile = { workerId ->
                pendingVoiceNav = VoiceNavRequest.WorkerProfile(workerId)
            },
            onAddReminder = { title, cat, freq ->
                vm.addReminder(
                    itemType = cat.lowercase().replace(" ", "_"),
                    label = title,
                    intervalMonths = (freq / 30).coerceAtLeast(1),
                    lastServicedDate = java.time.LocalDate.now().toString(),
                    categorySlug = cat.lowercase()
                )
            },
            onToggleWorkerAvailability = { workerId, avail, urgent ->
                vm.toggleWorkerAvailability(workerId, avail, urgent)
            },
            onUpdateProjectStatus = { projId, st ->
                vm.updateWorkerProjectStatus(projId, st)
            },
            onNavigateRoute = { route ->
                pendingVoiceNav = VoiceNavRequest.Route(route)
            }
        )
    }

    // Role-based navigation driven directly by the DataStore user_role_preference ('Customer', 'Worker', 'Agency')
    val activeShellRole = state.activeRolePreference

    CompositionLocalProvider(LocalGlobalAssistantActions provides globalActions) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            key(activeShellRole) {
                when (activeShellRole) {
                    UserRole.WORKER -> WorkerAppShell(
                        state = state,
                        vm = vm,
                        snackbarHostState = snackbarHostState,
                        isExpanded = isExpanded,
                        pendingVoiceNav = pendingVoiceNav,
                        onConsumeVoiceNav = { pendingVoiceNav = null }
                    )

                    UserRole.AGENCY -> AgencyAppShell(
                        state = state,
                        vm = vm,
                        snackbarHostState = snackbarHostState,
                        isExpanded = isExpanded,
                        pendingVoiceNav = pendingVoiceNav,
                        onConsumeVoiceNav = { pendingVoiceNav = null }
                    )

                    UserRole.CUSTOMER -> CustomerAppShell(
                        state = state,
                        vm = vm,
                        snackbarHostState = snackbarHostState,
                        isExpanded = isExpanded,
                        pendingVoiceNav = pendingVoiceNav,
                        onConsumeVoiceNav = { pendingVoiceNav = null }
                    )
                }
            }
        }

        if (showLanguageDialog) {
            LanguageSelectionDialog(
                currentLanguage = currentLanguage,
                onSelectLanguage = vm::setAppLanguage,
                onDismiss = { showLanguageDialog = false }
            )
        }

        if (showVoiceAssistant) {
            VoiceAssistantCallSheet(
                state = state,
                currentLanguage = currentLanguage,
                callbacks = voiceCallbacks,
                onDismiss = { showVoiceAssistant = false }
            )
        }
    }
}

@Composable
private fun CustomerAppShell(
    state: AppUiState,
    vm: AppViewModel,
    snackbarHostState: SnackbarHostState,
    isExpanded: Boolean,
    pendingVoiceNav: VoiceNavRequest?,
    onConsumeVoiceNav: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination
    val s = LocalAppStrings.current

    LaunchedEffect(pendingVoiceNav) {
        when (pendingVoiceNav) {
            is VoiceNavRequest.Search -> {
                navController.navigate(AppRoute.Search(category = pendingVoiceNav.category, initialQuery = pendingVoiceNav.query))
                onConsumeVoiceNav()
            }
            is VoiceNavRequest.WorkerProfile -> {
                navController.navigate(AppRoute.WorkerProfile(pendingVoiceNav.workerId))
                onConsumeVoiceNav()
            }
            is VoiceNavRequest.Route -> {
                navController.navigate(pendingVoiceNav.route)
                onConsumeVoiceNav()
            }
            null -> Unit
        }
    }

    val currentTopRoute: AppRoute? = when {
        dest == null -> AppRoute.Home
        dest.hasRoute<AppRoute.Home>() -> AppRoute.Home
        dest.hasRoute<AppRoute.Bookings>() -> AppRoute.Bookings
        dest.hasRoute<AppRoute.Messages>() -> AppRoute.Messages
        dest.hasRoute<AppRoute.MoreHub>() -> AppRoute.MoreHub
        else -> null
    }

    val dueReminderCount = remember(state.data.reminders) {
        HomeRemindersLogic.splitReminders(state.data.reminders).first.size
    }

    val navigateTopLevel: (AppRoute) -> Unit = { target ->
        navController.navigate(target) {
            popUpTo(AppRoute.Home) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!isExpanded && currentTopRoute != null) {
                MobileBottomNavBar(
                    currentRoute = currentTopRoute,
                    dueReminderCount = dueReminderCount,
                    onNavigate = navigateTopLevel
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded && currentTopRoute != null) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    Spacer(modifier = Modifier.height(16.dp))
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.Home,
                        onClick = { navigateTopLevel(AppRoute.Home) },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = s.navHome) },
                        label = { Text(s.navHome) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.Bookings,
                        onClick = { navigateTopLevel(AppRoute.Bookings) },
                        icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = s.navBookings) },
                        label = { Text(s.navBookings) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.Messages,
                        onClick = { navigateTopLevel(AppRoute.Messages) },
                        icon = { Icon(Icons.Rounded.ChatBubble, contentDescription = s.navMessages) },
                        label = { Text(s.navMessages) },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = BrandOrange, selectedTextColor = BrandOrange)
                    )
                    NavigationRailItem(
                        selected = currentTopRoute == AppRoute.MoreHub,
                        onClick = { navigateTopLevel(AppRoute.MoreHub) },
                        icon = { Icon(Icons.Rounded.MoreHoriz, contentDescription = s.navMore) },
                        label = { Text(s.navMore) },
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
                    startDestination = AppRoute.Home,
                    enterTransition = { fadeIn(animationSpec = tween(150)) },
                    exitTransition = { fadeOut(animationSpec = tween(120)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(150)) },
                    popExitTransition = { fadeOut(animationSpec = tween(120)) }
                ) {
                    composable<AppRoute.Home> {
                        HomeScreen(
                            data = state.data,
                            onLocationSelected = vm::setLocation,
                            onSearchSubmit = { query, cat ->
                                navController.navigate(AppRoute.Search(category = cat, initialQuery = query))
                            },
                            onOpenWorkerProfile = { workerId ->
                                navController.navigate(AppRoute.WorkerProfile(workerId))
                            },
                            onOpenProfileHub = {
                                if (state.data.authSession == null) {
                                    navController.navigate(AppRoute.Login)
                                } else {
                                    navigateTopLevel(AppRoute.MoreHub)
                                }
                            },
                            onOpenTrustedPortal = { navController.navigate(AppRoute.RegisterRole) },
                            onOpenMoreServices = { navigateTopLevel(AppRoute.MoreHub) }
                        )
                    }

                    composable<AppRoute.Bookings> {
                        BookingsScreen(
                            data = state.data,
                            onAddReminder = vm::addReminder,
                            onMarkReminderDone = vm::markReminderDoneToday,
                            onDeleteReminder = vm::deleteReminder,
                            onFindProsForCategory = { cat ->
                                navController.navigate(AppRoute.Search(category = cat, initialQuery = ""))
                            },
                            onAddJobSlip = vm::addJobSlip,
                            onRespondSlip = vm::respondToJobSlip,
                            onAddRate = vm::addWorkerRate
                        )
                    }

                    composable<AppRoute.Messages> {
                        MessagesScreen(
                            state = state,
                            onSendChat = vm::sendConciergeChat,
                            onResetChat = vm::resetConciergeChat,
                            onOpenWorkerProfile = { workerId ->
                                navController.navigate(AppRoute.WorkerProfile(workerId))
                            },
                            onCreateCallback = vm::createCallbackRequest,
                            onUpdateCallbackStatus = vm::updateCallbackStatus
                        )
                    }

                    composable<AppRoute.MoreHub> {
                        MoreHubScreen(
                            data = state.data,
                            onSaveCustomerProfile = vm::saveCustomerProfile,
                            onToggleTheme = vm::toggleDarkMode,
                            onSignOut = vm::signOut,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }

                    composable<AppRoute.Search> { entry ->
                        val args = entry.toRoute<AppRoute.Search>()
                        SearchScreen(
                            data = state.data,
                            initialCategory = args.category,
                            initialQuery = args.initialQuery,
                            onBack = { navController.popBackStack() },
                            onOpenWorkerProfile = { workerId ->
                                navController.navigate(AppRoute.WorkerProfile(workerId))
                            },
                            onOpenRateGuide = { navController.navigate(AppRoute.RateGuide) }
                        )
                    }

                    composable<AppRoute.WorkerProfile> { entry ->
                        val args = entry.toRoute<AppRoute.WorkerProfile>()
                        WorkerProfileScreen(
                            workerId = args.workerId,
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onToggleSave = vm::toggleSavedWorker,
                            onUpdateNote = vm::updateSavedWorkerNote,
                            onRequestCallback = vm::createCallbackRequest,
                            onRecordView = vm::recordWorkerView
                        )
                    }

                    composable<AppRoute.SavedWorkers> {
                        SavedWorkersScreen(
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onOpenWorkerProfile = { workerId ->
                                navController.navigate(AppRoute.WorkerProfile(workerId))
                            },
                            onUpdateNote = vm::updateSavedWorkerNote,
                            onRemoveSaved = vm::toggleSavedWorker
                        )
                    }

                    composable<AppRoute.Materials> {
                        MaterialsScreen(
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onAddSupplier = vm::registerSupplier
                        )
                    }

                    composable<AppRoute.RateGuide> {
                        RateGuideScreen(
                            data = state.data,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<AppRoute.VoiceOnboarding> {
                        VoiceOnboardingScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onExtractProfile = vm::extractVoiceProfile,
                            onSaveExtractedWorker = { name, cat, loc, phone, exp, rate, code ->
                                vm.registerWorker(name, cat, loc, phone, exp, rate, code)
                            }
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

                    composable<AppRoute.RegisterRole> {
                        RegisterRoleScreen(
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onRegisterWorker = vm::registerWorker,
                            onRegisterAgency = vm::registerAgency,
                            onRegisterSupplier = vm::registerSupplier
                        )
                    }

                    composable<AppRoute.Login> {
                        LoginScreen(
                            state = state,
                            onBack = { navController.popBackStack() },
                            onClearError = vm::clearAuthError,
                            onSignIn = vm::signIn,
                            onSignUpCustomer = vm::signUpCustomer,
                            onSignedInRoute = { role ->
                                // Worker and Agency roles automatically swap via DataStore activeRolePreference to WorkerDashboard / AgencyDashboard.
                                if (role == UserRole.CUSTOMER) {
                                    navController.navigate(AppRoute.Home) {
                                        popUpTo(AppRoute.Home) { inclusive = true }
                                    }
                                }
                            },
                            onOpenRegisterWorkerOrAgency = {
                                navController.navigate(AppRoute.RegisterRole) {
                                    popUpTo(AppRoute.Login) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
