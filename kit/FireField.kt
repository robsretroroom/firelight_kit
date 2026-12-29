package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Firelight kit, part 22 of 26: the text field (search, Wildfire's address and find bar) and the search screen with the
// shared keys (Hearth, Cauldron, Wildfire). Same file in all six apps, see FireSpec.kt.

/**
 * A text field as a pill: [icon] at the left, what was typed (or [hint]), the accent caret while [focused], and [trailing]
 * at the right ("3 results"). The field only draws what it is given; the app keeps its own text handling.
 * [typing]: while someone types here with the app's own keys, so the focus is on a key and not on the field. Then the caret shows
 * too, also while the field is empty, and a text longer than the field shows its end, where one types, with a soft fade at the left.
 */
@Composable
fun FireField(
    text: String,
    hint: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    icon: List<String>? = FireIcons.search,
    height: Dp = 44.dp,
    textSize: Float = 16f,
    animate: Boolean = true,
    typing: Boolean = false,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .height(height)
            .fireFocus(focused, FireFocusKind.Dense, height / 2, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.fireGlass(pal, shape))
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) FireIcon(icon, fireInk(focused, pal.onFocusAccent, pal.text, animate), size = 18.dp, stroke = 2f)
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            val empty = text.isEmpty()
            val caret = if (focused) pal.onFocusAccent else pal.accent
            if (typing && empty) Box(Modifier.padding(end = 1.dp).size(2.dp, (textSize + 6).dp).background(caret))
            if (typing && !empty) FireTextEnd(text, fireText(textSize.sp, fireInk(focused, pal.onFocus, pal.text, animate)), Modifier.weight(1f, fill = false))
            else BasicText(
                if (empty) hint else text,
                Modifier.weight(1f, fill = false),
                style = fireText(textSize.sp, if (empty) (fireInk(focused, pal.onFocusSub, pal.sub, animate)) else (fireInk(focused, pal.onFocus, pal.text, animate))),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if ((focused || typing) && !empty) Box(Modifier.padding(start = 1.dp).size(2.dp, (textSize + 6).dp).background(caret))
        }
        trailing?.invoke(this)
    }
}

/** One line of text that shows its end when it is longer than its room, with a soft fade at the left where it goes on. */
@Composable
private fun FireTextEnd(text: String, style: TextStyle, modifier: Modifier) {
    var over by remember { mutableStateOf(false) }
    BasicText(
        text,
        modifier.fireSideFade({ if (over) 1f else 0f }, { 0f }, FireSpec.LIST_FADE).clipToBounds().layout { m, c ->
            val p = m.measure(c.copy(minWidth = 0, maxWidth = Constraints.Infinity))
            val w = p.width.coerceIn(c.minWidth, c.maxWidth)
            over = p.width > w
            layout(w, p.height) { p.place(w - p.width.coerceAtLeast(w), 0) }
        },
        style = style,
        maxLines = 1,
        softWrap = false,
    )
}

/**
 * A text of several lines while it is typed: the [text] and where the caret stands. Each of these gives the next one:
 * [type] puts something in at the caret ("\n" for Enter), [delete] takes what stands before it, [move] goes one to the
 * left (-1) or to the right (1), by whole characters. A new text starts with the caret at its end.
 */
data class FireLines(val text: String, val caret: Int = text.length) {
    private val at: Int get() = caret.coerceIn(0, text.length)
    fun type(what: String) = FireLines(text.substring(0, at) + what + text.substring(at), at + what.length)
    fun delete(): FireLines = if (at == 0) this else move(-1).at.let { FireLines(text.removeRange(it, at), it) }
    fun move(by: Int): FireLines = when {
        by < 0 && at > 0 -> FireLines(text, text.offsetByCodePoints(at, -1))
        by > 0 && at < text.length -> FireLines(text, text.offsetByCodePoints(at, 1))
        else -> this
    }
}

/**
 * A field for a text of several lines (notes, a list of settings): long lines wrap, it scrolls along with the caret and
 * fades out softly where more follows. Like [FireField] it only draws what it is given: [lines] holds the text and the
 * caret, which shows unless [caret] is off. [onPlace]: a finger put the caret there. A field whose text can't have line
 * breaks (a long command) uses it too, without the Enter key.
 */
