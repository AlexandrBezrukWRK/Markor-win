# Markor-win

Десктопный редактор заметок и задач для Windows 11 на Kotlin/JVM с архитектурой MVP и локальным хранением файлов.

## Состав проекта

* `src/main/kotlin/markor/mvp/` — контроллеры и логика работы с файловой системой, сохранением, `todo.txt` и предпросмотром Markdown (`LocalMarkorMvpController`).
* `src/main/kotlin/markor/ui/` — модели состояний, презентеры (`FilesPresenter`, `EditorPresenter`) и оконный интерфейс на Swing (`Main.kt`).
* `src/test/kotlin/` — юнит-тесты логики и презентеров.
* `docs/` — документация по архитектуре, синтаксису предпросмотра и отчёты разработки.

## Сборка и запуск тестов

```powershell
.\gradlew.bat test