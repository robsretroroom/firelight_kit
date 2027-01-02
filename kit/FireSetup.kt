package app.hearth.firelight

import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.WeakHashMap
import kotlin.math.abs

// Firelight kit: the frame of every setup. Same file in every app, see FireSpec.kt.
// On the left a glass panel with the app's logo, which grows with each step (FireGrowth), and the steps as embers (done lit,
// the current one lit strongly, the rest coals); on the right "STEP n OF m", the title, a sentence, the step itself
// (often FireOptionCards, two per row). Below it stands one large row (FireWideRow): Back, then Skip or Next, at the same place in every step, the same
// on every screen, with and without a controller. The setup has no hints. Held upright the logo and the embers stand at the top and the words right
// above the buttons. Every step's button says "Next"; a step that can
// be skipped says "Skip" until all its tasks are done (fireSetupNext); only the last one has its own words. Tasks inside
// a step (FireOptionCard with task) are coals until done, then lit embers; the next one has brighter text, never a ring. B goes back; focus starts on the first option, or on Next. The frame only draws: the steps,
// what they do and their focus stay each app's own.

object FireSetupSpec {
    /** From the edge to the words on a narrow screen; on 4:3 to the buttons too. */
    val WORDS_COMPACT = 24.dp
    /** From the panel to the words, and the buttons under them. */
    val WORDS = 40.dp
    // Hearth's own setup: a 236 wide panel, a 124 logo, the title 28 and the text 16, the words in the middle
    val PANEL_WIDTH = 236.dp
    val LOGO = 124.dp
    /** Held upright: the logo at the top of every step, and the least it may shrink to where the step needs the room; smaller, it is left out. */
    val LOGO_UPRIGHT = 112.dp
    val LOGO_UPRIGHT_LEAST = 56.dp
    /** From the top to the logo held upright, where there is room. */
    val TOP_UPRIGHT = 56.dp
    /** The logo on 4:3, above the first step's title. */
    val LOGO_COMPACT = 64.dp
    /** The flame at the first step; it grows to full size at the last. */
    const val FLAME_START = 0.32f
    /** How long the logo takes from one step to the next, with animations on. */
    const val GROW_MS = 800
}

/** How big the flame is at [step] (0 = the first) of [count]. */
fun fireSetupFlame(step: Int, count: Int): Float = fireSetupFlame(step.toFloat(), count)

/** The same between two steps, while the logo moves from one to the next. */
fun fireSetupFlame(at: Float, count: Int): Float =
    if (count <= 1) 1f else FireSetupSpec.FLAME_START + (1f - FireSetupSpec.FLAME_START) * at.coerceIn(0f, count - 1f) / (count - 1)

/**
 * Where the setup logo stood last in each open window. Some apps build the frame anew for every step; it goes on from here. A window
 * opened later starts at its own step, without a movement. Main thread only.
 */
private val setupPlaces = WeakHashMap<View, Float>()

/**
 * The logo of a setup's panel: it grows with [step] (0 is the first) of [steps], and back again with Back. [within] is for a step
 * of several pages: 0 on its first, up to below 1 on its last, so the flame grows a little with each; the small parts wait for
 * the step itself. Without [animate], and when the setup is opened, it stands at once. The frame draws it by itself.
 */
@Composable
fun FireSetupLogo(app: FireApp, pal: FirePal, step: Int, steps: Int, modifier: Modifier = Modifier, size: Dp = FireSetupSpec.LOGO, within: Float = 0f, animate: Boolean = true) {
    val to = step.toFloat()
    val more by animateFloatAsState(within.coerceIn(0f, 1f) * 0.5f, if (animate) tween(FireSetupSpec.GROW_MS) else snap(), label = "setupPages")
    val window = LocalView.current.rootView
    val at = remember(app) { Animatable(setupPlaces[window]?.takeIf { animate && abs(it - to) <= 1.5f } ?: to) }
    LaunchedEffect(app, to, animate) {
        // nothing to do where it stands right already: no animation that only ends where it began
        if (at.value != to) {
            if (animate && abs(at.value - to) <= 1.5f) at.animateTo(to, tween(FireSetupSpec.GROW_MS, easing = LinearEasing)) { setupPlaces[window] = value }
            else at.snapTo(to)
        }
        setupPlaces[window] = to
    }
    FireMark(app, pal, size, modifier, growth = FireGrowth(at.value, steps, more))
}

