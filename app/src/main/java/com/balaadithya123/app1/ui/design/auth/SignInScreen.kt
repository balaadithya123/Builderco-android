package com.balaadithya123.app1.ui.design.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.components.ProfileValidation
import com.balaadithya123.app1.ui.components.isPhoneValid
import com.balaadithya123.app1.ui.design.AdaptiveScaffold
import com.balaadithya123.app1.ui.design.BuilderButton
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.BuilderLogo
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.ui.design.ButtonVariant
import com.balaadithya123.app1.ui.design.Collapsible
import com.balaadithya123.app1.ui.design.FloatingTiles
import com.balaadithya123.app1.ui.design.SegmentedControl
import com.balaadithya123.app1.ui.design.StepBar
import com.balaadithya123.app1.ui.design.WindowWidthClass
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.theme.BuilderTheme

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

/** Trim and lowercase. */
internal fun normalizeEmail(raw: String): String = raw.trim().lowercase()

/** Client-side format check for UX only; the server stays the authority. */
internal fun isValidEmail(normalizedEmail: String): Boolean = EMAIL_REGEX.matches(normalizedEmail)

/** Everything needed to create a customer account. */
data class SignUpForm(
    val name: String,
    val phone: String,
    val email: String,
    val password: String,
    val addressLine1: String,
    val addressLine2: String,
    val area: String,
    val city: String,
    val state: String,
    val pincode: String
)

/**
 * The one sign-in screen. Email and password against the real backend.
 * [business] is the professionals' variant: no customer sign-up or Google,
 * with a link to business registration instead.
 */
