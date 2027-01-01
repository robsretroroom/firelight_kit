# Status

Up to date on 1 January 2027. How this chat works is in `CLAUDE.md`. What was done before is in git.

**Newest kit: 43 (`e81ab4d`).** The guide on `main` is newer than the kit: the sentences since then need no new kit.

## The apps

| App | Newest test version | Checked here | Now |
|---|---|---|---|
| Hearth | 0.3.0-rc30 (`e9496ff`) | yes | waits; the words for the artwork are on its list |
| Cauldron | 0.3.0-rc29 (`1f32d89`) | yes | waits; the words for the artwork, and the lowest line of a game's page, are for its list |
| Skewer | 0.3.0-rc16 (`e6dda7d`) | yes | waits |
| Ember | 0.3.0-rc24 (`4ecf900`) | yes (rc23 with it) | waits; only kit 44 is on its list |
| Wildfire | 0.3.0-rc20 (`d99f1ef`) | yes | waits; rc20 has the bars while scrolling, only Paul can try them |
| Woodpile | 0.3.0-rc12 (`0a5716e`) | yes | waits, nothing on its list |
| Roost | 0.3.0-rc10 (`784ef9a`) | yes | waits |

All have kit 43 and are pre-releases; nothing of 0.3.0 is merged into an app's main branch. Nothing was tried on a device by this chat.

## Next steps

1. All seven are out and checked against their messages (1 January).
2. The big check is done (1 January): all 355 points read and most of them looked up in the code, about 200 pictures compared. Not proven one by one: hints that change their word with the focus, spacing of tiles, TalkBack. No test was run with its fault put back. What it found waits for Paul's picks, below.
3. Kit 44, only on "build kit 44", and the next versions with their lists.
4. The full versions, each on Paul's word: Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last.

## For kit 44

- **The menus (decided by Paul, 1 January):** the Start menu (`FireMenuPanel`) and the menu on X (`FirePopupMenu`) get the same glass in every app that has them (Hearth, Cauldron, Skewer, Woodpile), 82 % solid as
  `pal.onArt()` has it (today 95 % and solid), with a blur: one still of the screen, blurred with `fireBlur` when the menu opens, never `Modifier.blur`. It has to open as fast as now, else solid first and the glass
  fades in. Solid on AMOLED, over a game and over a web page (so Wildfire's small menu stays solid). Hearth draws its X menu itself. Show Paul Light before any app gets it. For the guide, in the same go: "The Start menu
  and the menu on X are the same blurred glass, 82% solid: a still of the screen behind them, blurred once when they open. They are fully solid on AMOLED, over a game and over a web page."
- `FireSettingRow` gets `onLockedTap`: a tap on a row that Hearth locks says "Hearth sets this". Ember's message forgot it; Wildfire catches the tap itself until then.
- `FireScrollTabs` keeps the open tab whole when the row gets narrower (a sign beside the time). Hearth and Cauldron too.
- `FireTile` takes a smaller size for a name with a word too long for it. Hearth draws it itself until then (`HearthTileSmallName`).
- Wildfire's tree with a flame goes into `FireIcons`.
- `FireIcons.jump` and `FireShortcutTile` stay until no app uses them.

## For the apps' next versions

- **Hearth, Cauldron:** "Artwork and details", "Change artwork", "Download again", "Change name", "Wide cover" (both have the full text on their lists).
- **Cauldron, 3:2 and 4:3:** with "Continue" the lowest line of a game's page is cut beside the hints, also "Played … · Auto save …" where no core stands below it; the guide says it is always whole. Suggested: where it doesn't fit beside the hints, the words end above them (message given to Paul).
- **Skewer:** the tour over Showcase on square isn't tested. The window of the session card (`SessionCard`, over a game): its buttons are wider than square and upright screens; it gets fixed (Paul, 1 January; message for its list given to him).
- **Woodpile, Wildfire:** the screen tests take long (22 of 25 minutes allowed; 16 instead of 10.5). Make them quicker or split them, without dropping one.
- **With kit 44, every app that matches Hearth:** a tap on a row Hearth locks says "Hearth sets this".
- **The files `docs/GUIDE-CHECK.md` stay in all seven apps** until the big check is done (Wildfire asked to delete its own).
- Skewer, Wildfire and Woodpile had two chats each on 1 January: one of each stays, as with Ember.

## Found in the big check, waits for Paul's picks

Done on 1 January: the 355 points compared with the code (in Wildfire and Woodpile partly by searching, not line by line), about 2,000 pictures looked at, most of them small; near-duplicates, old boards and single parts left out. Nothing is in a message yet.

**To correct:**
1. **Kit, "Starting":** a name in two lines stands at the left edge, no margin, not centred (`FireStarting`; Skewer's own start too).
2. **Cauldron, settings on wide screens:** rows lose their second line beside "About this setting".
3. **Menu on X:** Hearth on narrow screens is a wide window; Cauldron is always at the right and 372 wide, the whole screen on a phone, and has an empty strip at its end on a phone sideways. Guide: 300 wide, beside the item.
4. **Cauldron, 4:3:** 29 tests use 1024 x 768 (669 x 502 units); a handheld has 623 x 467 (960 x 720). The pause menu takes another way there (`on43`, 492 high), which no picture shows.
5. **Cauldron, tour by touch on a narrow card:** "Skip tour" stands alone in the second line; the guide wants "Back" and "Skip tour", then "Next".
6. **Cauldron:** no "Vibration" under "Sound and feel".
7. **Hearth:** second lines in Settings are cut with "..." (Start screen, Return to the last game, Icon pack, Interface sounds).
8. **Hearth, view Cards on 4:3 and square by touch:** the details under the cover are cut.
9. **Hearth, 3:2:** a game's page keeps a fixed 400 for the hints, the last line may be cut (code only).
10. **Hearth, "Order of platforms":** no back button and no clock in the header.
11. **Skewer over a game, phone upright:** buttons below each other touch.
12. **Skewer:** the quick menu takes focus and buttons while it still slides in (`SidePanel.open`); the guide: only when fully open.
13. **Ember, tour with large letters, phone sideways:** the word on the key "Select" touches its lower edge.
14. **Wildfire, Settings:** seven accent colours in the first row, six everywhere else.
15. **Kit:** "STEP 1 OF 4" is pale on Light; a held hint's touch area is only the hint, not the height of the bar.
16. **Words:** Hearth's questions have "Confirm", the other apps name the action ("Restore", "Delete"); "Main ROM folder" and "ROM folder" against "Games folder"; Wildfire "Version X is out", the others "<App> X is available".

**Paul decides:** Hearth's tile "Theme" (A changes it at once; guide: a choice of three or more unlocks first); "›" after a value (the kit draws it, Hearth and Cauldron don't); "AndroidX and Jetpack Compose" as one licence row; Woodpile's tiles 14 apart (guide 24).

**No picture:** large letters in Hearth, Cauldron, Wildfire, Woodpile, Roost (Hearth and Wildfire have no test with them either); Light and AMOLED in any shape but 16:9 (a few in Skewer and Ember); settings pages in Cauldron on 4:3, square and phones sideways, in Ember and Wildfire on phones sideways, in Hearth, Ember and Skewer few on 4:3 and square; Hearth's own page after a crash.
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
