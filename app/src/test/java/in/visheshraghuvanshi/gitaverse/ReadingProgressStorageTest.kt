package `in`.visheshraghuvanshi.gitaverse

import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import `in`.visheshraghuvanshi.gitaverse.data.repository.DataStoreUserRepository
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppTheme
import `in`.visheshraghuvanshi.gitaverse.ui.theme.ThemeFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.fontWith
import `in`.visheshraghuvanshi.gitaverse.ui.theme.themeFont
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Opening one late verse (verse of the day, a search hit) must not mark the whole chapter as read. */
class ReadingProgressStorageTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun readVersesSurviveStorageAndCountOnce() = runBlocking {
        val store = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        repo.markVerseRead(VerseId(18, 66))
        repo.markVerseRead(VerseId(18, 1))
        repo.markVerseRead(VerseId(18, 66))
        assertEquals(2, repo.progress.first().versesRead[18])
    }
}

/** The theme is one stored choice; what 2.3 stored instead (palette, font, style) becomes the closest theme. */
class ThemeStorageTest {
    @get:Rule val tmp = TemporaryFolder()

    private fun store() = PreferenceDataStoreFactory.create(produceFile = { File(tmp.root, "user.preferences_pb") })

    @Test fun theChosenThemeIsSaved() = runBlocking {
        val repo = DataStoreUserRepository(store(), Json { ignoreUnknownKeys = true })
        assertEquals(AppTheme.GitaVerse, repo.settings.first().theme)
        repo.setTheme(AppTheme.Timetable)
        assertEquals(AppTheme.Timetable, repo.settings.first().theme)
    }

    @Test fun theChosenFontIsSavedApartFromTheTheme() = runBlocking {
        val repo = DataStoreUserRepository(store(), Json { ignoreUnknownKeys = true })
        assertEquals(AppFont.Theme, repo.settings.first().font)
        repo.setFont(AppFont.PlayfairDisplay)
        repo.setTheme(AppTheme.Ink)
        assertEquals(AppFont.PlayfairDisplay, repo.settings.first().font)
        assertEquals(AppTheme.Ink, repo.settings.first().theme)
    }

    @Test fun theChosenHindiFontIsSaved() = runBlocking {
        val repo = DataStoreUserRepository(store(), Json { ignoreUnknownKeys = true })
        assertEquals(HindiFont.NotoSans, repo.settings.first().hindiFont)
        repo.setHindiFont(HindiFont.TiroSanskrit)
        assertEquals(HindiFont.TiroSanskrit, repo.settings.first().hindiFont)
    }

    @Test fun everyFontChoiceIsABundledFont() {
        assertEquals(null, AppFont.Theme.themeFont)
        (AppFont.entries - AppFont.Theme - AppFont.Imported).forEach { assertTrue(it.name, it.themeFont?.file != null) }
        assertEquals(ThemeFont.Imported, AppFont.Imported.themeFont)
        assertEquals(ThemeFont.Garamond, AppTheme.PalmLeaf.fontWith(AppFont.Theme))
        assertEquals(ThemeFont.Inter, AppTheme.PalmLeaf.fontWith(AppFont.Inter))
    }

    @Test fun olderChoicesBecomeTheClosestTheme() = runBlocking {
        val store = store()
        val repo = DataStoreUserRepository(store, Json { ignoreUnknownKeys = true })
        val palette = stringPreferencesKey("palette")
        val style = stringPreferencesKey("style")
        store.edit { it[palette] = "MaterialYou" }
        assertEquals(AppTheme.MaterialYou, repo.settings.first().theme)
        store.edit { it[palette] = "Ocean"; it[style] = "Manuscript" }
        assertEquals(AppTheme.PalmLeaf, repo.settings.first().theme)
        store.edit { it[style] = "Minimal" }
        assertEquals(AppTheme.Ink, repo.settings.first().theme)
        store.edit { it[style] = "Soft" }
        assertEquals(AppTheme.GitaVerse, repo.settings.first().theme)
        // Choosing a theme replaces the older keys for good.
        repo.setTheme(AppTheme.Honey)
        assertEquals(AppTheme.Honey, repo.settings.first().theme)
        assertEquals(null, store.data.first()[style])
    }
}
