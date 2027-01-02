package app.hearth.firelight

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

// Firelight kit: the one small sign for running work, in the header of every screen. Same file in every app, see FireSpec.kt.
// An app names its work once, around all its screens: CompositionLocalProvider(LocalFireWork provides FireWorkNow(...)). Every FireHeader then shows
// the sign by itself, left of the search and the time. A header of the app's own puts a FireWorkSign in its row, with one FireWorkRoom for both.

/**
 * Work that goes on behind the screen. [words]: a few ("Artwork 48 of 112", "Copying 45%"). [share]: how far it is, 0 to 1, or null while nobody knows. [longest]: the
 * longest the words get ("Artwork 112 of 112"), so the sign keeps its size and its form while it counts. [onTap]: a finger opens the window with what goes on and "Stop";
 * with a controller the same is in the menu, the sign is no focus stop.
 */
class FireWorkNow(val words: String, val pal: FirePal, val share: Float? = null, val longest: String = words, val animate: Boolean = true, val onTap: (() -> Unit)? = null)

/** What every [FireHeader] shows, null for nothing. */
val LocalFireWork = compositionLocalOf<FireWorkNow?> { null }

/** How much of the sign has room in a header's row: [fireWorkRoom] on the row finds it out, the [FireWorkSign] in it goes by it. */
class FireWorkRoom {
    internal var size by mutableStateOf(FireWorkSize.Words)
    // how wide the sign is with the words and with the percentage, as it told when it was asked last
    internal var words = 0; internal var percent = 0
}
internal enum class FireWorkSize { Words, Percent, Ember }

/**
 * On a header's own row, after its height and its room at the sides: it asks how wide the row wants to be. The sign has its words where they fit beside everything else, else the percentage, and where
 * only that would cut a title, the ember alone. Beside tabs, which scroll anyway, it keeps the percentage. [on] false: no work, nothing is asked.
 */
fun Modifier.fireWorkRoom(room: FireWorkRoom, on: Boolean): Modifier = if (!on) this else this.layout { m, c ->
    // what the row wants without the sign; a part of it that can't say so (a list of tabs) has no room to give
    val rest = runCatching { m.maxIntrinsicWidth(if (c.hasBoundedHeight) c.maxHeight else Constraints.Infinity) - room.words }.getOrDefault(Int.MAX_VALUE / 2)
    room.size = when {
        !c.hasBoundedWidth || rest + room.words <= c.maxWidth -> FireWorkSize.Words
        rest + room.percent <= c.maxWidth || rest > c.maxWidth -> FireWorkSize.Percent
        else -> FireWorkSize.Ember
    }
    val p = m.measure(c)
    layout(p.width, p.height) { p.place(0, 0) }
}

/** A phone held upright: there the sign is always short. */
@Composable
internal fun firePhoneUpright(): Boolean = LocalConfiguration.current.let { it.screenHeightDp > it.screenWidthDp && it.screenWidthDp < 600 }

/** The sign: a breathing ember, and beside it the words, or only "43%" where [room] has found no room for them, or nothing. Without a [FireWorkNow.share] the short one is the ember alone. */
@Composable
fun FireWorkSign(work: FireWorkNow, room: FireWorkRoom, modifier: Modifier = Modifier) {
    val upright = firePhoneUpright()
    val style = fireText(FireType.BODY, work.pal.text, FontWeight.Medium)
    val measure = rememberTextMeasurer()
    fun wide(s: String) = measure.measure(s, style, softWrap = false, maxLines = 1).size.width
    val long = remember(work.longest, work.words.length, style, measure) { maxOf(wide(work.longest), wide(work.words)) }
    val percent = fireDownloadPercent(work.share)
    val short = remember(style, measure) { wide("100%") }
    Row(
        modifier.heightIn(min = 44.dp).fireTap(null, work.onTap).clearAndSetSemantics {
            contentDescription = work.words
            work.onTap?.let { tap -> role = Role.Button; onClick { tap(); true } }
        }.padding(horizontal = 4.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Layout(
            {
                FireWorkEmber(FireWork.Working, work.pal, animate = work.animate)
                BasicText(work.words, style = style, maxLines = 1, softWrap = false)
                BasicText(percent, style = style, maxLines = 1, softWrap = false)
            },
            measurePolicy = remember(room, upright, long, short, percent.isEmpty()) { SignPolicy(room, upright, long, short, percent.isNotEmpty()) },
        )
    }
}

/** Asked how wide it wants to be it names the whole words; drawn it takes what [room] says. Held [upright] it never has the words, and without a [percent] the short one is the ember. */
private class SignPolicy(private val room: FireWorkRoom, private val upright: Boolean, private val long: Int, private val short: Int, private val percent: Boolean) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val shown = if (upright && room.size == FireWorkSize.Words) FireWorkSize.Percent else room.size
        val ember = measurables[0].measure(Constraints())
        val words = when { shown == FireWorkSize.Words -> measurables[1]; shown == FireWorkSize.Percent && percent -> measurables[2]; else -> null }?.measure(Constraints())
        val gap = 8.dp.roundToPx()
        val w = ember.width + if (words == null) 0 else gap + maxOf(words.width, if (shown == FireWorkSize.Words) long else short)
        val h = maxOf(ember.height, words?.height ?: 0)
        return layout(w, h) { ember.placeRelative(0, (h - ember.height) / 2); words?.placeRelative(ember.width + gap, (h - words.height) / 2) }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int {
        val gap = 8.dp.roundToPx()
        val ember = measurables[0].maxIntrinsicWidth(height)
        room.percent = ember + if (percent) gap + short else 0
        room.words = if (upright) room.percent else ember + gap + long
        return room.words
    }
}
