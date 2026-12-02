package `in`.visheshraghuvanshi.gitaverse.core.print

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
object ChapterPrint {

    /** The one WebView being printed. Android needs it kept alive until the print dialog has read it. */
    @SuppressLint("StaticFieldLeak")
    private var printing: WebView? = null

    fun print(context: Context, chapter: Chapter, verses: List<Verse>, languages: Set<VerseLanguage>, jobName: String) {
        val html = html(chapter, verses, languages)
        val webView = WebView(context)
        webView.settings.javaScriptEnabled = false
        webView.settings.blockNetworkLoads = true
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                printManager.print(jobName, view.createPrintDocumentAdapter(jobName), PrintAttributes.Builder().build())
                printing = null
            }
        }
        printing = webView
        // Asset base URL, so the @font-face rules below can read the bundled fonts.
        webView.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
    }

    /** The printable page: the chapter's names, then every verse in the reader's languages. */
    fun html(chapter: Chapter, verses: List<Verse>, languages: Set<VerseLanguage>): String = buildString {
        append(
            """
            <!doctype html><html><head><meta charset="utf-8">
            <style>
              @font-face { font-family: Deva; src: url('fonts/notosansdevanagari_regular.ttf'); }
              @font-face { font-family: Deva; font-weight: bold; src: url('fonts/notosansdevanagari_bold.ttf'); }
              @font-face { font-family: Mono; src: url('fonts/papermono_regular.ttf'); }
              @font-face { font-family: Mono; font-weight: bold; src: url('fonts/papermono_bold.ttf'); }
              @page { margin: 18mm; }
              body { font-family: Mono, Deva, monospace; font-size: 11pt; line-height: 1.5; color: #1f1b16; }
              h1 { font-family: Deva, sans-serif; font-size: 22pt; margin: 0; }
              h2 { font-size: 13pt; font-weight: normal; margin: 4pt 0 18pt; color: #52443c; }
              .verse { break-inside: avoid; margin: 0 0 16pt; padding-top: 10pt; border-top: 0.5pt solid #d8c2b8; }
              .num { font-weight: bold; color: #8b4a00; font-size: 10pt; }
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
}
