# Чек-лист ревью

Проверь изменения PR по каждой зоне ниже. Где решение проекта расходится со стандартом,
прав проект. Каждое отступление от стандарта или правила проекта — замечание.

## 1. Код
Проверь, что код следует стандартам
[Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html),
[корутины в Android](https://developer.android.com/kotlin/coroutines/coroutines-best-practices),
[Compose API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md),
[Compose component guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-component-api-guidelines.md)
и правилам проекта: разделы «Комментарии в коде» и «Как работаем» в `CLAUDE.md`, цвета и шрифт —
`docs/ux/theme.md`.

## 2. Архитектура
Проверь, что код следует [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html),
[Guide to app architecture](https://developer.android.com/topic/architecture),
`docs/adr/ADR-002`…`ADR-004` и «Архитектурным правилам» в `CLAUDE.md`. Отступления
от Clean Architecture, принятые в ADR:
- слой представления — MVVM с одним неизменяемым `UiState` на экран, не MVI;
- юскейс заводится, только если оркеструет несколько портов или содержит доменный расчёт,
  одиночный вызов репозитория ViewModel делает сам;
- слои — пакеты одного модуля, поэтому правило зависимостей проверь сам: в пакете
  `app/src/main/java/com/jaaliska/activitycalendar/` команды
  `grep -rn "^import android\|^import androidx" domain` и
  `grep -rn "^import com.jaaliska.activitycalendar.data" ui domain` должны вернуть пустоту;
- зависимости собирает ручной `AppContainer`, без DI-фреймворка (ADR-003).

## 3. Безопасность и Google Play
Проверь, что код следует [Android security tips](https://developer.android.com/privacy-and-security/security-tips)
и политикам Play [User Data](https://support.google.com/googleplay/android-developer/answer/10144311)
и [Health permissions](https://support.google.com/googleplay/android-developer/answer/12991134),
а PR не противоречит обещаниям пользователю в `site/activity-calendar/privacy.html`,
`play/console-answers.md`, `docs/store-listing.md` и принципах `docs/product-vision.md`.
Обязательно проверь:
- в итоговом манифесте нет `INTERNET`, в том числе от новой библиотеки:
  `./gradlew processDebugMainManifest`, файл
  `app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml`;
- всё, что приложение читает, включая данные без разрешения, перечислено в политике
  и `console-answers.md`;
- `backup_rules.xml` и `data_extraction_rules.xml` по-прежнему исключают из облачной копии всё;
- в публичный репозиторий не попали данные тестировщиков, реальные идентификаторы и координаты.

## 4. Поведение и DoD
Проверь, что:
- выполнены DoD issue и решения из её комментариев, а что не сделано или не проверено,
  написано в описании PR;
- соблюдены правила данных из «Архитектурных правил» `CLAUDE.md` и `docs/data-model-notes.md`;
- экраны и их состояния соответствуют `docs/ux/information-architecture.md`, крупный шрифт —
  `docs/ux/theme.md`;
- документы обновлены по правилам раздела «GitHub» в `CLAUDE.md`, видимое поведение —
  в `docs/features.md`.
