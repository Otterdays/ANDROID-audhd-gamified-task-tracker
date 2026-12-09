package app.audhd.tasktracker.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Standard Light — Quiet Wayfinder Timetable (DESIGN.md, docs/09)
val WarmStoneLight = Color(0xFFF5F4EE)
val ActivePaperLight = Color(0xFFFFFFFF)
val PaperCardLight = Color(0xFFFCFBF7)
val StationRailLight = Color(0xFFE9E8DF)
val RecessedTrackLight = Color(0xFFE6E6DD)
val DeepMineralInkLight = Color(0xFF1B211F)
val MutedSlateInkLight = Color(0xFF47524D)
val InteractiveBorderLight = Color(0xFF6B7570)
val StructuralHairlineLight = Color(0xFFDCDCD1)

val WayfinderPineLight = Color(0xFF1E5A46)
val PineInkLight = Color(0xFFF8FAF8)
val SoftPineContainerLight = Color(0xFFCFE5D9)
val DeepPineInkLight = Color(0xFF123C2D)

val TimetableOchreLight = Color(0xFF854D0E)
val OchreInkLight = Color(0xFFFFFBF5)
val WarmOchreContainerLight = Color(0xFFF4E4CB)
val DeepOchreInkLight = Color(0xFF5C3408)

val QuietSlateLight = Color(0xFF2F5168)
val SlateInkLight = Color(0xFFF7FAFC)
val MistSlateContainerLight = Color(0xFFD7E6F0)
val DeepSlateInkLight = Color(0xFF1C3547)

val MutedClayErrorLight = Color(0xFF9E3B2E)
val ClayInkLight = Color(0xFFFFF9F8)
val MutedClayContainerLight = Color(0xFFF7E0DD)
val DeepClayInkLight = Color(0xFF5F1E16)

// Standard Dark — First-class Deep Pine-Slate (not an invert)
val WarmStoneDark = Color(0xFF151918)
val ActivePaperDark = Color(0xFF222926)
val PaperCardDark = Color(0xFF1D2321)
val StationRailDark = Color(0xFF232927)
val RecessedTrackDark = Color(0xFF2B3330)
val DeepMineralInkDark = Color(0xFFE8ECE9)
val MutedSlateInkDark = Color(0xFFB2BCB7)
val InteractiveBorderDark = Color(0xFF7F8B86)
val StructuralHairlineDark = Color(0xFF2E3633)

val WayfinderPineDark = Color(0xFF8FD1B5)
val PineInkDark = Color(0xFF0B291E)
val SoftPineContainerDark = Color(0xFF1C4939)
val DeepPineInkDark = Color(0xFFD6F0E4)

val TimetableOchreDark = Color(0xFFE8BA72)
val OchreInkDark = Color(0xFF2B1803)
val WarmOchreContainerDark = Color(0xFF4D3310)
val DeepOchreInkDark = Color(0xFFF7DFB8)

val QuietSlateDark = Color(0xFF9AC4DE)
val SlateInkDark = Color(0xFF112533)
val MistSlateContainerDark = Color(0xFF234054)
val DeepSlateInkDark = Color(0xFFD8ECF7)

val MutedClayErrorDark = Color(0xFFF09A8E)
val ClayInkDark = Color(0xFF3D110B)
val MutedClayContainerDark = Color(0xFF5A211A)
val DeepClayInkDark = Color(0xFFFADAD5)

// High-Contrast Light & Dark (AR-7, SR-6)
val HighContrastGroundLight = Color(0xFFFAF9F5)
val HighContrastInkLight = Color(0xFF0F1412)
val HighContrastPineLight = Color(0xFF114232)
val HighContrastOchreLight = Color(0xFF693B06)
val HighContrastOutlineLight = Color(0xFF3D4742)

val HighContrastGroundDark = Color(0xFF0D100F)
val HighContrastInkDark = Color(0xFFF5F7F6)
val HighContrastPineDark = Color(0xFFA8E5CA)
val HighContrastOchreDark = Color(0xFFF5CE8A)
val HighContrastOutlineDark = Color(0xFFA3B0AA)

