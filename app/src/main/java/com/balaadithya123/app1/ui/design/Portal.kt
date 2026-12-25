package com.balaadithya123.app1.ui.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.balaadithya123.app1.ui.theme.BuilderTheme

/* Building blocks shared by the worker and agency dashboards. */

data class PortalStat(val value: String, val label: String, val iconRes: Int)

@Composable
private fun IconBadge(iconRes: Int, size: Int = 36) {
    val colors = BuilderTheme.colors
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.accent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size((size / 2 + 2).dp),
            colorFilter = ColorFilter.tint(colors.accentText)
        )
    }
}

/** Two across on phones, four across on wide screens, so labels are never squeezed. */
@Composable
fun StatGrid(stats: List<PortalStat>, wide: Boolean, modifier: Modifier = Modifier) {
    val columns = if (wide) 4 else 2
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stats.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { stat ->
                    GlassSurface(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(stat.iconRes)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(stat.value, style = BuilderTheme.type.wordmark, color = BuilderTheme.colors.ink, maxLines = 1)
                                Text(
                                    stat.label,
                                    style = BuilderTheme.type.caption,
                                    color = BuilderTheme.colors.ink2,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Square shortcut: icon, name, count. Used three or two across. */
@Composable
fun ActionTile(
    label: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    testTag: String = ""
) {
    val interaction = remember { MutableInteractionSource() }
    GlassSurface(
        modifier = modifier
            .pressScale(interaction, 0.96f)
            .testTag(testTag)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 14.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            IconBadge(iconRes, 40)
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = BuilderTheme.type.label,
                color = BuilderTheme.colors.ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (count != null) {
                Text(count.toString(), style = BuilderTheme.type.title, color = BuilderTheme.colors.accentText)
            }
        }
    }
}

@Composable
fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    val colors = BuilderTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = BuilderTheme.type.title, color = if (enabled) colors.ink else colors.ink2)
            Text(subtitle, style = BuilderTheme.type.caption, color = colors.ink2)
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.ink2,
                uncheckedTrackColor = colors.iconButtonBg,
                uncheckedBorderColor = colors.line
            )
        )
    }
}

@Composable
private fun RoundAction(iconRes: Int, description: String, testTag: String, onClick: () -> Unit) {
    val colors = BuilderTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colors.iconButtonBg)
            .testTag(testTag)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = description,
            modifier = Modifier.size(20.dp),
            colorFilter = ColorFilter.tint(colors.ink)
        )
    }
}

/** A code to copy or share (referral code, agency invite code). */
@Composable
fun CodeCard(
    title: String,
    code: String,
    subtitle: String,
    copyIconRes: Int,
    shareIconRes: Int,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    copyTag: String,
    shareTag: String
) {
    val colors = BuilderTheme.colors
    GlassSurface(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                Text(title, style = BuilderTheme.type.label, color = colors.ink2)
                Text(code, style = BuilderTheme.type.wordmark, color = colors.accentText, maxLines = 1)
                Text(subtitle, style = BuilderTheme.type.caption, color = colors.ink2)
            }
            RoundAction(copyIconRes, "Copy code", copyTag, onCopy)
            Spacer(Modifier.width(8.dp))
            RoundAction(shareIconRes, "Share code", shareTag, onShare)
        }
    }
}
