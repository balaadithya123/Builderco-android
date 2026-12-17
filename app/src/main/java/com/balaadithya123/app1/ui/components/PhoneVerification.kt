package com.balaadithya123.app1.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.data.domain.ContactValidation
import com.balaadithya123.app1.ui.components.design.BcFormField
import kotlinx.coroutines.delay

/**
 * Phone verification ships dark. Everything below is wired, but [required] stays
 * false until `builderco.phoneOtp=true` is set in local.properties, so today's
 * builds save the number without asking for an OTP.
 */
object OtpPolicy {
    val required: Boolean get() = BuildConfig.REQUIRE_PHONE_OTP
}

/** Debug-only code so the flow can be tested without SMS credit. Release ignores it. */
private const val DEBUG_OTP_BYPASS = "123456"

object ProfileValidation {
    fun isEmail(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.contains("@") && trimmed.substringAfter("@").contains(".")
    }

    fun isPincode(value: String): Boolean =
        value.trim().length == 6 && value.trim().all(Char::isDigit)

    /** Returns the first blocking problem in an address block, or null when complete. */
    fun addressError(
        addressLine1: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String
    ): String? = when {
        addressLine1.trim().length < 8 -> "Add the shop or street address (8+ characters)."
        area.isBlank() -> "Add the area."
        city.isBlank() -> "Add the city."
        state.isBlank() -> "Add the state."
        !isPincode(postalPincode) -> "Add a six-digit PIN code."
        else -> null
    }

    private val stateAliases = mapOf(
        "tn" to "Tamil Nadu",
        "tamilnadu" to "Tamil Nadu",
        "ka" to "Karnataka",
        "karnataka" to "Karnataka",
        "ts" to "Telangana",
        "tg" to "Telangana",
        "telangana" to "Telangana",
        "ap" to "Andhra Pradesh",
        "andhrapradesh" to "Andhra Pradesh",
        "kl" to "Kerala",
        "kerala" to "Kerala",
        "mh" to "Maharashtra",
        "maharashtra" to "Maharashtra",
        "dl" to "Delhi",
        "newdelhi" to "Delhi",
        "delhi" to "Delhi",
        "gj" to "Gujarat",
        "gujarat" to "Gujarat",
        "rj" to "Rajasthan",
        "rajasthan" to "Rajasthan",
        "up" to "Uttar Pradesh",
        "uttarpradesh" to "Uttar Pradesh",
        "mp" to "Madhya Pradesh",
        "madhyapradesh" to "Madhya Pradesh",
        "wb" to "West Bengal",
        "westbengal" to "West Bengal",
        "pb" to "Punjab",
        "hr" to "Haryana",
        "od" to "Odisha",
        "orissa" to "Odisha",
        "br" to "Bihar",
        "as" to "Assam",
        "ga" to "Goa"
    )

    /** Maps "tn", "TAMILNADU" and "Tamil Nadu" to one canonical spelling. */
    fun normalizeState(raw: String): String {
        val key = raw.trim().lowercase().filter { it.isLetter() }
        if (key.isEmpty()) return ""
        stateAliases[key]?.let { return it }
        return raw.trim().split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { it.uppercaseChar() }
            }
    }
}

/**
 * Shared address block used by every registration flow and the profile editor,
 * so the same four columns exist for customers, workers, agencies and suppliers.
 */
