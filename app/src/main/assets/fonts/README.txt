GitaVerse fonts (bundled; an offline app has to ship its own)
=============================================================

English and roman script (UI, English, transliteration), one face per theme (ui/theme/Type.kt, ThemeFont):
    GitaVerse   Paper Mono      papermono_regular/medium/semibold/bold.ttf   (OFL-PaperMono.txt)
    Festival    Fredoka         fredoka_variable.ttf                         (OFL-Fredoka.txt)
    Timetable   Barlow          barlow_regular/medium/semibold/bold.ttf      (OFL-Barlow.txt)
    Sticker     Space Grotesk   spacegrotesk_variable.ttf                    (OFL-SpaceGrotesk.txt)
    Palm Leaf   EB Garamond     ebgaramond_variable.ttf                      (OFL-EBGaramond.txt)
    Ink         Jost            jost_variable.ttf                            (OFL-Jost.txt)
    Material You and Honey use the phone's own sans: nothing bundled.

Popular web fonts the reader can pick in place of the theme's (Me > Appearance > Font; ThemeFont and AppFont):
    roboto, opensans, inter, montserrat, nunito, raleway, rubik, oswald, playfairdisplay, lora, robotoslab,
    jetbrainsmono   <name>_variable.ttf
    poppins         <name>_regular/medium/semibold/bold.ttf
    lato            <name>_regular/bold.ttf
Creative display faces (AppFont.creative):
    bricolagegrotesque, syne, unbounded, fraunces, caveat, pixelifysans   <name>_variable.ttf
    instrumentserif, gloock, shrikhand, bagelfatone, jersey10              <name>_regular.ttf (one weight only)
    Licences: OFL-<Name>.txt; Roboto Slab is Apache 2.0 (LICENSE-RobotoSlab.txt).
    Roboto, Open Sans and Inter have width or optical-size axes as well; those were pinned to their defaults
    (fontTools.varLib.instancer) so only the weight axis is left, before the subsetting below.
    Bricolage Grotesque and Fraunces also had their extra axes (opsz, wdth, SOFT, WONK) pinned to the defaults.
All but Roboto Slab are under the SIL Open Font License.

Reserved Font Names: Lato, Lora, Playfair Display and Raleway reserve their names, and the OFL does not allow a
modified copy (a subset counts) to carry a reserved name. Those four are therefore the unmodified Google Fonts
files, not subset; only Lato's Regular and Bold are shipped, to keep the size down. Check OFL-<Name>.txt for a
"with Reserved Font Name" line before subsetting any new font. The other Google Fonts files were cut down to Latin, Latin-1, Latin Extended-A
and Latin Extended Additional (which has the dotted IAST letters) with fontTools' pyftsubset, without hinting, to
keep the app small:
    pyftsubset FONT.ttf --unicodes="U+0020-007E,U+00A0-00FF,U+0100-017F,U+1E00-1EFF,U+2010-2027,U+2030-2044,U+20B9,U+2122,U+2190-2193,U+2212" \
      --layout-features='kern,liga,calt,ccmp,locl,mark,mkmk' --no-hinting --desubroutinize

Hindi, Sanskrit and every Devanagari word: Noto Sans Devanagari  (SIL Open Font License, OFL-NotoSansDevanagari.txt)
    notosansdevanagari_regular.ttf   notosansdevanagari_medium.ttf   notosansdevanagari_semibold.ttf   notosansdevanagari_bold.ttf

File names are lower case with underscores; AppFonts.kt loads them. If a file is missing the system font is used
instead, so the app still runs. Paper Mono and Noto Sans Devanagari do not have the dotted IAST letters (ṛ ṣ ṅ ṭ ḍ ṇ ṁ ḥ): Android draws those from
the system font, one letter at a time.
