package com.balaadithya123.app1.ui.theme

import androidx.compose.ui.graphics.Color

// Builderco palette — derived from the Home redesign prototype.
//
// The prototype exposes one accent (default #CF4510, a warm terracotta) and
// keeps WhatsApp/available green as a separate status colour. Light is the
// default: warm paper canvas, ink text, white cards with a hairline warm
// border. Dark is the same identity at night on warm charcoal.
//
// `BrandOrange`, `BrandGreen` and friends keep their old names because screens
// reference them; values now come from the prototype.

// Accent (terracotta) + status
val BrandOrange = Color(0xFFCF4510)
val BrandOrangeDeep = Color(0xFFB23A0C)
val BrandOrangeSoft = Color(0x1FCF4510)
val BrandCoral = BrandOrangeDeep

val BrandGreen = Color(0xFF0F7A3E)
val BrandGreenDeep = Color(0xFF0B6B35)
val BrandGreenBright = Color(0xFF16A34A)
val BrandGreenSoft = Color(0x1F0F7A3E)

val WhatsAppGreen = BrandGreen
val VerifiedBlue = Color(0xFF2F5BD3)
val VerifiedEmerald = Color(0xFF0B6B35)
val StarAmber = Color(0xFFE8A317)
val StarAmberDeep = Color(0xFFB87F00)
val WarningAmber = Color(0xFFB87F00)
val DangerRose = Color(0xFFB42318)

// Dark theme
val DarkBackground = Color(0xFF14100D)
val DarkSurface = Color(0xFF1F1915)
val DarkSurfaceElevated = Color(0xFF29211B)
val DarkSurfaceHighest = Color(0xFF33291F)
val DarkBorder = Color(0xFF4A3B2E)
val DarkTextPrimary = Color(0xFFF7F2EA)
val DarkTextSecondary = Color(0xFFBCAF9F)

// Light theme — the paper canvas from the prototype
val LightBackground = Color(0xFFF5EEE6)
val LightBackgroundWarm = Color(0xFFEADFD3)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceWarm = Color(0xFFF2E9DE)
val LightBorder = Color(0xFFE7DACB)
val LightBorderStrong = Color(0xFFD9CABB)
val LightOutlineStrong = Color(0xFF8A7B6E)
val LightTextPrimary = Color(0xFF1A1411)
val LightTextSecondary = Color(0xFF6B5E54)
val LightTextMuted = Color(0xFF7A6C61)

// Tinted containers
val AccentContainer = Color(0xFFFBE7DE)
val LightGreenContainer = Color(0xFFE3F4E9)
val DarkAccentContainer = Color(0xFF3A1D10)
val DarkGreenContainer = Color(0xFF12341F)

// Legacy container names kept as aliases.
val LightOrangeContainer = AccentContainer
val DarkOrangeContainer = DarkAccentContainer

// Legible ink on an accent or white fill.
val OnAccentInk = Color(0xFFFFFFFF)

// Solid dark used by the floating navigation island and the footer block.
val BannerDarkBg = Color(0xFF1A1411)
val BannerSkylineGold = Color(0xFFE3A98A)

// Decorative tile palette used by service + material tiles.
val TileCream = Color(0xFFFBEFC9)
val TileCreamInk = Color(0xFF7A5200)
val TileBlue = Color(0xFFDCE9F5)
val TileBlueInk = Color(0xFF1D4E89)
val TileMint = Color(0xFFD9EFE3)
val TileMintInk = Color(0xFF136B46)
val TilePeach = Color(0xFFFBE0D6)
val TilePeachInk = Color(0xFF9A3412)
val TileSand = Color(0xFFEFE0CC)
val TileSandInk = Color(0xFF6B4423)
val TileClay = Color(0xFFF1D9CF)
val TileClayInk = Color(0xFF8B3A2B)
val TileAqua = Color(0xFFD6ECEF)
val TileAquaInk = Color(0xFF0E5C6B)
val TileGold = Color(0xFFF6D56A)
