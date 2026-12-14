package com.balaadithya123.app1.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.balaadithya123.app1.ui.navigation.AppRoute
import com.balaadithya123.app1.ui.theme.*
import com.balaadithya123.app1.ui.components.design.BcCardShape

/**
 * Header brand mark from the Home redesign: an ink rounded square with the
 * accent notch, followed by the "Builderco" wordmark with "co" in the accent.
 */
@Composable
fun BuildercoBrandLogo(
    modifier: Modifier = Modifier,
    showWordmark: Boolean = true
) {
    val ink = MaterialTheme.colorScheme.onBackground
    Row(
        modifier = modifier.semantics { contentDescription = "Builderco Logo" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(ink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "B",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.background
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 5.dp, bottom = 5.dp)
                    .size(7.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BrandOrange)
            )
        }

        if (showWordmark) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = ink, fontWeight = FontWeight.ExtraBold)) {
                        append("Builder")
                    }
                    withStyle(SpanStyle(color = BrandOrange, fontWeight = FontWeight.ExtraBold)) {
                        append("co")
                    }
                },
                fontFamily = DisplayFontFamily,
                fontSize = 18.sp,
                letterSpacing = (-0.36).sp
            )
        }
    }
}

@Composable
fun HeroArchitecturalBackdrop(modifier: Modifier = Modifier) {
    val tint = Color(0xFFD9C3B0)
    val warmGold = Color(0xFFE7AD78)
    val bgFade = MaterialTheme.colorScheme.background

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(warmGold.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.78f, h * 0.38f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.78f, h * 0.38f)
        )

        drawRoundRect(
            color = tint.copy(alpha = 0.28f),
            topLeft = Offset(w * 0.56f, h * 0.14f),
            size = Size(w * 0.40f, h * 0.34f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            color = warmGold.copy(alpha = 0.32f),
            topLeft = Offset(w * 0.60f, h * 0.20f),
            size = Size(w * 0.14f, h * 0.22f)
        )
        drawRect(
            color = warmGold.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.77f, h * 0.20f),
            size = Size(w * 0.15f, h * 0.22f)
        )

        drawRoundRect(
            color = tint.copy(alpha = 0.34f),
            topLeft = Offset(w * 0.50f, h * 0.45f),
            size = Size(w * 0.48f, h * 0.38f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRect(
            color = warmGold.copy(alpha = 0.38f),
            topLeft = Offset(w * 0.55f, h * 0.51f),
            size = Size(w * 0.19f, h * 0.27f)
        )
        drawRect(
            color = warmGold.copy(alpha = 0.26f),
            topLeft = Offset(w * 0.78f, h * 0.51f),
            size = Size(w * 0.15f, h * 0.27f)
        )

        drawLine(
            color = tint.copy(alpha = 0.5f),
            start = Offset(w * 0.48f, h * 0.45f),
            end = Offset(w * 0.99f, h * 0.45f),
            strokeWidth = 3f
        )

        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(bgFade, bgFade.copy(alpha = 0.75f), Color.Transparent),
                startX = w * 0.30f,
                endX = w * 0.78f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, bgFade),
                startY = h * 0.62f,
                endY = h
            )
        )
    }
}

