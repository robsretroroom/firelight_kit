# Status

Up to date on 30 December 2026, 12:50. How this chat works is in `CLAUDE.md`.

**Newest kit: 39 (`243a43c`).** The messages for the apps are given (30 December); All are out except Roost rc4. **After this round Paul moves to another account:** before that, every report is
checked, and every app has its `CLAUDE.md` and `docs/STATUS.md` on its work branch. Next: kit 40, only when Paul says "build kit 40".

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc25 | 39 | yes |
| Cauldron | 0.3.0-rc23 | 39 | yes |
| Wildfire | 0.3.0-rc12 | 39 | yes |
| Woodpile | 0.3.0-rc5 | 39 | yes |
| Ember | 0.3.0-rc15 | 39 | yes |
| Skewer | 0.3.0-rc11 | 39 | yes |
| Roost | 0.3.0-rc3 | 38 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## What kit 39 brings, until the apps have it

1. **The setup's Back, Skip and Next stand in the last line on every screen,** also on a phone held upright: under the step they would stand
   at another height in every step. In the guide already.
   - Kit: `FireSetupFrame` still puts them under the step on a compact screen narrower than 440. That branch goes, and `ONE_LINE` with it.
   - Test: 360 and 411 wide, three buttons, with and without hints, font at 1.3, with the keyboard open (the line stands above it and the
     focus stays), clear of Android's own bar.
   - Apps: Hearth (`00c7365`) and Skewer (`4f07636`) have changed their own code already; it goes out with their next version.
     Ember's step "Try it" follows. Woodpile corrects the line in its `docs/checklist.md`.
2. **The two files in every app** (`CLAUDE.md` with Paul's rules, `docs/STATUS.md`), so a new chat can take over an app. The messages are given; each app
   makes them with its next version. `docs/FIRELIGHT-MOVE.md` goes then. Until 0.3.0 is on `main`, a new chat is told the branch.
3. **A smooth start from Roost.** Paul's film showed the status bar for three frames, a jump of the card, and a dark flash when Skewer changes to
   the game's own screen.
   - Roost: its sheet with the card stays on top until the app says that its card is drawn on the game's own screen. At most 5 seconds, and the
     watcher runs as long as the sheet is there. Only when Hearth says that the app knows the card; any other app as today.
   - Skewer and Cauldron: once `FireStartingCard` is drawn on the game's own screen, or the start failed, a broadcast to the package
     `app.hearth.roost`, action `app.hearth.roost.CARD_SHOWS`. Roost listens only while a game starts.
   - Hearth: `card` (Boolean) in the Bundle of `call("last")`, and its small screen hides Android's bars from its first moment.
   - Skewer: "Preparing shaders" stands under the card only after 1.5 seconds, as in Cauldron.
   - The black at a game's own beginning stays: nothing lies over a running game.
4. **Skewer: "Stop the game" always in sight.** On the quick menu's tab Game, "Back to Hearth" (or "Back to library") and a red "Stop" stand side by
   side in a last line that doesn't scroll, under a thin line. The focus still opens on Resume; up from there goes to "Back to Hearth", right
   from it to "Stop". The question stays, with the focus on "Keep playing".
   - Kit: the icon `stop`, a filled square with round corners. In the guide: where the red "Stop" stands.

## List for kit 40

1. **Long titles of setting rows:** on a narrow screen (`FireSpec.NARROW`) the title takes a second line instead of being cut with "…". Wide screens
   stay as they are. In `SettingWords` in `kit/FireSettings.kt`, and in the guide under "Long names". Ember's own row for its setup
   (`WholeToggleRow`, rc15) can go then. (Paul, 30 December)

**For the apps' next versions** (looked at in all seven on 30 December: a selected locked row is at full strength everywhere; Paul agreed to all of these):
- Woodpile and Roost: on a locked row "A Select" still stands in the bar and A says something; the locked accent colours can't be selected; "About this
  setting" doesn't say why a row is locked.
- Skewer: a slider, or a row with a picture or an icon, that is greyed for another reason stays greyed with the focus (`RowsPage.kt`, `val m`).

## Open

- **To try on the device:** "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
  then a start from Roost ("Hold to play") up to the game, with Roost's card in Cauldron and Skewer.
- **Roost:** after one restart no app got the buttons any more; the cause isn't known. If it comes back, Paul copies the log before he
  restarts. It has to be cleared up before a full release. Nobody may ever be locked out: that is tested first in every version.
- **Roost's README** on `main` points to `firelight-kit` for the code. With the full 0.3.0 those links change to `main`.
- **Skewer:** Spyro is too dark (movies and loading screens). The cause isn't found.
- **Hearth:** the test picture `real_touch_phone_side` wobbles by 3 pixels. Only watch it; never loosen the check.
- **Google's check of developers:** from January 2027 it spreads to all countries, over several months, first in seven app stores and then for every
  source, GitHub too. An app that isn't registered then needs Android's longer way to install it, or ADB. Registering for everyone costs 25 dollars
  once and Paul's ID; a free account reaches only few devices. It concerns all seven apps and is Paul's decision, before the full versions.
  Source: https://developer.android.com/blog/posts/android-developer-verification-2027
- **Order of the full versions (decided):** Ember, Wildfire and Woodpile; then Cauldron and Skewer; then Hearth; Roost last. Each one only on Paul's word.
- **Android's SDK (decided):** Paul allows every app chat, new ones too, to download it into its own workspace, outside the repo.
- **Decided for single apps, to be written into their own status pages:** Woodpile 0.3.0 without network or cloud files, editing, and files behind
  a password. Wildfire: saved addresses go into the backup only by a switch that is off at first; an error page of its own after 0.3.0.

## Decided against

- Skewer's start screen held longer for games that start fast.
- "A bit less brown" for everything. Flare as the default accent.
- Building all apps by themselves when the kit changes.

## Later

- Android's text size, for all apps together. A search in the settings of every app.
- After the final 0.3.0: `firelight-kit` and `skewer-trial` become `next`. Not before everything is merged, because renaming closes the
  open pull requests.
- Discord in Hearth: only "Playing <game>", off at first. First check that it lasts while a game runs and that its SDK fits the licence.
- Hearth and Cauldron together: the second copy of the backups in `Documents/Hearth` ends.
- Roost: a backup of its settings, without the combination.
