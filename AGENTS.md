# AGENTS.md — Инженерный регламент и архитектура для AI-агентов, разрабатывающих DeskUI

> **Контекст репозитория**: Ты работаешь внутри исходного кода самой библиотеки **DeskUI 2.0** (модульный JavaFX 21+ UI Kit).
> Этот документ задаёт **строгие архитектурные инварианты, внутренние контракты движка тем, ограничения JavaFX CSS/Skin/VirtualFlow, правила управления памятью и протоколы верификации**, которым обязан следовать каждый AI-агент при доработке существующих и создании новых компонентов, тем и модулей DeskUI.
>
> *(Инструкция для агентов, создающих пользовательские приложения **на базе** DeskUI, находится в [docs/AGENTS_CONSUMER.md](docs/AGENTS_CONSUMER.md) — при изменении публичного API обновляй оба файла синхронно!)*

---

## 1. Сборка, `build-logic`, JPMS и CI/CD публикация

### 1.1. Технологический стек
* **JDK**: строго **Java 21** (`javaVersion=21` одновременно в корневом `gradle.properties` и `build-logic/gradle.properties`).
* **JavaFX**: `21.0.10` (`org.openjfx.javafxplugin` `0.1.0`, подключён только базовый модуль `javafx.controls`, транзитивно дающий `javafx.base` и `javafx.graphics` — **не добавляй** тяжёлые `javafx.web` или `javafx.media` в библиотечные модули!).
* **Gradle**: `9.9.3` (Kotlin DSL + Version Catalog `gradle/libs.versions.toml` + `TYPESAFE_PROJECT_ACCESSORS`).
* **Тестирование**: JUnit Jupiter `5.11.4` + реальный JavaFX Toolkit smoke-тест рендеринга и CSS.

### 1.2. Convention-плагины в `build-logic`
* `id("deskui.base")`:
  * Настраивает Java 21 toolchain, кодировку `UTF-8`, флаг `-parameters` и JUnit 5.
  * **Автоматически генерирует JPMS `Automatic-Module-Name`** в `MANIFEST.MF` каждого JAR по формуле `desk.ui.<имя-без-deskui-через-точку>` (например, `deskui-theme-kids` → `desk.ui.theme.kids`).
* `id("deskui.javafx")`: подключает `javafx.controls` нужной версии под текущую ОС.
* `id("deskui.publishing")`:
  * Применяет `deskui.base` + `maven-publish`, собирает `withSourcesJar()` и публикует артефакты `desk.ui:<module-name>:<version>` в **GitHub Packages** и **Reposilite** (`https://repo.arial.su/snapshots|releases`).
  * **КРИТИЧЕСКОЕ ПРАВИЛО ПУБЛИКАЦИИ**:
    * Все библиотечные модули (`core`, `controls`, `layout`, `data`, `charts`, `theme-*`, `all`) **обязаны** применять `id("deskui.publishing")` и `id("deskui.javafx")`.
    * Демо-модуль `deskui-demo` (и любые будущие тестовые песочницы) **КАТЕГОРИЧЕСКИ НЕ ДОЛЖНЫ** применять `id("deskui.publishing")` (только `application`, `id("deskui.base")`, `id("deskui.javafx")`), иначе CI-пайплайн `.github/workflows/publish.yml` опубликует демо-приложение в Maven-репозиторий!

### 1.3. Строгий ациклический граф модулей (Module DAG) и Zero Split Packages

В Java Platform Module System (JPMS) **запрещены split-пакеты** (два разных JAR не имеют права содержать классы в одном и том же Java-пакете!). Соблюдай направленный граф зависимостей без циклов:

