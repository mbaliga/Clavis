# Changelog

All notable user-visible, data-format and release-relevant changes to Clavis are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions are semantic (docs/DECISIONS.md D-16) and dates are ISO. The release workflow refuses a tag whose `## [x.y.z]` section is missing here, and the section becomes the top of the GitHub Release notes.

## [Unreleased]

## [0.1.0-rc.2] - 2026-12-22

Second release candidate. Known pre-release requirements: this is one person's experiment (N=1), not a validated
pedagogy, and no build of it has been run on a phone, a tablet or a Mac or Windows computer anyone owns.

### First run and learning

- Reworded the first run in plain words: what the app is, what you will be learning, and where to go next. Learn opens with one card that says what the first session is, until you have done it.
- A word is only asked for in a form you have been shown (D-34). Before, a cloze, an echo or the "Word due" widget could ask for another form of the word.
- Took jargon and one personal reference ("your Urdu") out of Learn, Letters, Languages, Settings, Story, Texts, Cosmos and the hypotheses screen.

### Fixed

- A comic page that cannot be read says so and offers to try again; the lines under it stay usable. Before, it looked like a page that was still loading (USABILITY U16).
- Back returns to the screen you came from, several steps deep, and Story keeps its page (U17).
- A record that cannot be read at start-up gets a card with "Try it again" and "Save it as a file" in place of a two-second message (U10, D-35).
- Citation numbers in running text answer to a 48 dp touch (U24).
- Sentences draws rows as they scroll into view, re-ranks only when what you know changes, and no longer checks the disk for every clip on every change (U34).
- The desktop window opens no larger than the screen it is on.
- `lineOf` (Japanese and Chinese display, gloss and speech text) no longer depends on a JVM-only regular expression, and strips a line-break gap after a supplementary-plane Han character.

### Added

- Save your record to a file and open it again, on every platform (D-35). Copy-as-text stays.
- Six Android home-screen widgets: Word due, The pool, Your record, Last dip, Word origins and Your languages (docs/widgets.md, D-31). Word due shows the next word's line with the word gapped, and **Recall it** opens a session with that word first. No permission, no network, no new dependency. While a widget is placed, the app writes their summary to `widgets/glance.json` under `noBackupFilesDir`, outside every backup; removing the last widget deletes it. A widget tap waits for start-up and never interrupts the first run, a check or a session.
- Domain: `core.widget` with its tests, and `ClavisEngine.startLaneSession`, a session held in one lane that leaves `state.intent` and the Paths log alone.

### Platforms

- Android: application id `com.asoc.clavis`; every candidate has its own versionCode, 10062 for this one (D-33). System-bar icons follow the app's theme. New `signed-release.yml` builds the Play bundle and APK by hand or on a pull request, signs them when the keystore secrets exist and labels them UNSIGNED when they do not. `check-play-build.sh` fails the build on a wrong id, code or target API, on any permission the store answers do not name, and on a store text that is too long.
- iPhone and iPad: `iosArm64` and `iosSimulatorArm64` targets, a SwiftUI shell (`iosApp/`, `com.asoc.clavis`) and `ios.yml` (domain tests on the simulator, Xcode build, launch on an iPhone and an iPad simulator).
- Linux: `.deb`, tarball with a per-user installer, and Flatpak, for x86-64 and arm64. Each pull request installs and starts them on a clean runner.
- Ubuntu Touch: the app itself as a click with its own arm64 Java runtime (`clavis.asoc`), and the frozen ten-language web build as a second click labelled "reference build" (D-32).
- macOS and Windows: `desktop-installers.yml` builds the `.dmg` and the `.msi` on each pull request, installs them on a clean runner and starts the app. Both are unsigned.

### State migration

- None. The learner document's schema is unchanged. The preferences file gains one optional field, the path of an unreadable copy.

## [0.1.0-rc.1] - 2026-09-16

### Domain (`:shared`)

