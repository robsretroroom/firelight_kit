package app.hearth.firelight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Firelight kit, since kit 37: how the games of a library are shown, and the window that changes it (Hearth, Cauldron, Skewer).
// Same file in every app, see FireSpec.kt.

/** The views of a library, in the order the window shows them: the same words and icons in every app. [Cards] is only Hearth's. */
enum class FireView(val title: String, val line: String, val icon: List<String>) {
    Grid("Grid", "Covers with their names", FireIcons.grid),
    List("List", "One line for each game", FireIcons.rows),
    Showcase("Showcase", "One row of covers over the game's picture", FireIcons.showcase),
    Cards("Cards", "One large cover with its details", FireIcons.cards),
}

/**
 * The window "View": a row for each of [views], a lit ember on [now] and coals on the others. It has no buttons: choosing closes it, and
 * so do B, Back and a tap beside it. The focus starts on [now]; [focused] is the row that has it, [rowModifier] takes the app's focus.
 * [lines] false for lists that aren't games (Hearth's platforms and apps), whose words would be wrong.
 */
@Composable
fun FireViewWindow(
    views: kotlin.collections.List<FireView>,
    now: FireView,
    focused: Int?,
    pal: FirePal,
    modifier: Modifier = Modifier,
    lines: Boolean = true,
    animate: Boolean = true,
    rowModifier: (Int) -> Modifier = { Modifier },
    onPick: ((FireView) -> Unit)? = null,
) {
    FireDialogCard("View", pal, modifier, glass = true, animate = animate, content = {
        val scroll = rememberScrollState()
        Column(Modifier.weight(1f, fill = false).fireListFade(scroll).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            views.forEachIndexed { i, v ->
                FireRow(v.title, pal, focused == i, rowModifier(i), sub = if (lines) v.line else null, ember = v == now, animate = animate, onTap = onPick?.let { { it(v) } })
            }
        }
    }, buttons = null)
}
