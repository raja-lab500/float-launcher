package com.arpit.floatlauncher.overlay.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.arpit.floatlauncher.core.Note
import com.arpit.floatlauncher.core.NotesCodec
import com.arpit.floatlauncher.data.Prefs
import com.arpit.floatlauncher.overlay.FloatWindow
import com.arpit.floatlauncher.overlay.focusOnTouch
import com.arpit.floatlauncher.overlay.rememberDoneAction
import java.util.UUID

@Composable
fun NotesTool(w: FloatWindow, prefs: Prefs) {
    val notes = remember {
        val loaded = prefs.loadNotes().toMutableList()
        if (loaded.isEmpty()) loaded.add(Note(UUID.randomUUID().toString(), "", System.currentTimeMillis()))
        mutableStateListOf<Note>().apply { addAll(loaded) }
    }
    var selectedId by rememberSaveable { mutableStateOf(notes.maxByOrNull { it.updatedAt }?.id.orEmpty()) }
    val sorted = notes.sortedByDescending { it.updatedAt }
    val current: Note? = notes.firstOrNull { it.id == selectedId } ?: sorted.firstOrNull()
    val done = rememberDoneAction(w)

    fun commit(id: String, text: String) {
        val idx = notes.indexOfFirst { it.id == id }
        if (idx < 0) return
        notes[idx] = notes[idx].copy(text = text, updatedAt = System.currentTimeMillis())
        prefs.saveNotes(notes.toList())
    }

    fun newNote() {
        if (notes.size >= NotesCodec.MAX_NOTES) return
        val n = Note(UUID.randomUUID().toString(), "", System.currentTimeMillis())
        notes.add(n)
        selectedId = n.id
        prefs.saveNotes(notes.toList())
    }

    fun deleteCurrent() {
        val c = current ?: return
        notes.removeAll { it.id == c.id }
        selectedId = notes.maxByOrNull { it.updatedAt }?.id.orEmpty()
        prefs.saveNotes(notes.toList())
    }

    Column(modifier = Modifier.fillMaxSize().padding(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalButton(onClick = { newNote() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp)) {
                Text("New", fontSize = 13.sp)
            }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = { deleteCurrent() }, enabled = current != null) {
                Text("Delete", fontSize = 13.sp)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = done) {
                Text("Done", fontSize = 13.sp)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            sorted.forEach { n ->
                val selected = n.id == current?.id
                TextButton(onClick = { selectedId = n.id }) {
                    Text(
                        text = n.title,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (current == null) {
            Text("No notes yet. Tap New to start one.", style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .focusOnTouch(w)
                .padding(vertical = 4.dp),
        ) {
            BasicTextField(
                value = current.text,
                onValueChange = { commit(current.id, it) },
                modifier = Modifier.fillMaxSize(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            )
        }
        val lines = current.text.split("\n")
        val items = lines.mapIndexedNotNull { i, line -> NotesCodec.parseChecklistLine(line)?.let { i to it } }
        if (items.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 120.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                items.forEach { (index, item) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = item.done,
                            onCheckedChange = { commit(current.id, NotesCodec.toggleChecklistLine(current.text, index)) },
                        )
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        TextButton(onClick = {
            val next = if (current.text.isEmpty()) "[ ] " else current.text + "\n[ ] "
            commit(current.id, next)
        }) {
            Text("+ checklist item", fontSize = 12.sp)
        }
    }
}
