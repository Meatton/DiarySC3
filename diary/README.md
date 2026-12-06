# School Diary — Android App

Полное пошаговое руководство по сборке и запуску приложения для отслеживания школьного расписания.

---

## Что внутри

```
diary/
├── app/
│   ├── src/main/java/com/example/diary/
│   │   ├── MainActivity.kt           — Точка входа, навигация
│   │   ├── data/
│   │   │   ├── entity/ScheduleItem.kt    — Модель данных (урок/событие)
│   │   │   ├── dao/ScheduleDao.kt        — Room DAO (CRUD)
│   │   │   ├── database/AppDatabase.kt   — Room база данных
│   │   │   └── repository/ScheduleRepository.kt — Репозиторий
│   │   ├── ui/
│   │   │   ├── now/NowScreen.kt          — Экран "Сейчас"
│   │   │   ├── schedule/ScheduleScreen.kt — Экран "Расписание"
│   │   │   ├── edit/EditScreen.kt        — Редактирование
│   │   │   ├── theme/                    — iOS-стиль тема
│   │   │   └── components/               — Переиспользуемые компоненты
│   │   ├── utils/ScheduleCalculator.kt   — Калькулятор времени
│   │   ├── viewmodel/ScheduleViewModel.kt — ViewModel
│   │   └── widget/DiaryWidget.kt         — Виджет на рабочий стол
│   └── src/main/res/                     — Ресурсы (layout, values, drawable)
├── build.gradle.kts                      — Конфиг проекта
├── settings.gradle.kts                   — Подключённые модули
└── gradle.properties                     — Опции Gradle
```

---

## Шаг 1: Установка Android Studio

1. Скачайте Android Studio с официального сайта: https://developer.android.com/studio
2. Запустите установщик и следуйте инструкциям.
3. При первом запуске Android Studio установит SDK и эмулятор.

---

## Шаг 2: Открытие проекта

1. Запустите Android Studio.
2. Выберите **File → Open**.
3. Перейдите в папку `C:\diary` и нажмите **OK**.
4. Дождитесь синхронизации Gradle (внизу будет прогресс-бар).

---

## Шаг 3: Настройка SDK

Убедитесь, что установлены следующие компоненты (Tools → SDK Manager):

- **SDK Platform**: Android 14.0 (API 34)
- **SDK Build-Tools**: 34.0.0
- **Android SDK Command-line Tools**

---

## Шаг 4: Запуск на эмуляторе

1. Создайте эмулятор: **Tools → Device Manager → Create Device**.
2. Выберите устройство (например, **Pixel 6**).
3. Выберите образ системы (API 34, recommended).
4. Нажмите **Finish**.
5. Нажмите зелёную кнопку **Run** (▶) в Android Studio.

---

## Шаг 5: Запуск на реальном устройстве

1. Включите **Developer Options** на телефоне:
   - Settings → About phone → нажмите 7 раз на "Build number".
2. Включите **USB Debugging**:
   - Settings → Developer options → USB debugging → ON.
3. Подключите телефон по USB.
4. Разрешите отладку на экране телефона.
5. Нажмите **Run** в Android Studio и выберите ваше устройство.

---

## Архитектура приложения

### MVVM (Model-View-ViewModel)

```
View (Compose Screens)
    ↓ наблюдает
ViewModel (ScheduleViewModel)
    ↓ использует
Repository (ScheduleRepository)
    ↓ обращается к
Room Database (ScheduleDao → ScheduleItem)
```

### Компоненты

| Компонент | Описание |
|-----------|----------|
| **ScheduleItem** | Модель: название, время начала/конца, дни недели, тип, цвет |
| **ScheduleDao** | Интерфейс Room для CRUD-операций |
| **AppDatabase** | Singleton Room базы данных |
| **ScheduleRepository** | Абстракция над DAO |
| **ScheduleViewModel** | Business-логика, StateFlow для UI |
| **NowScreen** | Экран "Сейчас" с таймером |
| **ScheduleScreen** | Экран "Расписание" по дням недели |
| **EditScreen** | Добавление/редактирование уроков |
| **DiaryWidget** | Виджет на домашний экран |

---

## Функциональность

### Экран "Now" (Сейчас)

- Показывает текущий урок с круговым прогресс-баром
- Обратный отсчёт до конца урока (минуты:секунды)
- Список ближайших событий ("Up Next")
- Превью расписания на сегодня

### Экран "Schedule" (Расписание)

- Выбор дня недели (Mon–Sun) чипами
- Список уроков на выбранный день
- Добавление, редактирование, удаление
- Цветовая индикация по типам

### Экран редактирования

- Поля: название, время начала/конца (number picker)
- Тип: Lesson, Break, Lunch, Extra
- Дни недели (мультивыбор)
- Цвет (8 вариантов)

### Виджет

- Показывает текущий урок и оставшееся время
- Следующий урок с временем начала
- Автообновление каждые 30 минут

---

## Дизайн

Стиль вдохновлён iOS:

- **Цвета**: белый (#FFFFFF), светло-серый (#F5F5F7), синий (#007AFF)
- **Скруглённые углы**: 16dp для карточек, 20dp для чипов
- **Тонкие шрифты**: Regular, SemiBold, Bold
- **Минимализм**: много белого пространства, тонкие разделители

---

## Возможные улучшения

1. **Push-уведомления** — напоминание за 5 минут до урока
2. **Экспорт/импорт** расписания (JSON, CSV)
3. **Тёмная тема** — полностью реализована в ColorScheme
4. **Голосовой ввод** для добавления уроков
5. **Иконки предметов** — математика, физика, английский и т.д.
6. **Статистика** — сколько часов осталось до конца недели
7. **Синхронизация** с Google Calendar

---

## Устранение неполадок

| Проблема | Решение |
|----------|---------|
| Gradle sync failed | File → Invalidate Caches → Restart |
| SDK not found | Tools → SDK Manager → установить API 34 |
| Эмулятор не запускается | Включите Virtualization в BIOS |
| Ошибка KSP | Убедитесь, что версия KSP совпадает с Kotlin |

---

## Лицензия

MIT