- Added the Kotlin Multiplatform domain layer ported from the v0.10 web build: corpus model and gzip pack decoder, language registry, FSRS-5 scheduler (19-weight vector, `DECAY` −0.5, `FACTOR` 19/81), selection and grading engines (lane hopping, the 6-hour scene rule, one productive language per family), the baseline vocabulary test with pseudoword foils, the Paths engine, and the balloon-geometry and cloze-mask helpers.
- Added the learner-state store: one JSON document per profile (`clavis-state.json`) written to a temporary file and atomically renamed, with a schema version for migrations (D-12). A document that cannot be decoded is kept beside the fresh one as `clavis-state.json.corrupt-<epoch>` and the app says so; a rejected backup import never touches the stored file.
- The baseline test's candidate pool admits every Unicode letter and drops capitalised surfaces with a Unicode-aware check (D-19); results record the rule as `tests{l}.pool = "unicode"` (a web-build import has none).
- Paths: the Letters branch is an extra that never displaces the free-reading and game floors (the fan may hold six), is offered only for scripts a primer ships for (`hasScriptPrimer` in the registry: ja, ko, zh, ar), and is cleared by opening the tab in Letters (D-21). When every language is resting, a session is refused with the reason instead of serving a paused language (D-6).
- Added about 180 JVM unit tests that run on desktop and on both Android unit-test variants (`:shared:allTests`), plus an integration test against the real packs when `pipeline/build/packs` is present.

### Content pipeline (`pipeline/`)

- Added the parameterised corpus pipeline (extract → annotate → pseudo → pack_assets → pack_web → validate) driven by `languages.json`; 17 languages are enabled, the nine defaults plus English and opt-in Portuguese, Latin, Russian, Polish, Ukrainian, Turkish and Hindi (D-6).
- Added lexicon hygiene (wordfreq and Wiktionary attestation) so translator names and credit tokens can no longer become cloze targets (D-7).
- Added enrichment stages: etymology (Wiktionary via wiktextract/kaikki.org and EtymDB 2.1), example sentences (Tatoeba, permissive audio only) and pronunciations (IPA plus Wikimedia Commons audio references with per-file licences) (D-5, D-7).
- Committed the generated packs as app resources (`composeApp/src/commonMain/composeResources/files/packs/`, about 22 MB with the page art) so the app and CI build without the corpus (D-3).
- Generated packs: `clavis-comics` 2026.09.02 (CC BY 4.0; 1,460 balloons from 305 pages of 39 Pepper&Carrot episodes), `clavis-lexicon` 2026.09.02 (CC BY-SA 4.0), `clavis-etymology` 2026.09.02 (CC BY-SA 4.0), `clavis-sentences` 2026.09.02 (CC BY 2.0 FR), `clavis-pronunciations` 2026.09.02 (CC BY-SA 4.0; audio per file). Every pack carries a generated `ATTRIBUTION.md`; blank translator credits in an episode's `info.json` are skipped.

### Application (`:composeApp`)

