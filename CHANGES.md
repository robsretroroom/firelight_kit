# What is new in each kit

The newest kit stands on top. Each section says what is new, what an app has to do itself, and what must not change. An app that
skips a kit reads every section from its old one up. The commit of each kit is in the table in `README.md`.

In every app, with every kit: check out the kit's commit in the submodule, name it in the changelog, and compare the pictures. A
picture that changes without being named here is a fault: stop and tell Paul.

## Kit delta

It comes after kit gamma and is 47 in the code. Pictures: `mockups/40` to `47`. What each app does with it stands in `rounds/rc34.md`.

**New: `FireMotion.kt`, the same movement in every app**

Three frames that are always there, in this order, and everything in them comes and goes by itself:

```kotlin
FireBackdrop(pal) {
    FirePages(page, depth, animate, bottom = if (hints) FireSpec.BAR else 0.dp) { ThePageThatShows() }
    FireOverlays(open = dialog?.id, animate, from = heldItem, page = page) { DialogHost() }
    FireMessages(message, animate, Modifier.align(Alignment.BottomCenter).padding(...)) { m -> FireMessage(m.text, pal, ok = m.ok) }
}
```

- **`FirePages(page, depth, animate, modifier, bottom, top, arrives, ground)`** goes around the page, over the background. It replaces a `Crossfade` or `AnimatedContent` between pages.
  - `page` tells one page from another with `==`. Leave out what may change while the page stays: the open tab of the settings, what is searched for, the scroll position.
  - `depth` says forward or back: 0 for the first page, one more for each page on top. The size of the app's list of pages will do.
  - `bottom` and `top` stand still: the bar or the row of buttons of the page that **opens**, and the strip beside the camera. 0 where it has none.
  - **The background stands still,** outside of `FirePages` or inside. Inside it has to be drawn with `FireBackdrop`, a picture in its `art`; a picture drawn beside it moves along.
  - **`ground = pal`** where the pages bring their own background and something else lies below them (a web page, another app's screen, black): a plain background then lies there while a page comes. Otherwise the thing below shows through for 180 ms.
  - It doesn't make the page's state anew. Where the old `Crossfade` or `key` did that, keep a `key(page)` inside.
  - The first page doesn't move. `arrives = 1` is for a page in an activity of its own, and for one that is drawn in the host of the windows.
- **`FireOverlays(open, animate, modifier, from, page)`** goes around the place where the app draws its menus and windows, not inside of `if (dialog != null)`: it has to be there also while nothing is open.
  - `open` tells one menu or window from another with `==`, null for none. It stays the same while the same window is open, also when something in it changes (a slider's value, a progress). A name or a number is best, not the whole state.
  - The kit's parts inside move by themselves: `FireMenuPanel`, `FirePopupMenu`, `FireDialogCard` and everything built on it (`FireShareCard`, `FireViewWindow`, `FireAboutDialog`, `FireSliderDialog`, `FireUpdateDialog`), and the dimmed layers `FireScrim` and `FireMenuScrim`.
  - **A dimmed layer of the app's own** (a `background` in `pal.scrim`) doesn't fade: use `FireScrim(pal, light = ...)` there.
  - **A menu or window the app draws itself** gets `Modifier.fireComes(FireCome.Menu or Window, radius)`, after its place and size and before its background; with glass instead `fireFloat(..., comes = ..., radius = ...)`.
  - `from` is what opened a menu where `FireMenuScrim` leaves nothing lit: the bounds in the root (`boundsInRoot()`) of the game that was held, or of the button.
  - `page` is the one of `FirePages`. So nothing of a menu stays over the page that one of its rows opened.
  - **What closes leaves the screen at once, as without the kit:** focus, buttons, hints and TalkBack are the app's as before. Only a picture of it, copied from the screen in that moment, still shrinks and fades. Where that picture can't be had within 32 ms, it is simply gone.
  - A dialog in an Android window of its own gets a `FireOverlays` inside. It comes the same way, and is gone at once.
- **`FireMessages(now, animate, modifier) { }`** in place of `if (message != null)` or `AnimatedVisibility`.
- **`Modifier.fireFadesIn(animate)`** for Cauldron's pause menu.
- **Tests:** nothing moves once the clock stands still, so old pictures stay as they are. With `mainClock.autoAdvance = false` a test sees the middle. A test has no screen that could be copied, so a menu is gone at once there, unless `FireMotion.test` gives a picture. Set it back to null afterwards.

**New: the rest**
- **`FireShareApp` has `sign` in place of `lines`:** `FireShareApp(FireShareWords.ANDROID, sign = FireShareSign.Android)`, and `sign = FireShareSign.Print` for "Print". An app that still passes `lines` doesn't build: that is how it finds the place.
- **`FireShareCard` ends within a row** where more follow. Nothing of the app's own for that is needed any more (Wildfire).
- **`FirePrint.once(all, printers, last, pkg, name)`** leaves one "Print", **`FirePrint.of(...)`** says which entries are one and get the printer. `printers` are the packages that answer to `Intent(FirePrint.SERVICE)` with `queryIntentServices`.
- **`FireIconPack.load(ctx, pkg)`** and **`fireShareIconOf(ctx, pack, activityInfo, px)`**, both away from the main thread. `FireIconPack.COLUMN` is Hearth's column, `FireIconPack.ACTIONS` what the manifest's `queries` have to name.
- **`FireScrollBar(state, pal, modifier, animate)`** for Wildfire: `state.moved(at, seen)` with every movement, `state.length(whole)` with what the page says about its height, `state.gone()` for a new page; all in one unit.

**Changed**
- **`FireBottomBar`:** the sign for running work takes the room of two digits from the moment it comes, also as the ember alone and as "100%", and also without `workRoom`.

**What changes in pictures:** the window for "Share" and "Open with" where not every app fits, and its last tile; "Print" in it; the hints of a bar that is too full, while the ember stands alone or at "100%". Nothing else: all 338 pictures of Ember are the same to the pixel.

## Kit gamma

It comes after kit beta and is 46 in the code. Pictures: `mockups/36` to `38`, and `33` and `34` for the sign.

**New**
- **`FireShare.kt`**: the window of "Share" and "Open with", in place of Android's popup, in which a controller can't choose anything. `FireShareCard(kind, name, detail, pal, apps, focused, columns, ...)` draws it, `rememberFireShareColumns(names)` says how many tiles stand in a row (for the way of the focus), `FireShareWords` has the words.
  The app finds the apps, loads names and icons away from the main thread (`FireShareApp`, both null while they load), puts the one used last first and "Android's menu" last, keeps the focus and hands the file over.
- **`FireWorkPill`**: the sign for running work where there is neither bar nor strip.
- **`FireMenuSpec.LOW`** (60): from the screen's lower edge to that of both menus, above a bar with hints.
- **`FireDialogCard`** has `top`, in place of title and text.

**Changed**
- **The sign for running work has one fixed place.** `FireHeader` shows nothing any more. Give `LocalFireWork.current` to one of these, never to two:
  - `FireCameraStrip(work = ...)` on a screen held upright, also with a controller: ember and percent right after the time. Where a camera leaves no room, the ember alone.
  - `FireBottomBar(work = ..., workRoom = true)` on every other page: after the own button, or in its place. `workRoom` is true on every page where the sign can come, whether work runs or not: its room is kept, so nothing moves. Never on a window's bar.
  - `FireWorkPill(work)` over a picture or a video, and on a square screen used only by touch.
  - **Gone:** `longest` of `FireWorkNow`, `FireWorkRoom`, `Modifier.fireWorkRoom`, and the words beside the ember. `FireWorkSign(work, letters = ...)` is the sign alone, for a strip or a bar of the app's own.
- **`firePopupPlace`**: the lower edge of the menu on X is always the bottom of the `room` it is given, and the menu grows upwards from there. Give it the Start menu's line as bottom: the screen's height less `FireMenuSpec.LOW`. Above the touch bar: `FireSpec.EDGE` over its buttons, as the Start menu.
- **`FireMenuRows`** measures the rows before the menu is placed, whatever they are made of. Kit beta asked them how high they will be, which rows with `BoxWithConstraints` can't say: there the menu still moved a few pixels right after it opened (Hearth).
- **`FireMenuScrim`** is for the menu on X too: `opener` is "X Options" in the bar, null where the bar doesn't show it.
- **`FireQuickTabs`**: L1, R1 and the tabs can be tapped (`onL1`, `onR1`, `onTab`), `keys = false` leaves the keys out. **`FireMediaCard`**: Play in the accent.
- **`FireSettingWords.SEE_THROUGH_ABOUT`** is shorter: "The page shows through the menus, blurred. Questions and AMOLED stay solid."
- Comments that no longer fitted the guide, in five files.

**Corrected on 2 January, after the first commit `a0cf8f7`** (only for Hearth, Cauldron and Woodpile; the others have no sign and stay on the first one): the room of the sign in `FireBottomBar` is the same for the ember alone, for two digits and for "100%". Before, the hints of a full bar moved a little while the ember stood alone.

**What each app does itself**
- *Hearth, Cauldron, Woodpile:* the sign in its one place, and everything of their own for it out. *Woodpile:* the pill.
- *Hearth, Cauldron, Skewer, Woodpile:* with the menu on X the page's bar stays, dimmed, with `FireMenuScrim` in place of the scrim and the menu's own hints; X closes it again; both menus on one line.
- *Woodpile, Wildfire, Skewer:* the window for "Share", in Woodpile also for "Open with".
- *Ember, Roost:* nothing from the kit. Small menus beside a button (Cauldron's saves, Skewer's round buttons) and beside a held link (Wildfire) stay as they are.

**What changes in pictures:** open menus on X (place, and the bar below them), every page while work runs, and the hints of a square screen a little closer together in the three apps with the sign. In Hearth's pictures of the quick menu's sample, L1, R1 and Play. Nothing else.

## Kit beta

It comes after kit alpha and is 45 in the code.

**New**
- **`FireWorkSign.kt`**: the small sign for running work. The app names its work once, around all its screens: `CompositionLocalProvider(LocalFireWork provides FireWorkNow(words, pal, share, longest, animate, onTap))`, null for none. Every `FireHeader` shows it by itself,
  left of the search and the time: the words, else the ember and "43%", else the ember alone. A header of the app's own: `val room = remember { FireWorkRoom() }`, `Modifier.fireWorkRoom(room, work != null)` on its row after the height and the room at the sides, and
  `FireWorkSign(work, room)` in the row, before the search and the time. `longest` ("Artwork 112 of 112") keeps the sign's size while it counts.
- **`fireCardHeight`**: how high the settings' cards are, for an app with a grid of its own.
- **`FireSetupFirst`**: the first step on 4:3 and square, for an app with a setup frame of its own.
- **`FireSettingWords.LEARN`** and **`LEARN_SUB`**: "Learn the confirm button", "Press here, then the button you use".

**Changed**
- **The glass of kit alpha is behind a switch, "See-through menus", off at first** (`FireStill.kt`). `LocalFireSeeThrough provides <the setting>` once, around all screens. Off: `FireMenuPanel`, `FirePopupMenu`, `FireViewWindow` and `FireQuickPanel` are fully solid in a window's colour. On: all four are blurred glass in that colour, 82 % solid, with `overContent` 90 %. Always solid on AMOLED.
  - **`FireQuickPanel`**: until now a page shone through it sharply; that is gone in both states. It has `animate` too.
  - **`FireDialogCard(glass = true)`** for a small window that opens from a menu to choose something. Without it a window is solid, as before. `overContent = true` over a web page or a game.
  - **`Modifier.fireFloat(pal, shape, overContent, animate, edge)`** for a menu, window or quick menu the app draws itself, in place of `fireSolid` or its background; for a quick menu after `fireQuickPlace`, with `edge = false`.
  - **Over a web page or a game** the still has a hole. `LocalFireContent provides FireContent(place, picture)` tells the kit where it lies and gives a picture of it; without it `overContent` stays solid.
  - **`FireStillKeep(pal, overContent)`**, once where the app draws its menus and windows, for as long as any of them is open, solid ones too: all that follow each other have the still of the page from before the first. Without it a list that comes back after a solid window would show that window, blurred.
  - A window that opens from a menu takes over the menu's still. **`fireStillOf`** and the numbers in `FireStillSpec` are for Skewer's quick menu, which is made of Android's own views.
  - `overContent`, `animate` and `FireStill.test` of kit alpha stay as they are.
- **`FireMenuRows`** has its height from the first picture: a menu that doesn't fit whole no longer moves a few pixels right after it opened.
- **`FireCard`, `FireSettingsHome`**: with large letters all cards of the page are as high as the longest words need. With normal letters they are 138 as before.
- **`FireSetupFrame`** on 4:3 and square: on the first step the small logo goes where the step needs the room.

**What each app does itself**
- *Hearth, Cauldron, Skewer, Wildfire, Woodpile:* the row "See-through menus" (`FireSettingWords.SEE_THROUGH`, `SEE_THROUGH_SUB`, on AMOLED `SEE_THROUGH_AMOLED`, and `SEE_THROUGH_ABOUT`), `LocalFireSeeThrough`, `glass = true` for the small windows from a menu, `fireFloat` where they draw such a surface themselves, `FireStillKeep` once where they draw their menus and windows, and `LocalFireContent` in Wildfire. Ember and Roost: nothing.
- *Hearth, Roost:* `fireCardHeight` in place of 138 in their own grid; Roost also in its own way of scrolling.
- *Hearth:* `FireSetupFirst` for its first step. *Hearth, Cauldron, Woodpile:* the sign, in place of the loading line, the pill and the card of a download.
- *Everyone who has the row:* `FireSettingWords.LEARN` and `LEARN_SUB`, also where the row had no second line.

**What changes in pictures:** open menus and quick menus (not on AMOLED), which are solid now, and new ones with the switch on; the settings' cards with large letters, the first step of the setup on 4:3 and square where it was too long, the row "Learn the confirm button", and wherever work runs.

## Kit alpha

It comes after kit 43 and is 44 in the code (`FireSpec.VERSION`, with its name in `FireSpec.NAME`). What Paul decided, with pictures and a list for each app, stands in `mockups/README.md`.

**New**
- **Blurred glass for the Start menu and the menu on X** (`FireStill.kt`). `FireMenuPanel` and `FirePopupMenu` do it by themselves: solid at first, and as soon as a still of the screen is there and blurred, the glass fades in. Fully solid
  on AMOLED and with `overContent = true`, which `FirePopupMenu` has now too. Both take `animate`.
- **`FireStill.test`**, only for tests: `FireTestStill(bitmap)` gives the glass at once, `FireTestStill(null)` keeps the menu solid. Without it a picture of an open menu depends on when it was taken.
- **`firePopupPlace`**: where the menu on X stands, beside its item or in the middle.
- **`fireAccent(mode, accent)`**: an app's own accent, darker on Light. **`pal.accentText`**: the accent for small text, on Light with a contrast of 4.5 to 1.
- **`FireTheme`**, **`FireThemePanel`**, `FireThemePicture`: the four themes with their words, and their preview.
- **`FireSettingWords`**: names and second lines of the settings that several apps have.
- **`onLockedTap`** of `FireSettingRow`: what a tap on a row does that Hearth sets.
- **`nameSize`** of `FireTile`, for a name with a very long word. **`FireIcons.wildfire`**, the tree with a flame.

**Changed**
- **`FireStarting`**: a name in two lines is centred, 24 clear of the edges.
- **`FireScrollTabs`** keeps the open tab whole when its row gets narrower; where there is no room for both soft ends it stands in the middle. The first and the last tab go to the very end of the row.
- **`FireThemePanel`** (corrected on 1 January, after the first commit of kit alpha): with large letters its heading takes a second line, so "PREVIEW · FOLLOW SYSTEM" is never cut.
- **`FireAboutPanel`** always shows its whole text on a device with large letters: they are as large as the text has room for, never smaller than the app's normal ones. **`FireAboutFit.cut`**, for tests, names every text that doesn't fit even then.
- "STEP 1 OF 4", "2 OF 5" and "CONTINUE" are in `pal.accentText`. Dark and AMOLED look as before.

**What each app does itself**
- *Everyone:* `fireAccent` in place of the own darkening (22 %), once, for the app's own accent, also when only its name came from Hearth. Never for a colour that Hearth sent. Own small text in the accent takes `accentText`. The words of `FireSettingWords`
  and `FireTheme`. `FireThemePanel` on the four theme rows. `onLockedTap` in place of an own catch.
- *Hearth, Cauldron, Skewer, Woodpile:* `FireStill.test` in the picture tests. `overContent = true` over a game.
- *Hearth, Cauldron:* the menu on X is `FirePopupMenu`, placed with `firePopupPlace`. *Hearth:* `FireTile(nameSize = …)` in place of `HearthTileSmallName`. *Wildfire:* the kit's icon; its small menu over a page has `overContent = true`. *Skewer:* its own `HandWords` like `FireStarting`.

**What changes in pictures:** open menus (not on AMOLED, not over a game), long names on "Starting", small accent text on Light, the theme rows with the panel, second lines of settings. In Woodpile and Roost everything in the accent on Light.

## Kit 43

**New**
- **`FireSliderDialog`** with `fireSliderHints`, `fireSliderStep` and `fireSliderWord`: the window for a value, the same in every app, with "Cancel" and "Done". `FireSliderBar` is its bar alone, for a window with several.
- **`FireMenuRows`** (and `fireMenuHeight`): the rows of `FireMenuPanel` and `FirePopupMenu`. Where not all fit, the list ends within a row, so it shows that it goes on. It is Hearth's own way.
- **`FireSetupRows`** and **`FireHearthWords`**: rows in one box in the setup, and the words of Hearth's rows on the first step.
- **`mark`** of `FireSettingRow` and `FireRow`: the logo of the app a row leads to ("Connect Hearth").
- **`fireSearchLow`**, **`fireSearchRows`**, **`fireSearchKeyHeight`**, `low` of `FireSearchScreen`, `keyHeight` of `FireKeyGrid`: on a square or very short screen the keys lose the row of rare signs and get lower, so three results
  stand below them. The app's own way of the focus over the keys takes its rows from `fireSearchRows` too, as there is one fewer.
- **`FireTypeField`**: the field for Android's keyboard, one line or several.
- **`onHold`** and **`onLet`** of `FireHint`: a hint that is held can be held in the whole height of the bar (`FireHoldHint` takes them from the hint).
- **`fireLogoSize`**: how big a game's logo stands on its page. It is Hearth's own way.
- **`fireStillDownloading`**, `pal.star`, `FireType.JUMP`, `word` of `FireStarting`, `width` of `FireAboutPanel`, `sub` of `FireLicencePage`.

**Changed**
- **`FireTourVeil`** takes every finger: nothing behind a tour can be pressed or scrolled. The card, and a bar whose hints work, have to stand above it.
- **`FireAboutPanel`** is 244 wide by itself (380 before).
- **`FireToggleTile`** with `sub = null` is a tile that only does something: icon and name, no ember.
- **`FireMessage`** takes a second line on a narrow screen.
- **`FireSettingRow`**: a name too long for a wide screen scrolls by while the row has the focus, with animations on.
- **`FireLicencePage`** has "Settings" beside "Licences" where it fits.

**What each app does itself** stands in Paul's message to it, with every place. The own copies go: Hearth's `menuHeight` and slider, the sliders of Cauldron, Wildfire, Woodpile, Roost and Skewer, Skewer's own fields.

**What changes in pictures:** slider windows, menus that scroll, the first step of the setup with Hearth, the search on square screens, long messages on a phone, the licence page.

**In the guide:** the sentences Paul agreed to on 31 December, and a new part "Decided exceptions": what the apps do differently on purpose.

## Kit 42

**New**
- **`FireIcons.sortBy`** and **`FireIcons.lookForGames`**: "Sort by" and "Look for new games" have the same icon in every app. The lens alone is the search.
- **`FireSearchEmpty(button = FireSearchButton(…))`**: one button under the sentence of the empty search. It has long and short words ("Search everywhere", "Everywhere"): the short
  ones stand there where the long ones don't fit in one line. On a low screen the logo goes first; in a very low box (a square screen)
  the words stand at the left and the button at the right. The button is always whole.
- **`fireSearchBelow(width, height)`**: whether the results stand below the keys: held upright, and now also below 600 wide (a square screen), where the box beside the keys was too narrow.
  For `upright` of `FireSearchScreen` and for the way the focus goes.
- **`FireHint.onFirst`**: a hint with two keys ("L1/R1") has an action for each. `onFirst` is the first key's, `onClick` the second one's and the word's. Without `onFirst`
  the first key does what `onClick` does, as before. It stands before `onClick`: `FireHint("A", "Open") { … }` means what it meant. An app that draws its hints itself gives each key its own tap.
- **`iconFilled`** of `FireButton`: the sign of "Play" and "Continue" on a game's page.
- **`stillRunning`** of Roost's `FireGameCard`: "STILL RUNNING" in place of "LAST PLAYED", without the line of when it was played.
- **`fireTileHeight()`**: how high a tile of the quick menu is. A tile that an app draws itself beside `FireToggleTile` takes it too.

**Changed**
- **`FireToggleTile`**: a long name takes a second line instead of being cut. 74 high as before; with larger letters all tiles get higher by as much.
- **`FireWideRow`** without a button takes no room; it crashed before.
- **`fireLicenceText`** (so `FireLicences` and `FireLicencePage` too): lines made only of five or more dashes or equals signs are left out.
- **`FireUpdateDialog`** ("Later") and **`FireChangesDialog`** ("Close"): these buttons are quiet.

**What each app does itself**
- *Everyone:* `onFirst` for every hint with two keys. The own code that takes drawn lines out of the licences goes; the test that no word is lost stays.
- *Hearth, Cauldron, Skewer, Woodpile:* the two icons in place of their own. *Hearth:* its own two icons go.
- *Woodpile:* the button "Search everywhere". *Hearth, Cauldron, Skewer, Woodpile:* `fireSearchBelow` in every search. *Wildfire:* `fireTileHeight()` for Reload, Bookmark, Back and Forward. *Skewer:* `iconFilled` for "Play".
- *Roost:* `stillRunning` when a game's app is open.
- *Cauldron:* the `Spacer` for an empty row of buttons goes.
- The new menus and everything else of this round stand in Paul's message to each app and in the guide. `FireIcons.jump` and `FireShortcutTile` stay until no app uses them.

**What changes in pictures:** the update window, "What changed", names on tiles that were cut, licences with drawn lines, every search on a square screen.

**In the guide:** much of it is new since kit 41: what each button is for, the menus, closing an app, where the settings open, the tour, the setup's words and spaces, the search, quiet buttons.

## Kit 41

**New**
- **`FireWideRow`** and **`FireWideButton`** (`FireButtons.kt`): one large row of buttons, 56 high, equally wide. In every step of a setup, and for the actions
  of a page on a narrow screen without a controller. `end` holds a round button for search. `icon` stands over the word.
- **`fireLicenceText`** (`FireLicenceText.kt`): joins the lines of a paragraph, so a licence fills any width. `FireLicences` and `FireLicencePage` do it by
  themselves; a text that an app has joined already comes out as it is.
- `size` of `FireIconButton`: 56 for the search button at the end of a `FireWideRow`.
- `reach` of `FireHintRow`; `FireBottomBar` uses it: a hint's touch area is as high as the bar.

**Changed**
- **`FireSetupFrame`**: the buttons are the large row on every screen. `hints` and `bar` are gone: the setup has no hints. `compact` and the new **`upright`**
  have to be given. Held upright the logo (112) and the embers stand at the top of every step, the words right above the buttons. The panel reaches down
  to the bottom. `buttons` takes `FireWideButton`s and is no `RowScope` any more.
- **`FireSetupBar`**: only the buttons, with `start`, `end` and `upright`. Except held upright a button is at most half the row and 320 wide, and Next stands at
  the right also alone; a step with only Back puts a `Spacer` where Next will come. **`FireSetupUpright`** is the frame held upright alone, for a step an app draws itself.
- **`FireCameraStrip`**: the time and the battery stand 28 from the sides in every app, as in Hearth (16 before).
- `FireBottomBar`: nothing looks different, but a tap beside or above a hint counts too.

**What each app does itself**
- *Everyone:* the setup's buttons as `FireWideButton`: Back first, the main one last, with three the additional one in the middle. `key` on Back while a
  controller is in use, with the printed letter. No hints in the setup. Cards one per row held upright, two on 4:3 and wide. A step's content never fills
  the height (`weight(1f, fill = false)`). Focus and what the buttons do stay. `onClick` for every hint of a bar. The own joining of licence lines goes.
  New pictures of the setup: every step in 16:9, and a step with cards also in 4:3, square, on a phone sideways and upright, by touch and with a controller.
- *Hearth:* its own `SetupPage` like the kit's frame. The last step: Back, "Use as home app", "Start Hearth".
- *Hearth, Cauldron, Ember:* an open window shows its own hints in the bar. *Hearth, Cauldron:* windows end above the bar.
- *Ember:* "Back" on the last step too. "Try it yourself" with `FireSetupBar`, held upright with `FireSetupUpright`. The first step without its hint. The drawing of the handheld as large as the step has room for.
- *Wildfire:* the root's padding for the cutout goes on a screen held upright; the strip holds that room, so everything stood too far down.
  *Skewer:* held upright the strip in place of Android's status bar, and no time and battery in the header. *Woodpile, Roost:* windows keep clear of the strip
  by its real height, not by 32.
- *Woodpile, Skewer:* the actions at the bottom of their pages held upright as `FireWideRow`. *Woodpile:* "Next" is the main button (`main`) on every step.
- *Skewer:* "Update anyway" in the accent, as in the other apps.
- *Cauldron, Woodpile, Roost:* A is called "Next" in the tour. *Cauldron:* a test picture of "Update without a backup?".
- *Woodpile, Roost:* the font's copyright in the licences is 2020. *Wildfire:* its 4:3 test pictures of windows with the bar.

**What changes in pictures:** every step of the setup; the strip at the top held upright; windows in Hearth, Cauldron and Ember; the bottom of Woodpile's and Skewer's pages held upright;
the tour's hints in three apps; licences in Roost and Ember.

**In the guide:** the setup's buttons, the setup held upright, a hint's touch area, the hints of a window, action buttons, the tour's "Next".

## Kit 40

**New**
- **`FireAboutDialog`** and **`FireAboutWords`** (`FireAbout.kt`): the window "About Hearth" and the words of the group About.
- **`FireLicencePage`**: one licence on a page of its own. `FireLicences` has `narrow`: below 760 wide (`FIRE_LICENCES_WIDE`) only the list stands there.
- **`FireDimIcon`**: an icon that fits an empty or error page, as large and as dim as the logo.
- **`FireIcons.switches`, `pulse` and `jump`**: the tabs Quick settings, Activity and Shortcuts of a quick menu.
- **`FireScreenTitle(fileName = true)`** and `fireShortName`: a file's name is cut in the middle, so its ending stays.
- **`fireScreenWidth()`, `fireNarrow()`** and `LocalFireWidth`, for an app that draws itself in a smaller box ("Simulate screen").

**Changed**
- **`FireSettingRow`**: on a narrow screen (`FireSpec.NARROW`) a long name takes a second line. On a wide one it is cut as before.
- `FireCoal` stays in the kit, but no page shows it any more.

**What each app does itself**
- *Everyone:* the group About; the settings in the guide's order ("Same order everywhere"): rows only move or get another name, every saved setting stays;
  "Going back by going forward" in `CLAUDE.md` (Skewer: `AGENTS.md`).
- *Hearth, Ember, Wildfire:* their long text of licences becomes the kit's page. *Hearth, Cauldron, Wildfire:* Fraunces and the OFL's full text in it.
- *Hearth, Cauldron, Skewer, Wildfire, Woodpile:* a backup before every update.
- *Hearth, Cauldron:* `LocalFireWidth` while a screen is simulated.
- *Hearth, Wildfire:* the new icons of the quick menu. *Wildfire, Skewer:* no coal on the page after a crash. *Woodpile:* icons on its empty and error pages.
- *Skewer, Cauldron:* `SHOWS` only when Android's change between the two windows is over.
- *Ember:* its own row for the setup (`WholeToggleRow`) can go.
- *Roost:* `Back` when the power button turns the screen off.

**What changes in pictures:** the settings pages, above all System; the licences; long names of settings on a phone held upright and on 4:3; the quick
menus of Hearth and Wildfire; empty and error pages with an icon.

**In the guide:** About, licences, the order of the settings, empty and error pages, the tabs' icons, long names, the backup before an update, going back
by going forward, the handover from Roost, Roost's sound.

## Kit 39

**New**
- **`FireIcons.stop`**, a filled square (always with `filled = true`).
- **A start from Roost without a gap:** `FireGameCardSpec.SHOWS`, `ROOST`, `WAIT_MS` and `NOTE_MS`, the names and times the four apps share.

**Changed**
- **`FireSetupFrame`**: Back, Skip and Next stand in the last line on every screen, also on a phone held upright, however narrow.
  `FireSetupSpec.ONE_LINE` is gone.

**What each app does itself**
- *Everyone:* the setup on a phone held upright, 360 and 411 wide: no button is cut, the line stands clear of Android's own bar and above an open
  keyboard, and the focus stays. `CLAUDE.md` and `docs/STATUS.md` for a new chat; `docs/FIRELIGHT-MOVE.md` goes.
- *Hearth:* its own setup without `ONE_LINE`. For Roost: `card` in the Bundle of `call("last")`, and no bars of Android's on the small screen that
  starts the game.
- *Cauldron, Skewer:* say when the card stands on the game's own screen (`SHOWS`). *Skewer:* the note only after `NOTE_MS`; "Back to Hearth"
  and "Stop" side by side in the quick menu.
- *Roost:* its card stays over everything until `SHOWS`, `WAIT_MS` at most.
- *Ember:* its own step "Try it" without `ONE_LINE`.

**What changes in pictures:** the setup on a phone held upright, and Skewer's quick menu.

**In the guide:** the handover from Roost, the two ways out of a game in Skewer, the setup's last line.

## Kit 38

**New**
- **Roost**, the seventh app: `FireApp.Roost` everywhere a logo is drawn, `FireSound.SplashRoost`, and `FireRoost.kt` with its logo, the hint
  that is held, the big clock, the light behind a hold, the embers of a combination and the game's card.
- **`FireStartingCard`**, the Starting screen of a game started from Roost: the same in Roost, Cauldron and Skewer.
- **Names for every text size** in `FireType` (setup, tour, tiles, tabs, Starting, a file with the focus, the clock). No size changes.
- **`fireBlur`** (Hearth's blur without Coil) and **`FireVeil`** (the veil over a picture of one's own).
- **`FireTourVeil(hole = FireTourSpec.HOLE_ROW)`** for a tour that explains a row of a list.
- **`FireLoadingLine(byClock = true)`**: its light doesn't jump when another app goes on with it. **`FireHintItem(gap)`**.

**Put right**
- **`FireSetupFrame`** on 4:3: Back, Skip and Next stand in the last line with and without hints. Before, the first press on a controller moved
  them, and the one with the focus lost it.
- **`FireSetupBar`** leaves a hint out that doesn't fit; before, it squeezed A until its word was gone.
- The default hints of the settings, the cards and the licences stand in the order of every bar, and the search's have "Results" only with
  something typed.

**What each app does itself**
- *Everyone:* sizes of its own get their name from `FireType`. A tour that explains a row of a list takes `HOLE_ROW`. The page for typing a
  text starts on Q. The test for updates (every app but Ember). The new colour of the icon, also in the ready-made pictures.
- *Hearth:* its way round `FireSetupBar` goes; its own setup on 4:3 like the kit's; the link to Roost; `backgroundBlur` in the theme provider.
- *Cauldron, Skewer:* `FireStartingCard` for a start from Roost. *Cauldron, Roost:* Hearth's `backgroundBlur` while they match Hearth.
- *Roost:* its folder `ui/roost` goes as far as the kit has the parts.

**What changes in pictures:** the setup on 4:3 without hints (the buttons move to the last line), and pictures made with the kit's default hints
(their order). The new sizes' names, the blur and the veil change nothing.

**In the guide:** "Roost, the lockscreen", "Handover from Roost", the setup on 4:3, the Background blur from Hearth, sheets over other apps, the names of
the text sizes, the colours of the icons.

## Kit 37

**New**
- **`FireBarButton`**, the app's own button at the left of the bar, with the breathing ember and the percent while something runs. Where
  room is short it leaves its word out by itself.
- **`FireTouchBar`** with `FireTouchItem`: own button, Search and Menu on a phone without a controller. 82 high with its room; what
  scrolls above it ends in `fireBarFade()`.
- **Hints:** `fireInOrder` (L and R keys, A, X, Y, B, Select, Start). `FireHintRow` closes its gaps from 20 to 12 before it leaves a hint
  out; its `spacing` is 20 now when an app names none. "L1/R1" goes as early as "L2/R2".
- **`FireView`** and **`FireViewWindow`**: the views of a library, their words, their icons, the window "View".
- **`FireSearchScreen`**, the same search for four apps, with `fireSearchHints`, `fireSearchOrder`, `FireSearchEmpty` and
  `fireSearchKey`. The arrow stands at the left instead of the logo.
- **Text sizes** in `FireType`: `MENU_TITLE`, `SCREEN_TITLE_LONG`, `GAME_TITLE`, `GAME_TITLE_LONG`, `GAME_TITLE_COMPACT`,
  `SHOWCASE_TITLE`, `LIST_NAME_FOCUSED`, `LIST_NAME`, and `fireGameTitle(name, compact)`. `FireScreenTitle(size)` for a long title.
- **Setup:** on a 4:3 screen with hints the buttons stand in the line of the hints. `FireSetupBar` can be used on its own.
- **Windows without buttons:** `FireDialogCard(buttons = null)`.
- **Icons:** `rows`, `showcase`, `random`, `download`.

**What each app does itself**
- *Everyone:* the hints of every screen through `fireInOrder`; an app that swaps A and B passes the role of the button. The side of the
  bar is the header's: 28, on compact screens 16. No text size of its own where `FireType` has a name for it. Own copies of the new
  icons go. The check that compares the pictures names every changed picture with its number of changed pixels.
- *Hearth:* `FireBarButton` "Apps" and `FireTouchBar`; its `HintItems` with 12 and 6 goes. Search, window "View", text sizes. Coals in its
  pickers. Its setup is its own code: on 4:3 the buttons move to the line of the hints there too.
- *Cauldron:* "Random" in both bars; its `HintItems` goes. Search, window "View", text sizes, `fireText` instead of Material's text.
- *Skewer:* "Builds" in both bars instead of the percent in the header. Search, window "View", text sizes. Own copies: `rows`, `showcase`.
- *Wildfire:* the button for its downloads, only on a wide screen. Own copy: `download`.
- *Woodpile:* "Trash" as `FireBarButton`. Search, Shift on L1.
- *Ember:* its copy of the setup's bar goes.

**What changes in pictures:** every bar whose hints change their order or their gaps, every library, the search, the window "View", the
setup on 4:3 with hints, and the texts whose size changes.

**In the guide:** the bottom bar, the search, the sizes of text, the setup on 4:3, the window "View".

## Kit 36

**New**
- **Setup held sideways:** `FireSetupFrame` puts Back, Skip and Next in the line of the hints, starting under the words. The step gets
  the room they had. `bar = false` leaves only the hints out there. On a narrow screen (`compact`) nothing changes.
- **Windows:** `FireDialogCard` always gives its buttons their full height; title, text and content get what is left. A long text without
  content scrolls by itself.
- **`fireListFade`** also for `LazyListState` and `LazyGridState`.
- **`FireWorkEmber`** with `rememberFireWork`: an ember that breathes while something works.
- **`FireLicences`** fades its list and its text.

**What each app does itself**
- *Everyone:* a list inside a window takes `Modifier.weight(1f, fill = false)` with its fade and its scroll; a guessed height goes.
  Own sums for the fade of a lazy list go. The two tests from the guide ("Two tests in every app"). Texts of "About this setting"
  have to fit, with a test. In the setup: down from the step leads to the buttons, up from the buttons back to the step.
- *Hearth:* its setup is its own code: the buttons move to the line of the hints there too. The window "Launch variant" and the others
  with `dlgMax`. Lists at `firePanel()`, the upright Showcase.
- *Cauldron:* the lists in its windows and in Showcase. Setup from the kit.
- *Ember:* its setup and tour, its licences, `FireSpec.LIST_AIR` instead of its own 26. Setup from the kit.
- *Wildfire:* the frame round the page with the ember, the downloads, its windows and lists. Setup from the kit.
- *Skewer:* its lists in the controller pages, the build screen, the second screen and the home screen. Setup from the kit.
- *Woodpile:* its own `fireListFade` for lazy lists goes. Setup from the kit.

**What changes in pictures:** every step of the setup held sideways; windows and lists that were squashed or cut hard; the licences where
they scroll.

**In the guide:** the setup's buttons, the ember that breathes, no band in Wildfire, the buttons of windows, the two tests, when a
list scrolls, downloads in Wildfire.

## Kit 35

**New**
- **Woodpile**, the sixth app: its logo (`FireApp.Woodpile`), its splash sound (`FireSound.SplashWoodpile`), its name for the Hearth folder.
- **19 icons** in `FireIcons`: `archive`, `video`, `music`, `document`, `app`, `save`, `trash`, `copy`, `move`, `rename`, `share`, `openWith`,
  `biggest`, `root`, `key`, `forward`, `pause`, `next`, `previous`.
- **`FireField(typing = true)`**, for a field one types into with the app's own keys: the caret shows although the focus is on a key, and a
  long text shows its end, with a soft fade at the left. Off by default, and then nothing changes.
- **Room in lists that fade:** `FireSpec.LIST_FADE` (24, the soft edge as it was), `FireSpec.LIST_AIR` (26, the room above and below the row with
  the focus) and `fireAirScroll`, the sum for it.

**What each app does itself**
- *Everyone:* where the app has its own copy of one of the new icons, it goes and the kit's is used. The shapes are the same, so no
  picture may change. Lists that fade take their room from `FireSpec.LIST_AIR` instead of a number of their own.
- *Hearth:* `typing` on its new page for typing a text and in the search, while its own keys are there. Own copies: previous, next, pause,
  note (`FireIcons.music`) in the quick menu. Hearth comes from kit 33: read kit 34 too.
- *Cauldron:* `typing` in the search with its own keys, and in its text windows held sideways once they have a page with its own keys.
- *Skewer:* `typing` on the page for a text of one line, in the search of the games and in the search of the settings, each with its own
  keys. Own copies: save, pause.
- *Wildfire:* nothing to see. "Find in page" has the focus itself and shows its caret already. Own copies: key, share, pause, previous, next,
  trash, forward, note.
- *Ember:* nothing to see. It checks whether the row with the focus stands clear of the fade in its settings.
- *Woodpile:* starts with this kit.

**What changes in pictures:** only fields with `typing` switched on. The kit switches nothing on by itself.

**In the guide:** Woodpile's logo, icon, sound and its exception in the Hearth folder; how copying and moving files shows its progress; the
caret while typing; the room round the focus in lists; the splash is in Skewer and Woodpile too; "six apps".

**Changed in the guide since kit 34, for every app**
- The heading over the accent colours names the one with the focus ("Accent colour · Blue", "Accent colour · Flare, with grey
  surfaces"; `db3b6d0`), and says "Set in Hearth" with the lock while Hearth sets it (`8f96e53`).
- "Weekly backup": only when something changed, and a wrong clock never loses the newest one (`a2304c2`).
- While the SD card is out nothing is written anywhere else, not even in `Documents/Hearth` (`c14a842`).
- Pickers where several can be chosen: a lit ember or a coal on every row, Cancel and Done (`8d0167b`).
- When a choice in a quick menu counts, and what the hint for B says there (`e99cbeb`). Key popups, only for Ember (`bb3983e`).

## Kit 34

**New:** a text field of several lines. `FireLines` holds the text and the caret, `FireLinesField` draws them, and `FireKeyGrid(enter = true)` has
an Enter key for it.

**What each app does itself:** only an app with such texts uses it (Skewer: "Extra environment" and a report's notes; Hearth: "Launch
command", one long line without the Enter key). L2 and R2 move the caret, a finger puts it where it taps. Nothing changes in the others.

**In the guide:** "A text of several lines", under "Text" (`a9fdbfb`).

## Kit 33

**New**
- `FireIcons.library`, the books for "Back to library".
- `FireOptionCard`: room for two lines of title and three of text, with the ember beside the first line.
- The light of the loading line stays inside its width.
- `HearthFolder.artwork(app)`: where an app keeps the pictures the player chose, for its backup.

**What each app does itself:** two option cards in a row are equally high (`Row(Modifier.height(IntrinsicSize.Max))` and `fillMaxHeight()`). A
way out of a game says "Back to Hearth" with Hearth's logo, or "Back to library" with the books. Pictures the player chose go into the
backup as files.

**In the guide:** the way back out of a game, option cards of equal height, what a backup holds.
