package `in`.visheshraghuvanshi.gitaverse.ui.components

import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalHindiFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalAppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalUiFont
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import `in`.visheshraghuvanshi.gitaverse.core.share.VerseCardImage
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.core.util.shareVerse
import `in`.visheshraghuvanshi.gitaverse.core.window.AppWindows
import `in`.visheshraghuvanshi.gitaverse.core.window.DeepLink
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons

/**
 * The right-click menu of a verse in a list (a chapter, search results, Saved): open it here or in a new window, copy
 * it, share it, plus any [extra] actions of that list. See [ContextMenuArea].
 */
@Composable
fun verseMenuActions(
    verse: Verse,
    onOpen: () -> Unit,
    languages: Set<VerseLanguage> = VerseLanguage.entries.toSet(),
    extra: List<ContextMenuAction> = emptyList(),
): () -> List<ContextMenuAction> {
    val context = LocalContext.current
    val open = stringResource(R.string.context_open)
    val newWindow = stringResource(R.string.context_open_new_window)
    val copy = stringResource(R.string.context_copy_verse)
    val share = stringResource(R.string.reader_share)
    val shareImage = stringResource(R.string.share_as_image)
    val theme = LocalAppTheme.current
    val uiFont = LocalUiFont.current
    val hindiFont = LocalHindiFont.current
    val scope = rememberCoroutineScope()
    return {
        listOf(
            ContextMenuAction(open, GitaIcons.Reader, onOpen),
            ContextMenuAction(newWindow, GitaIcons.OpenInNew) { AppWindows.open(context, DeepLink.Chapter(verse.id.chapter, verse.id.verse)) },
            ContextMenuAction(copy, GitaIcons.Document) { copyVerse(context, verse) },
            ContextMenuAction(share, GitaIcons.Share) { shareVerse(context, verse, languages) },
            ContextMenuAction(shareImage, GitaIcons.Quote) { scope.launch { VerseCardImage.share(context, verse, languages, theme, uiFont, hindiFont) } },
        ) + extra
    }
}

/** The right-click menu of a chapter: open it here or in a new window. */
@Composable
fun chapterMenuActions(chapter: Int, onOpen: () -> Unit): () -> List<ContextMenuAction> {
    val context = LocalContext.current
    val open = stringResource(R.string.context_open)
    val newWindow = stringResource(R.string.context_open_new_window)
    return {
        listOf(
            ContextMenuAction(open, GitaIcons.Book, onOpen),
            ContextMenuAction(newWindow, GitaIcons.OpenInNew) { AppWindows.open(context, DeepLink.Chapter(chapter)) },
        )
    }
}

/** Puts the Sanskrit verse and its reference on the clipboard (Android 13+ confirms it on screen itself). */
fun copyVerse(context: Context, verse: Verse) {
    val text = verse.sanskritText + context.getString(R.string.reader_bhagavad_gita, verse.id)
    context.getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.common_verse, verse.id), text))
}
