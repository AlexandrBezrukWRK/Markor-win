package markor.mvp

import java.nio.file.Files
import java.nio.file.Path

class LocalMarkorMvpController : MarkorMvpController {

    override fun listEntries(folder: Path): List<String> = readEntryNames(folder)

    override fun searchEntries(folder: Path, query: String): List<String> {
        val normalizedQuery = query.trim()
        val entries = readEntryNames(folder)
        if (normalizedQuery.isEmpty()) {
            return entries
        }
        return entries.filter { name ->
            name.contains(normalizedQuery, ignoreCase = true)
        }
    }

    override fun openFile(file: Path): EditableDocument {
        val content = if (Files.exists(file) && Files.isRegularFile(file)) {
            Files.readString(file)
        } else {
            ""
        }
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

    override fun renderPreview(markdown: String): String =
        SimpleMarkdownPreviewRenderer.render(markdown)

    override fun toggleTodoLine(line: String): String =
        TodoTxtLineToggler.toggle(line)

    private fun readEntryNames(folder: Path): List<String> {
        if (!Files.exists(folder) || !Files.isDirectory(folder)) {
            return emptyList()
        }
        Files.newDirectoryStream(folder).use { stream ->
            return stream.map { it.fileName.toString() }.sorted()
        }
    }
}

internal object SimpleMarkdownPreviewRenderer {
    private val headingRegex = Regex("""^#{1,6}\s+""", RegexOption.MULTILINE)
    private val boldRegex = Regex("""\*\*(.*?)\*\*""")
    private val italicRegex = Regex("""\*(.*?)\*""")

    fun render(markdown: String): String = markdown
        .replace(headingRegex, "")
        .replace(boldRegex, "$1")
        .replace(italicRegex, "$1")
}

internal object TodoTxtLineToggler {
    private val completedPrefixRegex = Regex("""^x\s+(\d{4}-\d{2}-\d{2}\s+)?""")

    fun toggle(line: String): String {
        val leadingSpaces = line.takeWhile { it.isWhitespace() }
        val trimmed = line.drop(leadingSpaces.length)
        if (trimmed.isEmpty()) {
            return line
        }
        val toggledBody = if (completedPrefixRegex.containsMatchIn(trimmed)) {
            trimmed.replaceFirst(completedPrefixRegex, "")
        } else {
            "x $trimmed"
        }
        return leadingSpaces + toggledBody
    }
}