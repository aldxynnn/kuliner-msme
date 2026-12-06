package com.kuliner.msme.admin.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================================
// TAMPAH DAYLIGHT — Bright, Airy, Color-Disciplined POS Palette
// Harmonizes directly with Aroma Customer Web on clean warm surfaces + 1 accent.
// ============================================================================

// Arang (Charcoal ink — strictly for typography & crisp monochrome icons)
val Arang900 = Color(0xFF1B1411)
val Arang800 = Color(0xFF2D231E)
val Arang700 = Color(0xFF42362F)
val Arang500 = Color(0xFF6F6056)
val Arang400 = Color(0xFF96887D)

// Warm Paper Surfaces (Bright, glare-free, airy hierarchy)
val PlateWhite = Color(0xFFFFFFFF) // Primary crisp elevated cards, bars, sheets
val Nasi50 = Color(0xFFFBF7EF)     // Warm editorial surface & header tint
val Nasi100 = Color(0xFFF4EFE6)    // Soft airy main canvas
val Nasi200 = Color(0xFFE6DDD0)    // Crisp 1dp hairlines & subtle tracks
val Nasi300 = Color(0xFFD5C8B5)    // Input borders & perforation dots

// Sambal (The ONE Primary Brand Accent)
val Sambal50 = Color(0xFFFDF1ED)
val Sambal100 = Color(0xFFF9E1D9)
val Sambal200 = Color(0xFFF0C2B3)
val Sambal600 = Color(0xFFC2361F)  // Primary action & active indicator
val Sambal700 = Color(0xFF9E2716)

// Kremes (Restrained warm gold — subtle pending tint & metadata emphasis)
val Kremes100 = Color(0xFFFAF0DC)
val Kremes200 = Color(0xFFEDD6A6)
val Kremes400 = Color(0xFFE2A03A)
val Kremes700 = Color(0xFF8A5A12)

// Daun (Subtle muted sage-green — paid/ready/available status only)
val Daun100 = Color(0xFFE3EFE5)
val Daun200 = Color(0xFFC2DEC7)
val Daun600 = Color(0xFF2E6B3E)
val Daun700 = Color(0xFF22522E)

// Blirik (Subtle muted slate-teal — queued status only)
val Blirik100 = Color(0xFFE4EFF1)
val Blirik200 = Color(0xFFC2DBE0)
val Blirik600 = Color(0xFF24555E)

// Cabai (Subtle muted crimson — errors & destructive actions only)
val Cabai100 = Color(0xFFFAE6E3)
val Cabai200 = Color(0xFFECBDB7)
val Cabai800 = Color(0xFF8C2318)

// ============================================================================
// Backwards-Compatible Token Aliases
// ============================================================================
val AromaTerracotta = Sambal600
val AromaTerracottaDark = Sambal700
val AromaTerracottaLight = Kremes400
val AromaTerracottaSoft = Sambal100
val AromaTerracottaBorder = Sambal200

val AromaCream = Nasi100
val AromaCreamSoft = Nasi200
val AromaCreamTrack = Nasi200
val AromaReceiptBg = PlateWhite
val AromaSurface = PlateWhite

val AromaCharcoal = Arang900
val AromaInkSoft = Arang800
val AromaInkDivider = Arang700
val AromaTextSecondary = Arang700
val AromaTextMuted = Arang500

val AromaBorder = Nasi200
val AromaDivider = Nasi200

val AromaSuccess = Daun600
val AromaSuccessLive = Daun600
val AromaSuccessSoft = Daun100
val AromaSuccessBorder = Daun200

val AromaWarning = Kremes700
val AromaWarningSoft = Kremes100
val AromaWarningBorder = Kremes200

val AromaError = Cabai800
val AromaErrorSoft = Cabai100
val AromaErrorBorder = Cabai200

val AromaInfo = Blirik600
val AromaInfoSoft = Blirik100
val AromaInfoBorder = Blirik200

val PosBg = Nasi100
val PosSurface = PlateWhite
val PosPrimary = Sambal600
val PosPrimaryAccent = Kremes400
val PosSoftAccent = Sambal50
val PosMainText = Arang900
val PosSecondaryText = Arang700
val PosBorder = Nasi200
val PosSuccess = Daun600
val PosWarning = Kremes700
val PosError = Cabai800
