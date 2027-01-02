# Status

Up to date on 1 January 2027. How this chat works is in `CLAUDE.md`. What was done before is in git.

**Newest kit: alpha (`283e6b6`, first `0516fda`), 44 in the code.** The round 0.3.0-rc31 with it: `rounds/rc31.md`. All seven are building since the evening of 1 January; Paul tries the glass in Hearth when it is out.

## The apps

| App | Newest test version | Checked here | Now |
|---|---|---|---|
| Hearth | 0.3.0-rc31 (`b9b16a7`) | yes, the changes | released; three points for the next version are decided |
| Cauldron | 0.3.0-rc31 (`b0ef6eb`) | yes, the changes | released |
| Skewer | 0.3.0-rc31 (`9f95be0`) | yes, the changes | released |
| Ember | 0.3.0-rc31 (`973ae14`) | yes: all changes to the code, both test runs on GitHub, about 25 of the 92 new and changed pictures, the released file; not the whole app | Paul tries it |
| Wildfire | 0.3.0-rc31 (`21fc295`) | yes: all changes to the code, GitHub's log, about 40 of the 88 new and changed pictures, the released file; not the whole app | Paul tries it |
| Woodpile | 0.3.0-rc31 (`40766fc`), released | yes, before its release: all changes to the code, GitHub's log, about 30 of the 90 new and changed pictures; the code for copying, moving, backups and the trash is unchanged | Paul tries it, above all the glass; then it gets the message about the sign for running work |
| Roost | 0.3.0-rc31 (`9f876cf`) | yes, the changes | released |

All have kit 43 and are pre-releases; nothing of 0.3.0 is merged into an app's main branch. Nothing was tried on a device by this chat.

## Next steps

1. All seven are out and checked against their messages (1 January).
2. The big check is done (1 January, three passes). Not proven one by one: hints that change their word with the focus, spacing of tiles, TalkBack. No test was run with its fault put back. Everything it found is decided, below.
3. The round rc31: all seven are building. Check each report here. Cauldron and Woodpile stop before the release, and their reports come here.
4. The full versions, each on Paul's word: Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last.

## Kit alpha (Paul said "build" on 1 January; it was "kit 44" before)

