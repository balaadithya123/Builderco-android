package com.balaadithya123.app1.ui.screens.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.data.domain.ContactValidation
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.SupplierProduct
import com.balaadithya123.app1.ui.components.BcAddressSection
import com.balaadithya123.app1.ui.components.ProfileValidation
import com.balaadithya123.app1.ui.components.design.*
import com.balaadithya123.app1.ui.theme.*
import java.time.LocalDate

data class SupplierProductInput(val name: String, val unit: String, val price: Int)

private val registerCategories = listOf(
    "Electrician", "Plumber", "Cleaning", "Painting",
    "Carpenter", "Mason", "AC Repair"
)

private val supplierCategories = listOf(
    "Cement", "Tiles", "Paint", "Electrical", "Steel", "Bricks"
)

private const val TOTAL_STEPS = 4

/** `selectedLocation` can be an area like "Adyar, Chennai", so only seed the city when it reads as one. */
private fun looksLikeCity(value: String): Boolean =
    value.isNotBlank() && value.length <= 30 && value.none { it.isDigit() || it == ',' }

/**
 * Guided onboarding instead of a single form wall.
 *
 * Role first, then four short steps per role: identity, contact, credentials
 * and a review screen that states exactly what will be created. Every step
 * validates before it lets you continue, and the review screen is the only
 * place that submits, so nothing is created by accident.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterRoleScreen(
    data: PersistedAppData,
    onBack: () -> Unit,
    onRegisterWorker: (name: String, category: String, locality: String, phone: String, experienceYears: Int, dailyRate: Int, agencyCode: String, email: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    onRegisterAgency: (name: String, contactPerson: String, phone: String, email: String, location: String, categories: List<String>, teamSizeBand: String, description: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    onRegisterSupplier: (name: String, category: String, description: String, addressLine1: String, addressLine2: String, area: String, city: String, state: String, postalPincode: String, pincodes: String, deliveryRadiusKm: Int, contactName: String, phone: String, email: String, password: String, products: List<SupplierProduct>) -> Unit,
    modifier: Modifier = Modifier
) {
    var role by remember { mutableStateOf<Int?>(null) }

    if (role == null) {
        RegisterRolePicker(
            onBack = onBack,
            onPick = { role = it },
            modifier = modifier
        )
    } else {
        when (role) {
            0 -> WorkerOnboarding(
                data = data,
                onBack = { role = null },
                onExit = onBack,
                onRegister = onRegisterWorker,
                modifier = modifier
            )
            1 -> AgencyOnboarding(
                data = data,
                onBack = { role = null },
                onExit = onBack,
                onRegister = onRegisterAgency,
                modifier = modifier
            )
            else -> SupplierOnboarding(
                data = data,
                onBack = { role = null },
                onExit = onBack,
                onRegister = onRegisterSupplier,
                modifier = modifier
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Shared onboarding chrome                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun OnboardingScaffold(
    title: String,
    step: Int,
    canContinue: Boolean,
    continueLabel: String,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSecondaryBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 20.dp, top = 4.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("register_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.4).sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
                BcStepBar(
                    step = step,
                    total = TOTAL_STEPS,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onSecondaryBack != null) {
                        OutlinedButton(
                            onClick = onSecondaryBack,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = "Back",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Button(
                        onClick = onContinue,
                        enabled = canContinue,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = OnAccentInk,
                            disabledContainerColor = BrandOrange.copy(alpha = 0.3f),
                            disabledContentColor = OnAccentInk.copy(alpha = 0.6f)
                        )
                    ) {
                        Text(
                            text = continueLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canContinue) OnAccentInk else OnAccentInk.copy(alpha = 0.75f)
                        )
                        if (continueLabel == "Create account" || continueLabel.startsWith("List")) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun StepIntro(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.5).sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = body,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FieldNote(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Multi/single-select chip row that wraps to as many lines as needed. */
