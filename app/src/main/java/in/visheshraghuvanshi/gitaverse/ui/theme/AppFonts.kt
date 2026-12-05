package `in`.visheshraghuvanshi.gitaverse.ui.theme

import android.content.Context
import android.content.res.AssetManager
import android.graphics.Typeface
import android.os.Build
import androidx.compose.ui.text.font.Font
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
        devanagariFamilies[font] ?: devanagariFamilies[HindiFont.NotoSans] ?: FontFamily.SansSerif

    private val families = ConcurrentHashMap<ThemeFont, FontFamily>()

    /** Paper Mono, the GitaVerse face. */
    val ui: FontFamily get() = family(ThemeFont.PaperMono)

    /** The Compose family for [font]: its bundled files, or the system font it stands in for. */
    fun family(font: ThemeFont): FontFamily = families[font] ?: font.fallback

    fun init(context: Context) {
        val assets = context.assets
        val present = runCatching { assets.list(FOLDER)?.toSet() }.getOrNull().orEmpty()
        HindiFont.entries.forEach { font -> family(assets, present, font.face.file)?.let { devanagariFamilies[font] = it } }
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
        val base = if (devanagari) hindi.face.file else font.file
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
