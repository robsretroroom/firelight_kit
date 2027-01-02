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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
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

/**
 * One tile: another app's [name] and [icon], or with [lines] a line icon of our own ("Android's menu", which always comes last). [outline]: the icon is a light outline ([fireLightOutline], read once
 * with the icon), which takes the colour of the words; every other icon keeps its own colours, with the focus too. Both null while the icon still loads: its room stays.
 */
class FireShareApp(val name: String, val icon: ImageBitmap? = null, val outline: Boolean = false, val lines: List<String>? = null)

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
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).onSizeChanged { seen = it.height }.fireListFade(scroll).verticalScroll(scroll).padding(top = FireSpec.GAP),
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
            .padding(horizontal = AIR, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(FireShareSpec.ICON), contentAlignment = Alignment.Center) {
            when {
                app.icon != null -> Image(app.icon, null, Modifier.size(FireShareSpec.ICON), contentScale = ContentScale.Fit, colorFilter = if (app.outline) ColorFilter.tint(ink) else null, filterQuality = FilterQuality.High)
                app.lines != null -> FireIcon(app.lines, ink, size = 26.dp)
            }
        }
        val style = fireText(FireType.SMALL, ink, if (focused) FontWeight.SemiBold else FontWeight.Medium).copy(textAlign = TextAlign.Center)
        val measure = rememberTextMeasurer()
        val two: Dp = with(LocalDensity.current) { remember(style.fontSize, style.fontFamily, this) { measure.measure("A\nA", style.copy(color = androidx.compose.ui.graphics.Color.Unspecified)).size.height }.toDp() }
        Box(Modifier.fillMaxWidth().height(two), contentAlignment = Alignment.TopCenter) { BasicText(app.name, Modifier.widthIn(min = 1.dp), style = style, maxLines = 2, overflow = TextOverflow.Ellipsis) }
    }
}