```text
                       ┌───────────────┐
                       │  deskui-core  │  (desk.ui.core, .theme, .icon, .i18n, .util)
                       └───────┬───────┘
               ┌───────────────┴───────────────┐
               ▼                               ▼
     ┌───────────────────┐           ┌───────────────────┐
     │  deskui-controls  │           │ deskui-theme-kids │  (и любые deskui-theme-*)
     └─────────┬─────────┘           └─────────┬─────────┘
   ┌───────────┼───────────┐                   │
   ▼           ▼           ▼                   │
┌──────┐   ┌───────┐   ┌────────┐              │
│layout│   │ data  │   │ charts │              │
└──┬───┘   └───┬───┘   └───┬────┘              │
   └───────────┴─────┬─────┴───────────────────┘
                     ▼
               ┌────────────┐
               │ deskui-all │  (desk.ui.all.DeskKit)
               └─────┬──────┘
                     ▼
               ┌─────────────┐
               │ deskui-demo │  (desk.ui.demo, desk.ui.demo.page)
               └─────────────┘
```

* **Запрет обратных связей**:
  * `deskui-core` **никогда** не импортирует ничего из `controls`, `layout`, `data`, `charts`.
  * `deskui-controls` **никогда** не импортирует `WorkspaceShell` (из `layout`) или `DataTable` (из `data`)!
  * Как модули взаимодействуют без циклических ссылок? Через **SPI-интерфейсы и реестры в `deskui-core`**:
    1. `desk.ui.util.OverlayHost` — интерфейс, который реализует `WorkspaceShell` (в `layout`), а используют `ModalDialog`, `Drawer`, `CommandPalette`, `CursorHint` (в `controls`).
    2. `desk.ui.util.ScrollDismissRegistry` — шина уведомлений о начале плавного скролла в `SmoothPageScroll` / `SmoothListScroll` (`core`), на которую подписывается `CursorHint` (`controls`), чтобы прятать подсказки при прокрутке.
    3. `Node.getProperties()` с константными ключами (например, `"deskui-row-height"`), через которые `Skeletons.showTableLoading(table, rows)` в `controls` читает высоту строки `DataTable` без импорта `deskui-data`.
  * Новые темы (`deskui-theme-*`) зависят **только** от `deskui-core` (`api(projects.deskuiCore)`), потому что стилизуют все компоненты через CSS-селекторы и контракт `DeskTheme`.

---

## 2. Внутреннее устройство движка тем (5 измерений темизации)

DeskUI спроектирован так, чтобы **одна строка** `DeskThemeManager.setTheme(...)` могла превратить строгий корпоративный интерфейс (`StudioTheme`) в детский игровой интерфейс для 10-летних детей (`KidsTheme`) как в светлом (`ColorMode.LIGHT`), так и в тёмном (`ColorMode.DARK`) режиме, **не пересоздавая `Scene` и не трогая код экранов**.

Это работает благодаря синхронному переключению **5 уровней**:

### Уровень 1. Слоёный стек CSS-таблиц (`DeskTheme.stylesheets(ColorMode)`)
Порядок загрузки CSS в `Scene.getStylesheets()` критически важен:
1. **Таблица палитры режима** (например, `desk-light.css` / `desk-dark.css` или `kids-light.css` / `kids-dark.css`) — объявляет на `.root` значения всех цветовых токенов `-desk-*`.
2. **Базовая структурная таблица всех компонентов** (`/desk/ui/css/desk-base.css`) — описывает геометрию, отступы, состояния и цвета всех 38+ компонентов кита **исключительно через токены `-desk-*`**.
3. **Опциональная структурная таблица темы** (например, `/desk/ui/theme/kids/kids-theme.css`) — переопределяет шрифты (`Nunito`), радиусы скругления (`8px → 18px`), толщины рамок и добавляет физическую 3D-кромку аркадных кнопок (`-fx-background-insets`).

