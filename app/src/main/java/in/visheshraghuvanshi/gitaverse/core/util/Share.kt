package `in`.visheshraghuvanshi.gitaverse.core.util

import android.content.Context
import android.content.Intent
import `in`.visheshraghuvanshi.gitaverse.core.config.AppInfo
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.R

/** Opens the system share sheet with the verse in the languages the reader has switched on. */
fun shareVerse(context: Context, verse: Verse, languages: Set<VerseLanguage>) {
    val text = buildString {
        if (VerseLanguage.Sanskrit in languages) append(verse.sanskritText).append("\n\n")
        if (VerseLanguage.Hindi in languages) append(verse.hindi).append("\n\n")
        if (VerseLanguage.English in languages) append(verse.english).append("\n\n")
        append(shareFooter(context, verse.id))
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** "Bhagavad Gita 2.47 / Shared from GitaVerse", plus the store link when [AppInfo.PLAY_STORE_URL] is set. */
fun shareFooter(context: Context, id: VerseId): String = buildString {
    append(context.getString(R.string.share_verse_footer, id))
    if (AppInfo.PLAY_STORE_URL.isNotBlank()) append('\n').append(context.getString(R.string.share_get_app, AppInfo.PLAY_STORE_URL))
}

/**
 * Opens the share sheet with plain text (used to export notes). Android passes shared text in one message of at most
 * about 1 MB, so long text (a reader with many long notes) goes as a .txt file instead. Returns false if nothing could
 * be opened.
 */
fun shareText(context: Context, text: String, subject: String): Boolean {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
    }
    return try {
        if (text.length <= MAX_INLINE_SHARE) {
            send.putExtra(Intent.EXTRA_TEXT, text)
        } else {
            val dir = java.io.File(context.cacheDir, "shared").apply { mkdirs() }
            val file = java.io.File(dir, "GitaVerse notes.txt").apply { writeText(text) }
            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.share", file)
            send.putExtra(Intent.EXTRA_STREAM, uri)
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: Exception) { // no share target, or the file could not be written (storage full)
        android.util.Log.w("GitaVerse", "Share failed", e)
        false
    }
}

/** Characters of text sent inline; past this, a file (UTF-8 Devanagari is 3 bytes a letter, the limit ~1 MB). */
private const val MAX_INLINE_SHARE = 100_000
