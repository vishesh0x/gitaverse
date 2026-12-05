package `in`.visheshraghuvanshi.gitaverse.core.print

import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import `in`.visheshraghuvanshi.gitaverse.ui.theme.face
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import androidx.compose.ui.graphics.toArgb
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.ThemeFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.look
import `in`.visheshraghuvanshi.gitaverse.ui.theme.staticScheme
import android.annotation.SuppressLint
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import `in`.visheshraghuvanshi.gitaverse.domain.model.Chapter
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage

/**
 * Prints a chapter, or saves it as a PDF, through the system print dialog (desktop quality guideline
 * Printing_Support). The page is plain HTML drawn by a WebView that never touches the network: the app's own fonts
 * come from its assets, and nothing else is loaded.
 */
@SuppressLint("StaticFieldLeak") // see [printing]
object ChapterPrint {

    /**
     * The one WebView being printed. Android needs it kept alive until the print dialog has read it, so it is held
     * here on purpose; it is let go as soon as the page has been handed to the print service.
     */
    private var printing: WebView? = null

    fun print(
        context: Context,
        chapter: Chapter,
        verses: List<Verse>,
        languages: Set<VerseLanguage>,
        jobName: String,
        theme: AppTheme = AppTheme.GitaVerse,
        font: ThemeFont = theme.look.font,
        hindi: HindiFont = HindiFont.NotoSans,
    ): Boolean = try {
        printOrThrow(context, chapter, verses, languages, jobName, theme, font, hindi)
        true
    } catch (e: Exception) {
        // No WebView on the phone (being updated, or switched off), or no print service: say so instead of crashing.
        android.util.Log.w("GitaVerse", "Printing failed", e)
        printing = null
        false
    }

