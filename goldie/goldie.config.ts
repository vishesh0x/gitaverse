/**
 * Google Play phone screenshots, made with goldie (https://github.com/software-mansion-labs/goldie).
 *
 *   GOLDIE_CONFIG=goldie/goldie.config.ts npx -y goldie@0 doctor
 *   GOLDIE_CONFIG=goldie/goldie.config.ts npx -y goldie@0 capture   # needs a running Pixel 10 Pro / 9 Pro emulator
 *   GOLDIE_CONFIG=goldie/goldie.config.ts npx -y goldie@0 frame
 *   GOLDIE_CONFIG=goldie/goldie.config.ts npx -y goldie@0 studio
 *
 * `capture` replays the argent flows in .argent/flows on an emulator. Without one (a CI box with no KVM), the
 * Robolectric harness renders the same five screens into out/raw/pixel-10-pro/ instead:
 *
 *   SHOTS=1 ./gradlew :app:testDebugUnitTest --tests '*GoldieCaptures*'
 *
 * and `frame` takes it from there. Output: goldie/out/screenshots/pixel-10-pro/en-US/ (1080 x 1920).
 */
const config = {
  appRoot: "..",
  // goldie installs this build on the emulator (a native debug build paints no overlay).
  appPath: "../app/build/outputs/apk/debug/app-debug.apk",
  bundleId: "in.visheshraghuvanshi.gitaverse",
  android: {
    appPath: "../app/build/outputs/apk/debug/app-debug.apk",
    applicationId: "in.visheshraghuvanshi.gitaverse",
  },

  devices: ["pixel-10-pro"],
  locales: ["en-US"],
  appearance: "light",
  // iPhone bezel art; goldie frames the Play phone with its bundled Pixel 10 Pro bezel instead.
  frame: { variant: "17-pro-silver" },

  theme: {
    // The app's own saffron palette.
    background: "linear-gradient(165deg, #FFF8F2 0%, #FFE6D2 60%, #FFD3B0 100%)",
    headlineColor: "#3A1F0B",
    subheadColor: "#6B4E3D",
    fontFamily: '"DM Mono", ui-monospace, monospace',
    copyHeightRatio: 0.24,
    deviceWidthRatio: 0.84,
    template: "editorial",
    layout: "classic",
  },

  store: {
    name: "GitaVerse",
    subtitle: { "en-US": "Bhagavad Gita, verse by verse" },
    developer: "Vishesh Kumar Raghuvanshi",
    category: "Books & Reference",
    rating: 4.9,
    ratingCount: "New",
    ageRating: "Everyone",
    price: "Free",
    description: {
      "en-US":
        "All 700 verses of the Bhagavad Gita in Sanskrit, Hindi and English, with word-by-word meanings. " +
        "A verse for every day, a reading streak, bookmarks and your own notes.\n\n" +
        "No account, no ads, no internet needed: everything stays on your device.",
    },
  },

  scenes: [
    {
      kind: "screenshot",
      id: "home",
      flow: "store-01-home",
      headline: { "en-US": "A verse for every day" },
      subhead: { "en-US": "Sanskrit, Hindi and English, side by side." },
    },
    {
      kind: "screenshot",
      id: "reader",
      flow: "store-02-reader",
      headline: { "en-US": "Read it your way" },
      subhead: { "en-US": "Every word explained, at the size you like." },
    },
    {
      kind: "screenshot",
      id: "chapters",
      flow: "store-03-chapters",
      headline: { "en-US": "All 18 chapters, 700 verses" },
      subhead: { "en-US": "Pick up exactly where you left off." },
    },
    {
      kind: "screenshot",
      id: "search",
      flow: "store-04-search",
      headline: { "en-US": "Find the verse you need" },
      subhead: { "en-US": "Search by word, topic or verse number." },
    },
    {
      kind: "screenshot",
      id: "saved",
      flow: "store-05-saved",
      headline: { "en-US": "Keep what moves you" },
      subhead: { "en-US": "Save verses and write your reflections." },
    },
  ],
};

export default config;
