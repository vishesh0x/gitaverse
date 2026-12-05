package `in`.visheshraghuvanshi.gitaverse.core.fonts

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest

/**
 * A font file the reader imported. [file] is its name in the app's own storage (what the settings store); [name] is
 * the font's own name, read from the file. [latin] and [devanagari] say which scripts it has letters for, so it is
 * offered only where it can be used; [variable] fonts have a weight axis.
 */
data class ImportedFont(val file: String, val name: String, val latin: Boolean, val devanagari: Boolean, val variable: Boolean)

/**
 * Fonts the reader brings in (Me > Appearance > Import font). The file is checked (a TrueType or OpenType font, not a
 * collection or a web font, at most [MAX_BYTES]) and copied into the app's private storage, so it keeps working after
 * the original is moved or deleted. Nothing is sent anywhere.
 */
object ImportedFonts {
    const val MAX_BYTES = 20L * 1024 * 1024

    sealed interface Result {
        data class Imported(val font: ImportedFont) : Result
        data object NotAFont : Result
        data object TooLarge : Result
        data object Failed : Result
    }

    fun dir(context: Context): File = File(context.filesDir, "imported_fonts").apply { mkdirs() }

    /** The stored file called [name], or null if there is none (or the name tries to leave the folder). */
    fun file(context: Context, name: String): File? {
        if (name.isBlank() || name.contains('/') || name.contains('\\') || name.startsWith(".")) return null
        return File(dir(context), name).takeIf { it.isFile }
    }

    private val cache = HashMap<String, ImportedFont?>()

    /** Every imported font, by name. */
    fun list(context: Context): List<ImportedFont> =
        dir(context).listFiles().orEmpty().filter { it.isFile && !it.name.startsWith(".") }.mapNotNull { describe(it) }.sortedBy { it.name.lowercase() }

    fun describe(file: File): ImportedFont? = synchronized(cache) {
        cache.getOrPut("${file.path}:${file.length()}:${file.lastModified()}") { FontFileInfo.read(file)?.toImported(file.name) }
    }

