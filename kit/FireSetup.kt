package app.hearth.firelight

import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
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
// (often FireOptionCards, two per row). Back, Skip and Next stand in the line of the hints, under the words, at the same place in every
// step; on a phone, where both don't fit in one line, under the step. Every step's button says "Next"; a step that can
// be skipped says "Skip" until all its tasks are done (fireSetupNext); only the last one has its own words. Tasks inside
// a step (FireOptionCard with task) are coals until done, then lit embers; the next one has brighter text, never a ring. B goes back; focus starts on the first option, or on Next. The frame only draws: the steps,
// what they do and their focus stay each app's own. Hints as Hearth's: A Select, and B Back from the second step on.

object FireSetupSpec {
    /** A narrow screen at least this wide (4:3) has the buttons in the line of the hints too, with or without hints; a phone held upright doesn't. */
    val ONE_LINE = 440.dp
    /** From the edge to the words on a narrow screen, and to the buttons in the line of the hints. */
    val WORDS_COMPACT = 24.dp
    /** From the panel to the words, and the buttons under them. */
    val WORDS = 40.dp
    // Hearth's own setup: a 236 wide panel, a 124 logo, the title 28 and the text 16, the words in the middle
    val PANEL_WIDTH = 236.dp
    val LOGO = 124.dp
    /** The logo on a narrow screen, above the first step's title. */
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

@Composable
fun FireSetupFrame(
    app: FireApp,
    pal: FirePal,
    steps: List<String>,
    step: Int,
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    /** A narrow screen (a phone held upright, 4:3), as Hearth's compactScreen: no panel at the left, less room beside the
     *  words, and the logo small ([FireSetupSpec.LOGO_COMPACT]) above the title of the first step only. */
    compact: Boolean = false,
    /** With animations on the logo moves from step to step by itself ([FireSetupLogo]). */
    animate: Boolean = true,
    /** For a step of several pages: how far through them, see [FireSetupLogo]. */
    within: Float = 0f,
    /** The small line above the title: "STEP 2 OF 5", and with pages inside a step also "1 OF 2" ([fireSetupCount]). */
    count: String = fireSetupCount(step, steps.size),
    /** As Hearth's own setup: A Select, and B Back from the second step on. */
    hints: List<FireHint> = if (step > 0) listOf(FireHint("A", "Select"), FireHint("B", "Back")) else listOf(FireHint("A", "Select")),
    /** The logo of an app the kit doesn't know, grown by the flame size it is given. It fills the box it
     *  is drawn in: [FireSetupSpec.LOGO] in the panel, [FireSetupSpec.LOGO_COMPACT] on a narrow screen. Null draws
     *  [app]'s from the kit. */
    mark: (@Composable (flame: Float) -> Unit)? = null,
    /** Whether the hints are drawn. False on a phone held upright leaves the bar out; otherwise its line stays, with the buttons alone. */
    bar: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
    buttons: @Composable RowScope.() -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
    // held sideways and on a 4:3 screen one line holds the buttons and the hints, also while no hints show: so the buttons keep their
    // place, and the focus, when a controller's first press brings the hints
    val oneLine = !compact || maxWidth >= FireSetupSpec.ONE_LINE
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.weight(1f)) {
            if (!compact) Column(
                Modifier
                    .padding(start = FireSpec.EDGE, top = FireSpec.EDGE, bottom = FireSpec.EDGE)
                    .width(FireSetupSpec.PANEL_WIDTH)
                    .fillMaxHeight()
                    .fireGlass(pal, RoundedCornerShape(24.dp)),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (mark != null) Box(Modifier.size(FireSetupSpec.LOGO), contentAlignment = Alignment.Center) { mark(fireSetupFlame(step, steps.size)) }
                else FireSetupLogo(app, pal, step, steps.size, within = within, animate = animate)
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
            Column(
                Modifier.weight(1f).fillMaxHeight().widthIn(max = 760.dp).padding(horizontal = if (compact) FireSetupSpec.WORDS_COMPACT else FireSetupSpec.WORDS, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                BasicText(count, style = fireCaps(pal.accent))
                // without the panel: the logo small, above the title of the first step only (Hearth's own setup). It never grows
                // there, so it is the whole logo
                if (compact && step == 0) {
                    if (mark != null) Box(Modifier.size(FireSetupSpec.LOGO_COMPACT), contentAlignment = Alignment.Center) { mark(1f) }
                    else FireMark(app, pal, FireSetupSpec.LOGO_COMPACT)
                }
                BasicText(title, style = fireTitle(FireType.SETUP_TITLE, pal.text), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (text != null) BasicText(text, Modifier.padding(top = 2.dp, bottom = 10.dp), style = fireText(FireType.SETUP_TEXT, pal.sub, FontWeight.Normal).copy(lineHeight = 24.sp))
                content()
                if (!oneLine) Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = buttons)
            }
        }
        if (!oneLine) { if (bar) FireBottomBar(pal, hints, side = FireSetupSpec.WORDS_COMPACT) }
        else if (compact) FireSetupBar(pal, if (bar) hints else emptyList(), start = FireSetupSpec.WORDS_COMPACT, side = FireSetupSpec.WORDS_COMPACT, buttons = buttons)
        else FireSetupBar(pal, if (bar) hints else emptyList(), buttons = buttons)
    }
    }
}

