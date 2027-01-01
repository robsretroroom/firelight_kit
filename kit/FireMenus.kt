package app.hearth.firelight

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Canvas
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
 * FireSpec.EDGE is the gap. The layer behind it is [FireMenuScrim]. Blurred glass over the app's own screens (see FireStill.kt), solid on AMOLED;
 * [overContent] true (over a game or a web page) makes it solid too.
 *
 * It sets a paneTitle: never put the click that closes the menu on this panel or on a box around it. The dimmed
 * layer that closes it is a box of its own behind the panel ([FireMenuScrim]).
 */
@Composable
fun FireMenuPanel(title: String?, pal: FirePal, modifier: Modifier = Modifier, overContent: Boolean = false, animate: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(FireSpec.TILE_RADIUS)
    Column(
        modifier
            .padding(FireSpec.EDGE)
            .width(FireMenuSpec.PANEL_WIDTH)
            // as high as its entries; the space it is given caps it, so a long menu grows up to the header and no more
            .wrapContentHeight(Alignment.Bottom, unbounded = false)
            .fireMenuSurface(pal, shape, overContent, animate)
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
    val first = remember { FirstHeights() }
    val gap = 2.dp
    Column(
        modifier.weight(1f, fill = false).layout { m, c ->
            val room = if (c.hasBoundedHeight) {
                // before the first picture no row is measured yet: they tell how high they will be, so the menu stands in its place from the start
                val known = List(count) { heights[it] ?: 0 }
                val rows = if (known.none { it <= 0 } || !c.hasBoundedWidth) known else {
                    first.rows = emptyList()
                    // a row of the app's own may not be able to tell: then the menu settles one picture later
                    runCatching { m.maxIntrinsicHeight(c.maxWidth) }
                    if (first.rows.size == count) first.rows else known
                }
                fireMenuHeight(rows, gap.roundToPx(), c.maxHeight)
            } else c.maxHeight
            val all = m.measure(c.copy(minHeight = 0, maxHeight = room))
            layout(all.width, all.height) { all.place(0, 0) }
        }.fireListFade(scroll).verticalScroll(scroll),
    ) { Layout({ repeat(count) { i -> Box(Modifier.onSizeChanged { heights[i] = it.height }) { row(i) } } }, measurePolicy = remember(first) { MenuRows(first, gap) }) }
}

/** What the rows said of their heights before they were measured. */
private class FirstHeights { var rows: List<Int> = emptyList() }

/** The rows below each other with [gap] between them, as a column. Asked for its height it notes each row's in [first]. */
private class MenuRows(private val first: FirstHeights, private val gap: Dp) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val rows = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)) }
        val g = gap.roundToPx()
        return layout(maxOf(constraints.minWidth, rows.maxOfOrNull { it.width } ?: 0), rows.sumOf { it.height } + g * (rows.size - 1).coerceAtLeast(0)) {
            var y = 0
            rows.forEach { it.placeRelative(0, y); y += it.height + g }
        }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int {
        val rows = measurables.map { it.maxIntrinsicHeight(width) }
        first.rows = rows
        return rows.sum() + gap.roundToPx() * (rows.size - 1).coerceAtLeast(0)
    }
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

/**
 * The small menu next to an item (X): its name, then list rows, focus on the first row (the app sets it). [firePopupPlace] says where it stands. The same blurred
 * glass as [FireMenuPanel], solid on AMOLED and with [overContent] (over a game or a web page).
 */
@Composable
fun FirePopupMenu(pal: FirePal, modifier: Modifier = Modifier, overContent: Boolean = false, animate: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .width(FireMenuSpec.POPUP_WIDTH)
            .fireMenuSurface(pal, RoundedCornerShape(18.dp), overContent, animate)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

/**
 * Where [FirePopupMenu] stands, its left upper corner: beside its [item], at the right where there is room, else at the left, its top in line with the item's. Without
 * an item, or where neither side has room, in the middle. [menu] is its size; [room] the space it may use (between the header and the bar, [FireSpec.EDGE] from
 * the edges). All in the same unit and place.
 */
fun firePopupPlace(item: Rect?, menu: Size, room: Rect, gap: Float): Offset {
    val middle = Offset(room.left + (room.width - menu.width) / 2f, room.top + ((room.height - menu.height) / 2f).coerceAtLeast(0f))
    if (item == null) return middle
    val x = when {
        item.right + gap + menu.width <= room.right -> item.right + gap
        item.left - gap - menu.width >= room.left -> item.left - gap - menu.width
        else -> return middle
    }
    return Offset(x, item.top.coerceIn(room.top, (room.bottom - menu.height).coerceAtLeast(room.top)))
}
