package com.balaadithya123.app1.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.balaadithya123.app1.data.AppLanguage
import com.balaadithya123.app1.data.UserRole
import com.balaadithya123.app1.ui.AppUiState
import com.balaadithya123.app1.ui.components.BuildercoBrandLogo
import com.balaadithya123.app1.ui.components.LanguagePickerChip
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
    onSignUpCustomer: (name: String, phone: String, email: String, password: String, onSuccess: () -> Unit) -> Unit,
    onRegisterWorker: (name: String, category: String, locality: String, phone: String, exp: Int, rate: Int, agencyCode: String, email: String, password: String) -> Unit,
    onRegisterAgency: (name: String, contact: String, phone: String, email: String, location: String, categories: List<String>, band: String, desc: String, password: String) -> Unit,
    onRegisterSupplier: (String, String, String, String, String, String, String, String, String, Int?) -> Unit,
    onDismiss: () -> Unit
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
                shadowElevation = 18.dp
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
        var confirmationNotice by remember { mutableStateOf<String?>(null) }

        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 18.dp,
            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (modeTab == 0) "Sign in to Builderco" else "Create your account",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = if (modeTab == 0) {
                            "Sign in to save your profile, track bookings, and connect with trusted pros—or continue as a guest."
                        } else {
                            "Register your details to save bookings and connect with verified pros."
                        },
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = modeTab == 0,
                        onClick = {
                            modeTab = 0
                            confirmationNotice = null
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("gate_mode_signin")
                    ) { Text("Sign In") }
                    SegmentedButton(
                        selected = modeTab == 1,
                        onClick = {
                            modeTab = 1
                            confirmationNotice = null
                            onClearError()
                        },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("gate_mode_signup")
                    ) { Text("Create Account") }
                }

                if (!state.authError.isNullOrBlank()) {
                    Surface(
                        color = DangerRose.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRose.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = DangerRose, modifier = Modifier.size(18.dp))
                            Text(state.authError, color = DangerRose, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                if (!confirmationNotice.isNullOrBlank()) {
                    Surface(
                        color = VerifiedEmerald.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(18.dp))
                            Text(confirmationNotice!!, color = VerifiedEmerald, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                if (modeTab == 1) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; onClearError() },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("gate_signup_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; onClearError() },
                        label = { Text("10-digit Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("gate_signup_phone_input")
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; onClearError() },
                    label = { Text("Email Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("gate_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; onClearError() },
                    label = { Text(if (modeTab == 1) "Password (min 6 chars)" else "Password") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("gate_password_input")
                )

                if (modeTab == 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it }
                        )
                        Text("Remember my email", fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = {
                        confirmationNotice = null
                        if (modeTab == 0) {
                            onSignIn(email, password, rememberMe) { _ -> onDismiss() }
                        } else {
                            onSignUpCustomer(fullName, phone, email, password) {
                                confirmationNotice = "Account saved! Check your inbox if confirmation is needed, or sign in."
                                modeTab = 0
                            }
                        }
                    },
                    enabled = !state.authLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("gate_submit_button")
                ) {
                    if (state.authLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = if (modeTab == 0) "Sign In" else "Create Account",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showRoleRegistration = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("gate_register_pro_button")
                    ) {
                        Text("Worker / Agency", color = BrandOrange, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("gate_continue_guest_button")
                    ) {
                        Text("Continue as Guest", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