@Composable
fun SignInScreen(
    business: Boolean,
    reason: String,
    initialEmail: String,
    initialRemember: Boolean,
    loading: Boolean,
    error: String?,
    onClearError: () -> Unit,
    onSignIn: (email: String, password: String, remember: Boolean) -> Unit,
    onSignUp: (SignUpForm) -> Unit,
    onForgotPassword: (email: String, onDone: (Boolean, String) -> Unit) -> Unit,
    onRegisterBusiness: () -> Unit,
    onGoogle: () -> Unit,
    googleEnabled: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type

    var mode by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var line1 by rememberSaveable { mutableStateOf("") }
    var line2 by rememberSaveable { mutableStateOf("") }
    var area by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("Chennai") }
    var state by rememberSaveable { mutableStateOf("Tamil Nadu") }
    var pincode by rememberSaveable { mutableStateOf("") }
    var rememberEmail by rememberSaveable { mutableStateOf(initialRemember) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var step by rememberSaveable { mutableIntStateOf(0) }

    val googleNotSetup = stringResource(R.string.google_not_setup)
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(Unit) { onClearError() }

    fun clearMessages() {
        emailError = null
        passwordError = null
        formError = null
        notice = null
        if (error != null) onClearError()
    }

    /** Checks one sign-up step: 0 account, 1 personal details, 2 address. */
    fun validStep(index: Int): Boolean = when (index) {
        0 -> {
            if (!isValidEmail(normalizeEmail(email))) emailError = "Enter a valid email address."
            if (password.length < 6) passwordError = "Use at least 6 characters."
            emailError == null && passwordError == null
        }
        1 -> {
            formError = when {
                name.isBlank() -> "Add your full name."
                !isPhoneValid(phone) -> "Add a valid 10-digit mobile number."
                else -> null
            }
            formError == null
        }
        else -> {
            formError = if (line1.trim().length < 8) {
                "Add your house number and street (8+ characters)."
            } else {
                ProfileValidation.addressError(line1, area, city, state, pincode)
            }
            formError == null
        }
    }

    fun submit() {
        if (loading) return
        clearMessages()
        val cleanEmail = normalizeEmail(email)
        if (mode == 0) {
            if (!isValidEmail(cleanEmail)) emailError = "Enter a valid email address."
            if (password.isEmpty()) passwordError = "Enter your password."
            if (emailError == null && passwordError == null) onSignIn(cleanEmail, password, rememberEmail)
            return
        }
        if (step < 2) {
            if (validStep(step)) step += 1
            return
        }
        // Re-check everything: the password is not kept if the screen was recreated.
        for (index in 0..2) {
            if (!validStep(index)) {
                step = index
                return
            }
        }
        onSignUp(
            SignUpForm(
                name.trim(), phone.trim(), cleanEmail, password, line1.trim(),
                line2.trim(), area.trim(), city.trim(), state.trim(), pincode.trim()
            )
        )
    }

    BackHandler(enabled = mode == 1 && step > 0) {
        clearMessages()
        step -= 1
    }

    AdaptiveScaffold(modifier = modifier) { metrics ->
        val wide = metrics.widthClass != WindowWidthClass.Compact
        val gutter = metrics.gutter

        BoxWithConstraints(modifier = Modifier.fillMaxSize().imePadding()) {
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = gutter, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BuilderIconButton(
                        iconRes = R.drawable.ph_arrow_left_bold,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Spacer(Modifier.width(8.dp))
                    BuilderLogo()
                }

                // Decoration only takes the space the form leaves over.
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    if (maxHeight >= 130.dp) {
                        FloatingTiles(Modifier.padding(horizontal = gutter))
                    }
                }

                val card = if (wide) shapes.authCard else shapes.authSheet
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier
                            .then(if (wide) Modifier.widthIn(max = dimens.signInCardMax) else Modifier)
                            .fillMaxWidth()
                            .entrance(1)
                            .shadow(
                                elevation = dimens.shadowGlassElevation,
                                shape = card,
                                ambientColor = colors.ink.copy(alpha = 0.18f),
                                spotColor = colors.ink.copy(alpha = 0.30f)
                            )
                            .clip(card)
                            .background(colors.white)
                            .padding(
                                start = 20.dp,
                                end = 20.dp,
                                top = 22.dp,
                                bottom = 20.dp + if (wide) 0.dp else navBottom
                            ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (reason.isNotBlank()) {
                            Banner("Sign in to $reason.", colors.accentText)
                        }
                        Text(
                            text = if (business) {
                                buildAnnotatedString { append("Business sign in") }
                            } else {
                                buildAnnotatedString {
                                    append(stringResource(R.string.sign_in_title_line1))
                                    append("\n")
                                    withStyle(SpanStyle(color = colors.accent)) {
                                        append(stringResource(R.string.sign_in_title_line2))
                                    }
                                }
                            },
                            style = type.authTitle,
                            color = colors.ink
                        )
                        Text(
                            text = if (business) {
                                "For workers, agencies and suppliers."
                            } else {
                                stringResource(R.string.sign_in_body)
                            },
                            style = type.body,
                            color = colors.ink2
                        )

                        if (!business) {
                            SegmentedControl(
                                options = listOf("Sign in", "Create account"),
                                selectedIndex = mode,
                                onSelect = {
                                    clearMessages()
                                    mode = it
                                    step = 0
                                }
                            )
                        }

                        // Google sits above the form so it is visible without scrolling.
                        if (!business && (mode == 0 || step == 0) && (googleEnabled || BuildConfig.DEBUG)) {
                            BuilderButton(
                                text = stringResource(R.string.continue_with_google),
                                onClick = {
                                    clearMessages()
                                    if (googleEnabled) onGoogle() else notice = googleNotSetup
                                },
                                variant = ButtonVariant.Secondary,
                                iconRes = R.drawable.ph_google_logo_bold,
                                enabled = !loading
                            )
                            OrDivider()
                        }

                        if (mode == 1) {
                            StepBar(current = step, labels = listOf("Account", "You", "Address"))
                        }

                        AnimatedContent(
                            targetState = if (mode == 0) 0 else step + 1,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (slideInHorizontally { it / 3 * direction } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 3 * direction } + fadeOut()) using
                                    SizeTransform(clip = false)
                            },
                            label = "authStep"
                        ) { page ->
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (page <= 1) {
                                    BuilderTextField(
                                        value = email,
                                        onValueChange = {
                                            email = it
                                            emailError = null
                                        },
                                        label = "Email",
                                        placeholder = stringResource(R.string.email_hint),
                                        keyboardType = KeyboardType.Email,
                                        errorText = emailError
                                    )
                                    BuilderTextField(
                                        value = password,
                                        onValueChange = {
                                            password = it
                                            passwordError = null
                                        },
                                        label = "Password",
                                        placeholder = if (page == 1) "At least 6 characters" else "Your password",
                                        keyboardType = KeyboardType.Password,
                                        isPassword = true,
                                        imeAction = ImeAction.Done,
                                        onImeAction = { submit() },
                                        errorText = passwordError
                                    )
                                }
                                if (page == 2) {
                                    BuilderTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        label = "Full name",
                                        placeholder = "Your name"
                                    )
                                    BuilderTextField(
                                        value = phone,
                                        onValueChange = { phone = it },
                                        label = "Mobile number",
                                        placeholder = "10-digit mobile",
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done,
                                        onImeAction = { submit() }
                                    )
                                }
                                if (page == 3) {
                                    BuilderTextField(
                                        value = line1,
                                        onValueChange = { line1 = it },
                                        label = "Address",
                                        placeholder = "House number and street"
                                    )
                                    BuilderTextField(
                                        value = line2,
                                        onValueChange = { line2 = it },
                                        label = "Landmark (optional)",
                                        placeholder = "Near..."
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        BuilderTextField(
                                            value = area,
                                            onValueChange = { area = it },
                                            label = "Area",
                                            placeholder = "Velachery",
                                            modifier = Modifier.weight(1f)
                                        )
                                        BuilderTextField(
                                            value = pincode,
                                            onValueChange = { pincode = it },
                                            label = "PIN code",
                                            placeholder = "600042",
                                            keyboardType = KeyboardType.Number,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        BuilderTextField(
                                            value = city,
                                            onValueChange = { city = it },
                                            label = "City",
                                            modifier = Modifier.weight(1f)
                                        )
                                        BuilderTextField(
                                            value = state,
                                            onValueChange = { state = it },
                                            label = "State",
                                            imeAction = ImeAction.Done,
                                            onImeAction = { submit() },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        if (mode == 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = dimens.touch)
                                        .clickable(role = Role.Checkbox) { rememberEmail = !rememberEmail },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = rememberEmail,
                                        onCheckedChange = null,
                                        colors = CheckboxDefaults.colors(checkedColor = colors.accent)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Remember me", style = type.label, color = colors.ink2)
                                }
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = dimens.touch)
                                        .clickable(role = Role.Button) {
                                            clearMessages()
                                            val cleanEmail = normalizeEmail(email)
                                            if (!isValidEmail(cleanEmail)) {
                                                emailError = "Enter your email first."
                                            } else {
                                                onForgotPassword(cleanEmail) { _, message -> notice = message }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Forgot password?", style = type.link, color = colors.accentText)
                                }
                            }
                        }

                        val shownError = formError ?: error
                        Collapsible(expanded = shownError != null) {
                            Banner(shownError.orEmpty(), colors.warn)
                        }
                        Collapsible(expanded = notice != null) {
                            Banner(notice.orEmpty(), colors.ink)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (mode == 1 && step > 0) {
                                BuilderButton(
                                    text = "Back",
                                    onClick = {
                                        clearMessages()
                                        step -= 1
                                    },
                                    variant = ButtonVariant.Secondary,
                                    enabled = !loading,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            BuilderButton(
                                text = when {
                                    mode == 0 -> "Sign in"
                                    step < 2 -> "Next"
                                    else -> "Create account"
                                },
                                onClick = { submit() },
                                loading = loading,
                                trailingArrow = mode == 0 || step < 2,
                                shine = true,
                                modifier = Modifier.weight(2f)
                            )
                        }

                        if (business) {
                            BuilderButton(
                                text = "Register your business",
                                onClick = onRegisterBusiness,
                                variant = ButtonVariant.Secondary
                            )
                        }

                        Text(
                            text = stringResource(R.string.legal_prefix) +
                                stringResource(R.string.legal_terms) +
                                stringResource(R.string.legal_and) +
                                stringResource(R.string.legal_privacy) +
                                stringResource(R.string.legal_suffix),
                            style = type.caption,
                            color = colors.ink2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (wide) Spacer(Modifier.height(dimens.signInCardBottomMargin))
            }
        }
    }
}

@Composable
private fun Banner(message: String, tint: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BuilderTheme.shapes.field)
            .background(tint.copy(alpha = 0.08f))
            .border(1.dp, tint.copy(alpha = 0.3f), BuilderTheme.shapes.field)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = message,
            style = BuilderTheme.type.label.copy(fontWeight = FontWeight.SemiBold),
            color = tint
        )
    }
}

@Composable
private fun OrDivider() {
    val colors = BuilderTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(colors.line))
        Text(
            text = "or use email",
            style = BuilderTheme.type.caption,
            color = colors.ink2,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        Box(Modifier.weight(1f).height(1.dp).background(colors.line))
    }
}
