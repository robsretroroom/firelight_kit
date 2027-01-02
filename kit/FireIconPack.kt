package app.hearth.firelight

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

// Firelight kit: icon packs in the usual launcher format (ADW, Nova and Apex themes). Same file in every app, see FireSpec.kt.
// Hearth uses one for its list of apps and hands over which, in the column [FireIconPack.COLUMN] of its theme provider; the other apps use it in the window for "Share" and "Open with", while they match
// Hearth. A pack lists, for each app, the drawable that replaces its icon, in a file appfilter.xml. Nothing here belongs on the main thread.

class FireIconPack private constructor(val pkg: String, private val map: Map<String, String>) {
    /** The pack's icon for an app, [px] wide and high, or null when it has none for it. */
    fun icon(ctx: Context, app: String, px: Int): Bitmap? = runCatching {
        val pm = ctx.packageManager
        val comp = pm.getLaunchIntentForPackage(app)?.component ?: return null
        val name = map[comp.flattenToString()] ?: map["${comp.packageName}/${comp.className}"] ?: return null
        val res = pm.getResourcesForApplication(pkg)
        val id = res.getIdentifier(name, "drawable", pkg).takeIf { it != 0 } ?: res.getIdentifier(name, "mipmap", pkg)
        if (id == 0) null else res.getDrawable(id, null)?.drawn(px)
    }.getOrNull()

    companion object {
        /** Hearth's column with the package of the pack in use, "" without one, beside the theme (`content://<Hearth's package>.theme/current`). */
        const val COLUMN = "iconPack"
        /** What a pack answers to. The manifest's `queries` of every app that reads one have to name these four, each as an `<intent>` of its own. */
        val ACTIONS = listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.anddoes.launcher.THEME", "com.fede.launcher.THEME_ICONPACK")

        /** Reads the list of the pack [pkg]. Null for "", and for one that is gone, can't be read or has an empty list. */
        fun load(ctx: Context, pkg: String): FireIconPack? {
            if (pkg.isBlank()) return null
            val map = runCatching { read(ctx, pkg) }.getOrDefault(emptyMap())
            return if (map.isEmpty()) null else FireIconPack(pkg, map)
        }

        private fun read(ctx: Context, pack: String): Map<String, String> {
            val res = ctx.packageManager.getResourcesForApplication(pack)
            val id = res.getIdentifier("appfilter", "xml", pack)
            // as a file of its own it is open until it has been read
            return if (id != 0) res.getXml(id).use(::items)
            else res.assets.open("appfilter.xml").use { file -> items(XmlPullParserFactory.newInstance().newPullParser().also { it.setInput(file, null) }) }
        }

        /** "ComponentInfo{package/activity}" to the name of its drawable. The first one counts. */
        internal fun items(parser: XmlPullParser): Map<String, String> {
            val out = HashMap<String, String>()
            var ev = parser.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && parser.name == "item") {
                    val comp = parser.getAttributeValue(null, "component")
                    val draw = parser.getAttributeValue(null, "drawable")
                    if (comp != null && draw != null && comp.startsWith("ComponentInfo{") && comp.endsWith("}")) out.putIfAbsent(comp.substring(14, comp.length - 1), draw)
                }
                ev = parser.next()
            }
            return out
        }
    }
}

/**
 * The icon of an entry in the window for "Share" or "Open with", [px] wide and high: from the [pack] where the app has its usual icon there and the pack has one for it, else the entry's own. An entry with
 * an icon of its own ("Copy to clipboard") keeps that: it says what the entry does.
 */
fun fireShareIconOf(ctx: Context, pack: FireIconPack?, entry: ActivityInfo, px: Int): Bitmap? {
    if (pack != null && fireUsualIcon(entry.icon, entry.applicationInfo?.icon ?: 0)) pack.icon(ctx, entry.packageName, px)?.let { return it }
    return runCatching { entry.loadIcon(ctx.packageManager)?.drawn(px) }.getOrNull()
}

/** Whether an entry has no icon but its app's: [own] is the entry's, 0 for none, [app] the app's. */
internal fun fireUsualIcon(own: Int, app: Int) = own == 0 || own == app

private fun Drawable.drawn(px: Int): Bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).also { b -> setBounds(0, 0, px, px); draw(Canvas(b)) }
