package app.hearth.firelight

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Firelight kit: the hint row. Same file in every app, see FireSpec.kt.

/**
 * One controller hint: [key] as the badge shows it ("A", "Start", "L2/R2"), [label] its word, and [priority] which
 * hints go first when the bar is too narrow: 0 always stays, higher numbers go first. [firePriority] gives the usual
 * order; pass your own where a screen needs another.
 *
 * [onClick] is what a finger on it does. A hint with two keys ("L1/R1") has an action for each: [onFirst] for the first key, [onClick] for the
 * second one and for the word. Without [onFirst] the first key does what [onClick] does.
 *
 * [onHold] and [onLet] are for a hint that is held ([FireHoldHint], which takes them by itself): a finger that comes down, with its time, and lets go.
 */
data class FireHint(val key: String, val label: String, val priority: Int = firePriority(key), val onFirst: (() -> Unit)? = null, val onHold: ((Long) -> Unit)? = null, val onLet: () -> Unit = {}, val onClick: (() -> Unit)? = null)

/**
 * The order in which hints are dropped on a narrow bar, the same in all apps: Select first, then L1, R1, B, Y, X.
 * A and Start always stay. It goes by the role of the button, so apps that swap the confirm button (Nintendo layout)
 * should pass the role's key ("A" for confirm), not the printed letter.
 */
fun firePriority(key: String): Int = when (key) {
    "A", "Start" -> 0
    "X" -> 1
    "Y" -> 2
    "B" -> 3
    "R1", "R2", "L1/R1", "L2/R2" -> 4
    "L1", "L2" -> 5
    "Select" -> 6
    else -> 3
}

/**
 * Hints in the order they stand in every bar: the L and R keys, A, X, Y, B, Select, Start. Two of the same kind keep the order they
 * came in. It goes by the role of a button, as [firePriority]: an app that swaps the confirm button (Nintendo layout) passes [role].
 */
fun fireInOrder(hints: List<FireHint>, role: (FireHint) -> String = { it.key }): List<FireHint> = hints.sortedBy {
    when (role(it).substringBefore('/')) { "A" -> 1; "X" -> 2; "Y" -> 3; "B" -> 4; "Select" -> 5; "Start" -> 6; else -> 0 }
}

/** A finger that holds: [hold] when it comes down, [let] when it lets go or leaves. */
internal fun Modifier.fireHeld(hold: (Long) -> Unit, let: () -> Unit): Modifier = composed {
    val down by rememberUpdatedState(hold)
    val up by rememberUpdatedState(let)
    pointerInput(Unit) { awaitEachGesture { val d = awaitFirstDown(); d.consume(); down(d.uptimeMillis); waitForUpOrCancellation(); up() } }
}

/**
 * A row of hints that measures them, instead of guessing their width from the number of letters. Where they don't fit, the gaps
 * close from [spacing] down to [least]; then it drops the hints with the highest [FireHint.priority] until the rest fit the width
 * it is given, and keeps their order. So a larger font, another language or wider badges can never push the hints into the buttons
 * beside them.
 *
 * [item] draws one hint (badge and word); it should be a single row.
 */
@Composable
fun FireHintRow(
    hints: List<FireHint>,
    modifier: Modifier = Modifier,
    spacing: Dp = FireSpec.HINT_GAP,
    least: Dp = FireSpec.HINT_GAP_LEAST,
    /** Draws nothing at all where not even the hints that always stay fit, instead of letting them run over. */
    orNone: Boolean = false,
    /**
     * How high the touch area of each hint with an [FireHint.onClick] is: [FireSpec.BAR] in a bottom bar. It reaches halfway to the hints beside
     * it. It lies behind the hints and changes neither their look nor the row's size. 0: only what [item] itself takes.
     */
    reach: Dp = 0.dp,
    item: @Composable (FireHint) -> Unit,
) {
    SubcomposeLayout(modifier) { constraints ->
        // with [orNone] a hint is measured at its own width: squeezed into the row it would lose its word and still count as one that fits
        val loose = Constraints(maxWidth = if (orNone) Constraints.Infinity else constraints.maxWidth, maxHeight = constraints.maxHeight)
        val slots = hints.mapIndexed { i, h -> subcompose(i) { Box { item(h) } }.map { it.measure(loose) } }
        val widths = slots.map { s -> s.sumOf { it.width } }
        val keep = hints.indices.toMutableList()
        val full = spacing.roundToPx()
        // the widest gap the hints that are left can have; without a bound they get all they want
        fun gap(): Int = if (keep.size < 2 || !constraints.hasBoundedWidth) full else minOf(full, (constraints.maxWidth - keep.sumOf { widths[it] }).floorDiv(keep.size - 1))
        fun fits(): Boolean = !constraints.hasBoundedWidth || if (keep.size < 2) keep.sumOf { widths[it] } <= constraints.maxWidth else gap() >= minOf(least.roundToPx(), full)
        while (keep.isNotEmpty() && !fits()) {
            val drop = keep.maxByOrNull { hints[it].priority } ?: break
            if (hints[drop].priority <= 0) break
            keep.removeAt(keep.indexOf(drop))
        }
        if (orNone && !fits()) keep.clear()
        val gap = maxOf(0, gap())
        fun total(): Int = keep.sumOf { widths[it] } + gap * maxOf(0, keep.size - 1)
        val height = keep.maxOfOrNull { i -> slots[i].maxOfOrNull { it.height } ?: 0 } ?: 0
        val width = minOf(total(), constraints.maxWidth)
        var left = 0
        val areas = if (reach <= 0.dp) emptyList() else keep.flatMap { i ->
            val start = left
            val from = left - gap / 2
            left += widths[i] + gap
            val to = left - gap / 2
            fun area(name: String, at: Int, end: Int, tap: () -> Unit) = subcompose(name) { Box(Modifier.pointerInput(tap) { detectTapGestures { tap() } }) }
                .map { at to it.measure(Constraints.fixed((end - at).coerceAtLeast(0), reach.roundToPx())) }
            val hold = hints[i].onHold
            if (hold != null) return@flatMap subcompose("hold$i") { Box(Modifier.fireHeld(hold, hints[i].onLet)) }.map { from to it.measure(Constraints.fixed((to - from).coerceAtLeast(0), reach.roundToPx())) }
            val tap = hints[i].onClick
            val first = hints[i].onFirst
            if (first == null || '/' !in hints[i].key) { if (tap == null) emptyList() else area("tap$i", from, to, tap) }
            else {
                // two keys: the first one's area ends in the middle of the gap between them
                val one = subcompose("key$i") { FireHintKeyRoom(hints[i].key.substringBefore('/')) }.maxOfOrNull { it.measure(Constraints()).width } ?: 0
                val middle = minOf(start + one + FireSpec.HINT_KEY_GAP.roundToPx() / 2, to)
                area("first$i", from, middle, first) + if (tap == null) emptyList() else area("tap$i", middle, to, tap)
            }
        }
        layout(maxOf(width, constraints.minWidth), maxOf(height, constraints.minHeight)) {
            var x = 0
            // the touch areas first, so they lie behind: a hint that takes a tap itself keeps it
            areas.forEach { (at, p) -> p.place(at, (height - p.height) / 2) }
            keep.forEach { i ->
                slots[i].forEach { p ->
                    p.place(x, (height - p.height) / 2)
                    x += p.width
                }
                x += gap
            }
        }
    }
}
