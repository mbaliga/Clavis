# Status: what is done, what is pending, and who can do it

Snapshot for the 0.1.0-rc.2 release candidate on branch `claude/release-candidate`, 2026-12-22. The decision record is
`DECISIONS.md`; the release procedure is `RELEASE.md`; the usability review is `USABILITY.md`; the checks to run on real
devices are `DEVICE_CHECKS.md`. Anything marked **maintainer** needs credentials, hardware or a decision that cannot be
produced from inside the repository.

Nothing has been published: no tag, no release, no store upload. **No build has been run on a phone, a tablet, or a
computer anyone owns.** Everything below was checked by tests and by clean hosted runners.

## 1. Against the original brief

| Ask | State | Evidence |
|---|---|---|
| Flesh out Clavis into a release-ready Android app | **Done to release-candidate quality.** KMP domain layer, Compose app (Android + desktop), pipeline, packs, release engineering, two review passes, a usability pass. Not "stable" yet — see §4. | `CHANGELOG.md` `[0.1.0-rc.1]`; ~185 domain tests × 3 targets, 52+ headless UI tests, 63 pipeline tests; CI green on every verification job |
| 1 · More multimedia resources | **Done.** IPA for 70–95 % of lemmas in every language; Tatoeba sentences (3,000 per language) with CC-licensed audio where Tatoeba has it; Piper voices catalogued per licence; system TTS everywhere. Pronunciation *recordings* were uneven because English Wiktionary lists almost none for Spanish, Italian, Japanese, Korean, Polish and Latin (D-28) — a Lingua Libre / Commons-category source closed the gap in this pass (es 3→560, it 144→767, pl 0→413, ja 1→63, ko 5→102, la 0→143 recordings; pl/ja partially, see §6); per-language counts are in §6 and in the app's Languages screen. | `pipeline/ENRICHMENT.md` §6.2–§6.4, pack `manifest.json` |
| 2 · Android APK + Linux, macOS, Windows builds | **Built and verified on Linux; macOS/Windows packaging first exercised by the release dry run of this pass** (§5). Signed builds need the maintainer's keys (§4). | `release.yml`; `RELEASE.md` §0 |
| 3 · Add more languages, develop the graph | **Done.** Registry-driven pipeline (`languages.json`, 69 entries, 17 enabled, 9 on by default); Languages screen turns any shipped language on as reading or speaking with honest coverage; etymology graph moved from EtymDB-only to Wiktionary + EtymDB (30,813 typed edges; per-language coverage in D-24). | D-6, D-23, D-24 |

## 2. What 0.1.0-rc.2 adds

`CHANGELOG.md` has the full list. In short: a first run in plain words; recall that only asks for a form you have seen
(D-34); back that returns to where you were; a card for a record that cannot be read and backups as files (D-35); a
comic page that says when it failed; six Android widgets (D-31); a versionCode per candidate (D-33); the Play listing
and its answers; and builds for iPhone, iPad, Linux arm64, Ubuntu Touch, macOS and Windows on every pull request (D-32).

## 3. Pre-tag checklist (RELEASE.md §2)

| Step | State |
|---|---|
| 1 · `ClavisVersion.NAME` and `CODE` | done: `0.1.0-rc.2`, 10062 |
| 2 · CHANGELOG section for the version | done |
| 3 · Third-party notices and generated attribution | unchanged since rc.1: no pack and no font changed |
| 4 · README, PRIVACY, SECURITY, STORE-LISTING still true | done: re-read against the code, false claims removed |
| 5 · D-17 acceptance pass recorded | **maintainer**: `DEVICE_CHECKS.md` |
| 6 · Green | see the checks on the pull request |
| 7 · Tag | **maintainer** |

## 4. Open items and who owns them

