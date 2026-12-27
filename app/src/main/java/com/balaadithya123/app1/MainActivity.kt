package com.balaadithya123.app1

import com.balaadithya123.app1.data.remote.GoogleSignIn
import com.balaadithya123.app1.data.remote.GoogleSignInResult
import com.balaadithya123.app1.ui.design.recordBackdrop
import kotlinx.coroutines.launch
import androidx.navigation.NavDestination
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarDuration
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.EnterTransition
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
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
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.data.domain.HomeRemindersLogic
import com.balaadithya123.app1.data.remote.LocalFallbackAiRepository
import com.balaadithya123.app1.data.local.LocalStoreRepository
import com.balaadithya123.app1.data.remote.SupabaseRepository
import com.balaadithya123.app1.data.model.UserRole
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.AppViewModel
import com.balaadithya123.app1.ui.saveCustomerProfile
import com.balaadithya123.app1.ui.components.BuildercoSnackbarHost
import com.balaadithya123.app1.ui.components.BcHomeSkeleton
import com.balaadithya123.app1.ui.components.ContactGate
import com.balaadithya123.app1.ui.components.LanguageSelectionDialog
import com.balaadithya123.app1.ui.components.LocalContactGate
import com.balaadithya123.app1.ui.components.MobileBottomNavBar
import com.balaadithya123.app1.ui.components.PhoneOtpDialog
import com.balaadithya123.app1.ui.components.VoiceAssistantCallSheet
import com.balaadithya123.app1.ui.i18n.GlobalAssistantActions
import com.balaadithya123.app1.ui.i18n.LocalAppStrings
import com.balaadithya123.app1.ui.i18n.LocalGlobalAssistantActions
import com.balaadithya123.app1.ui.i18n.stringsForLanguage
import com.balaadithya123.app1.ui.navigation.AgencyAppShell
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.navigation.SupplierAppShell
import com.balaadithya123.app1.ui.navigation.VoiceNavRequest
import com.balaadithya123.app1.ui.navigation.WorkerAppShell
import com.balaadithya123.app1.ui.screens.agency.*
import com.balaadithya123.app1.ui.screens.customer.*
import com.balaadithya123.app1.ui.screens.shared.*
import com.balaadithya123.app1.ui.screens.supplier.*
import com.balaadithya123.app1.ui.screens.worker.*
import com.balaadithya123.app1.ui.theme.BrandOrange
import com.balaadithya123.app1.ui.theme.LocalWorkerTheme
import com.balaadithya123.app1.ui.theme.*
import com.balaadithya123.app1.voice.VoiceActionCallbacks

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Stop the system painting a light scrim over the navigation-bar inset:
        // the floating island is the only thing that should sit at the bottom.
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }
        hideNavigationBar()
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
            // null means Auto: follow the phone.
            val darkTheme = state.data.darkMode ?: isSystemInDarkTheme()
            SideEffect {
                androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightStatusBars = !darkTheme
                androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
                    .isAppearanceLightNavigationBars = !darkTheme
            }
            val appStrings = remember(state.data.appLanguageCode) {
                stringsForLanguage(state.data.appLanguageCode)
            }

            LocalWorkerTheme(darkTheme = darkTheme) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                CompositionLocalProvider(
                    LocalAppStrings provides appStrings,
                    com.balaadithya123.app1.ui.design.LocalThemeControl provides
                        com.balaadithya123.app1.ui.design.ThemeControl(state.data.darkMode, vm::setThemeMode)
                ) {
                    BuildercoAppRoot(state = state, vm = vm)
                }
                }
            }
        }
    }

    /**
     * One UI puts its taskbar in the navigation-bar inset and paints a solid
     * strip there, outside the app window, so no Compose colour can hide it.
     * Hiding the navigation bar drops that strip: the floating island becomes
     * the only thing at the bottom, and a swipe from the edge still summons the
     * system controls temporarily.
     */
    private fun hideNavigationBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideNavigationBar()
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
            BcHomeSkeleton()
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
    var authReason by remember { mutableStateOf<String?>(null) }
    var pendingAuthAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val isSignedIn = state.data.authSession != null
    val contactGate = remember(isSignedIn) {
        ContactGate(isSignedIn = isSignedIn) { reason, action ->
            authReason = reason
            pendingAuthAction = action
        }
    }

    LaunchedEffect(state.data.authSession) {
        if (state.data.authSession != null) {
            authReason = null
            pendingAuthAction?.invoke()
            pendingAuthAction = null
        }
    }

    // Removes the fake email-code session an earlier build could create.
    LaunchedEffect(state.data.authSession?.accessToken) {
        if (state.data.authSession?.accessToken == "demo-email-code") vm.signOut()
    }

    CompositionLocalProvider(
        LocalGlobalAssistantActions provides globalActions,
        LocalContactGate provides contactGate
    ) {
        key(activeShellRole) {
            when (activeShellRole) {
                UserRole.WORKER -> WorkerAppShell(
                    state = state,
                    vm = vm,
                    snackbarHostState = snackbarHostState,
                    pendingVoiceNav = pendingVoiceNav,
                    onConsumeVoiceNav = { pendingVoiceNav = null }
                )

                UserRole.AGENCY -> AgencyAppShell(
                    state = state,
                    vm = vm,
                    snackbarHostState = snackbarHostState,
                    pendingVoiceNav = pendingVoiceNav,
                    onConsumeVoiceNav = { pendingVoiceNav = null }
                )

                UserRole.SUPPLIER -> SupplierAppShell(
                    state = state,
                    vm = vm,
                    snackbarHostState = snackbarHostState,
                    pendingVoiceNav = pendingVoiceNav,
                    onConsumeVoiceNav = { pendingVoiceNav = null }
                )

                UserRole.CUSTOMER -> CustomerAppShell(
                    state = state,
                    vm = vm,
                    snackbarHostState = snackbarHostState,
                    pendingVoiceNav = pendingVoiceNav,
                    onConsumeVoiceNav = { pendingVoiceNav = null },
                    authRequest = authReason,
                    onAuthRequestShown = { authReason = null },
                    onAuthAbandoned = { pendingAuthAction = null }
                )
            }
        }

        state.phoneVerificationPhone?.let { phoneNumber ->
            PhoneOtpDialog(
                phone = phoneNumber,
                onDismiss = vm::dismissPhoneVerification,
                onSendOtp = vm::requestPhoneOtp,
                onConfirmOtp = vm::confirmPhoneOtp,
                onVerified = {
                    vm.dismissPhoneVerification()
                    vm.refreshProfile()
                }
            )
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
    pendingVoiceNav: VoiceNavRequest?,
    onConsumeVoiceNav: () -> Unit,
    authRequest: String?,
    onAuthRequestShown: () -> Unit,
    onAuthAbandoned: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val dest = backStackEntry?.destination
    val s = LocalAppStrings.current
    val globalActionsNav = LocalGlobalAssistantActions.current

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

    // A guest tapped something that needs an account.
    LaunchedEffect(authRequest) {
        if (authRequest != null) {
            navController.navigate(AppRoute.Login(reason = authRequest)) { launchSingleTop = true }
            onAuthRequestShown()
        }
    }

    // Removing a saved pro can be undone.
    val scope = rememberCoroutineScope()
    val toggleSave: (String) -> Unit = { workerId ->
        val saved = state.data.savedWorkers
        val index = saved.indexOfFirst { it.workerId == workerId }
        val removed = saved.getOrNull(index)
        vm.toggleSavedWorker(workerId)
        if (removed != null) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = "Removed from saved pros",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) vm.restoreSavedWorker(removed, index)
            }
        }
    }

    val reducedMotion = com.balaadithya123.app1.ui.theme.BuilderTheme.reducedMotion
    val backdrop = com.balaadithya123.app1.ui.design.rememberBackdrop()

    CompositionLocalProvider(com.balaadithya123.app1.ui.design.LocalBackdrop provides backdrop) {
    Scaffold(
        snackbarHost = { BuildercoSnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentTopRoute != null) {
                val dimens = com.balaadithya123.app1.ui.theme.BuilderTheme.dimens
                val navItems = listOf(
                    com.balaadithya123.app1.ui.design.BuilderNavItem(
                        label = androidx.compose.ui.res.stringResource(R.string.nav_home),
                        iconRes = if (currentTopRoute == AppRoute.Home) R.drawable.ph_house_fill else R.drawable.ph_house_regular,
                        selected = currentTopRoute == AppRoute.Home,
                        onClick = { navigateTopLevel(AppRoute.Home) }
                    ),
                    com.balaadithya123.app1.ui.design.BuilderNavItem(
                        label = androidx.compose.ui.res.stringResource(R.string.nav_bookings),
                        iconRes = if (currentTopRoute == AppRoute.Bookings) R.drawable.ph_calendar_blank_fill else R.drawable.ph_calendar_blank_regular,
                        selected = currentTopRoute == AppRoute.Bookings,
                        showBadge = dueReminderCount > 0,
                        onClick = { navigateTopLevel(AppRoute.Bookings) }
                    ),
                    com.balaadithya123.app1.ui.design.BuilderNavItem(
                        label = androidx.compose.ui.res.stringResource(R.string.nav_chat),
                        iconRes = if (currentTopRoute == AppRoute.Messages) R.drawable.ph_chat_circle_fill else R.drawable.ph_chat_circle_regular,
                        selected = currentTopRoute == AppRoute.Messages,
                        onClick = { navigateTopLevel(AppRoute.Messages) }
                    ),
                    com.balaadithya123.app1.ui.design.BuilderNavItem(
                        label = androidx.compose.ui.res.stringResource(R.string.nav_more),
                        iconRes = R.drawable.ph_dots_three_regular,
                        selected = currentTopRoute == AppRoute.MoreHub,
                        onClick = { navigateTopLevel(AppRoute.MoreHub) }
                    )
                )
                com.balaadithya123.app1.ui.design.GlassNavBar(
                    items = navItems,
                    onOrbClick = { globalActionsNav.onOpenVoiceAssistant() },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = dimens.navBottomInset)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                // The glass bar blurs what is recorded here.
                .recordBackdrop(backdrop)
                .background(MaterialTheme.colorScheme.background)
        ) {
                CompositionLocalProvider(
                    com.balaadithya123.app1.ui.design.LocalBarClearance provides
                        innerPadding.calculateBottomPadding()
                ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoute.Home,
                    enterTransition = {
                        tabSlideIn(initialState.destination, targetState.destination, false, reducedMotion)
                    },
                    exitTransition = {
                        tabSlideOut(initialState.destination, targetState.destination, false, reducedMotion)
                    },
                    popEnterTransition = {
                        tabSlideIn(initialState.destination, targetState.destination, true, reducedMotion)
                    },
                    popExitTransition = {
                        tabSlideOut(initialState.destination, targetState.destination, true, reducedMotion)
                    }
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
                                    navController.navigate(AppRoute.Login())
                                } else {
                                    navigateTopLevel(AppRoute.MoreHub)
                                }
                            },
                            onOpenMaterials = { category ->
                                navController.navigate(AppRoute.Materials(initialCategory = category))
                            },
                            onToggleSaveWorker = toggleSave,
                            onOpenFilters = { query ->
                                navController.navigate(
                                    AppRoute.Search(
                                        category = "",
                                        initialQuery = query,
                                        showFilters = true
                                    )
                                )
                            }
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
                            onNavigate = { route ->
                                if (route == AppRoute.Bookings) {
                                    navigateTopLevel(route)
                                } else {
                                    navController.navigate(route)
                                }
                            },
                            onVerifyPhone = vm::startPhoneVerification,
                            onDeleteAccount = vm::deleteAccount,
                            onChangePassword = vm::changePassword,
                            onSignOutAllDevices = vm::signOutAllDevices
                        )
                    }

                    composable<AppRoute.Search> { entry ->
                        val args = entry.toRoute<AppRoute.Search>()
                        SearchScreen(
                            data = state.data,
                            initialCategory = args.category,
                            initialQuery = args.initialQuery,
                            initialShowFilters = args.showFilters,
                            onBack = { navController.popBackStack() },
                            onOpenWorkerProfile = { workerId ->
                                navController.navigate(AppRoute.WorkerProfile(workerId))
                            },
                            onOpenRateGuide = { navController.navigate(AppRoute.RateGuide) },
                            onToggleSaveWorker = toggleSave,
                            onAddRating = vm::addRating
                        )
                    }

                    composable<AppRoute.WorkerProfile> { entry ->
                        val args = entry.toRoute<AppRoute.WorkerProfile>()
                        WorkerProfileScreen(
                            workerId = args.workerId,
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onToggleSave = toggleSave,
                            onUpdateNote = vm::updateSavedWorkerNote,
                            onRequestCallback = vm::createCallbackRequest,
                            onRecordView = vm::recordWorkerView,
                            onAddRating = vm::addRating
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
                            onRemoveSaved = toggleSave
                        )
                    }

                    composable<AppRoute.Materials> { entry ->
                        val args = entry.toRoute<AppRoute.Materials>()
                        MaterialsScreen(
                            data = state.data,
                            initialCategory = args.initialCategory,
                            onBack = { navController.popBackStack() },
                            onAddSupplier = vm::registerSupplier,
                            onOpenSupplier = { supplierId, pincode ->
                                navController.navigate(AppRoute.SupplierProfile(supplierId, pincode))
                            }
                        )
                    }

                    composable<AppRoute.SupplierProfile> { entry ->
                        val args = entry.toRoute<AppRoute.SupplierProfile>()
                        SupplierProfileScreen(
                            supplierId = args.supplierId,
                            pincode = args.pincode,
                            data = state.data,
                            onBack = { navController.popBackStack() },
                            onAddRating = vm::addRating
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
                            onSaveExtractedWorker = { _, _, _, _, _, _, _ ->
                                // A worker account now requires a login, so hand the user to
                                // the registration flow instead of creating a local draft.
                                navController.navigate(AppRoute.RegisterRole)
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
                            onRegisterSupplier = vm::registerSupplierAccount
                        )
                    }

                    composable<AppRoute.Login> { entry ->
                        val args = entry.toRoute<AppRoute.Login>()
                        // Close the screen once signed in; forget the pending tap if left without.
                        LaunchedEffect(state.data.authSession) {
                            if (state.data.authSession != null) navController.popBackStack()
                        }
                        val signedIn by rememberUpdatedState(state.data.authSession != null)
                        DisposableEffect(Unit) {
                            onDispose { if (!signedIn) onAuthAbandoned() }
                        }
                        val activityContext = androidx.compose.ui.platform.LocalContext.current
                        val googleScope = rememberCoroutineScope()
                        var googleBusy by remember { mutableStateOf(false) }
                        com.balaadithya123.app1.ui.design.auth.SignInScreen(
                            business = args.business,
                            reason = args.reason,
                            initialEmail = state.data.rememberedEmail,
                            initialRemember = state.data.rememberMe,
                            loading = state.authLoading || googleBusy,
                            error = state.authError,
                            onClearError = vm::clearAuthError,
                            onSignIn = { email, password, keep -> vm.signIn(email, password, keep) {} },
                            onSignUp = { form ->
                                vm.signUpCustomer(
                                    form.name,
                                    form.phone,
                                    form.email,
                                    form.password,
                                    form.addressLine1,
                                    form.addressLine2,
                                    form.area,
                                    form.city,
                                    form.state,
                                    form.pincode
                                ) {}
                            },
                            onForgotPassword = vm::requestPasswordReset,
                            onRegisterBusiness = { navController.navigate(AppRoute.RegisterRole) },
                            onGoogle = {
                                if (!googleBusy) {
                                    googleBusy = true
                                    googleScope.launch {
                                        try {
                                            when (val result = GoogleSignIn.request(activityContext)) {
                                                is GoogleSignInResult.Success ->
                                                    vm.signInWithGoogle(result.idToken, result.rawNonce)
                                                is GoogleSignInResult.Failure -> vm.showAuthError(result.message)
                                                GoogleSignInResult.Cancelled -> Unit
                                            }
                                        } finally {
                                            googleBusy = false
                                        }
                                    }
                                }
                            },
                            googleEnabled = BuildConfig.GOOGLE_SIGNIN_ENABLED,
                            onBack = { navController.popBackStack() }
                        )
                    }
            }
                }
        }
    }
    }
}


