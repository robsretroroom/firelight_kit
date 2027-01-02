package app.hearth.firelight

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

// Firelight kit: the window of "Share" and "Open with", in place of Android's popup, in which a controller can't choose anything. Same file in every app, see FireSpec.kt.
// It only draws. The app finds the apps, puts the one used last first, loads names and icons away from the main thread, keeps the focus and hands the files over.

object FireShareSpec {
    /** Another app's icon, in the shape Android gives it. */
    val ICON = 44.dp
    /** The picture or the icon of what is shared. */
    val PICTURE = 56.dp
    val RADIUS = 16.dp
    val GAP = 8.dp
}

/** The two icons the kit draws itself: a printer, and a small robot of our own with the Firelight flame for "Android's menu". Never Android's robot, which is Google's. */
enum class FireShareSign { Print, Android }

/**
 * One tile: another app's [name] and [icon], or with [sign] one the kit draws itself: [FireShareSign.Android] for "Android's menu", which always comes last, and [FireShareSign.Print] for the one "Print"
 * ([FirePrint]). [outline]: the icon is a light outline ([fireLightOutline], read once with the icon), which takes the colour of the words; every other icon keeps its own colours, with the focus too.
 * Both null while the icon still loads: its room stays.
 */
class FireShareApp(val name: String, val icon: ImageBitmap? = null, val outline: Boolean = false, val sign: FireShareSign? = null)

/** The words of the window. */
object FireShareWords {
    const val SHARE = "Share"
    const val OPEN_WITH = "Open with"
    /** The last tile: it opens Android's own popup, because only that suggests people. */
    const val ANDROID = "Android\u2019s menu"
}

/**
 * How many tiles stand in a row, for the app's way with the focus: five on 16:9 and on a phone held sideways, four on 4:3 and square, three held upright; one fewer where a word of one of the [names]
 * would break, as with large letters.
 */
@Composable
fun rememberFireShareColumns(names: List<String>): Int {
    val screen = LocalConfiguration.current
    val w = screen.screenWidthDp.dp
    val most = if (screen.screenHeightDp > screen.screenWidthDp) 3 else if (w < 700.dp) 4 else 5
    val style = fireText(FireType.SMALL, androidx.compose.ui.graphics.Color.Unspecified, FontWeight.SemiBold)
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(names, most, w, style, measure, density) {
        val room = min(FireDialogSpec.MAX_WIDTH, w - FireSpec.EDGE * 2) - FireDialogSpec.PADDING * 2
        val tile = with(density) { ((room - FireShareSpec.GAP * (most - 1)) / most - AIR * 2).toPx() }
        val widest = names.flatMap { it.split(' ', '-') }.maxOfOrNull { measure.measure(it, style, softWrap = false, maxLines = 1).size.width } ?: 0
        if (widest > tile) most - 1 else most
    }
}
private val AIR = 6.dp

/**
 * The window: at the top what is shared, [kind] in small capitals ("Share"), its [name] on up to two lines, shortened in the middle, and [detail] ("Picture, 3.1 MB"); below a thin line the [apps] as
 * tiles, [columns] in a row ([rememberFireShareColumns]). Only the tiles scroll, and the one with the focus is always in view. No buttons: choosing closes it, and so do B, Back and a tap beside it.
 * It counts as a list to choose from: [glass] with "See-through menus", false from a window with buttons and over a video. [picture] is drawn in the box before the words, else [icon].
 */
