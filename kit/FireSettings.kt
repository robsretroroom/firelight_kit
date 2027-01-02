package app.hearth.firelight

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Firelight kit: the pages behind the settings cards, and the licences. Same file in every app, see
// FireSpec.kt. Header as Hearth's: a back button (a focus stop through the app's backModifier), the page's name in the serif and "Settings" beside it; the
// clock and battery at the right when the app shows them (headerRight: FireStatus; Ember keeps Android's status bar and
// shows none). Under it the pages as tabs with L1 and R1 (all of the app's own, a line, then Look and sound, Controls,
// System). Left: the settings in a glass panel, grouped under small
// capitals. Right: "About this setting", what the focused row does. A lit ember on a row is on or ready (update ready,
// connected); a coal is off or missing (not allowed, no emulator). Bar: Search settings; A Select, B Back, L1/R1 Page.

/** The pages as tabs: all of the app's own, a line, then the shared three. */
fun fireSettingsTabs(own: List<FireCardSpec>, shared: List<FireCardSpec> = FireSettingsBottomRow): List<FireTab> =
    own.map { FireTab(it.title) } + FireTab("", separator = true) + shared.map { FireTab(it.title) }

/** The index of a page in [fireSettingsTabs]: the line counts as an entry. [own] is how many pages the app has itself. */
fun fireSettingsTabIndex(page: Int, own: Int = 3): Int = if (page < own) page else page + 1

