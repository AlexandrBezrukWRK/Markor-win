package markor.mvp

import java.nio.file.Files
import java.nio.file.Path

class LocalMarkorMvpController : MarkorMvpController {

    override fun listEntries(folder: Path): List<String> {
        if (!Files.exists(folder) || !Files.isDirectory(folder)) {
            return emptyList()
        }
        Files.newDirectoryStream(folder).use { stream ->
            return stream.map { it.fileName.toString() }.sorted()
        }
    }

    override fun searchEntries(folder: Path, query: String): List<String> {
        if (!Files.exists(folder) || !Files.isDirectory(folder)) {
            return emptyList()
        }
        val normalizedQuery = query.trim().lowercase()
        Files.newDirectoryStream(folder).use { stream ->
            return stream
                .map { it.fileName.toString() }
                .filter { name -> normalizedQuery.isEmpty() || name.lowercase().contains(normalizedQuery) }
                .sorted()
        }
    }

    override fun openFile(file: Path): EditableDocument {
        val content = if (Files.exists(file)) Files.readString(file) else ""
        return EditableDocument(
            path = file,
            originalText = content,
            currentText = content,
            hasUnsavedChanges = false
        )
    }

    override fun saveFile(doc: EditableDocument): SaveResult {
        return try {
            doc.path.parent?.let { Files.createDirectories(it) }
            Files.writeString(doc.path, doc.currentText)
            SaveResult.Success
        } catch (ex: Exception) {
            SaveResult.Error(ex.message ?: "Failed to save file")
        }
    }

    override fun renderPreview(markdown: String): String {
        // Minimal green-stage preview renderer keeping readable text while stripping basic markers
        return markdown
            .replace(Regex("""^#{1,6}\s+""", RegexOption.MULTILINE), "")
            .replace(Regex("""\*\*(.*?)\*\*"""), "$1")
            .replace(Regex("""\*(.*?)\*"""), "$1")
    }

    override fun toggleTodoLine(line: String): String {
        // Toggle todo.txt completion marker ("x " prefix) while preserving priority/body
        val trimmedStart = line.trimStart()
        return if (trimmedStart.startsWith("x ")) {
            trimmedStart.removePrefix("x ")
        } else {
            "x $trimmedStart"
        }
    }
}