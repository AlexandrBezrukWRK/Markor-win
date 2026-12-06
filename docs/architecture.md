# Архитектура Markor-win

`Markor-win` построен по архитектуре **MVP (Model-View-Presenter)** с локальным хранением файлов на диске (без облачной привязки) и тонким оконным интерфейсом на Swing для Windows 11.

## Слои приложения

* **Контракт и логика (`markor.mvp`):**
    * `MarkorMvpController` задаёт базовый набор операций проекта.
    * `LocalMarkorMvpController` реализует работу с файловой системой через `java.nio.file` (`listEntries`, `searchEntries`, `openFile`, `saveFile`), переключение строк задач `todo.txt` (`TodoTxtLineToggler` / `toggleTodoLine`) и HTML-рендер предпросмотра (`SimpleMarkdownPreviewRenderer` / `renderPreview`).
* **Состояния и презентеры (`markor.ui`):**
    * `FilesScreenModels.kt` описывает `NavTab` (`FILES`, `TODO`, `QUICK_NOTE`, `MORE`), `FileEntryItem`, `FilesUiState` и `FilesPresenter` (навигация по папкам, возврат вверх, поиск, пустые папки и сообщения об ошибках).
    * `EditorScreenModels.kt` описывает `EditorUiState`, `EditorViewMode` (`EDIT`, `PREVIEW`) и `EditorPresenter` (открытие документа, отслеживание несохранённых изменений, переключение режимов и сохранение).
* **Оконный каркас Windows 11 (`Main.kt`):**
    * Реализует главное окно `JFrame` (`Markor-win — Windows 11`) с панелью разделов (`Files`, `To-Do`, `QuickNote`, `More`), списком файлов/папок и строкой поиска слева, а также редактором (`JTextArea`) и HTML-предпросмотром (`JEditorPane`) справа.

## Потоки данных и экраны

1. **Навигация по папкам (`Files`):** действие пользователя в UI -> вызов метода `FilesPresenter` (`openFolder`, `navigateUp`, `updateSearchQuery`, `selectTab`) -> обращение к `LocalMarkorMvpController` -> обновление `FilesUiState` -> перерисовка списка и строки пути.
2. **Работа с документом (`Edit` / `Preview`):** выбор файла или быстрый вход в `todo.txt` / `QuickNote.md` -> `EditorPresenter.openDocument(...)` -> правки в `JTextArea` обновляют `hasUnsavedChanges` -> переключение в `PREVIEW` рендерит HTML через `renderPreview(...)` -> `Save` записывает файл на диск через `saveFile(...)`.
3. **Тестирование:** логика контроллера и презентеров проверяется юнит-тестами (`.\gradlew.bat test`) без запуска графического окна.