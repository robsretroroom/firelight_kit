# Status

Up to date on 31 December 2026. How this chat works is in `CLAUDE.md`.

**Newest kit: 41 (`d5612c8`),** on `main` since 31 December. Tried in Ember on `kit-41-test`: 203 tests passed, nothing released. Paul has the seven messages.
Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and `docs/STATUS.md` on its work branch; new chats start with those files.
**The way to the full versions:** one more round of test versions, with kit 41. This chat checks each report. Then Paul tries them on the G2, and the full versions
follow in the order under "Open", each on his word. Hearth, Cauldron, Skewer, Wildfire and Woodpile always stop before a release that changes backups.

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc26 | 40 | yes |
| Cauldron | 0.3.0-rc24 | 40 | yes |
| Wildfire | 0.3.0-rc14 (`ab15e07`) | 41 | yes |
| Woodpile | 0.3.0-rc7 (`c4b8363`) | 41 | yes |
| Ember | 0.3.0-rc17 (`ea0d7bd`) | 41 | yes |
| Skewer | 0.3.0-rc12 (`66452ada`) | 40 | yes |
| Roost | 0.3.0-rc5 (`bd988bd0`) | 40 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## To check in the round with kit 41

What each app does is in `CHANGES.md` under "Kit 41". Look closely at:

- **The setup** in every shape, by touch and with a controller: "Next" at the right, no hints, no word cut, the logo at the top held upright.
- **The top of a screen held upright** as in Hearth, tested with a camera cutout set. This is the one part the kit's own test couldn't try, because Ember has no
  strip. Wildfire left the camera's room twice; Skewer showed Android's status bar; Woodpile's and Roost's windows kept a fixed 32 clear.
- **Windows** show their own hints and end above the bar: Hearth, Cauldron, Ember.
- **Licences:** the apps' own joining is gone; the font's copyright is 2020 in Woodpile and Roost; Ember's headings stand alone.
- **Small ones:** Skewer's "Update anyway" in the accent; Cauldron's picture of "Update without a backup?"; Wildfire's 4:3 windows with the bar; the tour's "Next" in
  Cauldron, Woodpile and Roost; the large action row in Woodpile and Skewer.

## The extra round, so all seven apps look the same (Paul, 31 December)

Woodpile (rc8) and Wildfire (rc15) are building theirs, still with kit 41. Hearth rc27, Cauldron rc25, Skewer rc13 and Roost rc6 are building kit 41 and are **not checked
yet**; the points below come only from a look at their code. **Next:** Paul says when all seven are done. Then this chat checks them all together, code and pictures
side by side, and writes one last message for each app that still needs something. The messages of 31 December for the other five are out of date by then.
The four sentences for the guide (Skip, Confirm button, time on 4:3, dashes) wait for his yes.

- **"Skip"** is glass; only "Next" and the last step's main button have the accent: Woodpile, Roost (its step Access).
- **"Confirm button"** alone in the first step is a card, half the row wide; below Hearth's rows it is a row like them: Wildfire, Cauldron, Skewer. As in Woodpile.
- **Time and battery on 4:3 and square:** in the header as in Hearth, none in the setup: Wildfire. Its web and start page keep the strip.
- **The theme pill** in line with the title: Wildfire.
- **Lines of dashes in licences** are left out: all but Wildfire, which stops removing indents instead. The kit takes this over with the next kit.

**Also in Hearth's next version (Paul, 31 December), only words:**

- Button help: "Start: menu", and "Select: quick menu" where the quick menu is on, in place of "Start: settings".
- The "Switch button" is gone. Root access: "Optional. Lists running apps and closes them." After allowing it: "Root access granted." The question and the message
  when root is turned off and the setup's card "Root access" lose the name too.
- One name for scanning, "Look for new games", as in Cauldron and Skewer, in place of "Rescan", "Rescan all platforms", "Rescan this platform", "Scan every platform
  again", "Sync · 112" and "then press Rescan" on the empty Home. The message afterwards also counts games that are gone, as "Sync" does today.

## New quick access menus (undecided)

**Ask Paul again after the next round of test versions.** Nothing of it is built or promised, and no app gets a message about it before his yes.
The plan and its pictures are in his `firelight-menus.zip` (31 December); ask him for it then. In short: each button has one job, and no menu repeats another one.
Hearth's quick menu goes from six tabs to four, Wildfire's long tab becomes two, Skewer's Start menu goes from nine rows to four.

- **Suggested:** after the full 0.3.0, one app at a time: Wildfire, Skewer, Hearth. Each first builds the test "every action can be reached" on today's menus.
  Hearth's out-of-date texts are decided and stand in the list of the extra round above.
- **To correct in the plan:** Skewer keeps "Build all" in the menu held upright, and sounds, animations and vibration over a game; its Brightness is a new feature of
  its own. Wildfire's button for "Allow restricted settings" moves to Settings before the tab goes. Hearth's "Look for new games" also counts games that are gone.
  The new rule for the guide has to allow for what stands in Settings.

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
