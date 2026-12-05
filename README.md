<p align="center">
  <img src="docs/images/logo.png" alt="GitaVerse logo" width="120">
</p>

<h1 align="center">GitaVerse</h1>

<p align="center">
  <strong>An offline, ad-free Bhagavad Gita reader for Android.</strong><br>
  Read each verse in Sanskrit, with transliteration, Hindi and English. Understand every word. Keep your own notes.
</p>

<p align="center">
  Kotlin · Jetpack Compose · Material 3 Expressive · Android 8.0+ · no internet permission, no tracking
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL v3 or later" src="https://img.shields.io/badge/license-GPL--3.0--or--later-blue"></a>
</p>

---

**Version 2.4.0** (versionCode 10) · **18 chapters, 700 verses** · Package `in.visheshraghuvanshi.gitaverse`

Links: [Privacy policy](https://gitaverse.visheshraghuvanshi.in/privacy) · [Terms](https://gitaverse.visheshraghuvanshi.in/terms) · [Source code](https://github.com/vishesh0x/gitaverse) · Feedback: [mail@visheshraghuvanshi.in](mailto:mail@visheshraghuvanshi.in)

## Features

**Reading**
- Every verse in four layers you can switch on and off: Sanskrit, transliteration, Hindi and English.
- Word-by-word meanings: tap a word to see its meaning in English, Hindi or both (glossary terms too).
- Reading mode with adjustable text size (90% to 140%).
- Continue reading from exactly where you stopped.
- Every chapter opens with a short overview, and the 74 featured verses have a key takeaway and a reflection prompt.

**Your own space**
- Save verses and write private notes on any verse; export notes as plain text through the share sheet.
- Daily reading goal, streak counter and an optional daily reminder.
- Share a verse as text or as a picture card (1080×1350, the verse on the hero card with your translations), with a link to the app.
- Hindi interface (choose English or हिन्दी in the welcome tour or under Me > Appearance).
- Back up saved verses and notes to a file and restore them on a new phone, optionally protected with a password (AES-256-GCM, key from PBKDF2). A restore only adds, never removes. No storage permission needed.
- Verse of the day: a shuffle through all verses (each once before any repeat), optionally limited to featured verses, with a "Show another verse" button.

**Finding things**
- Search verses, chapters and topics, or type a verse number such as `2.47` to jump straight to it.
- Search your saved verses, notes and words on the Saved screen.
- Glossary of key Sanskrit terms, and topic shortcuts on Home.

**Look and feel**
- Material 3 Expressive design: springy buttons, tonal cards, large rounded shapes.
- Eight themes under Me > Appearance, each a complete look designed as a whole (colours for light and dark, typeface, corner shapes, card style and navigation bar), and each previewed in its own look:
  - **GitaVerse**: saffron and indigo on warm paper, Paper Mono, soft round cards and the floating pill.
  - **Material You**: the wallpaper's colours in the phone's own type (Android 12+).
  - **Festival**: violet night, marigold and rose; round Fredoka and very round, borderless cards.
  - **Timetable**: the verse on a navy departure board, line-blue actions and signal-yellow notes on cool white; Barlow signage type, crisp ruled cards, docked bar.
  - **Honey**: honey yellow and glossy black on soft greys; white grouped cards, the phone's own type, docked bar.
  - **Sticker**: coral, cream and pastels; bold ink outlines with hard shadows and chunky Space Grotesk.
  - **Palm Leaf**: an old manuscript, ink on parchment with kumkum red and turmeric gold; EB Garamond, square corners.
  - **Ink**: black ink on rice paper with a vermilion seal for every action; geometric Jost, square and quiet.
- Font: keep the theme's own, or pick one of 14 popular web fonts (Roboto, Open Sans, Inter, Poppins, Montserrat, Lato, Nunito, Raleway, Rubik, Oswald, Playfair Display, Lora, Roboto Slab, JetBrains Mono) or 11 creative display faces (Bricolage Grotesque, Syne, Unbounded, Fraunces, Instrument Serif, Gloock, Shrikhand, Bagel Fat One, Caveat, Pixelify Sans, Jersey 10) for English and roman text in any theme. Widgets, shared verse pictures and printed chapters use it too.
- Hindi and Sanskrit font: Noto Sans Devanagari, or one of 14 other Devanagari fonts: readable ones (Noto Serif, Hind, Mukta, Tiro Devanagari Sanskrit with its Vedic signs, Martel, Baloo 2) and creative ones (Kalam, Amita, Yatra One, Rozha One, Eczar, Teko, Jaini, Modak). Used for verses, Hindi translations, the Hindi interface, widgets, shared pictures and print.
- Import your own fonts: Me > Appearance > Font (or Hindi and Sanskrit font) > Your fonts > Import. Any TrueType or OpenType file up to 20 MB; the app checks it is a real font, reads its name and which scripts it covers, and keeps a private copy (nothing leaves the phone). Imported fonts work in widgets, shared pictures and print too, and can be removed again. Both font settings fold away and show the current choice.
- App icon: seven launcher icons designed for GitaVerse: Classic, Om, Lotus (on teal), Diya (on indigo), Chakra (gold on indigo), Peacock feather and the गी Monogram, each with a themed-icon (monochrome) layer for Android 13+.
- Light, dark or follow the system in every theme, with an optional pure-black AMOLED mode.
- Floating navigation pill (swipe it to change tab), or a full-width docked bar in the Timetable, Honey, Palm Leaf and Ink themes.
- Phones, tablets, foldables and desktop windows, portrait and landscape. Layouts follow the Material window size classes (Compact under 600dp, Medium from 600dp with a side rail, Expanded from 840dp with two columns); on Expanded windows the chapter list sits beside the open chapter.
- Predictive back gestures.
- Full keyboard support: Tab/arrows and Enter/Space for every control, Ctrl+1 to Ctrl+4 switch tab, `/` or Ctrl+K opens search, Esc or Alt+← goes back, `?` lists all shortcuts. In the reader: N/→/Page Down and P/←/Page Up for next and previous verse, B to bookmark, T for text size, Ctrl+C copies the verse. Anywhere: Ctrl+= / Ctrl+− / Ctrl+0 change the text size, Ctrl+N opens a new window, F11 toggles full screen.

**Desktop (Googlebook, ChromeOS, connected displays)**
- Resizable, multi-instance windows: opens at 1100×760dp, shrinks to 360dp wide, and the taskbar's "New window" works. Ctrl+N or "Open in new window" on any verse or chapter opens it beside the current one.
- Right-click (or Shift+F10 / the Menu key) on a verse or chapter: Open, Open in new window, Copy verse, Share, and on Saved also Add to collection and Remove. The same actions are offered to screen readers.
- Hand cursor and hover states on everything clickable; tooltips on icon-only buttons (hover, keyboard focus or long press).
- Material scrollbars appear while a page scrolls with a wheel or trackpad.
- Ctrl + scroll wheel (or trackpad pinch) zooms the reader text, like a browser.
- Select and copy part of a translation with the mouse; drag the verse card into another app to drop its text.
- Full screen with F11 (on Android 14+ a desktop window fills the display and returns to its old size; Esc leaves).

**Home-screen widgets and shortcuts** (Jetpack Glance)
- Streak and goal: your streak, today's progress towards your goal and a nudge to keep it going; tap to continue reading. The flame turns grey when the streak has lapsed.
- Verse of the day: today's verse in your languages; tap to read it, or shuffle for another. Resizes from 2×2 (reference and start of the verse) to 4×3 (whole verse and a translation), fitting as many lines as there is room for.
- Both follow the app's theme: its colours, corners, frame (Sticker shadow, Outlined ring) and fonts. Colours come from the wallpaper only with the Material You theme (Android 12+).
- Text is measured before it is placed, so large phone font sizes, Hindi and long streaks shrink or drop a line instead of being cut off.
- Both redraw just after midnight and when the clock or time zone changes.
- Launcher shortcuts (long-press the app icon): Continue reading, Verse of the day, Search.

**Private by design**
- Works fully offline: **no INTERNET permission**.
- No accounts, no analytics, no ads. Notes, bookmarks and progress stay on the device (`allowBackup` is off).
- The only permission is notifications, requested only when you turn the reminder on.
- In-app screens for Credits and licences, Privacy policy, and Terms.

## Content and credits

| Content | Source | Licence |
|---|---|---|
| Sanskrit verses, transliteration, Hindi and English translations | Gita app by the Ved Vyas Foundation, [github.com/gita/gita](https://github.com/gita/gita) | Unlicense (public domain) |
| Word-by-word meanings, glossary, chapter overviews, verse takeaways and reflections | Written with **Claude** (Anthropic), an AI assistant | AI-generated, may contain mistakes |
| Fonts: Paper Mono, Noto Sans Devanagari, Fredoka, Barlow, Space Grotesk, EB Garamond, Jost, Roboto, Open Sans, Inter, Poppins, Montserrat, Lato, Nunito, Raleway, Rubik, Oswald, Playfair Display, Lora, JetBrains Mono, Bricolage Grotesque, Syne, Unbounded, Fraunces, Instrument Serif, Gloock, Shrikhand, Bagel Fat One, Caveat, Pixelify Sans, Jersey 10 | Their authors | SIL Open Font License 1.1 (texts in `app/src/main/assets/fonts/`) |
| Font: Roboto Slab | Christian Robertson (Google) | Apache License 2.0 (`app/src/main/assets/fonts/LICENSE-RobotoSlab.txt`) |

Please check the word meanings against a trusted teacher or edition before relying on them for serious study.
The credits shown in the app live in `app/src/main/assets/content/credits.json`.

All text is stored as JSON under `app/src/main/assets/content/`:

```
content/
  chapters.json        the 18 chapters (names, summaries, verse counts)
  glossary.json        glossary terms
  topics.json          topic shortcuts on Home
  credits.json         the Credits screen
  verses/
    chapter_01/
      sanskrit.json  transliteration.json  hindi.json  english.json  words.json  tags.json
    chapter_02/ ...
```

Where Swami Ramsukhdas translated several verses as one passage (35 places, e.g. 1.4–1.6), each of those verses shows that passage with a note such as "(श्लोक 1.4–1.6 का संयुक्त अनुवाद)". Chapter intros, part titles, search topics and the study aids have Hindi versions (`summaryHi`, `overviewHi`, `titleHi`, `subtitleHi`, `takeawayHi`, `reflectionHi`), shown when the interface is in Hindi.

Verses use the standard 700-verse numbering (chapter 13 has 34 verses; Arjuna's opening question is not counted as a verse). Version 2.1.0 moved chapter 13 to this numbering and moves each reader's saved verses, notes and progress along with it, once.

One folder per chapter and one file per layer, each keyed by verse number, so a single translation is easy to edit or replace. Only `sanskrit.json` is required. `./gradlew test` checks the files (misnamed folders, verse numbers out of range, layers that skip a verse, chapter counts).

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose (alpha BOM 2026.09.00), Material 3 Expressive |
| Navigation | Navigation 3 (one back stack per tab, tablet list-detail scene) |
| Widget | Jetpack Glance 1.1 |
| Storage | Preferences DataStore (user data), bundled JSON assets (content) |
| Background | WorkManager (daily reminder, midnight widget refresh) |
| Serialization | kotlinx.serialization |
| Build | Android Gradle Plugin 9.5.3, Gradle 9.9.3 |
| SDK | min 26 (Android 8.0), target 37, compile 37.2 |
| Tests | JUnit 4, kotlinx-coroutines-test, Robolectric, Compose UI test |

## Project structure

```
app/src/main/java/in/visheshraghuvanshi/gitaverse/
  core/       app container (manual DI), adaptive sizes, reminders, utilities, app config (AppInfo.kt)
  domain/     plain Kotlin models, repository interfaces, use cases (no Android imports)
  data/       JSON asset reader, DataStore storage, backup and migration
  feature/    one package per screen: home, chapters, chapter, reader, saved, search, glossary, me, onboarding, about
  ui/         theme, shared components, icons, navigation
  widget/     home-screen widget, its updater and midnight refresh
app/src/main/assets/   content and fonts
app/src/test/          unit and Robolectric UI tests
.github/workflows/     CodeQL code scanning
```

Layers depend inward only: `feature` and `ui` use `domain`; `data` implements `domain`.

## Building

You need Android Studio (a version that supports AGP 9.4) and a JDK. `gradle/gradle-daemon-jvm.properties` asks for JDK 25; the code itself targets Java 17.

```bash
./gradlew :app:assembleDebug       # debug APK
./gradlew :app:installDebug        # install on a connected device
./gradlew test                     # unit and Robolectric tests
./gradlew :app:lintDebug           # Android lint
./gradlew :app:assembleRelease     # release build (R8 + resource shrinking)
```

The Gradle wrapper is included, so `./gradlew` works out of the box (Gradle 9.9.3). The daemon needs a JDK 25 installed; if Gradle cannot download one, point it at yours with `-Dorg.gradle.java.installations.paths=/path/to/jdk-25`.

Judge speed on a **release** build; Compose is much slower in debug.

For release signing, create `keystore.properties` next to `settings.gradle.kts` with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. It is git-ignored. Without it the release build is unsigned.

## Configuration

| What | Where |
|---|---|
| Version | `versionName` and `versionCode` in `app/build.gradle.kts` |
| Feedback email, privacy, terms, website and source links | `core/config/AppInfo.kt` (a blank link hides its button) |
| Demo reader for screenshots | `USE_SAMPLE_USER_DATA` in `AppInfo.kt` (keep `false` for release) |
| Fonts | `app/src/main/assets/fonts/`, loaded by `ui/theme/AppFonts.kt` |
| Imported fonts | `core/fonts/ImportedFonts.kt` (checking and storing; files in the app's `files/imported_fonts/`) |
| Themes (colours, shapes, type, cards) | `ui/theme/Themes.kt`, `ui/theme/` |
| App icons | `activity-alias` entries in `AndroidManifest.xml`, `core/icon/AppIcons.kt`; the artwork (`res/drawable/ic_launcher_*_foreground.xml` and `_monochrome.xml`) is generated by `docs/tools/app_icons.py` (needs fontTools and uharfbuzz) |
| R8 rules | `app/proguard-rules.pro` |

## Before a release

1. Set `WEBSITE_URL` in `AppInfo.kt` if you want a website button, and make sure `USE_SAMPLE_USER_DATA` is `false`.
2. Check the licence details of the translators whose work appears in the Ved Vyas Foundation data, and keep that proof.
3. Create a signing key, build with `./gradlew :app:bundleRelease`, and raise `versionCode` above the one on Google Play.
4. Test the **release** build on a phone, a tablet and a desktop window (Android Studio's "Desktop" emulator or a Googlebook/Chromebook: resize the window, open a second one, right-click, keyboard only, Ctrl+scroll) in light and dark and in every theme, including the reminder, a chapter opened from a notification, and killing the app from recents then reopening it (also after locking and unlocking the screen).
5. In Play Console: fill in the Data safety form (the app collects and shares nothing), add the privacy policy URL, and complete the content rating and target audience forms.
6. Replace screenshots with real captures of the Home, Reader, Chapters, Saved, Search, Me, welcome tour, dark theme, a tablet and the widget.

## Notes for contributors

- Kotlin package names starting with `in` need backticks: `` `in`.visheshraghuvanshi.gitaverse ``.
- A single Compose font cannot hold two scripts. For a string that mixes Devanagari and English, use `String.withScriptFonts()`.
- Animations use the theme's motion scheme: small things keep the springy feel; whole-screen moves use a spring without overshoot.
- Release builds need R8 rules for anything created by reflection (Room inside WorkManager, Navigation 3 route classes). A wrong rule only shows in a release build, so always smoke-test one.
- The splash exit animation must not assume the splash has an icon; Android can hand over an icon-less splash after the app was killed in the background.
- Gradle prints "Configuration.setVisible(boolean) has been deprecated" warnings. They come from the Android Gradle Plugin itself.

## Ideas for later

- In-App Review prompt. Google's review library adds no INTERNET permission, but it is under the proprietary Play Core SDK terms, so it needs a licence decision for a GPL app (and would keep the app off F-Droid).
- More translations, once their licences are clear.
- Hindi versions of the chapter overviews, takeaways and reflections (English only today), and takeaways for more verses.
- A generated Baseline Profile (a `:baselineprofile` module run on a device) to replace the hand-written rules in `app/src/main/baseline-prof.txt`.

## License

GitaVerse's source code is licensed under the **GNU General Public License v3.0 or later**. See [`LICENSE`](LICENSE) and [`NOTICE.md`](NOTICE.md). The fonts and the Bhagavad Gita text keep their own licences, listed above. The GitaVerse name and logo are the author's own artwork.

<p align="center"><em>॥ ॐ श्री कृष्णार्पणमस्तु ॥</em></p>