@Composable
fun BcAddressSection(
    addressLine1: String,
    addressLine2: String,
    area: String,
    city: String,
    state: String,
    postalPincode: String,
    onAddressLine1Change: (String) -> Unit,
    onAddressLine2Change: (String) -> Unit,
    onAreaChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onStateChange: (String) -> Unit,
    onPostalPincodeChange: (String) -> Unit,
    testTagPrefix: String = "address",
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Address",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        BcFormField(
            value = addressLine1,
            onValueChange = onAddressLine1Change,
            label = "Shop / street address",
            placeholder = "Door no, street",
            isError = addressLine1.isNotBlank() && addressLine1.trim().length < 8,
            supportingText = if (addressLine1.isNotBlank() && addressLine1.trim().length < 8) {
                "Add a little more detail."
            } else null,
            testTag = "${testTagPrefix}_line1"
        )
        BcFormField(
            value = addressLine2,
            onValueChange = onAddressLine2Change,
            label = "Landmark (optional)",
            placeholder = "Near bus stand",
            testTag = "${testTagPrefix}_line2"
        )
        BcFormField(
            value = area,
            onValueChange = onAreaChange,
            label = "Area",
            placeholder = "Adyar",
            testTag = "${testTagPrefix}_area"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BcFormField(
                value = city,
                onValueChange = onCityChange,
                label = "City",
                placeholder = "Chennai",
                modifier = Modifier.weight(1f),
                testTag = "${testTagPrefix}_city"
            )
            BcFormField(
                value = postalPincode,
                onValueChange = { input ->
                    onPostalPincodeChange(input.filter { it.isDigit() }.take(6))
                },
                label = "PIN code",
                placeholder = "600020",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = postalPincode.isNotBlank() && !ProfileValidation.isPincode(postalPincode),
                supportingText = if (postalPincode.isNotBlank() && !ProfileValidation.isPincode(postalPincode)) {
                    "Six digits"
                } else null,
                modifier = Modifier.weight(1f),
                testTag = "${testTagPrefix}_pincode"
            )
        }
        BcFormField(
            value = state,
            onValueChange = { onStateChange(it) },
            label = "State",
            placeholder = "Tamil Nadu",
            testTag = "${testTagPrefix}_state"
        )
    }
}

/**
 * OTP entry dialog. The callbacks come from the ViewModel, which owns the
 * Supabase calls, so this stays a dumb view.
 */
@Composable
fun PhoneOtpDialog(
    phone: String,
    onDismiss: () -> Unit,
    onSendOtp: (String, (Boolean, String) -> Unit) -> Unit,
    onConfirmOtp: (String, String, (Boolean, String) -> Unit) -> Unit,
    onVerified: () -> Unit
) {
    var sent by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(0) }

    fun send() {
        if (busy) return
        busy = true
        onSendOtp(phone) { ok, msg ->
            busy = false
            sent = ok
            message = msg
            isError = !ok
            if (ok) secondsLeft = 60
        }
    }

    LaunchedEffect(Unit) {
        if (!sent) send()
    }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Verify your phone",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "We sent a 6-digit code to $phone.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BcFormField(
                    value = code,
                    onValueChange = { input -> code = input.filter { it.isDigit() }.take(6) },
                    label = "OTP",
                    placeholder = "6-digit code",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = isError,
                    testTag = "phone_otp_field"
                )
                if (message.isNotBlank()) {
                    Text(
                        text = message,
                        fontSize = 12.5.sp,
                        color = if (isError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { send() },
                        enabled = !busy && secondsLeft == 0
                    ) {
                        Text(if (secondsLeft > 0) "Resend in ${secondsLeft}s" else "Resend code")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Button(
                        onClick = {
                            if (BuildConfig.DEBUG && code == DEBUG_OTP_BYPASS) {
                                onVerified()
                                return@Button
                            }
                            if (code.length != 6) {
                                isError = true
                                message = "Enter the 6-digit code."
                                return@Button
                            }
                            busy = true
                            onConfirmOtp(phone, code) { ok, msg ->
                                busy = false
                                isError = !ok
                                message = msg
                                if (ok) onVerified()
                            }
                        },
                        enabled = !busy && code.length == 6,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("phone_otp_verify"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(if (busy) "Checking…" else "Verify")
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify later")
                }
            }
        }
    }
}

/** Small status line shown under a phone field once the OTP flow is live. */
@Composable
fun PhoneVerifiedLine(verified: Boolean) {
    Text(
        text = if (verified) "Phone verified" else "Phone not verified yet",
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = if (verified) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}

/**
 * "Verify phone" row for account screens. Renders nothing while OTP is switched
 * off, so today's UI stays exactly as it was until launch.
 */
@Composable
fun VerifyPhoneRow(
    phone: String,
    verified: Boolean,
    onVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!OtpPolicy.required) return
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (verified) "Phone verified" else "Verify your phone",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (phone.isBlank()) {
                    "Add a mobile number to your profile first."
                } else if (verified) {
                    "Customers can call $phone with confidence."
                } else {
                    phone
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!verified) {
            TextButton(onClick = onVerify, enabled = phone.isNotBlank()) {
                Text("Send OTP")
            }
        }
    }
}

/** Kept here so every flow validates a mobile the same way. */
fun isPhoneValid(phone: String): Boolean = ContactValidation.isValidMobile(phone)
