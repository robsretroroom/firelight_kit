# Status

Up to date on 31 December 2026. How this chat works is in `CLAUDE.md`.

**Newest kit: 41 (`d5612c8`),** on `main` since 31 December. Tried in Ember on `kit-41-test`: 203 tests passed, nothing released. Paul has the seven messages.
Every app has its `CLAUDE.md` (Skewer: `AGENTS.md`) and `docs/STATUS.md` on its work branch; new chats start with those files.
**The way to the full versions:** the round now running, the full check of all seven, then one more round with kit 42 and the new menus. If everything still fits, the
full versions follow in the order under "Open", each on Paul's word. Hearth, Cauldron, Skewer, Wildfire and Woodpile always stop before a release that changes backups.

## The apps

| App | Newest test version | Kit | Checked here |
|---|---|---|---|
| Hearth | 0.3.0-rc27 (`bedf19e`) | 41 | yes |
| Cauldron | 0.3.0-rc25 (`d9365855`) | 41 | yes |
| Wildfire | 0.3.0-rc15 (`e3f929f`) | 41 | yes |
| Woodpile | 0.3.0-rc8 (`f1d1dfa`) | 41 | yes |
| Ember | 0.3.0-rc17 (`ea0d7bd`) | 41 | yes |
| Skewer | 0.3.0-rc13 (`f336043a`) | 41 | yes |
| Roost | 0.3.0-rc6 (`de49eab`) | 41 | yes |

All are pre-releases. Nothing of 0.3.0 is merged into an app's main branch; that and the full release wait for Paul.

## The round now running

All seven versions with kit 41 are checked together (31 December): releases, tests, code and pictures. Nothing near backups, saves, files or locking changed.
Paul has one message for each app: Hearth rc28, Cauldron rc26, Skewer rc14, Wildfire rc16, Woodpile rc9, Ember rc18, Roost rc7. Still kit 41. What they bring:

- **Setup:** the last step's button always in the accent (Cauldron, Skewer), "Skip" always glass (Roost); "Confirm button" alone is a card (Cauldron, Skewer); the folders in
  Cauldron are cards; Hearth's texts as in the kit; "Make it yours" in Skewer. Windows inside the setup show no hints (they lay on "Next": Skewer, Woodpile, Roost, Wildfire).
- **Windows:** "A Close" where Close is the only button, else "B Back" (Skewer, Wildfire).
- **Tour:** "Next" at the far right of the card (Skewer, Woodpile, Roost); "Start Skip tour" in Hearth's card.
- **A tap on the hint "A"** presses what had the focus last (Hearth; the others do it).
- **Licences:** no lines of dashes (all but Wildfire and Woodpile, which are done).
- **Hearth's words:** "Start: menu" and "Select: quick menu" in the button help; no "Switch button"; one name for scanning, "Look for new games", and its message counts
  games that are gone.
- **Cauldron's tests** `realPauseSlotsFinger` and `inTheGameOnTheClassic` fail now and then: the cause has to be proven, the check never loosened.
- **Decided:** Cauldron's artwork window may cover the bar on low screens.

**For Skewer after rc14:** the hint on the tour's first card says "A Next"; the button keeps "Start the tour" (Skewer asked, the guide says so).
**All apps with that card:** the learned "Confirm button" says "A confirms. Press to change" (in the guide).
**Roost rc7 is out** (not checked yet; Cauldron rc26 is still being built). In its setup the combination window keeps its hints (the ring for holding B is there) and the
setup's buttons are hidden until it closes. Decided: the one exception, in the guide.
**Tour:** Start only ends it, on every card. Skewer's card "Search and menu" says "Start Menu" and opens the menu today: that goes. Cards that explain the
menu say "After the tour, Start opens the menu" (Hearth, Cauldron, Skewer).

**Settings open on the page open last (decided, in the guide),** with the round for kit 42. Woodpile and Roost: always the first card today, B from a page goes to the card
opened first, and on the cards R1 opens the first page and L1 the last. Skewer: takes the card that had the focus, not the page that was open. Ember: forgets it when its
settings close. Cauldron: its code starts on the first card, to check; and a result of the search in its settings opens the page with
the focus on the row that was found, as in Skewer. Wildfire and Hearth are right.

**Small points for the round with kit 42 (decided, 31 December):**
- Hearth and Skewer: the words of an empty Favorites and Recent (in the guide). Hearth has them in two places, Showcase and the other views; an empty platform keeps "No games found".
  To check: what Cauldron shows after the last favorite is removed.
