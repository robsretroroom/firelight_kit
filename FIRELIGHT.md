# Firelight

Firelight is the design of seven apps: Hearth, Cauldron, Ember, Wildfire, Skewer, Woodpile and Roost. This file and the kit live in one
repository, `firelight_kit`, and are changed only there. Each app links to one version of it, so an app takes a new kit
and guide when it is ready for them (see `README.md`). `CHANGES.md` says what is new in each kit and what an app has to do
itself; read it before taking a new one.

The mockups and notes are on the design canvas "Kindling UI rework", page "Firelight — all four apps" (its old name; it shows Hearth, Cauldron, Ember and Wildfire):
https://claude.ai/artifact/6NdwN6kpczfkJKexAX8eSW (opens for its owner). When this file and the canvas disagree,
this file wins. Skewer came later and has a canvas of its own, "Skewer in Firelight", and so has Roost: "Roost for the guide chat". For Roost the
section "Roost, the lockscreen" counts.

## The idea

Warmth, fire and home, **invoked, not shown**. Nothing on screen pretends to be a real fire: no flames drawn as
decoration, no sparks, no smoke, no flicker. The feeling comes from warm colours, a soft warm light from below,
smoked glass, a cream glow on the focused item, lit and unlit embers for on and off, and a serif for titles.

- Nothing moves on its own in the background. Animation only answers something the player does or marks a moment:
  focus, page changes, splash, setup, tours, the handover from Hearth to Cauldron or Skewer.
- **The same movement in every app** (from kit delta on; picture: `mockups/39-same-animations.html`, "Chosen"). The kit draws it; no app has its own for these:
  - *A page* fades in and comes 24 from the right. Going back, it comes 24 from the left. 180 ms. The hint bar
    and the background stay where they are.
  - *The Start menu and the menu on X* grow out of the button in the bar that opened them, and shrink back into it:
    180 ms, closing 130. Where that button isn't on the screen, they grow out of what was pressed: the round
    button, or the game or file that was held with a finger.
  - *A window* fades in and grows from 97 %: 140 ms, closing 100.
  - *A message* fades in and rises 12: 180 ms, and fades out in 180.
  - *One menu or window after another* ("View" from the Start menu): the page stays dimmed, only the new one moves.
  - *Tabs* only slide their highlight. What the tab holds is there at once.
- **Nobody waits for a movement.** The focus is in its new place at once, and every button counts from the first
  moment. Pressed again in the middle, it turns around from where it is. Starting a game and unlocking wait for none.
  What closes is gone at once, with its focus and its buttons; only a picture of it still goes. A page simply begins its own way.
- **Cauldron's pause menu** fills the screen over the game, so it only fades in, in 140 ms, without growing. Closing it goes straight back to the game.
- **These keep their own movement:** splashes, setup, tours, the handover, the quick menu, Ember's keyboard while you
  type, and the card in Roost that glides to the start. Ember's settings move like every other app.
- With animations off, or with Android's "Remove animations", all of this changes at once.
- Firelight changes the look. Elements stay where each app has them, except where this guide gives one place or one way for
  all apps; then the guide counts.
- The seven apps look like one family: same header, same hint bar, same focus, same settings layout, same setup.

## The Firelight kit

37 drawing files, `FireController.kt`, `FireIconPack.kt`, `FireLicenceText.kt`, `FireSounds.kt` and `HearthFolder.kt` in `ui/firelight` (Ember, Wildfire, Skewer, Woodpile and Roost: `firelight` beside their UI code), the same in every app apart
from the package line. Use them; do not rebuild their parts by hand. They only draw: none of them is focusable or
decides where focus goes. Each app passes `focused` and puts its own focus handling in the modifiers, as today.

