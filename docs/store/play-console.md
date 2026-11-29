# Clavis: Play Console answer sheet

> Only the **deltas** from `Personal-Tracker/store/HOUSE_DEFAULTS.md`, in the shape of
> `csapp/docs/store/play-console.md`.
>
> Written 2026-11-29 from `main` @ `135b334` (the only commit on `main`): source, both manifests'
> sources, `gradle/libs.versions.toml`, the packs under `composeApp/src/commonMain/composeResources/files/packs/`,
> `CHANGELOG.md`, `docs/STATUS.md`, `docs/RELEASE.md`, and the workflows. Nothing here was built, merged or run:
> the container has no Android SDK and no device. Claims are "code-complete" at most. Nothing in this repo has been
> device-verified.

| | |
|---|---|
| applicationId | `io.github.mbaliga.clavis` (permanent once published; the debug build adds `.debug`) |
| Version | `0.1.0-rc.1`, versionCode **`100`** (`gradle/version.gradle.kts`: MAJOR*10000 + MINOR*100 + PATCH) |
| minSdk / targetSdk / compileSdk | `26` / `36` / `36` (`gradle/libs.versions.toml`) |
| Category | **Education** (not in `HOUSE_DEFAULTS.md` 4.1; chosen here) |
| Publisher | A System of Cells |
| Contact email | `clavis@asystemofcells.com` |
| Website | `https://asystemofcells.com/clavis` |
| Privacy policy | `https://asystemofcells.com/clavis/privacy` (working copy: `privacy-policy.md`) |
| Changelog file | `fastlane/metadata/android/en-US/changelogs/100.txt` (named by the versionCode) |

**The owner must create the hosted privacy page and the `clavis@asystemofcells.com` mailbox before submission.**
Neither exists as far as this repo shows. Play rejects a policy URL that 404s, redirects to a login or sits behind a
private repo. Confirm the page returns 200 for a logged-out reader and the alias delivers (`RUNBOOK.md` section 1).
The website URL above is a proposal in the same house pattern; confirm it too.

## Where this stands

- `0.1.0-rc.1` is a release candidate. `docs/STATUS.md` (2026-09-16) says the domain tests, headless UI tests, lint and
  an R8 release APK (badging `versionName=0.1.0-rc.1`, `versionCode=100`) were green on the PR head. I could not
  re-check that here.
- No tag has been pushed, no release published, no keystore exists, nothing has been submitted to Play. Every
  on-device item in `docs/RELEASE.md` section 9 is still open (TalkBack, predictive-back preview, edge-to-edge insets,
  Arabic line height, upgrade over a previous build).
- The AAB lane exists: `release.yml` and `docs/RELEASE.md` run `:composeApp:bundleRelease`. Unsigned unless the four
  `CLAVIS_KEYSTORE_*` secrets are set (`composeApp/build.gradle.kts` logs "no release signing configured").

## Blockers before the first upload

1. **Name.** `docs/STATUS.md` section 4 records that a web check found **Clavis Sinica**, a registered-trademark
   Chinese-language learning product, "adjacent enough to warrant clearance or a rename before any store listing".
   Nothing in the repo shows that was resolved. The applicationId, `app_name`, `title.txt` and every doc carry the name.
2. **Upload key and Play App Signing.** None exists. The repo and the house runbook disagree (see Contradictions):
   `docs/RELEASE.md` 1.4 says to upload the same key that signs the GitHub APK (so sideloads and Play installs share a
   certificate); `RUNBOOK.md` says let Play manage the signing key and keep yours as the upload key. Decide once; it
   cannot be changed later without a key upgrade.
3. **versionCode reuse.** A pre-release shares its final's code, so `0.1.0-rc.1` and `0.1.0` are both `100`, and Play
   needs a strictly increasing code per upload (`docs/RELEASE.md` section 5). Upload at most one build per X.Y.Z. If
   the rc goes to the closed track, the final must be `0.1.1` or higher.
4. **Store assets.** Icon is ready; feature graphic and screenshots are not (`images/README.md`).
5. **Permissions list not confirmed on a real artifact.** See Permissions: the library-merged entries are expected,
   not observed. Run `aapt2 dump permissions` (or read the Play Console "App bundle explorer") on the release AAB/APK.

## Owner decisions this sheet does not make

