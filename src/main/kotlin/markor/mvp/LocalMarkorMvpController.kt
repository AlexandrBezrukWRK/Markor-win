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
    private val h6Regex = Regex("""^######\s+(.*)$""", RegexOption.MULTILINE)
    private val h5Regex = Regex("""^#####\s+(.*)$""", RegexOption.MULTILINE)
    private val h4Regex = Regex("""^####\s+(.*)$""", RegexOption.MULTILINE)
    private val h3Regex = Regex("""^###\s+(.*)$""", RegexOption.MULTILINE)
    private val h2Regex = Regex("""^##\s+(.*)$""", RegexOption.MULTILINE)
    private val h1Regex = Regex("""^#\s+(.*)$""", RegexOption.MULTILINE)
    private val hrRegex = Regex("""^---+\s*$""", RegexOption.MULTILINE)
    private val boldItalicRegex = Regex("""\*\*\*(.+?)\*\*\*""")
    private val boldRegex = Regex("""\*\*(.+?)\*\*""")
    private val italicRegex = Regex("""\*(.+?)\*""")
    private val inlineCodeRegex = Regex("""`([^`]+)`""")

    fun render(markdown: String): String {
        val htmlBody = markdown
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace(h6Regex, "<h6>$1</h6>")
            .replace(h5Regex, "<h5>$1</h5>")
            .replace(h4Regex, "<h4>$1</h4>")
            .replace(h3Regex, "<h3>$1</h3>")
            .replace(h2Regex, "<h2>$1</h2>")
            .replace(h1Regex, "<h1>$1</h1>")
            .replace(hrRegex, "<hr>")
            .replace(boldItalicRegex, "<b><i>$1</i></b>")
            .replace(boldRegex, "<b>$1</b>")
            .replace(italicRegex, "<i>$1</i>")
            .replace(inlineCodeRegex, "<code>$1</code>")
            .replace("\n", "<br>")

        return "<html><body style='font-family:Segoe UI,sans-serif;font-size:14px;padding:8px;'>$htmlBody</body></html>"
    }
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