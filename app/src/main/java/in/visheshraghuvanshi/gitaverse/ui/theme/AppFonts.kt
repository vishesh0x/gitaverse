package `in`.visheshraghuvanshi.gitaverse.ui.theme

import java.io.File
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import `in`.visheshraghuvanshi.gitaverse.core.fonts.ImportedFonts
import android.content.Context
import android.content.res.AssetManager
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

/**
 * The app's typefaces, loaded from `assets/fonts` (see the README in that folder): one Latin face per theme
 * ([ThemeFont]) and Noto Sans Devanagari for Hindi and Sanskrit in every theme. If a file is missing the system
 * font is used instead.
 *
 * An offline app has to ship its fonts; it cannot download them. Static files (one per weight) and variable
 * files (one file, all weights) are both understood.
 */
object AppFonts {
    private val devanagariFamilies = ConcurrentHashMap<HindiFont, FontFamily>()

    /** Hindi, Sanskrit and all Devanagari in [font] (Noto Sans Devanagari if its files are missing). */
    fun devanagari(font: HindiFont): FontFamily =
        (if (font == HindiFont.Imported) importedDevanagari?.let(::importedFamily) else devanagariFamilies[font])
            ?: devanagariFamilies[HindiFont.NotoSans] ?: FontFamily.SansSerif

    /**
     * The reader's imported fonts in use (Me > Appearance), set from the settings by [useImported]. Snapshot state, so
     * every text drawn in them redraws when the reader picks another one.
     */
    var importedLatin by mutableStateOf<File?>(null)
        private set
    var importedDevanagari by mutableStateOf<File?>(null)
        private set

    /** A key that changes whenever either imported font does (for caches built from them). */
    val importedKey: String get() = "${importedLatin?.name}|${importedDevanagari?.name}"

    /** Uses the imported files named [latin] and [devanagari] (blank: none). A missing file falls back quietly. */
    fun useImported(context: Context, latin: String, devanagari: String) {
        val l = ImportedFonts.file(context, latin)
        val d = ImportedFonts.file(context, devanagari)
        if (l != importedLatin) importedLatin = l
        if (d != importedDevanagari) importedDevanagari = d
    }

    private val importedFamilies = ConcurrentHashMap<String, FontFamily>()

    /**
     * The family for an imported font file. A variable font gets each weight from its weight axis; a static one is a
     * single regular face, and Compose makes the bolder weights from it. The app loads the file itself (see
     * [ImportedFileFont]), so a file that turns out to be damaged, or is removed while on screen, shows the system
     * font instead of crashing the screen.
     */
    fun importedFamily(file: File): FontFamily = importedFamilies.getOrPut(file.path) {
        val variable = ImportedFonts.describe(file)?.variable == true
        if (variable) FontFamily(ALL_WEIGHTS.map { (weight, _) -> ImportedFileFont(file, weight, variable = true) })
        else FontFamily(ImportedFileFont(file, FontWeight.Normal, variable = false))
    }

    /** One weight of an imported font file as a platform typeface, or null if it cannot be loaded (gone, damaged). */
    internal fun loadImported(file: File, weight: FontWeight, variable: Boolean): Typeface? {
        if (!file.isFile) return null
        return try {
            Typeface.Builder(file).apply { if (variable) setFontVariationSettings("'wght' ${weight.weight}") }.build()
        } catch (_: Exception) {
            null
        }
    }

    private val families = ConcurrentHashMap<ThemeFont, FontFamily>()

    /** Paper Mono, the GitaVerse face. */
    val ui: FontFamily get() = family(ThemeFont.PaperMono)

    /** The Compose family for [font]: its bundled files, or the system font it stands in for. */
    /** Whether an imported English font is in use and its file is there. */
    val hasImportedLatin: Boolean get() = importedLatin != null

    fun family(font: ThemeFont): FontFamily =
        if (font == ThemeFont.Imported) importedLatin?.let(::importedFamily) ?: FontFamily.SansSerif
        else families[font] ?: font.fallback

    fun init(context: Context) {
        val assets = context.assets
        val present = runCatching { assets.list(FOLDER)?.toSet() }.getOrNull().orEmpty()
        HindiFont.entries.filter { it != HindiFont.Imported }.forEach { font -> family(assets, present, font.face.file)?.let { devanagariFamilies[font] = it } }
        ThemeFont.entries.forEach { font ->
            val file = font.file ?: return@forEach
            family(assets, present, file)?.let { families[font] = it }
        }
    }

