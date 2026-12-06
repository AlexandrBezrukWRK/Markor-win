package markor.mvp

import java.nio.file.Path

interface MarkorMvpController {
    fun listEntries(folder: Path): List<String>
    fun searchEntries(folder: Path, query: String): List<String>
    fun openFile(file: Path): EditableDocument
    fun saveFile(doc: EditableDocument): SaveResult
    fun renderPreview(markdown: String): String
    fun toggleTodoLine(line: String): String
}

data class EditableDocument(
    val path: Path,
    val originalText: String,
    val currentText: String,
    val hasUnsavedChanges: Boolean
)

sealed class SaveResult {
    object Success : SaveResult()
    data class Error(val humanMessage: String) : SaveResult()
}