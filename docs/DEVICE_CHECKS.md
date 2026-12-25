# Checks on real devices

Twelve checks nobody could do from here: no build of Clavis has been run on a phone, a tablet, or a computer anyone
owns. Do 1 to 8 on an Android phone first. If a check fails, note its number, the device and what you saw.

**Where the files are.** On the pull request, open *Checks*, pick the workflow, and take the file from *Artifacts* at
the bottom of the run's summary page. The phone build is in *Signed release (Play upload)*. An UNSIGNED Android file
does not install; add the signing secrets first (`RELEASE.md` 1.1), then run the workflow by hand.

| # | Do this | What should happen |
|---|---|---|
| 1 | Turn on aeroplane mode, install the app, open it, and go through the first run. | Each page says what the app is and what to do next. You choose languages and land on Learn, with a card that says what the first session is. No account, no spinner that stays, no error. |
| 2 | Start a session and finish it. Look at every gapped line. | You are only asked for words you have already been shown, in the form you were shown. The answer is always given afterwards, and the comic page fills its box. |
| 3 | From Learn open Story, turn three pages, open Settings, then use the back gesture twice, slowly. | The gesture previews the screen behind. You return to Story on the page you left, then to Learn. |
| 4 | Look at the top and bottom edges of Learn, a session and Cosmos, in light and dark. | Nothing sits under the clock, the camera cut-out or the gesture bar. The clock and battery icons can be read in both themes. |
| 5 | Set the phone's font size to its largest and open Learn, a session and Settings. Then try Arabic: turn it on in Languages and open a session. | Text wraps and nothing is cut off or overlaps. Arabic reads right to left with its marks whole. |
| 6 | Go online. In Sentences, tap Play on one recording. Go offline, tap it again, then tap a different one. | The first plays after a moment. The same one plays again offline. The new one says it could not be fetched, and the app carries on. |
| 7 | In Settings, *Save to a file* and pick Downloads. Then *Reset everything*, go through the first run again, and *Open a file*. | The file appears where you put it. After opening it, your languages and record are back. |
| 8 | Hold a finger on the home screen, add *Word due* and *Your record*, make one small and one large, then tap *Recall it*. | Both show real words and numbers at each size, in light and dark. The tap opens a session that starts with that word. |
| 9 | iPhone or iPad (needs the Apple Developer Program, or a Mac with Xcode): install, do a session, close the app fully, open it again. On an iPad, put it side by side with another app. | It opens in a few seconds, your progress is there, Japanese, Korean, Chinese and Arabic show letters and not boxes, and the layout follows the window. |
| 10 | Linux: install the `.deb`, start Clavis from the menu, do a session with the keyboard and the mouse, close it, start it again. | It opens at a size that fits the screen, looks sharp, and your progress is there. |
| 11 | Ubuntu Touch: install `clavis.asoc`, open it, tap through the first run, rotate the phone, type in the search box in Cosmos. | It opens within about 20 seconds, touch works, and the on-screen keyboard appears. If it does not open, send `~/.cache/clavis/launch.log`. |
| 12 | Mac (Apple silicon), then Windows: open the `.dmg` or `.msi`, get past the unsigned-app warning (`RELEASE.md` 7 has the steps), do a session. | It opens at a readable size, text and comic are sharp, and your progress is there the next time. |

Longer lists for a full pass on one platform: `DEVICE_CHECKLIST_IOS.md`, `DEVICE_CHECKLIST_LINUX.md`,
`DEVICE_CHECKLIST_UT.md` and the end of `widgets.md`.
