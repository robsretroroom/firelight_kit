# Kit 40: the guide's agreed text

Paul said yes to these words on 30 December 2026. They go into `FIRELIGHT.md` when kit 40 is built; then this file goes. The list itself is in `STATUS.md`.

## In place of "Licences: two forms"

- **About:** the last group in System, the same in every app. Its first three rows:
  - "About Hearth", with "Version 0.3.0" below it. It opens a small window: what the app is, "Copyright © 2026 Paul Ghimboasa (Rob's Retro Room)",
    what it is based on, and that it is free software under the GPL 3.0, without any warranty.
  - "Source code", with the address below it. It opens the page on GitHub.
  - "Licences", with "Everything this app is built with" below it.

  What only one app has comes after them.
- **Licences:** one form in every app, the kit's page `FireLicences`: one row for each part, with its text beside it. On a narrow screen the list comes
  first, and a text opens on its own page. The app itself is the first row, then what it is based on, then the rest. Every part the app contains is
  listed with its real name, owner and full text, the font Fraunces too; nothing is guessed. An app that downloads cores lists each core with its own
  licence. L1 and R1 scroll the text.

What the guide says there today about `textScroll`, `sub`, `onBack`, `backModifier` and `backFocused` stays.

## In place of the sentence about System's groups, under "Same setting, same name"

- **Same order everywhere,** as far as an app has the rows. A group that only one app has stands above the shared ones, unless this list says otherwise.
  - *Hearth:* one group "Hearth": Match Hearth, Use Hearth's button layout, Hearth folder, then the app's own rows.
  - *Look and sound:* Theme, Accent colour, the app's own groups, then "Sound and feel": Interface sounds, Sound volume, Vibration, Animations.
  - *Controls:* first "Buttons": Controller, Button layout, Learn the confirm button, Letter on the button. The app's own groups follow.
  - *System:* Updates, Backup, Access, Help, About. Cauldron's "Saves" stands before Backup, Skewer's "For finding faults" before About.
  - *Updates:* the version, Check automatically, Include pre-releases, What changed, and "Updates from" where the address can be changed.
  - *Backup:* Back up now, Weekly backup, Include API keys, Restore. In Hearth it is a card of its own.
  - *Access:* what Android has to allow.
  - *Help:* Show the tour, Run the setup again, then logs and tests.

"Run the setup again" still asks nothing, because nothing gets lost: that sentence stays.

## Under "Handover from Roost", after "Nothing shows between the apps"

The app says so only when Android's own change between the two windows is over, 600 milliseconds after its card is there at the latest: until then the
picture could go dark for a moment.

## Under the sounds, after "The chime plays only while the app is on screen"

- Roost plays `Back` when the power button turns the screen off, also over a game or a video: it answers a press. When the screen goes off by itself, it
  stays silent.

## In place of "Empty screens" and "Errors"

- **Empty screens:** centred: an icon that fits the page, such as a trash can on the empty trash, else the app's logo; both dim and equally large
  (`FireDimIcon`, `FireDimMark`). Then a serif title, one sentence, and one button that fixes it (it takes focus, `Grow`), optionally a second one. The search
  pages keep the logo in every app.
- **Errors:** the same layout, also with a fitting icon or the logo, never a coal. The title says what happened, the sentence what to do; buttons Try
  again and Back. The raw error only behind a Details button. Never a stack trace on screen.

The table's rows "Empty and error screens" and "Crash screen" name `FireDimIcon` or `FireDimMark` in place of `FireCoal`.

## At "What a quick menu says and does", after "the way into the app's settings last"

Wildfire is the exception: "Settings" is the first row of "This page", and on a page the focus starts below it, on what is used most.

## Follows from it

- The line on dialogs no longer names licences as an example for long texts.
- Ember's "Key click sound" and "Follow Hearth's Sound volume" stay in "Sound and feel", next to "Interface sounds".
