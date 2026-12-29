# What is new in each kit

The newest kit stands on top. Each section says what is new, what an app has to do itself, and what must not change. An app that
skips a kit reads every section from its old one up. The commit of each kit is in the table in `README.md`.

In every app, with every kit: check out the kit's commit in the submodule, name it in the changelog, and compare the pictures. A
picture that changes without being named here is a fault: stop and tell Paul.

## Kit 36

**New**
- **Setup held sideways:** `FireSetupFrame` puts Back, Skip and Next in the line of the hints, starting under the words. The step gets
  the room they had. `bar = false` leaves only the hints out there. On a narrow screen (`compact`) nothing changes.
- **Windows:** `FireDialogCard` always gives its buttons their full height; title, text and content get what is left. A long text without
  content scrolls by itself.
- **`fireListFade`** also for `LazyListState` and `LazyGridState`.
- **`FireWorkEmber`** with `rememberFireWork`: an ember that breathes while something works.
- **`FireLicences`** fades its list and its text.

**What each app does itself**
- *Everyone:* a list inside a window takes `Modifier.weight(1f, fill = false)` with its fade and its scroll; a guessed height goes.
  Own sums for the fade of a lazy list go. The two tests from the guide ("Two tests in every app"). Texts of "About this setting"
  have to fit, with a test. In the setup: down from the step leads to the buttons, up from the buttons back to the step.
- *Hearth:* its setup is its own code: the buttons move to the line of the hints there too. The window "Launch variant" and the others
  with `dlgMax`. Lists at `firePanel()`, the upright Showcase.
- *Cauldron:* the lists in its windows and in Showcase. Setup from the kit.
- *Ember:* its setup and tour, its licences, `FireSpec.LIST_AIR` instead of its own 26. Setup from the kit.
- *Wildfire:* the frame round the page with the ember, the downloads, its windows and lists. Setup from the kit.
- *Skewer:* its lists in the controller pages, the build screen, the second screen and the home screen. Setup from the kit.
- *Woodpile:* its own `fireListFade` for lazy lists goes. Setup from the kit.

**What changes in pictures:** every step of the setup held sideways; windows and lists that were squashed or cut hard; the licences where
they scroll.

**In the guide:** the setup's buttons, the ember that breathes, no band in Wildfire, the buttons of windows, the two tests, when a
list scrolls, downloads in Wildfire.

## Kit 35

**New**
- **Woodpile**, the sixth app: its logo (`FireApp.Woodpile`), its splash sound (`FireSound.SplashWoodpile`), its name for the Hearth folder.
- **19 icons** in `FireIcons`: `archive`, `video`, `music`, `document`, `app`, `save`, `trash`, `copy`, `move`, `rename`, `share`, `openWith`,
  `biggest`, `root`, `key`, `forward`, `pause`, `next`, `previous`.
- **`FireField(typing = true)`**, for a field one types into with the app's own keys: the caret shows although the focus is on a key, and a
  long text shows its end, with a soft fade at the left. Off by default, and then nothing changes.
- **Room in lists that fade:** `FireSpec.LIST_FADE` (24, the soft edge as it was), `FireSpec.LIST_AIR` (26, the room above and below the row with
  the focus) and `fireAirScroll`, the sum for it.

**What each app does itself**
- *Everyone:* where the app has its own copy of one of the new icons, it goes and the kit's is used. The shapes are the same, so no
  picture may change. Lists that fade take their room from `FireSpec.LIST_AIR` instead of a number of their own.
- *Hearth:* `typing` on its new page for typing a text and in the search, while its own keys are there. Own copies: previous, next, pause,
  note (`FireIcons.music`) in the quick menu. Hearth comes from kit 33: read kit 34 too.
- *Cauldron:* `typing` in the search with its own keys, and in its text windows held sideways once they have a page with its own keys.
- *Skewer:* `typing` on the page for a text of one line, in the search of the games and in the search of the settings, each with its own
  keys. Own copies: save, pause.
- *Wildfire:* nothing to see. "Find in page" has the focus itself and shows its caret already. Own copies: key, share, pause, previous, next,
  trash, forward, note.
- *Ember:* nothing to see. It checks whether the row with the focus stands clear of the fade in its settings.
- *Woodpile:* starts with this kit.

**What changes in pictures:** only fields with `typing` switched on. The kit switches nothing on by itself.

**In the guide:** Woodpile's logo, icon, sound and its exception in the Hearth folder; how copying and moving files shows its progress; the
caret while typing; the room round the focus in lists; the splash is in Skewer and Woodpile too; "six apps".

**Changed in the guide since kit 34, for every app**
- The heading over the accent colours names the one with the focus ("Accent colour · Blue", "Accent colour · Flare, with grey
  surfaces"; `db3b6d0`), and says "Set in Hearth" with the lock while Hearth sets it (`8f96e53`).
- "Weekly backup": only when something changed, and a wrong clock never loses the newest one (`a2304c2`).
- While the SD card is out nothing is written anywhere else, not even in `Documents/Hearth` (`c14a842`).
- Pickers where several can be chosen: a lit ember or a coal on every row, Cancel and Done (`8d0167b`).
- When a choice in a quick menu counts, and what the hint for B says there (`e99cbeb`). Key popups, only for Ember (`bb3983e`).

## Kit 34

**New:** a text field of several lines. `FireLines` holds the text and the caret, `FireLinesField` draws them, and `FireKeyGrid(enter = true)` has
an Enter key for it.

**What each app does itself:** only an app with such texts uses it (Skewer: "Extra environment" and a report's notes; Hearth: "Launch
command", one long line without the Enter key). L2 and R2 move the caret, a finger puts it where it taps. Nothing changes in the others.

**In the guide:** "A text of several lines", under "Text" (`a9fdbfb`).

## Kit 33

**New**
- `FireIcons.library`, the books for "Back to library".
- `FireOptionCard`: room for two lines of title and three of text, with the ember beside the first line.
- The light of the loading line stays inside its width.
- `HearthFolder.artwork(app)`: where an app keeps the pictures the player chose, for its backup.

**What each app does itself:** two option cards in a row are equally high (`Row(Modifier.height(IntrinsicSize.Max))` and `fillMaxHeight()`). A
way out of a game says "Back to Hearth" with Hearth's logo, or "Back to library" with the books. Pictures the player chose go into the
backup as files.

**In the guide:** the way back out of a game, option cards of equal height, what a backup holds.
