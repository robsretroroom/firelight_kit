# Mockups

What Paul decided on 1 January 2027, after the big check of all seven apps. Each picture shows the page as it is today and, beside it, how it will be.
**Nothing here starts a build.** An app changes only when Paul says "start", and its message says what goes into that version.

Where a picture and `FIRELIGHT.md` differ, the guide counts. Where a picture and the table below differ, the table counts: it has Paul's later answers (2, 13, 15, 17, 19, 21). The pictures show what changes, not the exact sizes: those come from the kit. The words in them are meant exactly.

## Your app

| App | Points |
|---|---|
| Hearth | 1, 2, 3, 4, 5, 6, 7, 15, 16, 17, 19, 21, 22, 23, the sign after a value |
| Cauldron | 1, 2, 8, 9, 10, 11, 15, 16, 18, 19, 21, 22, 23, the sign after a value |
| Skewer | 1, 2, 12, 12b, 19, 20, 21, 22 |
| Ember | 2, 13, 19, 22 |
| Wildfire | 2, 14, 17, 19, 21, 22 |
| Woodpile | 2, 19, 21, 22 |
| Roost | 2, 19, 21, 22, and the licence row if it likes |

**From the kit** (kit alpha, done on 1 January; it was called kit 44): 1, 2, 16, 19 and 22. They come into your app with 0.3.0-rc31, see [`rounds/rc31.md`](../rounds/rc31.md); where it differs from this page, it counts. Skewer also changes its own `HandWords` for 1.

**Also in kit alpha, without a picture here:**

- A tap on a row that Hearth locks says "Hearth sets this" (`onLockedTap` of `FireSettingRow`): every app that matches Hearth. Workarounds for it go out then.
- The Start menu and the menu on X are blurred glass, 82 % solid, and fully solid on AMOLED, over a game and over a web page: Hearth, Cauldron, Skewer, Woodpile.
- The open tab is never cut when the row of tabs gets narrower: Hearth, Cauldron. A tile takes smaller letters for a name with a very long word: Hearth. The tree with a flame is one of the kit's icons: Wildfire.

## The points