| # | Question | Notes |
|---|---|---|
| O1 | Keep the name Clavis, or rename? | Blocker 1. |
| O2 | applicationId `io.github.mbaliga.clavis` or the house pattern `com.asoc.<slug>` (csapp uses `com.asoc.ping`)? | Permanent once published. `io.github.` ties the id to a GitHub namespace rather than the publisher. The brief for this listing fixed the current id; this is a flag, not a change. |
| O3 | Data safety answer for the tap-to-play download (next section). | The most consequential answer in the form. |
| O4 | Public listing, closed test only, or internal. | Google requires a personal account created after 2023-11-13 to run a closed test with 12 testers for 14 days before production access (as recorded in the csapp sheet, fetched 2026-11-04; re-check). Account type is not recorded anywhere I read. |
| O5 | Target audience: confirm **18 and over**. | `docs/STORE-LISTING.md` and `docs/04-personas.md` say not for children or classrooms. The comic is a cartoon fantasy webcomic; an Education app with an 18+ audience is allowed but unusual. |
| O6 | IARC answers for the comic's content. | See Content rating. I did not review the 305 comic pages. |
| O7 | Tablet screenshots. | Play does not require them; `docs/RELEASE.md` 6 asks for 4+. |
| O8 | Whether to ship the 7 optional reading languages in the first build. | They already ship in the packs (reading-only toggles in Languages); the listing mentions them with the thin-coverage caveat. Hindi has 16 scenes and zero example sentences. |
| O9 | Replace `docs/STORE-LISTING.md` and `PRIVACY.md` with these, or reconcile them. | They contain statements this pass found untrue (see Contradictions). Not edited here by instruction. |

## Data safety

`docs/STORE-LISTING.md` and `PRIVACY.md` say "no data collected, no data shared". That tests the wrong thing. Google's
definition is any transmission off the device, including to a third party (the csapp sheet cites help answer 10787469;
re-read the live form). What the code does, read from source:

