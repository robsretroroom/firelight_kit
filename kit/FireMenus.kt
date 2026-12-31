package app.hearth.firelight

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Firelight kit: the Start menu panel and the small menu next to an item. Same file in every app,
// see FireSpec.kt. Both only draw: what is in them, when they open (long-press, Options, Start) and where focus goes
// stay each app's own. Put FireRows in them.

object FireMenuSpec {
    val PANEL_WIDTH = 360.dp
    val POPUP_WIDTH = 300.dp
}

/**
 * The Start menu: a panel that opens where it is opened from, at the bottom right. Held sideways it sits right above
 * "Start Menu" in the hint bar, held upright right above the Menu button, FireSpec.EDGE from it, in line with the right
 * edge of the content. It is as high as its entries; a longer menu grows upwards, at most to the header. Place it at the
 * bottom end (Alignment.BottomEnd) of the space between the header and the top of what opened it; its own padding of
 * FireSpec.EDGE is the gap. The layer behind it is [FireMenuScrim]. Glass over the app's own screens; [overContent] true
 * (over a game or a web page) makes it solid.
 *
 * It sets a paneTitle: never put the click that closes the menu on this panel or on a box around it. The dimmed
 * layer that closes it is a box of its own behind the panel ([FireMenuScrim]).
 */
@Composable
fun FireMenuPanel(title: String?, pal: FirePal, modifier: Modifier = Modifier, overContent: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(FireSpec.TILE_RADIUS)
    Column(
        modifier
            .padding(FireSpec.EDGE)
            .width(FireMenuSpec.PANEL_WIDTH)
            // as high as its entries; the space it is given caps it, so a long menu grows up to the header and no more
            .wrapContentHeight(Alignment.Bottom, unbounded = false)
            // over the app's own screens a dark glass, opaque enough that the tiles behind do not show through
            .then(if (overContent || pal.mode == FireMode.Amoled) Modifier.fireSolid(pal, shape) else Modifier.background(menuGlass(pal), shape).border(1.dp, pal.line, shape))
            .semantics { if (title != null) paneTitle = title }
            .padding(horizontal = 12.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (title != null) BasicText(title, Modifier.padding(start = 16.dp, top = 4.dp, bottom = 12.dp), style = fireTitle(FireType.MENU_TITLE, pal.text))
        content()
    }
}

/**
 * The dimmed layer behind a Start menu: lighter than behind a dialog, with [opener] ("Start Menu" in the hint bar, or the
 * Menu button) left out, so it stays lit, and a ring around [key] (the Start key, or the button itself). Both are bounds
 * in this layer's own coordinates, in pixels; null while they are not known. The click that closes the menu goes on
 * [modifier]; the panel is never inside.
 */
@Composable
fun FireMenuScrim(pal: FirePal, opener: Rect?, key: Rect?, modifier: Modifier = Modifier) {
    val veil = pal.scrim.copy(alpha = pal.scrim.alpha * 0.55f)
    Canvas(modifier.fillMaxSize()) {
        if (opener == null) { drawRect(veil); return@Canvas }
        fun pill(r: Rect) = RoundRect(r, CornerRadius(minOf(r.width, r.height) / 2f))
        drawPath(Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(0f, 0f, size.width, size.height))
            addRoundRect(pill(opener))
        }, veil)
        if (key != null) drawPath(Path().apply { addRoundRect(pill(key)) }, pal.ring, style = Stroke(1.5.dp.toPx()))
    }
}

/**
 * The rows of a menu, in [FireMenuPanel] or [FirePopupMenu]. Where not all of the [count] fit, the list ends within a row, right below its words, and the
 * soft edge lies over them: so it shows that it goes on. Between two rows nothing would tell. The app keeps the row with the focus in view, see [fireAirScroll].
 */
@Composable
fun ColumnScope.FireMenuRows(count: Int, modifier: Modifier = Modifier, scroll: ScrollState = rememberScrollState(), row: @Composable (Int) -> Unit) {
    // as high as each row really is: one with a second line is higher
    val heights = remember { mutableStateMapOf<Int, Int>() }
    val gap = 2.dp
    Column(
        modifier.weight(1f, fill = false).layout { m, c ->
            val room = if (c.hasBoundedHeight) fireMenuHeight(List(count) { heights[it] ?: 0 }, gap.roundToPx(), c.maxHeight) else c.maxHeight
            val all = m.measure(c.copy(minHeight = 0, maxHeight = room))
            layout(all.width, all.height) { all.place(0, 0) }
        }.fireListFade(scroll).verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) { repeat(count) { i -> Box(Modifier.onSizeChanged { heights[i] = it.height }) { row(i) } } }
}

/** How much of the last row shows, in percent: right below its words, so they can still be read under the soft edge. */
private const val MENU_CUT = 72

/** How high the [rows] of a menu may get in [room], in pixels: all of it where they fit, else down into the last row of which [MENU_CUT] shows. */
fun fireMenuHeight(rows: List<Int>, gap: Int, room: Int): Int {
    if (rows.any { it <= 0 } || rows.sum() + gap * (rows.size - 1) <= room) return room
    var top = 0
    var end = 0
    for (h in rows) { val cut = h * MENU_CUT / 100; if (top + cut <= room) end = top + cut; top += h + gap }
    return if (end > 0) end else room
}

/** The small menu next to an item: always solid, list rows, focus on the first row (the app sets it). */
@Composable
fun FirePopupMenu(pal: FirePal, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .width(FireMenuSpec.POPUP_WIDTH)
            .fireSolid(pal, RoundedCornerShape(18.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

/** The glass of a Start menu over the app's own screens, a little lighter than the panels around it with Flare's grey ones. */
private fun menuGlass(pal: FirePal): androidx.compose.ui.graphics.Color = when {
    pal.neutral -> androidx.compose.ui.graphics.Color(if (pal.isDark) 0xF22A2A2A else 0xF5FBFAF8)
    else -> pal.tint(androidx.compose.ui.graphics.Color(if (pal.isDark) 0xF21E0F09 else 0xF5FBF4EC))
}
