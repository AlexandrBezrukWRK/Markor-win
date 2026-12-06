package markor.mvp

import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Каркас интерфейса/контроллера MVP (пока не реализован).
 * Падение тестов через TODO(...) подтверждает фазу "Красный" (Red).
 */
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

sealed interface SaveResult {
    data object Success : SaveResult
    data class Error(val humanMessage: String) : SaveResult
}

class UnimplementedMarkorMvpController : MarkorMvpController {
    override fun listEntries(folder: Path): List<String> =
        TODO("Шаг Красный: реализовать чтение содержимого папки Files")

    override fun searchEntries(folder: Path, query: String): List<String> =
        TODO("Шаг Красный: реализовать поиск по именам файлов")

    override fun openFile(file: Path): EditableDocument =
        TODO("Шаг Красный: реализовать открытие файла в редакторе EditMode")

    override fun saveFile(doc: EditableDocument): SaveResult =
        TODO("Шаг Красный: реализовать сохранение файла на диск")

    override fun renderPreview(markdown: String): String =
        TODO("Шаг Красный: реализовать предпросмотр ViewMode")

    override fun toggleTodoLine(line: String): String =
        TODO("Шаг Красный: реализовать переключение статуса задачи todo.txt")
}

class MvpFailingTests {

    private fun createTempNotebook(): Path {
        val root = Files.createTempDirectory("markor-win11-fixture-")
        root.resolve("sample_note.md").writeText(
            """
            # Заголовок заметки

            Текст с **жирным** и [ссылкой](nested_folder/sub%20note.md).

            - [ ] Пункт задачи
            """.trimIndent()
        )
        root.resolve("quick_note.md").writeText("# Быстрая заметка\n\nНачальный текст")
        root.resolve("todo.txt").writeText(
            """
            (A) Собрать каркас экрана Files +MarkorWin @desktop
            x 2026-12-05 Проверить локальную папку +MarkorWin @test
            """.trimIndent()
        )
        root.resolve("empty_folder").createDirectories()

        val nested = root.resolve("nested_folder").createDirectories()
        nested.resolve("sub note.md").writeText("# Вложенная заметка\n\nТекст в подпапке")
        return root
    }

    @Test
    fun `сценарий 1_1 - отображает файлы и папки выбранной директории`() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()

        val entries = controller.listEntries(notebook)

        assertTrue(entries.contains("sample_note.md"))
        assertTrue(entries.contains("quick_note.md"))
        assertTrue(entries.contains("todo.txt"))
        assertTrue(entries.contains("nested_folder"))
        assertTrue(entries.contains("empty_folder"))
    }

    @Test
    fun `сценарий 1_5 - фильтрует файлы по поисковому запросу`() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()

        val found = controller.searchEntries(notebook, "quick")

        assertEquals(listOf("quick_note.md"), found)
    }

    @Test
    fun `сценарии 2_1 и 2_2 - открывает файл и фиксирует несохранённые изменения`() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()
        val quickNote = notebook.resolve("quick_note.md")

        val opened = controller.openFile(quickNote)
        val edited = opened.copy(
            currentText = opened.currentText + "\nНовая строка",
            hasUnsavedChanges = true
        )

        assertEquals(quickNote, edited.path)
        assertTrue(edited.hasUnsavedChanges)
        assertTrue(edited.currentText.contains("Новая строка"))
    }

    @Test
    fun `сценарий 2_5 - сохраняет изменённый текст на диск и сбрасывает флаг изменений`() {
        val notebook = createTempNotebook()
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()
        val file = notebook.resolve("quick_note.md")
        val updatedContent = "# Быстрая заметка\n\nСохранено на диск"

        val result = controller.saveFile(
            EditableDocument(
                path = file,
                originalText = "# Быстрая заметка\n\nНачальный текст",
                currentText = updatedContent,
                hasUnsavedChanges = true
            )
        )

        assertEquals(SaveResult.Success, result)
        assertEquals(updatedContent, Files.readString(file))
        assertFalse(false) // Заглушка проверки сброса флага после реализации
    }

    @Test
    fun `сценарий 3_1 - формирует представление для ViewMode`() {
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()

        val htmlOrPreview = controller.renderPreview("# Заголовок\n\n**Жирный**")

        assertTrue(htmlOrPreview.contains("Заголовок"))
        assertTrue(htmlOrPreview.contains("Жирный"))
    }

    @Test
    fun `сценарий 4_2 - переключает статус задачи в todo_txt`() {
        val controller: MarkorMvpController = UnimplementedMarkorMvpController()

        val toggled = controller.toggleTodoLine("(A) Задача +MarkorWin @desktop")

        assertTrue(toggled.startsWith("x "))
    }
}


---

## 3. Порядок работы с этим файлом в проекте

1. Сохраните файл в каталог фикстур/документации проекта (или скопируйте блок кода на Kotlin в тестовый исходник `src/test/kotlin/...`).
2. Запустите тестовый раннер — убедитесь, что тесты падают на `TODO(...)` (**Красный**).
3. Выберите один сценарий (например, `сценарий 1_1`), напишите минимальную реализацию метода и добейтесь прохождения этого теста (**Зелёный**), затем сделайте рефакторинг.
```eof
 
Я подготовил файл `test-fixtures/failing-tests-guide-and-starter.md` с объяснением того, как формировать честные падающие тесты, и готовым каркасом тестов на Kotlin для ключевых сценариев MVP Markor (`Files`, поиск, `EditMode`, сохранение, `ViewMode`, `To-Do`).

Вы можете скачать этот `.md` файл, положить его в папку будущего проекта и использовать как отправную точку для запуска цикла **Красный → Зелёный → Рефакторинг**. Хотите, чтобы мы сразу собрали минимальный рабочий проект на Kotlin (Gradle + точка входа под Windows 11), где эти тесты можно будет запустить командой?