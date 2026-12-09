package desk.ui.demo.page;

import desk.ui.all.DeskKit;
import desk.ui.chart.Charts;
import desk.ui.control.SelectableTile;
import desk.ui.control.display.StatusChip;
import desk.ui.control.input.SearchBar;
import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.layout.ResponsiveGrid;
import desk.ui.layout.WorkspaceShell;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskTheme;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import desk.ui.util.SearchHighlight;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static desk.ui.demo.DeskDemoApp.tr;

/**
 * Landing page of DeskUI Demo: interactive Theme & ColorMode Studio, runtime custom accent picker,
 * architecture KPI overview, and live searchable vector icon catalog.
 */
public final class OverviewPage {
  private OverviewPage() {}

  public static Node create(WorkspaceShell shell, Consumer<String> navigate) {
    var heading =
        Ui.pageHeading(
            tr("DeskUI 2.0 — Универсальный модульный UI Kit", "DeskUI 2.0 — Modular JavaFX UI Kit"),
            tr(
                "Переключайте визуальные миры (строгий SaaS «Desk Studio» ↔ детский игровой «Kids Arcade») и Светлую/Тёмную тему прямо в шапке без пересоздания сцены.",
                "Switch visual worlds (enterprise 'Desk Studio' ↔ playful 10yo 'Kids Arcade') and Light/Dark modes live without rebuilding the scene graph."),
            Ui.primaryButton(
                tr("Открыть кейс «Таблица умножения»", "Open Multiplication Case Study"),
                Icons.ROCKET,
                () -> navigate.accept("multiplication")));

    // 1. KPI overview cards with sparklines
    var kpis =
        new ResponsiveGrid(
            210,
            4,
            Charts.statCardWithSparkline(
                tr("Модулей в проекте", "Project Modules"),
                "8",
                "core → demo",
                List.of(2.0, 3.0, 4.0, 6.0, 7.0, 8.0)),
            Charts.statCardWithSparkline(
                tr("UI Компонентов", "UI Components"),
                "38+",
                "+22 new",
                List.of(14.0, 18.0, 23.0, 29.0, 34.0, 38.0)),
            Charts.statCardWithSparkline(
                tr("Векторных иконок", "Vector Icons"),
                Integer.toString(Icons.catalog().size()),
                "20×20 SVG",
                List.of(20.0, 26.0, 34.0, 42.0, 48.0, (double) Icons.catalog().size())),
            Charts.statCardWithSparkline(
                tr("Темы × Режимы", "Themes × Modes"),
                "3 × 2",
                "Light & Dark",
                List.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0)));

    // 2. Interactive Theme Studio Card
    var studioTile =
        new SelectableTile(
            "Desk Studio",
            tr(
                "Строгий инженерный стиль: тонкие 1px разделители, двойные рамки и архитектурная сетка.",
                "Crisp engineering aesthetic: 1px hairlines, double-layered frames and architectural grid."),
            "1",
            Icons.BRAND);
    var kidsTile =
        new SelectableTile(
            "Kids Arcade (10+)",
            tr(
                "Дружелюбный игровой стиль для детей 10 лет: шрифт Nunito, 3D-кнопки с нажатием и звёздный фон.",
                "Playful arcade UI for 10-year-olds: Nunito font, tactile 3D buttons and doodle backdrop."),
            "2",
            Icons.SPARKLES);
    var nordicTile =
        new SelectableTile(
            "Nordic Emerald",
            tr(
                "Спокойная скандинавская палитра, созданная через CustomDeskTheme.builder().",
                "Calm Scandinavian emerald palette built via CustomDeskTheme.builder()."),
            "3",
            Icons.COMPASS);

    Runnable syncThemeTiles =
        () -> {
          DeskTheme current = DeskThemeManager.getTheme();
          studioTile.setState(
              current == StudioTheme.INSTANCE
                  ? SelectableTile.State.SELECTED
                  : SelectableTile.State.NORMAL);
          kidsTile.setState(
              current == KidsTheme.INSTANCE
                  ? SelectableTile.State.SELECTED
                  : SelectableTile.State.NORMAL);
          nordicTile.setState(
              current == DeskKit.NORDIC_THEME
                  ? SelectableTile.State.SELECTED
                  : SelectableTile.State.NORMAL);
        };
    studioTile.setOnChoose(
        () -> {
          DeskThemeManager.setAccentOverride(null);
          DeskThemeManager.setTheme(StudioTheme.INSTANCE);
          syncThemeTiles.run();
        });
    kidsTile.setOnChoose(
        () -> {
          DeskThemeManager.setAccentOverride(null);
          DeskThemeManager.setTheme(KidsTheme.INSTANCE);
          syncThemeTiles.run();
        });
    nordicTile.setOnChoose(
        () -> {
          DeskThemeManager.setAccentOverride(null);
          DeskThemeManager.setTheme(DeskKit.NORDIC_THEME);
          syncThemeTiles.run();
        });
    DeskThemeManager.themeProperty().addListener((o, a, b) -> syncThemeTiles.run());
    syncThemeTiles.run();

