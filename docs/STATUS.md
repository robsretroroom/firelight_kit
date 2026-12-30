# Status

Up to date on 30 December 2026, 15:55. How this chat works is in `CLAUDE.md`.

**Newest kit: 39 (`243a43c`).** All seven apps have it, and every report is checked. Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and
`docs/STATUS.md` on its work branch, read here as a new chat would. **Paul moves to another account now;** new chats start with those files.
**The way to the full versions (Paul, 30 December):** kit 40, when he says "build kit 40"; then one more test version of all seven apps with it, each with
its own list; then, if everything is fine, the full versions in the order under "Open", each on his word.

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc25 | 39 | yes |
| Cauldron | 0.3.0-rc23 | 39 | yes |
| Wildfire | 0.3.0-rc12 | 39 | yes |
| Woodpile | 0.3.0-rc5 | 39 | yes |
| Ember | 0.3.0-rc15 | 39 | yes |
| Skewer | 0.3.0-rc11 | 39 | yes |
| Roost | 0.3.0-rc4 | 39 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## List for kit 40

1. **Long titles of setting rows:** on a narrow screen (`FireSpec.NARROW`) the title takes a second line instead of being cut with "…". Wide screens
   stay as they are. In `SettingWords` in `kit/FireSettings.kt`, and in the guide under "Long names". Ember's own row for its setup
   (`WholeToggleRow`, rc15) can go then. (Paul, 30 December)
