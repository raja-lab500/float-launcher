package com.arpit.floatlauncher.core

import org.json.JSONArray
import org.json.JSONObject

data class Note(val id: String, val text: String, val updatedAt: Long) {
    val title: String get() = NotesCodec.titleOf(text)
}

/** A checklist line written as "[ ] text" or "[x] text". */
data class ChecklistLine(val done: Boolean, val text: String)

object NotesCodec {
    const val MAX_NOTES = 200
    const val MAX_TITLE = 40

    /** First non-blank line, cut to 40 characters. */
    fun titleOf(text: String): String {
        val first = text.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() } ?: return "Untitled"
        return if (first.length > MAX_TITLE) first.take(MAX_TITLE) else first
    }

    fun parseChecklistLine(line: String): ChecklistLine? {
        val t = line.trimStart()
        return when {
            t.startsWith("[ ] ") -> ChecklistLine(false, t.substring(4))
            t.startsWith("[x] ") || t.startsWith("[X] ") -> ChecklistLine(true, t.substring(4))
            else -> null
        }
    }

    fun formatChecklistLine(line: ChecklistLine): String = (if (line.done) "[x] " else "[ ] ") + line.text

    /** Flips the checkbox on one line. Other lines are left as they are. */
    fun toggleChecklistLine(text: String, index: Int): String {
        val lines = text.split("\n").toMutableList()
        if (index !in lines.indices) return text
        val parsed = parseChecklistLine(lines[index]) ?: return text
        lines[index] = formatChecklistLine(parsed.copy(done = !parsed.done))
        return lines.joinToString("\n")
    }

    /** Returns (checked, total) for the checklist lines in a note. */
    fun checklistCounts(text: String): Pair<Int, Int> {
        val items = text.lines().mapNotNull { parseChecklistLine(it) }
        return Pair(items.count { it.done }, items.size)
    }

    fun encode(notes: List<Note>): String {
        val array = JSONArray()
        notes.take(MAX_NOTES).forEach { note ->
            array.put(
                JSONObject()
                    .put("id", note.id)
                    .put("text", note.text)
                    .put("updatedAt", note.updatedAt)
            )
        }
        return array.toString()
    }

    /** Bad input gives an empty list. Entries without an id are skipped. */
    fun decode(raw: String?): List<Note> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            val out = ArrayList<Note>()
            for (i in 0 until array.length()) {
                if (out.size >= MAX_NOTES) break
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                if (id.isBlank()) continue
                out.add(Note(id, obj.optString("text", ""), obj.optLong("updatedAt", 0L)))
            }
            out
        } catch (e: Exception) {
            emptyList()
        }
    }
}
