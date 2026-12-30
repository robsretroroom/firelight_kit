# Status

Up to date on 30 December 2026, 12:45. How this chat works is in `CLAUDE.md`.

**Newest kit: 39 (`243a43c`).** All seven apps have it, and every report is checked. Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and
`docs/STATUS.md` on its work branch, read here as a new chat would. **Paul moves to another account now;** new chats start with those files.
Next: kit 40, only when Paul says "build kit 40".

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

**For the apps' next versions** (looked at in all seven on 30 December: a selected locked row is at full strength everywhere; Paul agreed to all of these):
- Woodpile and Roost: on a locked row "A Select" still stands in the bar and A says something; the locked accent colours can't be selected; "About this
  setting" doesn't say why a row is locked.
- Skewer: a slider, or a row with a picture or an icon, that is greyed for another reason stays greyed with the focus (`RowsPage.kt`, `val m`).

## Open

- **To try on the device, with Hearth rc25, Roost rc4, Cauldron rc23 and Skewer rc11:** "Clear all" in the recent apps and then the real Home button while Roost is locked, first without a combination;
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
- **Still to be pasted into Roost's chat:** the decisions of 30 December (SDK, order, Google's check) and the three points on locked rows above.
  The other six have written them down. Two answers for Roost wait for Paul too: the About text on GitHub, and Home leaving "Try it now".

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