/**
 * The last line of a setup held sideways: the [buttons], beginning at [start] under the words, and the hints at the right, [side] from the
 * edge. Buttons that need more room begin further left. The hints take what is left: they close their gaps, then B and the others give
 * way, and where not even A has room there are none. [FireSetupFrame] draws it by itself; an app uses it for a step it draws on its own
 * (Ember's "Try it yourself").
 */
@Composable
fun FireSetupBar(
    pal: FirePal,
    hints: List<FireHint>,
    modifier: Modifier = Modifier,
    start: Dp = FireSpec.EDGE + FireSetupSpec.PANEL_WIDTH + FireSetupSpec.WORDS,
    side: Dp = 28.dp,
    buttons: @Composable RowScope.() -> Unit,
) {
    Layout(
        contents = listOf<@Composable () -> Unit>(
            { Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, content = buttons) },
            { FireHintRow(hints, orNone = true) { FireHintItem(it, pal) } },
        ),
        modifier = modifier.fillMaxWidth().height(FireSpec.BAR).fireBarBand(pal, LocalFireBand.current),
    ) { (left, right), c ->
        val edge = side.roundToPx()
        val height = c.maxHeight
        val b = left.map { it.measure(Constraints(maxWidth = (c.maxWidth - 2 * edge).coerceAtLeast(0), maxHeight = height)) }
        val width = b.maxOfOrNull { it.width } ?: 0
        val x = minOf(start.roundToPx(), c.maxWidth - edge - width)
        val room = c.maxWidth - x - width - 20.dp.roundToPx() - edge
        val h = if (room <= 0) emptyList() else right.map { it.measure(Constraints(maxWidth = room, maxHeight = height)) }
        layout(c.maxWidth, height) {
            b.forEach { it.place(x, (height - it.height) / 2) }
            h.forEach { it.place(c.maxWidth - edge - it.width, (height - it.height) / 2) }
        }
    }
}

/** "STEP 2 OF 5"; with [pages] inside the step also where the player is in them: "STEP 3 OF 5 · 1 OF 2". */
fun fireSetupCount(step: Int, steps: Int, page: Int = 0, pages: Int = 1): String =
    "STEP ${step + 1} OF $steps" + if (pages > 1) "  \u00B7  ${page + 1} OF $pages" else ""

/** The words of a step's forward button: "Skip" while a step that can be skipped still has tasks to do, else "Next". */
fun fireSetupNext(skippable: Boolean, allDone: Boolean): String = if (skippable && !allDone) "Skip" else "Next"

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