- Hearth: the hint for B says "Platforms" in every view, not "Systems", and the setting "Start screen" offers "Platforms" and "Library". "System" stays where it means Android
  or the settings page.
- Cauldron: the bar of a game's page shows "X Options" too, in the order A, X, Y, B. The guide wins over the drawing here.
- Woodpile: the button "Search everywhere" when a folder has no result (in the guide). Kit 42: `FireSearchEmpty` gets room for one button.

**Fault in Wildfire (Paul, 31 December):** Android's back gesture does nothing where no step is left, so only Home leads out. `dispatchKeyEvent` hands Android the press of
KEYCODE_BACK but swallows its release. B does nothing on the start page either. It comes with the rule for closing.
**Closing an app (decided, in the guide):** with the round for kit 42, Woodpile and Wildfire ask before they close. In Wildfire "This is the first page of the tab" goes, and
B no longer stops a loading page. Cauldron and Skewer change "Swipe back again" to "Go back again". Skewer ends its task when it closes and Cauldron finishes: check that builds
and copying carry on.

**For Hearth after rc28:** in the tour Start sometimes also opens the menu behind it (cards "A game" and "Search and menu"); "Scan again" on a platform without
games becomes "Look for new games" too (it was missing in the message).

**For the next kit:** `FireWideRow` without a button crashes (Cauldron puts a `Spacer` there, no other app has an empty row); a hint with two keys ("L1/R1") needs
an action for each (until then a tap does what R1 does, as in Ember, Wildfire and Skewer; Cauldron gets that with rc26 or its next version); lines of dashes left out by `fireLicenceText`; one button in `FireSearchEmpty`.
The guide on `main` already says all of this.

## New quick access menus: the next round, with kit 42

**Decided by Paul on 31 December:** they come before the full 0.3.0. First kit 42, then all apps at once. If everything still fits after that round, the full 0.3.0 follows.
Nothing is built before he says "build kit 42", and no app gets a message before all seven versions of the round now running are out and checked. The plan and its
pictures are in his `firelight-menus_1.zip` (second version). In short: each button has one job, and no menu repeats another one. Hearth's quick menu goes from six tabs
to four, Wildfire's long tab becomes two, Skewer's Start menu goes from nine rows to four (five held upright), Cauldron's options of a game from 14 rows to nine, and
Woodpile gets the words "View" and "Sort by".

- **Also decided:** "How it plays" is the name in Hearth and Cauldron. Wildfire's quick menu no longer opens on the tab used last.
- **Skewer's Brightness comes too (decided),** as the last point of its message: a slider in "Display", first row, under "This device", locked at first. Only for the
  running game, no permission, not remembered, so nothing new is saved. A second screen with "Match main screen brightness" follows Android's own value today
  (`CompanionPage.systemBrightness`) and has to be told. Skewer leaves it out and releases the rest if it needs a
  permission, changes Android's own brightness, stays after the game is closed, or makes any other test fail.
- **The order of work:** check the running round; compare the menus of all apps in every shape; the guide's new text for his yes; kit 42 with the faults noted for it and two
  icons; then the messages. Each app first builds the test "every action can be reached" on today's menus: it lists every action by name and passes only
  if each can be reached by touch and with a controller. Only then it moves rows; afterwards the only names missing are those on Paul's list.
- **The corrections to the first version are in it.** Still to correct in the second:
  - Names for sorting: "A to Z", "Last played", "Most played", in every app that has that way to sort. Skewer keeps its two extra ones. A saved choice stays.
  - Cauldron: with one core there is no row "Core", so "How it plays" can't show the core as its value. "Start fresh" and "Core" keep the line under them.
    Its drawing shows the page's old hints behind the open menu; "A Select" and "B Back" are right.
  - Favorite: the menu stays open. If the game is gone from the list when it closes, the focus goes to the game that took its place, else to the one before it, else to the tab.
  - Woodpile: the card "Files" in the settings also says "Order"; so does the round button say "Show as a list". Its "View" switches at once, elsewhere it opens a
    window: the guide needs that exception.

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

- Android's text size, for all apps together. A search in the settings of the five apps without one (Paul: after 0.3.0).
- After the final 0.3.0: `firelight-kit` and `skewer-trial` become `next`. Not before everything is merged, because renaming closes the
  open pull requests.
- Discord in Hearth: only "Playing <game>", off at first. First check that it lasts while a game runs and that its SDK fits the licence.
- Hearth and Cauldron together: the second copy of the backups in `Documents/Hearth` ends.
- Roost: a backup of its settings, without the combination.
