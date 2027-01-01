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

1. **Cauldron:** beside "About this setting" its rows lose their second line (themes, Controller, updates); the guide wants one line, and for the themes in every app.
2. **X on a game (Hearth, Cauldron):** the guide wants a card 300 wide beside the item, in the middle where there is no room. Hearth on narrow screens: a wide window. Cauldron: always at the right, 372 wide with a cover, on a phone the whole screen (`GameSheetHost`).
3. **Cauldron, tests on 4:3:** 29 of them use 1024 x 768, which is 669 x 502 units, a tablet. A handheld has 623 x 467 (960 x 720). There `on43` in `GameMenu.kt` (492 high and more) never holds, so the pause menu scrolls as on 3:2, and no picture shows it.
4. **Cauldron:** no "Vibration" under "Sound and feel" for the menus.
5. **Hearth, 3:2:** a game's page keeps a fixed 400 for the hints (`ScreensShowcase.kt`), so the last line may be cut. Read in the code only.
6. **Words:** Hearth says "Main ROM folder" and "ROM folder", elsewhere "Games folder". The message about a new version differs: Wildfire "Version X is out: Settings, System", the others "<App> X is available", with or without where.
7. **"›" after a value** that opens a choice: the kit draws it, Hearth and Cauldron don't.
8. **Licences:** "AndroidX and Jetpack Compose" is one row in Hearth, Cauldron, Ember and Wildfire, single parts in Roost. The guide: one row for each part.
9. "STEP 1 OF 4" in the accent is pale on Light (kit).
- Screens without a picture: settings pages on 4:3 and square (Cauldron, Ember, Wildfire, Skewer: most; the cards in Cauldron and Woodpile), Hearth's own page after a crash, and phones held sideways in Cauldron, Ember and Wildfire.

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
