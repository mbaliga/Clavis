# Privacy

The makers of Clavis receive nothing from the app. There is no account, no server of ours, no sync, no analytics, no crash reporting, no advertising and no third-party SDK that phones home. This page says what the app stores on your device, where, and the situations in which something can leave it — all of them started by you. The one that uses the network is tapping Play on a recording: that request goes to Wikimedia Commons or Tatoeba, not to us.

## What the app stores

One JSON document per profile, `clavis-state.json`, containing your learning state: enabled languages and their productive/receptive setting, cards and their spaced-repetition schedule, the review log, baseline-test results, Paths history, settings, and the texts you imported. Recordings you tap to play (Wikimedia Commons word audio, Tatoeba sentence audio) are cached as plain files under the app's cache directory, named by a hash of their address; If the state document cannot be read at start-up, it is kept (so nothing is silently lost) in a `corrupt/` subdirectory next to the fresh one, as `corrupt/clavis-state.json.corrupt-<timestamp>`, and the app says so. Nothing is encrypted at rest beyond what the operating system provides for per-app storage; nothing in the document identifies you unless you type it in.

On Android, while a Clavis home-screen widget is placed, the app also writes a small summary for it each time you leave the app — `widgets/glance.json` under the app's no-backup directory (`Context.noBackupFilesDir`): your active languages with their due times, words held and readable share, your last session's numbers, the next due word's lemma and comic line, and a few words with their recorded origins. The widgets show language names, counts, one comic line with the word gapped and an etymology; never your imported texts. With no widget placed the file is not written, and removing the last widget deletes it. It stays on the device, is excluded from every backup and device transfer, and is replaced each time; it is never read back into your learner state (docs/widgets.md).

## Where it lives

| Platform | Learner state | Cache (tapped recordings) |
|---|---|---|
| Android | the app's private storage (`Context.filesDir`, i.e. `/data/data/com.asoc.clavis/files/`), readable only by Clavis | the app's private cache (`Context.cacheDir`) |
| Linux | `$XDG_DATA_HOME/Clavis/` (default `~/.local/share/Clavis/`) | `$XDG_CACHE_HOME/Clavis/` (default `~/.cache/Clavis/`) |
| Linux (Flatpak, expected) | `~/.var/app/io.github.mbaliga.Clavis/data/Clavis/` (the sandbox's `XDG_DATA_HOME`) | `~/.var/app/io.github.mbaliga.Clavis/cache/Clavis/` |
| macOS | `~/Library/Application Support/Clavis/` | `~/Library/Caches/Clavis/` |
| Windows | `%APPDATA%\Clavis\` | `%LOCALAPPDATA%\Clavis\cache\` |
| iPhone, iPad | the app's private storage (`Library/Application Support/Clavis/`), excluded from iCloud backup | the app's private cache (`Library/Caches/Clavis/`) |
| Ubuntu Touch, the app (`clavis.asoc`) | the Linux folders above, under your user | the Linux folders above |
| Ubuntu Touch, the reference build | the WebView's `localStorage` in the app's own profile; clearing app data erases it and the in-page export is the only copy | none |

The Flatpak build (CI-built, unreleased) holds exactly these sandbox permissions: X11 and IPC and DRI (a window), PulseAudio (recording playback) and network. **Flatpak cannot grant network on demand**, so the permission is always on; the app still makes no request until you tap Play or Download, and `flatpak run --unshare=network` turns it off. No filesystem or session-bus access is requested.

These are the directories the desktop shell resolves (`DesktopAppDirs`; the directory name is `Clavis` with a capital C on every platform, which matters on case-sensitive file systems).

## What can leave the device, and only when you act

1. **A recording you tap to play.** When you tap *Play* or *Download* on a recording, the app fetches that one public file over HTTPS from Wikimedia Commons (`upload.wikimedia.org`) or Tatoeba (`audio.tatoeba.org`) and keeps it under the cache directory above. That host sees what any website sees: your IP address, a user agent naming Clavis and its version, and which recording you asked for. It gets no account, no identifier and nothing from your learning record. Clavis keeps only the downloaded file, refuses anything that is not HTTPS, and stops at 25 MB. The Android build declares the `INTERNET` permission for this one thing; nothing is fetched at start-up or in the background.
2. **Saving your record.** *Settings → Your data → Save to a file* writes the whole record to a file you name, in a place you pick. *Use text instead* puts it on the clipboard, which other apps may read. Where it goes afterwards is up to you.
3. **Feedback.** *Settings → About → Send feedback* opens your system's share sheet with a draft you can read and edit: the app version, your languages and a count of encounters. Clavis sends nothing itself. A computer has no share sheet, so the draft is copied for you to paste.
4. **Links and voices.** Tapping a reference opens it in your browser. Text spoken aloud without a recording is handed to your device's own speech engine, whose settings decide whether it works offline.

## Android backup

Android's `allowBackup` stays on, but the learner-state document (`clavis-state.json`, its atomic-write temp file, and the `corrupt/` subdirectory holding a timestamped copy if a document is ever unreadable) is excluded from Android's cloud backup on Android 12 and later (`android:dataExtractionRules`). This exclusion applies to cloud backup only: device-to-device transfer (Android's "Copy your data" migration when you set up a new phone) still carries your learner state across, consistent with keeping your data on the device you chose (docs/DECISIONS.md D-13). On Android 8.0–11 (API 26–30), the OS has no split between cloud backup and device-to-device transfer, so the same exclusion there also withholds the state document from D2D transfer — a platform limitation on those older versions, not a Clavis choice. Recording clips you tap to play are cached under the app's cache directory, which Android excludes from Auto Backup by default on every version.

## Deleting your data

Uninstalling the Android app removes its private storage. On desktop, delete the directory listed above, or use Settings → Reset everything inside the app (it asks `Erase all local progress?` first). Save it to a file first if you want to keep a copy.

## Children

Clavis is not designed for children or classrooms: there is no age gate, no safeguarding model and no age-appropriate review of the comic corpus (docs/04-personas.md, “Who this is not for”).

## Store declarations

Google Play counts anything an app sends off the device as "collected", whoever receives it. So the data-safety form declares one type, *App interactions* (which recording you tapped), as collected, optional, encrypted in transit and not shared. Every answer is in [docs/store/play-console.md](docs/store/play-console.md); the policy text for the store page is [docs/store/privacy-policy.md](docs/store/privacy-policy.md).

## Changes

Changes to what the app stores or transmits are recorded in [CHANGELOG.md](CHANGELOG.md) under the release that made them. Questions and reports: [SECURITY.md](SECURITY.md).
