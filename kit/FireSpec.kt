package app.hearth.firelight

import androidx.compose.ui.unit.dp

// Firelight kit: the numbers.
// The files of this folder (the drawing Fire*.kt files, FireSounds.kt and HearthFolder.kt) are shared by Hearth,
// Cauldron, Ember, Wildfire, Skewer, Woodpile and Roost. They live in the repo firelight_kit; each app links to one version of it, and its
// build puts the app's own package into the first line (firelight.gradle). Each app's own Firelight parts and screens
// stay in the app (firelight/hearth, firelight/cauldron, firelight/ember, firelight/wildfire) and are not shared.
// Change the shared files only in that repo, and raise VERSION with every new version.

/** The measurements of the Firelight design, shared by all apps. */
object FireSpec {
    const val VERSION = 47
    /** What this kit is called, in the changelogs too. */
    const val NAME = "delta"

    // Focus of growing items: tiles, cards, covers.
    /** How far a focused growing item grows past its edge, at most, on each side. One uniform scale: the longer side grows this much, the shorter side a little less, so text is never stretched. */
    val GROW = 4.dp
    /** The thin ring just outside a focused growing item. */
    val RING = 1.dp
    /** How far the glow of a focused growing item reaches past its edge. */
    val GLOW = 8.dp

    // Focus of dense items: keys, list rows, tabs, menu rows, text fields, buttons in a row.
    /** The ring inside a focused dense item. Dense items do not grow and draw nothing outside themselves. */
    val INNER_RING = 2.dp

    /** The farthest any focus effect reaches past an item's edge: GROW + GLOW. */
    val REACH = 12.dp
    /** The space between growing items: twice REACH, so two neighbours' effects can never meet. */
    val GAP = 24.dp
    /** The least space between a growing item and the header, the hint bar or a screen edge. Also the padding of every grid and list, so a list does not cut the glow of its first or last row. */
    val EDGE = 12.dp

    /** How far the soft edge of a list that scrolls inside a panel reaches (fireEdgeFade, fireListFade). */
    val LIST_FADE = 24.dp
    /** The room above and below the row with the focus while more of such a list lies there, so it stands clear of [LIST_FADE]. See fireAirScroll. */
    val LIST_AIR = 26.dp

    /** Height of the header row and of the hint bar. */
    val HEADER = 56.dp
    val BAR = 56.dp

    /** A hint key of the hint bar: at least this wide and high, so it is a comfortable finger target (it can be tapped). */
    val HINT_KEY = 40.dp
    /** A hint key where room is short: inside Ember's keyboard. */
    val HINT_KEY_COMPACT = 28.dp

    /** Between the two keys of one hint ("L1/R1"). */
    val HINT_KEY_GAP = 4.dp

    /** Between two hints of a bar, and the least of it: a bar short of room closes its gaps before it leaves a hint out. */
    val HINT_GAP = 20.dp
    val HINT_GAP_LEAST = 12.dp

    val TILE_RADIUS = 22.dp
    val CARD_RADIUS = 20.dp
    val ROW_RADIUS = 16.dp
    val PILL_RADIUS = 999.dp

    /** How strong a row that can't be changed here ("Set in Hearth") is drawn without the focus; with it, its words stand at full strength. */
    const val LOCKED_ALPHA = 0.6f

    /** A screen narrower than this (in the app's own units, however the device is held) has no button hints without a controller, see FireController.kt. */
    val NARROW = 640.dp

    /** How long focus takes to settle, with animations on. */
    const val FOCUS_MS = 120
    /** How long the item that lost focus takes to fade back: its fill, its text and its outline together. */
    const val FOCUS_OUT_MS = 180
    /** How strong the outline and the glow of that item still are at once, next to a focused one. They fade faster than its fill, so no bare outline is left behind. */
    const val FOCUS_OUT_RING = 0.3f
}
