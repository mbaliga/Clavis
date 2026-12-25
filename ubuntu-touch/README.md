# Clavis on Ubuntu Touch

Two clicks are built here (docs/DECISIONS.md D-32). Neither has been started on a phone.

| | `native/` | the rest of this directory |
|---|---|---|
| Click name | `clavis.asoc` | `clavis-reference.mbaliga` |
| What it is | **the app itself**: the same Compose Desktop build as Linux arm64, with its own Java runtime | the frozen ten-language web build in a web view, titled "Clavis (reference build)" |
| Architecture | arm64 | all |
| Permissions | `unconfined` (a Java runtime cannot start under the confined template); OpenStore reviews it by hand | `webview` only, no network |
| Learner data | `~/.local/share/Clavis/` | the web view's own storage |

## The app (`native/`)

`stage.sh` unpacks the Linux arm64 app-image next to `clavis-launch.sh`, the manifest, the desktop file and the icon;
Clickable packs it. The launcher finds the X display that Lomiri gives the app through Xwayland, picks a scale from the
screen, and writes a launch log to `~/.cache/clavis/launch.log`. `packaging/linux/check-skiko-arm64.sh` checks that the
graphics library runs on the glibc Ubuntu Touch has. `review-click.py` accepts the one permission this click is known to
need and fails on any other finding. The route is the one the Typewright click uses.

What only a phone can tell: whether the window opens under Xwayland, takes touch, brings up the on-screen keyboard and
survives being sent to the background (docs/DEVICE_CHECKS.md, check 11).

## The reference build

```
qml/Main.qml            Window + Morph.Web WebView on ../www/index.html; refuses non-file navigation
manifest.json.in        click manifest (arch "all", framework ubuntu-sdk-20.04)
clavis.apparmor         policy group `webview` only, no `networking`
clavis.desktop.in       launcher entry
CMakeLists.txt          install layout (Clickable `builder: pure-qml-cmake`); APP_ID / maintainer are OWNER-FILL
clickable.yaml          Clickable 8.x project file
assets/icon.png         the desktop icon (256 px), reused
tools/stage_www.py      packs -> www/index.html (standard library only)
tools/check_click_layout.py   layout + "no networking, no Google Fonts" guard (staged dir or a built .click)
tests/                  unittest suite for the tools; webengine_boot.qml + run_webengine_boot.sh
www/                    generated, git-ignored
```

## The one change to the page

The template's head links three Google Fonts resources (`preconnect` x2 and a stylesheet). `stage_www.py` removes
exactly those three lines and nothing else (`template.html` is untouched), so the click makes **no request of its own**
(binding rule: no phoning home). Consequence: the page falls back to its local font stack; it will not look
identical to the online web build. A test asserts the output equals the packed page minus those lines.

## Build

```
python3 ubuntu-touch/tools/stage_www.py                 # needs only python3 and the committed packs (about 2 s)
pip install clickable-ut==8.10.0 && cd ubuntu-touch && clickable build      # needs Docker
python3 ubuntu-touch/tools/check_click_layout.py --click ubuntu-touch/build/all/app/*.click
```

CI: `.github/workflows/ubuntu-touch.yml` does the same on push/PR (paths-filtered), and on a `ut-v*` tag attaches the
click to a **draft** release. No secrets are involved; OpenStore re-signs on upload.

## Decisions a device will force (docs/DEVICE_CHECKLIST_UT.md)

- Whether `localStorage` persists across restart and Lomiri suspend (the learner state lives only there). Verified
  only on desktop QtWebEngine on `file://`.
- Whether `speechSynthesis` exposes any voice. The page already hides the speak button when no voice exists.
- Citation links (`target=_blank`) are refused: opening them would need the `url_dispatcher` policy group, which is
  not requested. Say so in the listing, or add the group deliberately.
- The page's JSON export is a Blob download. Whether Morph.Web hands it to the user (and where) is unknown; if not,
  add the `content_exchange` group and a handler, or keep the click read-only.
