package markor.ui

import markor.mvp.EditableDocument
import markor.mvp.MarkorMvpController
import markor.mvp.SaveResult
import java.nio.file.Path

enum class EditorViewMode {
    EDIT,
    PREVIEW
}

data class EditorUiState(
    val document: EditableDocument? = null,
    val mode: EditorViewMode = EditorViewMode.EDIT,
    val previewText: String = "",
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class EditorPresenter(
    private val controller: MarkorMvpController
) {
    var state: EditorUiState = EditorUiState()
        private set

    fun openDocument(file: Path) {
        val doc = controller.openFile(file)
        state = EditorUiState(
            document = doc,
            mode = EditorViewMode.EDIT,
            previewText = controller.renderPreview(doc.currentText),
            statusMessage = null,
            errorMessage = null
        )
    }

    fun updateText(newText: String) {
        val currentDoc = state.document ?: return
        val updatedDoc = currentDoc.copy(
            currentText = newText,
            hasUnsavedChanges = newText != currentDoc.originalText
        )
        state = state.copy(
            document = updatedDoc,
            previewText = controller.renderPreview(newText),
            statusMessage = null,
            errorMessage = null
        )
    }

    fun switchMode(mode: EditorViewMode) {
        val currentText = state.document?.currentText ?: ""
        state = state.copy(
            mode = mode,
            previewText = controller.renderPreview(currentText)
        )
    }

    fun saveCurrentDocument() {
        val currentDoc = state.document ?: return
        when (val result = controller.saveFile(currentDoc)) {
            is SaveResult.Success -> {
                val savedDoc = currentDoc.copy(
                    originalText = currentDoc.currentText,
                    hasUnsavedChanges = false
                )
                state = state.copy(
                    document = savedDoc,
                    statusMessage = "Saved ${savedDoc.path.fileName}",
                    errorMessage = null
                )
            }
            is SaveResult.Error -> {
                state = state.copy(
                    statusMessage = null,
                    errorMessage = result.humanMessage
                )
            }
        }
    }
}