| | What | Where in the code | Picture |
|---|---|---|---|
| 1 | "Starting": a name in two lines is centred, with 24 free at each side | kit `FireStarting`; Skewer `HandWords` | [01](01-starting-name.jpg) |
| 2 | The accent on Light is the same in every app: the kit has one function that darkens an app's **own** accent, in place of the 22 % that Hearth, Cauldron, Skewer, Ember and Wildfire have themselves; Woodpile and Roost use it too. A colour that comes from Hearth is darkened already and is used as it is, so nothing is done twice. An app that takes only the **name** of Hearth's accent and its colour from its own list (Skewer, Woodpile and Roost with Match Hearth) darkens it with the function, like an accent of its own. Small text in the accent has a contrast of 4.5 to 1 | kit `FirePalette` | [02](02-accent-on-light.jpg) |
| 3 | Hearth: shorter second lines in Settings, none is cut | `ScreensSettings.kt` | [03](03-hearth-second-lines.jpg) |
| 4 | Hearth, view Cards: by touch on 4:3 and square the details fit whole; "Play" has the filled play sign on a phone | `ScreensMain.kt` | [04](04-hearth-view-cards.jpg) |
| 5 | Hearth, "Order of platforms": the header of every page, with back button, time and battery | | [05](05-hearth-order-of-platforms.jpg) |
| 6 | Hearth, phone upright: a download is a small sign in the header, not a card over the name and the search | `AppRoot.kt` | [06](06-hearth-download-on-phone.jpg) |
| 7 | Hearth, 3:2: the last line of a game's page gets all the room beside the hints, else it stands above them. With a picture on 3:2 | `ScreensShowcase.kt` | [07](07-hearth-3-2-last-line.jpg) |
| 8 | Cauldron: settings rows keep their second line beside "About this setting" | `Kit.kt` | [08](08-cauldron-second-lines.jpg) |
| 9 | Cauldron, setup on a phone: 9 above and below the text of a row, not 4 | `LocalDenseRows` | [09](09-cauldron-setup-row.jpg) |
| 10 | Cauldron: the row "Vibration" under "Sound and feel", off at first. It is a new setting in the backup, so the version stops before the release; an old backup without it still restores and leaves it as it is. The rows about rumble stay under Controls | `Settings.kt` | [10](10-cauldron-vibration.jpg) |
| 11 | Cauldron: the 4:3 tests use 960 x 720, not 1024 x 768. First, because the new pictures may show more | tests | [11](11-cauldron-4-3-tests.jpg) |
| 12 | Skewer over a game: 10 between buttons that stand below each other | | [12](12-skewer-over-a-game.jpg) |
| 12b | Skewer, "Button mapping": the handheld drawn as in Ember, also over a game and with a separate controller. On 4:3, square and upright no picture, so the eight rows have room | `PadMapUi.java`, `HandheldPicture` | [12b](12b-skewer-button-mapping.jpg) |
| 13 | Ember's tour: on low keys the badge stands beside the word "Select"; where it has no room (large letters) the badge goes and the word stays as it is, in the middle. The drawing didn't check that | `Buttons.kt` | [13](13-ember-tour-select.jpg) |
| 14 | Wildfire, Settings: six accent colours in a row | `Settings.kt` | [14](14-wildfire-colours.jpg) |
| 15 | Rows under "Access" as in the other apps: ember or coal, "Allowed" or "Not allowed", the own window first. Root in Hearth: the line stays "Lists and closes running apps", also after a no, and "No root found" stays | Hearth, Cauldron | [15](15-access-rows.jpg) |
| 16 | The menu on X is the kit's small card, 300 wide, beside the game | Hearth, Cauldron | [16](16-menu-on-x.jpg) |
| 17 | The same words for the same thing. In Hearth also "Turn off" (root), "Apply" (launch profiles), "Use SteamGridDB", and "Continue" with "Not now" (installing emulators); no question says only "Confirm" | Hearth, Wildfire | [17](17-words.jpg) |
| 18 | Cauldron, pause menu on Light: a light logo gets a soft dark halo | `GameMenu.kt` | [18](18-cauldron-pause-logo.jpg) |
| 19 | One second line for each shared setting, from the kit. "Animations": "The splash and everything that moves", in every app. "Vibration": "A short tick when the focus moves"; in Skewer and Cauldron "In the menus, not in games"; in Ember "On each key". Also "Button layout": "Which button confirms", and "Letter on the button": "The letter printed on the button" | all | [19](19-shared-second-lines.jpg) |
| 20 | Skewer, "Join a room" from a game's page: words, no round spinner. Over a game it stays as it is | `RoomsView.java` | [20](20-skewer-join-a-room.jpg) |
| 21 | The chime is for news: the last column of the table counts. Every other message: with an ember or a coal it chimes, in place of the sound of the press; without one it is silent right after a press ("Hearth sets this") and chimes when it comes later (a search that found nothing). Updates themselves stay as they are. Woodpile and Roost also tell a version they found behind a window, a video, the setup or the tour as soon as that is over. No chime while the app is not on the screen: in Woodpile and Roost a message or question waits then and comes with its chime once the player is back | all but Ember | [21](21-chime.jpg) |
| 22 | A preview of the theme in "Look and sound" | kit, then all | [22](22-theme-preview.jpg) |
| 24 | After rc31 (since rc32 replaced by 33): one sign for running work in the header, in place of the loading line, the pill and the card of a download | Hearth, Cauldron, Woodpile | [24](24-work-sign.jpg) |
| 26 | Kit beta, before and after: solid menus, the setup on 4:3, the settings' cards, the sign | everyone | [26](26-kit-beta.jpg) |
| 27 | "See-through menus", off and on: the Start menu, a window from a menu, the quick menu over a page (Dark, Light) and over a game | Hearth, Cauldron, Skewer, Wildfire, Woodpile | [27](27-see-through-menus.jpg) |
| 28 | The bar behind an open menu or window: dimmed with the rest, only its own hints bright | everyone | [28](28-bar-behind-menus.jpg) |
| 23 | The tour's cards: "Back" with "Skip tour" right beside it, "Next" at the far right; where they don't fit, "Next" alone below at the right. In Cauldron this replaces the earlier decision to leave these rows as they are | Hearth, Cauldron | [23](23-skip-tour.jpg) |
| 29 | After rc32: Roost's background from the last game, and its switch; "See-through menus" locked by Match Hearth | Roost; Cauldron, Skewer, Wildfire, Woodpile | [29](29-last-artwork-and-match-hearth.jpg) |
| 30 | After rc32: every sign in the middle of its key. A is today, B counts | Ember | [30](30-ember-centred-keys.jpg) |
| 31 | For later, don't build: blurred glass around the keys | Ember | [31](31-ember-glass-later.jpg) |
| 32 | Four places for the sign of running work that were looked at. None of them counts, 33 does | Hearth, Cauldron, Woodpile | [32](32-place-of-the-work-sign.jpg) |
| 33 | After rc32: the sign for running work has one fixed place, upright after the time, else at the left of the bar. It replaces the place in 24 | Hearth, Cauldron, Woodpile | [33](33-work-sign-one-place.jpg) |
| 34 | After rc32: the same sign over a picture or a video, in a pill | Woodpile | [34](34-work-sign-over-a-video.jpg) |
| 35 | After rc32: with "Button hints" on "With the cursor" the page ends above the bar while a window or the address bar is open | Wildfire | [35](35-wildfire-hints-over-a-page.jpg) |
| 36 | After rc32: the page's bar stays, dimmed, with the Start menu and with the menu on X; the button that opened it stays lit. A window has its own hints | Hearth, Cauldron, Skewer, Woodpile | [36](36-hints-while-a-menu-is-open.jpg) |
| 37 | After rc32: the lower edge of both menus is on one line, the menu on X grows upwards (drawn by the kit) | the same four | [37](37-both-menus-on-one-line.jpg) |
| 38 | Kit gamma: the sign for running work, "Share" and "Open with" (drawn by the kit) | all with these parts | [38](38-kit-gamma.jpg) |
| 39 | For kit delta: the same animations in every app. "Chosen" counts (Paul, 2 January 2027): the menus out of their button (3), everything else small (1). A page for a browser | all | [39](39-same-animations.html) |
| 40 | For rc34: movement: a page opens, and going back | all | [40](40-movement-pages.jpg) |
| 41 | For rc34: movement: the Start menu and the menu on X grow out of their button | all | [41](41-movement-menus.jpg) |
| 42 | For rc34: movement: windows, messages, one after another, and a list for each app | all | [42](42-movement-windows-messages.jpg) |
| 43 | For rc34: "Share" and "Open with": more follows, icons from Hearth's pack, "Print" once | Skewer, Wildfire, Woodpile, Hearth | [43](43-share.jpg) |
| 44 | For rc34: "Share" over a running game | Skewer | [44](44-skewer-share-over-a-game.jpg) |
| 45 | For rc34: hints that stand still while work runs | Hearth, Cauldron, Woodpile | [45](45-hints-stand-still.jpg) |
| 46 | For rc34: a long menu on X reaches over the header | Woodpile | [46](46-woodpile-long-menus.jpg) |
| 47 | For rc34: its own scroll bar | Wildfire | [47](47-wildfire-scroll-bar.jpg) |
| 48 | For rc34: the list "Controller" on the smallest screen; the text of "Remove image" | Ember, Roost | [48](48-ember-and-roost.jpg) |
| 49 to 51 | For rc34: an icon for "Android's menu" in place of the three dots. G in 51 counts (Paul, 2 January 2027) | Skewer, Wildfire, Woodpile | [49](49-androids-menu-icon.jpg), [50](50-androids-menu-icon-more.jpg), [51](51-androids-menu-icon-robot.jpg) |
| 52, 53 | For rc34: "Print" and "Android's menu" with other accent colours. B in 53 counts (Paul, 2 January 2027); the brown ones in 49 to 52 don't | Skewer, Wildfire, Woodpile | [52](52-icons-and-the-accent.jpg), [53](53-icons-in-the-accent.jpg) |
| 54 | Kit delta, drawn by the finished kit: "Share" in every shape, the two icons in every theme, the movement, the hints, the scroll bar | all | [54](54-kit-delta.jpg) |

**Three choices:**

- **[The sign after a value](choice-value-sign.jpg):** Hearth and Cauldron show "›" on a row that opens a choice, as the kit draws it.
- **[The licence row](choice-androidx-licence.jpg):** all parts of AndroidX and Jetpack Compose may share one row. Hearth, Cauldron, Ember and Wildfire have it that way already, so nothing changes there. Roost may shorten its list, it doesn't have to.
- **[Woodpile's tiles](choice-woodpile-tiles.jpg)** stay 14 apart. Nothing changes.

The folder `canvas` has the same boards as pages for a browser; `main.html` is the overview.
