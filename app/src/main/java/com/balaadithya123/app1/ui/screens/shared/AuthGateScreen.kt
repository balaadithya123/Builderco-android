package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.balaadithya123.app1.data.model.AppLanguage
import com.balaadithya123.app1.data.model.SupplierProduct
import com.balaadithya123.app1.data.model.UserRole
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.*
import com.balaadithya123.app1.ui.theme.*

/**
 * Optional, dismissible Sign-In / Sign-Up popup shown over the app when unauthenticated.
 * Records users who sign in or register while still allowing guests to browse freely.
 */
@Composable
fun AuthPopupDialog(
    state: AppUiState,
    currentLanguage: AppLanguage,
    onOpenLanguagePicker: () -> Unit,
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String, rememberMe: Boolean, onSuccess: (UserRole) -> Unit) -> Unit,
    onSignUpCustomer: (name: String, phone: String, email: String, password: String, addressLine1: String, addressLine2: String, area: String, city: String, state: String, postalPincode: String, onSuccess: () -> Unit) -> Unit,
    onForgotPassword: (email: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onRegisterWorker: (name: String, category: String, locality: String, phone: String, experienceYears: Int, dailyRate: Int, agencyCode: String, email: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    onRegisterAgency: (name: String, contactPerson: String, phone: String, email: String, location: String, categories: List<String>, teamSizeBand: String, description: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    onRegisterSupplier: (name: String, category: String, description: String, addressLine1: String, addressLine2: String, area: String, city: String, state: String, postalPincode: String, pincodes: String, deliveryRadiusKm: Int, contactName: String, phone: String, email: String, password: String, products: List<SupplierProduct>) -> Unit,
    onDismiss: () -> Unit,
    reason: String? = null
) {
    var showRoleRegistration by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        if (showRoleRegistration) {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.background,
                shadowElevation = 0.dp
            ) {
                RegisterRoleScreen(
                    data = state.data,
                    onBack = { showRoleRegistration = false },
                    onRegisterWorker = onRegisterWorker,
                    onRegisterAgency = onRegisterAgency,
                    onRegisterSupplier = onRegisterSupplier
                )
            }
            return@Dialog
        }

        var modeTab by remember { mutableStateOf(0) } // 0 = Sign In, 1 = Create Account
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
        var confirmationNotice by remember { mutableStateOf<String?>(null) }
        var formError by remember { mutableStateOf<String?>(null) }
        var resetNotice by remember { mutableStateOf<String?>(null) }
        var resetIsError by remember { mutableStateOf(false) }

        val signUpAddressError = ProfileValidation.addressError(addressLine1, area, city, stateName, postalPin)

        Surface(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .imePadding(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuildercoBrandLogo()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LanguagePickerChip(
                                currentLanguage = currentLanguage,
                                onClick = onOpenLanguagePicker,
                                compact = true
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("gate_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close sign in",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    BcAuthHeading(
                        title = if (modeTab == 0) "Sign in to Builderco" else "Create your account",
                        subtitle = if (modeTab == 0) {
                            "Save your profile, track bookings and connect with trusted pros."
                        } else {
                            "Register your details to save bookings and connect with verified pros."
                        }
                    )

                    BcAuthTabs(
                        labels = listOf("Sign In", "Create Account"),
                        selectedIndex = modeTab,
                        onSelect = {
                            modeTab = it
                            confirmationNotice = null
                            formError = null
                            onClearError()
                        },
                        tags = listOf("gate_mode_signin", "gate_mode_signup")
                    )

                    if (!reason.isNullOrBlank()) {
                        Surface(
                            color = BrandOrangeSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Sign in to $reason",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (!state.authError.isNullOrBlank()) {
                        BcAuthNotice(message = state.authError, isError = true)
                    }

                    if (!confirmationNotice.isNullOrBlank()) {
                        BcAuthNotice(message = confirmationNotice!!)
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
                            tag = "gate_signup_name_input"
                        )
                        BcAuthField(
                            label = "10-digit phone number",
                            value = phone,
                            onValueChange = { phone = it; onClearError() },
                            keyboardType = KeyboardType.Phone,
                            tag = "gate_signup_phone_input"
                        )
                    }

                    BcAuthField(
                        label = "Email address",
                        value = email,
                        onValueChange = { email = it; onClearError() },
                        keyboardType = KeyboardType.Email,
                        tag = "gate_email_input"
                    )

                    BcAuthField(
                        label = if (modeTab == 1) "Password (min 6 characters)" else "Password",
                        value = password,
                        onValueChange = { password = it; onClearError() },
                        isPassword = true,
                        showPassword = showPassword,
                        onTogglePassword = { showPassword = !showPassword },
                        tag = "gate_password_input"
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
                            modifier = Modifier.testTag("gate_forgot_password_button")
                        ) {
                            Text(
                                text = "Forgot password?",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandOrange
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it }
                            )
                            Text(
                                text = "Remember my email",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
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

                    BcAuthPrimaryButton(
                        text = if (modeTab == 0) "Sign In" else "Create Account",
                        loading = state.authLoading,
                        tag = "gate_submit_button",
                        onClick = {
                            confirmationNotice = null
                            formError = null
                            if (modeTab == 0) {
                                onSignIn(email, password, rememberMe) { _ -> onDismiss() }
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
                                        confirmationNotice = "Account saved! Check your inbox if confirmation is needed, or sign in."
                                        modeTab = 0
                                    }
                                }
                            }
                        }
                    )

                    BcAuthOutlineButton(
                        text = "Register as Worker / Agency / Supplier",
                        tag = "gate_register_pro_button",
                        onClick = { showRoleRegistration = true }
                    )
                }
            }
        }
    }
}
