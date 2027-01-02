# Status

Up to date on 2 January 2027. How this chat works is in `CLAUDE.md`. What was done before is in git.

**Newest kit: beta (`d27003c`), 45 in the code,** on `main` since 2 January. **The next round, 0.3.0-rc32, stands ready in `rounds/rc32.md`;** nobody builds it before Paul says "start" in the app's chat.

## The apps

| App | Newest test version | Checked here | Now |
|---|---|---|---|
| Hearth | 0.3.0-rc31 (`b9b16a7`) | yes, the changes | released; rc32 is next |
| Cauldron | 0.3.0-rc31 (`b0ef6eb`) | yes, the changes | released |
| Skewer | 0.3.0-rc31 (`9f95be0`) | yes, the changes | released |
| Ember | 0.3.0-rc32 (`b481ebd`), kit beta | yes, the changes and the fix for the stick; not the whole app | released, fine on the G2 so far |
| Wildfire | 0.3.0-rc32 (`5dbac70`) | yes: all changes to the code, the backup above all, GitHub's log (699 tests), all 31 new pictures, 24 of the 125 changed ones and the 14 of the last fix, the released file's checksum; not the whole app | Paul tries it on the device: the glass over web pages, A or B held while another app comes over it |
| Woodpile | 0.3.0-rc32 (`c227798`), kit beta | yes, the changes, the backup above all; not the whole app | released, fine; closing to Hearth's "Apps" works |
| Roost | 0.3.0-rc32 (`36be33a`), kit beta | yes, all changes to the code, GitHub's log with the lockout test, every changed picture by its place; not the whole app | released, fine; closing to Hearth's "Apps" works |

All are pre-releases with kit alpha, from rc32 on with kit beta; nothing of 0.3.0 is merged into an app's main branch. Nothing was tried on a device by this chat.

## Next steps

