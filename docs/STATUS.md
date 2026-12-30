# Status

Up to date on 30 December 2026, 09:15. How this chat works is in `CLAUDE.md`.

**Newest kit: 38 (`86fb70b`).** After it only the guide changed. Next: kit 39, only when Paul says "build kit 39".

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc24 | 38 | yes |
| Cauldron | 0.3.0-rc22 | 38 | yes |
| Wildfire | 0.3.0-rc11 | 38 | yes |
| Woodpile | 0.3.0-rc4 | 38 | yes |
| Ember | 0.3.0-rc14 | 38 | yes |
| Skewer | 0.3.0-rc10 | 38 | yes |
| Roost | 0.3.0-rc3 | 38 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## List for kit 39

1. **The setup's Back, Skip and Next stand in the last line on every screen,** also on a phone held upright: under the step they would stand
   at another height in every step. In the guide already.
   - Kit: `FireSetupFrame` still puts them under the step on a compact screen narrower than 440. That branch goes, and `ONE_LINE` with it.
   - Test: 360 and 411 wide, three buttons, with and without hints, font at 1.3, with the keyboard open (the line stands above it and the
     focus stays), clear of Android's own bar.
   - Apps: Hearth (`00c7365`) and Skewer (`4f07636`) have changed their own code already; it goes out with their next version.
     Ember's step "Try it" follows. Woodpile corrects the line in its `docs/checklist.md`.
2. **The two files in every app** (`CLAUDE.md` with Paul's rules, `docs/STATUS.md`), so a new chat can take over an app. The messages are given; each app
   makes them with its next version. `docs/FIRELIGHT-MOVE.md` goes then. Until 0.3.0 is on `main`, a new chat is told the branch.

## Open

- **To try on the device:** "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
  then a start from Roost ("Hold to play") up to the game, with Roost's card in Cauldron and Skewer.
- **Roost:** after one restart no app got the buttons any more; the cause isn't known. If it comes back, Paul copies the log before he
  restarts. It has to be cleared up before a full release. Nobody may ever be locked out: that is tested first in every version.
- **Start from Roost to Skewer:** black frames and stutter in between (Paul on the G2, 30 Dec). Waits for a film of it. Read in the code so far:
  Roost asks Hearth to start without switching Android's own movement off (`LockWorld.play`; Hearth's `startQuietly` shows how); its sheet in
  front goes 250 ms after something else comes up, whether Skewer's card is there or not; Skewer's game process prepares on the thread that
  draws the card; and the card fades over the game's first picture, which can be black.
- **Roost's README** is on `firelight-kit`; `main` still has an empty one. Its push to `main` needs Paul's word.
- **Skewer:** Spyro is too dark (movies and loading screens). The cause isn't found.
- **Hearth:** the test picture `real_touch_phone_side` wobbles by 3 pixels. Only watch it; never loosen the check.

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
