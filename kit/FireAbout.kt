package app.hearth.firelight

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Firelight kit: "About", the last group under System, the same in every app. Same file in every app, see FireSpec.kt.
// Three rows stand first, with these words: [FireAboutWords.about] (the version under it), [FireAboutWords.SOURCE] (the address
// under it, opens the page on GitHub) and [FireAboutWords.LICENCES] (opens [FireLicences]). What only one app has comes after them.

object FireAboutWords {
    /** The row that opens [FireAboutDialog], and the window's title. */
    fun about(app: FireApp) = "About " + app.name
    /** The line under it, and the first line in the window: "Version 0.3.0". */
    fun version(name: String) = "Version $name"
    const val SOURCE = "Source code"
    const val LICENCES = "Licences"
    const val LICENCES_SUB = "Everything this app is built with"
    const val COPYRIGHT = "Copyright \u00A9 2026 Paul Ghimboasa (Rob\u2019s Retro Room)"
    const val FREE = "Free software under the GPL 3.0, without any warranty."
}

/**
 * The window behind the row "About Hearth": the logo and the version, [what] the app is in a sentence, the copyright, [basedOn] (a line for
 * each app it is based on; none where it is based on nothing) and the licence. [buttons] holds Close, which has the focus; B closes too.
 * [scroll] is the app's, for a screen too low for all of it: the D-pad scrolls with it.
 */
@Composable
fun FireAboutDialog(
    app: FireApp,
    version: String,
    what: String,
    pal: FirePal,
    modifier: Modifier = Modifier,
    basedOn: List<String> = emptyList(),
    scroll: ScrollState = rememberScrollState(),
    buttons: @Composable RowScope.() -> Unit,
) = FireDialogCard(
    FireAboutWords.about(app), pal, modifier,
    content = {
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).fireListFade(scroll).verticalScroll(scroll), Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                FireMark(app, pal, 40.dp, label = null)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(FireAboutWords.version(version), style = fireText(FireType.SMALL, pal.sub))
                    BasicText(what, style = fireText(FireType.ROW, pal.text))
                }
            }
            BasicText(FireAboutWords.COPYRIGHT, style = fireText(FireType.BODY, pal.sub))
            basedOn.forEach { BasicText(it, style = fireText(FireType.BODY, pal.sub)) }
            BasicText(FireAboutWords.FREE, style = fireText(FireType.BODY, pal.sub))
        }
    },
    buttons = buttons,
)
