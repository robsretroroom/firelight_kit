package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Firelight kit: the text field (search, Wildfire's address and find bar) and the search screen with the
// shared keys (Hearth, Cauldron, Skewer, Woodpile). Same file in every app, see FireSpec.kt.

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

/**
 * The field for Android's own keyboard, as [FireField] and [FireLinesField] look: a pill for one line ([lines] false), a box of [height] for several. The app
 * gives it the focus with a FocusRequester on [modifier]. With the keyboard open it is the field one writes in, so it stays glass with the accent's caret, never cream.
 */
@Composable
fun FireTypeField(
    text: String,
    hint: String,
    pal: FirePal,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: List<String>? = FireIcons.search,
    lines: Boolean = false,
    height: Dp = if (lines) 200.dp else 42.dp,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
) {
    val shape = RoundedCornerShape(if (lines) FireSpec.ROW_RADIUS else FireSpec.PILL_RADIUS)
    val style = fireText(FireType.ROW, pal.text).let { if (lines) it.copy(lineHeight = 24.sp) else it }
    BasicTextField(
        text, onChange,
        modifier.height(height).fireGlass(pal, shape).padding(horizontal = 18.dp, vertical = if (lines) 12.dp else 0.dp),
        singleLine = !lines, textStyle = style, cursorBrush = SolidColor(pal.accent), keyboardOptions = keyboard, keyboardActions = actions,
        decorationBox = { inner ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = if (lines) Alignment.Top else Alignment.CenterVertically) {
                if (icon != null && !lines) FireIcon(icon, pal.text, size = 18.dp, stroke = 2f)
                Box(Modifier.weight(1f)) {
                    if (text.isEmpty()) BasicText(hint, style = style.copy(color = pal.sub), maxLines = if (lines) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis)
                    inner()
                }
            }
        },
    )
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
 * room beside the last symbols, as the last column of that row; no other key moves. [keyHeight]: lower keys, only where [fireSearchLow] says so.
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
    keyHeight: Dp = key,
    keyModifier: (Int, Int) -> Modifier = { _, _ -> Modifier },
    onKey: ((String) -> Unit)? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEachIndexed { c, ch ->
                    FireKey(ch.toString(), pal, focused == (r to c), keyModifier(r, c), size = keyHeight, width = key, animate = animate, onTap = onKey?.let { { it(ch.toString()) } })
                }
                val free = 10 - row.length
                if (enter && r == rows.lastIndex && free > 0) {
                    val c = row.length
                    FireKey("Enter", pal, focused == (r to c), keyModifier(r, c), size = keyHeight, width = key * free + gap * (free - 1), animate = animate, onTap = onKey?.let { { it("Enter") } })
                }
            }
        }
        val width = key * 10 + gap * 9
        val r = rows.size
        val wide = listOf("Shift" to 1.4f, "Space" to 3f, "Delete" to 1.4f, "Clear" to 1.2f)
        val total = wide.sumOf { it.second.toDouble() }.toFloat()
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            wide.forEachIndexed { c, (label, w) ->
                FireKey(label, pal, focused == (r to c), keyModifier(r, c), size = keyHeight, width = (width - gap * 3) * (w / total), lit = label == "Shift" && shift, animate = animate, onTap = onKey?.let { { it(label) } })
            }
        }
    }
}

/**
 * The hints of every search with the app's own keys. On the keys: L1 Shift, A Type, B Back, and once something is [typed] X Delete,
 * Y Space and Select Clear, with results ([found]) also R1 Results. [onResult]: L1 Keys, A [open] ("Play" or "Open", as in the
 * library), X Options where there are [options], B Back. [tap] gets the key of a hint a finger taps.
 */
fun fireSearchHints(typed: Boolean, found: Boolean, onResult: Boolean, open: String = "Open", options: Boolean = true, tap: ((String) -> Unit)? = null): List<FireHint> {
    fun h(key: String, word: String) = FireHint(key, word, onClick = tap?.let { { it(key) } })
    return if (onResult) listOfNotNull(h("L1", "Keys"), h("A", open), if (options) h("X", "Options") else null, h("B", "Back"))
    else listOfNotNull(
        h("L1", "Shift"), if (found) h("R1", "Results") else null, h("A", "Type"),
        if (typed) h("X", "Delete") else null, if (typed) h("Y", "Space") else null, h("B", "Back"), if (typed) h("Select", "Clear") else null,
    )
}