@Composable
fun FireSettingsPage(
    app: FireApp,
    appName: String,
    pageName: String,
    tabs: List<FireTab>,
    activeTab: Int,
    pal: FirePal,
    modifier: Modifier = Modifier,
    side: Dp = 28.dp,
    animate: Boolean = true,
    headerRight: @Composable () -> Unit = {},
    barLeft: @Composable RowScope.() -> Unit = {},
    hints: List<FireHint> = listOf(FireHint("L1/R1", "Page"), FireHint("A", "Select"), FireHint("B", "Back")),
    tabModifier: (Int) -> Modifier = { Modifier },
    /** The back button at the left of the header: a focus stop as in Hearth; the app puts its focus handling in
     *  [backModifier] and passes [backFocused]. */
    onBack: (() -> Unit)? = null,
    backFocused: Boolean = false,
    backModifier: Modifier = Modifier,
    /** The list's scroll position, so the app can scroll it to its ends ([FireScrollEnds]). */
    listState: ScrollState = rememberScrollState(),
    /** The L1 and R1 badges beside the tabs: only while the button hints show ([fireShowsHints]). */
    keys: Boolean = true,
    /** Taps on the L1 and R1 badges beside the tabs. */
    onL1: (() -> Unit)? = null,
    onR1: (() -> Unit)? = null,
    /** Whether the bottom bar is drawn. False gives its height to the content, where it would hold nothing: no hints and no touch buttons. */
    bar: Boolean = true,
    /** The panel at the right, usually a FireAboutPanel; null on narrow screens. */
    about: (@Composable () -> Unit)?,
    rows: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        FireHeader(side = side, right = { headerRight() }) { FireScreenTitle(pageName, pal, sub = "Settings", onBack = onBack, backFocused = backFocused, backModifier = backModifier, animate = animate) }
        FireTabs(tabs, activeTab, pal, Modifier.padding(start = side, end = side, bottom = 6.dp), focused = false, keys = keys, animate = animate, tabModifier = tabModifier, onL1 = onL1, onR1 = onR1, scrolls = true)
        Row(Modifier.weight(1f).padding(start = side, end = side, top = 6.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(FireSpec.GAP)) {
            Column(
                Modifier.weight(1f).fillMaxHeight().fireGlass(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(8.dp)
                    .fireListFade(listState).verticalScroll(listState),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                content = rows,
            )
            about?.invoke()
        }
        if (bar) FireBottomBar(pal, hints, side = side, left = barLeft)
    }
}

/**
 * The soft ends of a list that scrolls inside a panel: where more of it lies above or below, its edge fades out over
 * [reach] instead of being cut hard. At the very top or bottom nothing fades.
 */
fun Modifier.fireListFade(state: ScrollState, reach: Dp = FireSpec.LIST_FADE): Modifier = this.fireEdgeFade(
    above = { state.value },
    below = { state.maxValue - state.value },
    reach = reach,
)

/** The same for a list that only draws what is on screen (LazyColumn). */
fun Modifier.fireListFade(state: LazyListState, reach: Dp = FireSpec.LIST_FADE): Modifier = this.fireEdgeFade(
    above = { if (state.firstVisibleItemIndex > 0) FAR else state.firstVisibleItemScrollOffset },
    below = {
        val i = state.layoutInfo
        val last = i.visibleItemsInfo.lastOrNull()
        if (last == null) 0 else if (last.index < i.totalItemsCount - 1) FAR else maxOf(0, last.offset + last.size + i.afterContentPadding - i.viewportEndOffset)
    },
    reach = reach,
)

/** The same for a grid that only draws what is on screen (LazyVerticalGrid). */
fun Modifier.fireListFade(state: LazyGridState, reach: Dp = FireSpec.LIST_FADE): Modifier = this.fireEdgeFade(
    above = { if (state.firstVisibleItemIndex > 0) FAR else state.firstVisibleItemScrollOffset },
    below = {
        val i = state.layoutInfo
        val seen = i.visibleItemsInfo
        if (seen.isEmpty()) 0 else if (seen.last().index < i.totalItemsCount - 1) FAR else maxOf(0, seen.maxOf { it.offset.y + it.size.height } + i.afterContentPadding - i.viewportEndOffset)
    },
    reach = reach,
)

/** More of a list than any fade reaches, in pixels. */
private const val FAR = 100_000

/**
 * How far a list has to scroll (below 0: back) so that the row with the focus keeps [air] free above and below it, usually
 * [FireSpec.LIST_AIR]: then it stands clear of the soft edge. The row is [size] high and starts [offset] below the list's upper edge, the
 * list shows [room]; all in the same unit. A row too high for that stands in the middle, one higher than the list at its start.
 * Only the sum: each app keeps its own way of following the focus and asks this for the distance.
 */
fun fireAirScroll(offset: Float, size: Float, room: Float, air: Float): Float = when {
    size > room -> offset
    size + 2 * air > room -> offset - (room - size) / 2
    offset < air -> offset - air
    offset + size > room - air -> offset + size - (room - air)
    else -> 0f
}

/**
 * A group's name above its rows, in small capitals. [lock]: Hearth sets what stands under it, and there is no row to put the
 * lock on (the accent colours).
 */
@Composable
fun FireSettingGroup(label: String, pal: FirePal, lock: Boolean = false) {
    if (!lock) {
        BasicText(label.uppercase(), Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 4.dp), style = fireCaps(pal.sub))
        return
    }
    Row(
        Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label.uppercase(), style = fireCaps(pal.sub))
        FireIcon(FireIcons.lock, pal.sub, size = 14.dp)
    }
}

/** The small lock of a row that Hearth sets. The line under the title says so in words, so it has no label of its own. */
@Composable
private fun FireLock(pal: FirePal, focused: Boolean, animate: Boolean) =
    FireIcon(FireIcons.lock, fireInk(focused, pal.onFocusSub, pal.sub, animate), size = 18.dp)

