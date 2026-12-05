package `in`.visheshraghuvanshi.gitaverse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import `in`.visheshraghuvanshi.gitaverse.ui.theme.DevanagariFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.GitaVerseTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.MaterialYouSupported
import `in`.visheshraghuvanshi.gitaverse.ui.theme.VerseHeroShape
import `in`.visheshraghuvanshi.gitaverse.ui.theme.cardBorder
import `in`.visheshraghuvanshi.gitaverse.ui.theme.cardShadow
import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners

/** Name shown for each theme mode (System / Light / Dark). */
val ThemeMode.label: String
    @Composable get() = when (this) {
        ThemeMode.System -> stringResource(R.string.common_theme_system)
        ThemeMode.Light -> stringResource(R.string.common_theme_light)
        ThemeMode.Dark -> stringResource(R.string.common_theme_dark)
    }

/** Name and one-line description of each theme. */
val AppTheme.names: Pair<Int, Int>
    get() = when (this) {
        AppTheme.GitaVerse -> R.string.common_gitaverse to R.string.theme_gitaverse_detail
        AppTheme.MaterialYou -> R.string.common_material_you to
            if (MaterialYouSupported) R.string.theme_material_you_detail else R.string.common_needs_android_12_or_newer
        AppTheme.Festival -> R.string.theme_festival to R.string.theme_festival_detail
        AppTheme.Timetable -> R.string.theme_timetable to R.string.theme_timetable_detail
        AppTheme.Honey -> R.string.theme_honey to R.string.theme_honey_detail
        AppTheme.Sticker -> R.string.theme_sticker to R.string.theme_sticker_detail
        AppTheme.PalmLeaf -> R.string.theme_palm_leaf to R.string.theme_palm_leaf_detail
        AppTheme.Ink -> R.string.theme_ink to R.string.theme_ink_detail
    }

/**
 * Every theme, two to a row. Each card is drawn in its own theme, in the current light or dark mode: its page
 * colour, type, corners and card style, with a small verse card and button, so the card itself is the preview.
 */
@Composable
fun ThemeSelector(selected: AppTheme, mode: ThemeMode, onSelect: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppTheme.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { theme ->
                    val enabled = theme != AppTheme.MaterialYou || MaterialYouSupported
                    GitaVerseTheme(mode = mode, theme = theme, animate = false) {
                        ThemeCard(theme, selected == theme && enabled, enabled, { onSelect(theme) }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

/** One theme's card, composed inside that theme. */
@Composable
private fun ThemeCard(theme: AppTheme, selected: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (title, subtitle) = theme.names
    val source = remember { MutableInteractionSource() }
    val shape = corners(28.dp)
    val border = if (selected) BorderStroke(3.dp, scheme.primary) else cardBorder() ?: BorderStroke(1.dp, scheme.outlineVariant)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .cardShadow(shape)
            .pressScale(source)
            .alpha(if (enabled) 1f else 0.5f)
            .semantics { role = Role.RadioButton; this.selected = selected },
        shape = shape,
        color = scheme.background,
        contentColor = scheme.onBackground,
        border = border,
        interactionSource = source,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniVerseCard()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.height(22.dp).width(44.dp).background(scheme.primary, CircleShape))
                Box(Modifier.size(22.dp).background(scheme.secondaryContainer, CircleShape))
                Box(Modifier.size(22.dp).background(scheme.tertiaryContainer, CircleShape))
                Box(Modifier.weight(1f))
                if (selected) Icon(GitaIcons.Check, null, Modifier.size(20.dp), tint = scheme.primary)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(subtitle), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}

/** A tiny verse card: the theme's hero colours, shape and outline, with a word of Sanskrit in it. */
@Composable
private fun MiniVerseCard() {
    val scheme = MaterialTheme.colorScheme
    val shape = VerseHeroShape
    val border = cardBorder(neutral = false)
    Surface(
        Modifier.fillMaxWidth().height(64.dp).cardShadow(shape),
        shape = shape,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        border = border,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("2.47", style = MaterialTheme.typography.labelMedium, color = scheme.onPrimaryContainer.copy(alpha = 0.75f))
            Text("कर्मण्येवाधिकारस्ते", style = MaterialTheme.typography.titleSmall.copy(fontFamily = DevanagariFont), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
