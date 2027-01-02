package app.hearth.firelight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

// Firelight kit: dialogs and the dimmed layer behind them. Same file in every app, see FireSpec.kt.
// A dialog is solid everywhere. Buttons go at the bottom right: Cancel first, then the main action (FireButtonStyle.Accent).
// B always cancels. Focus starts on the main action, and on Cancel when the action deletes something; the app sets it.

object FireDialogSpec {
    /** Hearth's widths: most dialogs 520; long texts and choices with long rows 640; the cover picker 720. */
    val MAX_WIDTH = 520.dp
    val WIDE = 640.dp
    val COVER = 720.dp
    val PADDING = 22.dp
    val BUTTON_GAP = 12.dp
}

/**
 * The dimmed layer behind dialogs, menus and tours: dark on Dark and AMOLED, light on Light. [content] is laid out on
 * it, centred.
 *
 * Never put the click that closes a dialog or menu on this layer when the dialog or menu is inside it, nor on any box
 * around [FireDialogCard] or [FireMenuPanel]: both set a paneTitle, and Compose then crashes ("merge function called on
 * unmergeable property PaneTitle"). Put the clickable dimmed layer behind the panel as a box of its own:
 *
 *     Box(Modifier.fillMaxSize()) {
 *         FireScrim(pal, Modifier.clickable(onClick = close))   // its own box, nothing inside
 *         FireDialogCard(…, Modifier.align(Alignment.Center))   // beside it, not in it
 *     }
 */
@Composable
fun FireScrim(pal: FirePal, modifier: Modifier = Modifier, light: Boolean = false, content: @Composable BoxScope.() -> Unit = {}) {
    // [light]: about half as dim, behind a small menu that opens beside its item (a game's menu), as Hearth's
    val c = if (light) pal.scrim.copy(alpha = pal.scrim.alpha * 0.55f) else pal.scrim
    // in FireOverlays it comes and goes with what stands over it
    if (LocalFireMove.current == null) Box(modifier.fillMaxSize().background(c), contentAlignment = Alignment.Center, content = content)
    else Box(modifier.fillMaxSize().dims(null) { part -> drawRect(c.copy(alpha = c.alpha * part)) }, contentAlignment = Alignment.Center, content = content)
}

/**
 * The one dialog card, as Hearth's: at most [maxWidth] wide ([FireDialogSpec]), never taller than the screen. The buttons always
 * keep their full height; what stands above them gives way, so a list in [content] scrolls inside, with `Modifier.weight(1f, fill = false)`,
 * fireListFade and its scroll, never with a guessed height. A long [text] without [content] scrolls by itself. 22 of padding, the title 24 in the serif. Pickers put FireRows in [content]; sliders and text fields go
 * there too. [buttonsTop] is the space above the buttons; each dialog may set its own.
 */
@Composable
fun FireDialogCard(
    title: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    text: String? = null,
    maxWidth: Dp = FireDialogSpec.MAX_WIDTH,
    buttonsTop: Dp = 24.dp,
    /** True for a window that only offers a list to choose one thing from, as "Sort by": glass with "See-through menus" ([fireFloat]). Every other window stays solid. [overContent]: over a game or a web page. */
    glass: Boolean = false,
    overContent: Boolean = false,
    animate: Boolean = true,
    /** In place of the title and [text], where a window has more at its top ([FireShareCard]); [title] is then only read out. */
    top: (@Composable ColumnScope.() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
    /** Null for a window without any: choosing closes it, and so do B, Back and a tap beside it ([FireViewWindow]). */
    buttons: (@Composable RowScope.() -> Unit)?,
) {
    val screenH = LocalConfiguration.current.screenHeightDp.dp
    Column(
        modifier
            .padding(FireSpec.EDGE)
            .widthIn(max = maxWidth)
            .heightIn(max = screenH - 16.dp)
            .then(
                if (glass) Modifier.fireFloat(pal, RoundedCornerShape(FireSpec.CARD_RADIUS), overContent, animate, comes = FireCome.Window, radius = FireSpec.CARD_RADIUS)
                else Modifier.fireComes(FireCome.Window, FireSpec.CARD_RADIUS).fireSolid(pal, RoundedCornerShape(FireSpec.CARD_RADIUS)),
            )
            .semantics { paneTitle = title }
            .padding(FireDialogSpec.PADDING),
    ) {
        // measured after the buttons: it gets what they leave
        Column(Modifier.fillMaxWidth().weight(1f, fill = false)) {
            if (top != null) top() else BasicText(title, style = fireTitle(FireType.DIALOG_TITLE, pal.text), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (text != null && top == null) {
                Spacer(Modifier.height(10.dp))
                val scroll = rememberScrollState()
                BasicText(text, if (content == null) Modifier.weight(1f, fill = false).fireListFade(scroll).verticalScroll(scroll) else Modifier, style = fireText(FireType.BODY, pal.sub))
            }
            if (content != null) {
                Spacer(Modifier.height(16.dp))
                content()
            }
        }
        if (buttons != null) Row(
            Modifier.fillMaxWidth().padding(top = buttonsTop),
            horizontalArrangement = Arrangement.spacedBy(FireDialogSpec.BUTTON_GAP, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            content = buttons,
        )
    }
}