/**
 * One setting: its name, a line under it, and at the right [right] (FireSettingValue, FireSwitch, FireSwatches,
 * FireSettingBar). [ember]: a lit ember (on, ready, connected), a coal (off, not allowed, missing), or none. Dense focus.
 * The right part reads [focused] to turn dark on the cream.
 * [locked]: a row that can't be changed here ("Set in Hearth"): a focus stop on which A does nothing. Without the focus it is
 * greyed; with it everything stands at full strength, so it can be read. [lock]: the small lock at its right end, only for what
 * Hearth sets; false where a row is locked for another reason ("No SD card found"). A row that is only read is not locked.
 * [onLockedTap]: what a tap on a locked row says ("Hearth sets this. See Settings, Hearth"); without it a tap does nothing. Only a finger gets it: A does nothing on such a row.
 * [shown]: the row whose content stands beside the list while the focus is elsewhere: a quiet fill, as the open tab's.
 * [mark]: the logo of the app this row leads to ("Connect Hearth"), in the colour of an icon, also where the other rows have none.
 * [download]: what the row stands for is being downloaded (an update): the percentage takes the place of [right], with the
 * bar under it ([FireDownloading]).
 */
@Composable
fun FireSettingRow(
    title: String,
    pal: FirePal,
    focused: Boolean,
    modifier: Modifier = Modifier,
    sub: String? = null,
    ember: Boolean? = null,
    animate: Boolean = true,
    locked: Boolean = false,
    onTap: (() -> Unit)? = null,
    shown: Boolean = false,
    download: FireDownload? = null,
    lock: Boolean = locked,
    mark: FireApp? = null,
    onLockedTap: (() -> Unit)? = null,
    right: @Composable RowScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(FireSpec.ROW_RADIUS)
    val grey = if (locked && !focused) Modifier.alpha(FireSpec.LOCKED_ALPHA) else Modifier
    Row(
        modifier
            .fillMaxWidth()
            // as Hearth's own rows: 52, and 54 with a line under the title
            .heightIn(min = 52.dp)
            .fireFocus(focused, FireFocusKind.Dense, FireSpec.ROW_RADIUS, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, if (shown) Modifier.background(pal.text.copy(alpha = 0.14f), shape) else Modifier)
            .fireTap(title, if (locked) (onLockedTap ?: {}) else onTap)
            .padding(horizontal = 18.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (ember != null) FireEmberDot(ember, pal, grey)
        if (mark != null) Box(grey) { FireMark(mark, pal.markAsIcon(fireInk(focused, pal.onFocusAccent, pal.text, animate)), 20.dp, label = null) }
        if (download != null) {
            FireDownloading(download.progress, pal, focused, Modifier.weight(1f).then(grey), animate) { SettingWords(title, sub, pal, focused, animate) }
        } else {
            SettingWords(title, sub, pal, focused, animate, Modifier.weight(1f).then(grey))
            Row(grey, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                right()
                if (lock) FireLock(pal, focused, animate)
            }
        }
    }
}

/** A setting's name and the line under it. On a narrow screen a long name takes a second line; on a wide one it is cut, and scrolls by while its row has the focus. */
@Composable
private fun SettingWords(title: String, sub: String?, pal: FirePal, focused: Boolean, animate: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        BasicText(title, if (fireNarrow()) Modifier else Modifier.fireLongName(focused, animate), style = fireText(FireType.ROW, fireInk(focused, pal.onFocus, pal.text, animate), FontWeight.SemiBold), maxLines = if (fireNarrow()) 2 else 1, overflow = TextOverflow.Ellipsis)
        if (sub != null) BasicText(sub, style = fireText(FireType.SMALL, fireInk(focused, pal.onFocusSub, pal.sub, animate)), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The ends of a list: when the first focus stop of a list gets the focus, the list scrolls to its very top, and the last
 * one to its very bottom, so a heading, preview or note beyond them is seen too. Call it inside each row with that row's
 * [focused]; [first] and [last] say whether it is the list's first or last focus stop. Without animations it jumps.
 */
@Composable
fun FireScrollEnds(focused: Boolean, first: Boolean, last: Boolean, state: ScrollState, animate: Boolean = true) {
    LaunchedEffect(focused, first, last) {
        if (!focused) return@LaunchedEffect
        if (first) { if (animate) state.animateScrollTo(0) else state.scrollTo(0) }
        else if (last) { if (animate) state.animateScrollTo(state.maxValue) else state.scrollTo(state.maxValue) }
    }
}

/** [FireScrollEnds] for a lazy list. */
@Composable
fun FireScrollEnds(focused: Boolean, first: Boolean, last: Boolean, state: LazyListState, animate: Boolean = true) {
    LaunchedEffect(focused, first, last) {
        if (!focused) return@LaunchedEffect
        if (first) { if (animate) state.animateScrollToItem(0) else state.scrollToItem(0) }
        else if (last) {
            val end = (state.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
            if (animate) state.animateScrollToItem(end) else state.scrollToItem(end)
            if (animate) state.animateScrollBy(100_000f) else state.scrollBy(100_000f)
        }
    }
}

/**
 * What a setting is set to, with › when it opens a choice. [ember] stands right before the word: lit for something the player
 * entered that is in use now (an API key: "Set"). Without it ("Not set", "Not accepted") there is no ember at all.
 */
@Composable
fun FireSettingValue(text: String, pal: FirePal, focused: Boolean, opens: Boolean = true, animate: Boolean = true, ember: Boolean? = null) {
    if (ember != null) FireEmberDot(ember, pal)
    val c = fireInk(focused, pal.onFocusSub, pal.sub, animate)
    if (text.isNotEmpty()) BasicText(text, style = fireText(FireType.BODY, c), maxLines = 1)
    if (opens) BasicText("\u203A", style = fireText(FireType.ARROW, c))
}

/** The accent colours to choose from; the chosen one ringed. */
@Composable
fun FireSwatches(colors: List<Color>, active: Int, pal: FirePal) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        colors.forEachIndexed { i, c ->
            Box(
                Modifier.size(22.dp).clip(RoundedCornerShape(50)).background(c)
                    .then(if (i == active) Modifier.border(2.dp, pal.onFocus, RoundedCornerShape(50)) else Modifier),
            )
        }
    }
}

/** A value on a bar (Background blur 15, Vibration 60%). */
@Composable
fun FireSettingBar(fraction: Float, label: String, pal: FirePal, focused: Boolean, animate: Boolean = true) {
    FireBarTrack(fraction, pal, if (focused) pal.onFocusSub.copy(alpha = 0.25f) else pal.text.copy(alpha = 0.16f), Modifier.width(160.dp))
    BasicText(label, Modifier.width(40.dp), style = fireText(FireType.VALUE, fireInk(focused, pal.onFocusSub, pal.sub, animate), FontWeight.SemiBold).copy(textAlign = androidx.compose.ui.text.style.TextAlign.End), maxLines = 1)
}

/** "About this setting": what the focused row does, and sometimes its main button ([extra]). 244 wide in every app; a text that doesn't fit gets shorter. */
@Composable
fun FireAboutPanel(
    title: String,
    text: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    /** Solid over a game (Cauldron's pages in the game); glass over the app's own screens. */
    solid: Boolean = false,
    width: Dp = FIRE_ABOUT_WIDTH,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(FireSpec.TILE_RADIUS)
    val own = LocalDensity.current
    val measurer = rememberTextMeasurer(8)
    val styles = listOf(fireCaps(pal.sub), fireTitle(FireType.CARD_TITLE, pal.text), fireText(FireType.BODY, pal.sub).copy(lineHeight = 24.sp))
    val texts = listOf(FIRE_ABOUT_HEAD, title, text)
    SubcomposeLayout(
        modifier.width(width).fillMaxHeight().then(if (solid) Modifier.fireSolid(pal, shape) else Modifier.fireGlass(pal, shape)).padding(24.dp),
    ) { c ->
        val gap = 10.dp.roundToPx()
        val loose = Constraints(maxWidth = c.maxWidth)
        val under = if (extra == null) null else subcompose("extra") { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { extra() } }.map { it.measure(loose) }
        val room = if (c.hasBoundedHeight) c.maxHeight - (under?.sumOf { it.height + gap } ?: 0) else Int.MAX_VALUE
        // the largest letters up to the device's own with which everything can be read, never smaller than the app's normal ones
        fun fits(d: Density): Boolean {
            val high = texts.indices.sumOf { i -> measurer.measure(AnnotatedString(texts[i]), styles[i], constraints = loose, density = d).size.height } + 2 * gap
            val words = title.split(' ', '\n').all { w -> measurer.measure(AnnotatedString(w), styles[1], softWrap = false, maxLines = 1, density = d).size.width <= c.maxWidth }
            return high <= room && words
        }
        var d: Density = own
        var fits = fits(d)
        while (!fits && d.fontScale > 1f) {
            d = Density(own.density, (d.fontScale - 0.05f).coerceAtLeast(1f))
            fits = fits(d)
        }
        if (!fits) FireAboutFit.cut?.invoke(title, text)
        val words = subcompose("words") {
            CompositionLocalProvider(LocalDensity provides d) {
                Column(verticalArrangement = Arrangement.spacedBy(with(own) { gap.toDp() })) { texts.forEachIndexed { i, t -> BasicText(t, style = styles[i]) } }
            }
        }.map { it.measure(if (c.hasBoundedHeight) loose.copy(maxHeight = room.coerceAtLeast(0)) else loose) }
        layout(c.maxWidth, if (c.hasBoundedHeight) c.maxHeight else words.sumOf { it.height } + (under?.sumOf { it.height + gap } ?: 0)) {
            words.forEach { it.place(0, 0) }
            var y = words.sumOf { it.height } + gap
            // after the words for a screen reader and the tests too
            under?.forEach { it.place(0, y, zIndex = 1f); y += it.height + gap }
        }
    }
}

private const val FIRE_ABOUT_HEAD = "ABOUT THIS SETTING"

/** For the apps' tests: [cut] is called with the title and the text of every "About this setting" that doesn't fit its panel. */
object FireAboutFit { @Volatile var cut: ((title: String, text: String) -> Unit)? = null }

/** How wide "About this setting" is, see [FireAboutPanel]. */
val FIRE_ABOUT_WIDTH = 244.dp

/** From this width a licence's text stands beside the list, else on a page of its own. */
val FIRE_LICENCES_WIDE = 760.dp

/** One licence: what it covers and which licence it is. */
data class FireLicence(val name: String, val licence: String, val owner: String, val text: String)

/**
 * The licences page: the list at the left, the full text of the focused one at the right (solid, so long text reads
 * well). [focused] is the focused licence; [rowModifier] wires the app's focus. [textScroll] is the app's: L1 and R1
 * scroll the text with it (the app moves it, the kit only shows it). [sub] is the line beside the title; [onBack], where
 * the app passes it, puts a back button before the title for a finger (it never takes the controller's focus).
 *
 * [narrow]: there is no room for both, so only the list stands here. A (or a tap) on a row then opens its text on a page of its
 * own, [FireLicencePage], and the app gives the hints for it: A Open and B Back in place of L1/R1 Scroll.
 */
@Composable
fun FireLicences(
    app: FireApp,
    licences: List<FireLicence>,
    focused: Int,
    pal: FirePal,
    modifier: Modifier = Modifier,
    side: Dp = 28.dp,
    animate: Boolean = true,
    headerRight: @Composable () -> Unit = {},
    rowModifier: (Int) -> Modifier = { Modifier },
    hints: List<FireHint> = listOf(FireHint("L1/R1", "Scroll"), FireHint("A", "Open"), FireHint("B", "Back")),
    sub: String = "Settings",
    textScroll: ScrollState = rememberScrollState(),
    onBack: (() -> Unit)? = null,
    /** The back button for a finger only unless the app makes it a focus stop, as on its settings pages: then pass its
     *  focus handling here and [backFocused]. */
    backFocused: Boolean = false,
    backModifier: Modifier = Modifier.focusProperties { canFocus = false },
    /** Whether the list has the focus. Without it (the focus is on the back button) the row of the shown licence is quiet. */
    listFocused: Boolean = !backFocused,
    /** Whether the bottom bar is drawn. False gives its height to the content, where it would hold nothing: no hints and no touch buttons. */
    bar: Boolean = true,
    narrow: Boolean = fireScreenWidth() < FIRE_LICENCES_WIDE,
) {
    val listScroll = rememberScrollState()
    Column(modifier.fillMaxSize()) {
        FireHeader(side = side, right = { headerRight() }) {
            FireScreenTitle("Licences", pal, sub = sub, onBack = onBack, backFocused = backFocused, backModifier = backModifier, animate = animate)
        }
        Row(Modifier.weight(1f).padding(start = side, end = side, top = 6.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(FireSpec.GAP)) {
            Column(
                Modifier.weight(1f).fillMaxHeight().fireGlass(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(8.dp).fireListFade(listScroll).verticalScroll(listScroll),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                licences.forEachIndexed { i, l ->
                    val on = i == focused && listFocused
                    FireSettingRow(l.name, pal, on, rowModifier(i), sub = l.licence, animate = animate, shown = i == focused && !narrow) { FireSettingValue("", pal, on) }
                }
            }
            val l = licences.getOrNull(focused)
            if (l != null && !narrow) {
                Column(
                    Modifier.width(520.dp).fillMaxHeight().fireSolid(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BasicText(l.name, style = fireTitle(FireType.CARD_TITLE, pal.text))
                    BasicText(l.owner, style = fireText(FireType.SMALL, pal.sub))
                    BasicText(remember(l.text) { fireLicenceText(l.text) }, Modifier.weight(1f).fireListFade(textScroll).verticalScroll(textScroll), style = fireText(FireType.LICENCE, pal.text.copy(alpha = 0.92f), FontWeight.Normal).copy(lineHeight = 23.sp))
                }
            }
        }
        if (bar) FireBottomBar(pal, hints, side = side)
    }
}

/**
 * One licence on a page of its own, where [FireLicences] is narrow: its name, its owner and the whole text. [textScroll] is the app's:
 * the D-pad, L1 and R1 scroll with it. [onBack], [backFocused] and [backModifier] as in [FireLicences]; the button is the only focus stop.
 */
@Composable
fun FireLicencePage(
    licence: FireLicence,
    pal: FirePal,
    modifier: Modifier = Modifier,
    side: Dp = 16.dp,
    animate: Boolean = true,
    headerRight: @Composable () -> Unit = {},
    hints: List<FireHint> = listOf(FireHint("L1/R1", "Scroll"), FireHint("B", "Back")),
    textScroll: ScrollState = rememberScrollState(),
    onBack: (() -> Unit)? = null,
    backFocused: Boolean = false,
    backModifier: Modifier = Modifier.focusProperties { canFocus = false },
    bar: Boolean = true,
    /** As in [FireLicences]: beside the title, and left out where it doesn't fit. */
    sub: String = "Settings",
) {
    Column(modifier.fillMaxSize()) {
        FireHeader(side = side, right = { headerRight() }) {
            FireScreenTitle("Licences", pal, sub = sub, onBack = onBack, backFocused = backFocused, backModifier = backModifier, animate = animate)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(start = side, end = side, top = 6.dp, bottom = 12.dp).fireSolid(pal, RoundedCornerShape(FireSpec.TILE_RADIUS)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicText(licence.name, style = fireTitle(FireType.CARD_TITLE, pal.text))
            BasicText(licence.owner, style = fireText(FireType.SMALL, pal.sub))
            BasicText(remember(licence.text) { fireLicenceText(licence.text) }, Modifier.weight(1f).fireListFade(textScroll).verticalScroll(textScroll), style = fireText(FireType.LICENCE, pal.text.copy(alpha = 0.92f), FontWeight.Normal).copy(lineHeight = 23.sp))
        }
        if (bar) FireBottomBar(pal, hints, side = side)
    }
}