@Composable
fun FireShareCard(
    kind: String,
    name: String,
    detail: String?,
    pal: FirePal,
    apps: List<FireShareApp>,
    focused: Int,
    columns: Int,
    modifier: Modifier = Modifier,
    icon: List<String>? = null,
    picture: (@Composable BoxScope.() -> Unit)? = null,
    glass: Boolean = false,
    overContent: Boolean = false,
    animate: Boolean = true,
    scroll: ScrollState = rememberScrollState(),
    tileModifier: (Int) -> Modifier = { Modifier },
    onTap: ((Int) -> Unit)? = null,
) = FireDialogCard(
    kind, pal, modifier, glass = glass, overContent = overContent, animate = animate, buttons = null,
    top = { ShareTop(kind, name, detail, pal, icon, picture) },
    content = {
        Box(Modifier.fillMaxWidth().height(1.dp).background(pal.line))
        // the focus' glow has its room inside what scrolls
        var high by remember { mutableIntStateOf(0) }
        var seen by remember { mutableIntStateOf(0) }
        val gap = with(LocalDensity.current) { FireShareSpec.GAP.roundToPx() }
        val lead = with(LocalDensity.current) { FireSpec.GAP.roundToPx() }
        val rows = (apps.size + columns - 1) / columns
        LaunchedEffect(focused / columns, high, seen, rows) {
            if (high == 0 || seen == 0 || focused < 0) return@LaunchedEffect
            val top = lead + (focused / columns) * (high + gap)
            // a third of the next row shows at either side, where there is room for it: so the tile is clear of the soft edges, and one sees that it goes on
            val air = minOf(high / 3, (seen - high) / 2).coerceAtLeast(0)
            val to = when {
                focused / columns == 0 -> 0
                focused / columns == rows - 1 -> scroll.maxValue
                top - air < scroll.value -> top - air
                top + high + air > scroll.value + seen -> top + high + air - seen
                else -> return@LaunchedEffect
            }
            if (animate) scroll.animateScrollTo(to) else scroll.scrollTo(to)
        }
        val cut = rememberShareCut(rows)
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false)
                .layout { m, c -> val p = m.measure(if (c.hasBoundedHeight) c.copy(minHeight = 0, maxHeight = cut(c.maxHeight)) else c); layout(p.width, p.height) { p.place(0, 0) } }
                .onSizeChanged { seen = it.height }.fireListFade(scroll).verticalScroll(scroll).padding(top = FireSpec.GAP),
            verticalArrangement = Arrangement.spacedBy(FireShareSpec.GAP),
        ) {
            for (r in 0 until rows) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FireShareSpec.GAP)) {
                for (c in 0 until columns) {
                    val i = r * columns + c
                    val a = apps.getOrNull(i)
                    if (a == null) Spacer(Modifier.weight(1f))
                    else ShareTile(a, pal, i == focused, Modifier.weight(1f).then(if (i == 0) Modifier.onSizeChanged { high = it.height } else Modifier).then(tileModifier(i)), animate, onTap?.let { tap -> { tap(i) } })
                }
            }
        }
    },
)

/**
 * How high the tiles may get in the room they have: all of it where every row fits, else down to the end of the first line of a row's names, with the soft edge over them. So its icons are whole and one
 * sees that it goes on; between two rows nothing would tell.
 */
@Composable
private fun rememberShareCut(rows: Int): (Int) -> Int {
    val lines = rememberNameLines()
    val density = LocalDensity.current
    return remember(rows, lines, density) { { room -> with(density) { fireShareHeight(rows, room, FireSpec.GAP.roundToPx(), FireShareSpec.GAP.roundToPx(), ABOVE.roundToPx(), FireShareSpec.ICON.roundToPx() + BETWEEN.roundToPx(), lines.first, lines.second) } } }
}

/** The same in pixels: [lead] above the first row, [gap] between two, and of a tile the room [above] its icon and below its name, the [icon] with the gap under it, and how high [one] and [two] lines of a name are. */
internal fun fireShareHeight(rows: Int, room: Int, lead: Int, gap: Int, above: Int, icon: Int, one: Int, two: Int): Int {
    val tile = above + icon + two + above
    if (lead + rows * (tile + gap) - gap <= room) return room
    var end = 0
    // never within the first row: where only that one fits, it is whole, with its name
    for (i in 1 until rows) { val to = lead + i * (tile + gap) + above + icon + one; if (to <= room) end = to }
    return if (end > 0) end else room
}

/** How high one line and two lines of a tile's name are. */
@Composable
private fun rememberNameLines(): Pair<Int, Int> {
    val style = fireText(FireType.SMALL, androidx.compose.ui.graphics.Color.Unspecified, FontWeight.Medium).copy(textAlign = TextAlign.Center)
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(style, measure, density) { measure.measure("A", style).size.height to measure.measure("A\nA", style).size.height }
}
private val ABOVE = 10.dp
private val BETWEEN = 8.dp

