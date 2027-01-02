package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Firelight kit: the hint bar at the bottom of every screen and the button badges. Same file in every
// app, see FireSpec.kt.

/**
 * A button badge: "A", "Start", "L1". [dim] is the quiet badge beside tabs (L1 and R1 at the ends of a tab row).
 * Tapping it, where the app passes [onTap], sends the same as the button.
 */
@Composable
fun FireHintKey(
    key: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    dim: Boolean = false,
    onTap: (() -> Unit)? = null,
    /** [FireSpec.HINT_KEY] in hint bars; [FireSpec.HINT_KEY_COMPACT] inside Ember's keyboard. */
    size: Dp = FireSpec.HINT_KEY,
) {
    val bg = if (dim) pal.text.copy(alpha = 0.16f) else pal.hintKey
    val fg = if (dim) pal.text else pal.onHintKey
    val compact = size < FireSpec.HINT_KEY
    Box(
        modifier
            .heightIn(min = size)
            .widthIn(min = size)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .fireTap(key, onTap)
            .padding(horizontal = if (compact) 8.dp else 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(key, style = fireText(if (compact || key.length > 2) FireType.CAPS else FireType.HINT, fg, FontWeight.Bold), maxLines = 1)
    }
}

/** As wide as a [FireHintKey] of a hint bar, and draws nothing: where the first of two keys ends. */
@Composable
internal fun FireHintKeyRoom(key: String) = Box(Modifier.widthIn(min = FireSpec.HINT_KEY).padding(horizontal = 10.dp).clearAndSetSemantics { }) {
    BasicText(key, style = fireText(if (key.length > 2) FireType.CAPS else FireType.HINT, Color.Transparent, FontWeight.Bold), maxLines = 1)
}

/** One hint: its badge (or two, for "L1/R1", each with its own tap) and its word. TalkBack reads "A, Open". */
@Composable
fun FireHintItem(hint: FireHint, pal: FirePal, modifier: Modifier = Modifier, keySize: Dp = FireSpec.HINT_KEY, gap: Dp = 8.dp) {
    Row(
        modifier.clearAndSetSemantics { contentDescription = hint.key.replace("/", " or ") + ", " + hint.label },
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(FireSpec.HINT_KEY_GAP)) {
            hint.key.split("/").forEachIndexed { i, k -> FireHintKey(k, pal, onTap = if (i == 0 && hint.onFirst != null && '/' in hint.key) hint.onFirst else hint.onClick, size = keySize) }
        }
        if (hint.label.isNotEmpty()) BasicText(hint.label, style = fireText(FireType.HINT, pal.tint(if (pal.isDark) Color(0xFFFFE7CF) else Color(0xFF4A3426))), maxLines = 1)
    }
}

/** The hints of a bar, measured, dropped by priority when they do not fit. */
@Composable
fun FireHints(hints: List<FireHint>, pal: FirePal, modifier: Modifier = Modifier, keySize: Dp = FireSpec.HINT_KEY) {
    FireHintRow(hints, modifier) { FireHintItem(it, pal, keySize = keySize) }
}

/**
 * Whether bottom bars draw their band. True unless an app sets it: Hearth (everywhere) and Cauldron (outside a running
 * game) provide false at their root, so the buttons and hints stand on the background. Over a game, a web page or
 * another app the band stays, because the hints have to be readable there. Wildfire has no band over a page either: its frame ends the page above the bar.
 */
val LocalFireBand = staticCompositionLocalOf { true }

/**
 * The soft end of a scrolling list above a bar without a band, in place of a hard cut: the lowest FireSpec.EDGE fades
 * out. Leave FireSpec.EDGE of space after the last item, so an item at rest is never dimmed. Panels with their own edge
 * do not need it.
 */
fun Modifier.fireBarFade(): Modifier = this.drawWithContent {
    val h = FireSpec.EDGE.toPx()
    val canvas = drawContext.canvas
    // a layer of its own for the list, so the fade only takes away from the list and never from the background behind it
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint())
    drawContent()
    drawRect(
        Brush.verticalGradient(0f to Color.Black, 1f to Color.Transparent, startY = size.height - h, endY = size.height),
        topLeft = Offset(0f, size.height - h),
        size = Size(size.width, h),
        blendMode = BlendMode.DstIn,
    )
    canvas.restore()
}

/**
 * For a list that scrolls up and down inside a panel: [fireSideFade] turned on its side. [above] and [below] say how many
 * pixels of the list lie beyond the top and the bottom edge; an edge fades out over [reach] as soon as there is more
 * there, fully once there is at least [reach] more.
 */
