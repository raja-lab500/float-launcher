package com.arpit.floatlauncher.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotesCodecTest {
    @Test fun titleIsFirstNonBlankLine() = assertEquals("Hello world", NotesCodec.titleOf("  \n  Hello world  \nsecond"))
    @Test fun blankTitleIsUntitled() = assertEquals("Untitled", NotesCodec.titleOf("   "))
    @Test fun longTitleIsCut() = assertEquals(40, NotesCodec.titleOf("a".repeat(50)).length)
    @Test fun noteTitleProperty() = assertEquals("First", Note("1", "First\nsecond", 0).title)

    @Test fun parsesUncheckedLine() = assertEquals(ChecklistLine(false, "milk"), NotesCodec.parseChecklistLine("[ ] milk"))
    @Test fun parsesCheckedLine() = assertEquals(ChecklistLine(true, "eggs"), NotesCodec.parseChecklistLine("[x] eggs"))
    @Test fun parsesUppercaseChecked() = assertEquals(ChecklistLine(true, "eggs"), NotesCodec.parseChecklistLine("[X] eggs"))
    @Test fun plainLineIsNotChecklist() = assertNull(NotesCodec.parseChecklistLine("plain"))
    @Test fun indentedChecklistLine() = assertEquals(ChecklistLine(false, "indented"), NotesCodec.parseChecklistLine("  [ ] indented"))
    @Test fun formatChecked() = assertEquals("[x] a", NotesCodec.formatChecklistLine(ChecklistLine(true, "a")))

    @Test fun toggleOnlyTheChosenLine() =
        assertEquals("[ ] a\nplain\n[ ] b", NotesCodec.toggleChecklistLine("[ ] a\nplain\n[x] b", 2))

    @Test fun toggleOnPlainLineChangesNothing() {
        val text = "[ ] a\nplain"
        assertEquals(text, NotesCodec.toggleChecklistLine(text, 1))
    }

    @Test fun toggleOutOfRangeChangesNothing() {
        val text = "[ ] a"
        assertEquals(text, NotesCodec.toggleChecklistLine(text, 9))
    }

    @Test fun checklistCounts() = assertEquals(Pair(2, 3), NotesCodec.checklistCounts("[ ] a\n[x] b\nnote\n[X] c"))

    @Test fun encodeDecodeRoundTrip() {
        val notes = listOf(Note("1", "hi", 5L), Note("2", "yo", 7L))
        assertEquals(notes, NotesCodec.decode(NotesCodec.encode(notes)))
    }

    @Test fun decodeNullIsEmpty() = assertTrue(NotesCodec.decode(null).isEmpty())
    @Test fun decodeBlankIsEmpty() = assertTrue(NotesCodec.decode("  ").isEmpty())
    @Test fun decodeBadJsonIsEmpty() = assertTrue(NotesCodec.decode("not json").isEmpty())
    @Test fun decodeSkipsEntriesWithoutId() = assertTrue(NotesCodec.decode("[{\"text\":\"x\"}]").isEmpty())

    @Test fun encodeIsCappedAtMaxNotes() {
        val notes = (1..205).map { Note("n$it", "t", it.toLong()) }
        assertEquals(NotesCodec.MAX_NOTES, NotesCodec.decode(NotesCodec.encode(notes)).size)
    }
}