/**
 * One step of a setup. [compact]: a narrow screen, without the panel. [upright]: it is held upright (a phone); only together with [compact].
 * [buttons] are [FireWideButton]s: Back from the second step on, then Skip or Next; of three, the additional one stands in the middle.
 * What [content] holds scrolls by itself where it doesn't fit: a `Column(Modifier.weight(1f, fill = false).verticalScroll(...))`, never one that
 * fills the height, or the logo held upright has no room.
 */
@Composable
fun FireSetupFrame(
    app: FireApp,
    pal: FirePal,
    steps: List<String>,
    step: Int,
    title: String,
    /** A narrow screen (a phone held upright, 4:3): no panel at the left and less room beside the words. */
    compact: Boolean,
    /** Held upright: the logo and the steps at the top, the words and the step near the thumb. Not on 4:3, where the logo stands small
     *  ([FireSetupSpec.LOGO_COMPACT]) above the title of the first step only, and goes where that step needs the room. An open keyboard doesn't change it. */
    upright: Boolean,
    modifier: Modifier = Modifier,
    text: String? = null,
    /** With animations on the logo moves from step to step by itself ([FireSetupLogo]). */
    animate: Boolean = true,
    /** For a step of several pages: how far through them, see [FireSetupLogo]. */
    within: Float = 0f,
    /** The small line above the title: "STEP 2 OF 5", and with pages inside a step also "1 OF 2" ([fireSetupCount]). */
    count: String = fireSetupCount(step, steps.size),
    /** The logo of an app the kit doesn't know, grown by the flame size it is given. It fills the box it
     *  is drawn in: [FireSetupSpec.LOGO] in the panel, [FireSetupSpec.LOGO_UPRIGHT] or less held upright, [FireSetupSpec.LOGO_COMPACT] on 4:3. Null draws
     *  [app]'s from the kit. */
    mark: (@Composable (flame: Float) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
    buttons: @Composable () -> Unit,
) {
    val heading: @Composable ColumnScope.() -> Unit = {
        BasicText(title, style = fireTitle(FireType.SETUP_TITLE, pal.text), maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (text != null) BasicText(text, Modifier.padding(top = 2.dp, bottom = 10.dp), style = fireText(FireType.SETUP_TEXT, pal.sub, FontWeight.Normal).copy(lineHeight = 24.sp))
    }
    val words: @Composable ColumnScope.() -> Unit = {
        BasicText(count, style = fireCaps(pal.accentText))
        heading()
        content()
    }
    val logo: @Composable (Dp) -> Unit = { size ->
        if (mark != null) Box(Modifier.size(size), contentAlignment = Alignment.Center) { mark(fireSetupFlame(step, steps.size)) }
        else FireSetupLogo(app, pal, step, steps.size, size = size, within = within, animate = animate)
    }
    if (compact && upright) {
        FireSetupUpright(
            app, pal, steps.size, step, modifier, animate, within, mark,
            words = { Column(Modifier.fillMaxWidth().padding(horizontal = FireSetupSpec.WORDS_COMPACT), verticalArrangement = Arrangement.spacedBy(8.dp), content = words) },
            buttons = { FireSetupBar(start = FireWideSpec.EDGE, end = FireWideSpec.EDGE, upright = true, buttons = buttons) },
        )
        return
    }
    Row(modifier.fillMaxSize()) {
        if (!compact) Column(
            Modifier
                .padding(start = FireSpec.EDGE, top = FireSpec.EDGE, bottom = FireSpec.EDGE)
                .width(FireSetupSpec.PANEL_WIDTH)
                .fillMaxHeight()
                .fireGlass(pal, RoundedCornerShape(24.dp)),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            logo(FireSetupSpec.LOGO)
            Column {
                steps.forEachIndexed { i, s ->
                    Row(Modifier.height(22.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(10.dp), contentAlignment = Alignment.Center) {
                            FireEmberDot(i <= step, pal, size = if (i == step) 10.dp else 8.dp, strong = i == step)
                        }
                        BasicText(
                            s,
                            style = fireText(FireType.SETUP_STEP, when { i == step -> pal.text; i < step -> pal.sub; else -> pal.sub.copy(alpha = 0.55f) }, if (i == step) FontWeight.Bold else FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        val side = if (compact) FireSetupSpec.WORDS_COMPACT else FireSetupSpec.WORDS
        Column(Modifier.weight(1f).fillMaxHeight()) {
            // on 4:3: the logo small, above the title of the first step only. It never grows there, so it is the whole logo
            if (compact && step == 0) FireSetupFirst(
                Modifier.weight(1f).fillMaxWidth().padding(start = side, end = side, top = 14.dp),
                count = { BasicText(count, style = fireCaps(pal.accentText)) },
                logo = {
                    if (mark != null) Box(Modifier.size(FireSetupSpec.LOGO_COMPACT), contentAlignment = Alignment.Center) { mark(1f) }
                    else FireMark(app, pal, FireSetupSpec.LOGO_COMPACT)
                },
                step = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { heading(); content() } },
            ) else Column(
                Modifier.weight(1f).fillMaxWidth().padding(start = side, end = side, top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                content = words,
            )
            FireSetupBar(start = side, end = side, buttons = buttons)
        }
    }
}

/**
 * The first step on 4:3 and square screens, in the middle of its room: [count], the small [logo], and the [step] below it, with its title. Where the step needs the room the logo goes, and only
 * then does the step scroll. [step] is a `Column` whose scrolling part has `Modifier.weight(1f, fill = false)`. [FireSetupFrame] draws it by itself; an app with a frame of its own (Hearth) uses it.
 */
@Composable
fun FireSetupFirst(modifier: Modifier = Modifier, count: @Composable () -> Unit, logo: @Composable () -> Unit, step: @Composable () -> Unit) {
    Layout(contents = listOf<@Composable () -> Unit>(count, logo, step), modifier = modifier) { (n, l, s), c ->
        val loose = c.copy(minWidth = 0, minHeight = 0)
        val gap = 8.dp.roundToPx()
        val head = n.map { it.measure(loose) }
        val above = head.sumOf { it.height + gap }
        // the step gets all the room there is; what it leaves decides about the logo
        val words = s.map { it.measure(loose.copy(maxHeight = (c.maxHeight - above).coerceAtLeast(0))) }
        val need = above + words.sumOf { it.height }
        val mark = l.map { it.measure(loose) }.takeIf { m -> need + m.sumOf { it.height + gap } <= c.maxHeight }.orEmpty()
        val all = head + mark + words
        layout(c.maxWidth, c.maxHeight) {
            var y = Alignment.CenterVertically.align(need + mark.sumOf { it.height + gap }, c.maxHeight)
            all.forEach { it.placeRelative(0, y); y += it.height + gap }
        }
    }
}

/**
 * A step held upright: the logo and an ember for each step at the top in the middle, the [words] right above the [buttons]. The words take what they need; the
 * logo gets smaller for them, then it goes, then the embers go too, and only then does the step scroll. [FireSetupFrame] draws it by itself; an app uses it
 * for a step it draws on its own (Ember's "Try it yourself"), with its room at the sides in [words] and [FireSetupBar] as [buttons].
 */
@Composable
fun FireSetupUpright(
    app: FireApp,
    pal: FirePal,
    steps: Int,
    step: Int,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    within: Float = 0f,
    mark: (@Composable (flame: Float) -> Unit)? = null,
    words: @Composable () -> Unit,
    buttons: @Composable () -> Unit,
) {
    val logo: @Composable () -> Unit = {
        if (mark != null) Box(contentAlignment = Alignment.Center) { mark(fireSetupFlame(step, steps)) }
        else FireSetupLogo(app, pal, step, steps, size = FireSetupSpec.LOGO_UPRIGHT, within = within, animate = animate)
    }
    val dots: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(steps) { i -> Box(Modifier.size(10.dp), contentAlignment = Alignment.Center) { FireEmberDot(i <= step, pal, size = if (i == step) 10.dp else 8.dp, strong = i == step) } }
        }
    }
    Layout(contents = listOf<@Composable () -> Unit>(logo, dots, words, buttons), modifier = modifier.fillMaxSize()) { (l, d, t, b), c ->
        val wide = c.copy(minWidth = c.maxWidth, minHeight = 0)
        val below = b.map { it.measure(wide) }
        val base = c.maxHeight - below.sumOf { it.height }
        val air = 14.dp.roundToPx()
        val step = t.map { it.measure(wide.copy(maxHeight = (base - air).coerceAtLeast(0))) }
        // what is left above the words
        val rest = base - air / 2 - step.sumOf { it.height }
        val between = 28.dp.roundToPx()
        val room = 12.dp.roundToPx()
        val row = d.map { it.measure(Constraints()) }
        val dot = row.maxOfOrNull { it.height } ?: 0
        val big = minOf(FireSetupSpec.LOGO_UPRIGHT.roundToPx(), rest - room - between - dot - between)
        val mark = if (big >= FireSetupSpec.LOGO_UPRIGHT_LEAST.roundToPx()) l.map { it.measure(Constraints.fixed(big, big)) } else emptyList()
        val tall = if (mark.isEmpty()) dot else big + between + dot
        val y = minOf(FireSetupSpec.TOP_UPRIGHT.roundToPx(), (rest - tall) / 2)
        layout(c.maxWidth, c.maxHeight) {
            mark.forEach { it.place((c.maxWidth - it.width) / 2, y) }
            if (rest >= room + dot + between / 2) row.forEach { it.place((c.maxWidth - it.width) / 2, y + tall - dot) }
            step.forEach { it.place(0, base - air / 2 - it.height) }
            below.forEach { it.place(0, base) }
        }
    }
}

/**
 * The buttons of a setup's step, one large row ([FireWideRow]) with its room above and below, [start] and [end] from the sides.
 * [upright]: they fill the row. Elsewhere a button is at most half of it, and Next stands at the right in every step; a step that shows only Back puts a `Spacer`
 * where Next will come.
 * [FireSetupFrame] draws it by itself; an app uses it for a step it draws on its own (Ember's "Try it yourself").
 */
@Composable
fun FireSetupBar(modifier: Modifier = Modifier, start: Dp = FireSetupSpec.WORDS, end: Dp = start, upright: Boolean = false, buttons: @Composable () -> Unit) {
    FireWideRow(modifier.padding(start = start, end = end, top = FireWideSpec.TOP, bottom = FireWideSpec.EDGE), FireWideApart.Middle, most = if (upright) Dp.Unspecified else FireWideSpec.MOST, buttons = buttons)
}

/** "STEP 2 OF 5"; with [pages] inside the step also where the player is in them: "STEP 3 OF 5 · 1 OF 2". */
fun fireSetupCount(step: Int, steps: Int, page: Int = 0, pages: Int = 1): String =
    "STEP ${step + 1} OF $steps" + if (pages > 1) "  \u00B7  ${page + 1} OF $pages" else ""

/** The words of a step's forward button: "Skip" while a step that can be skipped still has tasks to do, else "Next". */
fun fireSetupNext(skippable: Boolean, allDone: Boolean): String = if (skippable && !allDone) "Skip" else "Next"

/**
 * Rows inside a step of the setup, in one glass box: Hearth's rows on the first step ([FireHearthWords]), what is still open on the last.
 * Put [FireSettingRow]s in it, with a [FireSwitch], a value or an ember. [scroll]: where they may not fit the box scrolls, with a soft edge, and never ends between two rows; give
 * it `Modifier.weight(1f, fill = false)` then, so the title above it stays.
 */
@Composable
fun FireSetupRows(pal: FirePal, modifier: Modifier = Modifier, scroll: ScrollState? = null, content: @Composable () -> Unit) {
    // as high as each row really is, from the last time they were measured
    var rows by remember { mutableStateOf(emptyList<Int>()) }
    val inner = if (scroll == null) Modifier else Modifier.layout { m, c ->
        val room = if (c.hasBoundedHeight) fireSetupRowsHeight(rows, ROWS_GAP.roundToPx(), c.maxHeight) else c.maxHeight
        val all = m.measure(c.copy(minHeight = 0, maxHeight = room))
        layout(all.width, all.height) { all.place(0, 0) }
    }.fireListFade(scroll).verticalScroll(scroll)
    Layout(content, modifier.fillMaxWidth().fireGlass(pal, RoundedCornerShape(FireSpec.CARD_RADIUS)).padding(6.dp).then(inner)) { parts, c ->
        val all = parts.map { it.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity)) }
        val high = all.map { it.height }
        if (high != rows) rows = high
        val gap = ROWS_GAP.roundToPx()
        layout(c.maxWidth, high.sum() + gap * (high.size - 1).coerceAtLeast(0)) {
            var y = 0
            all.forEach { it.placeRelative(0, y); y += it.height + gap }
        }
    }
}

private val ROWS_GAP = 2.dp

/**
 * How high the box of [FireSetupRows] is inside, in pixels: all the [room], unless it would end where nothing tells that more [rows] follow, between two of them or
 * under a whole row's words. Then it ends right below the words of the last one, as a menu does ([fireMenuHeight]).
 */
internal fun fireSetupRowsHeight(rows: List<Int>, gap: Int, room: Int): Int {
    if (rows.any { it <= 0 } || rows.sum() + gap * (rows.size - 1) <= room) return room
    var top = 0
    for (h in rows) {
        if (top + h > room) return if (room - top in h * 35 / 100..h * 72 / 100) room else fireMenuHeight(rows, gap, room)
        top += h + gap
    }
    return room
}

/** Hearth's rows on the first step of every app's setup, when Hearth is on the device: the same words everywhere, in this order. */
object FireHearthWords {
    const val MATCH = "Match Hearth"
    /** What comes from Hearth: an app without sounds of its own has no [volume]. */
    fun matchSub(volume: Boolean = true): String = if (volume) "Theme, accent colour and sound volume come from Hearth" else "Theme and accent colour come from Hearth"
    const val LAYOUT = "Use Hearth's button layout"
    const val LAYOUT_SUB = "The same button confirms in both apps"
    const val CONFIRM = "Confirm button"
    const val CONFIRM_SUB = "Press here, then press the button you use to confirm"
    /** Once it is known, with the printed [letter]. */
    fun confirmSet(letter: String): String = "$letter confirms. Press to change"
}

/** A task inside a setup step, for [FireOptionCard]'s task: done (a lit ember) or not (a coal); [next] is the one to do now. */
data class FireSetupTask(val done: Boolean, val next: Boolean = false)

/**
 * A choice of a setup step: a title and a line under it. Grow focus. Two per row, FireSpec.GAP apart. The title takes up
 * to two lines, the text up to three. Two cards in a row are equally high: `Row(Modifier.height(IntrinsicSize.Max))` with
 * `Modifier.weight(1f).fillMaxHeight()` on each card.
 * With [task] it is a task of the step: a coal before the title until it is done, then a lit ember. The next task has
 * brighter text than the others, never a ring: only the focus has a ring. [quiet] draws an alternative beside the tasks
 * ("Use root instead") as dim as a task that isn't next, without an ember.
 */
@Composable
fun FireOptionCard(title: String, sub: String, pal: FirePal, focused: Boolean, modifier: Modifier = Modifier, animate: Boolean = true, task: FireSetupTask? = null, quiet: Boolean = false, onTap: (() -> Unit)? = null) {
    // quiet: an alternative beside the tasks ("Use root instead"), no ember, as dim as a task that isn't next
    val dim = quiet || (task != null && !task.next)
    val shape = RoundedCornerShape(FireSpec.CARD_RADIUS)
    Column(
        modifier
            .fireFocus(focused, FireFocusKind.Grow, FireSpec.CARD_RADIUS, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.fireGlass(pal, shape))
            .fireTap(title, onTap)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val style = fireText(FireType.SETUP_CHOICE, fireInk(focused, pal.onFocus, if (dim) pal.sub else pal.text, animate), FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (task != null) {
                // the ember stands beside the title's first line, also when there is a second
                val line = rememberTextMeasurer().measure("A", style).size.height
                Box(Modifier.height(with(LocalDensity.current) { line.toDp() }), contentAlignment = Alignment.Center) { FireEmberDot(task.done, pal) }
            }
            BasicText(title, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        BasicText(sub, style = fireText(FireType.SMALL, fireInk(focused, pal.onFocusSub, if (dim) pal.sub.copy(alpha = 0.75f) else pal.sub, animate)), maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}
