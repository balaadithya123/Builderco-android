package com.balaadithya123.app1.ui.design.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.design.AdaptiveScaffold
import com.balaadithya123.app1.ui.design.BuilderIconButton
import com.balaadithya123.app1.ui.design.BuilderLogo
import com.balaadithya123.app1.ui.design.OtpField
import com.balaadithya123.app1.ui.design.PrimaryButton
import com.balaadithya123.app1.ui.design.WindowWidthClass
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.theme.BuilderTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private const val RESEND_SECONDS = 30

@Composable
fun VerifyCodeScreen(
    email: String,
    onBack: () -> Unit,
    onChangeEmail: () -> Unit,
    onVerified: (email: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type
    val shapes = BuilderTheme.shapes

    val repository = rememberAuthRepository()
    val scope = rememberCoroutineScope()
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()

    var code by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }
    var verifying by remember { mutableStateOf(false) }
    var secondsLeft by remember(email) { mutableIntStateOf(RESEND_SECONDS) }
    var resending by remember { mutableStateOf(false) }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(lifecycle, secondsLeft) {
        if (lifecycle == Lifecycle.State.RESUMED && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
    }

    fun verify(entered: String) {
        if (verifying) return
        verifying = true
        hasError = false
        scope.launch {
            val result = try {
                repository?.verifyEmailCode(email, entered)
            } catch (e: Exception) {
                AuthResult.Failure(e.message.orEmpty())
            } finally {
                verifying = false
            }
            if (result is AuthResult.Success) {
                onVerified(email)
            } else {
                hasError = true
                code = ""
            }
        }
    }

    fun resend() {
        if (resending || secondsLeft > 0) return
        resending = true
        hasError = false
        scope.launch {
            val result = try {
                repository?.startEmailLogin(email)
            } catch (e: Exception) {
                AuthResult.Failure(e.message.orEmpty())
            } finally {
                resending = false
            }
            secondsLeft = if (result is AuthResult.Sent || result is AuthResult.Success) {
                RESEND_SECONDS
            } else {
                0
            }
        }
    }

    val sentTo = stringResource(R.string.sent_to)
    val changeLabel = stringResource(R.string.change_email)
    val resendIn = stringResource(R.string.resend_in)

    AdaptiveScaffold(modifier = modifier) { metrics ->
        val wide = metrics.widthClass != WindowWidthClass.Compact
        val gutter = metrics.gutter
        Box(modifier = Modifier.fillMaxSize().imePadding()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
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
                            .padding(horizontal = gutter, vertical = dimens.navBottomInset)
                            .heightIn(min = dimens.touch),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuilderIconButton(
                            iconRes = R.drawable.ph_arrow_left_bold,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onBack,
                            modifier = Modifier.entrance(0)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            BuilderLogo(modifier = Modifier.entrance(1))
                        }
                        Spacer(Modifier.width(dimens.touch))
                    }

                    if (wide) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = dimens.blockGap, bottom = dimens.signInCardBottomMargin),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = dimens.signInCardMax)
                                    .fillMaxWidth()
                                    .entrance(2)
                                    .shadow(
                                        elevation = dimens.shadowGlassElevation,
                                        shape = shapes.authCard,
                                        ambientColor = colors.ink.copy(alpha = 0.18f),
                                        spotColor = colors.ink.copy(alpha = 0.30f)
                                    )
                                    .clip(shapes.authCard)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                colors.white.copy(alpha = 0.95f),
                                                colors.white.copy(alpha = 0.80f)
                                            )
                                        )
                                    )
                                    .padding(dimens.signInCardPadding),
                                verticalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                            ) {
                                VerifyBody(
                                    email = email,
                                    sentTo = sentTo,
                                    changeLabel = changeLabel,
                                    resendIn = resendIn,
                                    code = code,
                                    onCodeChange = { next ->
                                        if (!verifying) {
                                            code = next
                                            if (hasError) hasError = false
                                        }
                                    },
                                    hasError = hasError,
                                    verifying = verifying,
                                    secondsLeft = secondsLeft,
                                    onResend = { resend() },
                                    onChangeEmail = onChangeEmail,
                                    onContinue = { verify(code) },
                                    navBottom = 0.dp,
                                    footerBottomPad = dimens.sheetBottomMin
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = gutter)
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                        ) {
                            Spacer(Modifier.height(dimens.blockGap))
                            VerifyBody(
                                email = email,
                                sentTo = sentTo,
                                changeLabel = changeLabel,
                                resendIn = resendIn,
                                code = code,
                                onCodeChange = { next ->
                                    if (!verifying) {
                                        code = next
                                        if (hasError) hasError = false
                                    }
                                },
                                hasError = hasError,
                                verifying = verifying,
                                secondsLeft = secondsLeft,
                                onResend = { resend() },
                                onChangeEmail = onChangeEmail,
                                onContinue = { verify(code) },
                                navBottom = navBottom,
                                footerBottomPad = dimens.sheetBottomMin,
                                fillHeight = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.VerifyBody(
    email: String,
    sentTo: String,
    changeLabel: String,
    resendIn: String,
    code: String,
    onCodeChange: (String) -> Unit,
    hasError: Boolean,
    verifying: Boolean,
    secondsLeft: Int,
    onResend: () -> Unit,
    onChangeEmail: () -> Unit,
    onContinue: () -> Unit,
    navBottom: androidx.compose.ui.unit.Dp,
    footerBottomPad: androidx.compose.ui.unit.Dp,
    fillHeight: Boolean = false
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val type = BuilderTheme.type

    Text(
        text = stringResource(R.string.verify_step).uppercase(),
        style = type.caps,
        color = colors.ink2,
        modifier = Modifier.entrance(2)
    )
    Text(
        text = stringResource(R.string.verify_title),
        style = type.authTitle,
        color = colors.ink,
        modifier = Modifier.entrance(3)
    )
    Text(
        text = buildAnnotatedString {
            append(sentTo)
            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold)) {
                append(email)
            }
            append(" ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "change_email",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = colors.ink,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ),
                    linkInteractionListener = object : LinkInteractionListener {
                        override fun onClick(link: LinkAnnotation) {
                            onChangeEmail()
                        }
                    }
                )
            ) {
                append(changeLabel)
            }
        },
        style = type.body,
        color = colors.ink2,
        modifier = Modifier.entrance(4)
    )

    Spacer(Modifier.height(dimens.blockGap))

    OtpField(
        value = code,
        onValueChange = onCodeChange,
        error = hasError,
        onComplete = { entered -> onContinue() },
        modifier = Modifier.entrance(5)
    )

    if (hasError) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Image(
                painter = painterResource(R.drawable.ph_lightning_regular),
                contentDescription = null,
                modifier = Modifier.size(dimens.tileSmallGlyph * 0.6f),
                colorFilter = ColorFilter.tint(colors.warn)
            )
            Spacer(Modifier.width(dimens.categoryGap))
            Text(
                text = stringResource(R.string.wrong_code),
                style = type.label.copy(fontWeight = FontWeight.SemiBold),
                color = colors.warn,
                modifier = Modifier.weight(1f)
            )
        }
    }

    Box(
        modifier = Modifier.heightIn(min = dimens.touch).entrance(6),
        contentAlignment = Alignment.CenterStart
    ) {
        if (secondsLeft > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.categoryGap * 2)
            ) {
                Image(
                    painter = painterResource(R.drawable.ph_timer_regular),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.tileSmallGlyph * 0.75f),
                    colorFilter = ColorFilter.tint(colors.ink2)
                )
                Text(
                    text = buildAnnotatedString {
                        append(resendIn)
                        withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold)) {
                            append(formatCountdown(secondsLeft))
                        }
                    },
                    style = type.link.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.ink2
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .heightIn(min = dimens.touch)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onResend
                    )
                    .padding(end = dimens.gutter),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = stringResource(R.string.resend_code),
                    style = type.link,
                    color = colors.accentText
                )
            }
        }
    }

    if (BuildConfig.DEBUG) {
        Text(
            text = stringResource(R.string.demo_code_hint),
            style = type.caption,
            color = colors.ink2,
            modifier = Modifier.padding(top = dimens.categoryGap * 2)
        )
    }

    if (fillHeight) {
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(dimens.blockGap))
    }

    PrimaryButton(
        text = stringResource(R.string.verify_continue),
        onClick = onContinue,
        enabled = !verifying,
        loading = verifying,
        modifier = Modifier.entrance(7)
    )

    Spacer(Modifier.height(dimens.gutter))

    Text(
        text = stringResource(R.string.verify_footer),
        style = type.caption,
        color = colors.ink2,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .entrance(8)
            .padding(bottom = footerBottomPad + navBottom)
    )
}

private fun formatCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}
