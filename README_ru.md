# DeskUI 2.0

![Latest release](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Frepo.arial.su%2Freleases%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&query=%2F%2Fmetadata%2Fversioning%2Frelease&label=Latest%20release&style=for-the-badge&color=6366f1)
![Latest version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo.arial.su%2Fsnapshots%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&label=Latest%20version&style=for-the-badge&color=6366f1)

[English](README.md) | [Русский](README_ru.md) | [AI-инструкция разработчика кита (AGENTS.md)](AGENTS.md) | [AI-инструкция пользователя кита](docs/AGENTS_CONSUMER.md)

**DeskUI** — модульный **JavaFX 21+ UI Kit** на семантических дизайн-токенах для быстрого создания современных десктопных интерфейсов на чистом Java/Kotlin без громоздкого FXML. Поддерживает **светлую и тёмную тему из коробки** и архитектуру **кардинальной смены визуального стиля на лету** (от строгого корпоративного SaaS-интерфейса `StudioTheme` до игрового детского интерфейса `KidsTheme` с тактильными 3D-кнопками и шрифтом Nunito для детей).

---

## Модульная структура

| Модуль | Артефакт | Назначение |
|---|---|---|
| **Core** | `deskui-core` | Движок тем (`DeskTheme`, `DeskThemeManager`, `ColorMode`, `ThemePalette`, `MotionProfile`, `BackdropRenderer`), базовая тема `StudioTheme` (Light & Dark), реактивная локализация `DeskI18n` (RU/EN), каталог из 52+ векторных иконок `Icons`, фабрика примитивов `Ui` и утилиты |
| **Controls** | `deskui-controls` | 22+ универсальных компонента: `SegmentedControl`, `SelectableTile`, `SplitActionButton`, `ChipGroup`, `FormField`, `SearchBar`, `PasswordInputField`, `NumberSpinnerField`, `AnswerInputField`, `KeyPad`, `ToggleSwitch`, `SliderField`, `TagInputField`, `RatingControl`, `DateRangePicker`, `StatusChip`, `Avatar`, `Badge`, `KeyValueList`, `EmptyState`, `AccordionPane`, `TimelineView`, `Callout`, `FeedbackBanner`, `SegmentedProgressBar`, `StepIndicator`, `ProgressRing`, `Skeletons`, `CursorHint`, `ModalDialog`, `Drawer`, `Popover`, `CommandPalette` (`Ctrl+K`) |
| **Layout** | `deskui-layout` | Оболочка приложения `WorkspaceShell` (сайдбар, minimal-режим, динамический хром и процедурный Canvas-фон темы, тосты), `ResponsiveColumns`, `ResponsiveGrid`, `TabStrip`, `Breadcrumbs` |
| **Data** | `deskui-data` | `DataTable` (независимый ресайз колонок, анимированные разделители, меню видимости столбцов, подсветка поиска, бейдж/спарклайн/экшен-колонки) и синхронизированный `PaginationBar` |
| **Charts** | `deskui-charts` | Интерактивные графики `Charts` (`TrendPlot` с drag-to-zoom, кольцевые индикаторы, KPI-карточки, горизонтальные и сегментированные бары), `Sparkline`, матрица `HeatmapGrid` |
| **Kids Theme** | `deskui-theme-kids` | Детская игровая тема `KidsTheme` (светлый режим *Sunny Classroom* и тёмный *Space Explorer*): встроенный округлый шрифт `Nunito`, 3D-кнопки и плитки с физическим нажатием, скруглённые карточки, математический/звёздный паттерн фона и пружинящие анимации |
| **All-in-One** | `deskui-all` | Зонтичный модуль со всеми библиотеками + фасад `DeskKit` и тема `NORDIC_THEME` |
| **Demo** | `deskui-demo` | Интерактивная витрина всех компонентов + готовый кейс **«Тренажёр таблицы умножения»** |

---

## Быстрый старт

### 1. Запуск интерактивного Demo-приложения
```bash
./gradlew :deskui-demo:run
```

### 2. Подключение к вашему проекту

```kotlin
repositories {
    maven("https://repo.arial.su/releases")
    maven("https://repo.arial.su/snapshots")
    // или maven("https://jitpack.io")
}

dependencies {
    // Весь UI Kit одной зависимостью (включая KidsTheme):
    implementation("desk.ui:deskui-all:<version>")

    // Или только нужные модули:
    // implementation("desk.ui:deskui-core:<version>")
    // implementation("desk.ui:deskui-controls:<version>")
    // implementation("desk.ui:deskui-layout:<version>")
}
```

### 3. Пример переключения тем и Светлого / Тёмного режима

```java
var shell = new WorkspaceShell("Таблица умножения", Icons.ROCKET, "DeskUI 2.0", null);
shell.addColorModeToggle(); // Кнопка Солнце/Луна в шапке из коробки

var scene = new Scene(shell, 1200, 780);
DeskKit.init(scene, KidsTheme.INSTANCE, ColorMode.LIGHT);

// Кардинальная смена стиля всего интерфейса одной строкой без изменения кода экранов:
DeskThemeManager.setTheme(StudioTheme.INSTANCE); // Строгий SaaS-интерфейс
DeskThemeManager.setTheme(KidsTheme.INSTANCE);   // Детский игровой интерфейс (10 лет)

// Светлая / Тёмная тема из коробки:
DeskThemeManager.setColorMode(ColorMode.DARK);
DeskThemeManager.toggleColorMode();
```

### 4. Создание собственной темы

```java
DeskTheme custom = CustomDeskTheme.builder("ocean", "Ocean Breeze")
    .extendStudioWith(lightCssUrl, darkCssUrl)
    .palette(lightPalette, darkPalette)
    .motion(MotionProfile.playful())
    .drawHairlineChrome(false)
    .backdrop(BackdropRenderer.NONE)
    .surfaceCornerRadius(14.0)
    .build();

DeskThemeManager.setTheme(custom);
```

### 5. Раунд без счётчика ошибок

Оставь разбор ошибок для экрана результатов. Компактный индикатор показывает номер вопроса
и одну полоску: она продвигается после каждого ответа, правильного или нет.

```java
var progress = SegmentedProgressBar.compact(8);
progress.update(2, List.of(StepState.CORRECT, StepState.WRONG));
// «Вопрос 3 из 8»; заполнено 2/8 полоски.
```

`StepState` — это `SegmentedProgressBar.StepState`. Обычный `new SegmentedProgressBar(8)` по-прежнему
показывает отдельные сегменты и счётчики. Клавиша Tab перемещает фокус между плитками:
рамка отмечает текущий ответ и не сдвигает соседние элементы. [Светлая и тёмная темы: до и после](docs/practice-controls/README.md).

---

## Требования
- **JDK 21** или выше
- Любой язык JVM (Java, Kotlin, Scala)