fun Modifier.fireEdgeFade(above: () -> Int, below: () -> Int, reach: Dp = FireSpec.LIST_FADE): Modifier = this.drawWithContent {
    val h = reach.toPx()
    val a = (above() / h).coerceIn(0f, 1f)
    val b = (below() / h).coerceIn(0f, 1f)
    if (a <= 0f && b <= 0f) { drawContent(); return@drawWithContent }
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint())
    drawContent()
    if (a > 0f) drawRect(
        Brush.verticalGradient(0f to Color.Black.copy(alpha = 1f - a), 1f to Color.Black, startY = 0f, endY = h),
        size = Size(size.width, h), blendMode = BlendMode.DstIn,
    )
    if (b > 0f) drawRect(
        Brush.verticalGradient(0f to Color.Black, 1f to Color.Black.copy(alpha = 1f - b), startY = size.height - h, endY = size.height),
        topLeft = Offset(0f, size.height - h), size = Size(size.width, h), blendMode = BlendMode.DstIn,
    )
    canvas.restore()
}

/**
 * For a row that scrolls sideways inside a fixed width, such as a tab bar: its content fades out over [reach] at each end
 * that continues. [start] and [end] run from 0 (nothing more there) to 1. Put it after the row's own background and
 * outline, so only the content fades.
 */
fun Modifier.fireSideFade(start: () -> Float, end: () -> Float, reach: Dp = 34.dp): Modifier = this.drawWithContent {
    val a = start()
    val b = end()
    if (a <= 0f && b <= 0f) { drawContent(); return@drawWithContent }
    val w = reach.toPx()
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), Paint())
    drawContent()
    if (a > 0f) drawRect(
        Brush.horizontalGradient(0f to Color.Black.copy(alpha = 1f - a), 1f to Color.Black, startX = 0f, endX = w),
        size = Size(w, size.height), blendMode = BlendMode.DstIn,
    )
    if (b > 0f) drawRect(
        Brush.horizontalGradient(0f to Color.Black, 1f to Color.Black.copy(alpha = 1f - b), startX = size.width - w, endX = size.width),
        topLeft = Offset(size.width - w, 0f), size = Size(w, size.height), blendMode = BlendMode.DstIn,
    )
    canvas.restore()
}

/**
 * The app's own button at the left of the bar on its main screen: Hearth "Apps", Cauldron "Random", Skewer "Builds", Wildfire its
 * downloads, Woodpile "Trash". 42 high, the [icon] and the word. While something runs, [work] puts the breathing ember in the icon's
 * place and [progress] (0 to 1) the percent behind the word: "Builds 62%". [short] leaves the word out: only the icon, or the ember
 * with its percent (Wildfire). Where the bar has no room for the word it goes by itself, and last the percent, so there is always
 * at least the icon or the ember. It only draws; the focus is the app's.
 */
@Composable
fun FireBarButton(
    label: String,
    icon: List<String>,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    short: Boolean = false,
    work: FireWork? = null,
    progress: Float? = null,
    animate: Boolean = true,
    onTap: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    val fg = fireInk(focused, pal.onFocus, pal.text, animate)
    val percent = if (work == null) "" else fireDownloadPercent(progress)
    // from the longest to nothing: the first that fits is drawn
    val words = (if (short) listOf(percent) else listOf(listOf(label, percent).filter { it.isNotEmpty() }.joinToString(" "), percent)).filter { it.isNotEmpty() }.distinct()
    Layout(
        contents = listOf<@Composable () -> Unit>(
            { if (work != null) FireWorkEmber(work, pal, animate = animate) else FireIcon(icon, fg, size = 18.dp) },
            { words.forEach { BasicText(it, style = fireText(FireType.BUTTON, fg, FontWeight.SemiBold), maxLines = 1, softWrap = false) } },
        ),
        modifier = modifier
            .fireFocus(focused, FireFocusKind.Dense, 21.dp, pal, animate)
            .height(42.dp)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.fireGlass(pal, shape))
            .fireTap(label, onTap)
            .clearAndSetSemantics { contentDescription = listOf(label, percent).filter { it.isNotEmpty() }.joinToString(", ") },
    ) { (sign, texts), c ->
        val loose = Constraints(maxHeight = c.maxHeight)
        val icons = sign.map { it.measure(loose) }
        val i = icons.maxOfOrNull { it.width } ?: 0
        val gap = (if (work == null) 8.dp else 12.dp).roundToPx()
        val pad = 18.dp.roundToPx()
        val text = texts.firstOrNull { !c.hasBoundedWidth || pad * 2 + i + gap + it.maxIntrinsicWidth(c.maxHeight) <= c.maxWidth }?.measure(loose)
        val width = maxOf(42.dp.roundToPx(), c.minWidth, if (text == null) 0 else pad * 2 + i + gap + text.width)
        layout(width, c.maxHeight) {
            var x = if (text == null) (width - i) / 2 else (width - i - gap - text.width) / 2
            icons.forEach { it.place(x, (c.maxHeight - it.height) / 2) }
            x += i + gap
            text?.place(x, (c.maxHeight - text.height) / 2)
        }
    }
}