> **Инвариант `DeskThemeManager.applyToScene`**: менеджер тем удаляет из `scene.getStylesheets()` только управляемые таблицы зарегистрированных тем DeskUI и **сохраняет** любые пользовательские CSS-файлы, которые разработчик приложения добавил поверх кита. Кроме того, на `scene.getRoot()` автоматически выставляются CSS-классы `.theme-<id>` и `.mode-light` / `.mode-dark`, а при заданном `setAccentOverride(Color)` — inline-переменные `-desk-accent*`.

### Уровень 2. Программная палитра `ThemePalette` + `revisionProperty()` (Для Canvas и Shape)
JavaFX `Canvas` (`GraphicsContext2D`) и процедурные `Shape` в Java-коде **не умеют** читать CSS-переменные `-desk-*`.
* **Правило**: Любой компонент, рисующий на `Canvas` или задающий `Paint` в Java (`WorkspaceShell`, `Charts.TrendPlot`, `Sparkline`, `ProgressRing`, `Skeletons`, `DataTable.AnimatedDivider`), **ОБЯЗАН**:
  1. Брать цвета и имя шрифта из `DeskThemeManager.palette()` (`workspaceBg`, `surfaceBg`, `ink`, `mutedInk`, `hairline`, `gridLine`, `accent`, `success`, `warning`, `danger`, `purple`, `shimmerBase`, `shimmerHighlight`, `fontFamily`).
  2. Подписаться на `DeskThemeManager.revisionProperty().addListener((o, a, b) -> draw())`, чтобы мгновенно перерисоваться в момент переключения темы, `ColorMode` или кастомного акцента!

### Уровень 3. Хром оболочки (`DeskTheme.drawHairlineChrome()`)
* В `StudioTheme` возвращает `true` — `WorkspaceShell.drawChrome()` рисует субпиксельные (`Math.floor(...) + 0.5`) линии толщиной `1px` цветом `palette.hairline()` между сайдбаром, шапкой и футером.
* В `KidsTheme` возвращает `false` — `chrome` Canvas очищается, оставляя открытое воздушное пространство с плавающими скруглёнными карточками и пилюлями навигации.

### Уровень 4. Процедурный фон (`DeskTheme.backdropRenderer()`)
* `WorkspaceShell` делегирует отрисовку фонового `Canvas` (`decorativeBackdrop`, лежащего под `ScrollPane`) активной теме: `theme.backdropRenderer().render(g, width, height, palette, mode)`.
* **Требование к `BackdropRenderer`**: детерминированный сид (`new SplittableRandom(FIXED_SEED)`), чтобы при ресайзе окна паттерн фона не «прыгал» и не мерцал на каждом кадре!

### Уровень 5. Профиль движения (`DeskTheme.motion()` / `MotionProfile`)
* Управляет длительностями (`fast`, `medium`, `slow`), кривыми (`standardEasing`, `expressiveEasing`) и флагом `tactileBounce`.
* Все переходы в компонентах (`SegmentedControl`, `TabStrip`, `ToggleSwitch`, `ModalDialog`, `Drawer`, `ProgressRing`, `FxAnimations.popIn` / `pulse`) обязаны брать тайминги и `Interpolator` из `DeskThemeManager.motion()`, а не хардкодить `Duration.millis(200)`.

---

## 3. Жёсткие ограничения и ловушки JavaFX CSS Engine

Нарушение любого из этих пунктов приводит к спаму `WARNING: CSS Error parsing...` от `javafx.css.CssParser` в `stderr` или к визуальным багам:

1. **Looked-up переменные (`-desk-*`) работают ТОЛЬКО для цветов (`Color` / `Paint`)!**
   * ✅ **МОЖНО**:
     ```css
     -fx-background-color: -desk-surface;
     -fx-background-color: -desk-frame-outer, -desk-frame-shell, -desk-accent, -desk-surface;
     -fx-background-color: linear-gradient(to bottom, -desk-accent-top, -desk-accent);
     -fx-effect: dropshadow(gaussian, -desk-shadow-medium, 12, 0, 0, 3);
     ```
   * ❌ **КАТЕГОРИЧЕСКИ НЕЛЬЗЯ** (вызовет ошибку парсера JavaFX!):
     ```css
     /* НЕ РАБОТАЕТ В JAVAFX: числа, радиусы, отступы и имена шрифтов НЕ могут быть переменными! */
     -fx-background-radius: -desk-radius;   /* ОШИБКА! */
     -fx-font-family: -desk-font;           /* ОШИБКА! */
     -fx-border-width: -desk-border-width;  /* ОШИБКА! */
     ```
