# Status

Up to date on 2 January 2027. How this chat works is in `CLAUDE.md`. What was done before is in git.

**Newest kit: beta (`d27003c`), 45 in the code,** on `main` since 2 January. **The round 0.3.0-rc32 is released in all seven apps** (2 January; its text: `rounds/rc32.md`). The next one begins when Paul says so.

## The apps

| App | Newest test version | Checked here | Now |
|---|---|---|---|
| Hearth | 0.3.0-rc32 (`f20b93e`) | yes, the changes, all 464 new and changed pictures small, the release's commit and checksums; not the whole app | released |
| Cauldron | 0.3.0-rc32 (`44cdf66`) | yes, the changes | released |
| Skewer | 0.3.0-rc32 (`cb1829b`) | yes, the changes | released |
| Ember | 0.3.0-rc32 (`b481ebd`), kit beta | yes, the changes and the fix for the stick; not the whole app | released, fine on the G2 so far |
| Wildfire | 0.3.0-rc32 (`5dbac70`) | yes: all changes to the code, the backup above all, GitHub's log (699 tests), all 31 new pictures, 24 of the 125 changed ones and the 14 of the last fix, the released file's checksum; not the whole app | released |
| Woodpile | 0.3.0-rc32 (`c227798`), kit beta | yes, the changes, the backup above all; not the whole app | released, fine; closing to Hearth's "Apps" works |
| Roost | 0.3.0-rc32 (`36be33a`), kit beta | yes, all changes to the code, GitHub's log with the lockout test, every changed picture by its place; not the whole app | released, fine; closing to Hearth's "Apps" works |

All are pre-releases with kit alpha, from rc32 on with kit beta; nothing of 0.3.0 is merged into an app's main branch. Nothing was tried on a device by this chat.

## Next steps

1. **rc32 is done.** Every app was checked here, only the changes, never the whole app. Open from it: Paul tries the sounds of Skewer's quick menu over a real game; Cauldron splits its full run over three machines (look at its report: 672 tests in 19 classes, no picture changed).
   The next round: kit gamma and the list for the apps, both below. Nothing of it is built before Paul says so. Compare all seven apps first (`CLAUDE.md`, "Before anything leaves this chat").
2. Only one chat of each app may build: Woodpile and Ember each saw another one push.
3. The full versions, each on Paul's word: Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last. Before each one the whole app is checked once.

## Kit beta (Paul said "build kit beta" on 2 January, 02:43)

- **In it:** "See-through menus", a switch that is off at first: both menus, the small list windows and the quick menus solid, or blurred glass (picture: `mockups/27-see-through-menus.jpg`); a menu stands still when it opens; the settings' cards grow with large letters; the setup's small logo on 4:3 and square goes where the step needs the room; the sign for running work (`FireWorkSign.kt`); "Learn the confirm button" with one second line for all.
  Picture: `mockups/26-kit-beta.jpg`.
- **Tried:** 73 tests of its parts, and those of the glass (`KitGlassTest`), all on Ember's branch `kit-beta-test`; in Ember 338 old pictures, of which only the two that should have changed; compiles with Cauldron's older Compose. Ember's branch `kit-beta-test` can't release anything.
- **Compared in all seven apps first:** who draws menus, cards, the setup and headers on their own (Hearth: cards, setup, header; Roost: cards; Cauldron: header); "Learn the confirm button" had five different second lines; Wildfire's two points stood on no list of its own.
- **With `testing/FreshFrames.kt` beside `QuickClock.kt`** Ember's run on GitHub takes 4 minutes in place of more than 60. Both belong into every test class, also into those of a test branch here.
- **Not provable here:** how the sign feels with real work, and that Hearth's and Cauldron's own headers take it well. Look at it in their reports.
- **A kit can be tried in a chat's own workspace,** without GitHub: clone Ember, check out `kit-beta-test` and copy the kit's `kit/` over the one in the submodule, then run the test class as Ember's `CLAUDE.md` says under "Here". The pictures land in `app/build/screens`. `*.FirelightShotsTest` draws Ember's 338 old ones in 2 minutes, to compare with `docs/firelight-pictures`.

## For kit gamma

