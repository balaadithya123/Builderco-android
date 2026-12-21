package com.balaadithya123.app1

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
            val darkTheme = state.data.darkMode ?: false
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
                CompositionLocalProvider(LocalAppStrings provides appStrings) {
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
    var dismissedAuthPopup by remember { mutableStateOf(false) }
    var authReason by remember { mutableStateOf<String?>(null) }
    var pendingAuthAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val isSignedIn = state.data.authSession != null
    val contactGate = remember(isSignedIn) {
        ContactGate(isSignedIn = isSignedIn) { reason, action ->
            authReason = reason
            pendingAuthAction = action
            dismissedAuthPopup = false
        }
    }

    LaunchedEffect(state.data.authSession) {
        if (state.data.authSession != null) {
            dismissedAuthPopup = false
            authReason = null
            pendingAuthAction?.invoke()
            pendingAuthAction = null
        }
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
                    onConsumeVoiceNav = { pendingVoiceNav = null }
                )
            }
        }

        if (state.data.authSession == null && !dismissedAuthPopup) {
            AuthPopupDialog(
                state = state,
                currentLanguage = currentLanguage,
                reason = authReason,
                onOpenLanguagePicker = { showLanguageDialog = true },
                onClearError = vm::clearAuthError,
                onSignIn = vm::signIn,
                onSignUpCustomer = vm::signUpCustomer,
                onForgotPassword = vm::requestPasswordReset,
                onRegisterWorker = vm::registerWorker,
                onRegisterAgency = vm::registerAgency,
                onRegisterSupplier = vm::registerSupplierAccount,
                onDismiss = {
                    dismissedAuthPopup = true
                    pendingAuthAction = null
                    authReason = null
                }
            )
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
    onConsumeVoiceNav: () -> Unit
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
                        showBadge = true,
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
                            onOpenMaterials = { category ->
                                navController.navigate(AppRoute.Materials(initialCategory = category))
                            },
                            onToggleSaveWorker = vm::toggleSavedWorker,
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
                            onNavigate = { route -> navController.navigate(route) },
                            onVerifyPhone = vm::startPhoneVerification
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
                            onToggleSaveWorker = vm::toggleSavedWorker,
                            onAddRating = vm::addRating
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
                            onRemoveSaved = vm::toggleSavedWorker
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

                    composable<AppRoute.Login> {
                        com.balaadithya123.app1.ui.design.auth.SignInScreen(
                            onCodeSent = { email ->
                                navController.navigate(AppRoute.VerifyCode(email))
                            },
                            onGoogle = { /* enabled only once GOOGLE_WEB_CLIENT_ID is configured */ },
                            googleEnabled = BuildConfig.GOOGLE_SIGNIN_ENABLED
                        )
                    }

                    composable<AppRoute.VerifyCode> { entry ->
                        val args = entry.toRoute<AppRoute.VerifyCode>()
                        com.balaadithya123.app1.ui.design.auth.VerifyCodeScreen(
                            email = args.email,
                            onBack = { navController.popBackStack() },
                            onChangeEmail = { navController.popBackStack() },
                            onVerified = { email ->
                                vm.signInWithVerifiedEmailCode(email) {
                                    navController.navigate(AppRoute.Home) {
                                        popUpTo(AppRoute.Home) { inclusive = true }
                                    }
                                }
                            }
                        )
                }
            }
        }
    }
}

