package markor.ui

import markor.mvp.LocalMarkorMvpController
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FilesPresenterTest {

    private fun createTempNotebook(): Path {
        val root = Files.createTempDirectory("markor-win11-ui-fixture-")
        root.resolve("quick_note.md").writeText("# Quick Note")
        root.resolve("todo.txt").writeText("(A) Task +MarkorWin @desktop")
        root.resolve("empty_folder").createDirectories()

        val nested = root.resolve("nested_folder").createDirectories()
        nested.resolve("sub_note.md").writeText("# Sub Note")
        return root
    }

    @Test
    fun loads_folder_entries_and_switches_tabs() {
        val root = createTempNotebook()
        val presenter = FilesPresenter(LocalMarkorMvpController(), root)

        assertEquals(root, presenter.state.currentFolder)
        assertNull(presenter.state.errorMessage)
        assertFalse(presenter.state.isEmptyFolder)
        assertEquals(
            listOf("empty_folder", "nested_folder", "quick_note.md", "todo.txt"),
            presenter.state.entries.map { it.name }
        )
        assertTrue(presenter.state.entries.first { it.name == "nested_folder" }.isDirectory)
        assertFalse(presenter.state.entries.first { it.name == "quick_note.md" }.isDirectory)

        presenter.selectTab(NavTab.TODO)
        assertEquals(NavTab.TODO, presenter.state.activeTab)
    }

    @Test
    fun handles_empty_and_missing_folder() {
        val root = createTempNotebook()
        val presenter = FilesPresenter(LocalMarkorMvpController(), root)

        presenter.openFolder(root.resolve("empty_folder"))
        assertTrue(presenter.state.isEmptyFolder)
        assertTrue(presenter.state.entries.isEmpty())
        assertNull(presenter.state.errorMessage)

        presenter.openFolder(root.resolve("missing_folder"))
        assertFalse(presenter.state.isEmptyFolder)
        assertNotNull(presenter.state.errorMessage)
    }

    @Test
    fun filters_entries_and_navigates_up() {
        val root = createTempNotebook()
        val nested = root.resolve("nested_folder")
        val presenter = FilesPresenter(LocalMarkorMvpController(), nested)

        assertEquals(listOf("sub_note.md"), presenter.state.entries.map { it.name })

        presenter.navigateUp()
        assertEquals(root, presenter.state.currentFolder)

        presenter.updateSearchQuery("quick")
        assertEquals(listOf("quick_note.md"), presenter.state.entries.map { it.name })

        presenter.updateSearchQuery("  ")
        assertEquals(4, presenter.state.entries.size)
    }
}