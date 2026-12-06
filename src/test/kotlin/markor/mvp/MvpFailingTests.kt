package markor.mvp

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class UnimplementedMarkorMvpController : MarkorMvpController {
    override fun listEntries(folder: Path): List<String> =
        TODO("Red stage: implement listing files and folders in Notebook / Files")

    override fun searchEntries(folder: Path, query: String): List<String> =
        TODO("Red stage: implement searching entries by file name")

    override fun openFile(file: Path): EditableDocument =
        TODO("Red stage: implement opening a file in EditMode")

    override fun saveFile(doc: EditableDocument): SaveResult =
        TODO("Red stage: implement saving a file to disk and error handling")

    override fun renderPreview(markdown: String): String =
        TODO("Red stage: implement markdown preview rendering for ViewMode")

    override fun toggleTodoLine(line: String): String =
        TODO("Red stage: implement toggling task completion status in todo.txt")
}

class MvpFailingTests {

    private fun createTempNotebook(): Path {
        val root = Files.createTempDirectory("markor-win11-fixture-")
        root.resolve("sample_note.md").writeText(
            """
            # Note Title

            Text with **bold** and a [link](nested_folder/sub%20note.md).

            Formula: ${'$'}a^2 + b^2 = c^2${'$'}
            """.trimIndent()
        )
        root.resolve("quick_note.md").writeText("# Quick Note\n\nInitial line")
        root.resolve("todo.txt").writeText(
            """
            (A) Prepare Files screen skeleton +MarkorWin @desktop
            x 2026-12-05 Verify local folder +MarkorWin @test
            """.trimIndent()
        )
        root.resolve("empty_folder").createDirectories()

        val nested = root.resolve("nested_folder").createDirectories()
        nested.resolve("sub note.md").writeText("# Nested Note\n\nText in subfolder")
        return root
    }

    @Test
    fun scenario_1_1_list_entries() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()

        val entries = controller.listEntries(notebook)

        assertEquals(
            listOf("empty_folder", "nested_folder", "quick_note.md", "sample_note.md", "todo.txt"),
            entries
        )
    }

    @Test
    fun scenario_1_2_empty_and_missing_folder() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()

        assertEquals(emptyList(), controller.listEntries(notebook.resolve("empty_folder")))
        assertEquals(emptyList(), controller.listEntries(notebook.resolve("does_not_exist")))
    }

    @Test
    fun scenario_1_5_search_entries_by_name_and_reset() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()

        assertEquals(listOf("quick_note.md"), controller.searchEntries(notebook, "QUICK"))
        assertEquals(controller.listEntries(notebook), controller.searchEntries(notebook, "   "))
    }

    @Test
    fun scenarios_2_1_2_2_open_file_and_dirty_flag() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()
        val quickNote = notebook.resolve("quick_note.md")

        val opened = controller.openFile(quickNote)
        val edited = opened.copy(
            currentText = opened.currentText + "\nNew line",
            hasUnsavedChanges = true
        )

        assertEquals(quickNote, edited.path)
        assertFalse(opened.hasUnsavedChanges)
        assertTrue(edited.hasUnsavedChanges)
        assertTrue(edited.currentText.contains("New line"))
    }

    @Test
    fun scenario_2_5_save_file_and_error_handling() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()
        val file = notebook.resolve("quick_note.md")
        val updatedContent = "# Quick Note\n\nSaved to disk"
        val docToSave = EditableDocument(
            path = file,
            originalText = "# Quick Note\n\nInitial line",
            currentText = updatedContent,
            hasUnsavedChanges = true
        )

        val successResult = controller.saveFile(docToSave)
        val resetDoc = docToSave.copy(
            originalText = updatedContent,
            hasUnsavedChanges = false
        )

        assertEquals(SaveResult.Success, successResult)
        assertEquals(updatedContent, Files.readString(file))
        assertFalse(resetDoc.hasUnsavedChanges)

        // Saving directly over an existing directory path must return SaveResult.Error
        val errorResult = controller.saveFile(
            EditableDocument(
                path = notebook.resolve("empty_folder"),
                originalText = "",
                currentText = "Cannot overwrite directory",
                hasUnsavedChanges = true
            )
        )
        assertIs<SaveResult.Error>(errorResult)
    }

    @Test
    fun scenario_3_1_render_preview_view_mode() {
        val controller: MarkorMvpController = LocalMarkorMvpController()

        val preview = controller.renderPreview("# Heading\n\n**Bold text** and *italic*")

        assertTrue(preview.contains("Heading"))
        assertTrue(preview.contains("Bold text"))
        assertTrue(preview.contains("italic"))
    }

    @Test
    fun scenario_4_2_toggle_todo_line_roundtrip() {
        val controller: MarkorMvpController = LocalMarkorMvpController()
        val activeTask = "(A) Task +MarkorWin @desktop"

        val completed = controller.toggleTodoLine(activeTask)
        assertEquals("x (A) Task +MarkorWin @desktop", completed)

        val reopened = controller.toggleTodoLine(completed)
        assertEquals(activeTask, reopened)

        val reopenedDated = controller.toggleTodoLine("x 2026-12-05 Completed task +MarkorWin")
        assertEquals("Completed task +MarkorWin", reopenedDated)
    }
}