@Composable
private fun ChoiceChips(
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { option ->
                    val isOn = option in selected
                    FilterChip(
                        selected = isOn,
                        onClick = { onToggle(option) },
                        label = {
                            Text(
                                text = option,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        shape = BcPillShape,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = BrandOrangeDeep
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

/** Two-line summary used on the review step. */
@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun ReviewCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

/* ------------------------------------------------------------------ */
/* Step 0 — choose a role                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun RegisterRolePicker(
    onBack: () -> Unit,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("register_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Join Builderco",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = (-0.4).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Let's get you set up.",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 35.sp,
                letterSpacing = (-0.9).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Pick how you work. We'll ask four short questions, then you're live.",
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 320.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            BcRoleCard(
                title = "I'm a professional",
                body = "Electrician, plumber, cleaner, painter, carpenter, mason or AC tech.",
                icon = Icons.Rounded.Engineering,
                selected = false,
                onClick = { onPick(0) },
                testTag = "register_role_worker"
            )
            BcRoleCard(
                title = "I run an agency",
                body = "Manage a crew, invite workers and handle projects.",
                icon = Icons.Rounded.Apartment,
                selected = false,
                onClick = { onPick(1) },
                testTag = "register_role_agency"
            )
            BcRoleCard(
                title = "I supply materials",
                body = "List your depot and prices for cement, tiles, paint and more.",
                icon = Icons.Rounded.Inventory2,
                selected = false,
                onClick = { onPick(2) },
                testTag = "register_role_supplier"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/* ------------------------------------------------------------------ */
/* Worker onboarding                                                   */
/* ------------------------------------------------------------------ */

@Composable
private fun WorkerOnboarding(
    data: PersistedAppData,
    onBack: () -> Unit,
    onExit: () -> Unit,
    onRegister: (name: String, category: String, locality: String, phone: String, experienceYears: Int, dailyRate: Int, agencyCode: String, email: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Electrician") }
    var locality by remember { mutableStateOf(data.selectedLocation) }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("5") }
    var rate by remember { mutableStateOf("800") }
    var agencyCode by remember { mutableStateOf("") }
    var addressLine1 by remember { mutableStateOf("") }
    var addressLine2 by remember { mutableStateOf("") }
    var city by remember {
        mutableStateOf(data.selectedLocation.takeIf { looksLikeCity(it) } ?: "")
    }
    var stateName by remember { mutableStateOf("") }
    var postalPin by remember { mutableStateOf("") }

    val phoneValid = ContactValidation.isValidMobile(phone)
    val emailValid = email.contains("@") && email.contains(".")
    val passwordValid = password.length >= 6 && password == confirm
    val experienceValid = experience.toIntOrNull()?.let { it in 0..60 } == true
    val rateValid = rate.toIntOrNull()?.let { it > 0 } == true
    val identityValid = name.isNotBlank()
    val addressValid = ProfileValidation.addressError(
        addressLine1 = addressLine1,
        area = locality,
        city = city,
        state = stateName,
        postalPincode = postalPin
    ) == null
    val contactValid = phoneValid && locality.isNotBlank()
    val credentialsValid = emailValid && passwordValid

    val canContinue = when (step) {
        0 -> identityValid
        1 -> contactValid && addressValid
        2 -> credentialsValid
        else -> experienceValid && rateValid
    }

    OnboardingScaffold(
        title = "Professional account",
        step = step,
        canContinue = canContinue,
        continueLabel = if (step == TOTAL_STEPS - 1) "Create account" else "Continue",
        onBack = onBack,
        onSecondaryBack = if (step > 0) {
            { step -= 1 }
        } else null,
        onContinue = {
            if (step < TOTAL_STEPS - 1) {
                step += 1
            } else {
                onRegister(
                    name.trim(),
                    category,
                    locality.trim(),
                    ContactValidation.normalizeMobile(phone),
                    experience.toIntOrNull() ?: 3,
                    rate.toIntOrNull() ?: 800,
                    agencyCode.trim(),
                    email.trim(),
                    password,
                    addressLine1.trim(),
                    addressLine2.trim(),
                    city.trim(),
                    stateName.trim(),
                    postalPin.trim()
                )
                onExit()
            }
        },
        modifier = modifier
    ) {
        when (step) {
            0 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "What should we call you?",
                        body = "Customers see your name and trade on your card. You can change both later."
                    )
                    BcFormField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Full name",
                        placeholder = "e.g. Suresh Murthy",
                        testTag = "register_worker_name"
                    )
                    Text(
                        text = "Your trade",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ChoiceChips(
                        options = registerCategories,
                        selected = setOf(category),
                        onToggle = { category = it },
                        modifier = Modifier.testTag("register_worker_trade")
                    )
                    FieldNote("Pick the trade you want leads for.")
                }
            }
            1 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Where do you work?",
                        body = "We show you to customers within 60 km of your area."
                    )
                    BcFormField(
                        value = phone,
                        onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                        label = "WhatsApp number",
                        placeholder = "10-digit mobile",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phone.isNotBlank() && !phoneValid,
                        supportingText = if (phone.isNotBlank() && !phoneValid) {
                            "Enter the full 10-digit number, digits only."
                        } else {
                            "Customers call or message this number."
                        },
                        testTag = "register_worker_phone"
                    )
                    BcAddressSection(
                        addressLine1 = addressLine1,
                        addressLine2 = addressLine2,
                        area = locality,
                        city = city,
                        state = stateName,
                        postalPincode = postalPin,
                        onAddressLine1Change = { addressLine1 = it },
                        onAddressLine2Change = { addressLine2 = it },
                        onAreaChange = { locality = it },
                        onCityChange = { city = it },
                        onStateChange = { stateName = it },
                        onPostalPincodeChange = { postalPin = it },
                        testTagPrefix = "register_worker_address"
                    )
                    BcFormField(
                        value = locality,
                        onValueChange = { locality = it },
                        label = "Primary area or city",
                        placeholder = "e.g. Adyar, Chennai",
                        testTag = "register_worker_area"
                    )
                    FieldNote("No +91 prefix needed. We keep your number private until a customer contacts you.")
                }
            }
            2 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Protect your account",
                        body = "This login keeps your leads, rates and availability private to you."
                    )
                    BcFormField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "you@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = email.isNotBlank() && !emailValid,
                        supportingText = if (email.isNotBlank() && !emailValid) "That email looks incomplete." else null,
                        testTag = "register_worker_email"
                    )
                    BcFormField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "At least 6 characters",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = password.isNotBlank() && password.length < 6,
                        supportingText = if (password.isNotBlank() && password.length < 6) "Use at least 6 characters." else null,
                        testTag = "register_worker_password"
                    )
                    BcFormField(
                        value = confirm,
                        onValueChange = { confirm = it },
                        label = "Confirm password",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirm.isNotBlank() && confirm != password,
                        supportingText = if (confirm.isNotBlank() && confirm != password) "Passwords don't match yet." else null
                    )
                }
            }
            else -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Review and join",
                        body = "Check the details customers will see, then set your day rate."
                    )
                    ReviewCard {
                        Text(
                            text = name.ifBlank { "Your name" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ReviewRow("Trade", category)
                        ReviewRow("Area", locality)
                        ReviewRow("Phone", ContactValidation.normalizeMobile(phone))
                        ReviewRow("Login email", email)
                        ReviewRow(
                            "Address",
                            listOf(addressLine1, addressLine2, locality, city, stateName, postalPin)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BcFormField(
                            value = experience,
                            onValueChange = { input -> experience = input.filter { it.isDigit() }.take(2) },
                            label = "Years of experience",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = experience.isNotBlank() && !experienceValid,
                            supportingText = if (experience.isNotBlank() && !experienceValid) {
                                "Use a value from 0 to 60."
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        BcFormField(
                            value = rate,
                            onValueChange = { input -> rate = input.filter { it.isDigit() }.take(6) },
                            label = "Day rate ₹",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = rate.isNotBlank() && !rateValid,
                            supportingText = if (rate.isNotBlank() && !rateValid) {
                                "Enter a rate greater than ₹0."
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BcFormField(
                        value = agencyCode,
                        onValueChange = { agencyCode = it },
                        label = "Agency invite code (optional)",
                        placeholder = "AGN-XXXX",
                        supportingText = "Joining an agency shares your leads with their dashboard.",
                        testTag = "register_worker_agency_code"
                    )
                    FieldNote("You can pause availability any time from your dashboard.")
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Agency onboarding                                                   */
/* ------------------------------------------------------------------ */

@Composable
private fun AgencyOnboarding(
    data: PersistedAppData,
    onBack: () -> Unit,
    onExit: () -> Unit,
    onRegister: (name: String, contactPerson: String, phone: String, email: String, location: String, categories: List<String>, teamSizeBand: String, description: String, password: String, addressLine1: String, addressLine2: String, city: String, state: String, postalPincode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var band by remember { mutableStateOf("6-15") }
    var selectedCategories by remember {
        mutableStateOf(setOf("Electrician", "Plumber"))
    }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(data.selectedLocation) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var addressLine1 by remember { mutableStateOf("") }
    var addressLine2 by remember { mutableStateOf("") }
    var stateName by remember { mutableStateOf("") }
    var postalPin by remember { mutableStateOf("") }

    val phoneValid = ContactValidation.isValidMobile(phone)
    val emailValid = email.contains("@") && email.contains(".")
    val passwordValid = password.length >= 6 && password == confirm
    val identityValid = name.isNotBlank() && selectedCategories.isNotEmpty()
    val addressValid = ProfileValidation.addressError(
        addressLine1 = addressLine1,
        area = city,
        city = city,
        state = stateName,
        postalPincode = postalPin
    ) == null
    val contactValid = contact.isNotBlank() && phoneValid && city.isNotBlank()
    val credentialsValid = emailValid && passwordValid

    val canContinue = when (step) {
        0 -> identityValid
        1 -> contactValid && addressValid
        2 -> credentialsValid
        else -> true
    }

    OnboardingScaffold(
        title = "Agency account",
        step = step,
        canContinue = canContinue,
        continueLabel = if (step == TOTAL_STEPS - 1) "Create account" else "Continue",
        onBack = onBack,
        onSecondaryBack = if (step > 0) {
            { step -= 1 }
        } else null,
        onContinue = {
            if (step < TOTAL_STEPS - 1) {
                step += 1
            } else {
                onRegister(
                    name.trim(),
                    contact.trim(),
                    ContactValidation.normalizeMobile(phone),
                    email.trim(),
                    city.trim(),
                    selectedCategories.toList(),
                    band,
                    description.trim(),
                    password,
                    addressLine1.trim(),
                    addressLine2.trim(),
                    city.trim(),
                    stateName.trim(),
                    postalPin.trim()
                )
                onExit()
            }
        },
        modifier = modifier
    ) {
        when (step) {
            0 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Tell us about the agency",
                        body = "This is what customers read before they request your crew."
                    )
                    BcFormField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Agency or company name",
                        placeholder = "e.g. Lakshmi Home Care",
                        testTag = "register_agency_name"
                    )
                    BcFormField(
                        value = description,
                        onValueChange = { description = it },
                        label = "What does your crew do?",
                        placeholder = "Two lines about your team, coverage and strengths.",
                        singleLine = false,
                        minHeight = 96.dp
                    )
                    Text(
                        text = "Trades you take on",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ChoiceChips(
                        options = registerCategories,
                        selected = selectedCategories,
                        onToggle = { option ->
                            selectedCategories = if (option in selectedCategories) {
                                selectedCategories - option
                            } else {
                                selectedCategories + option
                            }
                        }
                    )
                    Text(
                        text = "Team size",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ChoiceChips(
                        options = listOf("1-5", "6-15", "16-50", "50+"),
                        selected = setOf(band),
                        onToggle = { band = it }
                    )
                }
            }
            1 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Who should we contact?",
                        body = "Customers and your crew reach the agency through these details."
                    )
                    BcFormField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = "Contact person",
                        placeholder = "Name of the person handling jobs",
                        testTag = "register_agency_contact"
                    )
                    BcFormField(
                        value = phone,
                        onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                        label = "WhatsApp number",
                        placeholder = "10-digit mobile",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phone.isNotBlank() && !phoneValid,
                        supportingText = if (phone.isNotBlank() && !phoneValid) {
                            "Enter the full 10-digit number, digits only."
                        } else {
                            "Shared with customers after they request a crew."
                        },
                        testTag = "register_agency_phone"
                    )
                    BcAddressSection(
                        addressLine1 = addressLine1,
                        addressLine2 = addressLine2,
                        area = city,
                        city = city,
                        state = stateName,
                        postalPincode = postalPin,
                        onAddressLine1Change = { addressLine1 = it },
                        onAddressLine2Change = { addressLine2 = it },
                        onAreaChange = { city = it },
                        onCityChange = { city = it },
                        onStateChange = { stateName = it },
                        onPostalPincodeChange = { postalPin = it },
                        testTagPrefix = "register_agency_address"
                    )
                    BcFormField(
                        value = city,
                        onValueChange = { city = it },
                        label = "Base city or area",
                        placeholder = "e.g. Anna Nagar, Chennai",
                        testTag = "register_agency_city"
                    )
                }
            }
            2 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Set up the agency login",
                        body = "One login for the owner. Workers join with your AGN invite code."
                    )
                    BcFormField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Login email",
                        placeholder = "office@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = email.isNotBlank() && !emailValid,
                        supportingText = if (email.isNotBlank() && !emailValid) "That email looks incomplete." else null,
                        testTag = "register_agency_email"
                    )
                    BcFormField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "At least 6 characters",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = password.isNotBlank() && password.length < 6,
                        supportingText = if (password.isNotBlank() && password.length < 6) "Use at least 6 characters." else null,
                        testTag = "register_agency_password"
                    )
                    BcFormField(
                        value = confirm,
                        onValueChange = { confirm = it },
                        label = "Confirm password",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirm.isNotBlank() && confirm != password,
                        supportingText = if (confirm.isNotBlank() && confirm != password) "Passwords don't match yet." else null
                    )
                }
            }
            else -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Review and create",
                        body = "Your AGN invite code is generated when you finish."
                    )
                    ReviewCard {
                        Text(
                            text = name.ifBlank { "Your agency" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ReviewRow("Contact", contact)
                        ReviewRow("Phone", ContactValidation.normalizeMobile(phone))
                        ReviewRow("Base", city)
                        ReviewRow("Login email", email)
                        ReviewRow(
                            "Address",
                            listOf(addressLine1, addressLine2, city, stateName, postalPin)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                        )
                        ReviewRow("Team size", band)
                        ReviewRow("Trades", selectedCategories.joinToString(", "))
                    }
                    if (description.isNotBlank()) {
                        FieldNote(description)
                    }
                    FieldNote("You can add workers, accept leads and post projects from the agency dashboard.")
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Supplier onboarding                                                 */
/* ------------------------------------------------------------------ */

@Composable
private fun SupplierOnboarding(
    data: PersistedAppData,
    onBack: () -> Unit,
    onExit: () -> Unit,
    onRegister: (
        name: String,
        category: String,
        description: String,
        addressLine1: String,
        addressLine2: String,
        area: String,
        city: String,
        state: String,
        postalPincode: String,
        pincodes: String,
        deliveryRadiusKm: Int,
        contactName: String,
        phone: String,
        email: String,
        password: String,
        products: List<SupplierProduct>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Cement") }
    var description by remember { mutableStateOf("") }
    var addressLine1 by remember { mutableStateOf("") }
    var addressLine2 by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var city by remember {
        mutableStateOf(data.selectedLocation.ifBlank { "Chennai" })
    }
    var stateName by remember { mutableStateOf("Tamil Nadu") }
    var postalPin by remember { mutableStateOf("") }
    var pincodes by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf("20") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var products by remember { mutableStateOf(listOf<SupplierProductInput>()) }
    var showAddProduct by remember { mutableStateOf(false) }

    val phoneValid = ContactValidation.isValidMobile(phone)
    val emailValid = email.contains("@") && email.contains(".")
    val passwordValid = password.length >= 6 && confirm == password
    val validPincodes = pincodes
        .split(",", " ", "\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .filter { it.length == 6 && it.all(Char::isDigit) }
    val addressValid = addressLine1.isNotBlank() &&
        area.isNotBlank() &&
        city.isNotBlank() &&
        stateName.isNotBlank() &&
        postalPin.length == 6 &&
        postalPin.all(Char::isDigit) &&
        validPincodes.isNotEmpty()
    val loginValid = contact.isNotBlank() && phoneValid && emailValid && passwordValid
    val productsValid = products.isNotEmpty()

    val canContinue = when (step) {
        0 -> name.isNotBlank()
        1 -> addressValid
        2 -> productsValid
        else -> loginValid
    }

    OnboardingScaffold(
        title = "Supplier depot",
        step = step,
        canContinue = canContinue,
        continueLabel = if (step == TOTAL_STEPS - 1) "Create account" else "Continue",
        onBack = onBack,
        onSecondaryBack = if (step > 0) {
            { step -= 1 }
        } else null,
        onContinue = {
            if (step < TOTAL_STEPS - 1) {
                step += 1
            } else {
                val productList = products.map { p ->
                    SupplierProduct(
                        id = "sp-${System.currentTimeMillis()}-${p.name.hashCode()}",
                        name = p.name,
                        unit = p.unit,
                        indicativePrice = p.price,
                        priceUpdatedAt = LocalDate.now().toString()
                    )
                }
                onRegister(
                    name.trim(),
                    category,
                    description.trim(),
                    addressLine1.trim(),
                    addressLine2.trim(),
                    area.trim(),
                    city.trim(),
                    stateName.trim(),
                    postalPin.trim(),
                    pincodes.trim(),
                    radius.toIntOrNull() ?: 20,
                    contact.trim(),
                    ContactValidation.normalizeMobile(phone),
                    email.trim(),
                    password,
                    productList
                )
                onExit()
            }
        },
        modifier = modifier
    ) {
        when (step) {
            0 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Name your depot",
                        body = "Customers search by material and pincode. Address and service area come next."
                    )
                    BcFormField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Depot name",
                        placeholder = "e.g. Sri Balaji Traders",
                        testTag = "register_supplier_name"
                    )
                    Text(
                        text = "Main material",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ChoiceChips(
                        options = supplierCategories,
                        selected = setOf(category),
                        onToggle = { category = it }
                    )
                    BcFormField(
                        value = description,
                        onValueChange = { description = it },
                        label = "About the depot (optional)",
                        placeholder = "Stock, brands, delivery timings",
                        testTag = "register_supplier_description"
                    )
                }
            }
            1 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Where should we deliver from?",
                        body = "Customers search by pincode, and these details must match your shop licence."
                    )
                    BcFormField(
                        value = addressLine1,
                        onValueChange = { addressLine1 = it },
                        label = "Shop / street address",
                        placeholder = "Door no, street",
                        testTag = "register_supplier_address1"
                    )
                    BcFormField(
                        value = addressLine2,
                        onValueChange = { addressLine2 = it },
                        label = "Landmark (optional)",
                        placeholder = "Near bus stand",
                        testTag = "register_supplier_address2"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BcFormField(
                            value = area,
                            onValueChange = { area = it },
                            label = "Area",
                            placeholder = "Adyar",
                            modifier = Modifier.weight(1f),
                            testTag = "register_supplier_area"
                        )
                        BcFormField(
                            value = city,
                            onValueChange = { city = it },
                            label = "City",
                            placeholder = "Chennai",
                            modifier = Modifier.weight(1f),
                            testTag = "register_supplier_city"
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BcFormField(
                            value = stateName,
                            onValueChange = { stateName = it },
                            label = "State",
                            placeholder = "Tamil Nadu",
                            modifier = Modifier.weight(1f),
                            testTag = "register_supplier_state"
                        )
                        BcFormField(
                            value = postalPin,
                            onValueChange = { input -> postalPin = input.filter { it.isDigit() }.take(6) },
                            label = "PIN code",
                            placeholder = "600020",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = postalPin.isNotBlank() && postalPin.length != 6,
                            supportingText = if (postalPin.isNotBlank() && postalPin.length != 6) {
                                "Use a six-digit pincode."
                            } else null,
                            modifier = Modifier.weight(1f),
                            testTag = "register_supplier_pincode"
                        )
                    }
                    BcFormField(
                        value = pincodes,
                        onValueChange = { input ->
                            pincodes = input.filter { it.isDigit() || it == ',' || it == ' ' }
                        },
                        label = "Service pincodes",
                        placeholder = "600020, 600028",
                        supportingText = "Add at least one valid six-digit pincode, separated by commas.",
                        testTag = "register_supplier_pincodes"
                    )
                    BcFormField(
                        value = radius,
                        onValueChange = { input -> radius = input.filter { it.isDigit() }.take(3) },
                        label = "Delivery radius (km)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        testTag = "register_supplier_radius"
                    )
                }
            }
            2 -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Add what you stock",
                        body = "List at least one product with an indicative price. You can update rates any time."
                    )
                    if (products.isEmpty()) {
                        FieldNote("No products yet — add your first one below.")
                    } else {
                        products.forEachIndexed { index, product ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = BcCardShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${product.unit} · ₹${product.price}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            products = products.filterIndexed { i, _ -> i != index }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove ${product.name}",
                                            tint = DangerRose
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showAddProduct) {
                        var newName by remember { mutableStateOf("") }
                        var newUnit by remember { mutableStateOf("bag") }
                        var newPrice by remember { mutableStateOf("") }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = BcCardShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BcFormField(
                                    value = newName,
                                    onValueChange = { newName = it },
                                    label = "Product name",
                                    placeholder = "e.g. Ultratech OPC 53"
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    BcFormField(
                                        value = newUnit,
                                        onValueChange = { newUnit = it },
                                        label = "Unit",
                                        placeholder = "bag, kg, piece",
                                        modifier = Modifier.weight(1f)
                                    )
                                    BcFormField(
                                        value = newPrice,
                                        onValueChange = { input -> newPrice = input.filter { it.isDigit() }.take(7) },
                                        label = "Price ₹",
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                        val parsedPrice = newPrice.toIntOrNull()
                        if (newName.isNotBlank() && parsedPrice != null && parsedPrice > 0) {
                                                products = products + SupplierProductInput(
                                                    name = newName.trim(),
                                                    unit = newUnit.ifBlank { "unit" },
                                                    price = parsedPrice
                                                )
                                                showAddProduct = false
                                            }
                                        },
                                        enabled = newName.isNotBlank() &&
                                            (newPrice.toIntOrNull()?.let { it > 0 } == true),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrandOrange,
                                            contentColor = OnAccentInk
                                        )
                                    ) {
                                        Text("Add product", fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = { showAddProduct = false },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showAddProduct = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BrandOrange)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add a product",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandOrange
                            )
                        }
                    }
                }
            }
            else -> item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepIntro(
                        title = "Create your login",
                        body = "This is the account you use on the app and on builderco.in. We email a confirmation link before the depot goes live."
                    )
                    BcFormField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = "Contact person",
                        placeholder = "Name at the depot",
                        testTag = "register_supplier_contact"
                    )
                    BcFormField(
                        value = phone,
                        onValueChange = { phone = ContactValidation.sanitizeMobileInput(it) },
                        label = "Mobile number",
                        placeholder = "10-digit mobile",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phone.isNotBlank() && !phoneValid,
                        supportingText = if (phone.isNotBlank() && !phoneValid) {
                            "Enter the full 10-digit number, digits only."
                        } else {
                            "Customers call or message this number."
                        },
                        testTag = "register_supplier_phone"
                    )
                    BcFormField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "depot@example.com",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = email.isNotBlank() && !emailValid,
                        supportingText = if (email.isNotBlank() && !emailValid) "That email looks incomplete." else null,
                        testTag = "register_supplier_email"
                    )
                    BcFormField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "At least 6 characters",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = password.isNotBlank() && password.length < 6,
                        supportingText = if (password.isNotBlank() && password.length < 6) "Use at least 6 characters." else null,
                        testTag = "register_supplier_password"
                    )
                    BcFormField(
                        value = confirm,
                        onValueChange = { confirm = it },
                        label = "Confirm password",
                        visualTransformation = PasswordVisualTransformation(),
                        isError = confirm.isNotBlank() && confirm != password,
                        supportingText = if (confirm.isNotBlank() && confirm != password) "Passwords don't match yet." else null
                    )
                    ReviewCard {
                        Text(
                            text = name.ifBlank { "Your depot" },
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ReviewRow("Main material", category)
                        ReviewRow(
                            "Address",
                            listOf(addressLine1, addressLine2, area, city, stateName, postalPin)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                        )
                        ReviewRow("Service pincodes", pincodes.ifBlank { "Not set" })
                        ReviewRow("Radius", "$radius km")
                        ReviewRow("Contact", contact)
                        ReviewRow("Mobile", ContactValidation.normalizeMobile(phone))
                        ReviewRow("Login email", email)
                        ReviewRow("Products", "${products.size} listed")
                    }
                    FieldNote("Your depot stays hidden until you confirm the email we send.")
                    if (products.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            products.forEach { product ->
                                Text(
                                    text = "• ${product.name} — ₹${product.price} / ${product.unit}",
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
