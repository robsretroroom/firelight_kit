# Troubles with tests that an app has solved

What one app found and another could run into. New ones come from the apps' reports.

- **"Compose Runtime internal error" in a test of the see-through menus** that takes the real still: `NoPixelCopy.java` in this folder (Hearth, Cauldron and Wildfire each ran into it).
- **Every test is slower than the one before:** `QuickClock.kt` and `FreshFrames.kt` in this folder (Ember).
- **`performScrollToNode` never ends, until the memory is full:** a list that shifts itself when it comes to rest undoes the scrolling each time. Give the row the focus directly, without that call (Wildfire).
- **Only some classes, `[only WaysTest]` in the message of the commit:** the step "Which tests" in Wildfire's `.github/workflows/build.yml` can be copied.
- **The line for Pillow breaks the build file** when it stands on one line after `run:`, because of `:all: `. Put it below `run: |` (Woodpile).
- **Tests that open the real window disturb each other:** they can share one app object. Clear it before each test (Woodpile).
- **`NoPixelCopy.java` in a Kotlin project** belongs in `src/test/java` (Woodpile).
- **A release without a second test:** the jobs "tested" and "release" in Woodpile's `.github/workflows/build.yml` can be copied. Checks that were left out count only when "tested" itself passed and said yes.
- **`FreshFrames.kt` doesn't help everywhere:** where every test class has a process of its own, a run takes as long with it as without. Measure once, and take it out again if it is no quicker (Skewer, Robolectric 4.14.1).
- **Something that asks every few milliseconds comes late in a test, now and then:** Compose's `delay` counts real time, also when the test moves its own clock. Let the test wait in real time until it shows (Skewer).
- **GitHub refuses the push of a release branch** because the chat's copy lacks the old history: `git fetch --unshallow origin`, then push again. Never force it (Cauldron).
- **A test that sets a controller passes only after another test:** the first screen of a process looks for a controller (`FireController.start`), finds none and takes back what the test had set (`inUse`). Set its private field `started` to true as well, before `inUse` (Cauldron, `controllerInUse` in `FirelightShots.kt`; Skewer and Woodpile set `inUse` by hand too).
- **One run on several machines, and a count that every test ran once:** `tools/firelight-parts.py`, `tools/firelight-checked.sh` and the jobs "plan", "tests" and "pictures" in Cauldron's `.github/workflows/build.yml`. A class may be split in halves. Only for a run over 15 minutes.
- **Made-up apps for the window "Share"** are found only with `addOrUpdateActivity` of Robolectric's package manager; `installPackage` alone isn't enough (Wildfire).