/** What is shared: its picture or icon, and beside it what happens with it, its name, and its kind and size. */
@Composable
private fun ColumnScope.ShareTop(kind: String, name: String, detail: String?, pal: FirePal, icon: List<String>?, picture: (@Composable BoxScope.() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(FireSpec.GAP), verticalAlignment = Alignment.CenterVertically) {
        if (picture != null || icon != null) Box(Modifier.size(FireShareSpec.PICTURE).clip(RoundedCornerShape(12.dp)).background(pal.text.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
            if (picture != null) picture() else if (icon != null) FireIcon(icon, pal.text, size = 26.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            BasicText(kind.uppercase(), style = fireCaps(pal.accentText), maxLines = 1)
            ShortName(name, pal)
            if (detail != null) BasicText(detail, style = fireText(FireType.SMALL, pal.sub), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** The name on up to two lines, shortened in the middle where it needs more, so its ending stays. TalkBack reads all of it. */
@Composable
private fun ShortName(name: String, pal: FirePal) {
    val style = fireTitle(FireType.DIALOG_TITLE, pal.text)
    val measure = rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints {
        val room = constraints.maxWidth
        val shown = remember(name, style, room, measure) { fireShortName(name) { !measure.measure(it, style, maxLines = 2, constraints = Constraints(maxWidth = room)).hasVisualOverflow } }
        BasicText(shown, if (shown == name) Modifier else Modifier.semantics { contentDescription = name }, style = style, maxLines = 2)
    }
}

/** An app: its icon over its name, no ground without the focus. All are equally high, with room for two lines. Dense focus. */
@Composable
private fun ShareTile(app: FireShareApp, pal: FirePal, focused: Boolean, modifier: Modifier, animate: Boolean, onTap: (() -> Unit)?) {
    val shape = RoundedCornerShape(FireShareSpec.RADIUS)
    val ink = fireInk(focused, pal.onFocus, pal.text, animate)
    Column(
        modifier
            .fireFocus(focused, FireFocusKind.Dense, FireShareSpec.RADIUS, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier)
            .fireTap(app.name, onTap)
            .padding(horizontal = AIR, vertical = ABOVE),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BETWEEN),
    ) {
        Box(Modifier.size(FireShareSpec.ICON), contentAlignment = Alignment.Center) {
            when {
                app.icon != null -> Image(app.icon, null, Modifier.size(FireShareSpec.ICON), contentScale = ContentScale.Fit, colorFilter = if (app.outline) ColorFilter.tint(ink) else null, filterQuality = FilterQuality.High)
                app.sign != null -> FireShareIcon(app.sign, pal)
            }
        }
        val style = fireText(FireType.SMALL, ink, if (focused) FontWeight.SemiBold else FontWeight.Medium).copy(textAlign = TextAlign.Center)
        val two = with(LocalDensity.current) { rememberNameLines().second.toDp() }
        Box(Modifier.fillMaxWidth().height(two), contentAlignment = Alignment.TopCenter) { BasicText(app.name, Modifier.widthIn(min = 1.dp), style = style, maxLines = 2, overflow = TextOverflow.Ellipsis) }
    }
}

// ---- the kit's own icons

/** Its lines are in the accent, on a ground a little lighter than the window; so they follow the theme and the accent, and the icons of other apps never do. */
internal class FireShareInk(val ground: androidx.compose.ui.graphics.Color, val lines: androidx.compose.ui.graphics.Color)

/** The ground: the window's solid colour with this part of the text's colour in it. 16 % in Dark and AMOLED, 13 % in Light. Where the accent can't be seen well on it (under 3 to 1), the lines get darker on Light and lighter elsewhere. */
internal fun fireShareInk(pal: FirePal): FireShareInk {
    val ground = lerp(pal.solid, pal.text, if (pal.isDark) 0.16f else 0.13f)
    var lines = pal.accent
    val to = if (pal.isDark) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color.Black
    var i = 0
    while (fireContrast(lines, ground) < 3f && i++ < 40) lines = lerp(lines, to, 0.04f)
    return FireShareInk(ground, lines)
}

/** One of the kit's own icons, as large as every other app's. */
@Composable
fun FireShareIcon(sign: FireShareSign, pal: FirePal, modifier: Modifier = Modifier, size: Dp = FireShareSpec.ICON) {
    val ink = remember(pal) { fireShareInk(pal) }
    val drawn = remember(sign) { (if (sign == FireShareSign.Print) PRINT else ROBOT).map { it to PathParser().parsePathString(it.path).toPath() } }
    Canvas(modifier.size(size)) {
        // drawn on 48, with 10 of ground around it
        scale(this.size.minDimension / 68f, Offset.Zero) {
            drawRoundRect(ink.ground, size = Size(68f, 68f), cornerRadius = CornerRadius(18f))
            translate(10f, 10f) { drawn.forEach { (l, p) -> if (l.wide == 0f) drawPath(p, ink.lines) else drawPath(p, ink.lines, style = Stroke(l.wide, cap = StrokeCap.Round, join = StrokeJoin.Round)) } }
        }
    }
}
/** One line of an icon, [wide] of 48; 0: filled. */
private class Line(val path: String, val wide: Float)
private val PRINT = listOf(
    Line("M14.5 17V7.5h19V17", 2.4f),
    Line("M14.5 34H11a4 4 0 0 1-4-4v-9a4 4 0 0 1 4-4h26a4 4 0 0 1 4 4v9a4 4 0 0 1-4 4h-3.5", 2.4f),
    Line("M14.5 28h19v13h-19z", 2.4f),
    Line("M19.5 33h9M19.5 37h6", 2.4f),
    Line("M34 22.5h.01", 3.2f),
)
private val ROBOT = listOf(
    Line("M13 19h22a5 5 0 0 1 5 5v13a5 5 0 0 1-5 5H13a5 5 0 0 1-5-5V24a5 5 0 0 1 5-5z", 2.6f),
    Line("M24 19v-4M4 27v7M44 27v7", 2.6f),
    Line("M15 28h5M28 28h5", 4.5f),
    Line("M18 36h12", 2.6f),
    // the flame
    Line("M24 13c-2.73 0-4.34-1.74-4.34-3.97c0-1.86 1.24-3.1 2.29-4.34c.37.99.93 1.49 1.55 1.86c0-1.98.99-3.97 2.48-5.33c.25 2.48 2.98 3.84 2.98 7.56c0 2.36-1.86 4.22-4.96 4.22z", 0f),
)

// ---- "Print" once

/**
 * "Print" stands in the window once. Android's own print service alone has two entries with that name, one for pictures and one for PDFs, and a printer's app adds its own. [once] gives the entries with
 * only one "Print" left: the one used [last], else Android's, else the first; the others can still be reached through "Android's menu". Call it with the order the window will have.
 */
object FirePrint {
    /** Android's own print service. */
    val ANDROID = setOf("com.android.bips", "com.android.printspooler")
    /** What a print service answers to: which packages have one is asked with `queryIntentServices(Intent(SERVICE), 0)`; the manifest's `queries` have to name it. */
    const val SERVICE = "android.printservice.PrintService"

    /** Those of [all] that are a "Print": Android's own, and of the packages with a print service ([printers]) those with the same name as Android's, or as one another. A printer's app with a name of its own stays what it is. */
    fun <T> of(all: List<T>, printers: Set<String>, pkg: (T) -> String, name: (T) -> String): Set<T> {
        val own = all.filter { pkg(it) in ANDROID }
        val named = own.map { name(it).trim().lowercase() }.toSet()
        val others = all.filter { pkg(it) in printers && pkg(it) !in ANDROID }
        val twice = if (own.isEmpty()) others.groupBy { name(it).trim().lowercase() }.filter { it.value.size > 1 }.keys else emptySet()
        return (own + others.filter { name(it).trim().lowercase().let { n -> n in named || n in twice } }).toSet()
    }

    fun <T> once(all: List<T>, printers: Set<String>, last: (T) -> Boolean, pkg: (T) -> String, name: (T) -> String): List<T> {
        val print = of(all, printers, pkg, name)
        if (print.size < 2) return all
        val keep = all.firstOrNull { it in print && last(it) } ?: all.firstOrNull { it in print && pkg(it) in ANDROID } ?: all.first { it in print }
        return all.filter { it !in print || it === keep }
    }
}