2. **Никакого веб-CSS3 синтаксиса**:
   * В JavaFX CSS **не существует** `var(--token)`, `rem`, `em` (лучше `px` или числа без единиц), `box-shadow`, `outline`, `transition`, `transform`, `display: flex`, `gap`, `rgba(#hex, 0.5)`. Используй только документированные `-fx-*` свойства и `rgba(r, g, b, a)`.
3. **Наследование шрифтов и подсемейства TTF в JavaFX**:
   * В `desk-base.css` свойство `-fx-font-family: "Segoe UI";` задаётся **только один раз на `.root`** (плюс моноширинный `"Consolas"` на `.inline-code`). Не пиши `-fx-font-family` на `.button`, `.label`, `.table-cell` или `.combo-box-popup` — иначе при включении `KidsTheme` (`Nunito`) эти элементы останутся на `Segoe UI`!
   * Особенность `Font.loadFont(...)` в JavaFX 21: TTF-файлы весов 400 (`Regular`) и 700 (`Bold`) регистрируются под общим семейством `"Nunito"`, а веса 600, 800 и 900 регистрируются в JavaFX под именами семейств `"Nunito SemiBold"`, `"Nunito ExtraBold"`, `"Nunito Black"`. Учитывай это в CSS тем!
4. **Защита от 3D-кромки `KidsTheme` для мелких вложенных кнопок**:
   * В `kids-theme.css` селектор `.button` превращает обычные кнопки в объёмные 3D-аркадные клавиши высотой `42px` с многослойным `-fx-background-insets` и сдвигом `:pressed { -fx-translate-y: 1.5; }`.
   * **Обязательное правило**: если ты создаёшь новый составной контрол, внутри которого есть маленькая плоская вспомогательная `Button` (например, крестик удаления, кнопка шага, заголовок вкладки, элемент списка), либо используй `Ui.iconButton(...)` (класс `.icon-button` уже сброшен), либо **обязательно добавь класс этой кнопки в блок сброса плоских кнопок в `kids-theme.css`** (`-fx-translate-y: 0; -fx-background-insets: 0; -fx-background-color: transparent;`)!
5. **Защита от прыжков вёрстки при смене толщины рамки (Layered Backgrounds Pattern)**:
   * Если карточка или плитка при выборе (`:selected`, `:correct`, `:wrong`, `:focus-within`) должна менять толщину обводки с `1px` на `1.5px` или `2px`, **не меняй `-fx-border-width`**, так как это изменит `prefHeight`/`prefWidth` узла и заставит соседние элементы дёргаться!
   * Вместо этого используй технику слоёного фона с `-fx-border-width: 0` (см. `.button.selectable-tile` и `.answer-field` в `desk-base.css`):
     ```css
     /* Спокойное состояние: 1px обводка через нижний слой фона */
     -fx-background-color: -desk-rule, -desk-surface;
     -fx-background-insets: 0, 1;
     -fx-background-radius: 10, 9;
     /* Выбранное состояние: 1.5px обводка БЕЗ изменения внешних габаритов узла! */
     -fx-background-color: -desk-accent, -desk-accent-wash;
     -fx-background-insets: 0, 1.5;
     -fx-background-radius: 10, 8.5;
     ```

---

## 4. Стандарты проектирования JavaFX-компонентов в DeskUI

