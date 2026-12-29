package com.arpit.floatlauncher.data

import android.content.Context
import com.arpit.floatlauncher.core.AppSettings
import com.arpit.floatlauncher.core.Fractions
import com.arpit.floatlauncher.core.Note
import com.arpit.floatlauncher.core.NotesCodec
import com.arpit.floatlauncher.core.SettingsValidation
import com.arpit.floatlauncher.core.ToolKind

/** Everything the app keeps on the phone. Nothing here leaves the device. */
class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings = SettingsValidation.sanitise(
        AppSettings(
            defaultSize = SettingsValidation.parseSize(sp.getString(K_SIZE, null)),
            customWidthPct = sp.getInt(K_WIDTH, 60),
            customHeightPct = sp.getInt(K_HEIGHT, 60),
            defaultAnchor = SettingsValidation.parseAnchor(sp.getString(K_ANCHOR, null)),
            opacityPct = sp.getInt(K_OPACITY, 95),
            theme = SettingsValidation.parseTheme(sp.getString(K_THEME, null)),
            haptics = sp.getBoolean(K_HAPTICS, true),
            snapToEdge = sp.getBoolean(K_SNAP, true),
            rememberPositions = sp.getBoolean(K_REMEMBER, true),
        ),
    )

    fun saveSettings(s: AppSettings) {
        val c = SettingsValidation.sanitise(s)
        sp.edit()
            .putString(K_SIZE, c.defaultSize.name)
            .putInt(K_WIDTH, c.customWidthPct)
            .putInt(K_HEIGHT, c.customHeightPct)
            .putString(K_ANCHOR, c.defaultAnchor.name)
            .putInt(K_OPACITY, c.opacityPct)
            .putString(K_THEME, c.theme.name)
            .putBoolean(K_HAPTICS, c.haptics)
            .putBoolean(K_SNAP, c.snapToEdge)
            .putBoolean(K_REMEMBER, c.rememberPositions)
            .apply()
    }

    fun favourites(): Set<String> = sp.getStringSet(K_FAVOURITES, emptySet())?.toSet() ?: emptySet()

    fun toggleFavourite(packageName: String) {
        val current = favourites().toMutableSet()
        if (!current.add(packageName)) current.remove(packageName)
        sp.edit().putStringSet(K_FAVOURITES, current).apply()
    }

    /** Last window position for a tool, stored as fractions of the screen. */
    fun loadMemory(kind: ToolKind): Fractions? {
        val parts = sp.getString(memoryKey(kind), null)?.split(",") ?: return null
        if (parts.size != 4) return null
        val v = parts.map { it.toFloatOrNull() ?: return null }
        return Fractions(v[0], v[1], v[2], v[3])
    }

    fun saveMemory(kind: ToolKind, f: Fractions) {
        sp.edit().putString(memoryKey(kind), "${f.fx},${f.fy},${f.fw},${f.fh}").apply()
    }

    fun loadNotes(): List<Note> = NotesCodec.decode(sp.getString(K_NOTES, null))

    fun saveNotes(notes: List<Note>) {
        sp.edit().putString(K_NOTES, NotesCodec.encode(notes)).apply()
    }

    private fun memoryKey(kind: ToolKind) = "memory_${kind.name.lowercase()}"

    private companion object {
        const val FILE = "float_launcher"
        const val K_SIZE = "default_size"
        const val K_WIDTH = "custom_width"
        const val K_HEIGHT = "custom_height"
        const val K_ANCHOR = "default_anchor"
        const val K_OPACITY = "opacity"
        const val K_THEME = "theme"
        const val K_HAPTICS = "haptics"
        const val K_SNAP = "snap_edge"
        const val K_REMEMBER = "remember_positions"
        const val K_FAVOURITES = "favourites"
        const val K_NOTES = "notes"
    }
}
