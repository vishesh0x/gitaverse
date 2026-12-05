package `in`.visheshraghuvanshi.gitaverse.ui.components

import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import `in`.visheshraghuvanshi.gitaverse.domain.model.ColorPalette
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import `in`.visheshraghuvanshi.gitaverse.ui.theme.MaterialYouSupported
import `in`.visheshraghuvanshi.gitaverse.ui.theme.colorSchemeFor
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontFamily
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppStyle
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalCornerScale
import `in`.visheshraghuvanshi.gitaverse.ui.theme.cornerScale
import `in`.visheshraghuvanshi.gitaverse.ui.theme.family
import `in`.visheshraghuvanshi.gitaverse.R

/** Name shown for each theme mode (System / Light / Dark). */
val ThemeMode.label: String
    @Composable get() = when (this) {
        ThemeMode.System -> stringResource(R.string.common_theme_system)
        ThemeMode.Light -> stringResource(R.string.common_theme_light)
        ThemeMode.Dark -> stringResource(R.string.common_theme_dark)
    }

/** Name and one-line description of each palette. */
private val ColorPalette.names: Pair<Int, Int>
    get() = when (this) {
        ColorPalette.GitaVerse -> R.string.common_gitaverse to R.string.common_saffron_and_indigo
        ColorPalette.MaterialYou -> R.string.common_material_you to
            if (MaterialYouSupported) R.string.common_from_your_wallpaper else R.string.common_needs_android_12_or_newer
        ColorPalette.Ocean -> R.string.palette_ocean to R.string.palette_ocean_detail
        ColorPalette.Forest -> R.string.palette_forest to R.string.palette_forest_detail
        ColorPalette.Lotus -> R.string.palette_lotus to R.string.palette_lotus_detail
        ColorPalette.Graphite -> R.string.palette_graphite to R.string.palette_graphite_detail
    }

/** Every palette, two to a row. */
@Composable
fun PaletteSelector(selected: ColorPalette, dark: Boolean, onSelect: (ColorPalette) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ColorPalette.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { palette ->
                    val enabled = palette != ColorPalette.MaterialYou || MaterialYouSupported
                    val (title, subtitle) = palette.names
                    PaletteCard(
                        title = stringResource(title), subtitle = stringResource(subtitle),
                        colors = swatches(palette, dark),
                        selected = selected == palette && enabled, enabled = enabled,
                        onClick = { onSelect(palette) }, modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

/** Name and description of each style. */
private val AppStyle.names: Pair<Int, Int>
    get() = when (this) {
        AppStyle.GitaVerse -> R.string.common_gitaverse to R.string.style_gitaverse_detail
        AppStyle.Manuscript -> R.string.style_manuscript to R.string.style_manuscript_detail
        AppStyle.Minimal -> R.string.style_minimal to R.string.style_minimal_detail
        AppStyle.Soft -> R.string.style_soft to R.string.style_soft_detail
    }

/** Every style, two to a row, each card drawn in its own corners, font and colours. */
@Composable
fun StyleSelector(selected: AppStyle, dark: Boolean, onSelect: (AppStyle) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppStyle.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { style ->
                    val (title, subtitle) = style.names
                    CompositionLocalProvider(LocalCornerScale provides style.cornerScale) {
                        PaletteCard(
                            title = stringResource(title), subtitle = stringResource(subtitle),
                            colors = swatches(style.palette, dark),
                            selected = selected == style, enabled = true,
                            onClick = { onSelect(style) }, modifier = Modifier.weight(1f).fillMaxHeight(),
                            font = style.font.family,
                        )
                    }
                }
            }
        }
    }
}

/** Four colours that give a feel for a palette. Material You shows the phone's real wallpaper colours. */
@Composable
private fun swatches(palette: ColorPalette, dark: Boolean): List<Color> {
    val scheme = colorSchemeFor(palette, dark)
    return listOf(scheme.primary, scheme.primaryContainer, scheme.secondaryContainer, scheme.tertiaryContainer)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PaletteCard(
    title: String,
    subtitle: String,
    colors: List<Color>,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    font: FontFamily? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val corner by animateDpAsState(if (selected) 24.dp else 28.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "paletteCorner")
    val border by animateDpAsState(if (selected) 3.dp else 1.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "paletteBorder")
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.pressScale(source).semantics { role = Role.RadioButton; this.selected = selected },
        shape = corners(corner.coerceAtLeast(0.dp)),
        color = scheme.background,
        border = BorderStroke(border.coerceAtLeast(0.dp), if (selected) scheme.primary else scheme.outlineVariant),
        interactionSource = source,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp), verticalAlignment = Alignment.CenterVertically) {
                colors.forEach { Box(Modifier.size(28.dp).background(it.copy(alpha = if (enabled) 1f else 0.4f), CircleShape).border(2.dp, scheme.background, CircleShape)) }
                Box(Modifier.weight(1f))
                if (selected) Icon(GitaIcons.Check, null, Modifier.size(20.dp), tint = scheme.primary)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontFamily = font, color = scheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, fontFamily = font, color = scheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.7f))
            }
        }
    }
}
