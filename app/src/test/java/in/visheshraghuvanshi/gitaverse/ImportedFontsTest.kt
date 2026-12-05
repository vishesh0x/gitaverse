package `in`.visheshraghuvanshi.gitaverse

import android.net.Uri
import androidx.compose.ui.text.font.FontWeight
import androidx.test.core.app.ApplicationProvider
import `in`.visheshraghuvanshi.gitaverse.core.fonts.ImportedFonts
import `in`.visheshraghuvanshi.gitaverse.domain.model.AppFont
import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont
import `in`.visheshraghuvanshi.gitaverse.ui.theme.AppFonts
import `in`.visheshraghuvanshi.gitaverse.ui.theme.ThemeFont
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import org.junit.Rule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.Text
import java.nio.ByteBuffer
import java.io.File

/** Importing a font file: only real fonts get in, they are described correctly, and the app can draw with them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE) // the real font engine, so a damaged file is refused as on a phone
class ImportedFontsTest {
    @get:Rule val compose = createComposeRule()
    private val context = ApplicationProvider.getApplicationContext<android.app.Application>()

    /** A bundled font copied out to a plain file, as if it came from the phone's storage. */
    private fun asset(name: String): Uri {
        val file = File(context.cacheDir, name)
        context.assets.open("fonts/$name").use { input -> file.outputStream().use { input.copyTo(it) } }
        return Uri.fromFile(file)
    }

    private fun bytes(name: String, data: ByteArray): Uri = Uri.fromFile(File(context.cacheDir, name).apply { writeBytes(data) })

    private fun import(uri: Uri) = runBlocking { ImportedFonts.import(context, uri) }

    @After fun clean() {
        ImportedFonts.dir(context).deleteRecursively()
        AppFonts.useImported(context, "", "")
    }

    @Test fun aDevanagariFontIsReadCorrectly() {
        val result = import(asset("hind_regular.ttf")) as ImportedFonts.Result.Imported
        val font = result.font
        assertTrue(font.name, font.name.startsWith("Hind"))
        assertTrue(font.devanagari)
        assertTrue(font.latin)
        assertFalse(font.variable)
        assertTrue(font.file.endsWith(".ttf"))
        assertEquals(listOf(font), ImportedFonts.list(context))
    }

    @Test fun aLatinOnlyFontHasNoDevanagari() {
        val font = (import(asset("papermono_regular.ttf")) as ImportedFonts.Result.Imported).font
        assertTrue(font.latin)
        assertFalse(font.devanagari)
    }

    @Test fun aVariableFontIsRecognised() {
        val font = (import(asset("fraunces_variable.ttf")) as ImportedFonts.Result.Imported).font
        assertTrue(font.variable)
    }

    @Test fun importingTheSameFileTwiceKeepsOneCopy() {
        import(asset("gloock_regular.ttf"))
        import(asset("gloock_regular.ttf"))
        assertEquals(1, ImportedFonts.list(context).size)
    }

    @Test fun anythingElseIsRefused() {
        assertEquals(ImportedFonts.Result.NotAFont, import(bytes("notes.txt", "not a font at all".toByteArray())))
        assertEquals(ImportedFonts.Result.NotAFont, import(bytes("empty.ttf", ByteArray(0))))
        // A font collection and a web font start with their own tags; neither is taken.
        assertEquals(ImportedFonts.Result.NotAFont, import(bytes("c.ttc", "ttcf".toByteArray() + ByteArray(64))))
        assertEquals(ImportedFonts.Result.NotAFont, import(bytes("w.woff2", "wOF2".toByteArray() + ByteArray(64))))
        assertTrue(ImportedFonts.list(context).isEmpty())
    }

    @Test fun aHugeFileIsRefused() {
        val file = File(context.cacheDir, "huge.ttf")
        java.io.RandomAccessFile(file, "rw").use { it.setLength(ImportedFonts.MAX_BYTES + 1) }
        assertEquals(ImportedFonts.Result.TooLarge, import(Uri.fromFile(file)))
        assertTrue(ImportedFonts.list(context).isEmpty())
    }

    @Test fun storedNamesCannotLeaveTheFolder() {
        assertNull(ImportedFonts.file(context, "../shared_prefs/x.xml"))
        assertNull(ImportedFonts.file(context, ""))
    }

    @Test fun theAppDrawsWithAnImportedFont() {
        val latin = (import(asset("shrikhand_regular.ttf")) as ImportedFonts.Result.Imported).font
        val deva = (import(asset("kalam_regular.ttf")) as ImportedFonts.Result.Imported).font
        AppFonts.useImported(context, latin.file, deva.file)
        assertEquals(latin.file, AppFonts.importedLatin?.name)
        val sans = android.graphics.Typeface.SANS_SERIF
        assertNotSame(sans, AppFonts.typeface(context, devanagari = false, weight = FontWeight.Normal, font = ThemeFont.Imported))
        assertNotSame(sans, AppFonts.typeface(context, devanagari = true, weight = FontWeight.SemiBold, hindi = HindiFont.Imported))
        // Once removed, the choice falls back quietly instead of failing.
        ImportedFonts.delete(context, latin.file)
        AppFonts.useImported(context, latin.file, deva.file)
        assertNull(AppFonts.importedLatin)
    }

    /** A real font with its outline tables wiped: the tables are all there, but no font engine can draw it. */
    private fun damaged(): Uri {
        val bytes = context.assets.open("fonts/papermono_regular.ttf").readBytes()
        val b = ByteBuffer.wrap(bytes)
        for (i in 0 until b.getShort(4).toInt()) {
            val record = 12 + 16 * i
            if (String(bytes, record, 4, Charsets.ISO_8859_1) in setOf("head", "glyf", "loca", "maxp")) {
                val offset = b.getInt(record + 8)
                bytes.fill(0x5A, offset, offset + b.getInt(record + 12))
            }
        }
        return bytes("damaged.ttf", bytes)
    }

    @Test fun aDamagedFontIsRefused() {
        assertEquals(ImportedFonts.Result.NotAFont, import(damaged()))
        assertTrue(ImportedFonts.list(context).isEmpty())
    }

    @Test fun aFontRemovedWhileOnScreenFallsBackInsteadOfCrashing() {
        val font = (import(asset("shrikhand_regular.ttf")) as ImportedFonts.Result.Imported).font
        val file = ImportedFonts.file(context, font.file)!!
        val family = AppFonts.importedFamily(file)
        ImportedFonts.delete(context, font.file)
        compose.setContent { Text("Aa", fontFamily = family, fontWeight = FontWeight.Bold) }
        compose.waitForIdle()
    }

    @Test fun choosingAnImportedFontIsSaved() = runBlocking {
        val repo = `in`.visheshraghuvanshi.gitaverse.testing.FakeUserRepository()
        repo.setImportedFont("font_abc.ttf")
        repo.setImportedHindiFont("font_def.otf")
        val s = repo.settings.first()
        assertEquals(AppFont.Imported, s.font)
        assertEquals("font_abc.ttf", s.importedFont)
        assertEquals(HindiFont.Imported, s.hindiFont)
        assertEquals("font_def.otf", s.importedHindiFont)
    }
}
