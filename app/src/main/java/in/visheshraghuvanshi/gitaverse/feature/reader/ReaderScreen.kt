package `in`.visheshraghuvanshi.gitaverse.feature.reader

import androidx.compose.ui.platform.LocalResources
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalHindiFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalAppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.LocalUiFont
import `in`.visheshraghuvanshi.gitaverse.core.locale.isHindiInterface
import android.content.ClipData
import android.view.View
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import `in`.visheshraghuvanshi.gitaverse.core.share.VerseCardImage
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import `in`.visheshraghuvanshi.gitaverse.ui.components.DefaultTextScale
import `in`.visheshraghuvanshi.gitaverse.ui.components.biggerTextScale
import `in`.visheshraghuvanshi.gitaverse.ui.components.scrollbar
import `in`.visheshraghuvanshi.gitaverse.ui.components.smallerTextScale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import `in`.visheshraghuvanshi.gitaverse.core.input.LocalKeyShortcuts
import `in`.visheshraghuvanshi.gitaverse.core.input.KeyShortcuts
import `in`.visheshraghuvanshi.gitaverse.core.input.AppShortcut
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.visheshraghuvanshi.gitaverse.core.adaptive.LocalScreenSize
import `in`.visheshraghuvanshi.gitaverse.core.adaptive.ScreenSize
import `in`.visheshraghuvanshi.gitaverse.core.di.containerViewModelFactory
import `in`.visheshraghuvanshi.gitaverse.core.util.UiState
import `in`.visheshraghuvanshi.gitaverse.core.util.shareVerse
import `in`.visheshraghuvanshi.gitaverse.domain.model.Verse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.domain.model.WordLanguage
import `in`.visheshraghuvanshi.gitaverse.ui.components.DetailTopBar
import `in`.visheshraghuvanshi.gitaverse.ui.components.ErrorState
import `in`.visheshraghuvanshi.gitaverse.ui.components.GitaIconButton
import `in`.visheshraghuvanshi.gitaverse.ui.components.GitaProgressBar
import `in`.visheshraghuvanshi.gitaverse.ui.components.LanguageFilterRow
import `in`.visheshraghuvanshi.gitaverse.ui.components.LoadingState
import `in`.visheshraghuvanshi.gitaverse.ui.components.ScreenContainer
import `in`.visheshraghuvanshi.gitaverse.ui.components.StorageFullDialog
import `in`.visheshraghuvanshi.gitaverse.ui.components.ToastHost
import `in`.visheshraghuvanshi.gitaverse.ui.components.ToggleIconButton
import `in`.visheshraghuvanshi.gitaverse.ui.components.nextTextScale
import `in`.visheshraghuvanshi.gitaverse.ui.components.rememberScreenLayout
import `in`.visheshraghuvanshi.gitaverse.ui.components.rememberToastState
import `in`.visheshraghuvanshi.gitaverse.ui.components.text
import `in`.visheshraghuvanshi.gitaverse.ui.components.textSizeLabel
import `in`.visheshraghuvanshi.gitaverse.ui.icons.GitaIcons
import `in`.visheshraghuvanshi.gitaverse.ui.theme.devanagari
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import androidx.compose.ui.res.stringResource
import `in`.visheshraghuvanshi.gitaverse.R