| Item | Owner | Why it cannot be closed from here |
|---|---|---|
| The name "Clavis" | **maintainer** | a web check found **Clavis Sinica**, a trademarked Chinese-language learning product: close enough to need clearance or a rename before any store listing |
| Android upload keystore: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` | **maintainer** | a long-lived identity that the owner makes and keeps (`RELEASE.md` §1.1) |
| Play Console: app record, closed test, data safety, content rating, audience | **maintainer** | account actions; every answer is ready in `store/play-console.md` |
| Hosted privacy page and the contact mailbox | **maintainer** | Play rejects a policy address that does not load |
| Feature graphic and phone screenshots | **maintainer** | need a real phone and an eye |
| Device checks | **maintainer** | no phone or emulator here (`DEVICE_CHECKS.md`) |
| Apple Developer Program, then signing secrets | **maintainer** | paid membership; until then the iPhone, iPad and Mac builds are unsigned |
| Windows code-signing certificate | **maintainer** | until then SmartScreen warns on install |
| OpenStore review of the `clavis.asoc` click | **maintainer** | an unconfined click is reviewed by hand |
| Polish and Japanese recordings are partial (~62 % and ~71 % of the words were looked up, D-28) | code | the source throttled; a re-run only adds |
| Open usability notes U5, U6, U27, U28, U31, U35 | **maintainer**, then code | layout and taste, not faults |

## 5. Quality gates

Each runs on every pull request that touches its files.

| Workflow | What it proves |
|---|---|
| CI | domain tests on three targets, the headless screen tests (every screen, light and dark, right-to-left, 2× text, touch targets), lint, debug and release APK, 16 KB page alignment, the desktop jar starting |
| Signed release (Play upload) | the Play bundle and APK build; id, versionCode, target API 36, permissions, size and store-text lengths are what the store answers say; signed when the secrets exist |
| Desktop Linux | `.deb`, tarball and Flatpak for x86-64 and arm64; the `.deb` and the tarball are installed and started under a virtual display |
| iOS | domain tests on the iOS simulator; the Xcode build; the app launched on an iPhone and an iPad simulator and alive after 20 seconds |
| Ubuntu Touch | the native click built for arm64 and reviewed; the reference click built, reviewed and its page loaded in QtWebEngine |
| Desktop installers | the `.dmg` and `.msi` built, installed on a clean runner, started |
| Pipeline | the corpus pipeline's tests |

## 6. Content coverage that a user will actually meet

Recordings with a permissive licence, from the shipped pack manifest (`clavis-pronunciations`),
before this pass's second audio source (D-28) → after:

| Lang | es | it | pl | ja | ko | la | fr | de | nl | en | ru | zh | uk | pt | tr | ar | hi |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Before | 3 | 144 | 0 | 1 | 5 | 0 | 1523 | 1548 | 1483 | 1521 | 1330 | 1100 | 1032 | 689 | 205 | 121 | 14 |
| After | **560** | **767** | **413** | **63** | **102** | **143** | 1523 | 1548 | 1483 | 1521 | 1330 | 1100 | 1032 | 689 | 205 | 121 | 14 |

fr/de/nl/en/ru/zh/uk/pt/tr/ar/hi were not touched by this pass (verified byte-identical). Polish
and Japanese are partial — Lingua Libre's SPARQL endpoint throttled under sustained querying from
one process, so ~62% of the Polish lexicon and ~71% of the Japanese lexicon were actually queried;
a plain re-run only adds coverage, it never regresses an existing result (`pipeline/ENRICHMENT.md`
§6.4).

Thin lanes (badge shown in the app): Arabic (177 scenes, 8 episodes), Hindi (16 scenes), Turkish
(223), Latin (389), Korean (470 scenes, 137 pages — now flagged relative to the richest lane).

## 7. Risks worth stating plainly

- The method is one person's experiment (D-18); nothing in the app is validated pedagogy.
- Until the maintainer's keys exist every build is unsigned, and a signed build cannot install over an unsigned one.
- The tag-triggered release workflow has never run from start to finish. It deletes nothing and publishes nothing when a
  job fails: the draft waits.
- The name.

## 8. iPhone and iPad

The app is the same Compose code inside a SwiftUI shell (`iosApp/README.md`), bundle id `com.asoc.clavis`. Kotlin stays
at 2.1.20 and Compose Multiplatform at 1.8.2 (D-2). The owner ruled on 2026-10-07 that iOS should move to Kotlin 2.2.21
and Compose 1.9.3; that move was tried and breaks 57 desktop screen tests until kotlinx-datetime is migrated to 0.7,
which is a repository-wide change and is left as its own step.

Known gaps: 406 of 12,614 recordings are Ogg Vorbis, which iOS cannot play, so they show no Play control. The learner's
record is excluded from iCloud backup, to match Android; one constant changes that. The app icon is the desktop icon
scaled up, a stand-in for final art.

No SDK and no telemetry. The one exception the owner approved (2026-10-14) is the crash reporting Apple itself does for
TestFlight and App Store builds.

## 9. Ubuntu Touch

Two clicks (D-32, `ubuntu-touch/README.md`). `clavis.asoc` is the app itself with its own arm64 Java runtime; it needs
the `unconfined` template. The second is the frozen ten-language web page, labelled "reference build", which asks for
the `webview` policy only and makes no request. Neither has been started on a phone. The open question for the native
click is whether Java's window toolkit draws and takes touch under Xwayland there.

## 10. Linux

`.deb`, per-user tarball and Flatpak for x86-64 and arm64 (`packaging/linux/README.md`). The hosted runners have no
graphics card, so what they prove is the software-rendered path. The Flatpak id `io.github.mbaliga.Clavis` is a proposal;
Flathub submission is the maintainer's. The Flatpak asks for network access for the one download a person taps.
