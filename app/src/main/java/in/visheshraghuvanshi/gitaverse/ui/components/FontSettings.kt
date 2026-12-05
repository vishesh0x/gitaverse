package `in`.visheshraghuvanshi.gitaverse.ui.components

import androidx.compose.ui.platform.LocalResources
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.fonts.ImportedFont
import `in`.visheshraghuvanshi.gitaverse.core.fonts.ImportedFonts
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import `in`.visheshraghuvanshi.gitaverse.ui.theme.look
import kotlinx.coroutines.launch

/** What the font settings change. */
class FontActions(
    val onFont: (AppFont) -> Unit,
    val onHindiFont: (HindiFont) -> Unit,
    val onImportedFont: (String) -> Unit,
    val onImportedHindiFont: (String) -> Unit,
)

/**
 * Me > Appearance: the English font and the Hindi and Sanskrit font, each a row that shows the current choice and
 * opens into its picker. Both pickers can import a font file (TrueType or OpenType) from the phone; [onMessage]
 * reports how that went.
 */
@Composable
fun FontSettings(settings: UserSettings, actions: FontActions, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    var version by remember { mutableIntStateOf(0) } // bumped when fonts are added or removed
    val imported = remember(version) {
        ImportedFonts.list(context).mapNotNull { font -> ImportedFonts.file(context, font.file)?.let { font to it } }
    }
    var importForHindi by rememberSaveable { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val forHindi = importForHindi
        scope.launch {
            when (val result = ImportedFonts.import(context, uri)) {
                is ImportedFonts.Result.Imported -> {
                    version++
                    val font = result.font
                    when {
                        forHindi && font.devanagari -> actions.onImportedHindiFont(font.file)
                        !forHindi && font.latin -> actions.onImportedFont(font.file)
                    }
                    onMessage(
                        when {
                            forHindi && !font.devanagari -> resources.getString(R.string.font_no_devanagari, font.name)
                            !forHindi && !font.latin -> resources.getString(R.string.font_no_latin, font.name)
                            else -> resources.getString(R.string.font_imported, font.name)
                        },
                    )
                }
                ImportedFonts.Result.NotAFont -> onMessage(resources.getString(R.string.font_not_a_font))
                ImportedFonts.Result.TooLarge -> onMessage(resources.getString(R.string.font_too_large))
                ImportedFonts.Result.Failed -> onMessage(resources.getString(R.string.font_import_failed))
            }
        }
    }
    // Font files are often not labelled as fonts by file managers (an .otf can even pass for a spreadsheet
    // template), so any file can be picked; the import checks that it really is a font.
    fun import(forHindi: Boolean) {
        importForHindi = forHindi
        picker.launch(arrayOf("*/*"))
    }
    fun remove(font: ImportedFont) {
        if (settings.font == AppFont.Imported && settings.importedFont == font.file) actions.onFont(AppFont.Theme)
        if (settings.hindiFont == HindiFont.Imported && settings.importedHindiFont == font.file) actions.onHindiFont(HindiFont.NotoSans)
        ImportedFonts.delete(context, font.file)
        version++
        onMessage(resources.getString(R.string.font_removed, font.name))
    }

    val importedName = { file: String -> imported.firstOrNull { it.first.file == file }?.first?.name }
    val latinSummary = when (settings.font) {
        AppFont.Theme -> stringResource(R.string.font_theme_named, settings.theme.look.font.let { if (it.file == null) stringResource(R.string.font_phone) else it.name.spaced() })
        AppFont.Imported -> importedName(settings.importedFont) ?: stringResource(R.string.font_theme)
        else -> settings.font.display
    }
    val hindiSummary = when (settings.hindiFont) {
        HindiFont.Imported -> importedName(settings.importedHindiFont) ?: HindiFont.NotoSans.display
        else -> settings.hindiFont.display
    }

    Collapsible(stringResource(R.string.me_font), stringResource(R.string.me_font_help), latinSummary) {
        FontPicker(
            settings.font, settings.importedFont, settings.theme,
            ImportedChoices(imported.filter { it.first.latin }, { import(forHindi = false) }, ::remove),
            actions.onFont, { actions.onImportedFont(it.file) },
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        )
    }
    Collapsible(stringResource(R.string.me_hindi_font), stringResource(R.string.me_hindi_font_help), hindiSummary) {
        HindiFontPicker(
            settings.hindiFont, settings.importedHindiFont,
            ImportedChoices(imported.filter { it.first.devanagari }, { import(forHindi = true) }, ::remove),
            actions.onHindiFont, { actions.onImportedHindiFont(it.file) },
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        )
    }
}

/** "SpaceGrotesk" -> "Space Grotesk", for a theme font's enum name. */
private fun String.spaced() = replace(Regex("(?<=[a-z])(?=[A-Z])"), " ")

/** A setting row (title, help and the current value) that opens to show [content]. Closed at first. */
@Composable
private fun Collapsible(title: String, help: String, value: String, content: @Composable () -> Unit) {
    var open by rememberSaveable(title) { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "chevron")
    val state = stringResource(if (open) R.string.common_expanded else R.string.common_collapsed)
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = state }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                Text(help, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp),
                )
            }
            Icon(GitaIcons.ExpandMore, null, Modifier.size(24.dp).rotate(turn), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedVisibility(open) { Column(Modifier.padding(top = 4.dp)) { content() } }
    }
}
