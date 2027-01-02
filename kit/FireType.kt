package app.hearth.firelight

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Firelight kit: type. Same file in every app, see FireSpec.kt.

/** The serif for titles. Each app provides its bundled Fraunces here; without it, the system serif. */
val LocalFireSerif = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

/** The sans for everything else. */
val LocalFireSans = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

/** Text sizes of every Firelight screen. */
object FireType {
    /** In an app that follows Android's font size setting: up to this much; above it, text stays at this size so layouts hold. */
    const val MAX_FONT_SCALE = 1.3f

    val SCREEN_TITLE = 30.sp
    val STATE_TITLE = 30.sp
    val DIALOG_TITLE = 24.sp
    val CARD_TITLE = 24.sp
    /** On a card too narrow for [CARD_TITLE]: two side by side on a phone held upright. */
    val CARD_TITLE_NARROW = 18.sp
    /** The title of a Start menu, and of the options of a game or a file. */
    val MENU_TITLE = 22.sp
    /** A screen's title that is too long for [SCREEN_TITLE], on the page for a text: still the serif, only smaller. */
    val SCREEN_TITLE_LONG = 22.sp
    // a game's name where it is the title, in the serif: on its page (see fireGameTitle), in Showcase held sideways, and in a list with the focus
    val GAME_TITLE = 44.sp
    val GAME_TITLE_LONG = 32.sp
    val GAME_TITLE_COMPACT = 28.sp
    val SHOWCASE_TITLE = 36.sp
    val LIST_NAME_FOCUSED = 21.sp
    /** The other names of that list, in the plain font. */
    val LIST_NAME = 17.sp
    /** The name of the file with the focus, in a list of files. */
    val FILE_NAME_FOCUSED = 18.sp
    /** A game's name on its page held upright, and what stands under it. */
    val GAME_TITLE_UPRIGHT = 30.sp
    val SUMMARY = 15.sp
    // under the covers of Showcase held upright
    val SHOWCASE_NAME = 26.sp
    val SHOWCASE_SUMMARY = 14.5.sp
    // on covers and tiles
    val TILE_NAME = 22.sp
    val COVER_NAME = 18.sp
    // the setup: a step's title, its sentence, the steps' names in the panel, and the title of a choice or a row
    val SETUP_TITLE = 28.sp
    val SETUP_TEXT = 16.sp
    val SETUP_STEP = 14.sp
    val SETUP_CHOICE = 17.sp
    val TOUR_TITLE = 26.sp
    /** The game's name on the Starting screen, and the word above it. */
    val STARTING_NAME = 30.sp
    val STARTING = 14.sp
    /** Tabs of a header; tabs with a number (Skewer's library) are as large as [BODY]. */
    val TAB = 14.sp
    /** Rows and cards of the quick menu, a slider's value, the text of a licence. */
    val QUICK = 14.sp
    val VALUE = 14.sp
    val LICENCE = 14.sp
    /** The arrow of a row that opens a page. */
    val ARROW = 18.sp
    // the big clock of Roost's lockscreen, in words (up to three lines) and in numbers, and on a narrow screen
    val CLOCK_WORDS = 72.sp
    val CLOCK_NUMBERS = 140.sp
    val CLOCK_WORDS_NARROW = 48.sp
    val CLOCK_NUMBERS_NARROW = 96.sp
    /** The large letter while a list is jumped through by letter (L2, R2). */
    val JUMP = 88.sp
    val SPLASH_NAME = 32.sp
    val ROW = 16.sp
    val BODY = 15.sp
    val BUTTON = 15.sp
    val HINT = 14.sp
    val SMALL = 13.sp
    val CAPS = 12.sp
    val BYLINE = 12.sp
}

/** A title in the serif. Titles get a minimum height, never a fixed one, and cut long text with "…". */
@Composable
fun fireTitle(size: TextUnit, color: Color, weight: FontWeight = FontWeight.SemiBold): TextStyle =
    TextStyle(fontFamily = LocalFireSerif.current, fontSize = size, fontWeight = weight, color = color, letterSpacing = (-0.01).em)

/** How big a game's name stands on its page: 44, 32 with more than 26 letters, 28 on a compact screen. */
fun fireGameTitle(name: String, compact: Boolean = false): TextUnit =
    if (compact) FireType.GAME_TITLE_COMPACT else if (name.length > 26) FireType.GAME_TITLE_LONG else FireType.GAME_TITLE

/** Everything that is not a title. */
@Composable
fun fireText(size: TextUnit, color: Color, weight: FontWeight = FontWeight.Medium): TextStyle =
    TextStyle(fontFamily = LocalFireSans.current, fontSize = size, fontWeight = weight, color = color)

/** Small capitals such as STEP 2 OF 4 or CONTINUE. */
@Composable
fun fireCaps(color: Color): TextStyle =
    TextStyle(fontFamily = LocalFireSans.current, fontSize = FireType.CAPS, fontWeight = FontWeight.Bold, color = color, letterSpacing = 0.1.em)

/**
 * Wrap an app's root in this: caps Android's font size setting at [FireType.MAX_FONT_SCALE]. It changes nothing in an app
 * that fixes its font scale at 1.0 (Hearth, Cauldron, Wildfire, Woodpile and Roost for now). See FIRELIGHT.md, "Text size".
 */
@Composable
fun FireFontScale(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    val capped = minOf(d.fontScale, FireType.MAX_FONT_SCALE)
    if (capped == d.fontScale) content() else CompositionLocalProvider(LocalDensity provides Density(d.density, capped), content = content)
}