/** Position of a bottom-bar tab, or null for pushed screens. */
private fun tabIndex(destination: NavDestination): Int? = when {
    destination.hasRoute<AppRoute.Home>() -> 0
    destination.hasRoute<AppRoute.Bookings>() -> 1
    destination.hasRoute<AppRoute.Messages>() -> 2
    destination.hasRoute<AppRoute.MoreHub>() -> 3
    else -> null
}

/** +1 moves in from the right, -1 from the left, matching where the user is going. */
private fun slideDirection(from: NavDestination, to: NavDestination, pop: Boolean): Int {
    val a = tabIndex(from)
    val b = tabIndex(to)
    return when {
        a != null && b != null -> if (b > a) 1 else -1
        pop -> -1
        else -> 1
    }
}

private fun tabSlideIn(from: NavDestination, to: NavDestination, pop: Boolean, reduced: Boolean): EnterTransition {
    if (reduced) return fadeIn(tween(120))
    val direction = slideDirection(from, to, pop)
    return slideInHorizontally(tween(300)) { it / 5 * direction } + fadeIn(tween(220))
}

private fun tabSlideOut(from: NavDestination, to: NavDestination, pop: Boolean, reduced: Boolean): ExitTransition {
    if (reduced) return fadeOut(tween(90))
    val direction = slideDirection(from, to, pop)
    return slideOutHorizontally(tween(300)) { -it / 5 * direction } + fadeOut(tween(150))
}