- Written on the branch `kit-alpha` (`bc2a45f`): everything of the list below, the guide and `CHANGES.md` too. Tried in Ember on `kit-alpha-test` (can't release). It compiles with Cauldron's older Compose (BOM 2024.02.02) as well.
- **All seven apps make 0.3.0-rc31 with it (Paul, 1 January):** from then on a round has one number for all apps.
- Not provable without a device: that the still is taken before the menu is drawn, and how fast the glass comes. Paul tries it first thing in Hearth.
- The twelve accents on Light, from the kit's own run: Amber B7803A, Mint 57A08B, Blue 4A78B7, Violet 7562B7, Pink B75982, Red B74B4B, Orange B77335, Yellow AE9533, Lime 76A03E, Cyan 3599A6, Grey 8F9299, Flare B4510A.

- **The glass has 82 % and stronger colours (Paul chose B, 1 January).** The instructions for the round stand in `rounds/rc31.md`.
- **"Accounts and keys" the same in Hearth and Cauldron** (Paul's yes, 1 January): Hearth's window in both. What Cauldron stores stays as it is.
- **Every text in "About this setting" fits** (Paul, 1 January; "Private by design" in Ember was cut): the kit fits the letters to the room on a device with large ones, and each app tests every text with `FireAboutFit.cut`.
- **Ember's whole run with it is clean** (404 tests, no old picture changed, run 53168490214). The tests of every app got slower from one to the next, by a thread that Robolectric leaves behind: `testing/QuickClock.kt` cures it.
- Done: on `main` on 1 January. Hearth's part of the round was compared point by point with its own list, the drawings and its code (Paul asked): six things were missing and are in. The other six were compared with their lists and drawings in the same way: small gaps in Cauldron's and Skewer's part, closed. When Hearth's rc31 changes the kit, look at the round again before they start.
## What it contains

- **Point 2, take care:** Hearth hands over its accent darkened on Light already (`accent` of its look, `hearthAccentBase` at a start), old versions too. So `firePal` must not darken by itself: one function of its own for an app's own accent, called once. The contrast for small text is worked out from whatever colour comes, doing it twice changes nothing. The function darkens by the same 22 % as Hearth does today, so a colour taken by its name (Skewer, Woodpile, Roost) is exactly Hearth's. Check Flare. Every app's message gets the twelve accents on Light as fixed values for its test, read from the kit's own run, not worked out by hand (Skewer asked). Test both ways into each app.

- **The menus (decided by Paul, 1 January):** the Start menu (`FireMenuPanel`) and the menu on X (`FirePopupMenu`) get the same glass in every app that has them (Hearth, Cauldron, Skewer, Woodpile), 82 % solid as
  `pal.onArt()` has it (today 95 % and solid), with a blur: one still of the screen, blurred with `fireBlur` when the menu opens, never `Modifier.blur`. It has to open as fast as now, else solid first and the glass
  fades in. Solid on AMOLED, over a game and over a web page (so Wildfire's small menu stays solid). Hearth draws its X menu itself. Show Paul Light before any app gets it. For the guide, in the same go: "The Start menu
  and the menu on X are the same blurred glass, 82% solid: a still of the screen behind them, blurred once when they open. They are fully solid on AMOLED, over a game and over a web page."
- **A preview of the theme (decided by Paul, 1 January; his picture "Theme page, proposed"):** in all seven apps, in Look and sound, the panel at the right shows a small picture of the app in the theme of the row that has the focus, in place of "About this setting": "PREVIEW · LIGHT", the picture, one sentence.
  Each app has its own picture, in the chosen accent. Only on the four theme rows; where there is no panel, no preview. The second lines stay the guide's ("Light background" ...), the hint keys stay light. Suggested: "Follow system" is half Light, half Dark; a row that Hearth locks keeps "Set in Hearth".
  The guide's sentence goes in with the kit.
- `FireSettingRow` gets `onLockedTap`: a tap on a row that Hearth locks says "Hearth sets this". Ember's message forgot it; Wildfire catches the tap itself until then.
- `FireScrollTabs` keeps the open tab whole when the row gets narrower (a sign beside the time). Hearth and Cauldron too.
- `FireTile` takes a smaller size for a name with a word too long for it. Hearth draws it itself until then (`HearthTileSmallName`).
- Wildfire's tree with a flame goes into `FireIcons`.
- With kit beta: the comment at `onLockedTap` says "for A too", that is wrong (A does nothing on a row Hearth sets; Roost's chat found the clash).
- `FireIcons.jump` and `FireShortcutTile` stay until no app uses them.

## For the apps' next versions

- **Compare in all apps before the next round:** the second line of "Learn the confirm button". Cauldron has one, Roost none.
- **Cauldron on a real 4:3 screen (960 x 720), seen with rc31, the same in rc29; the message for its list is given to Paul (1 January):** only at the handheld size (larger 4:3 screens keep theirs, where all seven rows fit; suggested, waits for Paul): the pause menu like the one on 3:2 (`on32`: saves at the left, one column that scrolls; its gaps, not 4); the "Continue" row lower, so about a quarter of the next covers shows, as on square.
- **Kit beta is not being built: only when Paul says "build kit beta" (again 1 January, 23:08).** Until then points are only collected here.
- **Kit, setup on 4:3 and square (Paul's yes; the sentence stands in the guide, the kit does it with beta):** where a step needs the room the small logo above the title goes (Cauldron's first step with Hearth: the last line is cut). The guide has that for upright already. Sentence: "Where a step needs the room, the logo goes; only then does the step scroll."
- **Skewer, seen in the first pictures of "Join a room" (rc31), Paul's yes (1 January), the message for its list is given to him:** the page still has Peanuts' frame: no time and battery, no hints, a grey scroll bar over the rows, a list that ends hard, no gap below the header, a check on every room as if it were chosen, a long room name cut on 4:3 and phones. Suggested: the guide's frame, picture first, in the next version. Look at "Host a room" with it.
- **The blurred glass goes again (Paul, 1 January, 22:17).** The first point was only that the Start menu (95 %) and the menu on X (solid) looked different. So with kit beta both are the same solid surface, a window's (`fireSolid`), in every theme; no still, no blur, `FireStill.kt` and its tests go. The quick menus stay as they are: nothing planned for Hearth, Wildfire and Skewer any more, and none of it for small windows. rc31 keeps the glass until then; nobody builds an extra version for it. **His yes (22:20):** everything that opens on top of a page is solid, both menus and all windows; no 95 % anywhere. The guide's text, approved, goes in with the kit in place of the three lines about the glass: "**The Start menu and the menu on X have the same surface: solid, in the colour of a window,** in every theme. Nothing shines through. The kit draws it (`FireMenuPanel`, `FirePopupMenu`); an app never draws a menu's surface itself." The apps' messages: `FireStill.test` goes out of their picture tests, and the line about the glass out of Cauldron's list. On `kit-beta` the fix for the menu that moves stays, the commit `68b4bd3` (colour of the glass) is replaced by this.
- **Hearth, seen with rc31, Paul's yes to all three (1 January); the message for its list is given to him:** a page of its own after a crash, as the guide has it for every app (it has none; `rounds/rc31.md` wrongly asked for a picture of it), picture first; the title "Home and layout" gets smaller letters on square with the quick menu; the line under "Simulate screen" is "Shows Hearth as on another screen". Look at Ember and Cauldron for that page too: no code for it found in Ember, in Cauldron only for a game.
- **Kit: a card of the settings' first page grows with large letters** (Skewer's report of rc31, phone upright): beside a name in two lines its line is cut ("Mods and cheats", "Import, order"). Look at it in all seven apps with large letters.
- **Windows too low because of the bar: looked for in all seven apps (Paul asked, 1 January).** Only Hearth's artwork window (in its rc31). Windows with pictures exist only there and in Cauldron, whose own goes over the bar. Every other list shows four rows or more and scrolls.
  Tight, but not by the bar: Wildfire's "Downloads" (two whole rows with its button), "Bookmarks" on 4:3 and square (two) and "History" (three), because its windows begin below the time (`belowTime`, on purpose). **Decided (Paul, 1 January):** these three lists begin 12 from the top in the next version, over the time, for half a row more.
- **Ember:** the quiet line for an empty clipboard history (Paul, 1 January; it is on Ember's own list). Seen here in rc31: on the G2 with large letters the "Y" on the tour's key "Select" all but touches the word (`tour_edit_g2_large_controller`); where there is less than 2 between them it should go, as on the lower keys.
- **Kit, for the next version (reported by Paul, 1 January, in Woodpile rc31): a Start menu that doesn't fit whole moves down a little right after it opens.** `FireMenuRows` knew its rows' heights only after the first picture, since kit 43, so in every app that uses it. Fixed and tested on the branch `kit-beta` (`e8117f2`), comes with the next version, not rc31 (Paul, 1 January). If an app reports the jump in rc31: known.
- **Hearth, Cauldron, Woodpile, after rc31 (Paul's yes, 1 January): one sign for running work,** `mockups/24-work-sign.jpg` and "Work that is counted" in the guide. The loading line and the pill go (Hearth: `Overlays` in `AppRoot.kt`, drawn over the windows; Cauldron: `BusyLine` in `Library.kt`; Woodpile: `Line` in `Root.kt` for counted jobs), in Hearth the card of a download too.
  Perhaps as a part of the kit, from Woodpile's `JobSign`. Pictures in every shape, over tabs, with a window open, and the longest words.
- **Every app whose tests are still slow with `QuickClock`:** `testing/FreshFrames.kt` too (found by Woodpile's chat: 3 minutes in place of 22). Not while an app is building.
- **Wildfire (found in rc31, older):** a permission that is given says "On" in "Access", the other apps say "Allowed" (`Settings.kt`, "Notification access" and the rows of `Ask`). "Default browser" is no permission and keeps "On" and "Off".
- **Ember: "Follow system"** is in rc31 after all (Paul, 1 January, 19:39); the details stand in `rounds/rc31.md`, and the guide says "Every app has all four".
- **Hearth, Cauldron:** "Artwork and details", "Change artwork", "Download again", "Change name", "Wide cover" (both have the full text on their lists).
- **Cauldron, 3:2 and 4:3:** with "Continue" the lowest line of a game's page is cut beside the hints, also "Played … · Auto save …" where no core stands below it; the guide says it is always whole. Suggested: where it doesn't fit beside the hints, the words end above them (message given to Paul).
- **Skewer:** the tour over Showcase on square isn't tested. The window of the session card (`SessionCard`, over a game): its buttons are wider than square and upright screens; it gets fixed (Paul, 1 January; message for its list given to him).
- **Woodpile, Wildfire:** the screen tests take long (22 of 25 minutes allowed; 16 instead of 10.5). Make them quicker or split them, without dropping one.
- **With kit 44, every app that matches Hearth:** a tap on a row Hearth locks says "Hearth sets this".
- **The files `docs/GUIDE-CHECK.md` stay in all seven apps** until the big check is done (Wildfire asked to delete its own).
- Skewer, Wildfire and Woodpile had two chats each on 1 January: one of each stays, as with Ember.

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
