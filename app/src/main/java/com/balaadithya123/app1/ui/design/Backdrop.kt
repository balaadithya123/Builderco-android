package com.balaadithya123.app1.ui.design

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/** Real backdrop blur for the glass bar, with no extra library. */
val supportsBackdropBlur: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** The recorded page content that glass surfaces blur. */
class Backdrop(val layer: GraphicsLayer) {
    var origin: Offset = Offset.Zero
}

val LocalBackdrop = compositionLocalOf<Backdrop?> { null }

@Composable
fun rememberBackdrop(): Backdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { Backdrop(layer) }
}

/** Put on the page content. The glass bar must NOT be a child of this node. */
fun Modifier.recordBackdrop(backdrop: Backdrop): Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
    .drawWithContent {
        if (supportsBackdropBlur) {
            backdrop.layer.record {
                this@drawWithContent.drawContent()
            }
            drawLayer(backdrop.layer)
        } else {
            drawContent()
        }
    }

/** Draws the blurred page behind this node. Clip to a shape before calling. */
@Composable
fun Modifier.blurBackdrop(radius: Dp): Modifier {
    val backdrop = LocalBackdrop.current
    if (backdrop == null || !supportsBackdropBlur) return this
    val blurred = rememberGraphicsLayer()
    var position by remember { mutableStateOf(Offset.Zero) }
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .drawBehind {
            val px = radius.toPx()
            val layerSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
            blurred.record(size = layerSize) {
                translate(backdrop.origin.x - position.x, backdrop.origin.y - position.y) {
                    drawLayer(backdrop.layer)
                }
            }
            blurred.renderEffect = BlurEffect(px, px, TileMode.Clamp)
            drawLayer(blurred)
        }
}