    /** Copies the font at [uri] in, checking it on the way. Importing the same file twice keeps one copy. */
    suspend fun import(context: Context, uri: Uri): Result = withContext(Dispatchers.IO) {
        // Its own temporary file, so two imports at once cannot mix their bytes.
        val temp = File.createTempFile(".incoming", null, dir(context))
        try {
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        total += n
                        if (total > MAX_BYTES) return@withContext Result.TooLarge
                        output.write(buffer, 0, n)
                    }
                    total
                }
            } ?: return@withContext Result.Failed
            if (copied == 0L) return@withContext Result.NotAFont
            val info = FontFileInfo.read(temp) ?: return@withContext Result.NotAFont
            if (!info.latin && !info.devanagari) return@withContext Result.NotAFont
            // The tables look right; now the phone's own font engine must be able to load it, or it is damaged.
            if (!loadable(temp)) return@withContext Result.NotAFont
            val name = "font_${sha1(temp).take(16)}.${if (info.cff) "otf" else "ttf"}"
            val target = File(dir(context), name)
            if (!target.exists() && !temp.renameTo(target)) return@withContext Result.Failed
            Result.Imported(info.toImported(name))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Failed
        } finally {
            temp.delete()
        }
    }

    /** Whether Android can make a typeface from [file]. Replaceable in tests, whose font engine is a stand-in. */
    @Volatile internal var loadable: (File) -> Boolean = { file ->
        try { android.graphics.Typeface.Builder(file).build() != null } catch (_: Exception) { false }
    }

    fun delete(context: Context, name: String) {
        file(context, name)?.delete()
    }

    private fun FontFileInfo.toImported(file: String) = ImportedFont(file, name ?: file, latin, devanagari, variable)

    private fun sha1(file: File): String {
        val digest = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

/**
 * What the app needs to know about a font file, read straight from its tables: whether it is a single TrueType or
 * OpenType font at all, its name, whether its character map has Latin and Devanagari letters, whether it is variable.
 * Returns null for anything else (collections, WOFF, damaged files). Reads only the few tables it needs.
 */
internal class FontFileInfo(val name: String?, val latin: Boolean, val devanagari: Boolean, val variable: Boolean, val cff: Boolean) {
    companion object {
        fun read(file: File): FontFileInfo? = runCatching { RandomAccessFile(file, "r").use { parse(it) } }.getOrNull()

        private fun parse(f: RandomAccessFile): FontFileInfo? {
            if (f.length() < 12) return null
            val version = f.readInt()
            val cff = version == 0x4F54544F // 'OTTO'
            if (version != 0x00010000 && version != 0x74727565 /* 'true' */ && !cff) return null
            val numTables = f.readUnsignedShort()
            if (numTables !in 1..200) return null
            f.skipBytes(6)
            val tables = HashMap<String, Pair<Long, Long>>()
            repeat(numTables) {
                val tag = ByteArray(4).also { f.readFully(it) }.toString(Charsets.ISO_8859_1)
                f.skipBytes(4) // checksum
                val offset = f.readInt().toLong() and 0xFFFFFFFFL
                val length = f.readInt().toLong() and 0xFFFFFFFFL
                if (offset + length > f.length()) return null
                tables[tag] = offset to length
            }
            val cmap = tables["cmap"] ?: return null
            if ("head" !in tables || ("glyf" !in tables && "CFF " !in tables && "CFF2" !in tables)) return null
            val has = characterMap(f, cmap.first)
            return FontFileInfo(
                name = tables["name"]?.let { name(f, it.first) },
                latin = has(0x61) && has(0x45), // a, E
                devanagari = has(0x0915) && has(0x093E), // क, ा
                variable = "fvar" in tables,
                cff = cff,
            )
        }

        /** A lookup for the font's best Unicode character map (format 12, else 4). */
        private fun characterMap(f: RandomAccessFile, base: Long): (Int) -> Boolean {
            f.seek(base + 2)
            val count = f.readUnsignedShort()
            var format4 = -1L
            var format12 = -1L
            repeat(count) {
                val platform = f.readUnsignedShort()
                val encoding = f.readUnsignedShort()
                val offset = base + (f.readInt().toLong() and 0xFFFFFFFFL)
                val unicode = platform == 0 || (platform == 3 && (encoding == 1 || encoding == 10))
                if (unicode) {
                    val here = f.filePointer
                    f.seek(offset)
                    when (f.readUnsignedShort()) {
                        4 -> if (format4 < 0) format4 = offset
                        12 -> if (format12 < 0) format12 = offset
                    }
                    f.seek(here)
                }
            }
            return when {
                format12 >= 0 -> format12(f, format12)
                format4 >= 0 -> format4(f, format4)
                else -> { _ -> false }
            }
        }

        private fun format12(f: RandomAccessFile, offset: Long): (Int) -> Boolean {
            f.seek(offset + 12)
            val groups = f.readInt().coerceIn(0, 100_000)
            val ranges = List(groups) {
                val start = f.readInt()
                val end = f.readInt()
                f.skipBytes(4)
                start..end
            }
            return { cp -> ranges.any { cp in it } }
        }

        private fun format4(f: RandomAccessFile, offset: Long): (Int) -> Boolean {
            f.seek(offset + 6)
            val segments = f.readUnsignedShort() / 2
            f.skipBytes(6)
            val ends = IntArray(segments) { f.readUnsignedShort() }
            f.skipBytes(2)
            val starts = IntArray(segments) { f.readUnsignedShort() }
            // A character inside a segment can still map to glyph 0, but fonts do not list letters they lack.
            return { cp -> (0 until segments).any { cp in starts[it]..ends[it] && starts[it] != 0xFFFF } }
        }

        /** The full name (ID 4), else the family name (ID 1), Windows Unicode first. */
        private fun name(f: RandomAccessFile, base: Long): String? {
            f.seek(base + 2)
            val count = f.readUnsignedShort()
            val strings = base + f.readUnsignedShort()
            var best: String? = null
            var bestRank = Int.MAX_VALUE
            repeat(count) {
                val platform = f.readUnsignedShort()
                val encoding = f.readUnsignedShort()
                val language = f.readUnsignedShort()
                val id = f.readUnsignedShort()
                val length = f.readUnsignedShort()
                val offset = f.readUnsignedShort()
                if (id != 4 && id != 1) return@repeat
                val windows = platform == 3 && (encoding == 1 || encoding == 10)
                val mac = platform == 1 && encoding == 0
                if (!windows && !mac && platform != 0) return@repeat
                val rank = (if (id == 4) 0 else 4) + (if (windows || platform == 0) 0 else 2) + (if (language == 0x409 || language == 0) 0 else 1)
                if (rank >= bestRank) return@repeat
                val here = f.filePointer
                f.seek(strings + offset)
                val bytes = ByteArray(length.coerceAtMost(256)).also { f.readFully(it) }
                f.seek(here)
                val text = String(bytes, if (mac) Charsets.ISO_8859_1 else Charsets.UTF_16BE).trim()
                if (text.isNotEmpty()) { best = text; bestRank = rank }
            }
            return best
        }
    }
}
