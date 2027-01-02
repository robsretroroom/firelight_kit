package app.hearth.firelight

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Firelight kit: the Start menu panel and the small menu next to an item. Same file in every app,
// see FireSpec.kt. Both only draw: what is in them, when they open (long-press, Options, Start) and where focus goes
// stay each app's own. Put FireRows in them.

object FireMenuSpec {
    /** From the lower edge of the screen to that of the Start menu and of the menu on X, above a bar with hints. Above the touch bar both stand [FireSpec.EDGE] over its buttons. */
    val LOW = (FireSpec.BAR + FireSpec.HINT_KEY) / 2 + FireSpec.EDGE
    val PANEL_WIDTH = 360.dp
    val POPUP_WIDTH = 300.dp
}

/**
 * The Start menu: a panel that opens where it is opened from, at the bottom right. Held sideways it sits right above
 * "Start Menu" in the hint bar, held upright right above the Menu button, FireSpec.EDGE from it, in line with the right
 * edge of the content. It is as high as its entries; a longer menu grows upwards, at most to the header. Place it at the
 * bottom end (Alignment.BottomEnd) of the space between the header and the top of what opened it; its own padding of
 * FireSpec.EDGE is the gap. The layer behind it is [FireMenuScrim]. Solid in the colour of a window, or glass with "See-through menus" ([fireFloat]); [overContent] over a game or a web page.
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
            .fireFloat(pal, shape, overContent, animate, comes = FireCome.Menu, radius = FireSpec.TILE_RADIUS)
            .semantics { if (title != null) paneTitle = title }
            .padding(horizontal = 12.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (title != null) BasicText(title, Modifier.padding(start = 16.dp, top = 4.dp, bottom = 12.dp), style = fireTitle(FireType.MENU_TITLE, pal.text))
        content()
    }
}

/**
 * The dimmed layer behind a Start menu and behind the menu on X. The page's bar stays where it is, dimmed, with [opener] ("Start Menu" or
 * "X Options" in it, or the button that opened the menu) left out, so it stays lit, and a ring around [key] (the key, or the button itself).
 * Both are bounds in this layer's own coordinates, in pixels; null while they are not known, or where the bar doesn't show that hint. The
 * click that closes the menu goes on [modifier]; the panel is never inside.
 */
@Composable
fun FireMenuScrim(pal: FirePal, opener: Rect?, key: Rect?, modifier: Modifier = Modifier) {
    val veil = pal.scrim.copy(alpha = pal.scrim.alpha * 0.55f)
    // [part]: in FireOverlays the layer comes and goes with the menu. What stays lit, and its ring, are so from the first picture on
    val draw: DrawScope.(Float) -> Unit = draw@{ part ->
        val dark = veil.copy(alpha = veil.alpha * part)
        if (opener == null) { drawRect(dark); return@draw }
        fun pill(r: Rect) = RoundRect(r, CornerRadius(minOf(r.width, r.height) / 2f))
        drawPath(Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(0f, 0f, size.width, size.height))
            addRoundRect(pill(opener))
        }, dark)
    }
    val ring: DrawScope.() -> Unit = { if (opener != null && key != null) drawPath(Path().apply { addRoundRect(RoundRect(key, CornerRadius(minOf(key.width, key.height) / 2f))) }, pal.ring, style = Stroke(1.5.dp.toPx())) }
    if (LocalFireMove.current == null) Canvas(modifier.fillMaxSize()) { draw(1f); ring() }
    else Canvas(modifier.fillMaxSize().dims(key ?: opener, draw)) { ring() }
}

/**
 * The rows of a menu, in [FireMenuPanel] or [FirePopupMenu]. Where not all of the [count] fit, the list ends within a row, right below its words, and the
 * soft edge lies over them: so it shows that it goes on. Between two rows nothing would tell. The app keeps the row with the focus in view, see [fireAirScroll].
 *
 * The menu stands in its place from the first picture on, whatever the rows are made of: they are measured first, and then the list gets its height in the same go.
 */
