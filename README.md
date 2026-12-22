# DeskUI 2.0

![Latest release](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Frepo.arial.su%2Freleases%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&query=%2F%2Fmetadata%2Fversioning%2Frelease&label=Latest%20release&style=for-the-badge&color=6366f1)
![Latest version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Frepo.arial.su%2Fsnapshots%2Fdesk%2Fui%2Fdeskui-core%2Fmaven-metadata.xml&label=Latest%20version&style=for-the-badge&color=6366f1)

[English](README.md) | [Русский](README_ru.md) | [AI Kit Maintainer Guide (AGENTS.md)](AGENTS.md) | [AI App Consumer Guide](docs/AGENTS_CONSUMER.md)

**DeskUI** is a modular, semantic-token-driven **JavaFX 21+ UI Kit** engineered for building modern desktop applications with concise Java builders, zero FXML boilerplate, **out-of-the-box Light & Dark modes**, and an architecture capable of **radically transforming the entire visual language** at runtime (from a crisp Cloudflare-inspired SaaS workspace to a playful 3D arcade UI for learners).

---

## Module Architecture

| Module | Artifact ID | Responsibility |
|---|---|---|
| **Core** | `deskui-core` | Theme engine (`DeskTheme`, `DeskThemeManager`, `ColorMode`, `ThemePalette`, `MotionProfile`, `BackdropRenderer`), `StudioTheme` (Light & Dark), reactive i18n (`DeskI18n` EN/RU), 52+ vector `Icons`, fluent `Ui` builders & utilities |
| **Controls** | `deskui-controls` | 22+ universal controls: `SegmentedControl`, `SelectableTile`, `SplitActionButton`, `ChipGroup`, `FormField`, `SearchBar`, `PasswordInputField`, `NumberSpinnerField`, `AnswerInputField`, `KeyPad`, `ToggleSwitch`, `SliderField`, `TagInputField`, `RatingControl`, `DateRangePicker`, `StatusChip`, `Avatar`, `Badge`, `KeyValueList`, `EmptyState`, `AccordionPane`, `TimelineView`, `Callout`, `FeedbackBanner`, `SegmentedProgressBar`, `StepIndicator`, `ProgressRing`, `Skeletons`, `CursorHint`, `ModalDialog`, `Drawer`, `Popover`, `CommandPalette` |
| **Layout** | `deskui-layout` | `WorkspaceShell` (collapsible sidebar, minimal mode, theme-driven chrome & backdrop canvas, header actions, toasts), `ResponsiveColumns`, `ResponsiveGrid`, `TabStrip`, `Breadcrumbs` |
| **Data** | `deskui-data` | `DataTable` (independent column resize, animated dividers, column visibility gear menu, inline search highlighting, badge/graphic/action columns, row group painting) & synchronized `PaginationBar` |
| **Charts** | `deskui-charts` | `Charts` (single/dual interactive `TrendPlot` with drag-to-zoom, ring gauges, hero counters, distribution bars, horizontal bars), `Sparkline`, `HeatmapGrid` |
| **Kids Theme** | `deskui-theme-kids` | `KidsTheme` ("Kids Arcade" — Light *Sunny Classroom* & Dark *Space Explorer*) with bundled `Nunito` font, 3D tactile arcade buttons/tiles, open chrome, math/star canvas doodles, and spring-overshoot motion |
| **All-in-One** | `deskui-all` | Umbrella artifact pulling all library modules + `DeskKit` bootstrap & `NORDIC_THEME` |
| **Demo** | `deskui-demo` | Interactive Showcase App & Multiplication Table Trainer (10yo case study) |

---

## Quick Start

### 1. Run the Interactive Demo Showcase
```bash
./gradlew :deskui-demo:run
```

### 2. Add DeskUI to Your Project

```kotlin
repositories {
    maven("https://repo.arial.su/releases")
    maven("https://repo.arial.su/snapshots")
    // or maven("https://jitpack.io")
}

dependencies {
    // Pull everything (core + controls + layout + data + charts + theme-kids):
    implementation("desk.ui:deskui-all:<version>")

    // Or pick individual modules:
    // implementation("desk.ui:deskui-core:<version>")
    // implementation("desk.ui:deskui-controls:<version>")
    // implementation("desk.ui:deskui-layout:<version>")
}
```

### 3. Minimal Application Example (with Radical Theming & Light/Dark Toggle)

```java
var shell = new WorkspaceShell("MathQuest", Icons.ROCKET, "DeskUI 2.0", null);
shell.addColorModeToggle(); // Adds built-in Sun/Moon Light/Dark switch to header

var scene = new Scene(shell, 1200, 780);
DeskKit.init(scene, KidsTheme.INSTANCE, ColorMode.LIGHT);

// Switch between enterprise SaaS look and 10-year-old playful arcade look at any time:
DeskThemeManager.setTheme(StudioTheme.INSTANCE);
DeskThemeManager.setTheme(KidsTheme.INSTANCE);

// Switch Light / Dark mode out of the box:
DeskThemeManager.setColorMode(ColorMode.DARK);
DeskThemeManager.toggleColorMode();
```

### 4. Creating Your Own Theme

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

### 5. A quieter practice round

Keep the score for the results screen. A compact indicator shows the question number and a single
track: every submitted answer moves it forward, regardless of correctness.

```java
var progress = SegmentedProgressBar.compact(8);
progress.update(2, List.of(StepState.CORRECT, StepState.WRONG));
// Question 3 of 8; the track is 2/8 full.
```

`StepState` is `SegmentedProgressBar.StepState`. The usual `new SegmentedProgressBar(8)` still
shows individual results and counters. Keyboard users can Tab through answer tiles; a ring
marks the focused choice without changing the layout. [Compare light and dark screenshots](docs/practice-controls/README.md).

---

## Requirements
- **JDK 21** or higher
- Any JVM language (Java, Kotlin, Scala)
