# Отчёт за день — Markor-win (Windows 11)

- **Дата:** 6 декабря 2026
- **Репозиторий:** `AlexandrBezrukWRK/Markor-win`
- **Стек:** Kotlin (JVM), Gradle 7.1, Swing (`JFrame`), стандартный Java NIO

## Что сделано

* Исправлен `NullPointerException` при инициализации `FilesPresenter` (`FilesScreenModels.kt`) за счёт прямого создания `FilesUiState` в `loadFolder(...)` вместо преждевременного вызова `state.copy(...)`.
* Добавлены модели и презентер редактора (`EditorUiState`, `EditorViewMode.EDIT`, `EditorViewMode.PREVIEW`, `EditorPresenter`) и юнит-тесты `EditorPresenterTest`.
* Собран оконный каркас под Windows 11 (`Main.kt`) с разделами `Files`, `To-Do`, `QuickNote`, `More`, списком файлов/папок, поиском, редактированием и переключением режимов `Edit` / `Preview`.
* Переключён предпросмотр на `JEditorPane` (`text/html`) и расширен `SimpleMarkdownPreviewRenderer` в `LocalMarkorMvpController.kt` для заголовков `H1`–`H6`, горизонтальной черты `---`, жирного/курсивного выделения, инлайн-кода и экранирования спецсимволов.
* Зафиксированы ссылки на репозиторий и коммит в блокноте `markor для win 11`.

## Текущий статус

* Основные сценарии `Files`, `Editor`, `Edit` / `Preview` и сохранение файлов работают.
* В планах после паузы: списки/чекбоксы в предпросмотре, доработка `To-Do` и `QuickNote`, расширение тестов.