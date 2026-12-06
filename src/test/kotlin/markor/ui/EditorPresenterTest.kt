package markor.ui

import markor.mvp.LocalMarkorMvpController
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class EditorPresenterTest {

    private fun createTempNote(): Path {
        val dir = Files.createTempDirectory("markor-win11-editor-test-")
        val note = dir.resolve("quick_note.md")
        note.writeText("# Initial Title\n\nInitial **bold** text")
        return note
    }

    @Test
    fun opens_edits_previews_and_saves_document() {
        val note = createTempNote()
        val presenter = EditorPresenter(LocalMarkorMvpController())

        presenter.openDocument(note)
        assertNotNull(presenter.state.document)
        assertEquals(EditorViewMode.EDIT, presenter.state.mode)
        assertFalse(presenter.state.document!!.hasUnsavedChanges)

        presenter.updateText("# Updated Title\n\nUpdated **bold** text")
        assertTrue(presenter.state.document!!.hasUnsavedChanges)

        presenter.switchMode(EditorViewMode.PREVIEW)
        assertEquals(EditorViewMode.PREVIEW, presenter.state.mode)
        assertTrue(presenter.state.previewText.contains("Updated bold text"))

        presenter.saveCurrentDocument()
        assertFalse(presenter.state.document!!.hasUnsavedChanges)
        assertEquals("# Updated Title\n\nUpdated **bold** text", Files.readString(note))
    }
}