package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String, rememberMe: Boolean, onSuccess: (UserRole) -> Unit) -> Unit,
    onSignUpCustomer: (name: String, phone: String, email: String, password: String, addressLine1: String, addressLine2: String, area: String, city: String, state: String, postalPincode: String, onSuccess: () -> Unit) -> Unit,
    onForgotPassword: (email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onSignedInRoute: (UserRole) -> Unit,
    onOpenRegisterWorkerOrAgency: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeTab by remember { mutableStateOf(0) } // 0 = Sign In, 1 = Customer Sign Up
    var email by remember(state.data.rememberedEmail) { mutableStateOf(state.data.rememberedEmail) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember(state.data.rememberMe) { mutableStateOf(state.data.rememberMe) }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var addressLine1 by remember { mutableStateOf("") }
    var addressLine2 by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var postalPin by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var resetNotice by remember { mutableStateOf<String?>(null) }
    var resetIsError by remember { mutableStateOf(false) }

    val signUpAddressError = ProfileValidation.addressError(addressLine1, area, city, stateName, postalPin)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { BuildercoBrandLogo() },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("login_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        BcAuthAccentRule()
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = BrandOrangeSoft
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.LockOpen,
                                            contentDescription = null,
                                            tint = BrandOrange
                                        )
                                    }
                                }
                                Text(
                                    text = "One login, any role",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            BcAuthHeading(
                                title = if (modeTab == 0) "Sign in to Builderco" else "Create Customer Account",
                                subtitle = if (modeTab == 0) {
                                    "Your Worker Dashboard, Agency Dashboard or Customer account loads automatically based on your login."
                                } else {
                                    "Sign up to save trusted workers, request callbacks and manage your home bookings."
                                }
                            )

                            BcAuthTabs(
                                labels = listOf("Sign In", "New Customer"),
                                selectedIndex = modeTab,
                                onSelect = { modeTab = it; formError = null; onClearError() },
                                tags = listOf("auth_mode_signin", "auth_mode_signup")
                            )

                            if (!state.authError.isNullOrBlank()) {
                                BcAuthNotice(message = state.authError, isError = true)
                            }

                            if (!formError.isNullOrBlank()) {
                                BcAuthNotice(message = formError!!, isError = true)
                            }

                            if (!resetNotice.isNullOrBlank()) {
                                BcAuthNotice(message = resetNotice!!, isError = resetIsError)
                            }

                            if (modeTab == 1) {
                                BcAuthField(
                                    label = "Full name",
                                    value = fullName,
                                    onValueChange = { fullName = it; onClearError() },
                                    tag = "signup_name_input"
                                )
                                BcAuthField(
                                    label = "10-digit phone (optional)",
                                    value = phone,
                                    onValueChange = { phone = it; onClearError() },
                                    keyboardType = KeyboardType.Phone,
                                    tag = "signup_phone_input"
                                )
                            }

                            BcAuthField(
                                label = "Email address",
                                value = email,
                                onValueChange = { email = it; onClearError() },
                                keyboardType = KeyboardType.Email,
                                tag = "login_email_input"
                            )

                            BcAuthField(
                                label = if (modeTab == 1) "Password (min 6 characters)" else "Password",
                                value = password,
                                onValueChange = { password = it; onClearError() },
                                isPassword = true,
                                showPassword = showPassword,
                                onTogglePassword = { showPassword = !showPassword },
                                tag = "login_password_input"
                            )

                            if (modeTab == 0) {
                                TextButton(
                                    onClick = {
                                        resetNotice = null
                                        onForgotPassword(email) { ok, message ->
                                            resetIsError = !ok
                                            resetNotice = message
                                        }
                                    },
                                    modifier = Modifier.testTag("login_forgot_password_button")
                                ) {
                                    Text(
                                        text = "Forgot password?",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandOrange
                                    )
                                }
                            }

                            if (modeTab == 1) {
                                BcAddressSection(
                                    addressLine1 = addressLine1,
                                    addressLine2 = addressLine2,
                                    area = area,
                                    city = city,
                                    state = stateName,
                                    postalPincode = postalPin,
                                    onAddressLine1Change = {
                                        addressLine1 = it
                                        formError = null
                                    },
                                    onAddressLine2Change = { addressLine2 = it },
                                    onAreaChange = {
                                        area = it
                                        formError = null
                                    },
                                    onCityChange = {
                                        city = it
                                        formError = null
                                    },
                                    onStateChange = {
                                        stateName = it
                                        formError = null
                                    },
                                    onPostalPincodeChange = {
                                        postalPin = it
                                        formError = null
                                    },
                                    testTagPrefix = "customer_address"
                                )
                            }

                            if (modeTab == 0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = rememberMe,
                                        onCheckedChange = { rememberMe = it },
                                        modifier = Modifier.testTag("remember_me_checkbox")
                                    )
                                    Text(
                                        text = "Remember my email",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            BcAuthPrimaryButton(
                                text = if (modeTab == 0) "Sign In" else "Create Account",
                                loading = state.authLoading,
                                tag = "login_submit_button",
                                onClick = {
                                    formError = null
                                    if (modeTab == 0) {
                                        onSignIn(email, password, rememberMe, onSignedInRoute)
                                    } else {
                                        when {
                                            fullName.isBlank() -> formError = "Add your name to continue."
                                            !ProfileValidation.isEmail(email) -> formError = "Add a valid email address."
                                            password.length < 6 -> formError = "Use a password of at least 6 characters."
                                            signUpAddressError != null -> formError = signUpAddressError
                                            else -> onSignUpCustomer(
                                                fullName,
                                                phone,
                                                email,
                                                password,
                                                addressLine1.trim(),
                                                addressLine2.trim(),
                                                area.trim(),
                                                city.trim(),
                                                stateName.trim(),
                                                postalPin.trim()
                                            ) {
                                                onSignedInRoute(UserRole.CUSTOMER)
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Are you a Trade Pro, Service Agency or Material Supplier?",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Create a dedicated Worker, Agency or Supplier login to manage your availability, callbacks, roster, projects, catalogue and quotes.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        BcAuthOutlineButton(
                            text = "Register Worker / Agency / Supplier Account",
                            tag = "login_register_pro_button",
                            onClick = onOpenRegisterWorkerOrAgency
                        )
                    }
                }
            }
        }
    }
}
