package `in`.visheshraghuvanshi.gitaverse

import `in`.visheshraghuvanshi.gitaverse.data.backup.BackupCodec
import `in`.visheshraghuvanshi.gitaverse.data.backup.BackupCrypto
import `in`.visheshraghuvanshi.gitaverse.domain.model.SavedVerse
import `in`.visheshraghuvanshi.gitaverse.domain.model.VerseId
import `in`.visheshraghuvanshi.gitaverse.domain.usecase.BackupData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Password-protected backups (format 2). Few iterations keep the tests fast; the app uses [BackupCrypto.ITERATIONS]. */
class BackupCryptoTest {
    private val data = BackupData(
        saved = listOf(SavedVerse(VerseId(2, 47), 1_000, "Calm")),
        notes = mapOf(VerseId(2, 47) to "Do the work, let go of the fruit. कर्म"),
    )
    private val plain = BackupCodec.encode(data, exportedAt = 5)
    private fun lock(password: String) = BackupCrypto.encrypt(plain, password.toCharArray(), iterations = 10_000)

    @Test fun theRightPasswordOpensItExactly() {
        val locked = lock("om shanti")
        val opened = BackupCrypto.decrypt(locked, "om shanti".toCharArray())
        assertEquals(BackupCrypto.Result.Opened(plain), opened)
        assertEquals(data, BackupCodec.decode((opened as BackupCrypto.Result.Opened).plain))
    }

    @Test fun theWrongPasswordIsRefused() {
        assertEquals(BackupCrypto.Result.WrongPassword, BackupCrypto.decrypt(lock("om shanti"), "om shant".toCharArray()))
    }

    @Test fun theNotesAreNotReadableInTheFile() {
        val locked = lock("pw")
        assertFalse("let go of the fruit" in locked)
        assertFalse("Calm" in locked)
        assertTrue(BackupCrypto.isEncrypted(locked))
    }

    @Test fun aChangedFileIsRefused() {
        val locked = lock("pw")
        val tampered = locked.replace("\"iterations\": 10000", "\"iterations\": 10001")
        assertEquals(BackupCrypto.Result.WrongPassword, BackupCrypto.decrypt(tampered, "pw".toCharArray()))
    }

    @Test fun plainBackupsAreNotMistakenForProtectedOnes() {
        assertFalse(BackupCrypto.isEncrypted(plain))
        assertEquals(BackupCrypto.Result.NotABackup, BackupCrypto.decrypt(plain, "pw".toCharArray()))
        assertEquals(BackupCrypto.Result.NotABackup, BackupCrypto.decrypt("{}", "pw".toCharArray()))
    }

    @Test fun twoBackupsWithTheSamePasswordDiffer() {
        // Fresh salt and IV each time, so equal files never reveal equal contents.
        assertTrue(lock("pw") != lock("pw"))
    }
}
