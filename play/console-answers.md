# Ответы для Play Console

Готовые ответы на две формы раздела **App content**. Текст на английском вставляется в консоль
как есть. Сверено 2026-12-16 с политикой конфиденциальности, манифестом и кодом.

## Data safety

**Does your app collect or share any of the required user data types?** — **No.**

После «No» вопросы о шифровании и удалении данных не появляются. Остаётся ссылка на политику:

```
https://amberfox.dev/activity-calendar/privacy
```

Почему «No» — по определениям Google:

- **Collect** — это передача данных с телефона. У приложения нет разрешения `INTERNET`
  (проверено в итоговом манифесте), передать что-либо оно не может. Данные, которые
  обрабатываются только на телефоне, Google указывать не требует.
- **Share** — передача данных третьей стороне. Экспорт CSV — действие самого пользователя:
  он выбирает файл в системном диалоге сохранения и ожидает, что данные туда уйдут.
  Это прямое исключение из правил Google.
- Чтение из Health Connect — тоже не сбор: данные остаются в личном хранилище приложения
  на телефоне.
- Страна SIM-карты читается при первом запуске, чтобы выбрать километры или мили. Разрешения
  для этого не нужно, хранится только выбранная единица, с телефона ничего не уходит.

Если что-то из этого изменится — появится аналитика, отчёты о сбоях или сеть, — форму
придётся заполнять заново, и ответ станет «Yes».

## Health apps

### Health features

Отметить: **Health and fitness → Activity and Fitness**.

Остальное не отмечать: питания, сна, цикла, медицины и исследований в приложении нет.

### Health Connect permissions

Приложение запрашивает четыре разрешения. Первые два относятся к группе
**Activity and fitness**. Последние два Google считает дополнительными. Если консоль просит
обоснование и для них, текст ниже.

**Exercise** (`READ_EXERCISE`)

```
The app's only feature is a month calendar of the user's past workouts. It reads exercise sessions (activity type, start and end time, and title) to show an icon for each workout on the day it happened, to list a day's workouts when the user taps that day, and to sum up the last 7 days by sport. The app only reads. It never writes to or deletes from Health Connect, and the data stays on the device.
```

**Distance** (`READ_DISTANCE`)

```
Distance is shown next to each workout in the day view and summed per sport in the 7-day summary. The app reads only the distance recorded during each exercise session, from the same app that recorded that session. No other distance data is used.
```

**Read health data history** (`READ_HEALTH_DATA_HISTORY`)

Запрашивается только там, где Health Connect его поддерживает; декларация не меняется.

```
The app's purpose is to let the user page back through their workout history to any month of any year. Without this permission it could show only the last 30 days, which defeats the purpose of the calendar. With it, the app reads only older exercise sessions and their distance. No other data types are read.
```

**Read health data in the background** (`READ_HEALTH_DATA_IN_BACKGROUND`)

```
A background job runs about every 6 hours and reads new and changed exercise sessions, so the calendar is already up to date when the user opens it, and workouts deleted in the source app also disappear from the calendar. The permission is optional: without it, the app reads Health Connect each time it is opened, and everything else works the same.
```

### Если спросят о назначении

Use case: **Fitness, wellness and coaching**: приложение помогает пользователю следить
за своими тренировками. Рекламы, продажи и передачи данных нет. Нет и синхронизации между
устройствами или платформами, которую Google запрещает: приложение только читает.
