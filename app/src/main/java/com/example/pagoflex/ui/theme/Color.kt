package com.example.pagoflex.ui.theme

import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF2355D4)
val PrimaryDark = Color(0xFF1A3FA8)
val PrimaryLight = Color(0xFFD9E4FF)
val Secondary = Color(0xFF22C4A0)
val SecondaryDark = Color(0xFF137D67)

val Ink900 = Color(0xFF0F1723)
val Ink800 = Color(0xFF1E293B)
val Ink700 = Color(0xFF334155)
val Ink600 = Color(0xFF475569)
val Ink500 = Color(0xFF64748B)
val Ink400 = Color(0xFF94A3B8)
val Ink200 = Color(0xFFE2E8F0)
val Ink100 = Color(0xFFF1F5F9)
val Ink50 = Color(0xFFF8FAFC)

val Success = Color(0xFF17A083)
val SuccessBg = Color(0xFFEDFBF7)
val SuccessBorder = Color(0xFFA8E9D7)
val Error = Color(0xFFB91C1C)
val ErrorBg = Color(0xFFFEF2F2)
val ErrorBorder = Color(0xFFFECACA)
val Warning = Color(0xFFB45309)
val WarningBg = Color(0xFFFFFBEB)

val Surface = Color.White
val Background = Color.White

private val DarkPrimary = Color(0xFF6EB3FF)
private val DarkSecondary = Color(0xFF5EEAD4)
private val DarkInk100 = Color(0xFFF1F5F9)
private val DarkInk200 = Color(0xFFE2E8F0)
private val DarkInk400 = Color(0xFF94A3B8)
private val DarkInk500 = Color(0xFF64748B)
private val DarkInk600 = Color(0xFF475569)
private val DarkInk700 = Color(0xFF334155)
private val DarkInk800 = Color(0xFF1E293B)
private val DarkInk900 = Color(0xFF0F1723)

val LightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = Primary,
    primaryContainer = PrimaryLight,
    secondary = Secondary,
    secondaryContainer = SuccessBg,
    tertiary = Secondary,
    surface = Surface,
    background = Background,
    error = Error,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onSurface = Ink900,
    onBackground = Ink900,
    onError = Color.White,
    outline = Ink200,
    outlineVariant = Ink100,
    inverseSurface = Ink900,
    inverseOnSurface = Ink50,
    inversePrimary = DarkPrimary,
    surfaceTint = Primary,
)

val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    primary = DarkPrimary,
    primaryContainer = PrimaryDark,
    secondary = DarkSecondary,
    secondaryContainer = SecondaryDark,
    tertiary = DarkSecondary,
    surface = Ink900,
    background = Ink900,
    error = Color(0xFFFCA5A5),
    onPrimary = Ink900,
    onSecondary = Ink900,
    onTertiary = Ink900,
    onSurface = DarkInk100,
    onBackground = DarkInk100,
    onError = Ink900,
    outline = DarkInk600,
    outlineVariant = DarkInk700,
    inverseSurface = Ink50,
    inverseOnSurface = Ink900,
    inversePrimary = Primary,
    surfaceTint = DarkPrimary,
)