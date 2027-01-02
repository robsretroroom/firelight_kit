# Firelight kit

The shared look of the Firelight apps: one design, one set of files, for Android apps in Kotlin and Jetpack Compose.

| App | What it is |
| --- | --- |
| [Hearth](https://github.com/robsretroroom/hearth_frontend) | Launcher and library for retro games |
| [Cauldron](https://github.com/robsretroroom/cauldron_emulator) | Emulator for classic systems |
| [Skewer](https://github.com/robsretroroom/skewer_native) | Runs Switch games you dumped yourself, a fork of Peanuts Native |
| [Ember](https://github.com/robsretroroom/ember_keyboard) | On-screen keyboard |
| [Wildfire](https://github.com/robsretroroom/wildfire_browser) | Web browser |
| [Woodpile](https://github.com/robsretroroom/woodpile_files) | File app |
| [Roost](https://github.com/robsretroroom/roost_lockscreen) | Lockscreen for rooted handhelds |

## What is in here

- `kit/`: the 38 kit files. Colours, focus, cards, menus, sounds, logos and the names of the shared Hearth folder.
- `FIRELIGHT.md`: the design guide. It says how the parts are used and how the apps behave.
- `CHANGES.md`: what is new in each kit, and what an app has to do itself when it takes it.
- `mockups/`: pictures of what is decided but not built yet, with a list for each app.
- `firelight.gradle`: brings the kit into an app's build.
- `tools/` and `testing/`: what the apps' tests share. Each app has a copy.

## Versions

Every version is one commit of this repo, and an app links to exactly that commit:

| Kit | Commit |
|---|---|
| 29 | `d23023f` |
| 30 | `58b6d5c` |
| 31 | `1d50e37` |
| 32 | `2ec6caa` |
| 33 | `d288ad8` |
| 34 | `befba01` |
| 35 | `9111f6b` |
| 36 | `320a182` |
| 37 | `0871756` |
| 38 | `86fb70b` |
| 39 | `243a43c` |
| 40 | `56e4fca` |
| 41 | `d5612c8` |
| 42 | `cbb11ad` |
| 43 | `e81ab4d` |
| alpha | `283e6b6` (first `0516fda`) |
| beta | `d27003c` (before it `e69be9c`, `19a7400` and `7639e7f`; no app has used those) |
| gamma | `3246816` (first `a0cf8f7`, which apps use too) |
| delta | `c9d77cb` |

Since January 2027 a kit has a name: kit alpha comes after kit 43, then kit beta, gamma and delta. In the code alpha is 44, beta 45, gamma 46 and delta 47.

## In an app

The app links to one version of this repo, as a Git submodule in the folder `firelight_kit`.

After cloning the app, fetch the kit:

    git submodule update --init firelight_kit

Take another version:

    git -C firelight_kit fetch origin
    git -C firelight_kit checkout COMMIT
    git add firelight_kit

The app's build file names the package its code imports the kit from, and applies `firelight.gradle` (see there). The
app's own Firelight files, its fonts and its list of accents stay in the app.

The ZIP files that GitHub adds to an app's release don't contain submodules. The kit's source is here, at the commit
the app links to.

## Changing the kit

The kit and the guide are changed only here, never in an app. Raise `VERSION` in `kit/FireSpec.kt`, give the new
version its section in `CHANGES.md`, try the change in an app first, and then add it to the table above.

## Licence

GPL-3.0, see `LICENSE`.
