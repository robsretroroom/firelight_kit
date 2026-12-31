package app.hearth.firelight

// Firelight kit: how the text of a licence is laid out. Same file in every app, see FireSpec.kt. From Woodpile and Skewer. FireLicences and
// FireLicencePage do it by themselves; a text whose lines are joined already comes out as it is.

private val linkLine = Regex("""\s*([A-Z][A-Za-z ]*: )?<?https?://\S+""")
/** Not one in quotation marks: that is part of its sentence. */
private val copyrightLine = Regex("""(?<!")\bCopyright (\([cC]\)|\u00A9|\[|\d)|^\s*\u00A9""")
/** A file named in a list of files, one on each line. */
private val fileLine = Regex("""\s*[\w.]+(/[\w.]+)+""")
/** A row of a table. */
private val tableLine = Regex("""\s*\|.*\|\s*""")
/** A heading in capitals right above its text. */
private val capitals = Regex("""[A-Z][A-Z &]{4,28}""")
/** "- ", "* " and "\u2022 " always begin an entry. The stars down the side of a comment and the ">" of quoted lines count too: joined, they would stand in the middle of a sentence. */
private val bullet = Regex("""\s*[-*\u2022>]\s+\S.*""")
/** "1. ", "a) ", "(a) " or "o ". Inside a paragraph a normal line can begin like that by chance, see [beginsEntry]. */
private val numbered = Regex("""\s*(\(?(\d{1,2}|[a-z])[.)]|o)\s+\p{Lu}.*""")

/** A title is centred in the licence files with a deep indent. */
private fun isTitle(line: String) = line.length - line.trimStart().length >= 18
/** A line made only of signs: ---- or ====, and the ends of a comment. */
private fun isSigns(line: String) = line.none { it.isLetterOrDigit() }
/** A line made only of dashes or equals signs, drawn to underline or to part. It breaks into pieces on a narrow screen, so an empty line takes its place. */
private val drawnLine = Regex("""(?m)^[ \t]*(-{5,}|={5,})[ \t\r]*$""")
/** The empty lines at the very beginning: a drawn line over the title leaves one. */
private val emptyStart = Regex("""\A(?:[ \t\r]*\n)+""")
private fun isFence(line: String) = line.trimStart().startsWith("```")
/** Lines that stay on their own, whatever is above or below them. */
private fun standsAlone(line: String) = isSigns(line) || isTitle(line) || isFence(line) || linkLine.matches(line) || copyrightLine.containsMatchIn(line) || fileLine.matches(line) || tableLine.matches(line)
/** Whether [line] begins a list entry right below [above]: a numbered one only with a capital, and where the sentence before it is over. */
private fun beginsEntry(line: String, above: String) = bullet.matches(line) || numbered.matches(line) && above.trimEnd().takeLast(1).let { it.isNotEmpty() && it in ".:;" }

/**
 * The text of a licence file as paragraphs, the fixed lines of each one joined, so it fills any width. Titles, links, copyright lines, rows of a table, lines of code,
 * lines made only of signs and the beginning of a list entry keep a line of their own. Lines made only of five or more dashes or
 * equals signs are left out. Only those, line breaks and the spaces around them change, never a word.
 */
fun fireLicenceParagraphs(text: String): List<String> = text.replace(drawnLine, "").replace(emptyStart, "").trimEnd().split(Regex("""\n(?:[ \t\r]*\n)+""")).filter { it.isNotBlank() }.map { block -> val lines = block.split("\n")
    var code = false
    buildString { lines.forEachIndexed { i, line ->
        if (i == 0) append(line.trimEnd())
        else if (i == 1 && capitals.matches(lines[0].trimEnd())) append('\n').append(line.trim())
        else if (code || standsAlone(line) || standsAlone(lines[i - 1]) || beginsEntry(line, lines[i - 1])) append('\n').append(line.trimEnd())
        else append(' ').append(line.trim())
        if (isFence(line)) code = !code
    } } }

/** The same as one text, with an empty line between the paragraphs. */
fun fireLicenceText(text: String): String = fireLicenceParagraphs(text).joinToString("\n\n")