- **Network code.** One path. `ClavisStore.playClip` calls `HttpDownloader.download`
  (`composeApp/src/androidMain/.../platform/HttpDownloader.kt`), only when the user taps *Download*/*Play* on a
  recording. https only, including every redirect; at most 5 redirects; 25 MB cap; 15 s connect and 30 s read
  timeouts; result written to `<cache>/audio/<sha256 of URL>.<ext>`. The URLs in the shipped packs point at
  `upload.wikimedia.org` (Wikimedia Commons) and `audio.tatoeba.org`. Nothing else in `commonMain`, `androidMain` or
  `shared` opens a socket (`grep` for http/URL/UriHandler found only this, the Colophon's browser links, and
  reference data).
- **What that request carries.** The user's IP address, a User-Agent of the form
  `Clavis/0.1.0-rc.1 (offline-first language app; user-initiated download)`, and the URL path, which identifies the
  one recording requested and so the word or sentence the user chose to hear. No cookies, no account, no device or
  advertising identifier, no learner state.
- **Colophon links.** Each reference has a button that calls `LocalUriHandler.openUri`, handing the URL to the
  user's browser on a tap. The app transmits nothing there itself.
- **Android text-to-speech.** `AndroidSpeaker` gives the comic or sentence text to the device's own TTS engine. Which
  engine, and whether it uses a network voice, is outside Clavis and not checkable here. Say so in review notes if
  asked.
- **Clipboard and share sheet.** *Export* copies the whole learner document to the clipboard on tap (it is not a file;
  see Contradictions). *Send feedback* opens the share sheet with an editable draft (version, enabled languages,
  encounter count); the app sends nothing itself.
- **SDKs.** `composeApp/build.gradle.kts` and `libs.versions.toml` list no analytics, crash, ads, Firebase or Google
  Play services dependency. `crash-recovery` is described in `docs/DECISIONS.md` D-11 as planned and is not wired.

| Question | Answer |
|---|---|
| Collect or share any required data types? | **Owner decision O3.** Option A: declare nothing, on the ground that the only transmission is a user-initiated GET of a public file from the host that serves it, carrying no learner data and no identifier. Option B: declare conservatively, treating the requested URL as app-interaction data sent to a third party. Either way, do **not** paste "No, nothing is transmitted": it is false. Read Google's live wording and decide. A conservative reading is consistent with the csapp sheet's stance. |
| Encrypted in transit | **Yes.** The downloader refuses any non-https URL and any non-https redirect. |
| Data deletion | There is no account and the developer holds nothing. In the app, *Settings > About > Reset everything* erases the learner document after a confirm, and *Your texts > Delete* removes one imported text. Downloaded recordings live in the app cache and go with Android's Clear cache or uninstall. If O3 is Option A the deletion question may not apply; otherwise say users can delete in the app and by uninstalling. |
| Processed ephemerally | Do not claim it. |
| Purpose (if declared) | App functionality. |
| Optional | Yes: nothing is fetched until the user taps a recording. |

Other App content answers are the house defaults: ads **No**; advertising ID **No** (confirm with
`./gradlew :composeApp:dependencies | grep -i "play-services-ads\|AD_ID"` and the merged release manifest); news,
COVID, government, financial, health **No**.

## Permissions

| Permission | Source | Why |
|---|---|---|
| `INTERNET` | app manifest (comment there: "used by exactly one path") | The tap-to-download recording path above and nothing else. |
| `<queries>` `android.intent.action.TTS_SERVICE` | app manifest | Not a permission. Package visibility on Android 11+ so the app can see the system text-to-speech engines. No `QUERY_ALL_PACKAGES`. |
| `<app id>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` and a matching `uses-permission` | **expected** from `androidx.core` (pulled in by Activity/Compose); not observed | App-private signature permission. Check on the release artifact. |

Everything else a manifest merge might add (for example `androidx.startup`'s provider or `ProfileInstallReceiver`,
which is guarded by `android.permission.DUMP`) comes from libraries and is **not verified here**: the container has no
SDK, so no merged manifest was produced. The app declares no `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`,
`FOREGROUND_SERVICE`, `POST_NOTIFICATIONS`, storage, camera, microphone, location, contacts or `AD_ID`, uses no
WorkManager and no foreground service, and shows no notifications. The one exported component the app declares is
`MainActivity` (launcher only). `compose.uiTooling` is `debugImplementation`, so the debug `PreviewActivity` should
be absent from release. All permissions that are present are normal permissions: no declaration form and no demo
video.

Backup: `allowBackup="true"`, with `clavis-state.json`, its temp file and `corrupt/` excluded from cloud backup
(`data_extraction_rules.xml`, API 31+; `backup_rules.xml`, API 26-30) and device-to-device transfer left open on 31+.
`ui-prefs.json` (the theme choice) is not excluded; it only holds that setting.

## App access

**All functionality is available without special access.** There is no login. First run shows an onboarding flow and
a language picker; no credentials are needed for any screen. The network is needed only to download a recording.
No reviewer credentials, no demo video.

## Target API and platform behaviour

- `targetSdk 36` meets Google's rule (new apps and updates must target API 36 from 2026-08-31, per `CHANGELOG.md` and
  `docs/RELEASE.md` 6; extension to 2026-11-01 has lapsed). Re-check at submit time.
- 16 KB pages: `CHANGELOG.md` says CI includes a 16 KB page-size check on the R8 APK. Confirm on the release AAB.
- `MainActivity` calls `enableEdgeToEdge()`; system and predictive back go through `PredictiveBackHandler`. Both are
  read from source only (STATUS lists insets and the predictive-back preview as device-pass items).

## Content rating, UGC and AI content

- Questionnaire: category `Utility, Productivity, Communication, or Other` in the house default; for this app the
  category in the questionnaire may be `Reference, News, or Educational`. Choose what Console offers.
- UGC and interaction: **No.** There is no posting, no sharing between users, no account and no report UI. The user
  can import their own text file, but it stays on the device (`MediaScreen`: "never uploaded").
- Violence and similar: **Owner decision O6.** `docs/STORE-LISTING.md` says "no violence beyond cartoon comedy in the
  source comic". That is the author's claim, not something I checked against the 305 pages. Answer the questionnaire
  after looking at the pages; mild cartoon fantasy violence may be a "Yes". Expect Everyone or similar; do not
  promise it. The rating is IARC's output.
- Unrestricted internet browsing: **No.** The Colophon hands links to the system browser; Clavis is not a browser.
- AI-generated content policy: not applicable. No code in the repo calls a model or generates content.

## Store listing text

`fastlane/metadata/android/en-US/` holds `title.txt` (6 characters), `short_description.txt` (75), `full_description.txt`
(under 4000) and `changelogs/100.txt` (under 500). No em dashes, and none of the forbidden vocabulary listed in
`docs/STORE-LISTING.md` ("Vocabulary check").

## Listing gate

`HOUSE_DEFAULTS.md` 4.3 rule 4: never claim behaviour that is not device-verified. Every row below is code-complete
and none has been run on a phone. The owner should tick a row before the matching sentence ships, or cut it.

| Listing claim | What to check on a phone (release build) | Ticked |
|---|---|---|
| Comic pages render with balloons lettered in the chosen language, English on tap | Open a session in each of ja, ko, zh, ar (RTL) and one Latin-script language | no |
| Recall rounds: cloze, read, echo, "Which language is this?" | Complete a session; check a missed word returns after about ten minutes | no |
| FSRS-5 scheduling and the three Settings sliders | Change retention, new per day, session size; confirm they persist after a restart | no |
| Yes/no check with invented words | Take the check for one language | no |
| Paths fan | Open Paths, take a branch | no |
| Cosmos Field and Explore, word card (reading, IPA, origin, memory) | Open both views; open a card; check performance on a mid-range phone | no |
| One speaking language per family, with cited warning | Turn on a second speaking language in a family | no |
| Letters primers (ja, ko, zh, ar) | Open each tab | no |
| Story, free reading | Open Story | no |
| Your texts: import `.txt`/`.srt`/`.lrc` through the Android picker, or paste | Import one of each | no |
| Sentences with English on tap, ordered by known share | Open for one language | no |
| Recording downloads only on tap and plays (MediaPlayer, mp3/ogg/wav) | Tap one in Cosmos and one in Sentences; confirm nothing downloads beforehand | no |
| Device text-to-speech used when no recording exists, and labelled | Check with a language that has no installed voice (message appears) and one that has | no |
| Works offline | Airplane mode: open a session and Cosmos; only recording taps fail, with a message | no |
| Export copies to the clipboard; Import reads it back; Reset everything erases | Round-trip on one phone | no |
| Light, dark and system themes | Toggle in Settings | no |
| Coverage figures (39 episodes; Korean about a third; Arabic 8 episodes; Hindi 16 scenes) and the thin-language marker | Compare the Languages screen with the description | no |
| "No account, no ads, no analytics, no crash upload" | Confirm no extra permissions or network on the release build (for example with a packet capture during a session) | no |
| Progress is the share of the comic readable at 95 of 100 words | See the You screen after a session | no |
| Upgrade installs over a previous build without losing state | `docs/RELEASE.md` 9 | no |

## Pre-submit checklist

- [ ] Resolve the name (O1) and the applicationId (O2)
- [ ] Create `https://asystemofcells.com/clavis/privacy` (publish `privacy-policy.md`) and the `clavis@` alias; confirm 200 and delivery
- [ ] Generate the upload keystore and set the four `CLAVIS_KEYSTORE_*` secrets; decide the Play App Signing path (Blocker 2)
- [ ] Tag `v0.1.0-rc.1` (or the next version) and build the signed AAB; check versionCode against Blocker 3
- [ ] Read the merged manifest and run `aapt2 dump permissions` on the AAB/APK; update Permissions and the policy
- [ ] Run `docs/RELEASE.md` section 9 and the Listing gate on a real phone; tick or cut
- [ ] Decide Data safety (O3), IARC answers (O6) and audience (O5) against the live Console forms
- [ ] Make the feature graphic and 2 to 8 phone screenshots (`images/README.md`)
- [ ] Re-check Google's target-API rule and the closed-test requirement at submit time

## Contradictions found in the repo (not changed here)

1. `PRIVACY.md` says Export "writes your state document to a file you choose". The code copies it to the clipboard
   (`SettingsScreen.kt` `YourDataCard`, "to the clipboard only"). `docs/STORE-LISTING.md` also says "as a file".
2. `docs/STORE-LISTING.md` lists "an optional downloaded one" voice. `SettingsScreen.kt` says "this build has no
   download yet", `docs/STATUS.md` says Piper voices are "catalogued", and `SECURITY.md` says the app downloads "content
   packs and voices". Only recordings are downloaded.
3. `docs/STORE-LISTING.md` says "Shows where words come from ... unlocked after you have met a word twice". The code
   gates only the look-alike siblings in a cloze result (`showSiblings = c.reps >= 2`); the origin line on a word card
   is not gated. Cut from this listing.
4. `docs/STORE-LISTING.md` and the onboarding text say "the only score" is the share readable at 95%, but
   the You screen also shows encounters, days showed up, recall percentage and mix-ups.
5. `docs/STORE-LISTING.md` and `PRIVACY.md` say Data safety is "no data collected". See Data safety.
6. `docs/STORE-LISTING.md` points the privacy URL at `PRIVACY.md` on GitHub; the house rule is
   `https://asystemofcells.com/<slug>/privacy`.
7. Onboarding says the comic "exists in all nine of your languages"; Arabic has 8 of 39 episodes (177 scenes) and
   Korean 33 (470 scenes) in the shipped pack. The app's own Languages screen marks thin lanes.
8. `docs/RELEASE.md` 6 says the Play icon is "PNG with alpha"; `ASSET_SPECS.md` says no alpha. The shipped
   `ic_launcher-playstore.png` has none.
9. `docs/RELEASE.md` 1.4 (upload the key that signs the GitHub APK) versus `RUNBOOK.md` (let Play manage the signing key).
10. `CHANGELOG.md` and `docs/STATUS.md` refer to `docs/screenshots/`, which is not in the repo. The pack manifest
    versions (`2026.09.16` for comics, lexicon, pronunciations) also differ from `CHANGELOG.md` (`2026.09.02`).
11. `docs/DECISIONS.md` D-11 describes crash-recovery and a feedback library; neither is a dependency.
12. The desktop package `vendor` is `mbaliga`, not A System of Cells. Not a Play issue; flagged for consistency.
13. `ui-prefs.json` is not excluded from cloud backup while `PRIVACY.md` implies the learner data is. It holds only the theme.