    var themeGrid = new ResponsiveGrid(260, 3, studioTile, kidsTile, nordicTile);

    // Light / Dark & Dynamic Accent Swatches row
    var lightBtn =
        Ui.buttonWithIcon(
            tr("Светлая (Light)", "Light Mode"),
            Icons.SUN,
            () -> DeskThemeManager.setColorMode(ColorMode.LIGHT));
    var darkBtn =
        Ui.buttonWithIcon(
            tr("Тёмная (Dark)", "Dark Mode"),
            Icons.MOON,
            () -> DeskThemeManager.setColorMode(ColorMode.DARK));

    var swatches = new FlowPane(8, 8);
    swatches.setAlignment(Pos.CENTER_LEFT);
    swatches.getChildren().addAll(lightBtn, darkBtn, Ui.vDivider());
    swatches.getChildren().add(Ui.muted(tr("Кастомный акцент:", "Custom accent:")));

    record Swatch(String name, String hex) {}
    for (var sw :
        List.of(
            new Swatch("Ocean", "#0284c7"),
            new Swatch("Violet", "#7c3aed"),
            new Swatch("Emerald", "#059669"),
            new Swatch("Amber", "#d97706"),
            new Swatch("Rose", "#e11d48"))) {
      Button b = Ui.button(sw.name(), () -> DeskThemeManager.setAccentOverride(Color.web(sw.hex())));
      b.setGraphic(new Circle(5.5, Color.web(sw.hex())));
      b.setGraphicTextGap(6);
      swatches.getChildren().add(b);
    }
    swatches
        .getChildren()
        .add(
            Ui.subtleButton(
                tr("Сброс акцента", "Reset Accent"),
                () -> DeskThemeManager.setAccentOverride(null)));

    var themeStudioCard =
        Ui.card(
            Ui.sectionHeading(
                tr("Архитектура радикальной смены внешнего вида", "Radical Visual Theming Studio"),
                new StatusChip("CSS Tokens + Canvas SPI + MotionProfile", StatusChip.Tone.INFO)),
            themeGrid,
            Ui.divider(),
            swatches);

    // 3. Searchable Icon Catalog
    var iconQuery = new TextField();
    iconQuery.setPromptText(tr("Поиск среди 50+ иконок (например, star, rocket, calendar)...", "Filter 50+ icons (e.g. star, rocket, calendar)..."));
    var iconSearch = SearchBar.create(iconQuery, "iconSearch", "clearIconSearch", () -> {}, () -> {});
    var iconFlow = new ResponsiveGrid(132, 6, 10, 10);

    Runnable rebuildIcons =
        () -> {
          String q = iconQuery.getText();
          var cards = new ArrayList<Node>();
          for (Map.Entry<String, String> entry : Icons.catalog().entrySet()) {
            if (q != null && !q.isBlank() && !SearchHighlight.matches(q, entry.getKey())) continue;
            String iconName = entry.getKey();
            var iconBtn =
                Ui.button(
                    "",
                    () -> {
                      var cc = new ClipboardContent();
                      cc.putString("Icons." + iconName);
                      Clipboard.getSystemClipboard().setContent(cc);
                      shell.showToast(
                          "Icons." + iconName,
                          tr("Константа скопирована в буфер обмена", "Copied constant to clipboard"),
                          WorkspaceShell.ToastTone.INFO);
                    });
            var cell = new VBox(7, Icons.slot(entry.getValue(), 24), Ui.label(iconName, "muted"));
            cell.setAlignment(Pos.CENTER);
            iconBtn.setGraphic(cell);
            iconBtn.setMaxWidth(Double.MAX_VALUE);
            cards.add(iconBtn);
          }
          iconFlow.setItems(cards);
        };
    iconQuery.textProperty().addListener((o, a, b) -> rebuildIcons.run());
    rebuildIcons.run();

    var iconsCard =
        Ui.card(
            Ui.sectionHeading(
                tr("Встроенный каталог векторных иконок (клик копирует константу)", "Vector Icon Catalog (click to copy constant)"),
                new StatusChip(Icons.catalog().size() + " SVG", StatusChip.Tone.NEUTRAL)),
            iconSearch,
            iconFlow);

    return Ui.column(20, heading, kpis, themeStudioCard, iconsCard);
  }
}
