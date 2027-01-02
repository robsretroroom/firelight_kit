package app.hearth.firelight

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// Firelight kit: the one small sign for running work. Same file in every app, see FireSpec.kt.
// It has one fixed place, the same on every page: held upright in the strip at the top, right after the time ([FireCameraStrip]); on every other screen at the left of the bar, after the app's own
// button ([FireBottomBar]); where there is no such bar, over a picture or a video and on a square screen used by touch, in a small pill ([FireWorkPill]). An app names its work once, around all its
// screens: CompositionLocalProvider(LocalFireWork provides FireWorkNow(...)), and gives LocalFireWork.current to the one of the three that the screen has, never to two.

/**
 * Work that goes on behind the screen. [words] say what ("Artwork 48 of 112"): they are read out, and stand in the window that a tap opens. [share]: how far it is, 0 to 1, or null while nobody knows.
 * [onTap]: a finger opens the window with what goes on and "Stop"; with a controller the same is in the menu, the sign is no focus stop.
 */
class FireWorkNow(val words: String, val pal: FirePal, val share: Float? = null, val animate: Boolean = true, val onTap: (() -> Unit)? = null)

/** The work that goes on, null for none. */
val LocalFireWork = compositionLocalOf<FireWorkNow?> { null }

/** The gap between the app's own button, or the time, and the sign. */
internal val FIRE_WORK_GAP = 12.dp

/**
 * The sign: a breathing ember and "43%", or the ember alone without a [FireWorkNow.share] and where the percentage has no room. It is as wide as with two digits the whole time, so nothing beside it moves
 * while it counts. [letters]: smaller in the strip and on a square screen.
 */
@Composable
fun FireWorkSign(work: FireWorkNow, modifier: Modifier = Modifier, letters: TextUnit = FireType.BODY) {
    val style = fireText(letters, work.pal.text, FontWeight.Medium)
    val measure = rememberTextMeasurer()
    val full = remember(style, measure) { measure.measure("88%", style, softWrap = false, maxLines = 1).size.width }
    val percent = fireDownloadPercent(work.share)
    Layout(
        {
            FireWorkEmber(FireWork.Working, work.pal, animate = work.animate)
            BasicText(percent, style = style, maxLines = 1, softWrap = false)
        },
        modifier.heightIn(min = 44.dp).fireTap(null, work.onTap).clearAndSetSemantics {
            contentDescription = work.words
            work.onTap?.let { tap -> role = Role.Button; onClick { tap(); true } }
        }.padding(horizontal = 4.dp),
    ) { parts, c ->
        val ember = parts[0].measure(Constraints())
        val gap = 7.dp.roundToPx()
        // without room for the percentage it isn't measured, so nothing of it is drawn
        val words = if (percent.isNotEmpty() && ember.width + gap + full <= c.maxWidth) parts[1].measure(Constraints()) else null
        val w = ember.width + if (words == null) 0 else gap + maxOf(full, words.width)
        val h = maxOf(ember.height, words?.height ?: 0, c.minHeight)
        layout(w, h) { ember.place(0, (h - ember.height) / 2); words?.place(ember.width + gap, (h - words.height) / 2) }
    }
}

/**
 * The sign in a small solid pill, for a screen without a bar: over a picture or a video under the header at the left, where it comes and goes with the bars; on a square screen used by touch at the
 * bottom left, above the buttons. The pill is 32 high, a finger has 44. Over a picture give [FireWorkNow] the dark palette.
 */
@Composable
fun FireWorkPill(work: FireWorkNow, modifier: Modifier = Modifier) = Box(modifier.height(44.dp).fireTap(null, work.onTap), contentAlignment = Alignment.Center) {
    Box(Modifier.height(FIRE_WORK_PILL).fireSolid(work.pal, RoundedCornerShape(50)).padding(horizontal = 10.dp), contentAlignment = Alignment.Center) { FireWorkSign(work, letters = FireType.SMALL) }
}
private val FIRE_WORK_PILL: Dp = 32.dp
