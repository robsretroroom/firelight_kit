package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer

// Firelight kit: settings as cards, the first page of Settings in every app. Same file in every
// app, see FireSpec.kt. First what the app does (its own cards, as many as it has), then the same three in every app.
// A card opens its pages; L1 and R1 switch between them. Sounds, vibration and animations are under Look and sound.

/** One settings card: [icon] from FireIcons, a serif title, what is inside, and an optional [badge] with a lit ember ("Update"). */
/**
 * One settings card. [mark], where the app passes it, shows that app's own logo ([FireMark]) in place of the line
 * [icon], as on the "Hearth" card of the other apps, in the icons' colour ([markAsIcon]). [logo] draws the logo of an
 * app the kit doesn't know, 28 high, with the palette it is given (the same).
 */
data class FireCardSpec(val icon: List<String>, val title: String, val sub: String, val badge: String? = null, val mark: FireApp? = null, val logo: (@Composable (FirePal) -> Unit)? = null)

/** The shared three, the same in every app. Their lines fit on one line of a card held sideways; an app whose pages
 *  hold other things passes its own (FireSettingsHome's shared). */
val FireSettingsBottomRow = listOf(
    FireCardSpec(FireIcons.theme, "Look and sound", "Theme, accent, sounds"),
    FireCardSpec(FireIcons.pad, "Controls", "Buttons, controllers"),
    FireCardSpec(FireIcons.system, "System", "Updates, licences, about"),
)

/** A card narrower than this (two side by side on a phone held upright) has less room inside and a smaller title, so the whole name fits. */
private val NARROW_CARD = 220.dp

