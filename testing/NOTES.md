# Troubles with tests that an app has solved

What one app found and another could run into. New ones come from the apps' reports.

- **"Compose Runtime internal error" in a test of the see-through menus** that takes the real still: `NoPixelCopy.java` in this folder (Hearth, Cauldron and Wildfire each ran into it).
- **Every test is slower than the one before:** `QuickClock.kt` and `FreshFrames.kt` in this folder (Ember).
- **`performScrollToNode` never ends, until the memory is full:** a list that shifts itself when it comes to rest undoes the scrolling each time. Give the row the focus directly, without that call (Wildfire).
- **Only some classes, `[only WaysTest]` in the message of the commit:** the step "Which tests" in Wildfire's `.github/workflows/build.yml` can be copied.