- Added the Compose Multiplatform app for Android and desktop: the full light/dark token set and type ramp (Hind, Rozha One, IBM Plex Mono; Noto script fallbacks bundled on desktop), a floating dock on phones and a navigation rail on wide windows, modal states that suppress navigation, persisted view state, and desktop keyboard shortcuts.
- Added onboarding (five steps with the language picker), the per-language baseline test, the Learn pool with the lane row, coverage bars and "Just reading", the complete session loop — cloze, read, echo and language-ID encounters over the real comic pages with cropped and whole-page lettering sharing one cloze mask — the session summary, Settings (languages with the one-productive-per-family warning, rhythm, appearance, voices, export/import, feedback via the share sheet, reset), You (record, per-lane table and the H1/H4′/H8/H9 panels with N=1 caveats) and the Colophon (claims, all forty references, generated credits, glossary, notices) with citations that return to the claim.
- Added platform services: app directories, text-to-speech (Android system voices, shut down with the Activity; desktop Piper → system voice → none, each a separate process that receives the utterance after `--`, on stdin or through the environment — never as a parsable option), WAV playback on desktop and MediaPlayer on Android, bounded file import (2 MB read through a bounded stream, mostly-text check, at most 5,000 lines kept) and an HTTPS-only downloader (redirects only to HTTPS, 25 MB cap, `.part` file cleaned up, cache names from a SHA-256 of the URL) that runs only when the user taps a recording (D-13).
- Bundled the generated content packs and the app icon set; headless desktop UI tests cover the boot-to-summary flow on the real packs, the cloze-leak regression on both render paths, navigation, theme and font fallbacks.
- Added Cosmos — the Field (pseudo-3D word cloud with camera, entry wave, picking and focus web) and Explore (force-directed graph of the 1,250-word subsample with Families hulls and a Relations lens) — with a word card showing reading, IPA, origin with its provenance, relations, memory, and one clearly labelled play control: a Commons/Tatoeba recording fetched only on tap, otherwise the device's synthetic voice.
- Added Paths (branch fan as a tree and as a force map, the longer view per language, undo), Story (free page-by-page reading with numbered balloons and tap-to-speak), Languages (the catalogue with speak/read/off per language, the cited one-productive-per-family warning, honest per-language coverage from the pack manifests and presets), Letters (Japanese, Korean, Chinese and Arabic primers), Media (import .txt/.srt/.lrc and read them against your vocabulary, with "met this word out here" logging) and Sentences (Tatoeba sentences ranked by how much of them you already know, with CC-licensed recordings on tap).
- The Android manifest declares `INTERNET` for that single download-on-tap path; nothing is fetched otherwise (D-13). Desktop audio playback supports WAV, MP3 and OGG (LGPL 2.1 decoders; the licence text ships in the app resources, in the colophon and in `THIRD_PARTY_NOTICES.md`).
- The learner document is encoded on the UI thread once per burst of commits and written (temp file, fsync, rename) by a single writer thread, so a tap no longer waits for the disk; the activity flushes on stop and the desktop window on close. The Learn pool is disabled with an explanation when every language is resting. Keyboard auto-repeat and double presses no longer grade two reads in a row.
- Android cloud backup now excludes the learner-state document, its atomic-write temp file, and the `corrupt/` directory of unreadable-document backups (`android:dataExtractionRules` on API 31+, `android:fullBackupContent` on API 26–30); device-to-device transfer is left unrestricted (`PRIVACY.md`).
- System/predictive back now steps back through onboarding, the baseline test, a live session, the colophon overlay, a secondary view and the Cosmos word card instead of exiting the app, mirroring the existing desktop Escape-key behaviour (`PredictiveBackHandler`).
- RTL fixes: the Story page/Sentences/Media/Colophon/Settings chrome that showed a literal `←`/`→` now resolves the glyph from the ambient layout direction so it still points toward the correct edge when mirrored; the Paths tree's spine/elbow connector and each card's kind-colour accent stripe now mirror under RTL instead of staying pinned to the physical left edge; a target-language surface/lemma form spliced into a larger English sentence (session hints, the echo result line, a Cosmos relation chip) is now wrapped in a Unicode directional isolate so it can no longer flip the whole line's reading order.
- Accessibility: the compact topbar's Settings button and several secondary controls (`QuietButton`, `SpeakButton`, the interactive `Chip`, the `Cite` reference button, the `LinkButton`) now meet the ~48dp touch-target guidance; the family-constraint dismiss scrim is now announced as a button; the "Your record" table's columns grow instead of wrapping at large font scale.

### Release engineering