@Composable
fun FireCard(spec: FireCardSpec, pal: FirePal, focused: Boolean, modifier: Modifier = Modifier, animate: Boolean = true, onTap: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(FireSpec.TILE_RADIUS)
    BoxWithConstraints(
        modifier
            .fireFocus(focused, FireFocusKind.Grow, FireSpec.TILE_RADIUS, pal, animate)
            .clip(shape)
            .fireFocusFill(focused, pal, shape, animate, Modifier.fireGlass(pal, shape))
            .fireTap(spec.title, onTap),
    ) {
        val narrow = maxWidth < NARROW_CARD
        val room = if (narrow) 16.dp else 22.dp
        // a name that doesn't fit takes a second line, and so does the line under it: the card is as high as they need ([fireCardHeight])
        Column(Modifier.fillMaxSize().padding(room), verticalArrangement = Arrangement.SpaceBetween) {
            val ink = fireInk(focused, pal.onFocusAccent, pal.text, animate)
            if (spec.logo != null) spec.logo.invoke(pal.markAsIcon(ink))
            else if (spec.mark != null) FireMark(spec.mark, pal.markAsIcon(ink), 28.dp, label = null)
            else FireIcon(spec.icon, ink, size = 28.dp)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(
                    spec.title, style = fireTitle(if (narrow) FireType.CARD_TITLE_NARROW else FireType.CARD_TITLE, fireInk(focused, pal.onFocus, pal.text, animate)),
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                BasicText(spec.sub, style = fireText(FireType.BODY, fireInk(focused, pal.onFocusSub, pal.sub, animate)), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        if (spec.badge != null) {
            Row(Modifier.align(Alignment.TopEnd).padding(room), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                FireEmberDot(true, pal, size = 7.dp)
                BasicText(spec.badge, style = fireText(FireType.CAPS, fireInk(focused, pal.onFocusSub, pal.sub, animate), FontWeight.SemiBold), maxLines = 1)
            }
        }
    }
}

/**
 * How high the cards of a page are, all of them the same: [FireSettingsHomeSpec.CARD_HEIGHT], and more only where the words of one of them need it (Android's large letters), so
 * nothing is ever cut. [width] is one card's. [FireSettingsHome] does it by itself; an app with a grid of its own takes it for its rows, and for its own way of scrolling.
 */
@Composable
fun fireCardHeight(cards: List<FireCardSpec>, width: Dp): Dp {
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    val narrow = width < NARROW_CARD
    val pad = if (narrow) 16.dp else 22.dp
    val title = fireTitle(if (narrow) FireType.CARD_TITLE_NARROW else FireType.CARD_TITLE, Color.Unspecified)
    val sub = fireText(FireType.BODY, Color.Unspecified)
    return remember(cards.map { it.title to it.sub }, width, density, title, sub, measure) {
        with(density) {
            val room = Constraints(maxWidth = (width - pad * 2).roundToPx().coerceAtLeast(1))
            val words = cards.maxOfOrNull { measure.measure(it.title, title, maxLines = 2, constraints = room).size.height + measure.measure(it.sub, sub, maxLines = 2, constraints = room).size.height } ?: 0
            maxOf(FireSettingsHomeSpec.CARD_HEIGHT, pad * 2 + 28.dp + CARD_AIR + 6.dp + (words + 1).toDp())
        }
    }
}

/** At least this much between a card's icon and its name. */
private val CARD_AIR = 4.dp

/** Sizes of the first page of Settings, as Hearth's. */
object FireSettingsHomeSpec {
    /** From this width the cards stand three in a row, else two. */
    val WIDE = 800.dp
    val CARD_HEIGHT = 138.dp
    /** Below this width everything stands 16 from the sides, else 28 (Hearth's compact screens: phones held upright, 4:3 handhelds). */
    val COMPACT = 640.dp
}

/**
 * The first page of Settings, as Hearth's: the back button and "Settings" in the header (clock and battery through
 * headerRight), then every card in a grid that scrolls: the app's own pages ([topRow], as many as it has) first, then
 * the shared three (Look and sound, Controls, System). Three columns from 800 wide, else two; each card
 * [FireSettingsHomeSpec.CARD_HEIGHT] high, or more with large letters ([fireCardHeight]). [focusedCard] counts the cards in that order (-1: none); [cardModifier] is
 * where the app puts its own focus handling for each card.
 */
@Composable
fun FireSettingsHome(
    app: FireApp,
    appName: String,
    topRow: List<FireCardSpec>,
    pal: FirePal,
    focusedCard: Int,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    headerRight: @Composable () -> Unit = {},
    barLeft: @Composable () -> Unit = {},
    hints: List<FireHint> = listOf(FireHint("L1/R1", "Page"), FireHint("A", "Open"), FireHint("B", "Back")),
    cardModifier: (Int) -> Modifier = { Modifier },
    onCard: ((Int) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    backFocused: Boolean = false,
    backModifier: Modifier = Modifier,
    /** The grid's scroll position, so the app can keep a focused card in view or scroll to the ends. */
    gridState: androidx.compose.foundation.ScrollState? = null,
    /** The shared three, with the app's own lines under their titles where the kit's don't fit it. */
    shared: List<FireCardSpec> = FireSettingsBottomRow,
    /** Whether the bottom bar is drawn. False gives its height to the content, where it would hold nothing: no hints and no touch buttons. */
    bar: Boolean = true,
) {
    val cards = topRow + shared
    BoxWithConstraints(modifier.fillMaxSize()) {
        val columns = if (maxWidth >= FireSettingsHomeSpec.WIDE) 3 else 2
        val side = if (maxWidth < FireSettingsHomeSpec.COMPACT) 16.dp else 28.dp
        val high = fireCardHeight(cards, (maxWidth - side * 2 - FireSpec.GAP * (columns - 1)) / columns)
        Column(Modifier.fillMaxSize()) {
            FireHeader(side = side, right = { headerRight() }) { FireScreenTitle("Settings", pal, onBack = onBack, backFocused = backFocused, backModifier = backModifier, animate = animate) }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    // above a bar without a band the cards fade out, as every list there (the guide, "Screen layout", 3)
                    Modifier.fillMaxSize().then(if (LocalFireBand.current) Modifier else Modifier.fireBarFade()).verticalScroll(gridState ?: rememberScrollState()).padding(horizontal = side).padding(top = FireSpec.EDGE, bottom = FireSpec.EDGE),
                    verticalArrangement = Arrangement.spacedBy(FireSpec.GAP),
                ) {
                    cards.chunked(columns).forEachIndexed { r, row ->
                        Row(Modifier.fillMaxWidth().height(high), horizontalArrangement = Arrangement.spacedBy(FireSpec.GAP)) {
                            row.forEachIndexed { c, spec ->
                                val i = r * columns + c
                                FireCard(spec, pal, focusedCard == i, cardModifier(i).weight(1f).fillMaxSize(), animate, onCard?.let { { it(i) } })
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            if (bar) FireBottomBar(pal, hints, side = side, left = { barLeft() })
        }
    }
}
