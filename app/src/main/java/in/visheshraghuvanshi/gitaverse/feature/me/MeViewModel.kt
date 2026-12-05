package `in`.visheshraghuvanshi.gitaverse.feature.me

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.visheshraghuvanshi.gitaverse.core.util.UiState
import `in`.visheshraghuvanshi.gitaverse.core.util.launchSafely
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.Chapter
import `in`.visheshraghuvanshi.gitaverse.domain.model.ThemeMode
import `in`.visheshraghuvanshi.gitaverse.domain.model.WordLanguage
import `in`.visheshraghuvanshi.gitaverse.domain.model.UserSettings
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseLanguage
import `in`.visheshraghuvanshi.gitaverse.domain.repository.ContentRepository
import `in`.visheshraghuvanshi.gitaverse.domain.repository.UserRepository
import `in`.visheshraghuvanshi.gitaverse.data.backup.BackupCodec
import `in`.visheshraghuvanshi.gitaverse.data.backup.BackupCrypto
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.BackupData
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.RestoreResult
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.buildChapterProgress
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.formatNotesExport
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.overallProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import `in`.visheshraghuvanshi.gitaverse.R
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.NotesExportText

data class MeData(
    val settings: UserSettings,
    val streakDays: Int,
    val versesRead: Int,
    val savedCount: Int,
)

@OptIn(ExperimentalCoroutinesApi::class)
class MeViewModel(
    private val content: ContentRepository,
    private val user: UserRepository,
) : ViewModel() {

    private val reload = MutableStateFlow(0)

    val state: StateFlow<UiState<MeData>> = reload.flatMapLatest {
        val chapters = flow<List<Chapter>> { emit(content.chapters()) }
        combine(chapters, user.settings, user.progress, user.saved) { chapterList, settings, progress, saved ->
            // Same total as the Chapters tab, so the two screens never disagree.
            val read = overallProgress(buildChapterProgress(chapterList, progress)).versesRead
            val result: UiState<MeData> = UiState.Success(MeData(settings, progress.streakDays, read, saved.size))
            result
        }.catch { emit(UiState.Error(R.string.error_load_settings)) }
    }.flowOn(Dispatchers.Default) // building the screen state is not UI work
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun retry() { reload.value++ }
    fun setName(name: String) { launchSafely { user.setName(name) } }
    fun setDailyGoal(goal: Int) { launchSafely { user.setDailyGoal(goal) } }
    fun setReminderEnabled(enabled: Boolean) { launchSafely { user.setReminderEnabled(enabled) } }
    fun setReminderMinutes(minutes: Int) { launchSafely { user.setReminderMinutes(minutes) } }
    fun setThemeMode(mode: ThemeMode) { launchSafely { user.setThemeMode(mode) } }
    fun setTheme(theme: AppTheme) { launchSafely { user.setTheme(theme) } }
    fun setFont(font: AppFont) { launchSafely { user.setFont(font) } }
    fun setHindiFont(font: HindiFont) { launchSafely { user.setHindiFont(font) } }
    fun setImportedFont(file: String) { launchSafely { user.setImportedFont(file) } }
    fun setImportedHindiFont(file: String) { launchSafely { user.setImportedHindiFont(file) } }
    fun setVerseOfTheDayFeaturedOnly(enabled: Boolean) { launchSafely { user.setVerseOfTheDayFeaturedOnly(enabled) } }
    fun setAmoled(enabled: Boolean) { launchSafely { user.setAmoled(enabled) } }
    fun setWordLanguage(language: WordLanguage) { launchSafely { user.setWordLanguage(language) } }
    fun setTextScale(scale: Float) { launchSafely { user.setTextScale(scale) } }
    fun setLanguages(languages: Set<VerseLanguage>) { launchSafely { user.setLanguages(languages) } }
    fun replayTour() { launchSafely { user.replayOnboarding() } }
    fun setShowTransliteration(show: Boolean) { launchSafely { user.setShowTransliteration(show) } }

    /**
     * Writes the reader's saved verses and notes to [uri] as a backup file, locked with [password] when one is given
     * (see BackupCrypto). [onDone] gets true when it worked.
     */
    fun writeBackup(resolver: ContentResolver, uri: Uri, password: CharArray?, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val plain = BackupCodec.encode(BackupData(user.saved.first(), user.notes.first()), System.currentTimeMillis())
                    val text = if (password == null || password.isEmpty()) plain else BackupCrypto.encrypt(plain, password)
                    val out = resolver.openOutputStream(uri, "wt") ?: error("The file could not be opened")
                    out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }.isSuccess
            }
            onDone(ok)
        }
    }

    /** What a chosen backup file turned out to be. */
    sealed interface BackupFile {
        data class Ready(val data: BackupData) : BackupFile
        /** Password-protected: ask for the password, then call [unlockBackup] with [text]. */
        class Locked(val text: String) : BackupFile
        data object Invalid : BackupFile
    }

    /** Reads a backup file. Nothing is changed yet. */
    fun readBackup(resolver: ContentResolver, uri: Uri, onDone: (BackupFile) -> Unit) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching {
                    val text = resolver.openInputStream(uri)?.use { BackupCodec.readLimited(it) } ?: return@runCatching BackupFile.Invalid
                    if (BackupCrypto.isEncrypted(text)) BackupFile.Locked(text)
                    else BackupCodec.decode(text)?.let { BackupFile.Ready(it) } ?: BackupFile.Invalid
                }.getOrDefault(BackupFile.Invalid)
            }
            onDone(file)
        }
    }

    /** Opens a protected backup. [onDone] gets the data, or null when the password is wrong (or the file damaged). */
    fun unlockBackup(text: String, password: CharArray, onDone: (BackupData?) -> Unit) {
        viewModelScope.launch {
            val data = withContext(Dispatchers.Default) {
                // A damaged or hand-made file can fail in ways a wrong password does not (odd key sizes, too
                // little memory); all of them just mean "cannot open".
                runCatching {
                    when (val r = BackupCrypto.decrypt(text, password)) {
                        is BackupCrypto.Result.Opened -> BackupCodec.decode(r.plain)
                        else -> null
                    }
                }.getOrNull()
            }
            onDone(data)
        }
    }

    /** Adds the backup to what is on the phone. [onDone] gets null if it could not be saved. */
    fun restoreBackup(data: BackupData, onDone: (RestoreResult?) -> Unit) {
        viewModelScope.launch {
            onDone(
                runCatching {
                    // Only verses that exist: a hand-edited or damaged backup could name 1.999, which no screen
                    // could show or remove but every count would include.
                    val counts = content.chapters().associate { it.number to it.verseCount }
                    fun real(id: VerseId) = id.verse in 1..(counts[id.chapter] ?: 0)
                    user.restoreBackup(BackupData(data.saved.filter { real(it.id) }, data.notes.filterKeys(::real)))
                }.getOrNull(),
            )
        }
    }

    /** All the reader's notes as text, or null when there are none. */
    suspend fun notesExport(text: NotesExportText): String? {
        val notes = user.notes.first()
        val verses = content.versesById(notes.keys).associateBy { it.id }
        return formatNotesExport(notes, verses, text)
    }
}