- Added single-source versioning (`gradle/version.gradle.kts`): `-Pclavis.version` > `CLAVIS_VERSION` > `ClavisVersion.kt`; `versionCode = MAJOR·10000 + MINOR·100 + PATCH` (`ClavisVersion.CODE` is 100 for 0.1.0 and a unit test keeps it derived from `NAME`); per-OS desktop package versions so jpackage accepts a 0.x app (docs/RELEASE.md §5). The release preflight accepts the same pre-release numbers as the build (1..29), and the web job uploads only `clavis-<version>-web.html`.
- The desktop runtime classpath excludes `junit:junit:3.8.2`, which jlayer's POM declares by mistake; `THIRD_PARTY_NOTICES.md` lists the bundled fonts and the LGPL decoders exactly and carries the LGPL 2.1 text as an appendix.
- Added opt-in Android release signing from `keystore.properties` or the `CLAVIS_KEYSTORE_*` secrets; without them the release build stays unsigned and the artifacts say so in their names.
- Added the CI workflow (domain and UI tests, lint, debug and R8 release APK with a 16 KB page-size check, Linux uber-jar smoke test, pipeline unit tests) and the tag-triggered release workflow (Android APK and AAB, Linux `.deb` and uber-jar, macOS `.dmg` with optional Developer ID signing and notarization, Windows `.msi`, dependency graphs, `SHA256SUMS.txt`, GitHub Release with pre-release marking).
- Added `LICENSE` (Apache-2.0), `NOTICE`, `THIRD_PARTY_NOTICES.md`, `PRIVACY.md`, `SECURITY.md`, `CONTRIBUTING.md`, `docs/RELEASE.md`, `docs/STORE-LISTING.md`, Dependabot configuration and issue templates.
- Reviewed the R8 configuration against the merged rules; recorded the named-companion rule for `@Serializable` classes.
- Removed the now-dead `versionCode = 100` / `versionName = "0.1.0"` / `packageVersion = "1.0.0"` literals from `composeApp/build.gradle.kts`: every build path already overrides them from `gradle/version.gradle.kts`, confirmed by building with `-Pclavis.version` set.
- The desktop fallback fonts for Hebrew, Japanese, Korean and Chinese are now the Regular static instances (weight 400) of Noto Sans Hebrew / JP / KR / SC, verified from the files' own `name` and `OS/2` tables; the files they replace were variable fonts whose default instance is Thin (100), so those scripts rendered hairline-thin on desktop. The bundled desktop font payload fell from 37 MB to 23 MB. `THIRD_PARTY_NOTICES.md` and the in-app OFL notice quote each file's embedded copyright line (Hebrew is 2024; Arabic and Devanagari 2022) (D-27).
- The release workflow uploads every job's files straight into a draft GitHub Release (created by `preflight`, published by the `release` job only when all five build jobs succeeded, deleted by a `cleanup` job otherwise) instead of passing ~630 MB of intermediates through GitHub Actions artifact storage, which is metered per account and was exhausted; a `workflow_dispatch` dry run uses a throw-away draft that is deleted at the end. CI now uploads only the R8 release APK and its mapping (three days) and never fails verification on an upload error; the debug APK and the uber-jar are no longer uploaded on every push (D-26, docs/RELEASE.md §8 "Storage").

### Documentation

- Added `docs/DECISIONS.md` (D-1 … D-30; D-25 is the record of the 2026-09-02 review pass, D-30 of the 2026-09-16 usability pass) and `docs/build-platform.md` (the verified toolchain matrix and build commands).
- Added `docs/STATUS.md` (what is done, what is pending and who can do it, against the original brief and the pre-tag checklist) and `docs/USABILITY.md` (the screenshot review and heuristic walkthrough: every finding with its severity, evidence and status), with a curated screenshot set under `docs/screenshots/`.

### Known pre-release requirements

- The method is being tested on one person; nothing here is validated pedagogy (D-18).
- Google Play requires `targetSdk` 36 for new apps and updates since 2026-08-31; the build compiles against and targets API 36 on the pinned toolchain. Of the API-36 device pass, the repeatable part is automated (every screen rendered under RTL and at 2× font scale, a semantics and touch-target audit — D-29); TalkBack traversal, the predictive-back preview animation, edge-to-edge insets, Arabic line height, a desktop without CJK/Arabic system fonts and an in-place upgrade over a previous build are still to be recorded on real hardware (docs/RELEASE.md §9); this environment has no emulator or KVM, which is why this tag is `-rc.1` rather than a stable release.
- macOS and Windows installers are unsigned until certificates exist; the release notes and README carry the Gatekeeper and SmartScreen steps. The macOS and Windows packaging jobs were first exercised by the release dry run of 2026-09-16 (docs/STATUS.md §5).
- "Clavis" is a working name. Only a preliminary web search has been done to check for obvious conflicts; it found an existing registered mark in an adjacent field (Clavis Sinica, Chinese-language learning software). It is not a cleared trademark, and a proper trademark check — or a rename — is still pending before any store listing (docs/STORE-LISTING.md, docs/STATUS.md §4).
