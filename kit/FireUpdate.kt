package app.hearth.firelight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// Firelight kit: the app's own update, one row under Settings, System, Updates and its dialog. Same file in every app that
// updates itself (not Ember, which has no internet access), see FireSpec.kt. The rule is in FIRELIGHT.md, "Update".
// The kit draws and finds the words; looking on GitHub, downloading, checking and installing stay the app's.

/** What the last look on GitHub said, for the right end of the row. */
enum class FireUpdateAnswer(val words: String) {
    Looking("Checking\u2026"),
    UpToDate("Up to date"),
    /** GitHub could not be reached, or did not answer as expected. */
    Unreachable("No connection"),
}

/**
 * The state of the app's update. [app] and [installed] are its name and version, [name] the version's name ("Firelight").
 * [available] is the newer version, null without one. [download] runs, or stands still while [paused].
 */
data class FireUpdate(
    val app: String,
    val installed: String,
    val name: String = "",
    val answer: FireUpdateAnswer? = null,
    val available: String? = null,
    val download: FireDownload? = null,
    val paused: Boolean = false,
) {
    val title: String get() = if (available != null) "Version $available is available" else "Check for updates"

    val sub: String get() = when {
        available == null -> "You have $app $installed" + if (name.isNotEmpty()) " \u201C$name\u201D" else ""
        paused -> "Paused"
        download != null -> "Downloading from GitHub"
        else -> "You have $installed"
    }

    /** What "About this setting" says beside it. */
    val about: String get() = when {
        available == null -> "Looks for a newer version on GitHub now. Nothing is installed without asking."
        download != null -> "Checked against its SHA-256 first, then Android asks before installing."
        else -> "Shows what changed, then downloads it if you want."
    }
}

/**
 * The one row that does everything: it checks, says that a new version is there and shows its download. A press looks for a
 * new version, or opens [FireUpdateDialog] when there is one; the app decides that by [update]. [focused] and [modifier] as
 * for every row.
 */
@Composable
fun FireUpdateRow(update: FireUpdate, pal: FirePal, focused: Boolean, modifier: Modifier = Modifier, animate: Boolean = true, onTap: (() -> Unit)? = null) {
    val new = update.available != null
    FireSettingRow(
        update.title, pal, focused, modifier, sub = update.sub, ember = if (new) true else null, animate = animate, onTap = onTap, download = update.download,
    ) {
        FireSettingValue(if (new) "" else update.answer?.words.orEmpty(), pal, focused, opens = new, animate = animate)
    }
}

/** What the dialog says of a version: [lines], at most three, and a [warning] that stands before them ("Make a backup first"). */
data class FireUpdateNotes(val lines: List<String>, val warning: String? = null)

/**
 * Reads the text of a release: the first three points of its list ([most] for "What changed", which shows more), without the marks of Markdown, one line each. A sentence
 * before the list that speaks of a backup becomes the warning. Without a list there are no lines.
 */
fun fireUpdateNotes(text: String, most: Int = 3): FireUpdateNotes {
    val point = Regex("""^\s{0,3}[-*+]\s+(.+)$""")
    val rows = text.replace("\r", "").split('\n')
    val first = rows.indexOfFirst { point.matches(it) }
    val lines = rows.mapNotNull { point.find(it)?.groupValues?.get(1)?.let(::plain) }.filter { it.isNotEmpty() }.take(most)
    val before = (if (first < 0) rows else rows.take(first)).filterNot { it.startsWith("#") }.joinToString(" ")
    val warning = plain(before).split(Regex("""(?<=[.!?])\s+""")).firstOrNull { it.contains("backup", ignoreCase = true) }
    return FireUpdateNotes(lines, warning)
}

/** Markdown's bold, code and links as the words alone. */
private fun plain(s: String): String = s
    .replace(Regex("""\[([^\]]*)]\([^)]*\)"""), "$1")
    .replace("**", "").replace("__", "").replace("`", "")
    .replace(Regex("""\s+"""), " ").trim()

