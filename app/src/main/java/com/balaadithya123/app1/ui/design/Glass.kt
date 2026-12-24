package com.balaadithya123.app1.ui.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.ui.theme.BuilderTheme

/** Soft outer shadow drawn only outside [shape], so a translucent fill stays clear. */
fun Modifier.outerShadow(shape: Shape, color: Color): Modifier = drawBehind {
    val hole = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawBehind)) }
    clipPath(hole, ClipOp.Difference) {
        for (i in 1..7) {
            val grow = i * 1.6f * density
            drawRoundRect(
                color = color.copy(alpha = 0.018f),
                topLeft = Offset(-grow, -grow + 6f * density),
                size = Size(size.width + grow * 2, size.height + grow * 2),
                cornerRadius = CornerRadius(size.height / 2 + grow)
            )
        }
    }
}

@Composable
private fun PillButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    filled: Boolean,
    content: @Composable RowScope.() -> Unit
) {
    val colors = BuilderTheme.colors
    val dimens = BuilderTheme.dimens
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(dimens.buttonRadius)
    val fill = if (filled) {
        Brush.linearGradient(listOf(colors.orbInner, colors.orbOuter))
    } else {
        Brush.verticalGradient(listOf(colors.white.copy(alpha = 0.95f), colors.white.copy(alpha = 0.70f)))
    }
    val contentColor = if (filled) colors.onAccent else colors.ink
    Row(
        modifier = modifier
            .heightIn(min = 46.dp)
            .pressScale(interaction, 0.95f)
            .clip(shape)
            .background(fill, alpha = if (enabled) 1f else 0.4f)
            .border(1.dp, if (filled) Color.White.copy(alpha = 0.22f) else colors.line, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColor,
            LocalTextStyle provides BuilderTheme.type.button.copy(color = Color.Unspecified)
        ) { content() }
    }
}

/** Primary action inside cards and dialogs. Takes the same arguments as Material's Button. */
@Composable
fun BcButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit
) = PillButton(onClick, modifier, enabled, filled = true, content = content)

/** Quiet glass action. Takes the same arguments as Material's OutlinedButton. */
@Composable
fun BcGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape? = null,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit
) = PillButton(onClick, modifier, enabled, filled = false, content = content)

/** Floating "add" pill. Takes the same arguments as Material's ExtendedFloatingActionButton. */
@Composable
fun BcPillFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(27.dp)
    PillButton(
        onClick = onClick,
        modifier = modifier.outerShadow(shape, BuilderTheme.colors.accent).height(54.dp),
        enabled = true,
        filled = true,
        content = content
    )
}

/** Selectable chip. Takes the same arguments as Material's FilterChip. */
@Composable
fun BcChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = BuilderTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    val fill by animateColorAsState(if (selected) colors.ink else colors.white.copy(alpha = 0.80f), label = "chipFill")
    val content by animateColorAsState(if (selected) colors.onInk else colors.ink, label = "chipText")
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .pressScale(interaction, 0.93f)
            .clip(shape)
            .background(fill)
            .border(1.dp, if (selected) colors.ink else colors.line, shape)
            .toggleable(
                value = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onValueChange = { onClick() }
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides content,
            LocalTextStyle provides BuilderTheme.type.link.copy(color = Color.Unspecified)
        ) {
            leadingIcon?.invoke()
            label()
        }
    }
}

/** A list item that fades and rises into place the first time it is shown. */
fun LazyListScope.riseItem(index: Int, content: @Composable LazyItemScope.() -> Unit) = item {
    val scope = this
    Column(Modifier.fillMaxWidth().entrance(index)) { scope.content() }
}

/** [riseItem] for a list of records, each a beat after the one before. */
fun <T> LazyListScope.riseItems(
    list: List<T>,
    key: (T) -> Any,
    content: @Composable LazyItemScope.(T) -> Unit
) = itemsIndexed(list, key = { _, value -> key(value) }) { position, value ->
    val scope = this
    Column(Modifier.animateItem().fillMaxWidth().entrance(minOf(position + 1, 6))) { scope.content(value) }
}
