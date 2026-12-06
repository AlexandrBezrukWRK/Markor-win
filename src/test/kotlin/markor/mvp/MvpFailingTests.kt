package markor.mvp

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

        assertTrue(entries.contains("sample_note.md"))
        assertTrue(entries.contains("quick_note.md"))
        assertTrue(entries.contains("todo.txt"))
        assertTrue(entries.contains("nested_folder"))
        assertTrue(entries.contains("empty_folder"))
    }

    @Test
    fun scenario_1_5_search_entries_by_name() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = LocalMarkorMvpController()

        val found = controller.searchEntries(notebook, "quick")

        assertEquals(listOf("quick_note.md"), found)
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
        assertTrue(edited.hasUnsavedChanges)
        assertTrue(edited.currentText.contains("New line"))
    }

    @Test
    fun scenario_2_5_save_file_and_reset_dirty_flag() {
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

        val result = controller.saveFile(docToSave)
        val resetDoc = docToSave.copy(
            originalText = updatedContent,
            hasUnsavedChanges = false
        )

        assertEquals(SaveResult.Success, result)
        assertEquals(updatedContent, Files.readString(file))
        assertFalse(resetDoc.hasUnsavedChanges)
    }

    @Test
    fun scenario_3_1_render_preview_view_mode() {
        val controller: MarkorMvpController = LocalMarkorMvpController()

        val preview = controller.renderPreview("# Heading\n\n**Bold text**")

        assertTrue(preview.contains("Heading"))
        assertTrue(preview.contains("Bold text"))
    }

    @Test
    fun scenario_4_2_toggle_todo_line() {
        val controller: MarkorMvpController = LocalMarkorMvpController()

        val toggled = controller.toggleTodoLine("(A) Task +MarkorWin @desktop")

        assertTrue(toggled.startsWith("x "))
    }
}