### 4.1. CSS `PseudoClass` вместо мутации `getStyleClass()`
* Для всех динамических состояний контрола (`:selected`, `:current`, `:active`, `:correct`, `:wrong`, `:dimmed`, `:locked`, `:invalid`, `:focus-within`, `:completed`, `:compact`) объявляй статическую константу:
  ```java
  private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");
  // Переключение за O(1) без полного перестроения CSS-дерева:
  pseudoClassStateChanged(ACTIVE, isActive);
  ```
* `getStyleClass().add/remove(...)` допускается только для статических вариантов/тонов компонента (`primary`, `danger`, `chip-success`), задаваемых при конструировании или редкой смене конфигурации.

### 4.2. Корректный расчёт высоты переноса текста (`WrapText` в адаптивных сетках)
В JavaFX стандартный `Button` или кастомный `Region` со вложенным `Label(wrapText = true)` внутри процентных колонок (`GridPane`, `ResponsiveGrid`, `ResponsiveColumns`) часто схлопывает текст в одну строку с `...` или обрезает снизу.
* **Решение (эталон — `SelectableTile` и `ResponsiveGrid`)**:
  1. На вложенных `Label` вызывай `setWrapText(true)`, `setMinWidth(0)` и `setMinHeight(Region.USE_PREF_SIZE)`.
  2. Переопределяй в контейнере/контроле:
     ```java
     @Override
     public Orientation getContentBias() {
         return Orientation.HORIZONTAL;
     }

     @Override
     protected double computeMinHeight(double width) {
         return computePrefHeight(width);
     }
     ```
  3. В `computePrefHeight(double width)` вычисляй высоту дочернего контента с учётом реальной доступной ширины `width - snappedLeftInset() - snappedRightInset()`.

### 4.3. Неразрушающая блокировка ввода (`setLocked` вместо `setDisable`)
* В обучающих, тестовых и верификационных компонентах (`SelectableTile`, `AnswerInputField`) после отправки ответа пользователем элемент нужно заблокировать от повторных кликов, но **сохранить яркую семантическую подсветку** (`:correct` зелёную / `:wrong` красную).
* Никогда не вызывай `setDisable(true)` для такого сценария (правило `.button:disabled { -fx-opacity: 0.48; }` обесцветит результат). Реализуй `setLocked(boolean)` с псевдоклассом `:locked`, `setFocusTraversable(!locked)` и проверкой `if (!locked)` в обработчике действия.

* В `KeyPad.forAnswerField(field, submit)` цифра заменяет выделение, а кнопка стирания удаляет выделение или символ слева от курсора, как при вводе с клавиатуры. После `field.setLocked(true)` экранная клавиатура не изменяет ответ и не повторяет отправку. Не путай это с явными вызовами `field.appendInput(text)` и `field.backspace()`, работающими в конце строки.
* У `SelectableTile` состояние `:focus-visible` должно отличаться от `:selected`, `:correct` и `:wrong`: клавиатурный фокус обводит внешнюю границу, не меняет габариты плитки и не скрывает результат. Обновляй доступное имя при смене заголовка, подзаголовка, результата и языка, сохраняя явно заданное приложением имя.
* `SegmentedProgressBar.compact(totalSteps[, LabelMode])` — для текущего раунда, без счётчиков и красных/зелёных сегментов. Рисуй один индикатор независимо от числа заданий: в заполнение входят только `CORRECT` и `WRONG`, а номер в подписи — это `activeIndex + 1` в границах раунда. Обычный конструктор сохраняет подробное представление для разбора результатов.

### 4.4. Синхронизация тем для `Popup` и `ContextMenu`
В JavaFX каждый `Popup` и `ContextMenu` живёт в **отдельном внутреннем `Scene`**, который НЕ наследует таблицы стилей и классы `.theme-*` / `.mode-*` от главного окна!
* **Строгое правило**: при открытии любого `Popup` или `ContextMenu` вызывай `DeskThemeManager.syncPopupScene(...)` до и сразу после `show(...)`:
  ```java
  DeskThemeManager.syncPopupScene(popup.getScene(), anchor.getScene());
  popup.show(anchor, screenX, screenY);
  DeskThemeManager.syncPopupScene(popup.getScene(), anchor.getScene());
  ```

