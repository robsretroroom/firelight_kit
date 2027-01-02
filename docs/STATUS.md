# Status

Up to date on 2 January 2027. How this chat works is in `CLAUDE.md`. What was done before is in git.

**Newest kit: delta (`c9d77cb`), 47 in the code,** on `main` since 2 January, with its lines in the guide (Paul's yes, 19:40). No app has it yet. **0.3.0-rc33 is released in all seven apps** (2 January, 17:09; `rounds/rc33.md`). The next one, rc34, begins with Skewer.

## The apps

| App | Newest test version | Checked here | Now |
|---|---|---|---|
| Hearth | 0.3.0-rc33 (`2eadd03`), kit gamma `3246816` | yes: the changes to the code, GitHub's log, all 99 new and 303 changed pictures small, commit and both checksums; not the whole app | released |
| Cauldron | 0.3.0-rc33 (`ea54b3f5`), kit gamma `3246816` | yes: the changes to the code, GitHub's log (704 tests), all 27 new and 39 changed pictures small, the new release step, commit and checksum; not the whole app | released |
| Skewer | 0.3.0-rc33 (`96d2990`), kit gamma | yes: the lost setting read closely, the other changes, GitHub's runs, all 82 new and the 27 last changed pictures small (not the 73 changed before), commit and checksum; not the whole app | released |
| Ember | 0.3.0-rc33 (`7063232`), kit gamma | yes: the changes to the code, GitHub's log (480 tests), all 5 new and 107 changed pictures small, the G2's keyboard at full size, commit and checksum; not the whole app | released |
| Wildfire | 0.3.0-rc33 (`78190b4`), kit gamma | yes: the changes to the code, GitHub's log (750 tests), all 31 new and 4 changed pictures small, commit and checksum; not the whole app | released |
| Woodpile | 0.3.0-rc33 (`1677c7b`), kit gamma `3246816` | yes: the changes to the code, GitHub's log (805, 78 and twice 14 tests), all 150 new and changed pictures small, the release step, commit and checksum; not the whole app | released |
| Roost | 0.3.0-rc33 (`0d38f3b`), kit gamma | yes: all changes to the code, GitHub's log (492 and 17 tests, both halves of the lockout test), all 23 new and 39 changed pictures small, the release step, commit and checksum; not the whole app | released |

All are pre-releases with kit gamma; nothing of 0.3.0 is merged into an app's main branch. Nothing was tried on a device by this chat.

## Next steps

1. **rc34 is running (2 January, 20:46).** Paul has two messages, for Skewer and for Wildfire's trial; both reports are open.
   - **Skewer's report:** read the code against `rounds/rc34.md`: both kinds of pages (one `Layer` for the main screen, one for each activity), nothing of Peanuts' screen shining through, every way out of "Share" over a game, and the new entry on the list of what stays out of the backup. Then the log, the changed pictures, and what it says was wrong in the kit or its instructions. Paul releases it on his word and tries it on the G2.
   - **Wildfire's report** (`scroll-bar-test`): the extension's rights, that nothing of it is in `firelight-kit`, and its list for Paul. He tries the alpha; then in or out.
   - **Then Hearth and Cauldron:** correct the kit and the round first if anything came up, look for the same in all seven, hold each message against the app's newest code. Hearth hands over its icon pack, which Wildfire and Woodpile need for their tests.
   - Every message ends and is built as `CLAUDE.md` says; each app stops before its release in this round.
   - Still to try from rc32: the sounds of Skewer's quick menu over a real game.
2. Only one chat of each app may build: Woodpile and Ember each saw another one push.
3. The full versions, each on Paul's word: Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last. Before each one the whole app is checked once.

## Kit gamma (Paul: "Yes, build gamma", 2 January, 13:11)

- **In it:** the sign for running work in one place (`FireCameraStrip`, `FireBottomBar` with `workRoom`, `FireWorkPill`); the window for "Share" and "Open with" (`FireShare.kt`); the menu on X on the Start menu's line, with the page's bar staying below it (Paul, 13:18 to 13:22); menus stand from the first picture, also in Hearth (13:17); parts of the quick menu and old comments put right. Pictures: `mockups/36` to `38`.
- **Tried:** 54 tests of the new parts and the 65 of kit beta, all passed, also with Cauldron's older Compose; Ember's 338 old pictures are as in its rc32. All of it in this chat's workspace; on GitHub Ember's branch `kit-gamma-test` builds with it, and can't release anything.
- **Not provable here:** Hearth's real menu rows, the bars and strips the apps draw themselves, icons of real apps, and everything on a device. Look at it in the reports.
- **Decided here, not asked:** the menu beside a held link in Wildfire, and small menus beside a button, stay beside what they belong to.
- **A kit can be tried in a chat's own workspace,** without GitHub: clone Ember, check out `kit-gamma-test` and copy the kit's `kit/` over the one in the submodule, then run the test class as Ember's `CLAUDE.md` says under "Here". The pictures land in `app/build/screens`. `*.FirelightShotsTest` draws Ember's 338 old ones in 2 minutes.

## The next round (0.3.0-rc34, kit delta)

**Kit delta (47) is on `main`, built on the branch `kit-delta`** (Paul: "build the kit delta", 2 January, 18:25) and tried in Ember's branch `kit-delta-test`: 70 tests of the new parts, also with Cauldron's older Compose; those of gamma, beta and the glass; Ember with the movement in it, all 651 tests; 388 pictures the same to the pixel; on GitHub too (run 53336554246), with the release build. **Corrected on 2 January in the evening,** after Paul asked whether the usual mistakes are gone: the kit was held against the code of the other six apps. Pages that draw their own background (Skewer, Wildfire, parts of Hearth and Cauldron) would have moved it along or let what lies below shine through. Now it stands still, and `ground` covers what lies below; Ember's whole run, 654 tests. The places in each app's code are named in the round. **Skewer goes first, alone (Paul, 2 January, 19:40),** because it differs most from Ember; it has its message. Every app stops before its release, and its report is checked here. Paul tries Skewer on the G2 before the next two start. Then in twos, each held against its newest code first: Hearth and Cauldron, Wildfire and Woodpile, Ember and Roost (20:26). A fault in one is looked for in all seven. **Wildfire tries its scroll bar already now,** on a branch `scroll-bar-test` without a release, with only `FireScrollBar.kt` of the kit; it has its message. The engine can't run in its tests, so Paul tries the alpha app on real pages. `rounds/rc34.md` and pictures 40 to 53 have every point.
**Not provable here:** the picture of a closing menu (`PixelCopy`, only on a device; without it the menu is simply gone), icon packs of real apps, which entries "Print" the G2 really has, and Wildfire's extension.

## For the apps after rc32

Everything that stood here is in `rounds/rc33.md`, with pictures 29, 30 and 33 to 38.

- **Roost, next version:** the long text of "Remove image" isn't true while the last game's artwork shows. Suggested to Paul: "Takes your image off the lockscreen. The picture itself stays where it is." (Paul's yes, 2 January, 17:31).
- **Hearth, its next version: a change can get lost during an import** (read here on 2 January, real but rare). `importFrom` in `AppViewModel.kt` works on a copy of everything and writes it back whole (`store.replace`): a favorite or a played game from that moment is gone. It has to put only what was imported into what is there then. It makes Hearth stop before that release. Until then X, Y, L1, R1 and Start are blocked during an import.
- **Woodpile, next version:** only the long menus on X (below). Its release step without a second test run worked (rc33, 15:51).
- **The sign's room with the ember alone** is put right in kit gamma (`3246816`, Paul's yes 15:31; 128 tests, no other picture changed). Woodpile and Cauldron take it in rc33 if their full run hasn't begun; Hearth took it in rc33 by itself (`ae093bf`). The other four have no sign and stay on `a0cf8f7`.
- **For the next kit (delta):** in a bar too full for the sign's room, the hints still move once when the number takes the place of the ember alone (Woodpile's rc33: marked files and archives on square, search results on 4:3, search results and a song on the smallest 16:9; Cauldron expects it only on the first page of its settings on square, not tried). There the sign has to count with the width of two digits too, from the moment it comes.
- **Wish for the next kit (delta): the same animations in all apps** (Paul, 2 January, 17:31). Focus, tabs, quick menu and setup come from the kit already. Pages fade in Hearth (180), Woodpile and Roost (160) and change at once in Cauldron, Ember and Wildfire; menus and windows are there at once everywhere; only Hearth's messages fade. Proposed: one part in the kit for pages, menus, windows, messages and backgrounds. Paul has a moving mockup with four ways (1 small movement, 2 only fading, 3 out of the button, 4 sliding); he chose the menus from 3, everything else from 1 (17:42; `mockups/39-same-animations.html`, "Chosen"). The guide has the text (his yes, 17:53).
- **For the next kit (delta):** the tiles of `FireShareCard` end within a row where more follow, as `FireMenuRows` does (Skewer, 16:9: nothing shows the third row). Wildfire does it itself since rc33 (`ShareView` in `Share.kt`: the edge goes through the names of a row, a tile counted to the first line of its name); that goes again with the kit.
- **Wish for the next kit (delta): matching icons in "Share" and "Open with"** (Paul, 2 January, 17:53). Suggested: while an app matches Hearth, the icons of Hearth's icon pack. Hearth hands over the pack's package as a new column beside `seeThrough`; its `IconPacks.kt` goes into the kit; Skewer, Wildfire and Woodpile need the four icon pack actions in `<queries>`. His yes (17:57): what the pack doesn't have keeps its own icon. "Print" gets an icon drawn in the style of the apps' own icons and stands there once. Android's print service has two entries with that name, one for pictures, one for PDFs; a second print app adds its own. Kept is the one used last, else Android's; "Android's menu" still has all. The plain printer (his yes, 18:01), coloured as 53, B.
- **For the same round: Wildfire's own scroll bar** (Paul, 17:57; before it stood under "Later"). 4 wide, clear of the page's round corners, only while scrolling. GeckoView doesn't say how high a page is: it needs a small built-in extension of its own in the page that reads the height and hides the engine's bar, which was decided against before. Wildfire has to try that first. Ember (B), with the script: his yes, 18:01.
- **Skewer, next version: Android's popup still opens when a log is shared over a running game** (Paul, 17:53; read in the code): "Share log" in the game menu (`InGamePanel.shareLog`), the session report and the session card (`PeanutsTab`, `SessionCard`), and a build log from there (`SkewerShare.open` falls back where no screen of Skewer's covers it). The window over a stopped game (`overStopped`) shows how it can lie over a game.
- **Ember, next version:** at 480 x 320 the row with the focus in the list of "Controller" touches the soft edge a little (`ChoiceList` in `SettingsUi.kt`). To be put right (Paul, 17:53).
- **Woodpile, with its next version** (Hearth, Skewer and Cauldron have it in rc33): a menu on X that is too high: it may reach over the header, to 12 from the top or below the strip. In the guide, with the sign on a game's page (his yes, 16:03).
- **Quicker tests (Paul's yes, 2 January, 09:48; smaller rounds: no).** The rules stand in the guide, "Testing without waiting". Paul has one message for each app. Measured on 2 January: Cauldron 48 minutes a full run (it lacks `FreshFrames.kt`, as Skewer and Roost do), Hearth 35 (21 of them comparing pictures), Roost 25 and Woodpile 7 for testing released code a second time.
  Tried here: `tools/firelight-pictures.py` against the old ones of Hearth and Cauldron, the same result; `tools/already-tested.sh` with Roost's runs. Look at the times in the next reports.
  - *Done:* Ember (`4b8bdda`, checked 2 January, 10:09): the picture tool works on GitHub, 56 seconds are 2 now, a full run 7:09, `[only <class>]` is new there; 472 tests and 354 pictures as before. Wildfire (`7a25623`, checked 10:11): 4.8 minutes, were 5.9; 699 tests and 520 pictures as before. Woodpile (`74e81a8`, checked 10:13): 5:45, were 6:48; 731, 78 and 13 tests and 400 pictures as before; its release without a second test is read closely and right, but first runs with its next version: look at that release. Roost (`3172722`, checked 10:25): pictures 4 minutes, were 16; 462 and 17 tests, the lockout test and 371 pictures as before; its release is read closely and right, first run with its next version. Its lockout test runs in two halves on two machines since `5bebf71` (checked 2 January, 10:58: every step, limit and order as before, 18 of 18 situations in each half, a missing part stops a release): the full check takes 14 minutes, were 24. Hearth (`f20b93e`): under 12 minutes, were 32, with `[only …]`. Skewer: `FreshFrames.kt` didn't help (25 minutes with and without; 17 of a release's 28 are the emulator), so it is out again. Cauldron: 13 minutes, were 33 and 42 before. `tools/already-tested.sh` has not run on GitHub yet.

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
- **Hearth:** the test pictures `real_touch_phone_side`, `flare_showcase_light`, `real_set_update`, `real_art_square_cover` (seen in rc33's last run, 0.2 %) and `real_pictures_in_use_scrolled` can wobble by a few pixels. Only watch them; never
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