From the check of the guide against the kit (2 January; the guide itself is put right, Paul's yes 07:16):
- **Old comments:** `FireButtons.kt` (Solid "in dialogs"), `FireStates.kt` ("Swipe back again", now "Go back again"), `FireTiles.kt` (covers "3 by 4"), `FireBar.kt` (the band over a web page), `FireType.kt` (Woodpile and Roost have a fixed text size too).
- **`FireMediaCard` and `FireQuickTabs`** stand only in Hearth's test pictures and don't follow the guide: Play isn't in the accent, L1 and R1 can't be tapped or left out. Put right, or out of the kit.
- **A shorter long text for "See-through menus"** (Paul's yes, 2 January, 08:48): "The page shows through the menus, blurred. Questions and AMOLED stay solid." (`FireSettingWords.SEE_THROUGH_ABOUT`). Today's is one line too long for "About this setting" at 800 x 400. Check that the new one fits there; then Wildfire's own shortening (`Settings.kt`) goes.
- **A window of our own for "Share" and "Open with" (Paul's yes, 2 January, 09:34;** drawn by Woodpile's chat, which has the answers). A controller can't choose anything in Android's popup. Wildfire (pages, links) and Skewer (reports) open it too; Skewer's quick menu over a game keeps Android's popup for now.
  - *The kit draws it, each app finds the apps and hands over names and icons.* New parts: a tile (another app's icon 44, in its own colours also with the focus, in Android's shape; a light outline takes the words' colour; no ground without the focus, Dense, corners 16, all equally high, room for two lines) and a top for `FireDialogCard` (picture or icon, small capitals in `accentText`, the name in the serif 24 on up to two lines and shortened in the middle, type and size; below it `pal.line`, 1 high). Only the tiles scroll.
  - 520 wide at most. Five in a row on 16:9 and a phone sideways, four on 4:3 and square, three on a phone upright, one fewer with large letters where names would break. Hints "A Select", "B Back", no buttons. Glass as a list to choose from; solid from a window with buttons, over a video and on AMOLED.
  - Used last comes first: one for "Share", one for each kind of file for "Open with"; only on the device, not in the backup. Woodpile's manifest lacks `SEND_MULTIPLE`.
  - **Text for the guide, goes in with the kit (Paul's yes):** **"Share" and "Open with"** have a window of their own, because a controller can't choose anything in Android's popup. At the top stands what is shared, below a thin line the apps as tiles: each app's own coloured icon with its name under it. The app used last comes first and has the focus, and "Android's menu" comes last. Five in a row on 16:9, four on 4:3 and square, three on a phone upright. It has no buttons and counts as a list to choose from for "See-through menus".
- **The sign for running work in its one place** (decided, in the guide; the details stand below under the apps). `FireWorkSign.kt` leaves `FireHeader`; `FireBottomBar` and `FireCameraStrip` show it by themselves, and a pill for Woodpile's viewer. The hints 12 apart on a square screen. An app with a bar or a strip of its own gets the sign alone.

## For the apps after rc32

- **The sign for running work gets one fixed place (Paul, 2 January, 13:04: what bothers him most is how it changes from screen to screen in rc32, above all on a phone upright; yes at 13:07 and 13:09; in the guide;** `mockups/33-work-sign-one-place.jpg`, over a video `34-work-sign-over-a-video.jpg`, before it `32-place-of-the-work-sign.jpg`). Seen in all three apps' pictures: on a phone upright it stands left of the battery, in the title's row or at the right edge, as an ember alone, with the percent or with words.
  Decided: *phone upright,* also with a controller: always in the strip at the top, right after the time, ember and percent. *All other screens:* always at the left of the bar, beside the app's own button, ember and percent; on a square screen the gaps between the hints are 12 there. Words stand only in the window that a tap opens. Nothing is left of it in the header: `SignBesideTabs`, the places in `PlatformTabs`, and "The sign beside tabs" of kit gamma go. Woodpile over a picture or a video: a small dark pill under the header at the left, which comes and goes with the bars (Paul: a pill is fine there); upright in the strip. Hearth, Cauldron, Woodpile.
- **Ember: every sign in the middle of its key, also with a button's badge (Paul, 2 January, 12:59;** `mockups/30-ember-centred-keys.jpg`, B; in the guide). Today the badge pushes the sign down by up to 7.5 (`EmberBadge.down`, `Buttons.kt`). Drawn: the badge 12 high with letters of 9 (today 16 and 11), 2 from the edge; comma and point a little higher, in the middle by their ink. On every layer and key size the badge only where it stands clear of the sign, else the bar says it.
- **Roost: the artwork of the last game as the background (Paul, 2 January, 12:54;** `mockups/29-last-artwork-and-match-hearth.jpg`; in the guide). Read in the code: Hearth already hands over the game's background to Roost (`art` in `RoostProvider`), so Hearth changes nothing. Roost uses it only for the light behind X today, and reads it at 640 at least: for a background up to 1920.
  Decided: a switch "Artwork of the last game" at the top of "Background", off at first, locked without Hearth. Blur and veil as for an own image. No artwork: the own image, else the theme's background. Roost keeps a blurred copy, made when the game or its picture changes, never while the lockscreen opens, and deletes it with the switch. It works with "Last played game" off too. The start of a game goes on into the same card as today. Nothing of the lockout changes.
- **"See-through menus" follows Match Hearth (Paul, 2 January, 12:54;** same picture; in the guide). It replaces "each app its own" from rc32. Hearth hands over `seeThrough`, 0 or 1, beside the theme; an older Hearth without it: the app's own value. Cauldron, Skewer, Wildfire and Woodpile: the row is locked, "On · Set in Hearth", the own choice stays saved and stays in the backup. Ember and Roost have no such menus. In Skewer over a game too (together with the lost setting below).
- **Skewer: a setting can get lost while a game runs** (found by its chat, read here on 2 January, real but rare; nobody reported it). `SkewerLook.askHearth` also runs in the game's process (`Themes.start` and the observer) and writes the whole file "skewer" from that process's old copy when Hearth's values change. What was changed in the app since the game started goes back. Over a game: use Hearth's answer, write nothing. Read that code here before its release.
- **Skewer: "Allow alarms"** is the name of two pictures, so one of them is never compared. Each gets its own.
- **Hearth: the back button keeps its place in the header while a window is open** (Paul, 2 January), dimmed like the rest, and a tap on it does nothing then. Today it leaves and the tabs move over. Then the room that `PlatformTabs` and `Frame` lend for it (`BACK_ROOM`) and the tabs' way back after a window can go.
- **Woodpile: "Close" in the window of running work (Paul, 2 January, 10:57),** as in Hearth and Cauldron, in place of "Hide" (`JobWindow` in `Windows.kt`: the button, and the hint "B Hide" becomes "B Back"). "Stop" stays first, the focus on "Close". In its next version.
- **Quicker tests (Paul's yes, 2 January, 09:48; smaller rounds: no).** The rules stand in the guide, "Testing without waiting". Paul has one message for each app. Measured on 2 January: Cauldron 48 minutes a full run (it lacks `FreshFrames.kt`, as Skewer and Roost do), Hearth 35 (21 of them comparing pictures), Roost 25 and Woodpile 7 for testing released code a second time.
  Tried here: `tools/firelight-pictures.py` against the old ones of Hearth and Cauldron, the same result; `tools/already-tested.sh` with Roost's runs. Look at the times in the next reports.
  - *Done:* Ember (`4b8bdda`, checked 2 January, 10:09): the picture tool works on GitHub, 56 seconds are 2 now, a full run 7:09, `[only <class>]` is new there; 472 tests and 354 pictures as before. Wildfire (`7a25623`, checked 10:11): 4.8 minutes, were 5.9; 699 tests and 520 pictures as before. Woodpile (`74e81a8`, checked 10:13): 5:45, were 6:48; 731, 78 and 13 tests and 400 pictures as before; its release without a second test is read closely and right, but first runs with its next version: look at that release. Roost (`3172722`, checked 10:25): pictures 4 minutes, were 16; 462 and 17 tests, the lockout test and 371 pictures as before; its release is read closely and right, first run with its next version. Its lockout test runs in two halves on two machines since `5bebf71` (checked 2 January, 10:58: every step, limit and order as before, 18 of 18 situations in each half, a missing part stops a release): the full check takes 14 minutes, were 24. Hearth (`f20b93e`): under 12 minutes, were 32, with `[only …]`. Skewer: `FreshFrames.kt` didn't help (25 minutes with and without; 17 of a release's 28 are the emulator), so it is out again. Cauldron: 33 minutes, were 42, with 30 tests more; over the guide's 15, so Paul has a message to split the run over three machines. `tools/already-tested.sh` has not run on GitHub yet.
- **Wildfire: hints over a web page (Paul, 2 January).** With "Button hints" on "With the cursor", a window or the address bar over a page has its hints right on the page. Wildfire's chat has it on its own list, with a proposal (while a window is open the bar's ground is there again, below the dimmed layer); drawn here: `mockups/35-wildfire-hints-over-a-page.jpg`. His yes is open.

## The big check: all decided (Paul, 1 January)

Done three times on 1 January. **The 23 points and three choices stand in `mockups/README.md`,** with pictures, places in the code and a list for each app; the canvas "Firelight big check, findings and fixes" has the same numbers. Paul agreed to all of them. Paul has one message for all seven chats: put your points on your list, build nothing.
Six of seven have answered, only Roost is open (it gets 21 as Woodpile has it, the same code): Skewer (`88b7b152`, its lines for Animations and Vibration are in the README at 19); Woodpile (`2fe2988`; a question from a copy always waits, even behind a newer message; its next version touches the messages of copying, so read that code closely: only messages and sounds may change); Hearth (`49fd9bf`) and Wildfire (`e393a58`), all noted, their questions answered (Paul, 1 January; the answers stand in the README at 2, 15, 17, 19 and 21); Cauldron (`d1ca8b81`, all noted; its next version stops before the release, for 10, a new setting in the backup, and 11, the new 4:3 pictures); Ember (`74465da`). Its 13: where the badge has no room beside "Select", it goes and the word stays (Paul, 1 January).
Cauldron's own status file says the rows of buttons on its tour cards stay as they are: 23 replaces that.

**No picture:** large letters in Hearth, Cauldron, Wildfire, Woodpile, Roost; Light and AMOLED in any shape but 16:9 (a few in Skewer and Ember); settings pages in Cauldron on 4:3, square and phones sideways, in Ember and Wildfire on phones sideways; Hearth's own page after a crash.
**Not proved:** that each test fails when its fault comes back. That needs a test branch, on his word.

## Open

- **The lists "only Paul can try" are closed in all seven apps (Paul, 2 January, 10:57),** also the points of rc32 that were on them. Closed on his word, not reported as tried. What he notices he reports as a fault. Faults stay open. He has one message for the apps; new points of a new version may stand on such a list again.
- **Wildfire contains Google Play services** (Firefox's engine brings them, for security keys), which are not free software, while Wildfire is under the GPL 3.0.
  Known since 30 December, so since the first version; it doesn't hold up a test version. Before the full 0.3.0 Paul decides: suggested is an extra
  permission for these parts beside the licence (GPL 3.0, section 7), which only he can give for his own code. The other way, a build without them, costs
  signing in with security keys.
- **A short dark moment at a start of Skewer** (Paul's video from the G2): for 70 to 100 ms the picture drops to about 75 %, while Android changes the windows.
  - From Roost: since Skewer rc12 and Cauldron rc24 `SHOWS` comes only after `onEnterAnimationComplete` (600 ms at most). Paul tries whether it is gone.
  - From Hearth it stays: Android ignores an app's own animation when another app opens. Any other fix may change nothing else that Paul would notice.
- **Roost:** after one restart no app got the buttons any more; the cause isn't known. If it comes back, Paul copies the log before he
  restarts. It has to be cleared up before a full release. Nobody may ever be locked out: that is tested first in every version.
- **Roost's README** on `main` points to `firelight-kit` for the code. With the full 0.3.0 those links change to `main`.
- **Skewer:** Spyro is too dark (movies and loading screens). The cause isn't found.
- **Hearth:** the test pictures `real_touch_phone_side`, `flare_showcase_light` and `real_set_update` can wobble by a few pixels. Only watch them; never
  loosen the check.
- **Google's check of developers:** from January 2027 it spreads to all countries, over several months, first in seven app stores and then for every
  source, GitHub too. An app that isn't registered then needs Android's longer way to install it, or ADB. Registering for everyone costs 25 dollars
  once and Paul's ID; a free account reaches only few devices. It concerns all seven apps and is Paul's decision, before the full versions.
  Source: https://developer.android.com/blog/posts/android-developer-verification-2027
- **Android's SDK (decided):** Paul allows every app chat, new ones too, to download it into its own workspace, outside the repo.

## Decided against

- A page after a crash in Ember (Paul, 2 January; why: see the guide, "Crash").
- A button in the settings to go back to an older version (Paul, 30 December; why: see the backup before every update).
- Skewer's start screen held longer for games that start fast.
- "A bit less brown" for everything. Flare as the default accent.
- Building all apps by themselves when the kit changes.

## Later

- **Ember: blurred glass around the keys (Paul, 2 January, 12:59: not for now;** `mockups/31-ember-glass-later.jpg`, C to F). Suggested was C, 82 % solid, after a small test on the G2. Only Android itself can blur another app behind a keyboard (`Window.setBackgroundBlurRadius`, from Android 12, and only where the device allows it, `isCrossWindowBlurEnabled`): else Ember stays solid. Not known: whether it works for a keyboard's window on the G2, and how smooth it is. The clear strip for the key popups must not blur. In an app that moves up, only its plain ground is behind. Until then the guide's "solid, never glass" counts.
- Android's text size, for all apps together. A search in the settings of the five apps without one (Paul: after 0.3.0).
- After the final 0.3.0: `firelight-kit` and `skewer-trial` become `next`. Not before everything is merged, because renaming closes the
  open pull requests.
- Discord in Hearth: only "Playing <game>", off at first. First check that it lasts while a game runs and that its SDK fits the licence.
- Hearth and Cauldron together: the second copy of the backups in `Documents/Hearth` ends.
- Roost: a backup of its settings, without the combination.
