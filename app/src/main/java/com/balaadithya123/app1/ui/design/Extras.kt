package com.balaadithya123.app1.ui.design

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.R
import com.balaadithya123.app1.ui.theme.BuilderTheme

/** Astryx bottom sheet with a title. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuilderBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = BuilderTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.bgTop,
        contentColor = colors.ink
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Text(title, style = BuilderTheme.type.wordmark, color = colors.ink)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** Astryx empty state: tile, title, one line and an optional action. */
@Composable
fun EmptyState(
    iconRes: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    val colors = BuilderTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BuilderTile(iconRes = iconRes, modifier = Modifier.popIn(0))
        Spacer(Modifier.height(4.dp))
        Text(title, style = BuilderTheme.type.title, color = colors.ink, textAlign = TextAlign.Center)
        Text(body, style = BuilderTheme.type.body, color = colors.ink2, textAlign = TextAlign.Center)
        if (actionLabel != null) {
            Spacer(Modifier.height(8.dp))
            BuilderButton(text = actionLabel, onClick = onAction, modifier = Modifier.widthIn(max = 240.dp))
        }
    }
}

/** Keeps scrolled content from running under the clock and battery icons. */
@Composable
fun StatusBarScrim(modifier: Modifier = Modifier) {
    val top = BuilderTheme.colors.bgTop
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(Brush.verticalGradient(listOf(top, top.copy(alpha = 0.92f))))
    )
}

/** Page header: optional back button, title, subtitle and up to two actions. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backTestTag: String = "screen_back",
    actions: @Composable () -> Unit = {}
) {
    val colors = BuilderTheme.colors
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (onBack != null) {
            BuilderIconButton(
                iconRes = R.drawable.ph_arrow_left_bold,
                contentDescription = "Back",
                onClick = onBack,
                modifier = Modifier.testTag(backTestTag)
            )
        }
        Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
            Text(
                text = title,
                style = BuilderTheme.type.wordmark,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = BuilderTheme.type.label,
                    color = colors.ink2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

/** Astryx Token: a small, quiet label for one fact. */
@Composable
fun Token(text: String, modifier: Modifier = Modifier, tint: Color = BuilderTheme.colors.ink2) {
    Text(
        text = text,
        style = BuilderTheme.type.caption.copy(fontWeight = FontWeight.Bold),
        color = tint,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

/** Astryx ToggleButton, used as a filter or suggestion chip. */
@Composable
fun FilterToggle(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BuilderTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    val fill by animateColorAsState(if (selected) colors.ink else colors.white, label = "toggleFill")
    val content by animateColorAsState(if (selected) colors.onInk else colors.ink, label = "toggleText")
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .pressScale(interaction, 0.94f)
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
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = BuilderTheme.type.link, color = content, maxLines = 1, softWrap = false)
    }
}

/** Astryx Stepper reduced to a segmented progress bar with a caption. */
@Composable
fun StepBar(current: Int, labels: List<String>, modifier: Modifier = Modifier) {
    val colors = BuilderTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.indices.forEach { index ->
                val color by animateColorAsState(
                    if (index <= current) colors.accent else colors.avatarBg,
                    label = "step"
                )
                Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(color))
            }
        }
        Text(
            text = "Step ${current + 1} of ${labels.size} \u00b7 ${labels[current]}",
            style = BuilderTheme.type.caption.copy(fontWeight = FontWeight.Bold),
            color = colors.ink2
        )
    }
}

/** Auto / Light / Dark. [mode] is null for Auto. */
@Composable
fun ThemeModeSelector(mode: Boolean?, onSelect: (Boolean?) -> Unit, modifier: Modifier = Modifier) {
    SegmentedControl(
        options = listOf("Auto", "Light", "Dark"),
        selectedIndex = when (mode) {
            null -> 0
            false -> 1
            true -> 2
        },
        onSelect = { onSelect(if (it == 0) null else it == 2) },
        modifier = modifier,
        testTags = listOf("theme_auto", "theme_light", "theme_dark")
    )
}

/** Height of the floating bar, so scrolling pages can end above it. 0 when no bar is shown. */
val LocalBarClearance = compositionLocalOf { 0.dp }

class ThemeControl(val mode: Boolean?, val onChange: (Boolean?) -> Unit)

val LocalThemeControl = compositionLocalOf { ThemeControl(null) {} }

/** The "Appearance" row used by every profile page. */
@Composable
fun ThemeSetting(modifier: Modifier = Modifier) {
    val control = LocalThemeControl.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Appearance", style = BuilderTheme.type.title, color = BuilderTheme.colors.ink)
        Text(
            "Auto follows your phone's setting.",
            style = BuilderTheme.type.label,
            color = BuilderTheme.colors.ink2
        )
        ThemeModeSelector(mode = control.mode, onSelect = control.onChange)
    }
}
