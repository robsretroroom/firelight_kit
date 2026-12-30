# Status

Up to date on 30 December 2026, 18:55. How this chat works is in `CLAUDE.md`.

**Newest kit: 40 (`56e4fca`),** tried in Ember on `kit-40-test` (197 tests passed, none of Ember's own pictures changed). The seven apps still have
kit 39; Paul has the messages for kit 40. Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and
`docs/STATUS.md` on its work branch, read here as a new chat would. **Paul moves to another account now;** new chats start with those files.
**The way to the full versions (Paul, 30 December):** now one more test version of all seven apps with kit 40, each with its own list and the faults Paul
finds until then, each on his "start"; then, if everything is fine, the full versions in the order under "Open", each on his word. Hearth, Cauldron, Skewer,
Wildfire and Woodpile stop before the release: they change backups.

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc26 | 40 | yes |
| Cauldron | 0.3.0-rc24 | 40 | yes |
| Wildfire | 0.3.0-rc13 | 40 | yes |
| Woodpile | 0.3.0-rc6 (`4e42cc6`) | 40 | yes; the fix of its licences not yet |
| Ember | 0.3.0-rc16 | 40 | not yet |
| Skewer | 0.3.0-rc11; rc12 (`8ef0f29f`, checked) first gets two fixes (line breaks in licences, a question with two Hearth folders), then goes out | 40 in rc12 | yes, also rc12 |
| Roost | 0.3.0-rc5 (`bd988bd0`) | 40 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## List for kit 41

1. The text of a licence keeps the line breaks of its file, so on a narrow screen every other line holds one word (seen in Woodpile's rc6, Skewer's rc12 and Roost's rc5; Skewer fixes it before its release). Wildfire and
   Cauldron, and on Paul's wish Woodpile before its rc6 is released, join the lines of a paragraph themselves (`licenceParagraphs`): the kit could do it for all. Only looks, holds up no version. Not decided.
2. The setup held upright: Back, Skip and Next as large as the buttons of `FireTouchBar` (56 high, equally wide, 16 from the edges, 8 between them) instead
   of 44 high at the left. A third button gets a row of its own above. Words alone, no icons (Paul's decision). No hints there,
   also with a controller. The guide has it already.

## For later decisions

Paul decides these later (30 December). Nothing here is agreed, so no kit and no app builds any of it. From the review of all bars and setups in the test
pictures of all seven apps; Paul has the picture and the list.

- The same large row for the action buttons at the bottom of Woodpile's and Skewer's pages on a phone held upright; the main action always at the right.
- The setup's cards one per row on a phone held upright, in every app (Hearth and Ember have two).
- The setup's large buttons on 4:3 too, as long as no controller is in use.
- A hint's touch area as high as the bar: on a phone held sideways a key is only 32 to 35 dp.
- For the apps: Hearth, Cauldron and Ember keep the page's old hints, dimmed, behind an open window; the others show the window's own. Windows run over the bar in Hearth and Cauldron. Wildfire's app is right, only its 4:3 test pictures of windows leave the bar out (`Window` in `FirelightShotsTest`). Woodpile's "Next" is grey on steps 1 to 3. Ember's last step has no "Back". "A" is "Select" in some tours and "Next" in others.

## The next round, with kit 40

What every app does with the kit is in `CHANGES.md` under "Kit 40", "What each app does itself". To look at in every report: About with its three rows,
the order of the settings, Fraunces in the licences of Hearth, Cauldron and Wildfire, and the backup before an update.

**For the apps' next versions** (looked at in all seven on 30 December: a selected locked row is at full strength everywhere; Paul agreed to all of these):
- Woodpile and Roost: on a locked row "A Select" still stands in the bar and A says something; the locked accent colours can't be selected; "About this
  setting" doesn't say why a row is locked.
- Roost: `Back` when the power button turns the screen off, also over a game; "Interface sounds" is its switch. Silent when the screen goes off by itself or
  the reason isn't clear; locking never waits for it. The guide's sentence is in the guide. (Paul, 30 December; on its list)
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
  database would start empty). Goes into every app's `CLAUDE.md` (Skewer: `AGENTS.md`). Both are in the guide.
- **Said in the messages for kit 40, because it replaces what stands on the apps' own pages** (all seven compared on 30 December, 15:10):
  - Ember: "The licences are a window of Ember's own, not the kit's `FireLicences`" ends; its idea on long titles is in the kit.
  - Wildfire: "the licences look like Hearth's" ends.
  - Cauldron: the dots for API keys go from its ideas to its list; the branch `readme-0.3.0` is already gone.
  - Woodpile: only the row in the settings becomes "Restore"; "Restore a backup" in the setup's step Files stays.
  - Skewer: its own About page goes into the group "About"; "Menu by davdxpx, design by Rob's Retro Room" stands in the window "About Skewer", and the
    version there is Skewer's own, with "Based on Peanuts Native" and Peanuts' version (its list, points on the overlay and the credit).
- Wildfire has a weekly backup since rc13, as the other apps (Paul, 30 December): on at first, the newest ten stay, only files it wrote itself are deleted.
- Wildfire, in its message for kit 40: two of its "open faults" become decisions (Paul, 30 December). Of several messages that come while it is away only
  the last one shows, as the guide says; "Download finished" waits while anything plays in the open tab, music too.

## Open

- **To try on the device, with Hearth rc26, Roost rc5, Cauldron rc24 and Skewer rc12:** the sound when the power button turns the screen off, also over a game; "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
  then a start from Roost ("Hold to play") up to the game, with Roost's card in Cauldron and Skewer.
- **Wildfire contains Google Play services** (Firefox's engine brings them, for security keys), which are not free software, while Wildfire is under the GPL 3.0.
  Known since 30 December, so since the first version; it doesn't hold up a test version. Before the full 0.3.0 Paul decides: suggested is an extra
  permission for these parts beside the licence (GPL 3.0, section 7), which only he can give for his own code. The other way, a build without them, costs
  signing in with security keys.
- **A short dark moment at a start of Skewer,** from Roost and from Hearth too (Paul, 30 December, video from the G2; never seen in Cauldron). Measured:
  the whole picture drops to about 75 % in one frame and is back after 70 to 100 ms; it is never fully black. That is Android's own change between two
  windows: the old one fades out while the new one fades in, and black shows through both. Likely from `makeScaleUpAnimation` (Hearth's
  `LaunchEngine.startQuietly`, Skewer's `Handover.start`), whose new window always fades in. Not proven which of the two steps it is. Agreed by
  Paul for the next versions of Skewer and Hearth, **on one condition: nobody may notice anything but that the dark moment is gone.** So the game
  starts no later, no sound moves, nothing jumps or slides, and Android's bars stay away. If a fix can't keep to that, it stays out.
  - From Roost: `SHOWS` only after `onEnterAnimationComplete` (600 ms at most, and before Skewer's card fades), so Roost's card covers
    the whole change; the game loads on meanwhile. Skewer; Cauldron follows it too. The guide's sentence is agreed and in the guide.
  - From Hearth: **stays out.** Hearth's chat found in Android's source (14 to 16) that an app's own animation is ignored when another app opens; allowing
    it needs a right that only system apps get. So the "hold" animation goes from Skewer's list too. What is left there is small; no other way is known.
- **Roost:** after one restart no app got the buttons any more; the cause isn't known. If it comes back, Paul copies the log before he
  restarts. It has to be cleared up before a full release. Nobody may ever be locked out: that is tested first in every version.
- **Woodpile and Roost** name the font's copyright as 2018 in their licences; the font itself and the other apps say 2020. For their next version.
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
