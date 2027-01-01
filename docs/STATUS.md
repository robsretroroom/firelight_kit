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
2. The big check is done (1 January, three passes). Not proven one by one: hints that change their word with the focus, spacing of tiles, TalkBack. No test was run with its fault put back. What it found waits for Paul's picks, below.
3. Kit 44, only on "build kit 44", and the next versions with their lists.
4. The full versions, each on Paul's word: Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last.

## For kit 44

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

Done three times on 1 January; the canvas "Firelight big check, findings and fixes" shows each point with a drawn fix, with the same numbers. Second pass: each point against the code, the guide, its "Decided exceptions" and the apps' status files; the fixed sentences of the guide searched in all apps; about 900 pictures again, larger. Third pass: every point of the apps' own lists once more, and about 380 pictures larger; it found 18 to 20 and the cause of 2. Nothing is in a message yet.

**To correct:**
1. **Kit, "Starting":** a name in two lines stands at the left edge, no margin, not centred (`FireStarting`; also `HandWords` in Skewer).
2. **Kit, the accent on Light:** five apps make it 22 % darker themselves, Woodpile and Roost don't, so the same accent looks different. As small text ("STEP 1 OF 4") it is pale in all seven (contrast 1.2 to 3.4). Suggested: the kit does it, and gives small text 4.5 to 1.
3. **Hearth:** second lines in Settings cut with "..." (Start screen, Return to the last game, Icon pack, Interface sounds).
4. **Hearth, view Cards:** on 4:3 and square by touch the details are cut; on a phone "Play" has no play sign (`ScreensMain.kt` 925; guide: `iconFilled` in every shape).
5. **Hearth, "Order of platforms":** no back button, no clock.
6. **Hearth, phone upright:** the card of a download covers the app's name and the search button (`AppRoot.kt`).
7. **Hearth, 3:2:** a game's page keeps a fixed 400 for the hints, the last line may be cut (code only).
8. **Cauldron, settings on wide screens:** rows lose their second line beside "About this setting" (`Kit.kt` 828).
9. **Cauldron, setup on phones:** "Match Hearth" with a second line in two rows touches the row's edges (`LocalDenseRows`, 4 instead of 9).
10. **Cauldron:** no "Vibration" under "Sound and feel" (guide: always there; rumble under Controls is decided and stays).
11. **Cauldron, 4:3:** 29 tests use 1024 x 768 (669 x 502 units); a handheld has 623 x 467. The pause menu takes another way there (`on43`), which no picture shows.
12. **Skewer over a game, phone upright:** buttons below each other touch. "Button mapping": Paul wants the handheld drawn as in Ember everywhere (`HandheldPicture`, already in Skewer's settings; over a game `PadMapUi` draws Peanuts' controller). On 4:3, square and upright the picture goes, so the eight rows have room (Paul, 1 January).
13. **Ember, tour, large letters, phone sideways:** the word on the key "Select" touches its lower edge.
14. **Wildfire, Settings:** seven accent colours in the first row, six elsewhere (`Settings.kt` 409, no `most`).
15. **Access rows:** Hearth's have no ember or coal and no "Allow in Android settings", and say "Granted" and "Off" too; Cauldron's has "Allow in Android settings" as its value and opens Android without the own window first.
16. **Menu on X:** Hearth on narrow screens is a wide window; Cauldron's is always at the right, 372 wide, the whole screen on a phone, with an empty strip on a phone sideways.
17. **Words:** Hearth's questions say "Confirm", the others name the action; "Main ROM folder" and "ROM folder" against "Games folder"; Wildfire "Version X is out", the others "<App> X is available".
18. **Cauldron, pause menu on Light:** a white logo has no halo on the light still and is hard to read (`GameMenu.kt`).
19. **Shared settings** have other second lines in every app (Interface sounds, Sound volume, Vibration, Animations, What changed, Run the setup again). Suggested: fixed words in the kit.
20. **Skewer, "Join a room"** from a game's page: Android's round spinner (`RoomsView.java` 155, 277; code only). Over a game it stays as Peanuts has it.
21. **The chime, every app with updates (Paul's wish, 1 January; the table is on the canvas).** Suggested: it plays for news (found, finished, didn't work), also for the answer to "Check for updates" (silent in all six today), once when a download is finished (silent in all six),
   and for a failure or question that opens by itself (Hearth, Cauldron and Skewer don't). Silent for an answer that only explains a press: "Still downloading" (chimes in Hearth, Cauldron, Skewer, Wildfire), "Press B again" and "Downloading the update" (chime in Wildfire).
   Also: a version that Woodpile or Roost finds by itself behind an open window is told only a day later. The sentence is in the guide (Paul's yes, 1 January); the fixes wait for the next versions.

**Paul decides:** "›" after a value (the kit draws it, Hearth and Cauldron don't); "AndroidX and Jetpack Compose" as one licence row; Woodpile's tiles 14 apart (guide 24).

**Taken off the first list, they were wrong:** Hearth's tile "Theme", Skewer's quick menu while it moves and Cauldron's "Skip tour" are decided; a held hint already reacts in the whole height of the bar. Looked at again on Paul's wish: keep the first two; **decided (1 January), for the next versions:** change "Skip tour" in Cauldron ("Back" and "Skip tour" above, "Next" below), and in Hearth to put it beside "Back" as the others have it. Cauldron's own status file still says these rows stay as they are: its message has to name this change.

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