@Composable
fun FireLinesField(
    lines: FireLines,
    hint: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    textSize: Float = 16f,
    caret: Boolean = true,
    animate: Boolean = true,
    onPlace: ((Int) -> Unit)? = null,
) {
    val shape = RoundedCornerShape(FireSpec.ROW_RADIUS)
    val state = rememberScrollState()
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val density = LocalDensity.current
    val at = lines.caret.coerceIn(0, lines.text.length)
    val ink = if (focused) pal.onFocusAccent else pal.accent
    val place by rememberUpdatedState(onPlace)
    // the line with the caret stays in view, clear of the soft edges
    LaunchedEffect(lines, layout, state.maxValue, state.viewportSize) {
        val l = layout?.takeIf { it.layoutInput.text.length == lines.text.length } ?: return@LaunchedEffect
        val air = with(density) { 24.dp.toPx() }
        val r = l.getCursorRect(at)
        val top = r.top - air
        val bottom = r.bottom + air - state.viewportSize
        if (top < state.value) state.scrollTo(top.toInt().coerceAtLeast(0)) else if (bottom > state.value) state.scrollTo(bottom.toInt().coerceAtMost(state.maxValue))
    }
    Box(
        modifier
            .height(height)
            .fireFocus(focused, FireFocusKind.Dense, FireSpec.ROW_RADIUS, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.fireGlass(pal, shape))
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        BasicText(
            lines.text.ifEmpty { hint },
            Modifier
                .fillMaxSize()
                .fireListFade(state)
                .verticalScroll(state)
                .then(if (onPlace == null) Modifier else Modifier.pointerInput(Unit) { detectTapGestures { p -> layout?.let { place?.invoke(it.getOffsetForPosition(p)) } } })
                .drawWithContent {
                    drawContent()
                    val l = layout
                    if (!caret || l == null) return@drawWithContent
                    // while there is only the hint the caret stands before it
                    val r = l.getCursorRect(if (lines.text.isEmpty()) 0 else at.coerceAtMost(l.layoutInput.text.length))
                    val w = 2.dp.toPx()
                    drawRect(ink, Offset(r.left.coerceIn(0f, (size.width - w).coerceAtLeast(0f)), r.top), Size(w, r.height))
                }
                .fillMaxWidth(),
            style = fireText(textSize.sp, if (lines.text.isEmpty()) fireInk(focused, pal.onFocusSub, pal.sub, animate) else fireInk(focused, pal.onFocus, pal.text, animate)).copy(lineHeight = (textSize * 1.5f).sp),
            onTextLayout = { layout = it },
        )
    }
}

/**
 * The shared search keys: [rows] (FireKeys.PLAIN or SHIFTED), then Shift, Space, Delete and Clear. [focused] is the
 * focused key as row and column (row FireKeys rows count for the bottom row), or null. [keyModifier] is where the app
 * wires each key's focus, by row and column. [enter]: only for a field of several lines ([FireLinesField]), "Enter" in the
 * room beside the last symbols, as the last column of that row; no other key moves.
 */
@Composable
fun FireKeyGrid(
    rows: List<String>,
    pal: FirePal,
    focused: Pair<Int, Int>?,
    modifier: Modifier = Modifier,
    key: Dp = 46.dp,
    gap: Dp = 5.dp,
    shift: Boolean = false,
    animate: Boolean = true,
    enter: Boolean = false,
    keyModifier: (Int, Int) -> Modifier = { _, _ -> Modifier },
    onKey: ((String) -> Unit)? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEachIndexed { c, ch ->
                    FireKey(ch.toString(), pal, focused == (r to c), keyModifier(r, c), size = key, animate = animate, onTap = onKey?.let { { it(ch.toString()) } })
                }
                val free = 10 - row.length
                if (enter && r == rows.lastIndex && free > 0) {
                    val c = row.length
                    FireKey("Enter", pal, focused == (r to c), keyModifier(r, c), size = key, width = key * free + gap * (free - 1), animate = animate, onTap = onKey?.let { { it("Enter") } })
                }
            }
        }
        val width = key * 10 + gap * 9
        val r = rows.size
        val wide = listOf("Shift" to 1.4f, "Space" to 3f, "Delete" to 1.4f, "Clear" to 1.2f)
        val total = wide.sumOf { it.second.toDouble() }.toFloat()
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            wide.forEachIndexed { c, (label, w) ->
                FireKey(label, pal, focused == (r to c), keyModifier(r, c), size = key, width = (width - gap * 3) * (w / total), lit = label == "Shift" && shift, animate = animate, onTap = onKey?.let { { it(label) } })
            }
        }
    }
}

/**
 * The search screen of Hearth, Cauldron and Wildfire: the field in the header's place, the keys at the left and the
 * results beside them ([results], usually FireRows in a list), the bar at the bottom. [upright] puts the results under
 * the keys. With no controller on a narrow screen the app shows the phone's keyboard instead and passes [keys] false.
 */
@Composable
fun FireSearchScreen(
    app: FireApp,
    query: String,
    hint: String,
    count: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    keys: Boolean = true,
    upright: Boolean = false,
    headerRight: @Composable () -> Unit = {},
    keyGrid: @Composable () -> Unit,
    hints: List<FireHint> = listOf(FireHint("A", "Type"), FireHint("X", "Delete"), FireHint("Y", "Space"), FireHint("R1", "Results"), FireHint("B", "Back")),
    results: @Composable () -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        FireHeader(right = { headerRight() }) {
            FireMark(app, pal, 30.dp, label = null)
            FireField(query, hint, pal, focused = false, modifier = Modifier.weight(1f, fill = false).width(640.dp), height = 42.dp)
        }
        val body: @Composable (Modifier) -> Unit = { m ->
            Column(m.fireGlass(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(10.dp)) {
                BasicText(count.uppercase(), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = fireCaps(pal.sub))
                results()
            }
        }
        if (upright || !keys) {
            Column(Modifier.weight(1f).padding(horizontal = 28.dp, vertical = FireSpec.EDGE), verticalArrangement = Arrangement.spacedBy(FireSpec.GAP)) {
                if (keys) keyGrid()
                body(Modifier.weight(1f).fillMaxWidth())
            }
        } else {
            Row(Modifier.weight(1f).padding(horizontal = 28.dp, vertical = FireSpec.EDGE), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                keyGrid()
                body(Modifier.weight(1f).fillMaxSize())
            }
        }
        FireBottomBar(pal, hints)
    }
}
