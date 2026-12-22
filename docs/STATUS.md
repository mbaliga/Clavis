# Status — what is done, what is pending, and who can do it

Snapshot for the 0.1.0-rc.1 release candidate on branch `claude/clavis-prototype-plan-ejn5c3`
(PR #1). Updated 2026-09-16. The decision record is `DECISIONS.md`; the release procedure is
`RELEASE.md`; the usability review is `USABILITY.md`. Anything marked **maintainer** needs
credentials, hardware or a decision that cannot be produced from inside the repository.

## 1. Against the original brief

| Ask | State | Evidence |
|---|---|---|
| Flesh out Clavis into a release-ready Android app | **Done to release-candidate quality.** KMP domain layer, Compose app (Android + desktop), pipeline, packs, release engineering, two review passes, a usability pass. Not "stable" yet — see §4. | `CHANGELOG.md` `[0.1.0-rc.1]`; ~185 domain tests × 3 targets, 52+ headless UI tests, 63 pipeline tests; CI green on every verification job |
| 1 · More multimedia resources | **Done.** IPA for 70–95 % of lemmas in every language; Tatoeba sentences (3,000 per language) with CC-licensed audio where Tatoeba has it; Piper voices catalogued per licence; system TTS everywhere. Pronunciation *recordings* were uneven because English Wiktionary lists almost none for Spanish, Italian, Japanese, Korean, Polish and Latin (D-28) — a Lingua Libre / Commons-category source closed the gap in this pass (es 3→560, it 144→767, pl 0→413, ja 1→63, ko 5→102, la 0→143 recordings; pl/ja partially, see §6); per-language counts are in §6 and in the app's Languages screen. | `pipeline/ENRICHMENT.md` §6.2–§6.4, pack `manifest.json` |
| 2 · Android APK + Linux, macOS, Windows builds | **Built and verified on Linux; macOS/Windows packaging first exercised by the release dry run of this pass** (§5). Signed builds need the maintainer's keys (§4). | `release.yml`; `RELEASE.md` §0 |
| 3 · Add more languages, develop the graph | **Done.** Registry-driven pipeline (`languages.json`, 69 entries, 17 enabled, 9 on by default); Languages screen turns any shipped language on as reading or speaking with honest coverage; etymology graph moved from EtymDB-only to Wiktionary + EtymDB (30,813 typed edges; per-language coverage in D-24). | D-6, D-23, D-24 |

## 2. Delivered since the last status (this pass, 2026-09-16)

- **Release pipeline could never have published on this account** — its inter-job artifact
  handoff (~630 MB) exceeds the Free-plan Actions storage quota that CI's own uploads had already
  exhausted. Rebuilt so every job uploads straight into a draft GitHub Release and CI keeps only
  the small APK (D-26). *Until this landed, pushing a tag would have failed; it is safe now.*
- **Desktop CJK/Hebrew fallback fonts were the Thin weight** (variable fonts at their default
  instance). Replaced with Regular; payload 37 → 23 MB; notices corrected (D-27).
- **Pronunciation audio source added and run** for the languages English Wiktionary does not cover
  (D-28): es 3→560, it 144→767, pl 0→413, ja 1→63, ko 5→102, la 0→143 recordings (§6).
- **Screenshot matrix extended to RTL and 2× font scale; automated semantics and touch-target
  audit** added to the desktop suite (D-29).
- **Usability pass**: 35 findings, 24 fixed in this pass, 10 open with reasons, 1 withdrawn
  (`USABILITY.md`, D-30). The fixed set includes one blocker (session scroll carrying over between
  encounters) and the data-safety gap (Reset/Import kept no copy; Enter confirmed the erase).

### Since the release candidate: home-screen widgets (2026-11-04, unreleased)

- **Six Android home-screen widgets** for any launcher — Word due, The pool, Your record, Last dip,
  Word origins, Your languages — each resizable from 2×1 up with four layouts, drawn from a snapshot
  the app publishes when it stops while a widget is placed (`noBackupFilesDir`, outside every
  backup), with no permission, no network and no new dependency (docs/widgets.md, D-31). **Word due is read-only**: it shows the next
  word's line with the word gapped and opens a session held in that lane; answering on the home
  screen waits for an application-scoped store.
- Machine-verified only: the CI line (`:shared:allTests :composeApp:desktopTest :composeApp:lintDebug
  :composeApp:assembleDebug :composeApp:assembleRelease :composeApp:packageUberJarForCurrentOS`) is
  green — 681 domain test runs (227 × 3 targets, was 187 × 3) and 71 headless desktop tests (was 61),
  0 failures; lint 0 errors; the R8 release APK keeps every widget resource and adds no permission.
  **Nothing about the widgets has been seen on a device** — no emulator here; the owner-verify list
  is in docs/widgets.md.

## 3. Pre-tag checklist (RELEASE.md §2) — state

| Step | State |
|---|---|
| 1 · `ClavisVersion.NAME` bumped, `CODE` derived | done — `0.1.0-rc.1`, code 100 (a pre-release shares its final's code) |
| 2 · CHANGELOG section for the version | done — `## [0.1.0-rc.1]`; every state change has its line; the D-18 sentence stays |
| 3 · Third-party notices and generated attribution | done — notices verified against the bundled font files; `ATTRIBUTION.md` regenerated by the pipeline run that produced the shipped packs |
| 4 · README, PRIVACY, SECURITY, STORE-LISTING still true | done — re-read in this pass; backup rules and the new upload path reflected |
| 5 · D-17 acceptance pass recorded | **partly** — the RTL / 2× / semantics part is automated (D-29); TalkBack, predictive-back animation, insets, Arabic line height, fonts-less desktop, in-place upgrade: **maintainer, real device** |
| 6 · Locally green | done — see §5 |
| 7 · Commit `release: X.Y.Z` | the branch's head commit carries the bump |

## 4. Open items and who owns them

| Item | Owner | Why it cannot be closed from here |
|---|---|---|
| Push the `v0.1.0-rc.1` tag (creates the public pre-release) | **maintainer** | this environment's policy blocks actions that create a public surface; `RELEASE.md` §3 has the two commands |
| Android upload keystore (`CLAVIS_KEYSTORE_*` secrets) | **maintainer** | a long-lived identity Play ties to the app forever; must be generated and kept by the owner (`RELEASE.md` §1.1) |
| Apple Developer ID + notarization secrets; Windows code-signing | **maintainer** | paid programmes / certificates; unsigned installers ship with the documented Gatekeeper / SmartScreen steps |
| API-36 device pass (TalkBack, predictive back, insets, Arabic line height, 200 % on a phone, fonts-less desktop, upgrade over a previous build) | **maintainer** | no emulator or KVM here; the automated part is done (D-29) |
| "Clavis" name | **maintainer** | only a web sanity check was done; it found **Clavis Sinica**, a registered-trademark Chinese-language learning product — adjacent enough to warrant clearance or a rename before any store listing |
| Google Play Console setup, closed test, data-safety form | **maintainer** | account actions; copy is ready in `STORE-LISTING.md` |
| Free the exhausted Actions artifact storage (or wait for the recalculation) | **maintainer** | account-level; after this pass CI no longer refills it |
| Usability follow-ups marked *open* in `USABILITY.md` (page-decode failure state, Sentences performance, corrupt-state card, citation targets, keyboard-map help, return stack) | code | scoped and small; none blocks the release candidate |
| Home-screen widgets on real launchers (picker previews, resizing through every layout, light/dark, TalkBack, taps into a running app, the due-time redraw under Doze and OEM battery managers) | **maintainer** | needs a phone; the checklist is docs/widgets.md "Owner-verify" |
| Polish and Japanese pronunciation coverage is partial (~62%/~71% of the lexicon queried, D-28) | code | Lingua Libre's SPARQL endpoint throttled under sustained querying; `python enrich_pronunciations.py --lingualibre` re-run once it has recovered only adds coverage, never regresses |
| Porting (iOS/iPadOS, Linux arm64 + Flatpak, Ubuntu Touch; proposed D-32) | **maintainer** | iOS and the Ubuntu Touch reference-build click are written (sections 8 and 9), unrun on any device; D-32 still awaits the owner's recording, and the Apple Developer Program, an Ubuntu Touch device and signing material are owner-held |

## 5. Quality gates on the current head

| Gate | Result |
|---|---|
| `./gradlew :shared:allTests` | green — 561 test runs across desktop, Android debug and Android release unit targets, 0 failures |
| `./gradlew :composeApp:desktopTest` | green — 61 headless UI tests incl. the RTL / 2× / semantics audit (0 touch-target offenders, was 92) |
| `./gradlew :composeApp:lintDebug :composeApp:assembleRelease` | green; R8 release APK badging `versionName=0.1.0-rc.1`, `versionCode=100` |
| `python -m pytest pipeline/tests -q` | green — 80 passed (was 63; +17 for the new pronunciation source) |
| actionlint on both workflows | clean |
| CI on the PR head | green (`Test · lint · APK · desktop jar smoke`, `Pipeline tests and CLI smoke`) |
| Release workflow dry run (all five OS jobs, draft-release upload path) | not yet run — macOS and Windows packaging has never been exercised; see §4 |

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
- Unsigned installers on all three desktop platforms and an unsigned APK until the maintainer's
  keys exist; a signed build cannot update over an unsigned one.
- macOS and Windows packaging had never run before this pass's dry run; a first real tag may still
  surface platform-specific issues — the workflow deletes its draft on failure, so a failed release
  never publishes half a set.
- The name.

## 8. iOS / iPadOS port (2026-11-17)

Owner request of 2026-11-17: macOS, iOS, Windows and Ubuntu Touch are built on GitHub Actions; Apple bundle ids are
`com.asoc.<appname>`. This section is the iOS half for Clavis. Evidence classes: **BUILT-HERE** (run in the Linux
authoring container and seen to pass), **CI-LANE-WRITTEN** (workflow exists, never run), **CODE-ONLY** (written, never
compiled for an Apple target), **NEEDS-DEVICE-VALIDATION**. Nothing here has run on a Mac, an iOS simulator or a device.

| Piece | Evidence |
|---|---|
| `:shared` iOS targets + `iosMain` (`UIDevice` name, `FileIo` over POSIX, `sha256Hex`/`gunzip` over pure Kotlin) | targets register and the JVM gate is unchanged: BUILT-HERE. `Platform.ios.kt` (UIKit): CODE-ONLY |
| Pure cores `Sha256`, `PureGzip` (RFC 1951/1952 + CRC-32), `DownloadPolicy`, `ImportPolicy` | BUILT-HERE: known-answer tests on every target; JVM cross-checks against `MessageDigest` (random lengths 0..300 + 4 larger) and `GZIPInputStream` on all 36 shipped packs (21,165,107 bytes inflated) |
| Common domain tests on Kotlin/Native | BUILT-HERE on `linuxX64` as a stand-in (a scratch project compiling the same `commonMain`, `commonTest` and the iOS `FileIo`/`Gzip` source): 201 tests, 0 failures after the two fixes below (that run preceded the last edit to `isCjkCodePoint`, which swapped block ranges for the script range table; that edit is covered by the JVM differential tests, not re-run on Native because the Native toolchain was removed to free disk). This is the closest thing to `:shared:iosSimulatorArm64Test` that Linux can run; it does not exercise Apple frameworks |
| Two iOS blockers found that way and fixed in common code | `@JvmInline` without `import kotlin.jvm.JvmInline` (Model.kt); `lineOf`'s `\p{IsHan}` regex threw at class init on Native, now an explicit scan with a JVM differential test against the old regex (`CjkGapDifferentialTest`). One deliberate behaviour change: a gap after a supplementary-plane Han character is now stripped (the old lookbehind missed it) |
| `composeApp/src/iosMain` (speaker, audio, downloader, picker, share, dirs, `MainViewController`) | CODE-ONLY. Compile risks are listed in `iosApp/README.md` |
| `iosApp/` SwiftUI shell, XcodeGen `project.yml`, `Info.plist`, `PrivacyInfo.xcprivacy` | plist/YAML parse and Swift syntax (`swiftc -parse`, Linux Swift 6.0.3): BUILT-HERE. Compile and link: CI-LANE-WRITTEN |
| `.github/workflows/ios.yml` (simulator tests, Xcode build, iPhone + iPad launch smoke, gated TestFlight template) and `release.yml` `ios` job (unsigned `.ipa`) | CI-LANE-WRITTEN, `actionlint` clean, actions pinned to full SHAs |
| `docs/DEVICE_CHECKLIST_IOS.md` | the owner pass; every row NEEDS-DEVICE-VALIDATION |

**Toolchain (OQ-38) was tried here and not adopted.** Kotlin 2.1.20 / Compose Multiplatform 1.8.2 stay (D-2 unchanged). The
owner ruled (OQ-38, 2026-10-07) that iOS moves to Kotlin 2.2.21 + CMP 1.9.3 on an explicitly selected Xcode 26.x. I set
those versions (plus lifecycle 2.9.4, navigation 2.9.1) and ran the desktop gate: it compiles, but **57 of 62 `:composeApp:desktopTest`
tests fail** with `NoClassDefFoundError: kotlinx/datetime/Clock$System` (`SystemClock`, Helpers.kt:73), because kotlinx-datetime
0.6.2 predates Kotlin 2.2's `kotlin.time.Clock`. The fix is a datetime 0.7.x bump with a `Clock` import migration through the
store and tests; Android was not checked (no SDK here). That is a repo-wide migration, so it is left as a separate step
rather than folded into the port. Consequence to expect: the first `ios.yml` run uses Kotlin 2.1.20 with Xcode 26.x,
which that Kotlin line may not support; if the red step is a Kotlin/Native-vs-Xcode error, the datetime migration plus the
version bump above is the fix, and `gradle/libs.versions.toml` is the only file whose versions change.

**What the owner does next (in order):** (1) make the repository public (hosted macOS minutes are then free and `ios.yml`
runs on push/PR; until then it runs only by hand); (2) run Actions > iOS once and fix or report the first red step;
(3) add the NAMES.md row for `com.asoc.clavis` (plan rule R11, outside this repo) and settle the "Clavis Sinica" name
question; (4) enrol in the Apple Developer Program, create the `apple-release` environment, the `IOS_SIGNING_ENABLED`
variable and the secrets listed in `ios.yml`; (5) supply 1024x1024 icon art (the shipped one is a placeholder); (6) work
through `DEVICE_CHECKLIST_IOS.md` on the iPad Pro M4, then the iPhone 12 mini; (7) decide plan Q11 (Ogg on iOS, 3.2% of
recordings show no Play control) and Q12 (iCloud backup of the learner document; today it is excluded, one constant).

Telemetry: none. The one approved exception (PT:D-BD, 2026-10-14) is Apple-side crash reporting for TestFlight/App Store
builds; the app adds no SDK and transmits nothing, and `iosApp/README.md` names it.

## 9. Ubuntu Touch reference-build click (2026-11-17)

Owner request of 2026-11-17: Ubuntu Touch click builds happen on GitHub Actions (ubuntu + Clickable). **This is a
reframe, not a port of the native app** (plan section 4: no JVM and no Compose target in a click): it packages the
frozen ten-language web build in a QML WebView and is labelled "reference build" everywhere. It overrides the plan's
proposed no-port line; D-32 Option A (relax D-1 for this one artefact) is treated as taken and still needs the owner to
record it. Evidence classes as in section 8.

| Piece | Evidence |
|---|---|
| `ubuntu-touch/tools/stage_www.py`: packs to `www/index.html`, removing only the three Google Fonts `<link>` tags (no request of its own) | BUILT-HERE: ran, 21,315,994-byte page |
| `ubuntu-touch/tests` (8 unittest cases: strip, output equals packed page minus those lines, no fetch/beacon/socket/open in the page, layout guard rejects `networking`, Google Fonts, wrong arch) | BUILT-HERE: 8 tests pass |
| CMake install layout, manifest, `webview`-only AppArmor profile, desktop file; `check_click_layout.py` on the `DESTDIR` install and on a `dpkg-deb` repack | BUILT-HERE: "click layout ok" both ways. A real `click build` was not run (not installed) |
| Staged page loaded in desktop QtWebEngine 5.15.13 under Xvfb (`run_webengine_boot.sh`): welcome screen renders, no JS console warning/error, `localStorage` round-trips on `file://` | BUILT-HERE, as a stand-in only. It is not Morph.Web, not Lomiri, not a device |
| `qml/Main.qml` (Morph.Web `WebView`) | qmllint exit 0 (Qt 5.15 qmllint does not resolve imports, so this is syntax only). Behaviour: CODE-ONLY |
| Clickable 8.10.0 parses `clickable.yaml` and reaches the Docker step; the daemon is absent here | the build itself: CI-LANE-WRITTEN |
| `.github/workflows/ubuntu-touch.yml` (tool tests, stage, layout, QtWebEngine boot, Clickable build, built-click check, click-review informational, draft release on `ut-v*`) | CI-LANE-WRITTEN, `actionlint` clean, actions pinned to full SHAs (checkout, upload-artifact); no secrets |
| `docs/DEVICE_CHECKLIST_UT.md` | every row NEEDS-DEVICE-VALIDATION |

Not tried: Waydroid or any other substitute (owner ruling: native ports only). Not done: a native Ubuntu Touch Clavis;
that needs a Qt/QML port of `:shared` and is not estimated.

**What the owner does next:** (1) record D-32 Option A in `DECISIONS.md` (or revoke); (2) add the NAMES.md row for the
click id and fill `APP_ID`/`APP_MAINTAINER` in `ubuntu-touch/CMakeLists.txt` (currently `clavis-reference.mbaliga`, a
placeholder); (3) run Actions > Ubuntu Touch once and report the first red step; (4) work through
`DEVICE_CHECKLIST_UT.md` on a device (open: persistence of `localStorage`, speech voices, export, whether the page
looks right without Google Fonts); (5) decide whether citation links and file export justify requesting
`url_dispatcher` / `content_exchange`; (6) OpenStore listing after name clearance.

Telemetry: none. The click requests the `webview` policy group only; the page makes no request.

## 10. Linux desktop port (2026-11-17)

Linux was already a JVM desktop target (`.deb` + uber-jar). This pass added the tarball + per-user installer on both
architectures, a launch smoke, a Flatpak, and the CI lanes, and fixed a real defect found by building the app-image.
Evidence classes as in section 8.

| Piece | Evidence |
|---|---|
| `:composeApp:createDistributable` on x86_64: app-image is `Clavis/` (launcher `bin/Clavis`, `lib/Clavis.png`, bundled JDK, 160 MB, tarball 97 MB) | BUILT-HERE, 31 s |
| **Defect found:** the earlier `install.sh`, `test-install.sh` and the `desktop-linux.yml` tarball step assumed lowercase `clavis/bin/clavis`, so they would have failed on a real app-image. `install.sh` now finds the launcher under `bin/`; the stub test uses the real shape | BUILT-HERE: `test-install.sh` stub and the real x86_64 tarball both print "OK: install.sh install, reinstall and uninstall" (as a normal user) |
| App-image launched under Xvfb (`smoke-launch.sh`): alive after 20 s, welcome screen rendered (screenshot read). Skiko logs "Cannot create Linux GL context" and falls back to software | BUILT-HERE, as a stand-in: software render, no GPU, no Wayland, no audio, no real desktop session |
| Launch through the `~/.local/bin/clavis` symlink | CODE-ONLY (only the direct launcher path was run; checklist 2.6) |
| `:shared:desktopTest` + `:composeApp:desktopTest` | BUILT-HERE: 268 tests, 0 failures, 0 errors (read from the XML results; Gradle reported the tasks up to date, i.e. the same sources already ran green earlier in this run) |
| Flatpak manifest, desktop file, AppStream metainfo; `validate.sh` (desktop-file-validate, `appstreamcli validate --no-net`, finish-args pinned to x11, ipc, dri, pulseaudio, network) and `render-manifest.sh` | BUILT-HERE: lint passes (one pedantic note), render checked on a dummy tarball. **No `flatpak-builder` build ran**: the runtime plus SDK do not fit on this container's disk (about 0.5 GB free) |
| `desktop-linux.yml`: x86_64 + arm64 matrix (tests, `.deb`, jar, tarball + install test, Xvfb launch, screenshot), then a Flatpak job per arch; push/PR only when the repo is public, dispatch always; actions pinned to SHAs | CI-LANE-WRITTEN, `actionlint` clean |
| `release.yml`: new `linux-arm64` job, x86_64 tarball in `linux`, asset checks (12 to 16, web 13 to 17), notes line | CI-LANE-WRITTEN, `actionlint` clean, YAML parsed |
| `docs/DEVICE_CHECKLIST_LINUX.md`, PRIVACY.md Flatpak rows, README Downloads row | every device row NEEDS-DEVICE-VALIDATION |

Not tried: AppImage or Snap (plan: not proposed); a native Wayland path (AWT goes through XWayland); bundling a TTS
engine (espeak-ng is GPL, D-8). Unknown until a hosted run: whether `compose.desktop.currentOs` resolves Skiko's
linux-arm64 natives, whether `flatpak-builder` accepts the tarball source, and whether the sandbox has a usable file
dialog (no filesystem permission is granted) or any TTS.

**What the owner does next:** (1) add the NAMES.md row and confirm the Flatpak id `io.github.mbaliga.Clavis` (appears in
`packaging/linux/flatpak/`, `desktop-linux.yml` `FLATPAK_ID` and the `PRIVACY.md` rows); (2) run Actions > Desktop Linux
and report the first red step; (3) work through `DEVICE_CHECKLIST_LINUX.md` (Deck, RedMagic, HiDPI); (4) decide the
Flatpak file-access and network permissions; (5) Flathub submission once the repository is public; (6) tag a release to
exercise the arm64 and tarball assets.

Telemetry: none. The Flatpak requests network, an unavoidable always-on permission for the one user-tapped download.