/** One verse at a time. Swipe sideways (or use the dock) to move between verses. */
@Composable
fun ReaderScreen(
    chapterNumber: Int,
    verseNumber: Int,
    onBack: () -> Unit,
    viewModel: ReaderViewModel = viewModel(
        key = "reader-$chapterNumber-$verseNumber",
        factory = containerViewModelFactory { ReaderViewModel(chapterNumber, verseNumber, it.contentRepository, it.userRepository) },
    ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> LoadingState()
        is UiState.Error -> Column(Modifier.fillMaxSize()) {
            DetailTopBar(stringResource(R.string.common_chapter_verse, chapterNumber, verseNumber), null, onBack)
            ErrorState(s.text(), viewModel::retry)
        }
        is UiState.Success -> ReaderContent(s.data, viewModel, onBack)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ReaderContent(data: ReaderData, viewModel: ReaderViewModel, onBack: () -> Unit) {
    val verses = data.verses
    val chapter = data.chapter
    val motion = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()
    val toast = rememberToastState()
    val context = LocalContext.current
    val resources = LocalResources.current
    val clipboard = LocalClipboard.current
    val layout = rememberScreenLayout()
    val theme = LocalAppTheme.current
    val uiFont = LocalUiFont.current
    val hindiFont = LocalHindiFont.current

    val saveFailure by viewModel.saveFailure.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = data.initialPage, pageCount = { verses.size })
    var showTransliteration by rememberSaveable(data.showTransliteration) { mutableStateOf(data.showTransliteration) }
    val verse = verses[pagerState.currentPage.coerceIn(0, verses.lastIndex)]
    val saved = verse.id in data.savedIds

    // A verse counts as read once you have stayed on it for a couple of seconds.
    LaunchedEffect(pagerState.settledPage) {
        delay(2_000)
        viewModel.markRead(verses[pagerState.settledPage.coerceIn(0, verses.lastIndex)].id)
    }

    fun goTo(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page.coerceIn(0, verses.lastIndex)) }
    }

    fun setTextScale(next: Float) {
        if (next == data.textScale) return
        viewModel.setTextScale(next)
        scope.launch { toast.show(textSizeLabel(context, next)) }
    }

    fun copyVerse(target: Verse) {
        scope.launch {
            val text = target.sanskritText + resources.getString(R.string.reader_bhagavad_gita, target.id)
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(resources.getString(R.string.common_verse, target.id), text)))
            toast.show(resources.getString(R.string.reader_verse_copied))
        }
    }

    // Keyboard: N and P for the next and previous verse, B to bookmark, T to change the text size.
    // The handler is registered once and always reads the latest state through rememberUpdatedState.
    val shortcuts = LocalKeyShortcuts.current
    val onShortcut by rememberUpdatedState<(AppShortcut) -> Boolean> { shortcut ->
        when (shortcut) {
            AppShortcut.NextVerse -> { goTo(pagerState.currentPage + 1); true }
            AppShortcut.PreviousVerse -> { goTo(pagerState.currentPage - 1); true }
            AppShortcut.ToggleBookmark -> {
                viewModel.toggleSaved(verse.id)
                scope.launch { toast.show(if (saved) resources.getString(R.string.reader_removed_from_saved) else resources.getString(R.string.reader_added_to_saved)) }
                true
            }
            AppShortcut.ChangeTextSize -> { setTextScale(nextTextScale(data.textScale)); true }
            AppShortcut.TextBigger -> { setTextScale(biggerTextScale(data.textScale)); true }
            AppShortcut.TextSmaller -> { setTextScale(smallerTextScale(data.textScale)); true }
            AppShortcut.TextDefault -> { setTextScale(DefaultTextScale); true }
            AppShortcut.Copy -> { copyVerse(verse); true }
            else -> false
        }
    }
    DisposableEffect(shortcuts) {
        val registration = shortcuts.register(KeyShortcuts.SCREEN) { onShortcut(it) }
        onDispose { registration.unregister() }
    }

    // Ctrl + mouse wheel (or a trackpad pinch, which desktops send the same way) changes the text size, as in a browser.
    val latestScale by rememberUpdatedState(data.textScale)
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Scroll && event.keyboardModifiers.isCtrlPressed) {
                        val dy = event.changes.sumOf { it.scrollDelta.y.toDouble() }
                        if (dy != 0.0) {
                            setTextScale(if (dy < 0) biggerTextScale(latestScale) else smallerTextScale(latestScale))
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
            }
        },
    ) {
        Column(Modifier.fillMaxSize()) {
            DetailTopBar(
                title = stringResource(R.string.reader_chapter, chapter.number, chapter.englishName),
                subtitle = chapter.sanskritName,
                subtitleStyle = MaterialTheme.typography.bodySmall.devanagari(),
                onNavigate = onBack,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GitaIconButton(GitaIcons.TextSize, stringResource(R.string.common_change_text_size), {
                            setTextScale(nextTextScale(data.textScale))
                        })
                        ToggleIconButton(
                            checked = saved,
                            onCheckedChange = {
                                viewModel.toggleSaved(verse.id)
                                scope.launch { toast.show(if (saved) resources.getString(R.string.reader_removed_from_saved) else resources.getString(R.string.reader_added_to_saved)) }
                            },
                            icon = GitaIcons.Bookmark,
                            contentDescription = if (saved) stringResource(R.string.common_remove_bookmark) else stringResource(R.string.common_bookmark_verse),
                            offContainer = MaterialTheme.colorScheme.surfaceContainer,
                            offContent = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                below = { GitaProgressBar(verse.id.verse.toFloat() / chapter.verseCount, description = stringResource(R.string.reader_position_in_chapter, chapter.number)) },
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                pageSpacing = 16.dp,
                key = { verses[it].id.toString() },
            ) { page ->
                VersePage(
                    verse = verses[page],
                    data = data,
                    showTransliteration = showTransliteration,
                    onToggleTransliteration = { showTransliteration = !showTransliteration },
                    onCopy = { copyVerse(verses[page]) },
                    onShare = { shareVerse(context, verses[page], data.languages) },
                    onShareImage = {
                        scope.launch {
                            if (!VerseCardImage.share(context, verses[page], data.languages, theme, uiFont, hindiFont)) {
                                toast.show(resources.getString(R.string.share_image_failed))
                            }
                        }
                    },
                    onLanguages = viewModel::setLanguages,
                    onWordLanguage = viewModel::setWordLanguage,
                    onBlocked = { scope.launch { toast.show(resources.getString(R.string.common_keep_at_least_one_language)) } },
                    onSaveNote = { text -> viewModel.saveNote(verses[page].id, text) },
                    // Neighbouring pages fade and shrink slightly while you swipe.
                    modifier = Modifier.graphicsLayer {
                        val distance = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                        alpha = 1f - 0.5f * distance
                        scaleX = 1f - 0.04f * distance
                        scaleY = 1f - 0.04f * distance
                    },
                )
            }
        }

        // The dock steps out of the way while the keyboard is open (writing a note).
        AnimatedVisibility(
            visible = !WindowInsets.isImeVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(motion.defaultSpatialSpec<IntOffset>()) { it } + fadeIn(motion.defaultEffectsSpec()),
            exit = slideOutVertically(motion.defaultSpatialSpec<IntOffset>()) { it } + fadeOut(motion.defaultEffectsSpec()),
        ) {
            ReaderDock(
                label = verse.id.toString(),
                total = chapter.verseCount,
                hasPrevious = pagerState.currentPage > 0,
                hasNext = pagerState.currentPage < verses.lastIndex,
                onPrevious = { goTo(pagerState.currentPage - 1) },
                onNext = { goTo(pagerState.currentPage + 1) },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .widthIn(max = if (layout.maxWidth > 440.dp) 480.dp else 408.dp)
                    .fillMaxWidth(),
            )
        }
        ToastHost(toast, bottomPadding = 104.dp)
    }

    if (saveFailure != null) {
        StorageFullDialog(onRetry = viewModel::retrySavingNote, onCancel = viewModel::dismissSaveFailure)
    }
}

