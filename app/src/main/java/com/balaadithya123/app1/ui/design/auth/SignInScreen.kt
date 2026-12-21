package com.balaadithya123.app1.ui.design.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.balaadithya123.app1.BuildConfig
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.design.BuilderBackground
import com.balaadithya123.app1.ui.design.BuilderLogo
import com.balaadithya123.app1.ui.design.BuilderTextField
import com.balaadithya123.app1.ui.design.FloatingTiles
import com.balaadithya123.app1.ui.design.OutlineButton
import com.balaadithya123.app1.ui.design.PrimaryButton
import com.balaadithya123.app1.ui.design.entrance
import com.balaadithya123.app1.ui.theme.BuilderTheme
import kotlinx.coroutines.launch

/**
 * Sign in: logo on top, floating tiles in the weighted middle, glass sheet with
 * the email form anchored to the bottom. The column scrolls when the keyboard
 * or large font scale leaves less room than the sheet needs.
 */
@Composable
fun SignInScreen(
    onCodeSent: (email: String) -> Unit,
    onGoogle: () -> Unit,
    googleEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val shapes = BuilderTheme.shapes
    val type = BuilderTheme.type

    val repository = rememberAuthRepository()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var email by remember { mutableStateOf("") }
    var showEmailError by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }

    val googleNotSetup = stringResource(R.string.google_not_setup)
    val sendFailed = stringResource(R.string.send_failed)
    // Release hides Google and the "or" divider until the backend + flag exist.
    val googleVisible = googleEnabled || BuildConfig.DEBUG
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun submit() {
        if (sending) return
        val normalized = normalizeEmail(email)
        if (!isValidEmail(normalized)) {
            showEmailError = true
            return
        }
        showEmailError = false
        sending = true
        scope.launch {
            val result = try {
                repository?.startEmailLogin(normalized)
            } catch (e: Exception) {
                AuthResult.Failure(e.message.orEmpty())
            } finally {
                sending = false
            }
            when (result) {
                AuthResult.Sent, AuthResult.Success -> onCodeSent(normalized)
                is AuthResult.Failure, null -> snackbarHostState.showSnackbar(sendFailed)
            }
        }
    }

    BuilderBackground(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize().imePadding()) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                val viewportHeight = maxHeight
                Column(
                    modifier = Modifier
                        .widthIn(max = dimens.contentMaxWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = viewportHeight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(
                                start = dimens.gutter,
                                end = dimens.gutter,
                                top = dimens.navBottomInset,
                                bottom = dimens.navBottomInset
                            )
                            .heightIn(min = dimens.touch),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Entrance mapping (reference delay -> entrance(index) = index * 70ms):
                        // logo 0.00s -> 0, sheet 0.15s -> 2, title 0.25s -> 3, body 0.32s -> 4,
                        // form 0.40s -> 5, divider 0.48s -> 6, google 0.54s -> 7,
                        // trust 0.60s -> 8, legal 0.64s -> 9.
                        BuilderLogo(modifier = Modifier.entrance(0))
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        FloatingTiles()
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .entrance(2)
                            .shadow(
                                elevation = dimens.shadowGlassElevation,
                                shape = shapes.authSheet,
                                ambientColor = colors.ink.copy(alpha = 0.18f),
                                spotColor = colors.ink.copy(alpha = 0.30f)
                            )
                            .clip(shapes.authSheet)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        colors.white.copy(alpha = 0.95f),
                                        colors.white.copy(alpha = 0.80f)
                                    )
                                )
                            )
                            .padding(
                                start = dimens.gutter,
                                end = dimens.gutter,
                                top = dimens.blockGap + dimens.categoryGap,
                                bottom = dimens.sheetBottomMin + navBottom
                            ),
                        verticalArrangement = Arrangement.spacedBy(dimens.gutter)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().entrance(3),
                            verticalArrangement = Arrangement.spacedBy(dimens.categoryGap * 2)
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    append(stringResource(R.string.sign_in_title_line1))
                                    append("\n")
                                    withStyle(SpanStyle(color = colors.accent)) {
                                        append(stringResource(R.string.sign_in_title_line2))
                                    }
                                },
                                style = type.authTitle,
                                color = colors.ink
                            )
                            Text(
                                text = stringResource(R.string.sign_in_body),
                                style = type.body,
                                color = colors.ink2,
                                modifier = Modifier.entrance(4)
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth().entrance(5),
                            verticalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                        ) {
                            BuilderTextField(
                                value = email,
                                onValueChange = { next ->
                                    email = next
                                    if (showEmailError) showEmailError = false
                                },
                                enabled = !sending,
                                isError = showEmailError,
                                imeAction = ImeAction.Send,
                                onImeAction = { submit() },
                                keyboardType = KeyboardType.Email
                            )
                            PrimaryButton(
                                text = stringResource(
                                    if (sending) R.string.sending else R.string.send_code
                                ),
                                onClick = { submit() },
                                enabled = !sending,
                                loading = sending,
                                showArrow = true
                            )
                        }

                        if (googleVisible) {
                            Row(
                                modifier = Modifier.fillMaxWidth().entrance(6),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimens.carouselGap)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(dimens.hairline)
                                        .background(colors.divider)
                                )
                                Text(
                                    text = stringResource(R.string.or_separator),
                                    style = type.label.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.ink2
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(dimens.hairline)
                                        .background(colors.divider)
                                )
                            }

                            OutlineButton(
                                text = stringResource(R.string.continue_with_google),
                                onClick = {
                                    if (googleEnabled) {
                                        onGoogle()
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(googleNotSetup)
                                        }
                                    }
                                },
                                iconRes = R.drawable.ph_google_logo_bold,
                                enabled = !sending,
                                modifier = Modifier.entrance(7)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().entrance(8),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ph_seal_check_fill),
                                contentDescription = null,
                                modifier = Modifier.size(dimens.tileSmallGlyph * 0.62f),
                                colorFilter = ColorFilter.tint(colors.ok)
                            )
                            Spacer(Modifier.width(dimens.categoryGap * 1.5f))
                            Text(
                                text = stringResource(R.string.trust_line),
                                style = type.caption,
                                color = colors.ink2,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }

                        Text(
                            text = buildAnnotatedString {
                                append(stringResource(R.string.legal_prefix))
                                withStyle(
                                    SpanStyle(
                                        color = colors.ink,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append(stringResource(R.string.legal_terms))
                                }
                                append(stringResource(R.string.legal_and))
                                withStyle(
                                    SpanStyle(
                                        color = colors.ink,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append(stringResource(R.string.legal_privacy))
                                }
                                append(stringResource(R.string.legal_suffix))
                            },
                            style = type.caption,
                            color = colors.ink2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().entrance(9)
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = dimens.contentMaxWidth)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = dimens.gutter, vertical = dimens.blockGap)
            ) { data ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = dimens.shadowTileElevation,
                            shape = shapes.button,
                            ambientColor = colors.ink.copy(alpha = 0.20f),
                            spotColor = colors.ink.copy(alpha = 0.35f)
                        )
                        .clip(shapes.button)
                        .background(colors.ink)
                        .padding(
                            horizontal = dimens.gutter,
                            vertical = dimens.carouselGap + dimens.categoryGap
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.visuals.message,
                        style = type.label.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onInk,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