1. **rc32:** Paul has sent "start" to all seven chats (2 January, 07:10). No message for any of them before its report. What he reports about an app that is building goes on the list below, not into it.
   - Hearth's page after a crash is decided as drawn (Paul, 2 January, 07:53); he has the message to paste. Look at in its report: it reads only the look and the buttons, each safely, also with a broken settings file or library; a crash writes only its own small file; once for each real crash;
     never in the way of a start from Roost, and Hearth goes on answering the other apps; no keys, passwords or web addresses in the details; after a second crash it waits again.
   - Wildfire's rc32 is released (`5dbac70`) and checked here (2 January, 09:17). The time and the battery are hidden while a long list covers any part of them.
   - **Ember, Woodpile and Roost are done:** rc32 is released and "seems fine" to Paul (2 January, 08:30 and 08:33). All three were checked here, only the changes, not the whole app. Ember's is the second build under this number (`b481ebd`, Paul's decision): one push of the stick moves the focus by one key. The 5 between a badge and its word counts only for "Select" in the tour.
     Woodpile and Roost closed with B go back to Hearth's "Apps", tried by Paul, still with Hearth's rc31: the app's own side is enough. Hearth gets its side all the same.
   - Skewer's mockups are checked and decided (Paul, 2 January, 07:19); he has the message to paste. Look at in its report: small embers in place of the checks; the list's panel keeps its edge, only the rows fade; the large row on an upright phone; no text lost ("The room ends for everyone …");
     every row can have the focus; the room's page and the page about playing without Wi-Fi have the same frame (no mockup of them). "Where is that button?" counts for the button that confirms, not always for A: four cases, and changing "Button layout" later doesn't turn the picture round.
     The choices are `FireIconTile`, the window is solid. New row "Place of the button", never locked, kept like "Letter on the button": both belong to this device's controller and stay out of the backup (read in the code, 2 January).
   - Hearth's rc32 (`4756495`), not released. Checked here (2 January, 10:49): all changes to the code (backup, crash page, closing with B, the sign, the ember beside the tabs), no fault; not the pictures, which only GitHub's build has, and not the whole app. Paul has the message: no L1 and R1 beside the tabs on a square screen where they leave no room (in the guide, his yes 10:50), the quicker picture tool, save the pictures in the repo, stop. Then look at the pictures and the new code, before Paul says "release".
   - Skewer's rc32 is built (`ba5213b`), not released. Checked here (2 January, 10:51): all changes to the code (backup, closing with B, glass and solid, the rooms pages, "Place of the button"), the log, 260 of the new and changed pictures, small. Paul has the message: the sounds of the quick menu over a game, a list on a square screen has to show that it goes on, the lit button in "Button mapping", `FreshFrames.kt`; the two pages that scroll now stay. It may then release by itself, because the backup is checked; Paul tries the sounds in the released version.
   - Cauldron's rc32 is built (`765df8c`), not released. Checked here (2 January, 10:40): all changes to the code (backup, closing with B, glass and solid, the sign waits 0.3 seconds), the log (642 tests), all 131 new and changed pictures, small; not the whole app. One fault: on a phone upright the sign takes room from the tabs. Paul has the message: that, "Stop" before "Close", and the quicker tests; then it releases by itself.
   - Hearth, Cauldron, Skewer, Wildfire and Woodpile stop before the release, because the new switch goes into the backup. Read that code here first: backup and restore. Ember and Roost release by themselves.
   - In every report look at: what is glass and what is solid, `FireStillKeep`, the bar behind a window, closing with B, the sign in Hearth's and Cauldron's own headers, and in Hearth, Cauldron and Woodpile that work of less than 0.3 seconds shows none: the kit shows the sign at once, so the app has to wait.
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
- **The sign beside tabs (Paul's yes, 2 January, 09:43; in the guide).** `FireWorkSign.kt` keeps the percentage beside tabs, so they get less room and the open one is cut (Hearth: 4:3, square, phone upright). The kit should show only the ember there, in the gap before the time, on a phone upright left of the battery, without taking room. Until then Hearth does it itself in rc32. Cauldron does the same in rc32 (phone upright). 

## For the apps after rc32

- **Woodpile: "Close" in the window of running work (Paul, 2 January, 10:57),** as in Hearth and Cauldron, in place of "Hide" (`JobWindow` in `Windows.kt`: the button, and the hint "B Hide" becomes "B Back"). "Stop" stays first, the focus on "Close". In its next version.
- **Quicker tests (Paul's yes, 2 January, 09:48; smaller rounds: no).** The rules stand in the guide, "Testing without waiting". Paul has one message for each app. Measured on 2 January: Cauldron 48 minutes a full run (it lacks `FreshFrames.kt`, as Skewer and Roost do), Hearth 35 (21 of them comparing pictures), Roost 25 and Woodpile 7 for testing released code a second time.
  Tried here: `tools/firelight-pictures.py` against the old ones of Hearth and Cauldron, the same result; `tools/already-tested.sh` with Roost's runs. Look at the times in the next reports.
  - *Done:* Ember (`4b8bdda`, checked 2 January, 10:09): the picture tool works on GitHub, 56 seconds are 2 now, a full run 7:09, `[only <class>]` is new there; 472 tests and 354 pictures as before. Wildfire (`7a25623`, checked 10:11): 4.8 minutes, were 5.9; 699 tests and 520 pictures as before. Woodpile (`74e81a8`, checked 10:13): 5:45, were 6:48; 731, 78 and 13 tests and 400 pictures as before; its release without a second test is read closely and right, but first runs with its next version: look at that release. Roost (`3172722`, checked 10:25): pictures 4 minutes, were 16; 462 and 17 tests, the lockout test and 371 pictures as before; its release is read closely and right, first run with its next version. Its full check still takes 24 minutes, all of it the lockout test: suggested to Paul to run its two halves (without and with a combination) on two machines. Open: Hearth (has no `[only …]` yet: tell it where to copy it), Cauldron, Skewer. `tools/already-tested.sh` has not run on GitHub yet.
- **Wildfire: hints over a web page (Paul, 2 January).** With "Button hints" on "With the cursor", a window or the address bar over a page has its hints right on the page. Wildfire's chat has it on its own list, with a proposal; a mockup comes first.
- **Skewer plays no interface sounds in its quick menu over a game (Paul, 2 January, 08:48).** A fault, read in the code, not tried: the menu asks for them (`MenuFeel`, `SkewerLook.word`), but `FireSounds.init` is only called in the main process (`SkewerPages.attach`, `Layers.cover`), never in the game's (`:game`), so nothing is loaded. The chime stays silent over a game.
  Suggested to Paul: after Skewer's report on rc32 and before its release, so nothing is added while it builds.
- **"See-through menus" (Paul, 2 January):** in kit beta and in `rounds/rc32.md`, with a table of what is glass and what is solid. The tabs, the round buttons, "Apps", "Random" and "Builds" stay as they are (Paul, 06:14). Not provable here: how smooth it is on a device, above all Skewer's quick menu over a game and Wildfire's over a web page.
  The apps whose backup holds the settings stop before the release of rc32: read that report here first.
- **"B Back" in every window, "B Cancel" only where something changed is taken back (Paul, 2 January).** Lists where several are chosen still say "B Back" in Cauldron, Wildfire and Skewer: in rc32.
- **The bar behind an open menu or window stays light (Paul, 2 January, 06:38).** The guide let the dimmed layer end above the bar, so the bar's ground looks like a light strip. Decided (06:39): the dimmed layer covers the whole screen, only the hints on it stay bright, in all apps (`mockups/28-bar-behind-menus.jpg`). In the guide and in `rounds/rc32.md`. The app chats got the message for rc32 before that: tell them to read the page again with "start".
- **Skewer, Roost and Woodpile end on Hearth's Home when closed from "Apps" (Paul, 2 January, 06:50).** Cause, read in the code: the three close while B goes down, and Hearth takes the letting go of B for a press of its own. In `rounds/rc32.md` for both sides. Not tried on a device. The rule stands in the guide under "Closing an app" (Paul, 06:51).
- **Answers to the message for rc32** (each checked here against the code before "start"): Hearth (`54b94e6`, only its status page changed): its list is complete, also the bar and B. Its six suggestions are good: "Download again", "Emulator", "Add a platform" and "Bring something over" solid; the setup keeps its pill and the download card;
  "Stop" only where it works, else "Close"; "B Cancel" in "Set up …" and "Match the sticks"; smaller letters for a name that doesn't fit on "Continue"; text size as it is. The crash page is drawn first. Paul has the answer to paste. All seven have answered (07:01), and nothing is missing in any list. The answers stand in each app's part of `rounds/rc32.md` (Paul's yes, 07:07). He has one message "start" for all seven; Hearth and Skewer show pictures first. Woodpile and Ember each saw another chat push to their status page: only one chat of an app may build.
  Cauldron (`4ee8bee`, only its status page changed): complete, also the bar and B. Advised to Paul: "Download again" solid; the pause menu changes on 4:3 alone; a core's download stays in its row while "Cores and BIOS" is open and shows the sign elsewhere, because today it can't be seen once the page is left.
- **A fault in kit beta, found by Cauldron and confirmed here in the code (`FireStills.enter`):** a glass menu or list that comes back after a solid window ("Artwork and details" after "Change artwork") takes a new still while the solid window is still on the screen, and shows it blurred. Suggested: the first still is kept as long as any window is open, with one call of the kit around an app's windows.
  Fixed with `FireStillKeep` (Paul's yes, 07:00), tested: five windows one after the other, one still. The long text of the switch is shorter and names no quick menu. On `main` with two sentences for the guide (Paul, 07:07).

## The big check: all decided (Paul, 1 January)

Done three times on 1 January. **The 23 points and three choices stand in `mockups/README.md`,** with pictures, places in the code and a list for each app; the canvas "Firelight big check, findings and fixes" has the same numbers. Paul agreed to all of them. Paul has one message for all seven chats: put your points on your list, build nothing.
Six of seven have answered, only Roost is open (it gets 21 as Woodpile has it, the same code): Skewer (`88b7b152`, its lines for Animations and Vibration are in the README at 19); Woodpile (`2fe2988`; a question from a copy always waits, even behind a newer message; its next version touches the messages of copying, so read that code closely: only messages and sounds may change); Hearth (`49fd9bf`) and Wildfire (`e393a58`), all noted, their questions answered (Paul, 1 January; the answers stand in the README at 2, 15, 17, 19 and 21); Cauldron (`d1ca8b81`, all noted; its next version stops before the release, for 10, a new setting in the backup, and 11, the new 4:3 pictures); Ember (`74465da`). Its 13: where the badge has no room beside "Select", it goes and the word stays (Paul, 1 January).
Cauldron's own status file says the rows of buttons on its tour cards stay as they are: 23 replaces that.

**No picture:** large letters in Hearth, Cauldron, Wildfire, Woodpile, Roost; Light and AMOLED in any shape but 16:9 (a few in Skewer and Ember); settings pages in Cauldron on 4:3, square and phones sideways, in Ember and Wildfire on phones sideways; Hearth's own page after a crash.
**Not proved:** that each test fails when its fault comes back. That needs a test branch, on his word.

## Open

- **To try on the device, with Hearth rc26, Roost rc5, Cauldron rc24 and Skewer rc12:** the sound when the power button turns the screen off, also over a game; "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
  then a start from Roost ("Hold to play") up to the game, with Roost's card in Cauldron and Skewer; a real restore in Skewer with mods and cheats installed
  afterwards. The backup before an update first runs with the update after these versions.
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

- Android's text size, for all apps together. A search in the settings of the five apps without one (Paul: after 0.3.0).
- After the final 0.3.0: `firelight-kit` and `skewer-trial` become `next`. Not before everything is merged, because renaming closes the
  open pull requests.
- Discord in Hearth: only "Playing <game>", off at first. First check that it lasts while a game runs and that its SDK fits the licence.
- Hearth and Cauldron together: the second copy of the backups in `Documents/Hearth` ends.
- Roost: a backup of its settings, without the combination.
