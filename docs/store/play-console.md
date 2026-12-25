# Clavis: Play Console answer sheet

> Only the **deltas** from `Personal-Tracker/store/HOUSE_DEFAULTS.md`, in the shape of
> `csapp/docs/store/play-console.md`.
>
> Written 2026-11-29, brought up to date with `0.1.0-rc.2` on 2026-12-22. "Checked in CI" means the *Signed release*
> workflow fails if it stops being true (`packaging/android/check-play-build.sh`). Nothing here has been checked on a phone.

| | |
|---|---|
| applicationId | `com.asoc.clavis` (permanent once published; the debug build adds `.debug`) |
| Version | `0.1.0-rc.2`, versionCode **`10062`** (checked in CI; the scheme is `docs/RELEASE.md` section 5) |
| minSdk / targetSdk / compileSdk | `26` / `36` / `36` (`gradle/libs.versions.toml`) |
| Category | **Education** (not in `HOUSE_DEFAULTS.md` 4.1; chosen here) |
| Publisher | A System of Cells |
| Contact email | `clavis@asystemofcells.com` |
| Website | `https://asystemofcells.com/clavis` |
| Privacy policy | `https://asystemofcells.com/clavis/privacy` (working copy: `privacy-policy.md`) |
| Changelog file | `fastlane/metadata/android/en-US/changelogs/10062.txt` (named by the versionCode) |

**The owner must create the hosted privacy page and the `clavis@asystemofcells.com` mailbox before submission.**
Neither exists as far as this repo shows. Play rejects a policy URL that 404s, redirects to a login or sits behind a
private repo. Confirm the page returns 200 for a logged-out reader and the alias delivers (`RUNBOOK.md` section 1).
The website URL above is a proposal in the same house pattern; confirm it too.

## Where this stands

- No tag, no release, no keystore, nothing submitted. Every on-device item is open (`docs/DEVICE_CHECKS.md`).
- The bundle to upload comes from **Actions > Signed release (Play upload) > Run workflow**. Without the four
  `ANDROID_*` secrets the file is labelled UNSIGNED and Play refuses it.
- The bundle is far below Play's 200 MB limit (checked in CI), so the comic and word packs ship inside it and no asset
  pack is needed.

## Blockers before the first upload

1. **Name.** `docs/STATUS.md` section 4: **Clavis Sinica** is a trademarked Chinese-language learning product. Clear the
   name or change it first. The applicationId is permanent once uploaded and carries the name too.
2. **Upload key and Play App Signing.** No key exists. Two choices, explained in `docs/RELEASE.md` 1.4. The pick there,
   and the house default, is to let Google keep the signing key and use yours as the upload key.
3. **Store assets.** The icon is ready; the feature graphic and screenshots are not (`images/README.md`).
4. **The privacy page and the mailbox** above.

## Owner decisions this sheet does not make

| # | Question | Notes |
|---|---|---|
| O1 | Keep the name Clavis, or rename? | Blocker 1. |
| O2 | applicationId | Resolved 2026-11-29: the owner chose the house pattern, so the id is now `com.asoc.clavis` (was `io.github.mbaliga.clavis`). It is permanent once published. The Kotlin package and `namespace` are unchanged. |
| O3 | Data safety answer for the tap-to-play download (next section). | Filled in below with the cautious answer; change it only with a reason you could give Google. |
| O4 | Public listing, closed test only, or internal. | Google requires a personal account created after 2023-11-13 to run a closed test with 12 testers for 14 days before production access (as recorded in the csapp sheet, fetched 2026-11-04; re-check). Account type is not recorded anywhere I read. |
| O5 | Target audience: confirm **18 and over**. | `docs/STORE-LISTING.md` and `docs/04-personas.md` say not for children or classrooms. The comic is a cartoon fantasy webcomic; an Education app with an 18+ audience is allowed but unusual. |
| O6 | IARC answers for the comic's content. | See Content rating. I did not review the 305 comic pages. |
| O7 | Tablet screenshots. | Play does not require them; `docs/RELEASE.md` 6 asks for 4+. |
| O8 | Whether to ship the 7 optional reading languages in the first build. | They already ship in the packs (reading-only toggles in Languages); the listing mentions them with the thin-coverage caveat. Hindi has 16 scenes and zero example sentences. |