    private fun family(assets: AssetManager, present: Set<String>, base: String): FontFamily? {
        val variable = "${base}_variable.ttf"
        val fonts: List<Font> =
            if (variable in present) {
                ALL_WEIGHTS.map { (weight, _) ->
                    Font("$FOLDER/$variable", assets, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
                }
            } else if (present.none { it.startsWith("${base}_") && it != "${base}_regular.ttf" }) {
                // A display face with one weight only: use it as it is for every weight. Without this, Compose
                // draws a fake bold for headings, which smudges faces that are heavy already (Modak, Shrikhand).
                if ("${base}_regular.ttf" !in present) emptyList()
                else ALL_WEIGHTS.map { (weight, _) -> Font("$FOLDER/${base}_regular.ttf", assets, weight) }
            } else {
                ALL_WEIGHTS.mapNotNull { (weight, suffix) ->
                    val file = "${base}_$suffix.ttf"
                    if (file in present) Font("$FOLDER/$file", assets, weight) else null
                }
            }
        return if (fonts.isEmpty()) null else FontFamily(fonts)
    }

    private val typefaces = ConcurrentHashMap<String, Typeface>()

    /**
     * The same fonts as a platform [Typeface], for places Compose does not draw: the home-screen widgets and the
     * shared verse picture draw their text onto a bitmap with these. Latin text is in the theme's [font]; the
     * phone's own sans needs no file. Falls back to the system font if a file is missing.
     */
    fun typeface(
        context: Context,
        devanagari: Boolean,
        weight: FontWeight,
        font: ThemeFont = ThemeFont.PaperMono,
        hindi: HindiFont = HindiFont.NotoSans,
    ): Typeface {
        val imported = if (devanagari) importedDevanagari.takeIf { hindi == HindiFont.Imported } else importedLatin.takeIf { font == ThemeFont.Imported }
        if (imported != null) return importedTypeface(imported, weight)
        val base = if (devanagari) hindi.face.file.takeIf { hindi != HindiFont.Imported } ?: HindiFont.NotoSans.face.file else font.file
        if (base == null) {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) Typeface.create(Typeface.SANS_SERIF, weight.weight, false)
            else Typeface.create(Typeface.SANS_SERIF, if (weight >= FontWeight.SemiBold) Typeface.BOLD else Typeface.NORMAL)
        }
        val nearest = ALL_WEIGHTS.minBy { abs(it.first.weight - weight.weight) }
        return typefaces.getOrPut("$base/${nearest.second}") {
            loadTypeface(context.assets, base, nearest.second, nearest.first)
                ?: if (devanagari) Typeface.SANS_SERIF else font.fallbackTypeface
        }
    }

    private fun importedTypeface(file: File, weight: FontWeight): Typeface {
        val key = "${file.path}/${weight.weight}"
        typefaces[key]?.let { return it }
        val variable = ImportedFonts.describe(file)?.variable == true
        // A failure is not remembered: the same font imported again (same file name) must work at once.
        val loaded = loadImported(file, weight, variable) ?: return Typeface.SANS_SERIF
        val typeface = if (!variable && weight >= FontWeight.SemiBold) Typeface.create(loaded, Typeface.BOLD) else loaded
        typefaces[key] = typeface
        return typeface
    }

    private fun loadTypeface(assets: AssetManager, base: String, suffix: String, weight: FontWeight): Typeface? {
        val present = runCatching { assets.list(FOLDER)?.toSet() }.getOrNull().orEmpty()
        val variable = "${base}_variable.ttf"
        return runCatching {
            when {
                variable in present ->
                    Typeface.Builder(assets, "$FOLDER/$variable").setFontVariationSettings("'wght' ${weight.weight}").build()
                "${base}_$suffix.ttf" in present -> Typeface.createFromAsset(assets, "$FOLDER/${base}_$suffix.ttf")
                // Not every static font has every weight (some display faces have one): take the nearest there is.
                else -> ALL_WEIGHTS.filter { "${base}_${it.second}.ttf" in present }
                    .minByOrNull { abs(it.first.weight - weight.weight) }
                    ?.let { Typeface.createFromAsset(assets, "$FOLDER/${base}_${it.second}.ttf") }
            }
        }.getOrNull()
    }

    private const val FOLDER = "fonts"

    /** Regular for reading text, Medium for labels, SemiBold for headings, Bold for the strongest emphasis. */
    private val ALL_WEIGHTS = listOf(
        FontWeight.Normal to "regular",
        FontWeight.Medium to "medium",
        FontWeight.SemiBold to "semibold",
        FontWeight.Bold to "bold",
    )
}

/**
 * One weight of an imported font for Compose. Compose's own file fonts throw when the file cannot be loaded, which
 * would crash whatever screen shows the font; this one is optional, so Compose quietly uses the system font instead.
 */
private class ImportedFileFont(val file: File, override val weight: FontWeight, val variable: Boolean) :
    AndroidFont(FontLoadingStrategy.OptionalLocal, ImportedFontLoader, FontVariation.Settings()) {
    override val style: FontStyle = FontStyle.Normal
    override fun equals(other: Any?) = other is ImportedFileFont && other.file == file && other.weight == weight && other.variable == variable
    override fun hashCode() = (file.hashCode() * 31 + weight.hashCode()) * 31 + variable.hashCode()
    override fun toString() = "ImportedFileFont(${file.name}, ${weight.weight})"
}

private object ImportedFontLoader : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface? =
        (font as? ImportedFileFont)?.let { AppFonts.loadImported(it.file, it.weight, it.variable) }

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface? = loadBlocking(context, font)
}