/** One button of [FireTouchBar]. [work] and [progress] as in [FireBarButton]. */
data class FireTouchItem(val label: String, val icon: List<String>, val work: FireWork? = null, val progress: Float? = null, val onTap: (() -> Unit)? = null)

/**
 * The bar of a library on a phone without a controller: the app's own button, Search and Menu, equally wide, the icon over the word
 * (Hearth "Apps", Cauldron "Random", Skewer "Builds"). [FireTouchSpec.HEIGHT] high with the room around it. [focused] is the button
 * with the focus; [itemModifier] takes the app's focus and the places of its tour and its Start menu.
 */
@Composable
fun FireTouchBar(items: List<FireTouchItem>, pal: FirePal, modifier: Modifier = Modifier, focused: Int? = null, animate: Boolean = true, itemModifier: (Int) -> Modifier = { Modifier }) {
    Row(
        modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEachIndexed { i, b ->
            val on = focused == i
            val shape = RoundedCornerShape(50)
            val percent = if (b.work == null) "" else fireDownloadPercent(b.progress)
            Column(
                itemModifier(i)
                    .weight(1f)
                    .fireFocus(on, FireFocusKind.Dense, FireTouchSpec.BUTTON / 2, pal, animate)
                    .height(FireTouchSpec.BUTTON)
                    .clip(shape)
                    .fireFocusFill(on, pal, shape, animate, Modifier.fireGlass(pal, shape))
                    .fireTap(b.label, b.onTap)
                    .clearAndSetSemantics { contentDescription = listOf(b.label, percent).filter { it.isNotEmpty() }.joinToString(", ") },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
            ) {
                // the ember stands in a box as high as the icon, so the words of all three keep one line
                Box(Modifier.height(20.dp), contentAlignment = Alignment.Center) {
                    if (b.work != null) FireWorkEmber(b.work, pal, animate = animate) else FireIcon(b.icon, fireInk(on, pal.onFocus, pal.text, animate), size = 20.dp)
                }
                BasicText(listOf(b.label, percent).filter { it.isNotEmpty() }.joinToString(" "), style = fireText(FireType.CAPS, fireInk(on, pal.onFocusSub, pal.sub, animate)), maxLines = 1)
            }
        }
    }
}

object FireTouchSpec {
    val BUTTON = 56.dp
    /** The buttons with the room above (10) and below (16) them. */
    val HEIGHT = 82.dp
}

/**
 * The bar at the bottom of every screen, FireSpec.BAR high: [left] for the app's own button ([FireBarButton]), then the hints on the
 * right (each drawn by [item]), in the order of [fireInOrder]. Short of room the hints close their gaps and then give way, see
 * [FireHintRow]. [left] never takes the room of those that always stay (A and Start); a [FireBarButton] then leaves its word out. With
 * [band] the bar sits on a warm band with a thin warm line and a soft glow
 * above it; without, straight on the background (see [LocalFireBand] and [fireBarFade]).
 */
