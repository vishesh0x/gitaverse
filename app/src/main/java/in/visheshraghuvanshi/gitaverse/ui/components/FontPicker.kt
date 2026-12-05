package `in`.visheshraghuvanshi.gitaverse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.fonts.ImportedFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import `in`.visheshraghuvanshi.gitaverse.ui.theme.corners
import `in`.visheshraghuvanshi.gitaverse.ui.theme.face
import `in`.visheshraghuvanshi.gitaverse.ui.theme.family
import `in`.visheshraghuvanshi.gitaverse.ui.theme.fontWith
import java.io.File

/** Imported fonts as the pickers see them: the fonts, and what to do with them. */
class ImportedChoices(
    val fonts: List<Pair<ImportedFont, File>>,
    val onImport: () -> Unit,
    val onRemove: (ImportedFont) -> Unit,
)

/**
 * The font for English and roman text: the [theme]'s own, a bundled web font (popular ones, then creative display
 * faces) or one the reader imported. Three to a row, each tile written in its own font, so the tile is the preview.
 */
@Composable
fun FontPicker(
    selected: AppFont,
    selectedImported: String,
    theme: AppTheme,
    imported: ImportedChoices,
    onSelect: (AppFont) -> Unit,
    onSelectImported: (ImportedFont) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (creative, popular) = (AppFont.entries - AppFont.Imported).partition { it.creative }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TileGroup(stringResource(R.string.font_popular), popular) { FontTile(it, theme, it == selected, { onSelect(it) }) }
        TileGroup(stringResource(R.string.font_creative), creative, Modifier.padding(top = 8.dp)) { FontTile(it, theme, it == selected, { onSelect(it) }) }
        ImportedGroup(imported, isSelected = { selected == AppFont.Imported && it.file == selectedImported }, sample = "Aa", onSelect = onSelectImported)
    }
}

/**
 * The font for Hindi, Sanskrit and every Devanagari word: popular text faces, creative ones, then the reader's own.
 * Each tile shows a word in its own font.
 */
@Composable
fun HindiFontPicker(
    selected: HindiFont,
    selectedImported: String,
    imported: ImportedChoices,
    onSelect: (HindiFont) -> Unit,
    onSelectImported: (ImportedFont) -> Unit,
    modifier: Modifier = Modifier,
) {
    val (creative, popular) = (HindiFont.entries - HindiFont.Imported).partition { it.creative }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TileGroup(stringResource(R.string.font_popular), popular) { HindiTile(it, it == selected, { onSelect(it) }) }
        TileGroup(stringResource(R.string.font_creative), creative, Modifier.padding(top = 8.dp)) { HindiTile(it, it == selected, { onSelect(it) }) }
        ImportedGroup(imported, isSelected = { selected == HindiFont.Imported && it.file == selectedImported }, sample = "गीता", onSelect = onSelectImported)
    }
}

/** The reader's own fonts, each with a way to remove it, and a tile to import another. */
@Composable
private fun ImportedGroup(imported: ImportedChoices, isSelected: (ImportedFont) -> Boolean, sample: String, onSelect: (ImportedFont) -> Unit) {
    val items: List<Pair<ImportedFont, File>?> = imported.fonts + null // null: the import tile
    TileGroup(stringResource(R.string.font_yours), items, Modifier.padding(top = 8.dp)) { item ->
        if (item == null) {
            Tile(
                sample = { Icon(GitaIcons.Add, null, Modifier.size(28.dp).padding(top = 2.dp)) },
                name = stringResource(R.string.font_import),
                nameFamily = MaterialTheme.typography.labelMedium.fontFamily,
                selected = false, onClick = imported.onImport, role = Role.Button,
            )
        } else {
            val (font, file) = item
            val family = AppFonts.importedFamily(file)
            Tile(
                sample = { Text(sample, fontFamily = family, fontSize = 22.sp, lineHeight = 34.sp, maxLines = 1) },
                name = font.name,
                nameFamily = MaterialTheme.typography.labelMedium.fontFamily,
                selected = isSelected(font), onClick = { onSelect(font) },
                remove = stringResource(R.string.font_remove, font.name) to { imported.onRemove(font) },
            )
        }
    }
}

@Composable
private fun <T> TileGroup(title: String, items: List<T>, modifier: Modifier = Modifier, tile: @Composable (T) -> Unit) {
    Text(title, modifier, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    items.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { Box(Modifier.weight(1f)) { tile(it) } }
            repeat(3 - row.size) { Box(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun FontTile(font: AppFont, theme: AppTheme, selected: Boolean, onClick: () -> Unit) {
    val family = theme.fontWith(font).family
    val name = if (font == AppFont.Theme) stringResource(R.string.font_theme) else font.display
    Tile(
        sample = { Text("Aa", fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, maxLines = 1) },
        name = name,
        nameFamily = if (font == AppFont.Theme) MaterialTheme.typography.labelMedium.fontFamily else family,
        selected = selected, onClick = onClick,
    )
}

@Composable
private fun HindiTile(font: HindiFont, selected: Boolean, onClick: () -> Unit) {
    val family = AppFonts.devanagari(font)
    Tile(
        sample = { Text("गीता", fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (22 * font.face.scale).sp, lineHeight = 34.sp, maxLines = 1) },
        name = font.display,
        nameFamily = MaterialTheme.typography.labelMedium.fontFamily,
        selected = selected, onClick = onClick,
    )
}

/** One tile: a sample, the name, a ring when chosen and, for imported fonts, a small remove button in the corner. */
@Composable
private fun Tile(
    sample: @Composable () -> Unit,
    name: String,
    nameFamily: FontFamily?,
    selected: Boolean,
    onClick: () -> Unit,
    role: Role = Role.RadioButton,
    remove: Pair<String, () -> Unit>? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Box {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .pressScale(source)
                .semantics { this.role = role; if (role == Role.RadioButton) this.selected = selected },
            shape = corners(16.dp),
            color = if (selected) scheme.primaryContainer else scheme.background,
            contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) scheme.primary else scheme.outlineVariant),
            interactionSource = source,
        ) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.height(34.dp), contentAlignment = Alignment.Center) { sample() }
                Text(name, fontFamily = nameFamily, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (remove != null) {
            val (description, action) = remove
            Surface(
                onClick = action,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp).semantics { contentDescription = description },
                shape = CircleShape,
                color = scheme.surfaceContainerHighest,
                contentColor = scheme.onSurfaceVariant,
            ) { Box(contentAlignment = Alignment.Center) { Icon(GitaIcons.Close, null, Modifier.size(14.dp)) } }
        }
    }
}
