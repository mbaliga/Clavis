# Privacy Policy: Clavis

> **Draft for owner review.** Working copy of the hosted page. It describes version `0.1.0-rc.2`, read from the code on
> 2026-12-22. The Data safety answers in `play-console.md` agree with it; change both together.
>
> Intended hosted URL: **https://asystemofcells.com/clavis/privacy**. The owner must create that page and the
> `clavis@asystemofcells.com` mailbox before submission.

**Last updated: 22 December 2026**

Clavis is a language-learning app for Android (package `com.asoc.clavis`), made by A System of Cells. It
teaches several languages at once from an open-source comic, with spaced-repetition review. This policy says exactly
what the app does with data.

## The short version

Clavis has no account, no advertising, no analytics and no tracking, and A System of Cells receives nothing from the
app. We run no server that the app talks to. Your learning record is one file in the app's private storage on your
phone.

The app uses the network in one situation: when you tap to play a recording, it downloads that one public audio file
from a third party. That request reveals your IP address and which recording you asked for to the host that serves it.
Nothing is fetched at start-up or in the background.

## What we collect

What A System of Cells receives: **nothing.** We operate no servers and receive no data from the app.

Google Play uses "collected" for anything an app sends off your phone, whoever receives it. In that sense one thing is
collected: which recording you tapped, sent to the public website that holds it. It is optional and encrypted in transit.
The next sections say exactly what is sent.

## What stays on your phone

One JSON document, `clavis-state.json`, in the app's private storage. It holds the languages you enabled and whether
each is for speaking or reading, your cards and their review schedule, the review log, the results of your language
checks, your path history, your settings, and the texts you imported. Nothing in it identifies you unless you type
something identifying into an imported or pasted text. A small file, `ui-prefs.json`, holds your light, dark or system
theme choice.

While a Clavis widget is on your home screen, the app also keeps a small summary for it (`widgets/glance.json`): your
languages, counts, the next word due with its comic line, and a few word origins. It never holds your imported texts, is
kept out of every backup, and is deleted when you remove the last widget.

Recordings you have played are kept as files in the app's cache, named by a hash of their address. If the learning
record cannot be read at start-up, the app keeps the unreadable copy in a `corrupt/` folder beside the new one and tells
you. Beyond Android's own storage protection, the app does not encrypt these files.

## What can leave your phone, and only when you act

1. **A recording you tap to play.** Recordings come from Wikimedia Commons (`upload.wikimedia.org`) and Tatoeba
   (`audio.tatoeba.org`). The app fetches that single file over HTTPS, refuses anything that is not HTTPS (including a
   redirect), stops at 25 MB, and keeps only the file. The request carries what any web request carries: your IP address,
   a User-Agent naming Clavis and its version (for example `Clavis/0.1.0-rc.2 (offline-first language app;
   user-initiated download)`), and the file's address, which tells that host which recording you chose. It sends no
   cookies, no account, no device or advertising identifier and none of your learning record. Those hosts have their
   own privacy policies: Wikimedia Foundation (`foundation.wikimedia.org`) and Tatoeba (`tatoeba.org`). Once a recording
   is cached it plays without the network.
2. **Saving your record.** *Save to a file* in Settings writes your whole learning record to a file you name, in a place
   you pick; that place may be a cloud folder if you choose one. *Open a file* reads one back. *Use text instead* copies
   the record to the Android clipboard as text. Other apps you use afterwards may read the clipboard, so paste it
   somewhere you trust.
3. **Send feedback.** *Send feedback* in Settings opens Android's share sheet with a draft you can read and edit: the
   app version, the languages you have enabled, and a count of encounters logged. Clavis sends nothing itself. It
   goes only where you send it.
4. **Links in Evidence and credits.** Tapping a reference opens its web address in your browser. The app does not
   contact that site itself.
5. **Text-to-speech.** To speak a word or line aloud other than from a recording (for example tap-to-speak in
   the comic, or a word with no recording), the app asks your phone's own text-to-speech engine to speak it. That engine is a separate app on your phone (often Google's or the
   manufacturer's). What it does with the text, including whether it uses an online voice, is governed by that engine's
   settings and policy, not by Clavis.
6. **Files you import.** *Your texts* reads a `.txt`, `.srt` or `.lrc` file you pick (at most 2 MB, and at most 5,000
   lines are kept) or text you paste. It stays on the phone and is never uploaded. Delete one with *Delete* under
   *Your texts*.

There is no analytics, crash-reporting or advertising code in the app, and no Google Play services library.

## Android backup

Android's `allowBackup` is on, but the learning record, its temporary file and the `corrupt/` folder are excluded from
Android's cloud backup on Android 12 and later and on Android 8 to 11. On Android 12 and later, phone-to-phone transfer
("Copy your data" when you set up a new phone) still carries the learning record so you keep it on the device you
choose. On Android 8 to 11 Android has no split between the two, so the same exclusion also withholds it from
phone-to-phone transfer. The theme file is not excluded. Cached recordings are excluded by Android by default.

## Deleting your data

*Settings > About > Reset everything* erases the learning record after you confirm. Uninstalling the app removes its
private storage and cache. Because we hold no copy, there is nothing for us to delete. Anything you saved to a file,
copied to the clipboard or shared yourself is yours to remove.

## Permissions

| Permission | Why |
|---|---|
| `INTERNET` | Only to download a recording when you tap it, as described above. |

The app also declares that it may look for text-to-speech engines on your phone (an Android package-visibility
declaration, not a permission). It does not ask for location, contacts, storage, camera, microphone or notifications.
The finished app also holds one private permission of its own (`com.asoc.clavis.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`),
added by an Android library to keep other apps out. It gives access to nothing.

## Content and licences

The comic is Pepper&Carrot by David Revoy and its translators (CC BY 4.0). Word frequencies, word origins, example
sentences and recordings come from wordfreq, Wiktionary, EtymDB, Tatoeba and Wikimedia Commons, under CC0, CC BY or
CC BY-SA licences. All of it is bundled in the app except the recordings, which are downloaded on tap. Every author and
translator is named in the app's Evidence and credits screen. The app's code is licensed under the Apache License 2.0.

## Children

Clavis is not designed for children or classrooms. It has no age gate, no teacher view and no age review of the comic.
A System of Cells collects no personal information from anyone, including children.

## Changes

If this policy changes, the "Last updated" date above changes with it and the revised policy is published at this
same URL. Changes to what the app stores or sends are also recorded in the app's `CHANGELOG.md`.

## Contact

Clavis is made by **A System of Cells**. Questions about this policy or the app: clavis@asystemofcells.com
