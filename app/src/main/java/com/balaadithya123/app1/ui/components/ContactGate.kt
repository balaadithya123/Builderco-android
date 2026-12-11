package com.balaadithya123.app1.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.theme.BrandOrange
import com.balaadithya123.app1.ui.theme.BrandOrangeSoft
import com.balaadithya123.app1.ui.theme.OnAccentInk
import com.balaadithya123.app1.ui.theme.SpaceGroteskFontFamily

/**
 * Central switch for "browsing only" guest mode. Buttons call [guard]; when the
 * visitor is not signed in the supplied sign-in request runs instead, so no tap
 * can silently do nothing.
 */
class ContactGate(
    val isSignedIn: Boolean,
    private val requestSignIn: (reason: String, action: (() -> Unit)?) -> Unit
) {
    fun guard(reason: String, action: () -> Unit) {
        if (isSignedIn) action() else requestSignIn(reason, action)
    }

    fun requireSignIn(reason: String) = requestSignIn(reason, null)
}

/** Default is unlocked so previews, tests and signed-in shells behave normally. */
val LocalContactGate = compositionLocalOf {
    ContactGate(isSignedIn = true) { _, action -> action?.invoke() }
}

/** Softens a screen the guest cannot use yet. Blur ≥ API 31, dimmed below. */
fun Modifier.guestLockBlur(locked: Boolean): Modifier = when {
    !locked -> this
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> blur(14.dp)
    else -> graphicsLayer { alpha = 0.28f }
}

@Composable
fun BcGuestLockOverlay(
    title: String,
    body: String,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
        )
        Surface(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandOrangeSoft,
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.3f)),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onSignIn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = OnAccentInk
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Sign in", color = OnAccentInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