## Data safety

Google's page (help answer 10787469, read 2026-12-21) defines collecting as "transmitting data from your app off a
user's device", whoever receives it. Tapping Play does that, so "No data collected" is not a true answer for this app.
What the code does:

- **Network code.** One path. `ClavisStore.playClip` calls `HttpDownloader.download`
  (`composeApp/src/androidMain/.../platform/HttpDownloader.kt`), only when the user taps *Download*/*Play* on a
  recording. https only, including every redirect; at most 5 redirects; 25 MB cap; 15 s connect and 30 s read
  timeouts; result written to `<cache>/audio/<sha256 of URL>.<ext>`. The URLs in the shipped packs point at
  `upload.wikimedia.org` (Wikimedia Commons) and `audio.tatoeba.org`. Nothing else in `commonMain`, `androidMain` or
  `shared` opens a socket (`grep` for http/URL/UriHandler found only this, the Colophon's browser links, and
  reference data).
- **What that request carries.** The user's IP address, a User-Agent of the form
  `Clavis/0.1.0-rc.2 (offline-first language app; user-initiated download)`, and the URL path, which identifies the
  one recording requested and so the word or sentence the user chose to hear. No cookies, no account, no device or
  advertising identifier, no learner state.
- **Colophon links.** Each reference has a button that calls `LocalUriHandler.openUri`, handing the URL to the
  user's browser on a tap. The app transmits nothing there itself.
- **Android text-to-speech.** `AndroidSpeaker` gives the comic or sentence text to the device's own TTS engine. Which
  engine, and whether it uses a network voice, is outside Clavis and not checkable here. Say so in review notes if
  asked.
- **Clipboard and share sheet.** *Save to a file* writes the learner document where the user points the system file
  picker; *Use text instead* copies it to the clipboard. *Send feedback* opens the share sheet with an editable draft (version, enabled languages,
  encounter count); the app sends nothing itself.
- **SDKs.** `composeApp/build.gradle.kts` and `libs.versions.toml` list no analytics, crash, ads, Firebase or Google
  Play services dependency. `crash-recovery` is described in `docs/DECISIONS.md` D-11 as planned and is not wired.

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **Yes.** |
| Which | **App activity > App interactions**, and nothing else. The request names the recording the user tapped. Not *Approximate location*: the app never uses the IP address, and Google asks for that type when an address is used to infer a place. |
| Collected or shared | **Collected**: yes. **Shared**: no. The transfer goes to Wikimedia Commons or Tatoeba because the user tapped Play on a recording labelled with that source, which Google's page exempts from "sharing" (a specific user-initiated action, where the user reasonably expects it). |
| Encrypted in transit | **Yes.** The downloader refuses any non-https URL and any non-https redirect. |
| Data deletion | There is no account and the developer holds nothing. *Settings > About > Reset everything* erases the learning record, *Your texts > Delete* removes one text, and uninstalling removes the rest, recordings included. Answer that users can delete their data in the app. |
| Processed ephemerally | **No.** What the other site keeps is not ours to claim. |
| Purpose | **App functionality** only. |
| Required or optional | **Optional**: nothing is fetched until the user taps a recording. |

Other App content answers are the house defaults: ads **No**; advertising ID **No** (confirm with
`./gradlew :composeApp:dependencies | grep -i "play-services-ads\|AD_ID"` and the merged release manifest); news,
COVID, government, financial, health **No**.

## Permissions

| Permission | Source | Why |
|---|---|---|
| `INTERNET` | app manifest (comment there: "used by exactly one path") | The tap-to-download recording path above and nothing else. |
| `<queries>` `android.intent.action.TTS_SERVICE` | app manifest | Not a permission. Package visibility on Android 11+ so the app can see the system text-to-speech engines. No `QUERY_ALL_PACKAGES`. |
| `com.asoc.clavis.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | `androidx.core` | The app's own signature permission. It grants nothing to anyone else. |

These two `uses-permission` entries are the whole list, checked in CI on the release APK. No location, contacts, storage,
camera, microphone, notifications, foreground service or advertising ID, so there is no declaration form and no demo
video. Besides the launcher activity the app exports its six widget receivers, which any launcher needs to reach.

Backup: `allowBackup="true"`, with `clavis-state.json`, its temp file and `corrupt/` excluded from cloud backup
(`data_extraction_rules.xml`, API 31+; `backup_rules.xml`, API 26-30) and device-to-device transfer left open on 31+.
`ui-prefs.json` (the theme choice) is not excluded; it only holds settings. The widgets' summary lives under
`noBackupFilesDir`, outside every backup.

## App access

**All functionality is available without special access.** There is no login. First run shows an onboarding flow and
a language picker; no credentials are needed for any screen. The network is needed only to download a recording.
No reviewer credentials, no demo video.

## Target API and platform behaviour

- `targetSdk 36` meets Google's rule (new apps and updates must target API 36 from 2026-08-31, per `CHANGELOG.md` and
  `docs/RELEASE.md` 6; extension to 2026-11-01 has lapsed). Re-check at submit time.
- 16 KB pages: checked in CI on the release APK.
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
(under 4000) and `changelogs/10062.txt` (under 500). No em dashes, and none of the forbidden vocabulary listed in
`docs/STORE-LISTING.md` ("Vocabulary check").

## Listing gate

`HOUSE_DEFAULTS.md` 4.3 rule 4: never claim behaviour that is not device-verified. Every row below is code-complete
and none has been run on a phone. The owner should tick a row before the matching sentence ships, or cut it.

| Listing claim | What to check on a phone (release build) | Ticked |
|---|---|---|
| Comic pages render with balloons lettered in the chosen language, English on tap | Open a session in each of ja, ko, zh, ar (RTL) and one Latin-script language | no |
| Recall asks only for words already shown | Complete two sessions; every gapped word should be one you saw before; a missed one returns after about ten minutes | no |
| Home-screen widgets | Add Word due and Your record; resize both; tap them | no |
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
| Save the record to a file, open it on another device; Reset everything erases | Round-trip on one phone | no |
| Light, dark and system themes | Toggle in Settings | no |
| Coverage figures (39 episodes; Korean about a third; Arabic 8 episodes; Hindi 16 scenes) and the thin-language marker | Compare the Languages screen with the description | no |
| "No account, no ads, no analytics, no crash upload" | Confirm no extra permissions or network on the release build (for example with a packet capture during a session) | no |
| Progress is the share of the comic readable at 95 of 100 words | See the You screen after a session | no |
| Upgrade installs over a previous build without losing state | `docs/RELEASE.md` 9 | no |

## Pre-submit checklist

- [ ] Resolve the name (O1)
- [ ] Create `https://asystemofcells.com/clavis/privacy` (publish `privacy-policy.md`) and the `clavis@` alias; confirm 200 and delivery
- [ ] Generate the upload keystore and set the four `ANDROID_*` secrets; decide the Play App Signing path (Blocker 2)
- [ ] Run *Signed release (Play upload)* and download the signed AAB
- [ ] Run `docs/DEVICE_CHECKS.md` and the Listing gate on a real phone; tick or cut
- [ ] Decide Data safety (O3), IARC answers (O6) and audience (O5) against the live Console forms
- [ ] Make the feature graphic and 2 to 8 phone screenshots (`images/README.md`)
- [ ] Re-check Google's target-API rule and the closed-test requirement at submit time

## Differences from the house pattern, left as they are

1. The desktop packages name `mbaliga` as vendor, not A System of Cells. Not a Play matter.
2. `docs/DECISIONS.md` D-11 describes a crash-recovery module and a feedback library as planned. Neither is in the app.
