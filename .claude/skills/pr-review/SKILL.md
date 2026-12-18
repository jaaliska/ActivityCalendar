---
name: pr-review
description: Ревью pull request ActivityCalendar — /code-review, дополненный чек-листом проекта (код, архитектура, безопасность и Google Play, поведение и DoD issue). Вызывать командой /pr-review N в чате-ревьюере, где N — номер PR.
---

# Ревью PR

1. Прочитай issue, которую закрывает PR, и [checklist.md](checklist.md).
2. Запусти `/code-review medium N`; если PR трогает импорт, синк, базу или разрешения — `high`.
3. Пройди PR по чек-листу и добавь найденное к замечаниям `/code-review`.