/**
 * The dialog of a new version: which one, which one is installed, what changed, Later and Update. The focus starts on Update;
 * the app wires both buttons ([laterFocused], [laterModifier] and so on). Later only closes it: the row and the badge stay.
 */
@Composable
fun FireUpdateDialog(
    update: FireUpdate,
    notes: FireUpdateNotes,
    pal: FirePal,
    modifier: Modifier = Modifier,
    laterFocused: Boolean = false,
    updateFocused: Boolean = false,
    laterModifier: Modifier = Modifier,
    updateModifier: Modifier = Modifier,
    animate: Boolean = true,
    onLater: (() -> Unit)? = null,
    onUpdate: (() -> Unit)? = null,
) {
    FireDialogCard(
        update.title, pal, modifier, text = "You have ${update.installed}. The update downloads from GitHub.",
        content = if (notes.lines.isEmpty() && notes.warning == null) null else ({
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (notes.warning != null) BasicText(notes.warning, style = fireText(FireType.BODY, pal.text, FontWeight.SemiBold))
                Points(notes.lines, pal, maxLines = 1)
            }
        }),
    ) {
        FireButton("Later", pal, laterFocused, laterModifier, style = FireButtonStyle.Quiet, animate = animate, onTap = onLater)
        FireButton("Update", pal, updateFocused, updateModifier, style = FireButtonStyle.Accent, animate = animate, onTap = onUpdate)
    }
}

/** The points of a version, each with a lit ember. */
@Composable
private fun Points(lines: List<String>, pal: FirePal, maxLines: Int) = lines.forEach { line ->
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = if (maxLines == 1) Alignment.CenterVertically else Alignment.Top) {
        FireEmberDot(true, pal, if (maxLines == 1) Modifier else Modifier.padding(top = 6.dp))
        BasicText(line, style = fireText(FireType.BODY, pal.text), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * "What changed": always inside the app, for the version that is installed, with its points. The text comes with the app or from
 * the release ([fireUpdateNotes] with a larger most); without any the dialog says so. One button, Close, which has the focus. The
 * points scroll with [scroll] where they don't fit; the app moves it with up and down.
 */
@Composable
fun FireChangesDialog(
    app: String,
    installed: String,
    notes: FireUpdateNotes?,
    pal: FirePal,
    modifier: Modifier = Modifier,
    name: String = "",
    closeFocused: Boolean = true,
    closeModifier: Modifier = Modifier,
    animate: Boolean = true,
    scroll: ScrollState = rememberScrollState(),
    onClose: (() -> Unit)? = null,
) {
    FireDialogCard(
        "What changed", pal, modifier, text = "$app $installed" + if (name.isNotEmpty()) " \u201C$name\u201D" else "", maxWidth = FireDialogSpec.WIDE,
        content = {
            Column(Modifier.weight(1f, fill = false).fireListFade(scroll).verticalScroll(scroll).padding(start = 5.dp, top = 2.dp, bottom = 2.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (notes == null || notes.lines.isEmpty()) BasicText("Nothing is written down for this version", style = fireText(FireType.BODY, pal.sub))
                else Points(notes.lines, pal, maxLines = 4)
            }
        },
    ) {
        FireButton("Close", pal, closeFocused, closeModifier, style = FireButtonStyle.Quiet, animate = animate, onTap = onClose)
    }
}

/** What a press on the row says while the update loads. It never opens the window again: a second download would start into the same file. */
fun fireStillDownloading(progress: Float?): String = "Still downloading" + fireDownloadPercent(progress).let { if (it.isEmpty()) "" else ", $it" }

/** The two switches about updates, the same words in every app that has them. */
object FireUpdateWords {
    const val AUTOMATIC = "Check automatically"
    const val AUTOMATIC_SUB = "At most once a day"
    const val TEST_VERSIONS = "Include pre-releases"
    const val TEST_VERSIONS_SUB = "Test versions count too"
}
