package app.audhd.tasktracker.ui.theme

import android.animation.ValueAnimator
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import app.audhd.tasktracker.domain.model.SensorySettings
import app.audhd.tasktracker.domain.model.ThemeChoice

@Immutable
data class EffectiveSensoryState(
    val calmMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val simpleLayout: Boolean = false,
    val highContrast: Boolean = false,
    val soundsEnabled: Boolean = false,
    val hapticsEnabled: Boolean = false,
)

val LocalSensoryState = staticCompositionLocalOf { EffectiveSensoryState() }

@Composable
fun QuietWayfinderTheme(
    settings: SensorySettings,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current

    // SR-4: Honor Android Remove Animations (ValueAnimator.areAnimatorsEnabled API 26+)
    // and never weaken system settings; in-app settings may only be stricter.
    val systemAnimatorsEnabled = ValueAnimator.areAnimatorsEnabled()
    val effectiveReducedMotion = !systemAnimatorsEnabled || settings.reducedMotion || settings.calmMode
    val effectiveHighContrast = settings.themeChoice == ThemeChoice.HIGH_CONTRAST_LIGHT ||
        settings.themeChoice == ThemeChoice.HIGH_CONTRAST_DARK

    val isDark = when (settings.themeChoice) {
        ThemeChoice.FOLLOW_SYSTEM -> systemDark
        ThemeChoice.LIGHT, ThemeChoice.HIGH_CONTRAST_LIGHT -> false
        ThemeChoice.DARK, ThemeChoice.HIGH_CONTRAST_DARK -> true
    }

    val baseScheme = when {
        settings.themeChoice == ThemeChoice.HIGH_CONTRAST_LIGHT -> HighContrastLightScheme
        settings.themeChoice == ThemeChoice.HIGH_CONTRAST_DARK -> HighContrastDarkScheme
        settings.useWallpaperColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> QuietWayfinderDarkScheme
        else -> QuietWayfinderLightScheme
    }

    val finalScheme = if (settings.calmMode && !effectiveHighContrast) {
        baseScheme.withCalmMode(isDark = isDark)
    } else {
        baseScheme
    }

    val effectiveSensory = EffectiveSensoryState(
        calmMode = settings.calmMode,
        reducedMotion = effectiveReducedMotion,
        simpleLayout = settings.simpleLayout,
        highContrast = effectiveHighContrast,
        soundsEnabled = settings.soundsEnabled && !settings.calmMode,
        hapticsEnabled = settings.hapticsEnabled && !settings.calmMode,
    )

    CompositionLocalProvider(LocalSensoryState provides effectiveSensory) {
        MaterialTheme(
            colorScheme = finalScheme,
            typography = quietWayfinderTypography(useSystemFont = settings.useSystemFont),
            shapes = QuietWayfinderShapes,
            content = content,
        )
    }
}