2. **A file's name as a screen's title** (Woodpile's pictures, videos and music): cut in the middle, so its ending stays, as Woodpile's lists do it
   (`Words.short` in its `Kinds.kt`). `FireScreenTitle` in `kit/FireHeader.kt` gets a switch for it, off at first: every other title still ends in
   "…". The guide's text under "Long names", agreed by Paul on 30 December, goes in with the kit: "A file's name as a screen's title is cut in the
   middle, so its ending stays: "Screenshot_…-112403.png"."
3. **Three new icons in `kit/FireIcons.kt`** (set A, picked by Paul on 30 December for Hearth's quick menu; line icons, 24 grid, drawn at 20 with stroke 2):
   - `switches`, Quick settings, for the bolt: `"M6 3.2h12a3.5 3.5 0 0 1 0 7H6a3.5 3.5 0 0 1 0-7z", "M6 13.8h12a3.5 3.5 0 0 1 0 7H6a3.5 3.5 0 0 1 0-7z",
     "M17.3 6.7a.7 .7 0 1 0 1.4 0a.7 .7 0 1 0-1.4 0", "M5.3 17.3a.7 .7 0 1 0 1.4 0a.7 .7 0 1 0-1.4 0"`
   - `pulse`, Activity, for the hourglass: `"M2.5 12h4l3-8 5 16 3-8h4"`
   - `jump`, Shortcuts, for the four squares: `"M14.5 4.5l6 6-6 6", "M20.5 10.5H10a6.5 6.5 0 0 0-6.5 6.5v2.5"`
   - Agreed by Paul on 30 December: `activity` (the clock), `bolt` and `grid` stay for their other uses. Wildfire's tab "Quick settings" takes `switches`
     too; no other app changes. Hearth's message names the kit's commit and the three names.
   - The guide's text at "What a quick menu says and does", agreed too: "The same tab has the same icon in every app: two switches for Quick settings
     (`switches`), a pulse for Activity (`pulse`), a jump arrow for Shortcuts (`jump`). The clock (`activity`) means time and history."
4. **One "About" for all seven apps** (agreed by Paul, 30 December): the last group in System, with these rows first: "About <app>" (below it the
   version; opens a small window: what the app is, "Copyright © 2026 Paul Ghimboasa (Rob's Retro Room)", what it is based on, GPL 3.0, no warranty),
   "Source code" (the address; opens GitHub), "Licences" (opens the kit's page with the list in every app; narrow: the list, then the text on its own
   page). What only one app has comes after them. The kit gets the window and the narrow page; the guide's "Licences: two forms" becomes one. **Hearth, Cauldron and Wildfire don't show Fraunces' licence (OFL) in the app: it has to be in their list before the full versions.**
5. **One order for the settings of all seven apps** (agreed by Paul, 30 December; rows only move or get another name, every saved setting stays):
   - System: Updates, Backup, Access, Help, About. Logs and tests under Help, after "Run the setup again". Cauldron's "Saves" right before Backup;
     Skewer's "For finding faults" between Help and About.
   - "GitHub repository" becomes "Updates from" in Hearth and Cauldron, and goes in Wildfire ("Source code" in About takes its place).
   - Backup: Back up now, Weekly backup, Include API keys, Restore. Woodpile's "Restore a backup" becomes "Restore".
   - Look and sound: Theme as rows (Woodpile and Roost open a window today), accent, the app's own groups, last one group "Sound and feel": Interface
     sounds, Sound volume, Vibration, Animations.
   - Controls: first the group "Buttons": Controller, Button layout, Learn the confirm button (not in Ember), Letter on the button.
   - Hearth page: one group "Hearth": Match Hearth, Use Hearth's button layout, Hearth folder, then the app's own rows.
   - The guide's text for points 4 and 5, agreed by Paul, is in `KIT-40.md`, word for word.
6. **Empty and error pages: an icon that fits the page, else the app's logo; no coal on a page any more** (Paul, 30 December: the coal confuses him
   there). `FireDimIcon` beside `FireDimMark` in `kit/FireStates.kt`, as large and as dim as the logo, its lines thinner. Woodpile: the trash can on the
   empty trash, `FireIcons.video` on "This video can't be played". The logo in place of the coal: "Wildfire stopped", and Skewer's page when a game
   stopped (`ColdEmber` in `Starting.kt`). The kit's search pages keep the logo in every app (Paul). The coal stays for off, missing, still to come, and in the short message at the bottom. The guide's text
   is agreed and in `KIT-40.md`.

**For the apps' next versions** (looked at in all seven on 30 December: a selected locked row is at full strength everywhere; Paul agreed to all of these):
- Woodpile and Roost: on a locked row "A Select" still stands in the bar and A says something; the locked accent colours can't be selected; "About this
  setting" doesn't say why a row is locked.
- Roost: `Back` when the power button turns the screen off, also over a game; "Interface sounds" is its switch. Silent when the screen goes off by itself or
  the reason isn't clear; locking never waits for it. The guide's sentence is in `KIT-40.md`. (Paul, 30 December; on its list)
- Skewer: a slider, or a row with a picture or an icon, that is greyed for another reason stays greyed with the focus (`RowsPage.kt`, `val m`).
- Skewer: which mods and cheats were off in a backup is remembered, so one that is installed only after the restore comes in switched off too. It changes
  restoring: stop before the release and report here first. A backup made in between carries what is remembered. (Paul, 30 December; on Skewer's list)
- Hearth: "Play" checks whether the game's file is there, before the sound and the Starting picture, as a start from Roost does. Only for a start that
  hands over a file, and only with file access; the same for Roost. The window then has only "Close". (Paul, 30 December; on its list)
- Hearth: the same names in the quick menu as in a game's options: "Launch method" (not "Launch variant") and "Hide this game" (not "Hide game"). (Paul,
  30 December)
- Cauldron: API keys show as dots while typing, as in Hearth. Only what is seen changes, not the key and not the backup. (Paul, 30 December)
- **A backup right before every update** (Paul, 30 December): Hearth, Cauldron, Skewer, Wildfire and Woodpile, not Ember and Roost. It touches backups:
  all five stop before the release and report here first. **Going back by going forward,** for all seven: a bad version is answered by the last good one
  under a higher number; no downgrade button (Android 14 and newer allow it only with root, and an older version may not read the newer data; Cauldron's
  database would start empty). Goes into every app's `CLAUDE.md` (Skewer: `AGENTS.md`). The guide's text for both is with Paul; his yes is open.
- **To say in the messages for kit 40, because it replaces what stands on the apps' own pages** (all seven compared on 30 December, 15:10):
  - Ember: "The licences are a window of Ember's own, not the kit's `FireLicences`" ends with point 4; its idea on long titles is decided (point 1).
  - Wildfire: "the licences look like Hearth's" ends with point 4.
  - Cauldron: the dots for API keys go from its ideas to its list; the branch `readme-0.3.0` is already gone.
  - Woodpile: only the row in the settings becomes "Restore"; "Restore a backup" in the setup's step Files stays.
  - Skewer: its own About page goes into the group "About"; "Menu by davdxpx, design by Rob's Retro Room" stands in the window "About Skewer", and the
    version there is Skewer's own, with "Based on Peanuts Native" and Peanuts' version (its list, points on the overlay and the credit).
- Wildfire, in its message for kit 40: two of its "open faults" become decisions (Paul, 30 December). Of several messages that come while it is away only
  the last one shows, as the guide says; "Download finished" waits while anything plays in the open tab, music too.

## Open

- **To try on the device, with Hearth rc25, Roost rc4, Cauldron rc23 and Skewer rc11:** "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
  then a start from Roost ("Hold to play") up to the game, with Roost's card in Cauldron and Skewer.
- **A short dark moment at a start of Skewer,** from Roost and from Hearth too (Paul, 30 December, video from the G2; never seen in Cauldron). Measured:
  the whole picture drops to about 75 % in one frame and is back after 70 to 100 ms; it is never fully black. That is Android's own change between two
  windows: the old one fades out while the new one fades in, and black shows through both. Likely from `makeScaleUpAnimation` (Hearth's
  `LaunchEngine.startQuietly`, Skewer's `Handover.start`), whose new window always fades in. Not proven which of the two steps it is. Agreed by
  Paul for the next versions of Skewer and Hearth, **on one condition: nobody may notice anything but that the dark moment is gone.** So the game
  starts no later, no sound moves, nothing jumps or slides, and Android's bars stay away. If a fix can't keep to that, it stays out.
  - From Roost: `SHOWS` only after `onEnterAnimationComplete` (600 ms at most, and before Skewer's card fades), so Roost's card covers
    the whole change; the game loads on meanwhile. Skewer; Cauldron follows it too. The guide's sentence is agreed and in `KIT-40.md`.
  - From Hearth, in Hearth and Skewer, **only for a start of Skewer; Cauldron's start stays as it is:** a real "hold" animation for both windows in place of the scale-up, and behind them Hearth's background colour
    (`makeCustomAnimation` with a colour, Android 13 and newer). "No animation" (0) was tried before: Android 15 ignores it. Only Paul's device can show whether Android takes it;
    where it doesn't, the start has to look as it does today.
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
  this exception is agreed and in `KIT-40.md`.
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
