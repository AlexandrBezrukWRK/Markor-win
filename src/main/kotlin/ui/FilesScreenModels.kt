package markor.ui

import markor.mvp.MarkorMvpController
import java.nio.file.Files
import java.nio.file.Path

enum class NavTab {
    FILES,
    TODO,
    QUICK_NOTE,
    MORE
}

data class FileEntryItem(
    val name: String,
    val path: Path,
    val isDirectory: Boolean
)

data class FilesUiState(
    val currentFolder: Path,
    val entries: List<FileEntryItem> = emptyList(),
    val searchQuery: String = "",
    val isEmptyFolder: Boolean = false,
    val errorMessage: String? = null,
    val activeTab: NavTab = NavTab.FILES
)

class FilesPresenter(
    private val controller: MarkorMvpController,
    initialFolder: Path
) {
    var state: FilesUiState
        private set

    init {
        state = loadFolder(initialFolder, query = "", activeTab = NavTab.FILES)
    }

    fun selectTab(tab: NavTab) {
        state = state.copy(activeTab = tab)
    }

    fun openFolder(folder: Path) {
        state = loadFolder(folder, query = "", activeTab = state.activeTab)
    }

    fun navigateUp() {
        val parent = state.currentFolder.parent ?: return
        state = loadFolder(parent, query = "", activeTab = state.activeTab)
    }

    fun updateSearchQuery(query: String) {
        state = loadFolder(state.currentFolder, query = query, activeTab = state.activeTab)
    }

    private fun loadFolder(folder: Path, query: String, activeTab: NavTab): FilesUiState {
        if (!Files.exists(folder) || !Files.isDirectory(folder)) {
            return FilesUiState(
                currentFolder = folder,
                entries = emptyList(),
                searchQuery = query,
                isEmptyFolder = false,
                errorMessage = "Folder is unavailable: ${folder.fileName ?: folder}",
                activeTab = activeTab
            )
        }

        val names = if (query.isBlank()) {
            controller.listEntries(folder)
        } else {
            controller.searchEntries(folder, query)
        }

        val items = names.map { name ->
            val entryPath = folder.resolve(name)
            FileEntryItem(
                name = name,
                path = entryPath,
                isDirectory = Files.isDirectory(entryPath)
            )
        }

        return FilesUiState(
            currentFolder = folder,
            entries = items,
            searchQuery = query,
            isEmptyFolder = items.isEmpty() && query.isBlank(),
            errorMessage = null,
            activeTab = activeTab
        )
    }
}