@Composable
@Suppress("DEPRECATION")
fun ColumnScope.FireMenuRows(count: Int, modifier: Modifier = Modifier, scroll: ScrollState = rememberScrollState(), row: @Composable (Int) -> Unit) {
    // as high as each row really is: one with a second line is higher
    val now = remember { RowHeights() }
    val gap = 2.dp
    // the one layout that may measure the same content twice; a row may be anything, also one that can't say beforehand how high it will be
    androidx.compose.ui.layout.MultiMeasureLayout(
        modifier.weight(1f, fill = false),
        { Column(Modifier.fireListFade(scroll).verticalScroll(scroll)) { Layout({ repeat(count) { i -> Box { row(i) } } }, measurePolicy = remember(now) { MenuRows(now, gap) }) } },
    ) { parts, c ->
        now.seen
        fun high(rows: List<Int>) = if (c.hasBoundedHeight) fireMenuHeight(rows, gap.roundToPx(), c.maxHeight) else c.maxHeight
        fun measure(room: Int) = parts.map { it.measure(c.copy(minHeight = 0, maxHeight = room)) }
        // what the rows were the last time is right nearly always; else once more
        val guess = if (now.rows.size == count) high(now.rows) else c.maxHeight
        var all = measure(guess)
        val right = high(now.rows)
        if (right != guess) all = measure(right)
        now.told = now.rows
        layout(all.maxOfOrNull { it.width } ?: 0, all.maxOfOrNull { it.height } ?: 0) { all.forEach { it.place(0, 0) } }
    }
}

/** How high the rows were when they were measured last. [seen] changes with them, so the list around them, which was [told] the heights before, is measured again when one of them grows while the menu is open. */
private class RowHeights { var rows: List<Int> = emptyList(); var told: List<Int> = emptyList(); var seen by mutableIntStateOf(0) }

/** The rows below each other with [gap] between them, as a column. It notes each row's height in [now]. */
private class MenuRows(private val now: RowHeights, private val gap: Dp) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val rows = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)) }
        now.rows = rows.map { it.height }
        val g = gap.roundToPx()
        return layout(maxOf(constraints.minWidth, rows.maxOfOrNull { it.width } ?: 0), rows.sumOf { it.height } + g * (rows.size - 1).coerceAtLeast(0)) {
            if (now.told != now.rows) { now.told = now.rows; Snapshot.withoutReadObservation { now.seen++ } }
            var y = 0
            rows.forEach { it.placeRelative(0, y); y += it.height + g }
        }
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
 * The small menu next to an item (X): its name, then list rows, focus on the first row (the app sets it). [firePopupPlace] says where it stands. The same solid
 * surface as [FireMenuPanel].
 */
@Composable
fun FirePopupMenu(pal: FirePal, modifier: Modifier = Modifier, overContent: Boolean = false, animate: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .width(FireMenuSpec.POPUP_WIDTH)
            .fireFloat(pal, RoundedCornerShape(18.dp), overContent, animate, comes = FireCome.Menu, radius = 18.dp)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

/**
 * Where [FirePopupMenu] stands, its left upper corner. Its lower edge is always on the same line as the Start menu's ([FireMenuSpec.LOW]), and a longer menu grows upwards from there. From side to
 * side it is beside its [item], at the right where there is room, else at the left; without an item, or where neither side has room, in the middle. [menu] is its size; [room] the space it may use:
 * its bottom is the Start menu's lower edge, its top the header's lower edge (or the strip's, for a menu too high for that), its sides [FireSpec.EDGE] from the edges. All in the same unit and place.
 */
fun firePopupPlace(item: Rect?, menu: Size, room: Rect, gap: Float): Offset {
    val x = when {
        item != null && item.right + gap + menu.width <= room.right -> item.right + gap
        item != null && item.left - gap - menu.width >= room.left -> item.left - gap - menu.width
        else -> room.left + (room.width - menu.width) / 2f
    }
    return Offset(x, (room.bottom - menu.height).coerceAtLeast(room.top))
}
