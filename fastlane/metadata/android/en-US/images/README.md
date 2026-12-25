# images/

Only `icon.png` so far.

`icon.png` is a copy of `composeApp/src/androidMain/ic_launcher-playstore.png`: 512x512, 8-bit RGB PNG, no alpha
(checked with `file`). It is the Clavis key on the pale multicolour wash that the app's launcher icon uses. If the
launcher artwork changes, copy it again.

Still needed (nothing below exists in the repo, and none of it can be made without a phone or the owner):

- `featureGraphic.png`: 1024x500, no alpha. Keep text out of the outer 10%. No em dashes in any baked-in text.
- `phoneScreenshots/`: 2 to 8 images, 16:9 or 9:16, 320 to 3840 px per side, PNG or JPEG, no alpha. 1080x1920 is the
  safe size. Suggested frames, each taken from a real phone running a release build: a Learn pool with the lane row, a
  cloze balloon with the whole-page view, the Cosmos field, a word card with its origin line, Paths, and the Languages
  screen with its thin-language marker.
- Optional: 7-inch and 10-inch tablet screenshots. Play does not require them. `docs/RELEASE.md` section 6 asks for 4+
  tablet screenshots; that is the repo's own preference, not a Play rule (see `docs/store/play-console.md`).

Do not use `docs/screenshots/`: `CHANGELOG.md` and `docs/STATUS.md` mention it, but it is not in the repo, and
`composeApp/src/desktopTest/.../ScreenshotTest.kt` renders desktop-window frames, not phone captures.

The comic pages are Pepper&Carrot by David Revoy and its translators, CC BY 4.0. A screenshot that shows a page
needs credit in the listing text (the full description already names the author and licence). Do not show a real
person's data; the app holds none of anyone else's, but your own learning record is still yours to choose to show.
