# Status

Up to date on 30 December 2026, 19:50. How this chat works is in `CLAUDE.md`.

**Newest kit: 40 (`56e4fca`).** All seven apps have it. Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and `docs/STATUS.md` on its work branch;
new chats start with those files.
**The way to the full versions (Paul, 30 December):** the round of test versions with kit 40 is done, and every one is checked here. Now Paul tries them on
the G2. If everything is fine, the full versions follow in the order under "Open", each on his word. Hearth, Cauldron, Skewer, Wildfire and Woodpile always
stop before a release that changes backups.

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc26 | 40 | yes |
| Cauldron | 0.3.0-rc24 | 40 | yes |
| Wildfire | 0.3.0-rc13 | 40 | yes |
| Woodpile | 0.3.0-rc6 | 40 | yes |
| Ember | 0.3.0-rc16 | 40 | yes |
| Skewer | 0.3.0-rc12 (`66452ada`) | 40 | yes |
| Roost | 0.3.0-rc5 (`bd988bd0`) | 40 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## List for kit 41

**State, 31 December:** built on the branch `kit-41`, tried in Ember on `kit-41-test` (203 tests passed, nothing released). Waiting for Paul's yes to the pictures
and the three new pieces of the guide (Next at the right, two long buttons, the strip at the top). Then: `main`, the table in `README.md`, seven messages.

Added by Paul while it was built: on wide screens "Next" stands at the right and never fills the row; Ember's drawing of the handheld larger; the top of every
app held upright as in Hearth. Wildfire leaves the camera's room twice (padding for the cutout around the page, and the strip); Skewer shows Android's
status bar instead of the strip; Woodpile's and Roost's windows keep a fixed 32 clear instead of the strip's height.

Paul agreed to all of it (30 December). Built only when he says "build kit 41"; then one more test version of all seven apps, before the full versions.

1. **Licences:** the kit joins the lines of a paragraph for every app (Skewer's rule is the fullest), and the apps' own `licenceParagraphs` go.
2. **The setup on every screen (Paul's decision, 30 December):** Back and Skip or Next as one large row, equally wide, 56 high, as wide as the words (held upright 16
   from the sides), 16 from the bottom, the same with and without a controller. No hints in the setup; with a controller the key of "back" stands in the button "Back".
   Held upright: the logo (112) and the steps as embers at the top of every step, the words and cards near the thumb, one card per row. The guide has it.
   What the apps do: all seven take the kit's new frame, leave out the setup's hints, and make new pictures of each step on every screen shape, by touch and with a
   controller. Hearth draws its setup itself (`SetupPage`, `ScreensMain.kt`) and changes it there. Hearth and Ember: one card per row held upright. Ember: also its own
   steps "Try it yourself" and the confirm button, whose hint goes. Woodpile: "Next" in the accent colour on every step. Ember: "Back" on the last step.
3. **Action buttons at the bottom of a page** on a narrow screen without a controller: the same large row as in the setup, the main action at the right.
   Woodpile and Skewer.
4. **A hint's touch area** is as high as the bar; nothing looks different. All apps.
5. **An open window shows its own hints,** bright, never the page's old ones behind it: Hearth, Cauldron, Ember. Tall windows end above the bar: Hearth, Cauldron.
6. **In a tour A is always called "Next":** Cauldron, Woodpile, Roost.
7. **Test pictures:** Wildfire's 4:3 pictures of windows leave the bar out, though the app has it (`Window` in `FirelightShotsTest`).

The guide's text for 3 to 6 waits for Paul's yes. The small faults below go along.

## For the apps' next versions

Small things found while checking the round with kit 40. They go along with the test versions for kit 41.

- Woodpile and Roost name the font's copyright as 2018 in their licences; the font itself and the other apps say 2020.
- Ember: two headings in the licences run into their text ("PREAMBLE The goals"). Skewer's rule has it right.
- Skewer: "Update anyway" isn't in the accent colour, as the main button of a window is in the other apps.
- Cauldron: a test picture of the window "Update without a backup?".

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
- **Order of the full versions (decided):** Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last. Each one only on Paul's word.
- **Android's SDK (decided):** Paul allows every app chat, new ones too, to download it into its own workspace, outside the repo.

## Decided against

- A button in the settings to go back to an older version (Paul, 30 December; why: see the backup before every update).
- Skewer's start screen held longer for games that start fast.
- Wildfire's "Settings" at the end of its quick menu: it stays the first row (Paul, 30 December). The guide's sentence for
  this exception is agreed and in the guide.
- "A bit less brown" for everything. Flare as the default accent.
- Building all apps by themselves when the kit changes.

## Later

- **Ideas for the quick menus, not decided,** after 0.3.0 at the earliest: Hearth without the tabs "This game" (it repeats X) and "Shortcuts" ("Rescan" to the
  Start menu, the rest under Quick settings); Wildfire's "This page" split into "This page" and "Wildfire"; brightness in Skewer's.
- Android's text size, for all apps together. A search in the settings of every app.
- After the final 0.3.0: `firelight-kit` and `skewer-trial` become `next`. Not before everything is merged, because renaming closes the
  open pull requests.
- Discord in Hearth: only "Playing <game>", off at first. First check that it lasts while a game runs and that its SDK fits the licence.
- Hearth and Cauldron together: the second copy of the backups in `Documents/Hearth` ends.
- Roost: a backup of its settings, without the combination.