@Composable
fun TrustedVerifiedBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(BcCardShape)
            .clickable(onClick = onClick)
            .testTag("trusted_verified_banner"),
        shape = BcCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = "Trusted and verified professionals",
                tint = VerifiedEmerald,
                modifier = Modifier.size(20.dp)
            )
            val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
            Text(
                text = s.trustedTitle,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ServiceCategoryTile(
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val icon = when (title) {
        "Electrician" -> Icons.Rounded.Bolt
        "Plumber" -> Icons.Rounded.Plumbing
        "Cleaning" -> Icons.Rounded.CleaningServices
        "Painting" -> Icons.Rounded.ImagesearchRoller
        "Carpenter" -> Icons.Rounded.Handyman
        "Materials" -> Icons.Rounded.Inventory2
        else -> Icons.Rounded.Apps
    }
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag("service_tile_${title.lowercase()}"),
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = s.categoryLabel(title),
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MobileBottomNavBar(
    currentRoute: AppRoute,
    dueReminderCount: Int,
    onNavigate: (AppRoute) -> Unit
) {
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
    FloatingNavIsland(
        tabs = listOf(
            FloatingIslandTab(
                label = s.navHome,
                selected = currentRoute == AppRoute.Home,
                icon = if (currentRoute == AppRoute.Home) Icons.Rounded.Home else Icons.Outlined.Home,
                testTag = "nav_tab_home",
                onClick = { onNavigate(AppRoute.Home) }
            ),
            FloatingIslandTab(
                label = s.navBookings,
                selected = currentRoute == AppRoute.Bookings,
                icon = if (currentRoute == AppRoute.Bookings) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                badgeCount = dueReminderCount,
                testTag = "nav_tab_bookings",
                onClick = { onNavigate(AppRoute.Bookings) }
            ),
            FloatingIslandTab(
                label = s.navMessages,
                selected = currentRoute == AppRoute.Messages,
                icon = if (currentRoute == AppRoute.Messages) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                badgeCount = 1,
                testTag = "nav_tab_messages",
                onClick = { onNavigate(AppRoute.Messages) }
            ),
            FloatingIslandTab(
                label = s.navMore,
                selected = currentRoute == AppRoute.MoreHub,
                icon = Icons.Rounded.MoreHoriz,
                testTag = "nav_tab_more",
                onClick = { onNavigate(AppRoute.MoreHub) }
            )
        )
    )
}

@Composable
fun WorkerBottomNavBar(
    currentRoute: AppRoute,
    leadsCount: Int,
    onNavigate: (AppRoute) -> Unit
) {
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
    FloatingNavIsland(
        tabs = listOf(
            FloatingIslandTab(
                label = s.navDashboard,
                selected = currentRoute == AppRoute.WorkerDashboard,
                icon = Icons.Rounded.Dashboard,
                testTag = "worker_nav_dashboard",
                onClick = { onNavigate(AppRoute.WorkerDashboard) }
            ),
            FloatingIslandTab(
                label = s.navLeads,
                selected = currentRoute == AppRoute.WorkerLeads,
                icon = Icons.Rounded.NotificationsActive,
                badgeCount = leadsCount,
                testTag = "worker_nav_leads",
                onClick = { onNavigate(AppRoute.WorkerLeads) }
            ),
            FloatingIslandTab(
                label = s.navPassbook,
                selected = currentRoute == AppRoute.WorkerPassbook,
                icon = Icons.Rounded.ReceiptLong,
                testTag = "worker_nav_passbook",
                onClick = { onNavigate(AppRoute.WorkerPassbook) }
            ),
            FloatingIslandTab(
                label = s.navProfile,
                selected = currentRoute == AppRoute.WorkerAccount,
                icon = Icons.Rounded.Person,
                testTag = "worker_nav_profile",
                onClick = { onNavigate(AppRoute.WorkerAccount) }
            )
        )
    )
}

@Composable
fun AgencyBottomNavBar(
    currentRoute: AppRoute,
    callbacksCount: Int,
    onNavigate: (AppRoute) -> Unit
) {
    val s = com.balaadithya123.app1.ui.i18n.LocalAppStrings.current
    FloatingNavIsland(
        tabs = listOf(
            FloatingIslandTab(
                label = s.navOverview,
                selected = currentRoute == AppRoute.AgencyDashboard,
                icon = Icons.Rounded.Apartment,
                testTag = "agency_nav_overview",
                onClick = { onNavigate(AppRoute.AgencyDashboard) }
            ),
            FloatingIslandTab(
                label = s.navTeam,
                selected = currentRoute == AppRoute.AgencyTeam,
                icon = Icons.Rounded.Groups,
                testTag = "agency_nav_team",
                onClick = { onNavigate(AppRoute.AgencyTeam) }
            ),
            FloatingIslandTab(
                label = s.navProjects,
                selected = currentRoute == AppRoute.AgencyProjects,
                icon = Icons.Rounded.Assignment,
                testTag = "agency_nav_projects",
                onClick = { onNavigate(AppRoute.AgencyProjects) }
            ),
            FloatingIslandTab(
                label = s.navLeads,
                selected = currentRoute == AppRoute.AgencyAccount,
                icon = Icons.Rounded.Inbox,
                badgeCount = callbacksCount,
                testTag = "agency_nav_leads",
                onClick = { onNavigate(AppRoute.AgencyAccount) }
            )
        )
    )
}

@Composable
fun SupplierBottomNavBar(
    currentRoute: AppRoute,
    newQuotesCount: Int,
    onNavigate: (AppRoute) -> Unit
) {
    FloatingNavIsland(
        tabs = listOf(
            FloatingIslandTab(
                label = "Dashboard",
                selected = currentRoute == AppRoute.SupplierDashboard,
                icon = Icons.Rounded.Dashboard,
                testTag = "supplier_nav_dashboard",
                onClick = { onNavigate(AppRoute.SupplierDashboard) }
            ),
            FloatingIslandTab(
                label = "Catalogue",
                selected = currentRoute == AppRoute.SupplierCatalogue,
                icon = Icons.Rounded.Inventory2,
                testTag = "supplier_nav_catalogue",
                onClick = { onNavigate(AppRoute.SupplierCatalogue) }
            ),
            FloatingIslandTab(
                label = "Quotes",
                selected = currentRoute == AppRoute.SupplierQuotes,
                icon = Icons.Rounded.ReceiptLong,
                badgeCount = newQuotesCount,
                testTag = "supplier_nav_quotes",
                onClick = { onNavigate(AppRoute.SupplierQuotes) }
            ),
            FloatingIslandTab(
                label = "Profile",
                selected = currentRoute == AppRoute.SupplierBusinessProfile,
                icon = Icons.Rounded.Business,
                testTag = "supplier_nav_profile",
                onClick = { onNavigate(AppRoute.SupplierBusinessProfile) }
            )
        )
    )
}
