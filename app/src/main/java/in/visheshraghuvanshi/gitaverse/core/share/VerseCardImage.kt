package `in`.visheshraghuvanshi.gitaverse.core.share

import androidx.core.graphics.withTranslation
import androidx.core.graphics.withSave
import androidx.core.graphics.createBitmap
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import androidx.compose.ui.graphics.toArgb
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.ThemeFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.look
import `in`.visheshraghuvanshi.gitaverse.ui.theme.staticScheme
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.util.Log
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.util.shareFooter
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A verse as a picture to share (status updates, chats that do not keep line breaks, printing): the Sanskrit on the
 * app's hero card, the translations the reader has switched on, and the reference. Always in the light version of
 * the reader's theme (GitaVerse colours for Material You, whose colours depend on the phone), in the theme's font. 1080 x 1350 px (4:5), the size most apps show uncropped.
 */
object VerseCardImage {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    /** Draws the card. Heavy enough to keep off the main thread. */
    fun render(
        context: Context,
        verse: Verse,
        languages: Set<VerseLanguage>,
        theme: AppTheme = AppTheme.GitaVerse,
        font: ThemeFont = theme.look.font,
        hindi: HindiFont = HindiFont.NotoSans,
    ): Bitmap {
        val scheme = staticScheme(theme, dark = false)
        val background = scheme.surface.toArgb()
        val card = scheme.primaryContainer.toArgb()
        val onCard = scheme.onPrimaryContainer.toArgb()
        val accent = scheme.primary.toArgb()
        val muted = scheme.onSurfaceVariant.toArgb()
        val bitmap = createBitmap(WIDTH, HEIGHT)
        val canvas = Canvas(bitmap)
        canvas.drawColor(background)

        val latin = AppFonts.typeface(context, devanagari = false, weight = FontWeight.Normal, font = font)
        val latinBold = AppFonts.typeface(context, devanagari = false, weight = FontWeight.Bold, font = font)
        val deva = AppFonts.typeface(context, devanagari = true, weight = FontWeight.Normal, hindi = hindi)
        val devaBold = AppFonts.typeface(context, devanagari = true, weight = FontWeight.Bold, hindi = hindi)

        val margin = 72f
        val inner = WIDTH - margin * 2
        var y = margin

        // Hero card with the Sanskrit (and the soft blob of the app's hero card in its corner).
        val showSanskrit = VerseLanguage.Sanskrit in languages || languages.isEmpty()
        val sanskrit = layout(verse.sanskritText, devaBold, 46f, onCard, inner - 96, Layout.Alignment.ALIGN_CENTER, 1.35f, maxLines = 8)
        val tag = layout(context.getString(R.string.common_verse, verse.id), latinBold, 30f, accent, inner - 96, Layout.Alignment.ALIGN_CENTER)
        val cardHeight = 64f + tag.height + (if (showSanskrit) 32f + sanskrit.height else 0f) + 64f
        val cardRect = RectF(margin, y, WIDTH - margin, y + cardHeight)
        canvas.withSave {
            val clip = android.graphics.Path().apply { addRoundRect(cardRect, floatArrayOf(72f, 72f, 24f, 24f, 72f, 72f, 24f, 24f), android.graphics.Path.Direction.CW) }
            clipPath(clip)
            drawColor(card)
            drawCircle(cardRect.right - 12f, cardRect.top + 12f, 190f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; alpha = 36 })
        }
        var cy = cardRect.top + 64f
        cy = draw(canvas, tag, margin + 48, cy)
        if (showSanskrit) draw(canvas, sanskrit, margin + 48, cy + 32f)
        y = cardRect.bottom + 56f

        // Translations, in the space that is left; the last one is cut with "..." rather than overflowing.
        val footerTop = HEIGHT - margin - 96f
        val texts = buildList {
            if (VerseLanguage.Hindi in languages && verse.hindi.isNotBlank()) add(verse.hindi to deva)
            if (VerseLanguage.English in languages && verse.english.isNotBlank()) add(verse.english to latin)
        }
        for ((text, face) in texts) {
            val room = footerTop - y
            if (room < 80f) break
            val probe = layout(text, face, 34f, muted, inner, Layout.Alignment.ALIGN_NORMAL, 1.3f)
            val lineHeight = probe.height.toFloat() / probe.lineCount
            val lines = (room / lineHeight).toInt().coerceAtLeast(1)
            val body = layout(text, face, 34f, muted, inner, Layout.Alignment.ALIGN_NORMAL, 1.3f, maxLines = lines)
            y = draw(canvas, body, margin, y) + 40f
        }

        // Footer: the reference and the app.
        canvas.drawRect(margin, footerTop, margin + 96f, footerTop + 6f, Paint().apply { color = accent })
        val footer = layout(
            context.getString(R.string.share_card_footer, verse.id),
            latinBold, 30f, onCard, inner, Layout.Alignment.ALIGN_NORMAL,
        )
        draw(canvas, footer, margin, footerTop + 32f)
        return bitmap
    }

    /**
     * Renders the card and saves it in the app's cache (no storage permission needed) off the main thread, then opens
     * the share sheet with the picture and, as text, the reference and the store link. Call from the main thread.
     * Returns false if the picture could not be made.
     */
    suspend fun share(
        context: Context,
        verse: Verse,
        languages: Set<VerseLanguage>,
        theme: AppTheme = AppTheme.GitaVerse,
        font: ThemeFont = theme.look.font,
        hindi: HindiFont = HindiFont.NotoSans,
    ): Boolean {
        val uri = try {
            withContext(Dispatchers.IO) {
                save(context, render(context, verse, languages, theme, font, hindi), "verse_${verse.id.chapter}_${verse.id.verse}.png")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("GitaVerse", "Could not make the verse picture", e)
            return false
        }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareFooter(context, verse.id))
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return true
    }

    /** Writes [bitmap] to cache/shared/ (replacing older pictures) and returns a content:// address for it. */
    fun save(context: Context, bitmap: Bitmap, name: String): Uri {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() } // only ever keep the latest picture
        val file = File(dir, name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.share", file)
    }

    private fun layout(
        text: String,
        typeface: Typeface,
        size: Float,
        color: Int,
        width: Float,
        align: Layout.Alignment,
        spacing: Float = 1.15f,
        maxLines: Int = Int.MAX_VALUE,
    ): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = size
            this.color = color
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt())
            .setAlignment(align)
            .setLineSpacing(0f, spacing)
            .setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
    }

    /** Draws [layout] with its top-left at ([x], [y]) and returns the y just below it. */
    private fun draw(canvas: Canvas, layout: StaticLayout, x: Float, y: Float): Float {
        canvas.withTranslation(x, y) { layout.draw(this) }
        return y + layout.height
    }
}