@Composable
private fun VersePage(
    verse: Verse,
    data: ReaderData,
    showTransliteration: Boolean,
    onToggleTransliteration: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onShareImage: () -> Unit,
    onLanguages: (Set<VerseLanguage>) -> Unit,
    onWordLanguage: (WordLanguage) -> Unit,
    onBlocked: () -> Unit,
    onSaveNote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockSpace = 120.dp
    if (LocalScreenSize.current == ScreenSize.Expanded) {
        // Large screens: the verse stays on the left, everything else scrolls on the right.
        Box(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)), contentAlignment = Alignment.TopCenter) {
            Row(Modifier.widthIn(max = 1080.dp + 64.dp).fillMaxSize().padding(horizontal = 32.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                val verseScroll = rememberScrollState()
                val bodyScroll = rememberScrollState()
                Column(Modifier.weight(1f).scrollbar(verseScroll.scrollIndicatorState).verticalScroll(verseScroll).padding(top = 8.dp, bottom = dockSpace)) {
                    VerseSection(verse, data, showTransliteration, onToggleTransliteration, onCopy, onShare, onShareImage)
                }
                Column(Modifier.weight(1f).imePadding().scrollbar(bodyScroll.scrollIndicatorState).verticalScroll(bodyScroll).padding(top = 8.dp, bottom = dockSpace)) {
                    ReaderBody(verse, data, onLanguages, onWordLanguage, onBlocked, onSaveNote)
                }
            }
        }
    } else {
        ScreenContainer(modifier, topInset = false, contentPadding = PaddingValues(bottom = dockSpace)) {
            VerseSection(verse, data, showTransliteration, onToggleTransliteration, onCopy, onShare, onShareImage)
            ReaderBody(verse, data, onLanguages, onWordLanguage, onBlocked, onSaveNote)
        }
    }
}