| File | What it holds |
|---|---|
| `FireSpec.kt` | Every measurement: focus (GROW 4, RING 1, GLOW 8, INNER_RING 2, REACH 12), GAP 24, EDGE 12, header and hint bar 56, corner radii, focus time. |
| `FirePalette.kt` | `FirePal`, every colour of Dark, Light and AMOLED; `firePal(mode, accent)`; `fireModeOf(name, isDark)` for Hearth's theme names. `fireAccent(mode, accent)` makes an app's own accent darker on Light, once, before `firePal`; `pal.accentText` is the accent for small text. |
| `FireFocus.kt` | `Modifier.fireFocus(...)`: the one focus look of every app, `Grow` or `Dense`; `fireFocusFill` and `fireInk` fade the fill and the text with it; `fireLongName` scrolls a cut-off name by. |
| `FireSurfaces.kt` | `fireGlass`, `fireSolid`, `FireBackdrop` (background, artwork, warm light), `FireEmberDot`, `fireBlur` (the blur of every background), `FireVeil` with `FirePictureSpec` (the veil over a picture of one's own). |
| `FireHints.kt` | `FireHintRow`: hints that are measured, never guessed: the gaps close first, then hints go by priority. `fireInOrder` puts them in the order of every bar. |
| `FireMarks.kt` | `FireMark`: the seven logos in one colour, with the flame size for setup. `markAsIcon(ink)` gives the palette for a logo in place of an icon (a "Hearth" card or row), `markOnFocus()` for any other logo on the cream of focus. |
| `FireType.kt` | Text sizes, `fireGameTitle`, `fireTitle`/`fireText`/`fireCaps`, `LocalFireSerif`, `FireFontScale` (caps Android's font size at 1.3; only Ember and Skewer follow it for now, see "Text size"). |
| `FireIcons.kt` | `FireIcons` (one shared set: Hearth's icons plus those of the quick menus, games, the browser, files and the player) and `FireIcon`. |
| `FireButtons.kt` | `FireButton` (Glass, Solid, Quiet, Accent for a dialog's main action, Primary for a page's main action, both in the accent), `FireIconButton`, `FireRow`; `FireWideRow` with `FireWideButton`: the large row at the bottom, in the setup and for the actions of a page. |
| `FireKeys.kt` | Hearth's key rows and sizes, those of a low screen, `FireKey`. |
| `FireDialog.kt` | `FireScrim`, `FireDialogCard` (without buttons for a window where choosing closes it; `top` in place of the title where a window has more there). |
| `FireShare.kt` | `FireShareCard`, the window of "Share" and "Open with", with `FireShareApp`, `FireShareWords` and `rememberFireShareColumns`. The app finds the apps, the kit draws them. `FireShareIcon` with `FireShareSign`: the kit's own printer and robot. `FirePrint`: "Print" only once. |
| `FireMotion.kt` | How pages, menus, windows and messages come and go: `FirePages` around the page that shows, `FireOverlays` around everything that opens over it, `FireMessages` where the messages are. `fireComes` for a menu or window an app draws itself, `fireFadesIn` for what fills the screen over a game, `FireMotionSpec` with every time. |
| `FireScrollBar.kt` | `FireScrollBar` with `FireScrollBarState`: the scroll bar over a web page (only Wildfire). |
| `FireIconPack.kt` | Not a drawing part: reads an icon pack, for Hearth's list of apps and for "Share" and "Open with"; `fireShareIconOf` says which icon an entry gets there. |
| `FireSlider.kt` | `FireSliderDialog`, the window for a value, `fireSliderHints`, `fireSliderStep`, `fireSliderWord`, and `FireSliderBar` alone. |
| `FireStill.kt` | `fireFloat`: the surface of menus, of the windows that open from them and of quick menus, solid or blurred glass with "See-through menus". `FireStillKeep`, once where the app draws its menus and windows, for as long as any of them is open: all that follow each other show the page, never the window before. `LocalFireSeeThrough`, `LocalFireContent`, `FireStill.test` for tests. |
| `FireView.kt` | `FireView` (the views of a library with their words and icons) and `FireViewWindow`, the window "View". |
| `FireStates.kt` | `FireLoadingLine` (`byClock = true` where two apps show it one after the other, so its light doesn't jump), `FireDownloading` with `FireDownload` and `fireDownloadPercent` (a download that runs), `FireMessage`, `FireKeyMessage`, `FireStateScreen` (empty and error), `FireDimIcon`, `FireDimMark`, `FireCoal`, `FireWorkEmber` with `FireWork` and `rememberFireWork` (the ember that works). |
| `FireMenus.kt` | `FireMenuPanel` (Start menu), `FirePopupMenu` (the menu on X), `FireMenuScrim` behind both, `FireMenuSpec.LOW` (the line on which both stand), `FireMenuRows` (the rows of both, ending within a row where more follow). `firePopupPlace` says where the small menu stands. |
| `FireWorkSign.kt` | The small sign for running work: `FireWorkNow` in `LocalFireWork`, around all screens. `FireCameraStrip` and `FireBottomBar` show it with `work`, `FireWorkPill` where there is no bar, `FireWorkSign` alone for a bar or strip of the app's own. |
| `FireTheme.kt` | `FireTheme` (the four themes with their words), `FireThemePanel` (their preview beside the settings) and `FireSettingWords` (the second lines of the settings that several apps have). |
| `FireSetup.kt` | `FireSetupFrame`, `FireSetupBar` and `FireSetupUpright` (its buttons, and the frame held upright, for a step an app draws itself), `FireOptionCard`, `FireSetupRows` (rows in one box), `FireHearthWords`, `fireSetupFlame`. |
| `FireSplash.kt` | `FireSplashSpec` (Hearth's timing and sizes) and `FireSplashFrame`; each app's logo animation goes inside. |
| `FireTour.kt` | `FireTourVeil` (dimmed layer with a hole 12 larger than the item; `hole = FireTourSpec.HOLE_ROW`, 2, for a row of a list) and `FireTourCard`. |
| `FireBar.kt` | `FireBarButton` (the app's own button, with ember and percent while something runs), `FireTouchBar` (the row on a phone without a controller), `FireBottomBar` (the own button at the left, hints at the right; on the warm band or, with `band = false`, straight on the background; `item` draws each hint the app's own way, for example with its tour target and a tappable word, while the bar still places and drops them), `LocalFireBand`, `fireBarFade`, `fireSideFade`, `FireHints`, `FireHintItem`, `FireHintKey`. |
| `FireHeader.kt` | `FireCameraStrip` and `FireCamera` (the strip beside the camera on a screen held upright), `fireCameraSides`, `Modifier.fireClearOfCamera` and `FIRE_CAMERA_GAP` (sideways), `FireHeader`, `FireBrand` (logo and serif title), `FireStatus` (clock and battery), `FireTabs`, `FireScrollTabs` and `FireScrollTabLabel` (the scrolling tab row of Hearth and Cauldron). |
| `FireTiles.kt` | `FireTile`, `FireContinueTile`, `FireIconTile` (an icon or picture over a bar with the name) with `fireLightOutline`, `FirePictureTile` (a picture to choose, with the check mark), `FireCover`, `FireMissingCover`. |
| `FireCards.kt` | `FireCard`, `FireSettingsHome` (the first page of Settings), `FireSettingsBottomRow`. A card about another app ("Hearth") shows that app's own logo: `FireCardSpec(mark = FireApp.Hearth)`, never a line icon made to look like it. |
| `FireQuick.kt` | `FireQuickPanel`, its movement (`FireQuickSlide`, `FireQuickMotion`, `fireQuickPlace`, `fireQuickPull`, `FireQuickGrip`), `FireQuickTabs`, `FireSliderCard`, `FireToggleTile`, `FireQuickRow`, `FireSwitch`, `FireStepper`, `FireBarTrack`. |
| `FireField.kt` | `FireField` (search, address, find), `FireLinesField` (a text of several lines), `FireTypeField` (for Android's keyboard), `FireKeyGrid`, `FireSearchScreen` with `fireSearchHints`, `fireSearchOrder`, `fireSearchKey`, `fireSearchLow`, `fireSearchRows`, `fireSearchKeyHeight` and `FireSearchEmpty`. |
| `FireGamePage.kt` | `FireGamePage`, held upright `FireGameUpright`, `FireGameWords` under the covers of Showcase held upright, `FireBanner` for the picture held sideways with `onArt`, `FireArtLabel` and `fireHalos` for the words on it, `FireLogoBox` with `FireLogoSpec`, `FireBigCover`, `FireFact`. |
| `FireStarting.kt` | `FireStarting`: the Starting screen of the handover. For a start from Roost see `FireRoost.kt`. |
| `FireRoost.kt` | Roost's logo (`FireRooster`, `FireRoosterMark`) and the parts of its lockscreen: `FireHoldHint` with `FireHoldSpec` (a hint that is held), `FireClock`, `FireHoldLight`, `FirePressEmbers`, `FireGameCard`. `FireStartingCard`, the Starting screen of a game started from Roost, is Cauldron's and Skewer's too. |
| `FireSounds.kt` | Not a drawing part: the sounds of every app, `FireSound`, `FireSounds.play`, the splash sounds. See "Sounds". |
| `HearthFolder.kt` | Not a drawing part: the names of the one Hearth folder and the format of `suite.json`. See "The Hearth folder". |
| `FireLicenceText.kt` | `fireLicenceText`: joins the lines of a licence's paragraphs, so it fills any width. `FireLicences` does it by itself. |
| `FireSettings.kt` | `FireSettingsPage` (the pages behind the cards), `fireListFade` and `fireAirScroll` (the soft edge of a list, and the room the row with the focus keeps from it), `FireSettingRow`, `FireSettingGroup`, `FireSettingValue`, `FireSwatches`, `FireSettingBar`, `FireAboutPanel`, `fireSettingsTabs`; `FireLicences` and `FireLicencePage`. |
| `FireAbout.kt` | `FireAboutDialog`, the window behind "About Hearth", and `FireAboutWords`, the words of the group About. |
| `FireUpdate.kt` | The app's own update (every app but Ember): `FireUpdate` with its words, `FireUpdateRow` in every state, `FireUpdateDialog`, `FireChangesDialog` ("What changed"), `fireUpdateNotes` (the first three points of a release's text, and a warning before them). |
| `FireController.kt` | Not a drawing part: `FireController` notices a controller, `FireControllerMode` is the setting, `fireShowsHints` says whether the hints show. See "When hints show". |
| `FireSkewer.kt` | Parts made of Skewer's logo, used by Skewer alone: `FireSkewerProgress` (the logo as the progress of a build, one piece for each step), `FireSkewerPiece` (one piece as the sign of a step in a list), `fireSkewerRail` with `FireSkewerRailSpec` (the skewer standing beside a list), `fireSkewerMark` (the logo drawn into a canvas of one's own). |

### Each app's own kit

Beside the shared kit each app has a folder of its own parts and whole screens, not shared and not checked against
Hearth: `firelight/hearth`, `firelight/cauldron`, `firelight/ember`, `firelight/wildfire` (Skewer's stand in its `ui` folder). Each holds the app's
Fraunces (`HearthFraunces`, `HearthFireType` and so on: wrap the app's root in it), its three settings cards, its
setup steps and its own screens.

**Only in the picture tests so far:** `FireGamePage`, `FireBigCover`, `FireSliderCard`, `FireSwatches`, `FireMediaCard` and `FireQuickTabs`. No app shows them on a real
screen; the apps build those places from the smaller parts.

## From the canvas to the code

Each app of the first four also has a bridge from its own
drawing parts to the kit (`…Bridge.kt` in its Firelight folder).

Every board of the canvas page "Firelight — all four apps" has a layout that draws it. To build a screen, call its
layout with the app's data, say which item is focused, and pass the app's existing focus handling (focusRequester,
onFocusChanged, focusable, key handling) through the layout's modifier parameters (`itemModifier`, `rowModifier`,
`tabModifier`, `cardModifier`, `keyModifier`, `modifierOf`). Keep where focus goes exactly as it is. Put the layout
on a `FireBackdrop` with the app's blurred artwork. Every app's build draws all its layouts with the canvas's sample
data (`FirelightShotsTest`): compare a changed layout with its board before it ships.

| Board | Layout |
|---|---|
| Hearth — Home (Dark, Light, AMOLED) | `FireHearthHome` (hearth) |
| Hearth — Games | `FireHearthGames` (hearth) |
| Hearth — Quick menu | `FireHearthQuick` (hearth) with `FireSliderCard`, `FireToggleTile`, `FireQuickRow` |
| Cauldron — Library | `FireCauldronLibrary` (cauldron) |
| Cauldron — Pause menu (wide and tall logo) | `FireCauldronPause` (cauldron) |
| Cauldron — Game page (wide, tall, without the cover) | `FireGamePage` with `FireLogoBox`, `FireBigCover` (or `cover = null`) |
| Ember — Letters, Edit tools | `FireEmberKeyboard` with `EmberLetters`, `EmberEditTools` (ember) |
| Wildfire — Browsing | `FireWildfireHeader`, `FireWildfireSheet`, `FireBottomBar` (wildfire) |
| Wildfire — Tabs | `TabsFrame` with `Segment`, `NewTabCard` and `TabCard` (Wildfire's own) |
| Wildfire — Quick menu | `QuickPanel` with `fireWildfirePanel` (Wildfire's own), its rows on `FireQuickRow` and `FireStepper` |
| Setup | `FireSetupFrame` with `FireOptionCard` and the app's `…SetupSteps` |
| Splash | `FireSplashFrame` with the app's logo animation (`HearthSplashLogo`) |
| Tour | `FireTourVeil` and `FireTourCard` |
| Handover (Hearth, Cauldron, Skewer) | `FireStarting` (Cauldron passes `progress` and `mark`; Skewer opens on Hearth's picture and goes on from there) |
| Handover from Roost (Roost, Cauldron, Skewer) | `FireStartingCard` |
| Roost — Lockscreen | `FireClock`, `FireGameCard`, `FireHoldHint` in a `FireBottomBar`, `FireHoldLight` behind them |
| Settings (every app) | `FireSettingsHome` with the app's `…SettingsCards` |
| App icons | not code: each app's launcher icon |
| Dialog, Picker, Permission | `FireScrim` and `FireDialogCard` (pickers: `FireRow` with `ember`) |
| Update | `FireUpdateRow`; `FireScrim` and `FireUpdateDialog` |
| Search | `FireSearchScreen` with `FireKeyGrid` |
| Start menu | `FireMenuPanel` with `FireRow`, over `FireMenuScrim` |
| Loading line and a message | `FireLoadingLine`, `FireMessage` |
| Empty and error screens | `FireStateScreen` with `FireDimIcon` or `FireDimMark` |
| Long-press menu | `FirePopupMenu` with `FireRow` |
| Find bar | `FindBarView` (Wildfire's own) with `FireField` |
| Touch controls | `FireTouchControl` (cauldron) |
| Settings pages (Look and sound, Controls, System, and each app's own) | `FireSettingsPage` with `FireSettingGroup` and `FireSettingRow` (values: `FireSettingValue`, `FireSwitch`, `FireSwatches`, `FireSettingBar`), `FireAboutPanel` |
| Licences | `FireLicences`, on a narrow screen with `FireLicencePage` |
| About (the window under System) | `FireAboutDialog` |
| Ember — numbers and symbols, more symbols, accents | `FireEmberKeyboard` with `EmberNumbers`, `EmberSymbols`; `FireEmberAccents` with `EmberAccentsOf` (ember) |
| Hearth — Showcase view | `FireHearthShowcase` (hearth) |
| Wildfire — Downloads | `DownloadsView` in `ListWindow` (Wildfire's own), with `FireWildfireRow` and its `download` |
| Crash screen | `FireStateScreen` with `FireDimMark`: a first button named by what it does, and Copy details; nothing is sent by itself |
| Splash — Cauldron, Wildfire | `FireSplashFrame` with the app's own logo animation |
| Hearth home — 4:3 handheld, phone upright | `FireHearthHome` with `columns` 4 (3 below 700 units wide) or 2, `side` 16, `tileHeight` 130 or 120; `FireHeader` and `FireBottomBar` take `side` too |
| Hearth — Apps | `FireHearthApps` (hearth): tiles seven to a row, an icon over the name |
| Hearth — Running apps | `FireHearthSwitcher` with `HearthRunning` (hearth) |
| Hearth — quick menu tabs (Quick settings, Running apps, Activity, Notifications) | `FireHearthQuick` with `HearthQamApps`, `HearthQamActivity`, `HearthQamNotifications` (hearth); parts `FireInfoCard`, `FireMediaCard`, `FireNoticeRow`, `FireQuickRow` (`sub`, `leading`, `trailing`) |
| Cauldron — in-game Controls, Core options | `FireCauldronMenuPage` (cauldron) with `FireSettingGroup`, `FireSettingRow`; solid over the still game, `FireAboutPanel(solid = true)` |
| Wildfire — New tab | `StartPageView` (Wildfire's own) |
| Wildfire — Bookmarks, History | `BookmarksView` and `HistoryView` in `ListWindow` (Wildfire's own, on `FireDialogCard`) with `FireWildfireRow` |
| Wildfire — address suggestions | `FireWildfireSuggestions` with `WildfireSuggestion`, under `FireWildfireHeader(editing = true)` (wildfire) |
| Wildfire — Private tab | `FireWildfireHeader(isPrivate = true)`; the bar is the same as in a normal tab. "Private: nothing is kept when you close it" stands on the start page of a new private tab |
| Setup, Tour, Splash of Cauldron, Ember, Wildfire | the same parts as Hearth's (`FireSetupFrame`, `FireTourVeil`/`FireTourCard`, `FireSplashFrame`) with each app's own steps, texts and logo |
| Light and AMOLED of every board | the same layout with `firePal(FireMode.Light)` or `firePal(FireMode.Amoled)`; nothing else changes |

**Active tab.** The active tab is cream only while focus is on the tabs (`FireTabs(focused = true)`). When focus is
on the content below, it is a quiet grey pill (`focused = false`). The same goes for Wildfire's Normal/Private, and for
a list whose chosen row shows its content beside it: with the focus elsewhere that row is the quiet pill
(`FireSettingRow(shown = true)`; `FireLicences` does it itself while its back button has the focus). Two things
never look focused at once.

**More tabs than fit.** A tab bar in the header has a widest size held sideways (Hearth: 384, five entries) and never
pushes the other buttons away. The rest scrolls inside it: by finger, with L1/R1 and with the D-pad. The names fade out
over 34 at each end that continues (`fireSideFade`), and not at an end that is the last one. The open tab and the one with the focus always
stand clear of the fade.

**The system tabs of Hearth and Cauldron** are one part of the kit, `FireScrollTabs`, taken from Hearth's platform
tabs: Favorites, Recent, a thin line, then each system, in a glass pill at most 384 wide held sideways
(`FireScrollTabsSpec`). There is no "All" tab: systems have covers of different shapes. A system tab shows its count
(SNES 14) in the quieter colour; Favorites and Recent show none. The quiet L1 and R1 badges at its ends can be tapped
and never take the controller's focus. The row only draws and scrolls; which tab has the focus, where the D-pad goes,
taps, sounds and holding a tab stay each app's own: the app draws each tab through `item`, its own focus box around
`FireScrollTabLabel`. Holding a system tab opens that system's own settings page in both apps, at once, as "Platform settings" in the
Start menu does. Keeping the tab with the focus clear of the fade is
the app's too (Hearth does it with `LocalBringIntoViewSpec`, which Cauldron's Compose version doesn't have yet).

## Picture comparison

Every build of `firelight-kit` compares each picture of `FirelightShotsTest` with its saved reference in
`docs/firelight-pictures/` (step "Compare the Firelight pictures"). It lists every picture that changed, is new or is
gone, in the log (`FIRECHANGE` lines) and in the run's summary. For each changed picture it prints a `FIREDIFF` line:
the new picture dimmed, with the pixels that moved in red. It names every changed picture, also a small change, with its number
of pixels.

- After changing a screen, only that screen's pictures should change. Any other changed picture means a shared part
  (a bridge, the app's own `FocusBox`, a kit file) moved something else along: find out why before going on.
- When a change is meant and its picture matches its board, make it the new reference in the same commit:
  `python3 tools/firelight-pictures.py decode <log> <folder> <app>` gets the pictures out of a build log (the app's
  name goes back where GitHub hides it as `***`), then `python3 tools/firelight-pictures.py update <folder>
  docs/firelight-pictures`. Copy only the pictures that were meant to change.
- New pictures (a screen drawn for the first time) are added the same way.

## Testing without waiting

No test and no picture is ever dropped to save time (Paul, 2 January 2027).

- **After a run that failed,** first find everything that is wrong, in the whole log and in the code around it, and put it all right in one go. Then run only the classes that failed (`[only <class>]` in the
  message of the commit). The full run comes once, at the end, when those have passed.
- **The same code is tested once.** When its full check has passed, the release only builds, signs and publishes. Only `docs/` may have changed since. `tools/already-tested.sh` of the kit's repo says so;
  when it isn't sure, the full check runs.
- **A run that takes more than 15 minutes** is split over several machines that work at the same time.
- **The tools come from the kit's repo:** `tools/firelight-pictures.py` (it compares hundreds of pictures in seconds, and with `--show` only the new and changed ones stand in the log) and the helpers in `testing/`:
  `QuickClock.kt` and `FreshFrames.kt`, which belong into every test class that opens screens, and `NoPixelCopy.java` for the real still of the see-through menus. Each app has a copy and changes nothing in it.
  An app where a run is no quicker with `FreshFrames.kt` leaves it out.
- **A trouble with a test that another app could have too** is solved once, here. The app writes in its report what it was and how it went away. What is solved stands in `testing/NOTES.md`: look there first.

## A new or changed screen

- **A picture for every screen.** When a screen is new, add it to `FirelightShotsTest` in the
  same commit, drawn by the app's own code with sample data (as Ember's keyboard is: `realKeyboard`). Name it
  `real_<screen>`. Then the picture comparison guards the real screen too, not only the kit's layout. A screen that
  cannot be drawn without the device (the live game, a web page, a system service) gets its parts drawn instead.
- **Parts without their own board** (a dialog, a list or an editor the canvas does not show): build them only from
  the kit's parts and `FirePal`, following the closest board in the table above ("Dialog,
  Picker", "Settings pages", "Long-press menu"). No new colours, sizes, surfaces or kinds of focus.
- **When nothing fits:** if a part needs a new part of the kit, a layout the canvas does not show, or anything that
  is not on the canvas or in this file, stop and ask first. Do not invent it.
- **Every shape:** each screen in 16:9; whatever has cards, menus, buttons in a row or a tour also in 4:3, square and on a phone.
- **Pictures of every dialog and menu too,** not only of screens: open each one in `FirelightShotsTest` with the
  app's own code. Hearth's Start menu crash (see "Lessons from Hearth") was found only this way.
- **Steady pictures:** give the test a fixed time and battery, wait for pictures and focus before taking one, and
  check that no pixel is see-through. Otherwise pictures change by themselves, a menu opens in the wrong place, or a
  fault like a fade that erases the background is missed.

## Lessons from Hearth

Hearth moved first. What it found that holds for every app:

- **Replace the drawing, keep the focus code.** The app's own `FocusBox` keeps focus, clicks and long press; give it
  a "plain" form that draws nothing itself and tells the kit part inside whether it is focused (Hearth: `FocusBox(plain
  = true)` in UiKit.kt and `LocalItemFocused` in HearthBridge.kt). Otherwise two focus looks are drawn on top of each
  other, or focus behaviour changes.
- **Dark text on the focused item, automatically.** The focused item is cream, so everything in it switches to the
  dark text colours (`onItem`, `onItemSub`); the app's own parts hand this down (Hearth: `Pal.onFocus()` in UiKit.kt).
  A row that reads the app's normal palette is unreadable when focused.
- **Dialog width:** `widthIn(max = …)` before `fillMaxWidth(…)`, never after: after it the width is already fixed and
  the maximum does nothing, so dialogs become almost as wide as the screen.
- **Fades in their own layer:** a list fades out with `saveLayer` (as `fireBarFade` does), not with `graphicsLayer`
  Offscreen and a blend mode, which also erased the background and showed a thin dark line.
- **Every B hint works by touch,** also on a first screen with no back arrow: the hint's tap must not depend on the
  value behind the back arrow. A B that moves focus (to the tabs, in a menu) only does so when something has focus;
  by touch nothing has, so B closes instead.
- **Boards are not real size.** They are drawn at 1280 × 720; a handheld gives the apps about 830 × 467 units, so
  everything is larger there. Fit sizes to the app's own screen instead of copying the boards.
- **Fewer columns when narrow:** three tiles in a row below 700 units, so names don't break in the middle of a word.
- **Nothing covers the content or the hints:** the sign for running work has a fixed place of its own (see "Work that is counted"); a menu next to
  an item ends above the hint bar.
- **Room to scroll:** a focused item is scrolled into view with 26 units of air (`FireSpec.LIST_AIR`), so its glow isn't cut off.
- **Background work started while a class is being built waits until it is complete** (a rare crash at launch in
  Hearth's view model).
- **Say the state, not the action** ("Connected", "On", "Off"); **don't offer what is already done** (no "Create
  folder" once it exists); **no game logo right above its own cover** (show the name as text; the logo stays on the
  game page and the pause menu).
- **Taps on touch:** in the grid and the list of Hearth and Cauldron the first tap selects a game and the second starts
  it, so a wrong tap never starts a game (Paul's decision); in Skewer one tap opens the game's page. In Showcase held
  sideways one tap selects a game and opens it, in all three. In Showcase held upright a tap on a cover at the side only
  brings it to the middle; a tap on the cover resting in the middle starts its game, as A does there, and holding it opens
  the game's menu.
- **After a dialog** the focus goes straight back to the item that opened it, without stopping on the first item. The
  dialog has to let go of the focus before it is given back (Hearth: `dialogLetsGo`). The same goes for a screen that
  opens from a button and returns to it. This holds in every app.
- **Every row of a list is a focus stop,** also one that can't be changed (greyed, "Set in Hearth"; A does nothing,
  and "A Select" leaves the hint bar: `FireSettingRow(locked = true)`). A locked row is at 60 % with a small lock at its right end;
  with the focus its words stand at full strength, so they can be read. Only a row that Hearth sets has the lock; for the
  accent colours it stands beside the heading (`FireSettingGroup(lock = true)`). A row locked for another reason is at 60 %
  without it (`lock = false`), and a row that is only read stays at full strength. The first stop scrolls the list to its very top, the last one to its very bottom,
  so a heading, preview or note beyond them is seen too (`FireScrollEnds`). A line that is only read can have the focus too; A does nothing there and has no hint. A tap on
  a row that Hearth sets says "Hearth sets this. See Settings, Hearth".
- **An app that opens on its settings** (Roost) has its logo at the left of the header and no back button there.
- **Swapping a page** (Settings with L1/R1, a card that opens a page): when the row with the focus goes away with its page,
  Android puts the focus on the first thing of the screen, the back arrow, until the new page asks for it. Before the
  swap, move the focus to an unseen place of its own, and for a moment let nothing in the header take it (Hearth:
  `parkFocus`, `LocalHeaderShut`); then it goes straight to the new page's first row.
- **A card that changes** (tours, dialogs with steps): its buttons stay and only change their words and what they do. With
  another button for every step, the one with the focus goes away, and for a moment the item the tour marks takes the
  focus: it flashes.
- **Lists of finished or past things** (notifications, downloads, launches): every entry has an X beside it, X on the
  controller removes the selected entry, and one "Clear all" sits at the bottom. What is still running is not removed; it
  has "Stop".
- **Backgrounds that follow the selection** wait 0.3 seconds, so moving on quickly does not flicker, then fade. The same
  picture again does not fade, and without animations it changes at once.
- **A row that slides to a game passes the ones between:** they must not count as selected. In Showcase held upright this
  stopped the row halfway, on the wrong game (Hearth's `ShowcasePortrait`, `jumping`; Cauldron has the same code).

## Screen layout

Every screen, in every app:

1. **Header**, 56 high: the logo (or tabs, or a back button) on the left; search, clock and battery on the right.
   An app with a quick menu has its round button there too (`FireIcons.quickMenu`): held sideways between search and the
   clock, held upright at the right end of the header, with the turned symbol (`quickMenuUpright`), because the menu comes
   from below there. No swipe from the screen's edge opens it: that swipe is Android's back. The button is on every
   screen where Select opens the menu.
2. **Content** in the middle, 28 from the sides (16 on compact screens, as Hearth's `sidePad()`), at least `FireSpec.EDGE` (12) below the header and above the bar.
3. **Hint bar**, 56 high: the app's own button on the left, the controller hints on the right
   in a `FireHintRow`. Every hint is also a touch target, the key and the word beside it, but **the controller never
   stops on a hint**: it has the button itself. The same goes for the L1/R1 keys beside tabs. A hint with two keys has an
   action for each: `onFirst` for the first key, `onClick` for the second one and for the word.
   **A hint's touch area is as high as the bar (56)** and reaches halfway to the next hint (`FireBottomBar` does it for every hint with an
   `onClick`). Nothing looks different. **A tap on the hint "A"** presses the item that had the focus last; if there is none, nothing happens.
   While a window is open, it presses only the item with the focus in that window, never something behind it.
   **An open window shows its own hints in the bar,** bright, in place of the page's: "A Select" and "B Back"; with a single
   button only "A" and the word on it ("A Close", "A OK"). It says "B Back" also where the button says "Cancel" or "Not now". "B Cancel" stands only where something was already changed or typed and B takes it back: the window for a value, a list where several are chosen, typing a name, a slider in the quick menu. The Start menu, the menu on X, the quick menu at the side and a tour keep the page's
   bar, dimmed; a tap on a dimmed hint only closes the menu; during a tour only the tour's own hints ("A Next", "Start Skip tour") do something. Wildfire's view of its tabs shows its own. Quick menus keep their own rule: "Back" on a row, "Close" on the tabs. Behind a window the page's old hints never stand dimmed, because those buttons do nothing then. The window ends above the bar,
   but its dimmed layer covers the whole screen, the bar too: no lighter strip stays at the bottom. Only the window's own hints stand bright on top of it.
   **With the Start menu or the menu on X open** the page's bar stays as it is, all its hints, the app's own button and the sign for running work, dimmed like the page. Only the hint that opened the menu ("X Options", "Start Menu") stays lit, with a ring around its key, and the same button closes the menu again, as B does.
   Where the bar doesn't show that hint, nothing in it is lit. A tap on the lit hint closes the menu too. A small menu that opens from a button on the page, or from a held link in Wildfire, is no menu on X: it stays beside what it belongs to, and the bar shows its own hints, as for a window. Picture: `mockups/36-hints-while-a-menu-is-open.jpg`.
   **A hint is only there while its button does something.** While a button is greyed or a row is locked, its hint leaves
   the bar: no "A Select" on a locked row, no "Undo" while there is nothing to undo. It is back as soon as the button
   works again. The same goes for an empty list, an empty search field (no Delete, Space or Clear), and a line or card that
   is only read. The word says what the button does there ("Pick up", then "Drop"). When two buttons do the same, one hint
   is enough; the other button keeps working.
   **The left has one button of the app's own,** on its main screen: Hearth "Apps", Cauldron "Random" (opens the page of a
   game picked by chance, and never starts it), Skewer "Builds" (its Builds page), Wildfire its downloads (only the icon),
   Woodpile "Trash", and in a folder its view. While Skewer builds, or a file downloads in Wildfire, an ember and the percent stand
   in it ("Builds 62%", "40%"); Skewer's header no longer shows them. Settings and windows have no such button. Ember has none.
   **Spacing:** 20 between two hints, 8 from a key to its word, 4 between two keys that belong together ("L2 R2"), and to the
   edge the same as the header: 28, on compact screens 16. **Order:** L and R keys, A, X, Y, B, Select, Start.
   **Not enough room:** first the gaps shrink, down to 12. Then hints go: Select, the L and R keys, B, Y, X. A and Start always
   stay, and every button keeps working without its hint. If those two still don't fit, the app's button shows only its icon.
   On a 4:3 screen Wildfire has no download button: its bar is full, and downloads are in its menu.
   **On a phone without a controller** the three game apps have the same row: "Apps", "Random" or "Builds", then "Search" and
   "Menu" (`FireTouchBar`). Then the search isn't in the header too. The Start menu has no button in the header of
   these three apps: it is "Start Menu" in the bar, or "Menu" in this row. The round button of Hearth's quick menu (Select) is another
   one and stays in the header. Wildfire keeps its row for the web page, Woodpile its Trash in the header.
   **The ember in Wildfire's address bar** means that the page loads, on every screen. A download never shows there.
   **When hints show:** while a controller is in use, and always on a wide screen, where they are touch buttons too. On a
   narrow screen without a controller there are none: touch buttons do their work. The L1 and R1 keys beside tabs follow
   the same rule (`fireShowsHints`; `keys` of `FireTabs` and `FireSettingsPage`). Where the open tab would have no room between the
   L1 and R1 keys, both are left out. That is decided once for the screen, with the longest name and the widest time, so they never come and go. Narrow means narrower than 640 units,
   whichever way the device is held. A controller is in use when one is built in or connected, or when a controller's button
   was pressed, until it is disconnected; a touch doesn't change that (`FireController`). Settings, Controls has
   "Controller" with Auto, On and Off. The line under it is short, "Shows button hints or touch buttons"; the rest stands
   in "About this setting": "Shows button hints or touch buttons on a narrow screen. On a wide screen the hints always
   stay." Ember's "Show button hints" (for its keyboard) and Wildfire's "Button hints" stay; off always wins.
   **On a phone without a controller,** what a hint did for the whole page is a button in the bottom bar, with search at the right (the three game apps have
   it in the middle, see their row above). What it did for one row or tile sits behind a round "⋯" beside it; a single action gets its own round button.
   Where holding the item already opens the same menu, as with the games in Hearth and Cauldron, it needs no "⋯".
   **Action buttons at the bottom of a page** on a narrow screen without a controller are one large row, as in the setup (`FireWideRow` with
   `FireWideButton`): 56 high, equally wide, 8 between them, 16 from the edges. The main action stands at the right, in the accent colour, also
   when it can't be undone: then it asks first. Where the words don't fit beside each other, the main action gets a row of its own below the
   others. A round button for search is as high as the row and stands at its right end. Wildfire's row under a web page stays as it is, and
   so does the row of the three game apps.
   The focus stays visible there too: no hints doesn't mean no focus.
   Lists of finished things keep their X. The way back out of a screen is always the round button in the header, never
   a button in the bottom bar; only Ember's keyboard, which has no header, has its "Close" there. In the setup "Back" stands
   beside "Next". Wildfire's bar over a web page keeps its "Back", which goes to the previous web page.
   A bar that would hold nothing, no hints and no touch buttons, can be left out, so the content gets its room (`bar = false`
   on `FireSettingsPage`, `FireSettingsHome`, `FireLicences` and `FireLicencePage`). The setup never has one.
   Hint keys are 40 (`FireSpec.HINT_KEY`, letter 14), a comfortable finger target; 28 (`HINT_KEY_COMPACT`, letter 12)
   only inside Ember's keyboard, for the L1/R1 keys beside tabs and inside a message (`FireKeyMessage`).
  In Ember's keyboard a controller's button stands on its key as the small quiet badge. From the version after 0.3.0-rc32 on:
  The key's own letter or sign always stays in the middle of the key. Where the badge would touch it, the bar says that button instead. Else the bar keeps only what has no key. Picture: `mockups/30-ember-centred-keys.jpg`, B.
   **With or without the band.** Hearth's bar has no band, line or glow on any screen, and neither has Cauldron's in
   the library, the game page, the settings and the setup. Cauldron keeps the band over a running game (pause menu,
   its pages). Ember's settings and setup have none either; only its keyboard stays as it is. Wildfire has no band at all: the header, the find
   bar, the sides and the hints are one frame around the page, also with "With the cursor": there the page ends above the bar, which has its ground, for as long as a menu, a window or the address bar is open (from the version after 0.3.0-rc32 on; `mockups/35-wildfire-hints-over-a-page.jpg`). An app without the band provides
   `LocalFireBand` = false once at its root (`ProvideFire`); a screen that needs the band there passes `band = true`.
   A list that scrolls down to a bar without a band ends in `Modifier.fireBarFade()`, not in a hard cut. The boards
   show it the same way: without the band on these screens, with it only over a game.

## Colours, type and logos

- Colours come only from `FirePal`. No colour is written into a screen, so Light can turn focus around.
- **The accent colours the whole look.** `firePal(mode, accent)` turns every warm colour to the accent's hue: the
  background, glass, solid panels, edges, the cream of text and focus, the small capitals, the warm light from below,
  the bar's edge, the glow, the embers and the main action. The default orange gives Firelight exactly as the canvas
  draws it; the canvas's "Accent" boards show blue, green and violet. A grey accent makes the look grey.
- **Flare is the one exception** (Paul's decision): a glowing fire orange, `#FF7A1F`, on Light exactly `#B4510A`. Until
  kit 31 it was a red-orange (`#FF4D1C`, `#C73C16`), which looked like a warning; the kit still knows those values and shows
  them in the new colour. Only the accent itself is colourful. The surfaces are dark grey on Dark, off-white on Light, and black with grey panels on
  AMOLED, because its hue would turn the whole look brown. `firePal` recognises it by its colour (`isFlare`), and
  `pal.tint(…)` then gives greys. Where this guide says cream, brown or warm light, read off-white, dark grey and grey
  light (white on Light). Flare doesn't change what Android draws: its start screen follows only the theme (dark
  brown on Dark, black on AMOLED, light on Light), and each app icon keeps its own colour.
  Some colours stay the same with every accent: "Fastest" (yellow) and "New" (green) beside a core in Cauldron, and the
  light of its bezel, which stays amber. Skewer's performance overlay follows the accent. Its warnings are the exception:
  yellow `#FFC107` and red `#F44336` with white text, the same with every accent. Paul decided this, for Skewer's overlay
  only.
- The apps' default accent stays Amber, as it is: a little more golden than the canvas, which is drawn in Firelight's
  own orange. That is meant; don't change the apps' default or their list of accents to match the canvas.
  The list has twelve, Flare last: the apps save the accent by its position, so a new one only ever goes at the end.
  The heading over the colours names the one with the focus, else the chosen one: "Accent colour · Blue". Only Flare says
  more: "Accent colour · Flare, with grey surfaces". While Hearth sets the colour it says "Accent colour · Set in
  Hearth", with the lock, whichever colour has the focus. The same in the setup and in Settings, in every app.
- The hint keys follow it too: the same light keys with dark letters, in the accent's tint, so they read as well as
  before (Cauldron's touch controls with them).
- **Red** (`FirePal.danger`) is only for switching the device off: the whole row or button red with white text, in every
  theme and accent; focused it stays red, with the ring in the colour of focus. Everything else, also deleting, keeps the
  normal colours. In Skewer alone, for now, the "Stop" button in the quick menu and the one in the
  question after it are red too (Paul's decision). Skewer's quick menu is made of plain Android views, so it takes the
  kit's colours for it: `danger`, on the focus `dangerFocus` with a cream ring, and `onDanger` for the words. No other
  app does this.
- What keeps its own colour: the logos (except one in place of an icon, see below), cover art and pictures, and colours with a meaning of their own (Wildfire's
  Private, a favourite's gold star).
- A part never writes a warm colour of its own: it takes it from `FirePal`, or, where it needs one the palette does
  not have, passes it through `pal.tint(…)` so it follows the accent (with Flare it becomes a grey).
- Titles use Fraunces (bundle it in every app and list it under Licences, OFL); all other text the sans.
  Serif titles get a minimum height, never a fixed one.
- **One size for each kind of text,** the same in all apps. An app takes it from the kit (`FireType`) and writes no number of its own:
  screen title 30; title of a window or of a card 24; title of an options menu 22; a game's name on its page 44, with more than 26 letters 32, on a 4:3 screen 28, held upright 30 (`GAME_TITLE_UPRIGHT`);
  in Showcase held sideways 36; in a list 21 in the serif with the focus, 17 in the plain font without; a row 16, the quiet line under it 13; other text 15; hints 14; small capitals 12.
  Every place has its name in `FireType`: the setup (`SETUP_TITLE`, `SETUP_TEXT`, `SETUP_STEP`, `SETUP_CHOICE`), the tour, the tiles, the
  Starting screen, a file's name with the focus (`FILE_NAME_FOCUSED`, 18), and Roost's clock (`CLOCK_WORDS` 72, `CLOCK_NUMBERS` 140).
- **Plain text** has the weight Medium, also in quiet lines, a row's title SemiBold, longer texts to read Normal (a game's summary, the
  sentence of a setup step, a tour, the licences), and no extra space between the letters: `fireText`, never Material's own text style.
- Logos are `FireMark`, white on Dark and AMOLED, dark brown on Light. Where an app names another app (a "Hearth" card, a "Connect Hearth" row, a "Use Hearth's folders" button), it shows that app's real logo with `FireMark`, in the colour the icons beside it have there, at rest and with the focus (`pal.markAsIcon(ink)`; `mark` of `FireRow` and `FireSettingRow`; Paul's decision). A row gets it also where the rows beside it have no icon: it is the one exception to "icons in every row or in none". A switch about Hearth ("Match Hearth", "Use Hearth's button layout") isn't such a row and has none. A logo is never a home-made icon that imitates it. A logo that doesn't stand in for an icon (headers, setup, splash, Starting) keeps its own colours, on focus with `pal.markOnFocus()`. All seven share the family's flame, in `mark`, its heart a real hole (`fireFlame`). Ember's is the bed of coals: three coals and the flame on them in `mark`, two sparks in
  `markDim`. Wildfire's is the treeline: two pines and the flame between them in `mark`, three sparks in `markDim`. Cauldron's pot (rim, body and legs) and the small fire under it (60 % of Hearth's flame) are `mark`, with a
  thin gap between them; the bubbles above it are `markDim`. Skewer's is three pieces (a square, a ball, a
  square) in `mark` on a skewer in `markDim`, tilted over the family's flame. Woodpile's is five logs, three below and two
  on them, with the flame on top, all in `mark`; the middle of each log is a real hole. Roost's is a rooster, always with its comb, which is the family's flame: head and comb in `mark`,
  beak and wattle in `markDim`, the eye a real hole. It sleeps in its logo and wakes in the setup, the splash and while it unlocks. Each app's own animated logo (splash, setup,
  handover) keeps its code and timing but takes `FirePal.mark` and `markDim`, and `fireFlame` for the flame.
- **Every gap in a logo is a real hole, never painted:** the heart of the flame, the gap between the flame and the coals,
  the pines or the pot. So glass, artwork and cards show through, whatever their colour. This holds for the apps' own
  animated logos and for the app icons too.

## Surfaces

- **Glass** (`fireGlass`): tiles, panels and bars over content the app draws itself.
- **Solid** (`fireSolid`): over the game, over a web page, inside the keyboard, and for tour cards. Never glass there. The one exception
  is "See-through menus" (see "Shared parts"): with it on, menus over a game or a web page are blurred glass, 90 % solid.
- **Background** (`FireBackdrop`): always the whole screen. Artwork is blurred the way Hearth does it, with `fireBlur` (or Coil's
  `BlurTransformation`, which gives the same picture) and the Background blur setting (0 to 30, 12 at first, the same slider in every app), never with
  `Modifier.blur`. While an app matches Hearth, Hearth's blur counts there too and the slider says "Set in Hearth"; Hearth hands it over as
  `backgroundBlur`, a whole number from 0 to 30, beside the theme. An older Hearth without it: the app's own value. A person's own picture
  lies under a veil in the background's colour, 42 % on Dark and AMOLED, 72 % on Light (`FireVeil`). A game's own page shows its picture sharp. Cauldron's pause menu blurs a still of the game taken
  when it pauses, never the live game.
- **A background that follows the focus** (Showcase): it changes 0.3 s after the focus rests and fades in 0.3 s from the old picture
  straight to the new one, never through the plain room. Without animations it changes at once.
- **Dimmed layers** behind dialogs, menus and tours use `FirePal.scrim`: dark on Dark and AMOLED, light on Light.

## Focus

The same everywhere, through `Modifier.fireFocus`:

- **Grow** for tiles, cards and covers: grows up to 4 per side (one even scale, only with animations on), a 1 ring and
  an 8 glow outside. These items need 24 between each other and 12 to the header, the hint bar and screen edges.
- **Dense** for keys, list rows, tabs, menu rows, text fields and buttons in a row: a 2 ring inside, nothing outside,
  no growing.
- The focused item is filled with `focusFill` (cream; dark brown on Light) and drawn above its neighbours.
- **Only the item with the focus is cream** (dark brown on Light), so it is seen at once (Paul's decision). A main button (Play,
  Resume, Next, Update, Continue; Play and Pause on a music card) is in the accent without the focus, with `onAccent` for its
  text, and turns cream with the dark text and the accent ring when it gets it, on pages and in dialogs alike. The one
  exception is what is red (switching the device off, and in Skewer stopping the game): it stays red and gets a cream ring. The light
  keys of the hint bar (A, B) are signs, not items that take the focus, and stay as they are.
- **Losing focus is soft:** fill, text and outline of the item that lost focus fade together (`FOCUS_OUT_MS`, 180); its
  outline is at a third of its strength at once (`FOCUS_OUT_RING`), so no bare outline is left behind. The new item is
  focused as fast as before. Fill with `fireFocusFill`, colour text and icons with `fireInk`, never with a plain
  `if (focused)`. Without animations everything changes at once.
- Grids and lists have at least 12 padding at top and bottom, so their first and last rows keep their glow.

## Embers

One sign for on and off in every app: a **lit ember** (`FireEmberDot`, lit) means on, ready, done or the current
step; an **unlit coal** means off, missing or still to come. Platforms with no emulator, switches that are off and
setup steps still to come are coals.

**An ember that breathes** slowly between half lit and fully lit means "working on it" (`FireWorkEmber`). It never goes down to a
coal. Without animations it is still and half lit. When the work is done it is fully lit for a second; if it failed, it is a coal
for a moment. It appears only when the work takes longer than 0.3 seconds (`rememberFireWork`). Wildfire shows it while a web page
loads, in place of the loading line.

**Something the player entered** (an API key, an account): once it is set and in use, a lit ember stands right before the
word "Set" at the right end of its row (`FireSettingValue` with `ember = true`), the same for a key typed in and one from a
backup. Without one the row says "Not set", with no ember, not even a coal: a key is optional, nothing is missing. A key the
source rejects loses its ember and says "Not accepted", with what to do in the line below. The same in the setup and in the
settings.

## Screens

- **Home and lists:** as today, in Firelight's surfaces and focus. Hearth's Continue tile is the focused one at start. In every list of games and files the name with the
  focus is in the serif, in every shape; the results of a search stay plain.
- **Covers** stand 24 apart, because they grow; on a phone and a square screen 16 side by side. Small tiles that grow little may stand 14 apart. The star of a favourite (`pal.star`; 18, in a row 15) and the sign
  "Last played" stand on every cover, in every view; while the name lies over a cover, the sign goes. Corners: see "The same everywhere", 7.
- **On 4:3 a game's page has the layout of 16:9:** the words stand low, the facts beside each other, two by two where they don't fit, with the time and the hints.
- **Game page:** artwork sharp, the game's logo (or the serif title), details, Play, Options, Favorite. No cover when
  there is artwork; the cover only stands in when there is none. The picture keeps its own colours and is a
  banner (`FireBanner`): over the whole width from the very top, 78 % of the screen's height, so SteamGridDB's very wide
  backgrounds show about three quarters of themselves instead of half. Behind it is the plain warm room (`FireBackdrop`
  without artwork; black on AMOLED). The banner gets more and more transparent on its way down, without a visible start
  or end. Its own colours shine on behind the words (`glow`, a tiny blurred bitmap from `fireGlow`, 42 % strong) and pass
  into the room towards the bottom. `fireGlow` keeps very light pictures from getting too light in the dark looks and
  very dark ones from getting too dark on Light, so the words stay readable. No veil lies on the picture, and nothing is
  toned down at the top. A picture that is not that wide (16:9) loses more at the bottom than at the top
  (`FireBannerSpec.ALIGN`).
  Everything on the picture uses the palette `pal.onArt()` (denser glass, a darker
  second text colour on Light). The platform's name and the clock with the battery each sit on a `FireArtLabel` beside
  the round buttons. The name has a soft halo in the background's colour (`fireHalos`, drawn twice), a logo the same in
  its own shape (Hearth: `HaloTransformation`). The words stand low: the line when it was last played is beside the hints
  and ends before them. The last line, when it was played, is always whole. Where the lowest line doesn't fit beside the hints, the
  words end above them. Where the words don't fit, the description gives way first, then the logo. Both fades follow the name (`nameTop`): a name of two lines, a high
  logo or a narrow screen (4:3) takes it up, a low name never pulls it down.
- **Game page held upright** (`FireGameUpright`): the wide artwork would only show a narrow strip there, blown up until it
  is all pixels, so it is the soft background of Showcase and the start page (`FireBackdrop`, with the
  Background blur setting). In front the cover, 62.5 % of the screen's width and the same size for every game, with or
  without details. Below it the name (30, up to two lines), the line when it was last played, the facts two by two and up
  to three lines of the summary. All of it is one group in the middle between the header and the buttons. Covers carry
  their logo already, so the logo only appears when there is no cover, and without a logo the name. Only on a screen too
  short for the cover and all of the text the cover gets smaller, for every game alike. The cover's size follows its shape
  (`FireGameUpright`'s `aspect`): a square or wide cover is as wide as a tall one, not narrower. Near the thumb Play as wide as it
  gets, the star and the menu, at the same height as in Showcase, so they stay in place when the page opens.
- **Showcase held upright is the game's page too** (Hearth: `ShowcasePortrait`): below the covers stands all there is about
  the one in the middle (`FireGameWords`): the dots with its number, the name, the line when it was last played, release
  date, genre and developer in one line, and up to three lines of the summary. The cover in the middle is 70 % of the
  screen's width, with the corners of the tiles. Swiping from game to game moves neither the cover nor the name, whatever
  a game has: the words always have the same room. So there is no page to open: A, or a tap on the cover in the middle,
  starts the game. Play, the star and the menu are at the bottom, near the thumb. The game page held upright stays for
  the ways in from another screen (the search, Continue). Held sideways Showcase and the game page stay two screens.
- **Card view held upright:** the cover takes the room there is and keeps its size from game to game; Play, the star and
  the menu are at the bottom, near the thumb (Hearth: `GameCards`).
- **Game logos** sit bottom-left (held upright, without a cover, in the middle, at most 420 × 130), trimmed of their margins, 420 × 56 in the pause menu. On the game page held sideways a logo is sized by its area
  (`fireLogoSize`), 36 to 150 high and at most as wide as the row with Play, so a wide and a tall one look equally big, in Hearth and in Cauldron. A logo narrower than about 2.5 times its height shows the serif title in the
  pause menu instead. The box keeps its height with or without a logo, so nothing below it moves.
- **Settings:** the first page is cards, one card per page, as many as the app needs (Hearth has eight). The canvas
  shows six as a start: what the app does (Hearth: Library, Artwork, Emulators; Cauldron: Library, Playing, Hearth;
  Ember: Typing, Try it, Hearth; Wildfire: Privacy, Sites, Hearth; Roost: Lockscreen, Combination, Hearth), then the same three in every app: Look
  and sound, Controls, System. Every app gets one card per page (Paul's decision); which pages, and so which cards, ask him before settling them. A card opens
  its page; L1 and R1 switch pages; B goes from a page back to the cards. The header is Hearth's: a round back button
  (a focus stop, as Hearth's header buttons: the app makes it one through `backModifier`), "Settings" on the cards and the page's name with "Settings" beside it on a page (`FireScreenTitle`; the word is left out where it doesn't fit in full), and
  the clock and battery at the right, except in Ember, which keeps Android's status bar. A page's hints say A Select; the cards say A Open. The
  tabs are all of the app's own pages, a line, then the shared three (`fireSettingsTabs`). The cards stand in Hearth's
  grid that scrolls, every card in it, the app's own first: three in a row from 800 wide, else two, each 138 high, and all of them
  higher where Android's large letters need it, so no name and no line is cut (`FireSettingsHome`; `fireCardHeight` for an app with a grid of its own), 28 from the sides, 16 on compact screens. A card narrower than 220 (two side by side on a phone held
  upright) has 16 inside instead of 22 and its title at 18 instead of 24, so the whole name fits; one that still doesn't
  takes a second line. `FireCard` does this itself: no shorter names or smaller letters in the apps. The shared three keep their titles everywhere; an app whose pages hold other things gives them
  its own lines (`FireSettingsHome(shared = …)`, the same list to `fireSettingsTabs`). The licences page has the same
  header as the settings pages (`FireLicences`, with the same `backFocused` and `backModifier`). A card's line
  fits on one line in every shape, never cut; the shared three have short ones that fit every app, and each app has a test for its own. The app keeps its own focus and scrolling in the kit's settings parts: the back button's
  focus (`backFocused`, `backModifier`), the list's scroll position (`listState`, for `FireScrollEnds`), taps on the L1
  and R1 badges (`onL1`, `onR1`); a list in a panel fades at an end where more of it lies (`fireListFade`). Tabs that don't
  fit scroll, keep the shown one in view and fade at an end where more lie, as Hearth's platform tabs (`FireTabs(scrolls = true)`,
  which `FireSettingsPage` does itself). Where the "About this setting" panel is
  shown, a row's second text is one line, and values stay short ("A confirms"), so rows aren't squeezed.
  The panel is 244 wide in every app. A text that doesn't fit is shortened; the panel never gets wider and the letters never get smaller.
  It is there from 760 wide and 400 high; below that a line that matters stands under the row itself. Other panels at the right (`FireQuickPanel` aside) are 280 wide; they may scroll and
  hold buttons for a finger, and the controller reaches the same with X.
  The panel never takes the focus and doesn't scroll, so its text always has to fit: at most about 140 characters, fewer
  when buttons stand under it. With large letters on the device the kit makes the panel's letters only as large as the whole text has room for, never smaller than the app's normal ones. A test in each app checks every text the panel can show, also one that comes from elsewhere,
  with its buttons, on the smallest screen that shows the panel, in normal and in large letters (`FireAboutFit.cut` stays silent). A row is 52 high, 54 with a line under its title, in every app (Hearth's rows; `FireSettingRow` does it). A row with a file is 44,
  with two lines 60. The row with Play on a phone is 56. A button that can't be pressed now is drawn at 40 %. Sounds,
  vibration and animations are always under Look and sound.
- **Switching pages:** L1, R1 or a tap on a tab plays `Tab`. The page changes at once; the tab row slides on from where it
  was, never from its start, and the highlight slides to the new tab. Without animations everything changes at once.
  `FireTabs` does it by itself, also when the app builds the whole page anew.
- **With animations off everything stands still:** lists jump to their new place instead of gliding (settings, libraries,
  licences, emoji), and rows, tabs and bars change at once. Only what follows a finger moves.
- **After L1 or R1 the focus is on the new page's first row,** in every app, not on the row the page was left on.
- **An app the kit doesn't know yet** passes its own logo where the kit would draw one (as Skewer does
  for its moving logo on the Starting screen): `FireStarting(mark)`, `FireSetupFrame(mark)`, which gets the flame size of the step, and
  `FireCardSpec(logo)`.
- **Setup:** one frame in every app: a glass panel on the left with the logo, which grows with each step, and
  the steps as embers, at Hearth's sizes (`FireSetupSpec`; title 28, text 16), the words in the middle; on the right
  "STEP n OF m" on every step, also the first and the last, the title, a sentence, the step (choices as option cards, two per
  row). A step of several pages also says where in it the player is: "STEP 3 OF 5 · 1 OF 2"
  (`fireSetupCount`). B goes back, every step says "Next", only the last button has its own words. A step
  that can be skipped says "Skip" until all its tasks are done, then "Next" (`fireSetupNext`). **"Skip" is glass;** "Next" and the last
  step's main button have the accent.
  What a step holds scrolls when it doesn't fit and follows the focus, with a soft fade where more follows; the title, Back,
  Skip and Next always stay in view. Every edition of an app has its own pictures of the setup.
  **The buttons of the setup are one large row, the same on every screen, with and without a controller** (Paul's decision): "Back", then "Skip" or "Next". They are 56 high and equally wide, with 8 between them, 16 above
  the bottom edge, and together as wide as the words. Held upright they are 16 from the sides, and a single
  button takes the whole row. On every other screen a button is at most half the row and 320 wide, and "Next" stands at the right in every
  step, also alone; a step that shows only "Back" keeps the place beside it free. They show words alone, no icons. Three stand beside each other where their words fit, the main one at the right; else the one in the middle gets a
  row of its own above the other two. Where two don't fit in halves (a narrow phone with large letters), the longer one gets wider. They never
  stand under the step, and they stay in the same place in every step.
  **The setup has no hints,** on wide screens too. While a controller is in use, the key that goes back stands in the button "Back", with the
  letter printed on it (28, `HINT_KEY_COMPACT`). Nothing else changes when the controller's first press comes. The focus is always visible.
  Windows inside the setup show no hints either; the setup's buttons stay behind them, dimmed. The one exception is Roost's window for the
  button combination. It keeps its hints, because the ring for holding B is there, and the setup's buttons are hidden until it closes. No other
  window does this.
  **Held upright** the logo stands at the top in the middle of every step, 112 high, and grows as in the panel. The steps stand below it as a
  row of embers. The words and the cards stand right above the buttons, near the thumb, with one card per row. Where a step needs the room,
  the logo gets smaller first, then it goes; only then does the step scroll.
  **On 4:3 and square screens** there is no panel either, and the logo stays small (64), above the title of the first step only, where it is
  the whole logo. Where a step needs the room, the logo goes; only then does the step scroll (`FireSetupFirst`, in `FireSetupFrame` by itself). There are two cards per row, as on a wide screen, and the setup shows no time and no battery.
  **Space between the cards of the setup:** two cards beside each other stand 24 apart. Rows of cards stand 12 apart, in every app and every shape.
  **A message in the setup** stands 12 above the large buttons, also the message for closing the app. That is 84 above the lower edge
  where the buttons stand in one row, and more where they need two.
  It may lie over the step's text or a card for its 3 seconds; it never covers the large buttons.
  **When the app can't work yet at the end,** the last step's title is "Almost ready": in Cauldron, Skewer, Woodpile and Roost. Hearth, Wildfire and
  Ember keep their titles.
- **The logo grows with the steps** (`FireGrowth`, `FireSetupLogo`; the frame does it by itself). In every app the flame gets a
  little larger with each step, and the small parts come one after the other, each with a step of its own: in Cauldron three
  bubbles rise out of the pot, in Ember two sparks fly up, in Wildfire three, in Skewer three pieces slide onto the skewer from
  its tip (the places still empty show as thin outlines), in Woodpile five logs are stacked, with the same outlines.
  In Roost the rooster wakes: its eye opens step by step and its beak on the last. Hearth has only its flame. The kit spreads the parts over any number of
  steps, and the logo is always whole on the last one. Back takes the last part away again. 0.8 seconds, at once with
  animations off. Pages inside a step only make the flame a little larger.
- **What a setup asks, and in which order:** only what the app needs or what is hard to find later. Everything else is in
  Settings.
  1. *Welcome:* what the app is, in one sentence. Everything about Hearth is here, when Hearth is on the device: "Match Hearth",
     "Use Hearth's button layout", its folder, as rows in one box, with the same words in every app (`FireSetupRows`, `FireHearthWords`). No step of its own for Hearth. Then the confirm button (below), unless Hearth sets it.
  2. *What the app can't work without:* access to files, folders, keys, as tasks of one step where they belong together.
  3. *What makes it better:* artwork, search, letters. With one clear choice first and the rest behind one row.
  4. *Extras,* all optional things together in one step: import from other apps, root, notifications (Hearth: only in the edition with the quick menu).
  5. *Look,* theme (one row) and accent, only where the app has this step and doesn't match Hearth. The theme row, the heading and the colours have one left edge.
  6. *Done:* says what is still missing and how to get it, when something is. Two buttons never do the same. Several open tasks are rows in one box, each with
     an ember or a coal, what is missing first; a single one is a card. Without its permission or folder the last button says "Open Woodpile", "Open Cauldron" and so on.
  A step's name in the panel fits its title. Every step can be passed, with "Skip" while something in it is open. The one
  exception is Ember's "Turn on": the steps after it need Ember as the keyboard. A backup that is found is offered before
  anything it would replace is chosen.
- **The confirm button is learned by pressing it,** in every app with a controller: "Confirm button", "Press here, then press the
  button you use to confirm". After the press the app asks once "Which letter is on that button?", A or B. No text speaks of
  the bottom or the right button, of Nintendo or Xbox; the message is "Confirm button set". Every hint then shows the printed
  letter (`FireLetters`): when the print is not what Android reports, A and B change places, and X and Y too. With "Use Hearth's
  button layout" the button comes from Hearth, and the letter too when Hearth sends one; if it sends none, the app asks for
  it. Until the question is answered, the hints and the value of "Button layout" stay as they were in that app before;
  `confirmLetter` is empty. In the first step of the setup "Confirm button" is a card when it stands alone, half the row wide (held upright
  as wide as the row). Below Hearth's rows it is a row like them. Its line says "Press here, then press the button you use to confirm"
  before, and "A confirms. Press to change" after, with the printed letter,
  without an ember, on the card and in the row; the row then has no value at its right. The window that waits for the button is the same in every
  app that has one (Ember has a step of its own instead): "Press the button you use to confirm", "Then choose the letter on
  it.", and "Cancel". It has no hints: A and B are both the answer, so "Cancel" has no
  focus and works by touch, and Start cancels with a controller. In the question for the letter, a lit ember stands on the current one and a coal on the other.
- **Tasks inside a setup step** (keys, firmware, a folder: `FireOptionCard` with `task`) are coals until they are done (also "Choose a folder" in Cauldron, in the last step too),
  then lit embers. The next one to do has brighter text than the others, never a ring: only the focus has a ring.
  An alternative beside the tasks ("Use root instead") is as dim, with no ember (`FireOptionCard(quiet = true)`). Ember's
  first step asks which button confirms with the first press, unless Hearth's button layout already says so; its text says so, and no
  hint repeats it. The press goes on to the next step, and Next is there for a finger only. On a narrow screen without a controller this step is left out. A step whose content may not fit scrolls that
  content, not the words above it, as in Hearth (a `Column(Modifier.weight(1f, fill = false).verticalScroll(…))` in it).
- **Two cards in a row are equally high,** also when only one of them needs more lines.
- **What the setup does with a choice** (every app that has the step):
  - *A question that is answered shows its answer.* After choosing between two Hearth folders the card says "Hearth folder
    chosen", "On internal storage. Press to change", and the focus goes on to Next. After "Not now" it keeps asking. The
    other folder is still there, so finding two is no reason to ask again.
  - *Restoring a backup never ends the setup.* The setup goes on with its next step. When the step with the backup still has
    something to set, it stays on that step. The focus then stands on what comes next, never on nothing and never on the
    backup's card again. The folder of the games chosen in the setup stays, and what the backup knows about the games moves
    over to it; the backup's folder counts only when none was chosen.
  - *What was set by hand in this setup stays* when a backup is restored: Match Hearth, "Use Hearth's button layout" and the
    confirm button. Learning the confirm button by hand also keeps "Use Hearth's button layout" off. Whatever nobody touched
    comes from the backup.
  - *Artwork is fetched at the end,* with the last button, not on the way and not when a key is entered: then the keys are
    in and the backup is restored. The Artwork step says so under the key: "Hearth gets missing artwork after the setup"
    (each app with its own name), with "From your backup" before it when the key came with one. "Get artwork for new games" off means nothing is fetched.
  - *A picture whose file is gone is missing.* A backup knows where the pictures were, not the pictures. That goes for
    covers, backgrounds, logos and wide covers. Pictures that are there stay. Restoring later, in the settings, starts
    the same search.
- **Tours:** a solid card beside the item, with a hole 12 larger than the item. Only where the tour explains a row of a list,
  the hole is 2 larger instead of 12, so it doesn't reach into the next row (`FireTourSpec.HOLE_ROW`). The list itself and its focus stay as they are.
  The real focus sits on the card's
  button, so the veil draws the focus glow and a thin ring (1.5) round the item, only outside its edge, as Hearth's tour
  does (`FireTourVeil`; several items at once with its list form). The hole always takes the **whole** element the step names (the outermost focusable item, with its
  grow): never a part inside it, such as one key of the edit tools or the left half of the Continue card. With a strip of
  buttons it goes around the buttons, not the empty strip, with the same air on every side and clear of the screen edge.
  Next to a web page (Wildfire) the hole ends at the page's edge, and a lit page gets no 12 at all: a white page would shine
  through as a bright sliver or light up the hints. The matching button in the hint bar glows too. Start only ends the tour, on every card, in every app;
  the page behind never gets that press, and with a controller every card shows the hint "Start Skip tour", the first card too, in
  the bar or on the card, except a last card whose button only ends the tour. Start still ends it there. Where "Start Skip tour" stands, there is no button "Skip tour": never both.
  "Back" and "Skip tour" are quiet buttons (`Quiet`). A card that explains the menu says "After the tour,
  Start opens the menu", never only "Start opens the menu". By touch every card has the button "Skip tour" where that hint isn't shown, except a last card with a button that only ends the
  tour ("Start playing"). Where every button also starts something, it stays. The buttons stand in this order: "Back",
  "Skip tour", and "Next" at the far right. The button and the hint for A say "Next", also on the first card; only a last card names what A
  does there, such as "Start playing". The card is 400 wide. Three buttons on a narrow card
  stand in two lines: "Back" and "Skip tour" in the first, "Next" alone in the second, at the right.
  **Nothing behind a tour can be pressed or scrolled,** by finger or with a controller (`FireTourVeil` takes every finger, so the card and a bar whose hints work stand above it).
  **Where the card has no room,** in this order: the page scrolls; the card stands beside, above or below its item; it gets narrower, down to 300; its text gets shorter. Only then it
  points at a neighbour of the same kind. It never covers what it marks. What Paul decided otherwise stands under "Decided exceptions".
  A tour page that explains with a large picture instead of a
  hole (Ember's handheld) has, on a short screen like the G2's, a card in one row across the top instead: the title,
  Skip tour and Next, so the picture and its labels keep their full size.
- **Splash:** the same frame in Hearth, Cauldron, Wildfire, Skewer, Woodpile and Roost (Ember has none): 5.2 seconds, the theme's background with the warm light,
  the logo 210 wide, the name 32 in the serif, "by Rob's Retro Room" 12 under it, the same fade in and out. Each app
  keeps its own logo animation inside that frame. A tap skips it. The splash plays each time the setup is finished, also after "Run the setup again" in Settings. Not when the setup is left early,
  and not without animations. In Roost only when "Try it now" has worked.
- **Android's start screen** (the window Android shows while an app loads): Firelight's background, never grey. It shows the app's logo,
  or no logo where the app's own splash follows on every start (Cauldron, Skewer). It follows the theme chosen in the app
  (`setSplashScreenTheme`): dark brown, black on AMOLED, light with a dark logo on Light.
- **The way back out of a game** (Cauldron's pause menu, Skewer's quick menu) goes to where it was started: "Back to
  Hearth" with Hearth's logo, else "Back to library" with the books (`FireIcons.library`).
- **Handover:** Hearth's and Cauldron's Starting screens are laid out the same on the same background; only the logo
  changes, and Cauldron's loading line appears under it: `loading = true`, a line with a light moving along it and no
  fill level, because cores and games don't report how far they are (never a made-up fill); a plain line without animations. Cauldron passes its moving logo to `FireStarting` as `mark`, in
  both places it shows the screen (while it finds the game, and while the game loads). Hearth sends along what it needs, so
  Cauldron doesn't have to ask or guess: `title` (the game's name as Hearth shows it), `hearthMode` (`light`, `dark` or
  `amoled`) and `hearthAccentBase` (`#AARRGGBB`), from which `firePal(mode, accent)` gives the very same colours, and
  `hearthVolume`. An older Hearth sends only the five colours `hearthBg` … `hearthDark`. Hearth's Starting screen stays until the other app covers
  it, however long that takes, or until Hearth is in front again, so the screen behind it does not flash in between. Only
  when nothing opens within 2.5 seconds does it go by itself.
- **Handover to Skewer:** Skewer also opens on Hearth's exact Starting picture (`FireStarting`, `FireApp.Hearth`), at
  Hearth's text size (font scale 1.0) and in Hearth's colours until the game shows, also with Match Hearth off. Hearth sends
  the same `title`, `hearthMode`, `hearthAccentBase` and `hearthVolume`. Unlike with Cauldron, the words move: the arch
  fades, the flame grows into Skewer's fire, and "Starting" and the title slide down with it. The game's cover drops in, the
  skewer comes through from both sides and tilts. It ends on Skewer's own start screen after about 1.9 s. The game never
  waits for the animation; without animations the end picture shows at once. No launch window or slide shows between the
  apps. Skewer's answer is one short sound as the skewer lands (1.45 s): a small wooden knock, then a soft sizzle, at
  `hearthVolume`. It is one of Skewer's own sounds, not in `FireSounds.kt`, because no other app plays it.
- **Handover from Roost:** Hearth starts the game for Roost and tells Cauldron and Skewer so: `hearthStart` = `roost`, and as addresses to
  read, with the right to read them, `hearthCover` and `hearthArt` where there is one; `title`, `hearthMode`, `hearthAccentBase` and
  `hearthVolume` as always. Roost, Cauldron and Skewer then show the same screen, `FireStartingCard`: the lockscreen's card in the
  middle on the softly blurred artwork, else the blurred cover, else the warm room, with "STARTING" and the loading line. Nothing moves
  when one app takes over from the other: no logo, no sound of the app, no slide. When the game shows, the card fades over it in a
  quarter of a second, at once without animations. What Skewer has to say while it takes long stands as a quiet line under the card.
  A start that fails shows the app's usual message. **Nothing shows between the apps:** Roost keeps its card over everything until the other app
  says that the card stands on the game's own screen, or that the start failed (`FireGameCardSpec.SHOWS`, sent to Roost's package alone),
  5 seconds at most, and its watcher runs as long. The app says so only when Android's own change between the two windows is over, 600 milliseconds after its card is there at the latest: until then the
  picture could go dark for a moment. Hearth tells Roost whether the app shows the card (`card`); with any other app Roost's card
  goes as soon as something else is in front. Hearth's small screen that starts the game shows none of Android's bars. The line under the
  card comes only after 1.5 seconds (`NOTE_MS`). The black at a game's own beginning stays: nothing ever lies over a running game. An app that doesn't know `hearthStart` shows Hearth's picture as before, and a
  start from Hearth itself stays as it is.
- **Tiles with an icon or a picture** (`FireIconTile`: apps, running apps, sites): the picture on top on its own
  background, a quiet bar with the name below. Focused, only the bar flips. A one-colour icon beside the name flips with
  the text (`fireLightOutline` tells it); coloured icons stay as they are.
- **The quick menu's symbol** (`FireIcons.quickMenu`, a screen with the panel open) always means the quick menu, and
  nothing else uses it. The sliders are for settings.
- **Each button has one job.** X (or holding) is for the focused game, platform or file. Start is for the library or folder and the app. Select is only in Hearth and
  Wildfire: for the device, and in Wildfire also for the page and the browser. In a Skewer game, the quick menu is for the running game. Settings is for what is set
  once. In Wildfire, X stays Address and Start stays Tabs.
- **An action leaves a menu only if it has another place in every form:** sideways, upright, 4:3, with a controller and by touch. That place is a button
  or a tile on the same screen, another menu, the game's page, or Settings.
- **The tiles of a quick menu** are 74 high (`fireTileHeight()`, higher only with larger letters). A long name takes two lines.
- **Quick menus:** a tab that can't work isn't there, and L1 and R1 skip it: Notifications without access, Running apps without root, "This page" on
  the start page. A tab that is only empty stays. If a tab goes away while it is open, the menu moves to Quick settings and
  the focus stays in the menu. Hearth has Quick settings, Running apps, Activity and Notifications. Wildfire has This page, Wildfire (a tree with a flame), Quick
  settings and Notifications. Hearth's opens on Quick settings. Wildfire's opens on a page on "This page" with the focus on Reload, on the start page on "Wildfire" with the focus on Settings.
- **What a quick menu says and does,** in Hearth, Wildfire and Skewer: L1 and R1 switch the tabs, and the hints show it. B goes
  first to the tab that is open, so the focus never lands on another one, and from there it closes; Select closes at once.
  The hint for B says so: "Back" on a row, "Close" on the tabs. The
  line under a title says something useful (the battery, the game, the page), never where the menu was opened from. The first
  focus is on something that does something, never on a card that is only read. The game's name is the title where the tab is
  about a game. What is used most comes first, the way into the app's settings last. In Wildfire "Settings" is the first row of the tab "Wildfire". The same names as in Settings and in the
  other apps: "Rotation lock" (On, Off), "Resume", "Screenshot". The same tab has the same icon in every app: two switches for Quick settings
  (`switches`), a pulse for Activity (`pulse`). The clock (`activity`) means time and history.
- **A short choice inside a row** ("Auto", "On", "Off") turns with the focus like the rest of the row: without it the chosen part is
  the text's colour at 20 % on a track at 7 %, with it the chosen part is `onFocus` with `focusFill` words on a track of
  `onFocus` at 10 %. The chosen part never takes the accent: there it would mean "on".
- **Left and right never change a locked row of a quick menu.** A slider and a choice of three or more are locked at first:
  left and right move the focus as everywhere else. A unlocks the row, then left and right change it, up and down stay in
  the row, A keeps it and B puts the old value back. A slider shows its effect at once. A choice of three or more counts only
  with the second A, so nothing in between is switched on the way. While it is unlocked the slider has a handle,
  the chosen part of a choice has a ring, "A to confirm" stands in the row, and the hints say Change, Confirm and Cancel. A
  row with two options, also a switch, changes directly with A. A finger always changes the value directly. (This is not
  the lock of a row that Hearth sets.)
- **What throws away what the player did asks first or can be taken back.** Restarting a game asks, with the focus on Cancel, and
  offers to save first where the app itself can save (Skewer can't: only the game can). Loading a save and saving over one can be
  undone for a few seconds. Such a button never stands beside the one that is used most.
- **The quick menu moves** (`FireQuickSlide`, `FireQuickMotion`, `fireQuickPlace`): it slides in from the right, or from below
  held upright, in about a quarter of a second, and out the same way; the dark behind it fades along. A finger can pull it
  shut by its outer edge (`FireQuickGrip`: a faint handle 3 by 36, the text colour at 20 %, 45 % while held) and, held
  upright, by the row of tabs (`fireQuickPull`). Let go past a third of the way, or with a quick flick, it closes, else it
  slides back. Never by the inside: sliders go sideways and lists up and down there. **The focus goes in only when the
  menu is fully open and back only when it is fully closed.** On the way buttons do nothing, but Select or B turns it
  around. An entry that leads to another screen closes it at once. Hearth and Wildfire work the same.
  The handle stands 11 from the edge (12 held upright), and the content has the same room on both sides held sideways: 18 from the handle to
  the cards and 18 from the cards to a bar of round tabs beside them (`FireQuickSpec.ROOM`, `CONTENT_START`). Held
  upright the round tabs start 31 below the panel's top edge (`TABS_TOP`).
- **The two ways out of a game** in Skewer's quick menu, tab Game, stand side by side in a last line that doesn't scroll, under a thin line:
  "Back to Hearth" (or "Back to library"), which loses nothing, and the red "Stop" with `FireIcons.stop`. So both are always in sight. The menu opens on
  Resume; up from there goes to "Back to Hearth", right from it to "Stop", which still asks first.
- **Skewer's own parts.** A build is shown with Skewer's logo: `FireSkewerProgress` large, and `FireSkewerPiece` as the sign
  of each step in the list beside it. A step still to come is an outline in the coal's colour, the running one fills from
  below in the ember, a finished one has the logo's colour. The flame moves only while a build runs, with animations on. In
  "Go back to a save" the skewer stands beside the list (`fireSkewerRail`), one piece for each save, the chosen one in the
  ember; the button to go back stands inside the chosen row. The Building card shows Skewer's logo in place of a line icon.
  These are Skewer's alone (Paul's decision): no other app uses them.
- **App icons:** each cream logo on a flat tile in the app's own colour, one plain colour without a darker top or a
  light from below: Hearth orange `#D4550A`, Skewer dark gold `#B07A00`, Woodpile green
  `#2C8025`, Cauldron teal `#007974`, Roost blue `#1D60BC`, Wildfire violet `#8A2AAA`, Ember red `#B5022E`, all about equally
  bright and strong, whatever accent is chosen. The logo fills about two thirds of the visible tile and
  stays inside Android's safe circle (66 of 108). Plus a one-colour version for Android's themed icons. An app that also
  carries ready-made pictures of its icon (`mipmap-*dpi`) renews them with every change of the icon: some file managers show
  those for an APK.

## Roost, the lockscreen

Roost is a lockscreen for rooted handhelds. It uses the kit like every other app; this section holds what only a lockscreen needs. Its
logo, clock, card and hints are in `FireRoost.kt`.

- **What is on it:** the rooster at the top left; the date and the time in the lower left; at the lower right the game played last, when
  Hearth names one; in the bar "Hold to unlock" and, with a game, "Hold to play". No app's own button, no Start menu, no search.
- **The time** in words (72, up to three lines) or in numbers (140), on narrow screens 48 and 96 (`FireClock`). In words, exactly on five
  minutes "Quarter to ten"; one or two minutes later "Just past quarter to ten"; three or four later "Nearly ten to ten"; on the full
  hour "Ten o'clock", near it without "o'clock": "Just past ten". With words the header shows the exact time and the battery at the right,
  with numbers only the battery, so the time is never there twice.
- **"Artwork of the last game"** (from the version after 0.3.0-rc32 on), off at first, puts the game's background from Hearth behind the lockscreen, with the same blur and veil as a picture of one's own.
  Without artwork the own picture shows, else the theme's background. Roost keeps a copy, made when the game changes, so the lockscreen never waits for it. Picture: `mockups/29-last-artwork-and-match-hearth.jpg`.
- **Holding a button** (`FireHoldHint`): an accent ring goes round the key, 52 across and 3 thick, full after 0.9 seconds and empty again in
  0.3. The word stands 12 from the key, held or not, so nothing moves. A finger on the hint does the same. The app counts by the clock,
  never by frames: right after waking a full hold would count as too short. A short pause of the window doesn't end a hold. Without
  animations the ring still fills, because it says how long to hold; everything else changes at once. Other apps hold a button like this only
  where a press by mistake would do harm, and Paul is asked first.
- **A game's app is still open** when the screen goes off: the card says "STILL RUNNING" in place of "LAST PLAYED" (`stillRunning`), without the line of when it was played. X
  and its hint are hidden, so nothing unsaved gets lost, and holding A goes back to that app. Roost only knows that an app Hearth starts games with is open, not which game is in it.
- **Light while holding:** the warm light rises for A, the game's own colours for X (`FireHoldLight`), and the rooster wakes.
- **Only a press that begins on the lockscreen counts there,** and the press that unlocks never reaches the app behind it: Roost leaves only
  when the button is let go.
- **Starting the last game:** the card glides to the middle in half a second, grows to 1.4 and says "STARTING"; from there on see "Handover
  from Roost". Hearth starts the game, so the emulator, the play time and "last played" are Hearth's own.
- **Button combination:** 4 to 8 presses of the D-pad, A, B, X, Y, L1, R1, L2 and R2, kept by the button's place, not its letter. One ember of
  14 for each press (`FirePressEmbers`); it never shows which button it was. No focus shows while it is entered, because every button
  belongs to it; what comes next stands under the embers ("At least 2 more", "Press Start to confirm"). To set it, Start confirms and it is entered
  twice. To unlock, the last press is enough, and a wrong one clears itself. Holding B starts over, or leaves when nothing is entered; Select
  leaves too. The settings card and its page are both called "Combination".
- **A message on the lockscreen** ("The game didn't open") stands in the free left half of the bar, so it covers neither the time nor the
  card; on narrow screens under the header.
- **A picture of one's own** is named as in Hearth ("Choose an image", "Remove image", "Background blur"), in the group "Background" on the page
  Lockscreen.
- **Settings:** its own pages are Lockscreen, Combination and Hearth, then the shared three. Roost opens on its settings, so its tour has
  five steps: the first has no hole and says how to unlock, the others point at the cards Lockscreen, Combination, Hearth and System.
- **Nobody is ever locked out.** Android's own lockscreen is only turned off after "Try it now" has worked, and comes back when Roost is turned
  off. With an Android PIN Roost stays off. What Roost blocks while it is locked (which buttons, is decided in Roost's chat) is watched by
  something outside Roost: when Roost hangs, crashes, loses root or is turned off, everything is free again within seconds. The power menu always
  works. After five wrong tries "Forgot your combination?" appears; ten minutes later, with the screen on, Roost unlocks and removes it.
- **An app that turns itself off** says so: a notification with the reason and what it put back, and the same reason in its settings.
- **Sounds:** `Select` when it unlocks, `Notify` for a wrong combination, `Launch` once for a game. None on waking, and none for each press of the
  combination, so nobody can listen to it.

## The Firelight alphas

The separate alpha apps (version 0.2.9.9, packages ending in `.firelight`) were for the time of the move. Hearth, Cauldron, Ember
and Wildfire can still build them (`-Pfirelight=true`); they are never released. What people test are the test versions ("rc").

## Android versions

Hearth, Cauldron, Wildfire, Skewer, Woodpile and Roost need Android 12 (minSdk 31); Ember stays on Android 8 (minSdk 26) and never uses glass.
`NewApi` is fatal in lint in Hearth, Cauldron and Wildfire: a call to anything newer stops the build.

## The same everywhere

Eight rules for every screen. Each app checks its own screens against them.

1. **Overlays stop above the hint bar.** Menus, sheets, side panels and dialogs never run under it; when they are
   higher than the room, they scroll inside.
2. **One look per element.** The favourite star, a text field, a progress line, a dialog's buttons: each looks the
   same on every screen of an app and in every app (Hearth's look). No second version for one screen.
3. **Icons in every row or in none.** Within one list or menu, either every row has an icon or no row has one.
4. **Titles in the serif.** Screen titles, panel and dialog titles, and a game's name where it is the title (the game
   page, Showcase, the game menu, the Continue card, the focused row of a list) are in the serif; never the plain font.
   The other rows of a list and the names in search results stay in the plain font, as in Hearth's list view.
5. **Scrolling lists are clipped and faded.** A list that scrolls is cut off at its panel's edge with a soft fade
   (`fireSideFade` for a row that scrolls sideways), never hard and never over other parts of the screen. The row with the focus
   always stands clear of the fade: 26 of room above and below it (`FireSpec.LIST_AIR`) while more of the list lies there.
   `fireListFade` takes the state of every kind of list. A list only scrolls when the row with the focus would not stand clear,
   never a little with every step. A list that scrolls also leaves room at its sides for the focus to grow and glow (12).
6. **Hint keys can be tapped, never focused,** in the bar and beside tab rows: see "Screen layout", 3.
7. **Cover corners** (Hearth and Cauldron): 14 in the grid, held sideways in Showcase and on the Continue card
   (`FireCover`'s own); 22 for the one big cover held upright (Showcase, the game page); 18 for the big cover beside the
   list; 6 for the small covers of the list on a phone; 8 for search results and other small covers beside text.
8. **The favourite star and "Last played"**, on every cover of both apps: the star always at the top right, 18 big
   and 8 from the edges (`pal.star`, the same with every theme and accent); the "Last played" chip always at the
   bottom left, 8 from the edges. Never both in one corner, never the star inside the chip. The last-played game held
   sideways in Showcase is Hearth's wide card with both on it.

## Shared parts

Decided for every app. Mockups: the canvas section "The parts every app shares".

- **Dialogs:** one solid card in the middle, as Hearth's: at most 520 wide (640 for long texts and for
  choices with long rows, 720 for the cover picker; `FireDialogSpec`), never taller than the screen (the content scrolls
  inside), 22 of padding, `scrim` behind it; a small menu that opens beside its item (a game's menu) dims about half as
  much (`FireScrim(light = true)`). Serif title 24, one or two lines of
  text, buttons at the bottom right: Cancel first, then the main action in the accent. **On a window, a tour's card or a tip, no button has the glass look.**
  The main action has the accent (`Accent`). Every other button is quiet (`Quiet`), whatever it says ("Cancel", "Not now", "Later"), also one that stands alone and
  only closes the window: Close, Cancel, OK, Hide. "Done" in a window that sets something is the main action. Each app has a test for this. Glass is for pages and the
  setup. Only the red button that switches the device off is different. B always cancels. Focus starts
  on the main action, and on Cancel when the action deletes something, or when the text has to be read first (something
  from the internet). The window of an update is the exception: its focus starts on "Update", because nothing is lost by updating and Android asks again.
  **What deletes or replaces something for good** has the accent too, with the focus on Cancel: one rule without exceptions. Red stays for switching the device off. Dialogs are solid everywhere; only a window that is just a list to choose from is glass with "See-through menus" on. No signs in a button's text (no check mark). A dialog without a main
  action has no button in the accent, and a button that deletes something on the side stays quiet.
- **Choosing artwork** (Hearth and Cauldron, "Artwork for <game>"): the window opens on the tab "In use", with the cover, the wide
  cover, the background and the logo side by side (two by two on a phone held upright) and "None yet" for a missing one; A
  opens that kind's tab. L1 and R1 switch its tabs from anywhere in the window, round and round, with the quiet badges at both
  ends; the focus goes to the first picture, or stays on the tab while the list is loading. The sources have no button of their
  own. The window stays open after a choice, so all four are set in one go; only Done or B closes it. The
  picture in use always stands first, with a check mark (`FirePictureTile`), with every source, every time the window opens and
  wherever it came from (uploaded, another source, from before); it is not in the list a second time. While the window is open
  the order doesn't jump. The focus is only the frame; "Saving…" lies over a new one until it is there. An ember behind each kind
  is lit when it has a picture. What was replaced is deleted only when the window closes, so a choice can be taken back.
  Upload and Remove keep it open too. The buttons are below the pictures, Done on the accent.
- **Artwork and details, the same words in Hearth and Cauldron:** "Artwork" always means pictures (cover, wide cover,
  background, logo), "Details" always text (release date, genre, developer, publisher, description). Neither brings the other
  along. Always "Get", never "Fetch", "Resync" or "Scrape".
  - *Settings, Artwork:* ARTWORK with "Get artwork for new games" (a switch), "Get missing artwork", "Preferred source" and "Try the
    other sources too" (a switch); DETAILS with "Get details for new games" (a switch), "Get missing details" and "Sources for
    details" (only read); AGAIN with "Replace artwork and details" (artwork, details or both, and for which platforms); ACCOUNTS
    AND KEYS last: one row that opens a window, with a row for each part of each key, the same eight in both apps and in the setup. A key's line says where to get it.
  - *New games* get all four kinds of artwork, but only games added from then on: an update starts no search through the whole
    library by itself. For games that are there already there is "Get missing artwork".
  - *One game* (its menu): "Change artwork", "Download again" and "Change name". *One platform* (its page): "Get missing artwork",
    "Get missing details" and "Download again". "Download again" asks for artwork, details or both. In a game's menu the line below it says
    "Replaces artwork, details or both", on a platform's page "Artwork & details" stands at its right.
    For a platform the pictures the player chose or uploaded stay; for one game they are replaced, and the choice says so first:
    "Replaces the pictures you chose yourself too". The message is "Artwork and details updated", or only the one that was asked for.
  - An update never changes what is switched on: where one old switch did both, it sets both new ones at first.
- **Pictures are never lost** (Hearth and Cauldron: covers, backgrounds, logos, wide covers). How it is built is each app's
  own; these rules are the same:
  - *Replacing:* download to a temporary file, check that it is a picture, rename it, note its new place, save that, and
    only then delete the old file. A search changes only the kinds it found something for, on what is noted now and not on
    what was noted when it began, and there is one search per game at a time.
  - *Checking:* at every start what is noted is compared with the files. When an entry is lost and its file is still there,
    it is linked again without the internet. The file's name says game, kind and time; that needs a name for the game that
    never changes (a code of its path), not a number a database gives out again. A picture the player removed stays removed.
  - *Fetching again:* what is really gone is fetched by itself, each kind on its own, unless "Get artwork for new games" is
    off. The search waits for the internet and is finished only when a source has answered; "no answer" is not "nothing
    found" and is tried again.
  - *Saving:* one writer at a time, to a temporary file that is flushed to the disk and then renamed. The last good copy
    stays beside it and is read when the file is broken. A broken file is never taken for an empty library.
  - *A short log* says when a picture was saved, replaced, linked again, lost or removed, and why, without web addresses (they
    can hold a login). It is part of the log the player can copy.
  - *Learned while building it in Hearth* (`Pictures.kt`, `Store.kt`, `AppViewModel.kt`, tests in `PicturesTest.kt`; not
    kit files, every app builds its own):
    1. Flush the picture file itself to the disk before renaming it, not only the library file. Otherwise it can be there
       but empty after the device suddenly goes off (the likely cause of Hearth's lost pictures, not proven).
    2. "The file exists" is not enough: an empty file, or one with only zeros, counts as gone.
    3. Check by its first bytes that a download is a picture. An error page is not one.
    4. "This source has nothing for this platform" is an answer; "no connection" is not. If a source could only be asked
       for some of the kinds, the missing ones stay open.
    5. Remember for each game which kinds the player removed. They don't come back by themselves; choosing a picture or
       fetching the artwork again by hand does.
    6. If the player chooses or removes a picture while a search is running, the player's choice counts.
    7. If every source answered and none has the picture, drop the entry, so it isn't searched for at every start.
- **Pickers:** a dialog with list rows (`Dense` focus) and a lit ember on the current choice and coals on
  the others; no embers where nothing is current (the days of a backup). A high window ends below the time. The focus starts on the current one. Where choosing closes the window, it has no buttons. Where several can be chosen,
  every row has a lit ember or a coal, A changes it and the dialog stays open, with Cancel and Done (also Start) and the
  number selected beside them.
- **Marking several** in a list (files, games): in place of the icon stands a lit ember when marked and a coal when not. No fill
  behind the row. Names that aren't marked are in `sub`; the focus looks as always. Pictures keep the check mark.
- **Start menus have this order:** Settings, View, Sort by, Look for new games, Platform settings, Add platform, then what is only there in some cases. A row
  that does nothing there is left out: "Sort by" is missing where the order is fixed (Favorites and Recent in Hearth, Recent in Cauldron and Skewer). "View" opens a window; in Woodpile it has only List and Pictures and switches at once. The ways to sort games are called
  "A to Z", "Last played" and "Most played" (icon `sortBy`); in Skewer "Last played", "A to Z", "Recently added" and "Play time". Woodpile keeps its own for files
  ("Newest first", "Oldest first", "By name", "Biggest first").
- **B always goes back,** also while artwork is searched; "Stop" is behind the sign in the header for a finger, and in the menu.
- **Look for new games** (icon `lookForGames`) is the one name for scanning in Hearth, Cauldron and Skewer, in every button, row and text, never "Rescan" or "Scan again". In Hearth it scans
  everything on Home, in Recent and in Favorites, and in a platform only that one. Cauldron and Skewer always scan everything.
- **X on a game, in Hearth and Cauldron:** "How it plays" and "Artwork and details" open small windows, with the game's name below the title. B goes back to the menu, on the row it came from. After
  everything that is opened from a small window, it is back, on the same row, except after what starts a game (Hearth's "Launch method") or another app. If "How it plays" would hold only one
  row, that row stands in the menu itself. Favorite shows On or Off and leaves the menu open. When the game has left the list, the focus goes to the game that
  took its place, else to the one before it, else to the tab.
- **X on a game, in Skewer's library** and its search: "Game page" is the second row whenever A does something else than open that page. On the page held
  sideways X holds only what has no tile and no button there, so not Play and Favorite; when that is nothing, X and its hint are gone.
- **View (Hearth, Cauldron, Skewer):** the second row of the Start menu, below "Settings", and the first row in Settings, Library.
  It shows the current view and opens a window with Grid, List and Showcase (in Hearth also Cards), with a lit ember on the
  current one and coals on the others (`FireViewWindow`; words and icons from `FireView`). It has no buttons: choosing closes it, and
  so do B, Back and a tap beside it. The bottom bar has no button for it.
- **The buttons of a window are never squashed.** They always have their full height (`FireDialogCard` measures them first). What
  stands above them gives way and scrolls, with the soft fade: `weight(1f, fill = false)`, never a guessed height for the list.
- **Two tests in every app** guard this: (1) every window opens on the smallest screen, and every button in it has its full height;
  (2) every list that scrolls in the source has a fade, or stands on a short list of exceptions, each with its reason.
- **A value on a bar** (Sound volume, Background blur): one window in every app, the kit's `FireSliderDialog`: the title, the bar with the value beside it, "Cancel" and "Done". The
  focus starts on the bar. Left and right change the value and stay there, A is Done, Cancel and B bring the old value back (`fireSliderHints`). The effect is seen or heard at
  once, also under a finger; a finger hears one sound when it lets go. At 0 it says "Off". Sliders inside a row are only for places where the effect stands beside
  them (Skewer's touch controls and Mii editor).
- **Text:** the shared keys (below). A field shows a 2 accent caret, also while the focus is on the app's own keys (`typing`). The focus
  starts on Q, as in the search. A text longer than the field then shows its end, with a soft fade at the left.
  *A text of several lines* (notes, a list of settings) has a higher field (`FireLinesField`): long lines wrap, it scrolls
  along with the caret and fades out softly where more follows. Only there the keys have "Enter", beside the last symbols
  (`FireKeyGrid(enter = true)`), and a real keyboard's Enter makes a new line. Start stays "Done". L2 and R2 move the caret,
  and a finger puts it where it taps. A long text without line breaks (a launch command) uses the same field without Enter.
- **Messages at the bottom:** always `FireMessage`, never Android's own grey ones. One line, two on a narrow screen, on a solid pill, centred, 12 above
  whatever bar is there, 3 seconds, never takes focus, only one at a time (a new one replaces the old). A lit ember for what is done, a coal for
  what failed, nothing where it only explains. One that says what to do may stay for 5 seconds. Never a raw error: it says what to do instead,
  and the raw text goes into the log. Never show one right before another app takes over the screen: nobody can read it.
- **A message to finish a step** (`FireKeyMessage`): the same pill with the accent ring and the focus glow round it, and
  the button drawn inside the text as the hint bar's light key, compact. One line, centred, 12 above the hint bar, never
  takes focus. It is the message for closing an app, see the next point.
- **Closing an app:** B and Android's back (gesture or button) always do the same and go back one step. An app that is closed with B leaves only when B is let go,
  and an app counts B only when the press began in it. So one press never does something in two apps. Going back one step holds in Wildfire too, also while
  a page loads: the hint is always "B Back", and loading is stopped in the quick menu, first tile, or by touch with the button for it.
  - Cauldron, Skewer, Woodpile and Wildfire ask before they close: on the first screen, on the first page of any tab in Wildfire, and on the
    setup's first step at the very first start.
  - The first press shows a message for 3 seconds: after B "Press [B] again to close Cauldron", with the printed letter; after Android's back
    "Go back again to close Cauldron". A second press of either kind in that time closes the app. Any other press or tap takes the message away.
  - *Closing* only leaves the app. Tabs, downloads, copying and builds carry on as with Home, and nothing is deleted.
  - *Opened by another app* means with a link or a file. While that page or file is open and no step is left, the first press goes back to
    that app, without a message. A start from Hearth or the home screen doesn't count. Home and Return to Hearth leave without the message.
  - Hearth never closes. Ember's and Roost's settings close at once.
  - Each app tests B and Android's back (press and release of `KEYCODE_BACK`).
- **The settings open on the card of the page that was open last,** also when L1 or R1 or a tap on a tab led to that page. The same card has
  the focus when B goes from a page back to the cards. On the cards, L1 and R1 both open that page. The app remembers it until it is fully
  closed, also when its settings are closed in between; after a new start it is the first card. Opening a page directly from somewhere else
  counts too. A card and its page have the same name. A page itself opens with the focus on its first row. The one exception is a result of the search in the settings: the page
  opens with the focus on the row that was found, scrolled into view. Back from a window or from a page inside a page, the focus is on the row that
  was left.
- **A tip** stands 12 above the bar, at most 640 wide, solid, with "Later" and one main button. The page's hints stay.
- **Work that is counted, and a download** (from the version after 0.3.0-rc32 on): one small sign with one fixed place, the same on every page of every app: a breathing ember and the percent ("43%"). While the size isn't known, the ember alone. It never stands in a row with a title, tabs or round
  buttons, and nothing in the header moves when it comes or goes. Pictures: `mockups/33-work-sign-one-place.jpg`, `mockups/34-work-sign-over-a-video.jpg`.
  - *Held upright,* by touch and with a controller: in the strip at the top, right after the time.
  - *On every other screen:* at the left of the bar, after the app's own button, or in its place where a page has none. Its room is kept all the time, so no hint moves when it comes or goes; on a square screen the hints stand closer together for it, 12 at least. Where the bar is too full for that, its room isn't kept, and a hint goes while the sign is there, in the usual order. From the moment the sign comes it takes the room of two digits, also as the ember alone: so the hints move once when the work starts and once when it is over, never in between.
    On a square screen the app's own button shows only its icon where its word would cost a hint, always, also while no work runs (`short` of `FireBarButton`).
  - *Over a picture or a video on the whole screen* (Woodpile): in a small dark pill under the header at the left. It comes and goes with the bars. Held upright it stands in the strip, as everywhere.
  - *Where a screen has neither strip nor bar* (square, 4:3 or another narrow shape, used only by touch): in the same pill at the bottom left, above the buttons, or in the corner on a page without them. A page that scrolls always has that much more room at its end. A page that never scrolls and has something in that corner shows no sign there.
  - *A game's page* (Hearth, Cauldron) shows the sign only held upright, in the strip. Sideways its words stand beside the hints, where the sign would be, so it has none there, and no room is kept for it.
  - *With a window open* it leaves the bar together with the app's own button, because the bar shows the window's hints then. With a menu open it stays, dimmed. In the strip it always stays.

  Where the app's own button already shows the work with its percent (Skewer's builds, Wildfire's downloads), there is no sign. No line and no card. It stays behind every window. A tap opens a small window that says what is going on ("Artwork 48 of 112"), with "Stop" and then "Close", which has the focus.
  Work that can't be stopped has only "Close". A controller stops it in the menu. Only where a page itself is loading and shows nothing yet stands the thin line (see "Loading").
- **Pictures and videos on the whole screen** (Woodpile) are always on black and in the Dark look, with glass on a dark shade. The bars go away by themselves, any button brings them back.
- **Loading:** a 3 high accent line under the header (a web page in Wildfire: see "Embers"). A whole-screen load shows the app's logo in `markDim` with
  "Loading…". No spinners.
- **Empty screens** (`FireStateScreen`, every empty page; only a small window keeps just a sentence): centred: an icon that fits the page, such as a trash can on the empty trash, else the app's logo; both dim and equally large
  (`FireDimIcon`, `FireDimMark`). Then a serif title, one sentence, and one button that fixes it (it takes focus, `Grow`), optionally a second one, never three (an error page may have a third, see below). The search
  pages keep the logo in every app.
  Favorites and Recent without a game say the same in Hearth and Skewer: "No favorites yet", "Press [Y] on a game to add it." with the printed
  letter, by touch "Hold a game, then tap Favorite." in both; "Nothing played yet", "Games you play show up here."
- **Errors:** the same layout, also with a fitting icon or the logo, never a coal. The title says what happened, the sentence what to do; buttons Try
  again and Back. The raw error only behind a third one, "Details". Never a stack trace on screen.
- **Search (Hearth, Cauldron, Skewer, Woodpile):** the field takes the header's place. Hearth's own keys, shared by all four:
  keys on the left, results beside them (below them on a screen held upright
  and below 600 wide, such as a square one: `fireSearchBelow`). On a low screen the row of rare signs goes and the keys get lower, so that three results stand below them in full
  (`fireSearchLow`, `fireSearchRows`, `fireSearchKeyHeight`). Wildfire uses Android's keyboard everywhere.
  Ember is for typing into web pages and other apps.
  - *Which keyboard.* Held upright, a finger gets Android's keyboard: when the search (or any other text field) was opened by
    touch, or when its field is touched, even if a controller is connected or built in. Opened with a controller's button, the
    app's own keys stand there, because Android's keyboard can't be used with a controller. Held sideways: the app's own keys,
    except on a narrow screen without a controller.
  - *The same in all four,* and in a search of the settings. The header: the round back arrow, the field, clock and battery; held upright the field is in the header too, without a title. The focus starts on Q.
    The results always stand in their box. While nothing is typed, or nothing is found, it shows the app's logo, a serif title and one sentence.
  - *On the keys:* L1 Shift, R1 Results, A Type, X Delete, Y Space, B Back, Select Clear. R1 is only there with results; Delete, Space and Clear only once something is typed. Shift is L1 on every page for typing.
  - *On a result:* A does the same as in the library, also with "Open game page first", and the hint says "Play" or "Open" to match. X opens the options, L1 goes back to the keys, B closes the search.
  - *Order:* names that begin with the typed letters come first, then the others, each from A to Z.
  - *Nothing found:* in the search for games, Hearth, Cauldron and Skewer say "No game has "zz" in its name." With Android's keyboard, before anything is typed, all
    three say "Type above. Results show up here."
  - Woodpile keeps its button for the place ("Everywhere") and its own words. When a search in one folder finds nothing, the box says "Nothing
    found", "Not in [folder]." and has the button "Search everywhere" below (`FireSearchButton`; where the words
    don't fit in one line it says "Everywhere"). The controller reaches it from the keys as it reaches a result: to the
    right, held upright downwards. R1 goes there too, and its hint says "Everywhere". After the press the focus goes to the first result; if
    there is none, back to the letter used last.
- **The Start menu, the menu on X, the small windows that open from those two and the quick menu have the same surface: solid, in the colour of a window.** Nothing shines through. The kit draws it (`FireMenuPanel`, `FirePopupMenu`, `FireDialogCard` with `glass`, `FireQuickPanel`; `fireFloat` for one an app draws itself).
- **"See-through menus"** in "Look and sound", right below the theme, off at first, makes these four blurred glass in the same colour: 82 % solid over the app's own screens, 90 % over a web page or a game (`LocalFireSeeThrough`, `FireStill.kt`). Hearth, Cauldron, Skewer, Wildfire and Woodpile have it. From the version after 0.3.0-rc32 on:
  While an app matches Hearth, Hearth's switch counts and the row says "Set in Hearth". Hearth hands it over as `seeThrough`, 0 or 1, beside the theme. An older Hearth without it: the app's own value. Picture: `mockups/29-last-artwork-and-match-hearth.jpg`, 3.
  A window that only offers a list to choose one thing from ("Sort by", "View") counts as such a small window wherever it opens, also from the settings. It is solid when it opens from a window with buttons, and so is "Which letter is on that button?". Everything about backups, restoring, deleting, moving and replacing
  is solid too, also when it is only a list ("Restore a backup").
  **Always solid:** questions, windows with buttons, with a bar for a value, or where one types or chooses pictures, messages, tours and everything on AMOLED. Where the app can't get a picture of what lies behind, the menu is solid too. The tabs, the round buttons and the app's button in the bar are glass over the background as before, with the switch on and off.
- **Start menus** open where they are opened from, at the bottom right: held sideways right above "Start Menu" in the hint
  bar, held upright right above the Menu button, 12 from it and in line with the right edge of the content. 360 wide, as
  high as the entries; a longer menu grows upwards, at most to the header, and ends within a row, right below its words, so it shows that it goes on (`FireMenuRows`). A row's value is quiet
  and stands at the right, never under the name (`FireMenuPanel` at the bottom end of that
  space). `FireMenuScrim` dims the rest and leaves "Start Menu" or the button lit, with a ring around the key or button.
  List rows with an icon. Start or B closes it.
- **Icons in rows** (menus, lists, settings), in every row or in none, have the colour of the row's words, and the accent's dark tone with the focus
  (`pal.onFocusAccent`), as `FireRow` draws them. They never have the accent colour without the focus.
- **A sheet over other apps** that lets touches through is made 20 % see-through by Android. One that has to hide what is behind it takes the
  touches itself, and must go by itself when the app hangs.
- **Closing by touch, without a crash:** never put the click that closes a dialog or menu on `FireScrim` with the
  dialog or menu inside it, nor on any box around `FireDialogCard` or `FireMenuPanel`. Both set a `paneTitle`, and
  Compose crashes with "merge function called on unmergeable property PaneTitle" (Hearth did, opening its Start menu).
  The clickable dimmed layer is a box of its own, behind the panel: `FireScrim(pal, Modifier.clickable(onClick =
  close))`, with the card or panel beside it in the same parent, not inside it.
- **Long-press:** each app keeps its own long-press and decides what is in its menu; where long-press already means
  something (Ember's accents, selecting text on a web page) it keeps that meaning. Where an app shows a menu, it uses
  the shared look: a small card, 300 wide, with the item's name, list rows with icons, focus on the first row. **The lower edge of the menu on X, also opened with a finger, is on the same line as the Start menu's, right above the bar, and a longer menu grows upwards from there.** One that is too high for the room below the header may reach over it, to 12 from the top or below the strip. Only when that isn't enough does it scroll.
  From side to side it stands beside the item; where there is no room for that (narrow screens), in the middle (`firePopupPlace`, `FireMenuSpec.LOW`). Picture: `mockups/37-both-menus-on-one-line.jpg`.
- **"Share" and "Open with"** have a window of their own (`FireShareCard`), because a controller can't choose anything in Android's popup. At the top stands what is shared, below a thin line the apps as tiles: each app's own coloured icon with its name under it. The app used last comes first and has the focus,
  and "Android's menu" comes last. Five in a row on 16:9, four on 4:3 and square, three on a phone upright. It has no buttons and counts as a list to choose from for "See-through menus".
  - *More rows than fit:* the list ends within a row, right below the first line of its names, with the soft edge over them, so the icons are whole and one sees that it goes on. Only where a single row fits it stays whole.
  - *Icons:* while an app matches Hearth, those of the icon pack Hearth uses. The entry's own stays without a pack, where the pack has none for the app, and where the entry has an icon of its own ("Copy to clipboard"), which says what it does. Hearth hands the pack over as `iconPack`, its package, empty without one, beside the theme. An older Hearth without it: no pack. Apart from this window only Hearth's own list of apps uses the pack.
  - *"Print"* stands there once, whatever print services are installed: the one used last, else Android's. The others are in "Android's menu".
  - *The kit's own icons,* a printer for "Print" and a small robot of our own with the Firelight flame for "Android's menu": lines in the accent, on the window's colour with a little of the text's in it, so they follow the theme and the accent. Never Android's own robot, which is Google's. Picture: `mockups/43-share.jpg`.
  - *Over a running game* (Skewer) it is the same window, solid, with its own hints. Picture: `mockups/44-skewer-share-over-a-game.jpg`.
- **Find bar (Wildfire):** in the frame, under the header, without a band or a line of its own, the same field as search, "3 of 12",
  up and down, Close.
- **A download looks the same in every app** (`FireDownloading`; on a settings row `FireSettingRow(download = …)`): the name
  and the line under it at the left, the percentage at the right ("52%", without a space), and under both a bar 4 high that
  fills in the accent. An icon or ember stands in front of all of it. While the size is not known there is no number and the
  bar's light moves across; without animations the bar stays empty, so it never looks finished. "Downloading" alone, without a bar, is never enough.
  Only the app's own button in the bottom bar is shorter: an ember and the percentage.
  - *The app's own update:* "Version 0.3.0 is available", under it "Downloading from GitHub". The number never stands in the name.
  - *Emulators and cores:* the name, under it "Downloading".
  - *Files a person downloads:* under the name the size too, "6.2 MB of 12 MB", or "6.2 MB so far" while the whole size is not known.
  - *Copying and moving files* (Woodpile): "Copying 12 of 340", under it "1.2 GB of 4 GB" and the name of the file. A single
    file has its name in the title: "Copying Speedrun.mp4". The bar and the percentage count the whole job, and are full only
    when the copies have been compared. "Stop" is always beside it.
  - *Not downloads,* and so not drawn like this: jobs that are counted ("12 of 340": the small sign, see "Work that is counted"),
    except copying and moving files in Woodpile,
    the start of a game, the loading of a web page, and Skewer's builds.
- **Downloads (Wildfire):** list rows, each running one drawn as above; a lit ember when done; a message when one
  finishes. A on one that runs is "Pause", on a paused or broken one "Continue", which goes on where it stopped. Where the server
  can't do that, the button says "Start again". After a lost connection it goes on by itself. X is "Remove", and asks first while the
  file isn't complete: "What is loaded so far is deleted". The line under a paused one: "Paused · 6.2 MB of 12 MB". A file
  counts as done only when its size is right. The list is still there after a restart.
- **Permissions:** first our own dialog says why (Not now, Continue), then Android asks, from every place that leads there; in the setup the step itself explains it, without a window. When the answer is no, the
  setting shows a coal, "Not allowed" and "Allow in Android settings". Their rows stand in the group "Access".
- **Touch controls (Cauldron, Skewer):** this is their name in every text, never "On-screen". In Cauldron shown only on touch,
  in one of three styles, one setting for all games (Settings › Controls › Touch controls › "Touch controls style", three `FireIconTile`s with previews, the name and a line under it at the left and a lit ember on the chosen one (`picked`), as in pickers; in the pause menu's Controls page a row with the
  usual choice dialog). The style changes only the look, never the positions or sizes set in the layout editor.
  - **Glass** (the default): dark warm glass, a soft edge, cream letters.
  - **Hint keys:** the hint bar's light keys with dark letters; a stick's base lighter than its knob.
  - **Outlined:** an even 2.5 line, see-through.

  The shapes are the same in all three: round face buttons (letters, numbers, roman numerals or the PlayStation
  shapes; layouts of 1, 2, 3, 4 and 6), pills for shoulders and triggers (L, R, L1, L2, R1, R2, Z, X1, X2, OPT 1, OPT 2,
  DIFF.A, DIFF.B), labelled pills for Select, Start and Reset, Coin with its icon, a round pause-menu button, a rounded
  D-pad with arrows whose pressed arm lights up, sticks as base and knob, N64's C-buttons as four small arrow buttons
  round a C, and round icon buttons (`FireIcons`) for the extras (microphone, close screen, keyboard). Pressed: cream
  (`focusFill`) with the focus glow in Glass and Outlined; dark brown with cream letters and the same glow in Hint keys,
  as the focus on the Light theme.
- **Ember's layers:** the same key grid on every layer. The layer's name stands in the bar with a lit ember; there are no tabs for layers. The keyboard is solid, never glass, and its bar has its own order and sizes.
- **Key popups** (Ember, only by touch): the letter, digit or symbol under the finger stands larger above its key until the
  finger lifts, on a lighter surface with a thin accent edge, never in the focus' light. At the sides it moves in; over the
  top row it reaches past the keyboard's edge, and the app behind neither moves nor loses its touches. Not on Shift, Space,
  Delete, Enter and the other keys that do something, and never in a password field. It goes when the accents of a held
  letter come. It comes and goes at once, without a movement. A switch "Key popups" in Settings, on by default.
- **Update** (every app but Ember, which has no internet access): one row under System, Updates does everything
  (`FireUpdateRow`). It says "Check for updates" with the installed version under it and "Up to date" at the right. When
  there is a new version, the same row says so with a lit ember. A opens a dialog with the new and the installed version, the
  first three points of the release text, one line each, and Later and Update (`FireUpdateDialog`). A warning before the
  points ("Make a backup first") stays as a line of its own. Later only closes it. The download runs in the row; a press on it then only says
  "Still downloading, 52%" (`fireStillDownloading`) and never opens the window again. When Android first wants "Install apps" allowed, the update goes on by itself after that. The window never opens by
  itself after "Check for updates". The row says "Version 0.3.0 is available", a message "Cauldron 0.3.0 is available". Pressing it
  always gets an answer, also when nothing is new or GitHub can't be reached. Under it: "Check automatically", "At most once a day" (on, at the
  start or when the app comes back), "Include pre-releases", "Test versions count too" and "What changed"
  (`FireUpdateWords`). "Include pre-releases" is off at first, but on while the installed version is a test version itself; once the
  player has set the switch, that choice counts. **The highest version counts,** never the first one in GitHub's list: that list
  puts rc9 before rc10 of the same day. The same when Hearth installs Cauldron or Skewer. A test in every app checks it: rc9 finds
  rc10 of the same day, a test version finds the full one, and an older version is never offered. "What changed" always opens inside the app and shows the points of the installed version
  (`FireChangesDialog`), without the internet; Skewer's page with all its versions stays. A message says
  that there is a new version, once for each version and never over a video, the setup or the tour. The System card shows the
  badge "Update".
- **A backup before every update,** in every app that has backups: after "Update", once the download is there and before Android's own window opens, the
  app makes a backup by itself, by the rules of the weekly one: only when something changed since the newest, and it counts among the ten. It is silent
  when it works. When it fails, or the card with the Hearth folder is out, the app says so and asks: "Update anyway" or "Not now", with the focus on
  "Not now". It is also made while "Weekly backup" is off. Without a Hearth folder Hearth and Wildfire save where "Back up now" does (Documents/Hearth);
  the other apps can make none and ask first, the same way.
- **Restoring asks first,** in every app and for every kind of backup: what will be replaced and what stays, with "Cancel" (the focus) and "Restore".
- **Going back by going forward:** no app offers an older version, because Android refuses it without root and older versions may not read the newer data.
  When a version is bad, the last good one is released again under a higher number, after checking that it reads what the bad one wrote. Everyone then
  gets it through "Update".
- **About:** the last group in System, the same in every app. Its first three rows:
  - "About Hearth", with "Version 0.3.0" below it. It opens a small window: what the app is, "Copyright © 2026 Paul Ghimboasa (Rob's Retro Room)",
    what it is based on, and that it is free software under the GPL 3.0, without any warranty.
  - "Source code", with the address below it. It opens the page on GitHub.
  - "Licences", with "Everything this app is built with" below it.

  What only one app has comes after them.
- **The app's own licence** names the owner as "Copyright © 2026 Paul Ghimboasa (Rob's Retro Room)" in every app. Cauldron keeps its words about Lemuroid after it.
- **The themes** in "Look and sound" have a second line in every app: "Light background", "The default", "True black", "Switches with Android".
- **The preview of a theme:** on the four theme rows the panel at the right shows a small picture of the app in that theme and the chosen accent, in place of "About this setting" (`FireThemePanel`). Where there is no panel,
  there is no preview. While Hearth sets the theme, the panel says "Set in Hearth" as on every locked row.
- **The accent on Light** is the same in every app: an app darkens only its own accent, with `fireAccent`, also when it took just its name from Hearth. A colour that Hearth sends (its look, `hearthAccentBase`) is darkened already and goes
  into `firePal` as it is. Small text in the accent ("STEP 1 OF 4", "CONTINUE") takes `pal.accentText`, which is dark enough to read.
- **The game page** (Hearth, Cauldron, Skewer) has the filled play sign on "Play" and "Continue" (`iconFilled`), and the names of its facts are written "Release date", never in capitals, in every shape.
- **Licences:** one form in every app, the kit's page `FireLicences` (lines made only of dashes or equals signs are left out, with an
  empty line in their place; no word changes): one row for each part, with its text beside it; all parts of AndroidX and Jetpack Compose may share one row. On a narrow screen the list comes
  first, and a text opens on its own page. The app itself is the first row, then what it is based on, then the rest. Every part the app contains is
  listed with its real name, owner and full text, the font Fraunces too; nothing is guessed. An app that downloads cores lists each core with its own
  licence. L1 and R1 scroll the text (the app moves `textScroll`), `sub` is the line beside the title, and
  `onBack` adds the back button: for a finger only, unless the app makes it a focus stop as on its settings pages (`backModifier`, `backFocused`). From
  760 wide (`FIRE_LICENCES_WIDE`) the text stands beside the list; below it a row opens `FireLicencePage`.
- **Crash:** the error layout, a whole page in every app, never a window: the logo, "Woodpile stopped", one sentence ("Something went wrong the last time.", and what is safe). The first button
  is "Continue" and has the focus, then "Copy details". B does the same as the first button; the hints are "A Select" and "B Continue". In Cauldron it is a game that
  stops: "The game stopped", "Back to library", "B Back to library". Wildfire adds "Report on
  GitHub", which copies the details and opens a new issue. The raw error never shows. Nothing is ever sent by itself.
  Ember has none: a keyboard comes back by itself, and its details must never hold what was typed.

## The Hearth folder

One folder for the whole suite, on internal storage or on an SD card:

```
<internal storage or SD card>/Hearth/
  Roms/<platform>/   the games
  Roms/bios/         BIOS files
  Saves/<platform>/  Cauldron's save backups (Cauldron creates and writes them)
  Saves/Skewer/      Skewer's saves, if the player chose this folder (Skewer creates and writes it, and plays from it)
  Backups/           each app's own backups: <app>-backup-*.json
  Backups/Artwork/<app>/  the pictures the player chose or uploaded, as files (`HearthFolder.artwork`)
  Shared/            each app's own shared file: hearth-shared.json, cauldron-shared.json
  suite.json         the marker
```

The names and the format are in `HearthFolder.kt`, part of the kit and so the same in every app. Never
spell them by hand.

**suite.json**, format 1. `games` is only there when the games are not in `Roms`: a volume as in Android's document links
(`primary` for internal storage, else the SD card's id) and the path on it.

```json
{ "format": 1, "games": { "volume": "primary", "path": "MyGames" } }
```

- **Recognising it:** a folder called `Hearth` with `suite.json`, or, from before there was one, with `Roms`. The first
  app that finds one without `suite.json` adds it.
- **Before creating anything,** look on internal storage and every SD card. One found: offer it, and create only what is
  missing. Two found: ask which one to keep and what happens to the games in the other one (copy what is missing, move
  them, leave them); nothing is marked at first, an app never chooses. None: ask internal storage or SD card.
- **A game folder of one's own** (`/sdcard/MyGames`) stays where it is. The Hearth folder is made on the same storage and
  its marker names the games' folder.
- **Changing suite.json:** keep the fields you do not know, write a new file first and rename it. Never rewrite one with a
  higher format, but do use the folder.
- **Each app writes only its own files.** No app moves, renames or deletes another app's files, and no app deletes a
  folder, not even an empty one. Woodpile may do both, but only when the person asks for it, for exactly the files and folders
  they marked, and with a question first. In `Saves` and `Backups` the question says which app needs them. By itself Woodpile
  changes nothing there. `suite.json` and the `Hearth` folder itself can't be moved, renamed, replaced or deleted.
- **Copying and moving games** (only when the player asked for it): nothing is overwritten, there is a check for room
  first, a copy is compared with the original before it counts, and only then may a moved file go. It can be stopped.
  Woodpile asks when a name is taken, with the focus on "Keep both". It replaces a file only when the person chooses that, and
  the old one goes into its trash.
- **Backups hold everything the player can't get back otherwise:** every setting except what belongs only to this device
  (such as access to folders), and every picture the player chose or uploaded, as a file in `Backups/Artwork/<app>/`, each
  only once. Pictures an app found by itself are not in it. Restoring brings the player's pictures back first, then the
  search gets what is missing. A picture there is deleted only when no backup names it any more. A test fails when a new
  setting is in neither the backup nor the list of what belongs to the device. A row never says something is backed up
  that isn't.
- **Weekly backup** ("Keeps the newest ten", on at first): only when something changed since the newest backup; what belongs
  only to this device doesn't count as a change. "Back up now" always makes one. The clock can be wrong: the backup just
  written is never one of those that go, and a last backup in the future counts as due. Without a Hearth folder Hearth saves
  to `Documents/Hearth`; the other apps make no weekly backup then. Roost has no backup yet.
- **The SD card is out:** after the lock screen or a restart Android needs a moment to get the card ready. So Hearth waits quietly
  and notices by itself when the card is there. Only when it is still missing after 30 seconds it says "Hearth folder not
  found", once, not again after every lock screen; Settings show "Not found" meanwhile. Nothing is deleted, nothing is made elsewhere instead, not even in
  `Documents/Hearth`, and games on that card stay in the library.
- **Where it is:** Hearth answers on `content://<Hearth's package>.theme/current`, the same row that gives the theme:
  `folder` is the Hearth folder and `romRoot` the folder of the games, full paths, empty when there is none. A change is
  announced on that address. An app without Hearth finds or makes the folder by the rules above.
- **The old place,** `Documents/Hearth`: Hearth copied its files from there and left them. For a few versions it still
  writes its backups and `hearth-shared.json` there too, and reads both places. When a file is in both, the newer
  setting of each game counts.

## Sounds

Nine menu sounds for every app, in the spirit of a console's menu (the Switch was the model): small, dark snaps, pops
and ticks instead of notes, in a small, close room. The ones you hear all the time are the shortest; starting something and power off add one short note. Up for forward (A), down for back (B). Like Firelight's look: warm, low, rounded, felt
more than heard. The listening page is the artifact "Firelight sounds: the smaller set", voice F:
https://claude.ai/artifact/3JKvognY7ACNNQuhrCXgTo (opens for its owner).

Each app's splash, Cauldron's handover and Ember's key sounds keep their own voice: a soft, dark marimba in D major
("Firelight sounds": https://claude.ai/artifact/TrjTxRMD94F94g3YR1mUu2).

`FireSounds.kt` makes them in code when the app starts (no audio files) and plays them on the media volume, so the
volume keys change them as on a console (many handhelds have no separate volume for system sounds). Silent mode doesn't
mute them; the app's own sounds setting does.

- **Sound volume.** Every app that plays sounds has a "Sound volume" slider under its sounds setting, from 0 to 100 %,
  60 % at first (`FireSounds.DEFAULT_VOLUME`), set with `FireSounds.volume`. The volume keys set how loud everything is;
  the slider sets how loud the menu sounds are next to the games and videos, as on a console. At 0 % no sound plays.
  Cauldron, Wildfire, Skewer, Woodpile and Roost follow Hearth's value only while Match Hearth is on and Hearth is installed, as they
  follow its look; their own slider then says "Set in Hearth". With Match Hearth off they use their own value.
  Ember is different: every Ember sound, its key sounds and the menu
  sounds of its settings, setup and tour (Move, Edge, Tab, Select, Back), plays at Android's media volume, without
  `FireSounds.DEFAULT_VOLUME`. While Hearth is installed, Ember shows "Follow Hearth's Sound volume" (off at first); on,
  its sounds are as loud as Hearth's `soundVolume`. "Key click sound" (off at first) and "Interface sounds" (on at first) turn
  them on and off. Ember has no slider of its own.
  - *Handed over:* Hearth's theme provider (`content://<Hearth package>.theme/current`) has the column `soundVolume`, a
    whole number from 0 to 100, 60 at first. `FireSounds.volume = soundVolume / 100f`. `format` stays 1. Without the
    column (an older Hearth), use `FireSounds.DEFAULT_VOLUME`. Changes are announced like the look.
  - *The slider* (`FireSliderDialog`): steps of 5; the new volume is heard while it moves; Cancel brings the old one
    back.

Call `FireSounds.init(context)` once, then `FireSounds.play(FireSound.X)`. Each app decides when to play which sound and
whether sounds are on, as today; the kit never plays anything by itself.

| Sound | Plays for |
|---|---|
| `Move` | focus moves, in lists, grids, menus and sliders: the smallest tick |
| `Edge` | focus can't go further: a soft double bump |
| `Tab` | L1/R1, switching tabs, pages or systems: two quick ticks |
| `Select` | A: open, confirm, also when it closes a window; a switch on or off; open a menu, the quick menu or a dialog: a pop upwards |
| `Back` | B; buttons that cancel or lead back; removing or hiding something, also a favourite: the same pop, downwards |
| `Favorite` | a game becomes a favourite: a pop and two small glints |
| `Notify` | the app's own messages, something finished, something that didn't work: a soft two-tone chime |
| `Launch` | a game or app starts; Hearth's part of the handover: A's pop with one short note behind it |
| `Power` | power off, reboot: B's pop with one short, low note behind it |
| `Key`, `KeyDelete`, `KeySpace`, `KeyEnter` | typing in Ember and on the apps' own keys (search and text fields) |
| `SplashHearth`, `SplashWildfire`, `SplashCauldron`, `SplashWoodpile`, `SplashRoost` | each app's splash after the setup |
| `OpenCauldron` | Cauldron's short splash each time it opens |
| `AnswerCauldron` | Cauldron's part of the handover from Hearth |

`ToggleOn`, `Open` (play as `Select`), `ToggleOff`, `Close` (as `Back`) and `Error` (as `Notify`) still exist so older
calls keep working; new code uses the nine above, by the rule for A and B below. A switch, a menu or a dialog has no sound of its own: A and B already
make one.

- **The only sounds.** Firelight's sounds replace every older sound and sound style: Hearth's and Wildfire's "Sound style"
  (Ember wood, Hearth glow, Chime) and Cauldron's "Sound pack" go, with their settings. The setting that turns sounds on
  and off stays. Ember's key sounds replace Android's keyboard clicks; its "Key click sound" setting stays, off at first.
- **Launch plays once.** The app that starts the game plays it: Roost from its lockscreen, Hearth when it hands a game to Cauldron, Cauldron only
  when the game is started from its own library. Cauldron answers Hearth's with its bubbles, never with a second launch.
- **One press, one sound.** When a press does several things, only what says most is heard: a menu entry that starts a
  game sounds like a start (`Launch`), not like the menu closing. The focus that jumps along when a dialog, a menu or a
  page appears is silent; only focus the player moves makes `Move`. (Hearth: `Sounds.tap`, `Sounds.focus`.)
- **A goes up, B goes down.** A sounds like `Select` even when it closes a window (Save, Confirm, a menu entry that opens
  a page). `Back` is for B, for buttons that cancel or lead back (Cancel, Close, Back, Not now, Later), for skipping the
  tour, for closing the quick menu, and for removing or hiding something. "Skip" in the setup goes forward, so it is
  `Select`. A switch plays `Select` for on and for off.
- **A keyboard drawn by an app** (Hearth's search) uses the key sounds: `Key`, `KeyDelete`, `KeySpace`, `KeyEnter`.
- **Notifications of other apps** keep Android's own sound. `Notify` is only for the app's own messages.
- **The chime is for news:** something was found, is finished or didn't work, also when the player asked for it. An answer that only
  explains a press stays silent, because the press already made its sound. A message with an ember or a coal chimes. One without is silent right
  after a press, and chimes when it comes later.
- **The chime plays only while the app is on screen,** never over a running game or another app. What the player started always
  gets an answer. What the app started itself (a search for artwork after a scan, a look for updates) says something only when
  it found something. It has no switch of its own: "Interface sounds" turns it off too.
- Roost plays `Back` when the power button turns the screen off, also over a game or a video: it answers a press. When the screen goes off by itself, it
  stays silent.
- **Rebooting** sounds like power off: `Power`.
- **Few sounds, used everywhere.** Never add a sound for one action; pick the one above that means the same. The splash sounds are the only exception. A new sound
  needs a decision first.
- **Splashes have their own character.** Each app's splash keeps its own animation and timing and gets one sound of its
  own, in the marimba voice and in D major, played when the animation starts; its notes are timed to the picture. Hearth is calm and
  grounded: five low, even taps as the stones are set, a deep chord that glows up as the flame lights. Wildfire is wide
  and open: an open fifth for each of the two pines and for the spark between them, a wide sweep up as the fire opens, three high notes drifting away with the
  embers. Cauldron is playful: bubbles pop with a little lift in their note, and the flare is a bubbling run into a
  bright chord. Woodpile is light: its five logs knock a little tune as they land, and the fire is a bright chord with sparks
  that go on crackling. Roost is short and clear: three rising notes, as the eye opens, the comb grows and the rooster crows once. The previews are the artifacts "The Firelight splashes" and "The Firelight handover".
- **The handover:** Hearth plays `Launch` as it hands the game over. Cauldron plays `AnswerCauldron` when its handover
  animation starts: three soft bubbles, the first as its pot lands (0.95 s), Cauldron answering Hearth. Both are equally
  loud: Cauldron uses `hearthVolume` (0 to 100, `FireSounds.volume = hearthVolume / 100f`; 0 when Hearth's sounds are off, and
  then Cauldron is silent too) and falls back to `soundVolume`. Cauldron has often only just started then, so it calls
  `FireSounds.init(context, first = FireSound.AnswerCauldron)`; a sound that goes with a picture waits up to 0.4 s until it is loaded.
- **Skipping a splash** stops its sound (`FireSounds.stop(FireSound.SplashX)`), so it doesn't play on over the next screen.
- **Holding a direction** doesn't pile taps up: the same sound within 40 ms (taps) or 70 ms (the rest) is skipped.
- **All equally loud.** No sound sticks out: every one is equally loud to the ear on a handheld's small speakers, the splashes
  and longer sounds a touch softer. That is not the same as equally high peaks, so a new or changed sound is measured before it
  goes in ("How loud" in `FireSounds.kt`). No peak goes above 0.85 and nothing is pushed beyond it: that only makes a sound rough,
  so a few low ones (space, Hearth's splash) stay a little softer. The apps never make a single sound louder or softer; there is only "Sound volume".
- **No long chords in the menu.** `Launch` and `Power` are made from the same parts as `Select` and `Back` and last half a
  second. Only the splashes ring out.
- **A change to a sound** goes in `FireSounds.kt` in `firelight_kit`, with `FireSounds.VERSION` raised, so the apps make the
  files again.

## Behaviour stays each app's own, except where this guide says otherwise

**What this guide says for all apps counts first:** the search, the order and place of the hints, the app's own button, "View" in the
Start menu, the first row after L1 or R1, the setup and the windows, for example. Everything else stays each app's own.

For that rest, Firelight changes how things **look**, not how they **behave**. Each app's focus handling (which item has focus when
a screen opens, where focus goes when you come back, how it moves between rows, what B does) was fixed app by app
and works. Do not make it "the same" on your own: where the guide says nothing, the apps may differ. The same
holds for navigation timing, controller handling and button mapping. `fireFocus` only draws the focus; it never
decides where focus is. When a change to the look seems to need a change in behaviour, stop and ask first.

## Further decisions

- **Cover shapes** (Hearth and Cauldron): each system has its own cover shape, and Favorites and Recent have one
  shape for their mixed covers. The same five shapes in both apps, in this order: 2:3, 3:4, 1:1, 4:3 (landscape, for
  the US and European SNES and N64 boxes), 16:9. 2:3 is the default for every system, since it is SteamGridDB's main
  shape; the catalog's box shapes are not used as defaults. There is no "All" tab, because covers of different shapes
  side by side would look wrong. SteamGridDB has no 4:3 size: for 4:3 it is asked for its wide grids (460x215,
  920x430), which are shown cropped from the centre; other sources' box art is used as it is. 4:3 gets its own column
  width in the grid, between the tall shapes and 16:9.
  - *Handed over:* while Cauldron follows Hearth ("Match Hearth"), the shapes come from Hearth: Hearth's theme provider
    (`content://<Hearth package>.theme/current`) has the column `coverShapes`, one text such as
    `snes=4:3,n64=4:3,nes=2:3,favorites=2:3`: Hearth's system ids with their shape, joined by commas, and `favorites`
    for Favorites and Recent. `format` stays 1, and changes are announced like the look. Cauldron matches Hearth's
    system ids to its own as it does for the system folders from Hearth's backup. While it follows Hearth, Cauldron's
    shape settings show Hearth's value and can't be changed there ("Set in Hearth"). Systems Hearth doesn't have, an
    older Hearth without the column, and Cauldron without the link use Cauldron's own shapes, which stay saved.
- **Languages:** stay as they are: Cauldron keeps its translations, the others stay English.
- **Text size:** for now, each app keeps what it does today. Hearth, Cauldron, Wildfire, Woodpile and Roost size their text by the
  screen and don't follow Android's font size setting (their font scale is fixed at 1.0). Ember and Skewer follow it up
  to 1.3 times; above that, text stays at 1.3 (`FireFontScale`). Don't change this in one app alone: whether all apps
  follow Android is decided later, for all of them together. Titles and labels have a minimum height, never a fixed
  one, and cut long text with "…".
- **Same setting, same name:** a setting that several apps have is called the same in all of them.
  - The themes are "Light", "Dark", "AMOLED" and "Follow system", in the settings, the setup and the quick menu; never
    "Off white", "Dark grey", "Black", "System" or "As in Android". (Cauldron's game border "Black" is not a theme and
    keeps its name.) Every app has all four.
  - The quick menu is called "Quick menu" everywhere, also in Hearth's settings. The setup says "Confirm button", the settings "Learn the confirm button": that is meant.
  - The switch for the menu sounds is "Interface sounds", never "UI sounds" or "Menu sounds". Ember's "Key click sound"
    keeps its name.
  - Also the same everywhere: "Theme", as rows in the order Light, Dark, AMOLED, Follow system; "Accent colour";
    "Vibration"; "Animations", a switch (Ember follows Android instead); "Button layout"; "Controller" (Auto, On, Off).
    "Match Hearth" and "Use Hearth's button layout" are on the Hearth page. "Run the setup again" asks nothing, because nothing gets lost.
  - The line under such a setting is the same too (`FireSettingWords`). An app where it does something else keeps its own (Ember's vibration is on each key).
- **Same order everywhere,** as far as an app has the rows. A group that only one app has stands above the shared ones, unless this list says otherwise.
  - *Hearth:* one group "Hearth": Match Hearth, Use Hearth's button layout, Hearth folder, then the app's own rows.
  - *Look and sound:* Theme with "See-through menus" below it, Accent colour, the app's own groups, then "Sound and feel": Interface sounds, Sound volume, Vibration, Animations.
  - *Controls:* first "Buttons": Controller, Button layout, Learn the confirm button, Letter on the button. The app's own groups follow.
    Skewer has "Place of the button" below "Letter on the button": where the button that confirms sits, for the picture in "Button mapping". It is never locked.
  - *System:* Updates, Backup, Access, Help, About. Cauldron's "Saves" stands before Backup, Skewer's "For finding faults" before About.
  - *Updates:* the version, Check automatically, Include pre-releases, What changed, and "Updates from" where the address can be changed.
  - *Backup:* Back up now, Weekly backup, Include API keys, Restore. In Hearth it is a card of its own.
  - *Access:* what Android has to allow.
  - *Help:* Show the tour, Run the setup again, then logs and tests.
- **Match Hearth:** off at first in every app on a new install. An update never changes it for people who already have
  the app: in Skewer, which used to start with it on, an existing install without a saved choice keeps it on.
- **Android's "Remove animations":** treated like the app's own Animations off: focus and grow snap, splash screens
  are skipped, setup and tours show their end state. Only the look changes; the steps and the order stay.
- **Phones keep clear of the camera.** Apps don't need to know whether they run on a phone or a handheld: Android
  reports a camera in the display (its side and its space), and the kit asks only for that. A device without a cutout
  (a handheld, a phone with the camera above the screen) reports none, and nothing moves.
  - *Held upright:* everything starts below the camera. The free strip beside it is `FireCameraStrip`: the time at the
    left, the battery at the right, as high as the cutout (at least the status bar, so the header never sticks to the
    edge). A camera in a corner pushes the time or the battery past it. Put it first in the screen, in place of the
    system's status bar, and show the time and battery there only, not again in the header. The time and the battery stand 28 from the
    sides, as in Hearth, and the header (56) follows directly below. The strip holds the camera's room itself: no padding for the cutout or
    the status bar around it, or everything stands too far down. Each app tests one screen held upright with a cutout set, not with a
    strip of a fixed height. Ember's settings keep Android's status bar.
  - *On 4:3 and square screens* the time and the battery stand in the header, as on a wide screen. Only Wildfire's start page and web pages
    have the strip there, because their bar is full.
  - *Held sideways:* everything on the camera's side starts next to it with a small gap (`FIRE_CAMERA_GAP`, 8):
    header, content and bottom bar move in together, so their edges still line up. Put `Modifier.fireClearOfCamera()`
    once on the column that holds them. Turned the other way, the space moves to the other side by itself.
  - *Panels at the screen's edge* (the quick menu, `FireQuickPanel`) still reach it: their surface continues to the edge,
    only what is on them keeps clear, and the panel is wider by the camera's space, so its content keeps its size.
    `FireQuickPanel` does this itself; don't put it inside `fireClearOfCamera`.
  - *Floating cards* (the Start menu, dialogs) move in as a whole: they sit inside the column that keeps clear.
  - *The background* always fills the whole screen: never put the padding on it.

- **Clock:** follows the phone's 12 or 24 hour setting in every app that shows one.
- **Button layout:** "A confirms" or "B confirms", always with the letter printed on the button (`FireLetters.value`), one setting
  for all of an app's own menus, also over a running game. Under it "Learn the confirm button" and "Letter on the button" (A or
  B). While Hearth sets the layout, "Button layout" and "Learn the confirm button" are locked. "Letter on the button"
  is locked only when Hearth sends a letter; if it sends none, the app asks for it itself and the row stays changeable.
  "Controller" is never locked by this. Order on Controls: "Controller" first, a list, then "Button layout".
  What the game gets is a setting of its own (Cauldron's "Game buttons", the layout of each controller in Skewer). The
  hint keys show the letters these settings give.
  - *Handed over:* Hearth's theme provider has the column `confirmLetter`, "A" or "B", the letter printed on the button that
    confirms; empty while nobody answered. `confirm` stays ("bottom": the button Android reports as A, "right": as B). An app that
    uses Hearth's layout takes both; with an older Hearth it keeps its own letter.
- **Screen shapes:** layouts adapt the way they do today (Hearth's compact and upright rules stay). Firelight adds
  one rule: the header, the hint bar and the 12 edge stay inside the safe area, away from cutouts and rounded corners.
- **Focus memory:** each app keeps what it does today (see above).
- **Long names:** in lists, rows and tiles one line, cut with "…"; the focused item shows the full name, by scrolling it by
  after a short wait and again after 2.5 seconds (`fireLongName`), only with animations on. A large title that stands alone uses the whole
  width and gets a second line. A setting's name takes a second line on a narrow screen (`FireSettingRow` does it itself; an app that draws itself in a
  smaller box says its width with `LocalFireWidth`). A file's name is cut in the middle everywhere, so its ending stays:
  "Screenshot_…-112403.png" (`FireScreenTitle(fileName = true)`; elsewhere `fireShortName`).
- **Sounds:** Firelight's sounds replace the apps' old ones; see "Sounds".
- **Page changes:** each app keeps its own transitions and timing; only their colours follow Firelight.
- **Missing artwork:** a game without a cover shows a warm tile (`solid` with the warm light from below) with its
  name in the serif; without a picture, the game page shows the room background.
- **TalkBack:** every icon-only button, tile and hint gets a spoken label; the hint bar reads "A, Open" and so on.
  Labels are added, nothing about focus changes.
- **Kit:** shared icons, buttons, keys, dialogs, messages, setup frame and splash values move into the Firelight kit.
  They draw; each app keeps wiring its own focus, keys and actions into them.

## Decided exceptions

Where an app differs from this guide on purpose. Paul decided each one or left it as it was on 31 December 2026; nobody "corrects" them.

- **Tours on 4:3 and square:** Cauldron's card "A game" is narrower, has a shorter text and points at the next cover. Skewer's card "One game" keeps 400 and lies over the upper part of the cover. Woodpile's page scrolls
  first; its card may be 360 wide and stand 4 from the edge. Ember's keys stand in a list beside or below a smaller drawing. Hearth's card "Activity" stands at the top, above the open tab. Roost's cards 4 and 5 may cover the time; its
  card 2 stands below its item with 400.
- **Hearth:** X does nothing on Recent and Favorites. "Launch method" starts a game at once. Theme in the quick menu goes to the next one with A.
- **Cauldron:** the window "Artwork for" may cover the hint bar. "Fastest" and "New" stay yellow and green. Favorites and Recent have no tab while they are empty. Its rows about rumble stand under Controls. The last tour card
  without games has no "Back".
- **Skewer:** only square covers, a tab "All", no game logos, areas as rows on the game's page. Android's Back opens the quick menu over a game, whose buttons work while it still moves. Its touch controls and the windows over a game come from Peanuts.
  Its row is called "Hearth's game folder", because it takes only the games from it. Its splash has two sounds of its own.
- **Wildfire:** Bookmarks, History and Downloads are windows with their own hints. Reload, Bookmark, Back and Forward stand in one row where every word fits, else two by two. The bars slide away while a page scrolls. The page's scroll bar is Firelight's (`FireScrollBar`): 4 wide in the accent, 6 from the page's right edge and 20 from its upper and lower one, so the round corners never cut it; there while the page moves, gone 0.8 seconds later. It only shows where one is. For it a small extension of our own reads how high the page is and hides the engine's bar, and does nothing else; where that can't run (PDFs, the engine's own pages) the engine's bar stays. Picture: `mockups/47-wildfire-scroll-bar.jpg`. The last tour
  card says "Start browsing".
- **Woodpile:** none of the four buttons for marked files has the accent. A file opened from another app: the round arrow and B both lead back to that app.
- **Ember:** "Try it yourself" has no panel and small buttons while the keyboard is open.
- **Roost:** "Hold to unlock" also shows without a controller. "Button combination" in the setup, "Combination" in the settings.

## Checklist for every app

Only before a full release: each app's chat answers these 17 questions, with the file and line, and the guide chat compares the
answers. The report of a test version has ten lines at most and leaves them out.

1. Which row checks for updates, which one installs, and what does it say when nothing is new or there is no internet?
2. What do the setup, Settings and the quick menu call each shared setting?
3. Which settings pages are there, and in which order?
4. When do the button hints show, with and without a controller, on a wide and a narrow screen?
5. How is a controller noticed, and when does it count as gone?
6. Does every hint and every L1 or R1 key work by touch, and does every action on a phone have a touch button?
7. What do L1 and R1 do in Settings: sound, page, tabs, highlight?
8. Which sound plays for A, B, moving, the end of a list and a message?
9. Is there only one sound for one press?
10. What still moves with animations off?
11. Where is the focus after a dialog, after a page change and on coming back?
12. What do locked rows say, and which rows have the lock?
13. What does Match Hearth take over?
14. Do all themes and Flare look right, without a colour of the app's own?
15. What do an empty screen, an error and a download look like?
16. What does the setup ask, in which order, and what does its last step say when something is missing?
17. Which words does the app use for getting artwork and details (Hearth and Cauldron)?

**The note in every repo** (in `CLAUDE.md`, in Skewer in a part of its own in `AGENTS.md`): "Before you change anything on
screen, read `firelight_kit/FIRELIGHT.md`. Use the kit's parts and values. Never change the kit or the guide here. If a rule
is missing or unclear, stop and tell Paul, so he can ask the guide chat."
