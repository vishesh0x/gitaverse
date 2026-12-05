package `in`.visheshraghuvanshi.gitaverse.ui.theme

import `in`.visheshraghuvanshi.gitaverse.domain.model.HindiFont

/**
 * Where a Devanagari font lives in `assets/fonts`: [file] is the name before `_variable.ttf` or `_regular.ttf`,
 * `_bold.ttf`... ([variable] says which). [scale] sizes it against Noto Sans Devanagari, so a font with small
 * letters (Amita) reads at the same size; [bold] is false for a font that has a regular file only.
 */
class DevanagariFace(val file: String, val variable: Boolean = false, val scale: Float = 1f, val bold: Boolean = true)

/** Stands for the reader's imported font in [DevanagariFace.file]; AppFonts loads it from the imported file. */
const val IMPORTED = "<imported>"

val HindiFont.face: DevanagariFace
    get() = when (this) {
        HindiFont.NotoSans -> DevanagariFace("notosansdevanagari")
        HindiFont.NotoSerif -> DevanagariFace("notoserifdevanagari", variable = true)
        HindiFont.Hind -> DevanagariFace("hind")
        HindiFont.Mukta -> DevanagariFace("mukta")
        HindiFont.TiroSanskrit -> DevanagariFace("tirodevanagarisanskrit", bold = false)
        HindiFont.Martel -> DevanagariFace("martel", scale = 1.04f)
        HindiFont.Baloo -> DevanagariFace("baloo2", variable = true)
        HindiFont.Kalam -> DevanagariFace("kalam")
        HindiFont.Amita -> DevanagariFace("amita", scale = 1.08f)
        HindiFont.Yatra -> DevanagariFace("yatraone", scale = 1.04f, bold = false)
        HindiFont.Rozha -> DevanagariFace("rozhaone", scale = 0.94f, bold = false)
        HindiFont.Eczar -> DevanagariFace("eczar", variable = true)
        HindiFont.Teko -> DevanagariFace("teko", variable = true, scale = 1.06f)
        HindiFont.Jaini -> DevanagariFace("jaini", bold = false)
        HindiFont.Modak -> DevanagariFace("modak", bold = false)
        HindiFont.Imported -> DevanagariFace(IMPORTED)
    }