/** What a search found, in its order: the names that begin with what was [typed] first, then the others, each from A to Z. */
fun <T> fireSearchOrder(found: List<T>, typed: String, name: (T) -> String): List<T> {
    val t = typed.trim()
    return found.sortedWith(compareBy({ !name(it).startsWith(t, ignoreCase = true) }, { name(it).lowercase() }))
}

/** What stands in the box of the results while there are none: nothing typed yet, or nothing found. [button] stands under the sentence. */
data class FireSearchEmpty(val title: String, val text: String, val button: FireSearchButton? = null)

/** The button of an empty search ("Search everywhere"). Where [label] doesn't fit in one line, [short] stands there ("Everywhere"). [focused] and [modifier] are the app's focus. */
class FireSearchButton(val label: String, val short: String, val focused: Boolean, val modifier: Modifier = Modifier, val onTap: (() -> Unit)? = null)

/** From this width the results stand beside the keys: the keys take 327, and a box narrower than this leaves breaks every name. */
val FIRE_SEARCH_BESIDE = 600.dp

/** Whether the results of a search stand below the keys: held upright, and on a square screen. For `upright` of [FireSearchScreen], and for the way the focus goes from the keys to the results. */
fun fireSearchBelow(width: Dp, height: Dp): Boolean = height > width || width < FIRE_SEARCH_BESIDE

/** Whether the keys have to make room for the results below them: a square screen, or a very short one. A phone held upright has room for all. */
fun fireSearchLow(width: Dp, height: Dp): Boolean = fireSearchBelow(width, height) && height < FIRE_SEARCH_BESIDE

/** The keys of a search on this screen, for [FireKeyGrid] and for the app's own way of the focus: they are one row fewer on a low one. */
fun fireSearchRows(width: Dp, height: Dp, shift: Boolean): List<String> =
    if (fireSearchLow(width, height)) (if (shift) FireKeys.SHIFTED_LOW else FireKeys.PLAIN_LOW) else if (shift) FireKeys.SHIFTED else FireKeys.PLAIN

/** How high a key of the search is: as wide as it is, [fireSearchKey], and on a low screen lower, so that three results stand below the keys in full. */
fun fireSearchKeyHeight(width: Dp, height: Dp): Dp =
    if (fireSearchLow(width, height)) ((height - 336.dp) / 5 - FireKeys.GAP_SMALL).coerceIn(24.dp, FireKeys.KEY_SMALL) else fireSearchKey(width)

/** The small screens below 800 wide have the smaller keys. */
fun fireSearchKey(width: Dp): Dp = if (width < 800.dp) FireKeys.KEY_SMALL else FireKeys.KEY