### 4.5. Управление памятью, потоками и `AnimationTimer` (Zero Leaks)
1. **`AnimationTimer` обязан останавливаться вне сцены**:
   Любой бесконечный таймер (шиммер в `Skeletons`, инерция в `SmoothPageScroll` и `SmoothListScroll`) **обязан** слушать `node.sceneProperty()`:
   ```java
   sceneProperty().addListener((o, oldScene, newScene) -> {
       if (newScene == null) timer.stop();
       else timer.start();
   });
   ```
   Иначе удалённые при навигации `shell.setPage(...)` страницы продолжат грузить CPU/GPU в фоне навсегда и никогда не соберутся GC!
2. **`WeakChangeListener` в виртуализированных ячейках (`TableCell` / `ListCell`)**:
   Если `TableCell` подписывается на внешнее `ObservableValue` (как в `DataTable.highlight(...)` на `queryField.textProperty()`), сохраняй сильную ссылку на `ChangeListener` в поле самой ячейки и регистрируй её в `ObservableValue` **только через `new WeakChangeListener<>(listener)`**.
3. **Запрет `Interpolator.SPLINE` с выходом за `[0..1]`**:
   В JavaFX 21 `Interpolator.SPLINE(x1, y1, x2, y2)` выбрасывает `IllegalArgumentException`, если любая координата `< 0.0` или `> 1.0`. Для пружинящих кривых с перелётом (overshoot) используй `MotionProfile.SPRING_OVERSHOOT` (наследник `Interpolator`, переопределяющий `protected double curve(double t)`).

### 4.6. Локализация (`DeskI18n`) и Accessibility
* В библиотечных модулях (`deskui-core`, `controls`, `layout`, `data`, `charts`) **запрещены захардкоженные русские или английские UI-строки**.
* Добавляй каждый новый ключ синхронно в `ru` и `en` словари внутри `DeskI18n.registerDefaults()` и привязывай текст реактивно через `label.textProperty().bind(DeskI18n.binding("key"))` (или обновляй по слушателю `DeskI18n.localeProperty()`), чтобы переключение языка в рантайме меняло интерфейс без пересоздания узлов.
* Каждая кнопка без текста (только с иконкой) обязана иметь `accessibleText` и `Tooltip`.

---

## 5. Пошаговые регламенты разработки (Playbooks)

### Playbook A: Добавление нового UI-компонента в DeskUI
1. **Выбор модуля и пакета**:
   * Базовый контрол ввода → `deskui-controls` (`desk.ui.control.input`)
   * Бейдж/карточка/список → `deskui-controls` (`desk.ui.control.display`)
   * Прогресс/баннер/скелетон → `deskui-controls` (`desk.ui.control.feedback`)
   * Модалка/поповер/панель → `deskui-controls` (`desk.ui.control.overlay`, используй `OverlayHost.resolve(...)`)
   * Контейнер компоновки/навигации → `deskui-layout` (`desk.ui.layout`)
   * Табличный инструмент → `deskui-data` (`desk.ui.data`)
   * Визуализация/график → `deskui-charts` (`desk.ui.chart`)
2. **Проектирование Java API**:
   * Класс `public final`, лаконичные конструкторы с разумными дефолтами + fluent-сеттеры (`return this;`), реактивные JavaFX `Property` для ключевых значений.
   * Анимации через `DeskThemeManager.motion()` или `FxAnimations`.
   * Локализация всех внутренних подписей через `DeskI18n`.
