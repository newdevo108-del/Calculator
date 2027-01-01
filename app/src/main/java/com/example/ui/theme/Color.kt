package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Primary brand accent — tactile industrial copper / warm amber
val AmberCore = Color(0xFFFF7A18)
val AmberBright = Color(0xFFFF9A42)
val AmberLightMode = Color(0xFFE05E00)
val AmberSoftDark = Color(0xFF2B1E14)
val AmberSoftLight = Color(0xFFFFEFE3)

// Dark (AMOLED black + deep slate) palette
val DarkBg = Color(0xFF050608)
val DarkSurface = Color(0xFF0E1015)
val DarkSurfaceHigh = Color(0xFF171A22)
val DarkKeyNumber = Color(0xFF14171F)
val DarkKeyUtility = Color(0xFF212632)
val DarkKeySci = Color(0xFF11141B)
val DarkKeyBorder = Color(0xFF222734)
val DarkTextPrimary = Color(0xFFF5F6F8)
val DarkTextSecondary = Color(0xFF98A0B0)
val DarkClearBg = Color(0xFF2A191B)
val DarkClearText = Color(0xFFFF7D85)
val DarkError = Color(0xFFFF6B73)

// Light (Clean Alabaster + soft mineral gray) palette
val LightBg = Color(0xFFF4F6F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceHigh = Color(0xFFEBEFF5)
val LightKeyNumber = Color(0xFFFFFFFF)
val LightKeyUtility = Color(0xFFE3E8F0)
val LightKeySci = Color(0xFFEAEEF4)
val LightKeyBorder = Color(0xFFDDE3EC)
val LightTextPrimary = Color(0xFF11151C)
val LightTextSecondary = Color(0xFF5D6676)
val LightClearBg = Color(0xFFFCE8E9)
val LightClearText = Color(0xFFC62839)
val LightError = Color(0xFFC62839)

@Immutable
data class CalcKeyPalette(
    val numberBg: Color,
    val numberContent: Color,
    val utilityBg: Color,
    val utilityContent: Color,
    val operatorBg: Color,
    val operatorContent: Color,
    val sciBg: Color,
    val sciContent: Color,
    val clearBg: Color,
    val clearContent: Color,
    val equalsGradientStart: Color,
    val equalsGradientEnd: Color,
    val equalsContent: Color,
    val keyBorder: Color,
    val displayCard: Color,
    val previewText: Color,
    val subtleDivider: Color,
)

val DarkKeyPalette = CalcKeyPalette(
    numberBg = DarkKeyNumber,
    numberContent = DarkTextPrimary,
    utilityBg = DarkKeyUtility,
    utilityContent = DarkTextPrimary,
    operatorBg = AmberSoftDark,
    operatorContent = AmberBright,
    sciBg = DarkKeySci,
    sciContent = Color(0xFFC9D0DC),
    clearBg = DarkClearBg,
    clearContent = DarkClearText,
    equalsGradientStart = AmberCore,
    equalsGradientEnd = AmberBright,
    equalsContent = Color(0xFF0A0A0A),
    keyBorder = DarkKeyBorder,
    displayCard = DarkSurface,
    previewText = DarkTextSecondary,
    subtleDivider = Color(0xFF1D212B),
)

val LightKeyPalette = CalcKeyPalette(
    numberBg = LightKeyNumber,
    numberContent = LightTextPrimary,
    utilityBg = LightKeyUtility,
    utilityContent = LightTextPrimary,
    operatorBg = AmberSoftLight,
    operatorContent = AmberLightMode,
    sciBg = LightKeySci,
    sciContent = Color(0xFF394252),
    clearBg = LightClearBg,
    clearContent = LightClearText,
    equalsGradientStart = AmberLightMode,
    equalsGradientEnd = AmberCore,
    equalsContent = Color.White,
    keyBorder = LightKeyBorder,
    displayCard = LightSurface,
    previewText = LightTextSecondary,
    subtleDivider = Color(0xFFDCE2EB),
)