/**
 * The search screen of Hearth, Cauldron, Skewer and Woodpile, the same in all four: the round back arrow and the field in the
 * header's place, clock and battery at its right ([headerRight]), the keys at the left and the box with the results beside them
 * ([results], usually FireRows in a list, under [count]), the bar with [fireSearchHints] at the bottom. [upright] puts the results
 * under the keys: see [fireSearchBelow]; [low], [fireSearchLow], closes the space round them so that three results fit. The focus starts on Q. [empty] stands in the box instead of the results: the app's logo, a title, a sentence.
 *
 * With Android's keyboard [keys] is false and [field] draws the app's real text field, in the same place.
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
    low: Boolean = false,
    headerRight: @Composable () -> Unit = {},
    keyGrid: @Composable () -> Unit,
    hints: List<FireHint> = fireSearchHints(query.isNotEmpty(), found = query.isNotEmpty(), onResult = false),
    /** The round arrow; it is a focus stop like the header's other buttons, see [FireScreenTitle]. */
    onBack: (() -> Unit)? = null,
    backFocused: Boolean = false,
    backModifier: Modifier = Modifier,
    /** While the focus is on a key: the field shows its caret. */
    typing: Boolean = true,
    /** A finger on the field, for Android's keyboard on a screen held upright. */
    fieldModifier: Modifier = Modifier,
    field: (@Composable (Modifier) -> Unit)? = null,
    empty: FireSearchEmpty? = null,
    /** 28; 16 on compact screens. */
    side: Dp = 28.dp,
    animate: Boolean = true,
    /** Draws the bar the app's own way; null draws the kit's with [hints]. */
    bar: (@Composable () -> Unit)? = null,
    results: @Composable () -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        FireHeader(side = side, right = { headerRight() }) {
            FireIconButton(FireIcons.back, "Back", pal, focused = backFocused, backModifier, animate = animate, onTap = onBack)
            if (field != null) field(Modifier.weight(1f).height(42.dp))
            else FireField(query, hint, pal, focused = false, modifier = Modifier.weight(1f).then(fieldModifier), height = 42.dp, animate = animate, typing = keys && typing)
        }
        val body: @Composable (Modifier) -> Unit = { m ->
            Column(m.fireGlass(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(if (low) 6.dp else 10.dp)) {
                if (empty != null) FireSearchNone(app, empty, pal, animate)
                else {
                    BasicText(count.uppercase(), Modifier.padding(horizontal = 16.dp, vertical = if (low) 3.dp else 8.dp), style = fireCaps(pal.sub), maxLines = 1)
                    results()
                }
            }
        }
        if (upright || !keys) {
            Column(Modifier.weight(1f).padding(horizontal = side, vertical = if (low) 8.dp else FireSpec.EDGE), verticalArrangement = Arrangement.spacedBy(if (low) 10.dp else FireSpec.GAP)) {
                if (keys) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) { keyGrid() }
                body(Modifier.weight(1f).fillMaxWidth())
            }
        } else {
            Row(Modifier.weight(1f).padding(horizontal = side, vertical = FireSpec.EDGE), horizontalArrangement = Arrangement.spacedBy(FireSpec.GAP)) {
                keyGrid()
                body(Modifier.weight(1f).fillMaxSize())
            }
        }
        if (bar != null) bar() else FireBottomBar(pal, hints, side = side)
    }
}

/** The app's logo, a title and a sentence in the middle of the box, and a button where the app has one. On a low screen the logo gives way; in a very low box the button stands beside the words. It is always whole. */
@Composable
private fun FireSearchNone(app: FireApp, empty: FireSearchEmpty, pal: FirePal, animate: Boolean) {
    val button = empty.button
    if (button != null) return BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        val large = LocalDensity.current.fontScale.coerceAtLeast(1f)
        // the long words of the button where they fit in one line: 22 at both sides of them, and 4 round it for the ring of the focus
        val need = with(LocalDensity.current) { androidx.compose.ui.text.rememberTextMeasurer().measure(button.label, fireText(FireType.BUTTON, pal.text, FontWeight.SemiBold), maxLines = 1).size.width.toDp() } + 53.dp
        val draw = @Composable { room: Dp -> FireButton(if (need <= room) button.label else button.short, pal, button.focused, Modifier.padding(4.dp).then(button.modifier), animate = animate, onTap = button.onTap) }
        // a low box, as on a square screen: the words at the left, the button at the right
        if (maxHeight < 150.dp * large) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicText(empty.title, style = fireTitle(FireType.CARD_TITLE, pal.text), maxLines = 1, overflow = TextOverflow.Ellipsis)
                BasicText(empty.text, style = fireText(FireType.BODY, pal.sub), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            draw(this@BoxWithConstraints.maxWidth - 14.dp - 180.dp * large)
        }
        else {
            val scroll = rememberScrollState()
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f, fill = false).fireListFade(scroll).verticalScroll(scroll), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (this@BoxWithConstraints.maxHeight >= 250.dp * large) Box(Modifier.padding(bottom = 6.dp).alpha(0.45f)) { FireMark(app, pal, 56.dp, label = null) }
                    BasicText(empty.title, style = fireTitle(FireType.CARD_TITLE, pal.text).copy(textAlign = TextAlign.Center))
                    BasicText(empty.text, style = fireText(FireType.BODY, pal.sub).copy(textAlign = TextAlign.Center))
                }
                draw(this@BoxWithConstraints.maxWidth)
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (this@BoxWithConstraints.maxHeight >= 190.dp) Box(Modifier.padding(bottom = 6.dp).alpha(0.45f)) { FireMark(app, pal, 56.dp, label = null) }
            BasicText(empty.title, style = fireTitle(FireType.CARD_TITLE, pal.text).copy(textAlign = TextAlign.Center), maxLines = 2, overflow = TextOverflow.Ellipsis)
            BasicText(empty.text, style = fireText(FireType.BODY, pal.sub).copy(textAlign = TextAlign.Center), maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}
