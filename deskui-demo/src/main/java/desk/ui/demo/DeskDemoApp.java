package desk.ui.demo;

import desk.ui.all.DeskKit;
import desk.ui.control.SegmentedControl;
import desk.ui.control.overlay.CommandPalette;
import desk.ui.core.Ui;
import desk.ui.demo.page.*;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.layout.WorkspaceShell;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskTheme;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Interactive DeskUI Showcase demonstrating all modules, live Light/Dark switching, radical runtime
 * theme switching ({@link StudioTheme}, {@link KidsTheme}, {@link DeskKit#NORDIC_THEME}), live
 * RU/EN localization, and a playable Multiplication Table Trainer case study.
 */
public final class DeskDemoApp extends Application {
  private WorkspaceShell shell;
  private final CommandPalette commandPalette = new CommandPalette();
  private final Map<String, Button> navButtons = new LinkedHashMap<>();
  private final Map<String, Supplier<javafx.scene.Node>> pageFactories = new LinkedHashMap<>();
  private final Map<String, String> pageTitles = new LinkedHashMap<>();
  private String activePageId = "overview";
  private SegmentedControl<DeskTheme> headerThemeSwitch;

  @Override
  public void start(Stage stage) {
    DeskI18n.setLocale(DeskI18n.RU);
    DeskKit.registerBuiltInThemes();

    shell =
        new WorkspaceShell(
            "DeskUI 2.0",
            Icons.BRAND,
            "DeskUI Modular JavaFX Toolkit • Studio & Kids Themes • Light & Dark",
            () ->
                shell.showToast(
                    tr("Витрина обновлена", "Showcase refreshed"),
                    tr("Все токены и компоненты синхронизированы.", "All tokens and components are in sync."),
                    WorkspaceShell.ToastTone.SUCCESS));

    setupHeaderControls();
    registerPages();
    rebuildSidebar();

    var scene = new Scene(shell, 1340, 860);
    DeskKit.init(scene, StudioTheme.INSTANCE, ColorMode.LIGHT);
    setupCommandPalette(scene);

    DeskThemeManager.themeProperty()
        .addListener(
            (o, prev, next) -> {
              if (headerThemeSwitch.getValue() != next) {
                headerThemeSwitch.setValue(next);
              }
            });
    DeskI18n.localeProperty()
        .addListener(
            (o, prev, next) -> {
              registerPages();
              rebuildSidebar();
              navigateTo(activePageId);
            });

    navigateTo("overview");

    stage.setTitle("DeskUI 2.0 — Component Showcase & Theme Studio");
    stage.setMinWidth(760);
    stage.setMinHeight(560);
    stage.setScene(scene);
    stage.show();
  }

  private void setupHeaderControls() {
    headerThemeSwitch = new SegmentedControl<>();
    headerThemeSwitch
        .addOption(StudioTheme.INSTANCE, "Studio")
        .addOption(KidsTheme.INSTANCE, "Kids 10+")
        .addOption(DeskKit.NORDIC_THEME, "Nordic")
        .setValue(DeskThemeManager.getTheme());
    headerThemeSwitch.setOnChange(
        theme -> {
          DeskThemeManager.setAccentOverride(null);
          DeskThemeManager.setTheme(theme);
        });

    var langSwitch = new SegmentedControl<Locale>();
    langSwitch
        .addOption(DeskI18n.RU, "RU")
        .addOption(DeskI18n.EN, "EN")
        .setValue(DeskI18n.getLocale());
    langSwitch.setOnChange(DeskI18n::setLocale);

    var cmdButton =
        Ui.buttonWithIcon(
            "Ctrl+K",
            Icons.SEARCH,
            () -> {
              if (shell.getScene() != null) commandPalette.toggle(shell.getScene());
            });
    cmdButton.getStyleClass().add("subtle-button");

    shell.getHeaderActions().getChildren().addAll(headerThemeSwitch, langSwitch, cmdButton);
    shell.addColorModeToggle();
  }

  private void registerPages() {
    pageFactories.clear();
    pageTitles.clear();

    pageTitles.put("overview", tr("Обзор и Студия тем", "Overview & Theme Studio"));
    pageFactories.put("overview", () -> OverviewPage.create(shell, this::navigateTo));

    pageTitles.put("multiplication", tr("Таблица умножения (Кейс 10+)", "Multiplication Trainer (10yo Case)"));
    pageFactories.put("multiplication", () -> MultiplicationTrainerPage.create(shell));

    pageTitles.put("forms", tr("Кнопки, Ввод и Формы", "Buttons, Inputs & Forms"));
    pageFactories.put("forms", () -> ActionsAndFormsPage.create(shell));

    pageTitles.put("overlays", tr("Отклик, Степперы и Оверлеи", "Feedback, Steppers & Overlays"));
    pageFactories.put("overlays", () -> FeedbackAndOverlaysPage.create(shell, commandPalette));

    pageTitles.put("data", tr("Таблицы и Аналитика", "Data Tables & Charts"));
    pageFactories.put("data", () -> DataAndAnalyticsPage.create(shell));
  }

  private void rebuildSidebar() {
    shell.clearNavigation();
    navButtons.clear();

    shell.addGroup(tr("АВТОРСКИЕ ВИТРИНЫ", "SHOWCASE"));
    navButtons.put(
        "overview",
        shell.addLink(
            pageTitles.get("overview"), "navOverview", Icons.PALETTE, () -> navigateTo("overview")));
    navButtons.put(
        "multiplication",
        shell.addLink(
            pageTitles.get("multiplication"),
            "navMath",
            Icons.ROCKET,
            () -> navigateTo("multiplication")));

    shell.addGroup(tr("КАТАЛОГ КОМПОНЕНТОВ", "COMPONENTS"));
    navButtons.put(
        "forms",
        shell.addLink(
            pageTitles.get("forms"), "navForms", Icons.SLIDERS, () -> navigateTo("forms")));
    navButtons.put(
        "overlays",
        shell.addLink(
            pageTitles.get("overlays"), "navOverlays", Icons.LAYERS, () -> navigateTo("overlays")));
    navButtons.put(
        "data",
        shell.addLink(
            pageTitles.get("data"), "navData", Icons.STATS, () -> navigateTo("data")));
  }

  private void setupCommandPalette(Scene scene) {
    commandPalette.installShortcut(scene);
    Runnable populate =
        () -> {
          commandPalette.clearCommands();
          commandPalette.addCommand(
              pageTitles.get("overview"),
              tr("Темы, палитра, акценты и браузер иконок", "Themes, palette, accents & icon browser"),
              Icons.PALETTE,
              "G O",
              () -> navigateTo("overview"));
          commandPalette.addCommand(
              pageTitles.get("multiplication"),
              tr("Кейс заказчика: тренажёр для детей 10 лет", "Customer case: 10-year-old math trainer"),
              Icons.ROCKET,
              "G M",
              () -> navigateTo("multiplication"));
          commandPalette.addCommand(
              pageTitles.get("forms"),
              tr("Кнопки, поля ввода, рейтинг, теги и календарь", "Buttons, inputs, rating, tags & calendar"),
              Icons.SLIDERS,
              "G F",
              () -> navigateTo("forms"));
          commandPalette.addCommand(
              pageTitles.get("overlays"),
              tr("Модальные окна, боковые панели, тосты и степперы", "Modals, drawers, toasts & steppers"),
              Icons.LAYERS,
              "G V",
              () -> navigateTo("overlays"));
          commandPalette.addCommand(
              pageTitles.get("data"),
              tr("DataTable, пагинация, графики и тепловая карта", "DataTable, pagination, charts & heatmap"),
              Icons.STATS,
              "G D",
              () -> navigateTo("data"));
          commandPalette.addCommand(
              tr("Включить детскую тему Kids Arcade", "Switch to Kids Arcade Theme"),
              tr("Nunito, 3D-кнопки, мягкие карточки", "Nunito font, 3D buttons, playful cards"),
              Icons.SPARKLES,
              "Theme",
              () -> DeskThemeManager.setTheme(KidsTheme.INSTANCE));
          commandPalette.addCommand(
              tr("Включить строгую тему Desk Studio", "Switch to Desk Studio Theme"),
              tr("Строгий корпоративный SaaS стиль", "Crisp enterprise SaaS aesthetic"),
              Icons.BRAND,
              "Theme",
              () -> DeskThemeManager.setTheme(StudioTheme.INSTANCE));
          commandPalette.addCommand(
              tr("Переключить Светлую / Тёмную тему", "Toggle Light / Dark Mode"),
              tr("Мгновенная смена цветовой схемы", "Instant color mode switch"),
              Icons.MOON,
              "Mode",
              DeskThemeManager::toggleColorMode);
        };
    DeskI18n.localeProperty().addListener((o, a, b) -> populate.run());
    populate.run();
  }

  public void navigateTo(String pageId) {
    activePageId = pageId;
    Button link = navButtons.get(pageId);
    if (link != null) shell.setActiveLink(link);
    shell.setLocation(pageTitles.getOrDefault(pageId, ""));
    Supplier<javafx.scene.Node> factory = pageFactories.get(pageId);
    if (factory != null) {
      shell.setPage(factory.get());
    }
  }

  public static String tr(String ru, String en) {
    return DeskI18n.isRussian() ? ru : en;
  }
}