val QuietWayfinderLightScheme: ColorScheme = lightColorScheme(
    primary = WayfinderPineLight,
    onPrimary = PineInkLight,
    primaryContainer = SoftPineContainerLight,
    onPrimaryContainer = DeepPineInkLight,
    secondary = TimetableOchreLight,
    onSecondary = OchreInkLight,
    secondaryContainer = WarmOchreContainerLight,
    onSecondaryContainer = DeepOchreInkLight,
    tertiary = QuietSlateLight,
    onTertiary = SlateInkLight,
    tertiaryContainer = MistSlateContainerLight,
    onTertiaryContainer = DeepSlateInkLight,
    error = MutedClayErrorLight,
    onError = ClayInkLight,
    errorContainer = MutedClayContainerLight,
    onErrorContainer = DeepClayInkLight,
    background = WarmStoneLight,
    onBackground = DeepMineralInkLight,
    surface = WarmStoneLight,
    onSurface = DeepMineralInkLight,
    surfaceVariant = StationRailLight,
    onSurfaceVariant = MutedSlateInkLight,
    surfaceContainerLowest = ActivePaperLight,
    surfaceContainerLow = PaperCardLight,
    surfaceContainer = StationRailLight,
    surfaceContainerHigh = RecessedTrackLight,
    surfaceContainerHighest = Color(0xFFDDDDD3),
    outline = InteractiveBorderLight,
    outlineVariant = StructuralHairlineLight,
)

val QuietWayfinderDarkScheme: ColorScheme = darkColorScheme(
    primary = WayfinderPineDark,
    onPrimary = PineInkDark,
    primaryContainer = SoftPineContainerDark,
    onPrimaryContainer = DeepPineInkDark,
    secondary = TimetableOchreDark,
    onSecondary = OchreInkDark,
    secondaryContainer = WarmOchreContainerDark,
    onSecondaryContainer = DeepOchreInkDark,
    tertiary = QuietSlateDark,
    onTertiary = SlateInkDark,
    tertiaryContainer = MistSlateContainerDark,
    onTertiaryContainer = DeepSlateInkDark,
    error = MutedClayErrorDark,
    onError = ClayInkDark,
    errorContainer = MutedClayContainerDark,
    onErrorContainer = DeepClayInkDark,
    background = WarmStoneDark,
    onBackground = DeepMineralInkDark,
    surface = WarmStoneDark,
    onSurface = DeepMineralInkDark,
    surfaceVariant = StationRailDark,
    onSurfaceVariant = MutedSlateInkDark,
    surfaceContainerLowest = ActivePaperDark,
    surfaceContainerLow = PaperCardDark,
    surfaceContainer = StationRailDark,
    surfaceContainerHigh = RecessedTrackDark,
    surfaceContainerHighest = Color(0xFF343D39),
    outline = InteractiveBorderDark,
    outlineVariant = StructuralHairlineDark,
)

val HighContrastLightScheme: ColorScheme = QuietWayfinderLightScheme.copy(
    background = HighContrastGroundLight,
    surface = HighContrastGroundLight,
    onBackground = HighContrastInkLight,
    onSurface = HighContrastInkLight,
    onSurfaceVariant = Color(0xFF28302C),
    primary = HighContrastPineLight,
    secondary = HighContrastOchreLight,
    outline = HighContrastOutlineLight,
    outlineVariant = HighContrastOutlineLight,
)

val HighContrastDarkScheme: ColorScheme = QuietWayfinderDarkScheme.copy(
    background = HighContrastGroundDark,
    surface = HighContrastGroundDark,
    onBackground = HighContrastInkDark,
    onSurface = HighContrastInkDark,
    onSurfaceVariant = Color(0xFFD4DDD8),
    primary = HighContrastPineDark,
    secondary = HighContrastOchreDark,
    outline = HighContrastOutlineDark,
    outlineVariant = HighContrastOutlineDark,
)

/**
 * Calm / Quiet Mode desaturates secondary and tertiary containers toward neutral stone
 * while preserving >=4.5:1 text contrast (SR-5).
 */
fun ColorScheme.withCalmMode(isDark: Boolean): ColorScheme = copy(
    secondaryContainer = if (isDark) StationRailDark else StationRailLight,
    onSecondaryContainer = onSurface,
    tertiaryContainer = if (isDark) StationRailDark else StationRailLight,
    onTertiaryContainer = onSurface,
    primaryContainer = if (isDark) RecessedTrackDark else StationRailLight,
    onPrimaryContainer = onSurface,
)
