package `in`.visheshraghuvanshi.gitaverse.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode

/** Material You (wallpaper colours) exists from Android 12 (API 31). */
val MaterialYouSupported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** Whether the current [mode] resolves to dark right now. */
@Composable
fun isDarkTheme(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.System -> isSystemInDarkTheme()
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}

/**
 * The colour scheme for a theme. Material You falls back to the GitaVerse colours on Android 11 and older.
 * Every theme defines every role the app uses, so no screen needs to know which one is active.
 */
@Composable
fun colorSchemeFor(theme: AppTheme, dark: Boolean, amoled: Boolean = false): ColorScheme =
    colorSchemeFor(LocalContext.current, theme, dark, amoled)

/** The same outside composition (the window background before the first frame). */
fun colorSchemeFor(context: Context, theme: AppTheme, dark: Boolean, amoled: Boolean = false): ColorScheme {
    val base = if (theme == AppTheme.MaterialYou && MaterialYouSupported) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        staticScheme(theme, dark)
    }
    return if (dark && amoled) base.asAmoled() else base
}

/**
 * Pure-black variant of a dark scheme. Only the surfaces change (page and cards go black, with a few barely-lifted
 * greys so cards, sheets and the nav pill can still be told apart); accent and text colours are kept.
 */
private fun ColorScheme.asAmoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF090909),
    surfaceContainer = Color(0xFF111111),
    surfaceContainerHigh = Color(0xFF181818),
    surfaceContainerHighest = Color(0xFF202020),
    surfaceBright = Color(0xFF262626),
    surfaceVariant = Color(0xFF141414),
)

/**
 * Material 3 Expressive theme: expressive spring motion, the chosen [theme] (colours, type, shapes, cards and
 * navigation bar) and light/dark mode, with the reader's [font] in place of the theme's if they chose one. Switching theme or mode cross-fades every colour instead of snapping;
 * set [animate] to false for a theme drawn once, like the small previews in the theme picker.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun GitaVerseTheme(
    mode: ThemeMode = ThemeMode.System,
    theme: AppTheme = AppTheme.GitaVerse,
    amoled: Boolean = false,
    font: AppFont = AppFont.Theme,
    hindiFont: HindiFont = HindiFont.NotoSans,
    animate: Boolean = true,
    content: @Composable () -> Unit,
) {
    val hindiInterface = LocalConfiguration.current.locales[0].language == "hi"
    val look = theme.look
    val uiFont = theme.fontWith(font)
    val target = colorSchemeFor(theme, isDarkTheme(mode), amoled)
    CompositionLocalProvider(
        LocalAppTheme provides theme,
        LocalUiFont provides uiFont,
        LocalHindiFont provides hindiFont,
        LocalCornerScale provides look.corners,
        LocalNavBarStyle provides look.navBar,
        LocalCardStyle provides look.cards,
        LocalHeroBlob provides look.heroBlob,
    ) {
        MaterialExpressiveTheme(
            colorScheme = if (animate) target.animated() else target,
            motionScheme = MotionScheme.expressive(),
            shapes = remember(look) { gitaShapes(look.corners) },
            typography = gitaTypography(uiFont, hindiInterface, look.headingWeight, hindiFont),
            content = content,
        )
    }
}

/** A copy of this scheme whose colours glide to their new values whenever the scheme changes. */
@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = tween<Color>(durationMillis = 400)
    @Composable fun Color.fade(label: String) = animateColorAsState(this, spec, label = label).value
    return copy(
        primary = primary.fade("primary"),
        onPrimary = onPrimary.fade("onPrimary"),
        primaryContainer = primaryContainer.fade("primaryContainer"),
        onPrimaryContainer = onPrimaryContainer.fade("onPrimaryContainer"),
        inversePrimary = inversePrimary.fade("inversePrimary"),
        secondary = secondary.fade("secondary"),
        onSecondary = onSecondary.fade("onSecondary"),
        secondaryContainer = secondaryContainer.fade("secondaryContainer"),
        onSecondaryContainer = onSecondaryContainer.fade("onSecondaryContainer"),
        tertiary = tertiary.fade("tertiary"),
        onTertiary = onTertiary.fade("onTertiary"),
        tertiaryContainer = tertiaryContainer.fade("tertiaryContainer"),
        onTertiaryContainer = onTertiaryContainer.fade("onTertiaryContainer"),
        background = background.fade("background"),
        onBackground = onBackground.fade("onBackground"),
        surface = surface.fade("surface"),
        onSurface = onSurface.fade("onSurface"),
        surfaceVariant = surfaceVariant.fade("surfaceVariant"),
        onSurfaceVariant = onSurfaceVariant.fade("onSurfaceVariant"),
        surfaceTint = surfaceTint.fade("surfaceTint"),
        inverseSurface = inverseSurface.fade("inverseSurface"),
        inverseOnSurface = inverseOnSurface.fade("inverseOnSurface"),
        error = error.fade("error"),
        onError = onError.fade("onError"),
        errorContainer = errorContainer.fade("errorContainer"),
        onErrorContainer = onErrorContainer.fade("onErrorContainer"),
        outline = outline.fade("outline"),
        outlineVariant = outlineVariant.fade("outlineVariant"),
        scrim = scrim.fade("scrim"),
        surfaceBright = surfaceBright.fade("surfaceBright"),
        surfaceDim = surfaceDim.fade("surfaceDim"),
        surfaceContainer = surfaceContainer.fade("surfaceContainer"),
        surfaceContainerHigh = surfaceContainerHigh.fade("surfaceContainerHigh"),
        surfaceContainerHighest = surfaceContainerHighest.fade("surfaceContainerHighest"),
        surfaceContainerLow = surfaceContainerLow.fade("surfaceContainerLow"),
        surfaceContainerLowest = surfaceContainerLowest.fade("surfaceContainerLowest"),
    )
}