/**
 * Drag the verse card into another app (a note, an email, a document in the next window) to drop its text there.
 * Starts with a long press on touch screens and with a press-and-drag of the mouse.
 */
@Composable
private fun Modifier.verseDragSource(verse: Verse): Modifier {
    val context = LocalContext.current
    val resources = LocalResources.current
    return dragAndDropSource { _ ->
        val text = verse.sanskritText + resources.getString(R.string.reader_bhagavad_gita, verse.id)
        DragAndDropTransferData(
            clipData = ClipData.newPlainText(resources.getString(R.string.common_verse, verse.id), text),
            flags = View.DRAG_FLAG_GLOBAL,
        )
    }
}

/** The verse card and the three tool pills under it. */
@Composable
private fun ColumnScope.VerseSection(
    verse: Verse,
    data: ReaderData,
    showTransliteration: Boolean,
    onToggleTransliteration: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onShareImage: () -> Unit,
) {
    ReaderVerseCard(verse, data.languages, data.textScale, showTransliteration, Modifier.verseDragSource(verse))
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ToolPill(stringResource(R.string.common_transliteration), onToggleTransliteration, Modifier.weight(1.6f), selected = showTransliteration)
        ToolPill(stringResource(R.string.reader_copy), onCopy, Modifier.weight(1f))
        // Share asks how: as text (any chat) or as a picture card.
        var shareMenu by remember { mutableStateOf(false) }
        Box(Modifier.weight(1f)) {
            ToolPill(stringResource(R.string.reader_share), { shareMenu = true }, Modifier.fillMaxWidth())
            DropdownMenu(expanded = shareMenu, onDismissRequest = { shareMenu = false }, shape = MaterialTheme.shapes.medium) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.share_as_text)) },
                    leadingIcon = { Icon(GitaIcons.Share, null) },
                    onClick = { shareMenu = false; onShare() },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.share_as_image)) },
                    leadingIcon = { Icon(GitaIcons.Quote, null) },
                    onClick = { shareMenu = false; onShareImage() },
                )
            }
        }
    }
}

/** Language chips, translations, word by word, takeaway and the reflection note. */
@Composable
private fun ColumnScope.ReaderBody(
    verse: Verse,
    data: ReaderData,
    onLanguages: (Set<VerseLanguage>) -> Unit,
    onWordLanguage: (WordLanguage) -> Unit,
    onBlocked: () -> Unit,
    onSaveNote: (String) -> Unit,
) {
    val scale = data.textScale
    LanguageFilterRow(data.languages, onLanguages, Modifier.padding(bottom = 16.dp), onLastSelectedBlocked = onBlocked)
    // Translations can be selected with a mouse or a long press, and copied in part.
    RevealBox(VerseLanguage.Hindi in data.languages) { SelectionContainer { HindiBox(verse.hindi, scale) } }
    RevealBox(VerseLanguage.English in data.languages) { SelectionContainer { EnglishBox(verse.english, scale) } }
    if (verse.words.isNotEmpty()) Box(Modifier.padding(bottom = 16.dp)) { WordsBox(verse.words, scale, data.wordLanguage, onWordLanguage) }
    val hindi = isHindiInterface()
    verse.takeaway(hindi)?.let { Box(Modifier.padding(bottom = 16.dp)) { TakeawayBox(it, scale) } }
    ReflectionBox(verse.reflection(hindi), data.notes[verse.id].orEmpty(), scale, onSaveNote)
    Spacer(Modifier.height(8.dp))
}
