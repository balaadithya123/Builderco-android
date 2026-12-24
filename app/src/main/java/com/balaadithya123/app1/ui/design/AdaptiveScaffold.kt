package com.balaadithya123.app1.ui.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.ui.theme.BuilderTheme

/** Window width classes from docs/design/adaptive.json. */
enum class WindowWidthClass { Compact, Medium, Expanded }

@Immutable
data class AdaptiveMetrics(
    val widthClass: WindowWidthClass,
    /** Horizontal gutter for the shared content column. */
    val gutter: Dp,
    /** Max width of the shared content column; null means fill (compact). */
    val contentMaxWidth: Dp?
)

/** Reads the current window width class and its shared column metrics. */
@Composable
fun rememberAdaptiveMetrics(): AdaptiveMetrics {
    val dimens = BuilderTheme.dimens
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val widthClass = when {
        screenWidth < dimens.compactBreakpoint -> WindowWidthClass.Compact
        screenWidth < dimens.expandedBreakpoint -> WindowWidthClass.Medium
        else -> WindowWidthClass.Expanded
    }
    return when (widthClass) {
        WindowWidthClass.Compact -> AdaptiveMetrics(widthClass, dimens.gutter, null)
        WindowWidthClass.Medium -> AdaptiveMetrics(widthClass, dimens.gutterWide, dimens.contentMaxWidthMedium)
        WindowWidthClass.Expanded -> AdaptiveMetrics(widthClass, dimens.gutterWide, dimens.contentMaxWidthExpanded)
    }
}

/**
 * The ONE adaptive scaffold used by every screen. It draws the page background
 * gradient edge to edge across the whole window, then places the shared content
 * column (centred, width-limited on medium/expanded) and the bottom bar on the
 * same centred column. The metrics (gutter, max width) come from here; screens
 * must use [AdaptiveMetrics] rather than setting their own width.
 */
@Composable
fun AdaptiveScaffold(
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable BoxScope.(AdaptiveMetrics) -> Unit
) {
    val metrics = rememberAdaptiveMetrics()
    BuilderBackground(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(
                        if (metrics.contentMaxWidth != null) {
                            Modifier.widthIn(max = metrics.contentMaxWidth).fillMaxWidth()
                        } else {
                            Modifier.fillMaxWidth()
                        }
                    )
                    .fillMaxSize()
            ) {
                content(metrics)
            }
            StatusBarScrim(Modifier.align(Alignment.TopCenter))
            Box(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                bottomBar()
            }
        }
    }
}
