# Firelight kit

The shared look of Hearth, Cauldron, Ember, Wildfire and Skewer: one design, one set of files, for Android apps in
Kotlin and Jetpack Compose.

- `kit/`: the 28 kit files. Colours, focus, cards, menus, sounds, logos and the names of the shared Hearth folder.
- `FIRELIGHT.md`: the design guide. It says how the parts are used and how the apps behave.
- `firelight.gradle`: brings the kit into an app's build.

Every version has a tag with the number in `kit/FireSpec.kt`: `v29`, `v30` and so on. A tag never changes.

## In an app

The app links to one version of this repo, as a Git submodule in the folder `firelight_kit`.

After cloning the app, fetch the kit:

    git submodule update --init firelight_kit

Take another version:

    git -C firelight_kit fetch --tags
    git -C firelight_kit checkout v30
    git add firelight_kit

The app's build file names the package its code imports the kit from, and applies `firelight.gradle` (see there). The
app's own Firelight files, its fonts and its list of accents stay in the app.

The ZIP files that GitHub adds to an app's release don't contain submodules. The kit's source is here, under the tag
the app links to.

## Changing the kit

The kit and the guide are changed only here, never in an app. Raise `VERSION` in `kit/FireSpec.kt`, try the change in
an app first, and then set the new tag.

## Licence

GPL-3.0, see `LICENSE`.