    private fun printOrThrow(
        context: Context,
        chapter: Chapter,
        verses: List<Verse>,
        languages: Set<VerseLanguage>,
        jobName: String,
        theme: AppTheme,
        font: ThemeFont,
        hindi: HindiFont,
    ) {
        val html = html(chapter, verses, languages, theme, font, hindi)
        val webView = WebView(context)
        webView.settings.javaScriptEnabled = false
        webView.settings.blockNetworkLoads = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                printing = null
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                try {
                    printManager.print(jobName, view.createPrintDocumentAdapter(jobName), PrintAttributes.Builder().build())
                } catch (e: Exception) {
                    android.util.Log.w("GitaVerse", "Printing failed", e)
                }
            }
        }
        printing = webView
        // Asset base URL, so the @font-face rules below can read the bundled fonts.
        webView.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
    }

    /**
     * The printable page: the chapter's names, then every verse in the reader's languages, in the theme's font and
     * the light version of its colours (paper is white, whatever the screen shows).
     */
    fun html(
        chapter: Chapter,
        verses: List<Verse>,
        languages: Set<VerseLanguage>,
        theme: AppTheme = AppTheme.GitaVerse,
        font: ThemeFont = theme.look.font,
        hindi: HindiFont = HindiFont.NotoSans,
    ): String = buildString {
        val scheme = staticScheme(theme, dark = false)
        fun css(c: androidx.compose.ui.graphics.Color) = "#%06X".format(c.toArgb() and 0xFFFFFF)
        val file = font.file
        val importedLatin = AppFonts.importedLatin.takeIf { font == ThemeFont.Imported }?.let(::dataUrl)
        val latin = if (file == null && importedLatin == null) "${font.css}, Deva" else "Latin, Deva, ${font.css}"
        val latinFaces = when {
            importedLatin != null -> "@font-face { font-family: Latin; src: url('$importedLatin'); }"
            file == null -> ""
            font.variable -> "@font-face { font-family: Latin; font-weight: 100 900; src: url('fonts/${file}_variable.ttf'); }"
            !font.bold -> "@font-face { font-family: Latin; font-weight: 100 900; src: url('fonts/${file}_regular.ttf'); }"
            else -> "@font-face { font-family: Latin; src: url('fonts/${file}_regular.ttf'); }\n" +
                "@font-face { font-family: Latin; font-weight: bold; src: url('fonts/${file}_bold.ttf'); }"
        }
        val deva = hindi.face
        val importedDeva = AppFonts.importedDevanagari.takeIf { hindi == HindiFont.Imported }?.let(::dataUrl)
        val devaFaces = when {
            importedDeva != null -> "@font-face { font-family: Deva; src: url('$importedDeva'); }"
            hindi == HindiFont.Imported -> "@font-face { font-family: Deva; src: url('fonts/notosansdevanagari_regular.ttf'); }"
            deva.variable -> "@font-face { font-family: Deva; font-weight: 100 900; src: url('fonts/${deva.file}_variable.ttf'); }"
            !deva.bold -> "@font-face { font-family: Deva; font-weight: 100 900; src: url('fonts/${deva.file}_regular.ttf'); }"
            else -> "@font-face { font-family: Deva; src: url('fonts/${deva.file}_regular.ttf'); }\n" +
                "@font-face { font-family: Deva; font-weight: bold; src: url('fonts/${deva.file}_bold.ttf'); }"
        }
        append(
            """
            <!doctype html><html><head><meta charset="utf-8">
            <style>
              $devaFaces
              $latinFaces
              @page { margin: 18mm; }
              body { font-family: $latin; font-size: 11pt; line-height: 1.5; color: ${css(scheme.onSurface)}; }
              h1 { font-family: Deva, sans-serif; font-size: 22pt; margin: 0; }
              h2 { font-size: 13pt; font-weight: normal; margin: 4pt 0 18pt; color: ${css(scheme.onSurfaceVariant)}; }
              .verse { break-inside: avoid; margin: 0 0 16pt; padding-top: 10pt; border-top: 0.5pt solid ${css(scheme.outlineVariant)}; }
              .num { font-weight: bold; color: ${css(scheme.primary)}; font-size: 10pt; }
              .sa { font-family: Deva, sans-serif; font-weight: bold; font-size: 13pt; margin: 4pt 0; }
              .hi { font-family: Deva, sans-serif; margin: 4pt 0; }
              .en { margin: 4pt 0; }
            </style></head><body>
            """.trimIndent(),
        )
        append("<h1>").append(escape("${chapter.number}. ${chapter.sanskritName}")).append("</h1>")
        append("<h2>").append(escape(chapter.englishName)).append("</h2>")
        for (verse in verses) {
            append("<div class=\"verse\"><div class=\"num\">").append(escape(verse.id.toString())).append("</div>")
            if (VerseLanguage.Sanskrit in languages) {
                append("<div class=\"sa\">").append(verse.sanskrit.joinToString("<br>") { escape(it) }).append("</div>")
            }
            if (VerseLanguage.Hindi in languages && verse.hindi.isNotBlank()) {
                append("<p class=\"hi\">").append(escape(verse.hindi)).append("</p>")
            }
            if (VerseLanguage.English in languages && verse.english.isNotBlank()) {
                append("<p class=\"en\">").append(escape(verse.english)).append("</p>")
            }
            append("</div>")
        }
        append("</body></html>")
    }

    private fun escape(text: String) = text
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    /**
     * An imported font as a data URL. The page is loaded from the app's assets and cannot read its private files, so
     * the font travels inside the page itself.
     */
    private fun dataUrl(file: java.io.File): String? {
        // A very large font would make a page too big to build quickly: print in the standard font instead. So does a
        // file that has gone missing.
        if (!file.isFile || file.length() > MAX_EMBEDDED_FONT) return null
        val bytes = runCatching { file.readBytes() }.getOrNull() ?: return null
        val type = if (file.name.endsWith(".otf")) "font/otf" else "font/ttf"
        return "data:$type;base64," + android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    }

    private const val MAX_EMBEDDED_FONT = 6L * 1024 * 1024
}