3. **Стилизация в CSS**:
   * Добавь базовые правила компонента в `deskui-core/src/main/resources/desk/ui/css/desk-base.css`, используя **только** токены `-desk-*`.
   * Если понадобился новый токен палитры — добавь его во **все 4 файла палитры**: `desk-light.css`, `desk-dark.css`, `kids-light.css`, `kids-dark.css`!
   * Проверь совместимость с `deskui-theme-kids/src/main/resources/desk/ui/theme/kids/kids-theme.css` (скругления и сброс 3D-кромки для мелких внутренних кнопок).
4. **Интеграция в витрину `deskui-demo`**:
   * Добавь живую интерактивную демонстрацию компонента на соответствующий экран в `deskui-demo/src/main/java/desk/ui/demo/page/`.
   * Благодаря этому `DemoSmokeTest` автоматически прогонит новый компонент через `applyCss()` + `layout()` во всех темах и цветовых режимах!
5. **Документация**:
   * Добавь сигнатуру и пример компонента в `docs/AGENTS_CONSUMER.md`.

### Playbook B: Создание нового модуля темы (`deskui-theme-<name>`)
1. Создай директорию `deskui-theme-<name>` с `build.gradle.kts`:
   ```kotlin
   plugins {
       id("deskui.publishing")
       id("deskui.javafx")
   }
   dependencies {
       api(projects.deskuiCore)
   }
   ```
2. Подключи `project("theme-<name>")` в `settings.gradle.kts`.
3. Реализуй `DeskTheme` в пакете `desk.ui.theme.<name>`:
   * Определи `id()`, `displayName()`, `onActivate()` (для загрузки TTF-шрифтов с `volatile boolean` защитой от повторной загрузки), `stylesheets(ColorMode)` (палитра Light/Dark → `StudioTheme.BASE_CSS` → структурный CSS темы), `palette(ColorMode)`, `motion()`, `drawHairlineChrome()`, `backdropRenderer()`, `surfaceCornerRadius()`.
4. Подключи новый модуль в `deskui-all/build.gradle.kts` (`api(projects.deskuiTheme<Name>)`) и зарегистрируй тему в `DeskKit.registerBuiltInThemes()`.
5. Добавь тему в переключатель шапки `DeskDemoApp`, на карточку `OverviewPage` и в список тем `DemoSmokeTest`.

---

## 6. Протокол верификации и контроля качества (Quality Gate)

Перед завершением любой задачи в репозитории `DeskUI` AI-агент **обязан** выполнить следующие проверки:

### Шаг 1. Полная сборка и прогон всех тестов
```powershell
.\gradlew.bat check --console=plain
```
Сборка должна завершиться со статусом `BUILD SUCCESSFUL` **без единого предупреждения компилятора** (`unchecked`, `deprecation`, `rawtypes`).

### Шаг 2. Проверка отсутствия ошибок и предупреждений JavaFX `CssParser`
Gradle по умолчанию скрывает `stderr` успешно прошедших тестов. После прогона `check` **обязательно прочитай XML-отчёт** `deskui-demo/build/test-results/test/TEST-desk.ui.demo.DemoSmokeTest.xml`:
* `DemoSmokeTest` запускает реальный JavaFX Toolkit, монтирует все страницы витрины и переключает каждую зарегистрированную тему в `ColorMode.LIGHT` и `ColorMode.DARK`, вызывая `applyCss()` и `layout()`.
* В блоке `<system-err>` **НЕ ДОЛЖНО БЫТЬ** ни одной строки `WARNING: CSS Error parsing` или `Could not resolve '-desk-...' while resolving lookups`! (Допускается только стандартное системное сообщение `PlatformImpl startup: Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`).

### Шаг 3. Проверка Maven-публикации
Если изменялись `settings.gradle.kts`, `build-logic` или `build.gradle.kts` модулей, выполни:
```powershell
.\gradlew.bat generatePomFileForMavenPublication --console=plain
```
Убедись, что POM-файлы генерируются для всех библиотечных модулей и **не** генерируются для `deskui-demo`.