@Composable
fun FireBottomBar(
    pal: FirePal,
    hints: List<FireHint>,
    modifier: Modifier = Modifier,
    /** The same as the header's: 28 from the sides, 16 on compact screens. */
    side: androidx.compose.ui.unit.Dp = 28.dp,
    band: Boolean = LocalFireBand.current,
    /**
     * How one hint is drawn: [FireHintItem] unless the app draws its own, the way Hearth does with [FireHintRow], for
     * example to give each hint its tour target or make its word tappable. The bar still places and drops the hints.
     */
    item: @Composable (FireHint) -> Unit = { FireHintItem(it, pal) },
    /**
     * Work that goes on: its sign stands after [left], or in its place. Null held upright, where the strip has it ([FireCameraStrip]), and while a window's hints stand in the bar: there it leaves
     * together with the app's own button. Only for the bar of a page, never for a window's.
     */
    work: FireWorkNow? = null,
    /** True on every page where [work] can come, whether it runs or not: the hints then always stand as close together as with the sign, so nothing in the bar moves when it comes. */
    workRoom: Boolean = false,
    left: @Composable RowScope.() -> Unit = {},
) {
    SubcomposeLayout(
        modifier
            .fillMaxWidth()
            .height(FireSpec.BAR)
            .fireBarBand(pal, band)
            .padding(horizontal = side),
    ) { c ->
        val loose = Constraints(maxWidth = c.maxWidth, maxHeight = c.maxHeight)
        val narrow = c.maxWidth + (side * 2).roundToPx() < FireSpec.NARROW.roundToPx()
        val between = (if (narrow && (workRoom || work != null)) FireSpec.HINT_GAP_LEAST else 20.dp).roundToPx()
        // only measured, never placed: how much room each hint needs, and some of them together at least
        val wide = hints.mapIndexed { i, h -> (subcompose("wide$i") { Box(Modifier.clearAndSetSemantics { }) { FireHintItem(h.copy(onFirst = null, onClick = null, onHold = null), pal) } }.maxOfOrNull { it.measure(Constraints(maxHeight = c.maxHeight)).width } ?: 0) }
        fun least(list: List<Int>) = if (list.isEmpty()) 0 else between + list.sumOf { wide[it] } + FireSpec.HINT_GAP_LEAST.roundToPx() * (list.size - 1)
        // those that always stay
        val stay = least(hints.indices.filter { hints[it].priority <= 0 })
        val own = subcompose("left") { Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = left) }
            .map { it.measure(loose.copy(maxWidth = (c.maxWidth - stay - if (work == null) 0 else (FIRE_WORK_GAP + 16.dp).roundToPx()).coerceAtLeast(0))) }
        val button = own.maxOfOrNull { it.width } ?: 0
        // 4 of room stand at each side of the sign, for a finger
        val at = if (button > 0) button + FIRE_WORK_GAP.roundToPx() - 4.dp.roundToPx() else -4.dp.roundToPx()
        val letters = if (narrow) FireType.SMALL else FireType.BODY
        val sign = if (work == null) emptyList() else subcompose("work") { FireWorkSign(work, letters = letters) }.map { it.measure(loose.copy(maxWidth = (c.maxWidth - stay - at).coerceAtLeast(0))) }
        // the sign counts as wide as with two digits from the moment it comes, also as the ember alone, and "100%" goes a little into the gap: so the hints never move while work goes on.
        // Where its room is kept they stand there already before it comes, as long as no hint has to go for it that would stay without it
        val with = if (!workRoom && sign.isEmpty()) 0 else
            at + (subcompose("room") { FireWorkSign(FireWorkNow("", pal, 0f, animate = false), Modifier.clearAndSetSemantics { }, letters) }.maxOfOrNull { it.measure(loose).width } ?: 0) - 4.dp.roundToPx()
        val kept = if (!workRoom) null else {
            val left = hints.indices.toMutableList()
            while (button + least(left) > c.maxWidth) left.remove(left.filter { hints[it].priority > 0 }.maxByOrNull { hints[it].priority } ?: break)
            with.takeIf { it + least(left) <= c.maxWidth }
        }
        val used = kept ?: if (sign.isNotEmpty()) with else button
        val row = subcompose("hints") { FireHintRow(hints, reach = FireSpec.BAR, item = item) }
            .map { it.measure(loose.copy(maxWidth = (c.maxWidth - if (used > 0) used + between else 0).coerceAtLeast(0))) }
        layout(c.maxWidth, c.maxHeight) {
            own.forEach { it.place(0, (c.maxHeight - it.height) / 2) }
            sign.forEach { it.place(at, (c.maxHeight - it.height) / 2) }
            row.forEach { it.place(c.maxWidth - it.width, (c.maxHeight - it.height) / 2) }
        }
    }
}

/** The warm band of a bottom bar, with its thin line and the soft glow above it; nothing without [band]. */
internal fun Modifier.fireBarBand(pal: FirePal, band: Boolean): Modifier {
    val fill = pal.tint(when (pal.mode) {
        FireMode.Dark -> Color(0x8C140804)
        FireMode.Light -> Color(0xBFFFF6EC)
        FireMode.Amoled -> Color.Black
    })
    val edge = pal.tint(when (pal.mode) {
        FireMode.Dark -> Color(0x38FFAA6E)
        FireMode.Light -> Color(0x38C25A28)
        FireMode.Amoled -> Color(0x24FFAA6E)
    })
    return this.drawBehind {
        if (!band) return@drawBehind
        if (pal.mode != FireMode.Amoled) {
            val h = 18.dp.toPx()
            drawRect(
                Brush.verticalGradient(0f to Color.Transparent, 1f to pal.tint(Color(0xFFFF7832)).copy(alpha = if (pal.isDark) 0.10f else 0.06f), startY = -h, endY = 0f),
                topLeft = Offset(0f, -h),
                size = Size(size.width, h),
            )
        }
        drawRect(fill)
        drawRect(edge, size = Size(size.width, 1.dp.toPx()))
    }
}
