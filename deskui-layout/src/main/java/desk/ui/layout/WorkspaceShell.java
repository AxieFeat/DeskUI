package desk.ui.layout;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskThemeManager;
import desk.ui.util.OverlayHost;
import desk.ui.util.SmoothPageScroll;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Application workspace shell with collapsible sidebar, theme-aware hairline chrome & procedural
 * backdrop canvas, smooth page scrolling, header toolbar, and non-blocking toast notifications.
 *
 * <p>Radically different {@code DeskTheme} implementations can toggle hairline chrome and swap the
 * procedural {@code BackdropRenderer} at runtime without rebuilding the shell.
 */
public final class WorkspaceShell extends StackPane implements OverlayHost {
  public enum ToastTone {
    INFO,
    SUCCESS,
    WARNING,
    DANGER
  }

  private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");
  private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
  private static final PseudoClass WARNING = PseudoClass.getPseudoClass("warning");
  private static final PseudoClass SUCCESS = PseudoClass.getPseudoClass("success");
  private static final PseudoClass DANGER = PseudoClass.getPseudoClass("danger");
  private static final PseudoClass HOME = PseudoClass.getPseudoClass("home");

  private final BorderPane frame;
  private final BorderPane sidebar = new BorderPane();
  private final HBox topBar;
  private final HBox footerBar;
  private final VBox navigation = new VBox(2);
  private final List<Button> navLinks = new ArrayList<>();
  private final Label brand;
  private final Label headerBrandLabel;
  private final HBox headerBrand;
  private final Region headerDivider = new Region();
  private final Label location = Ui.label("", "location");
  private final Label footerLabel;
  private final ProgressIndicator busy = new ProgressIndicator();
  private final HBox toast = new HBox(12);
  private final Label toastText = Ui.label("", "toast-label");
  private final Label toastTitle = Ui.label("", "toast-title");
  private final PauseTransition toastLifetime = new PauseTransition(Duration.seconds(6));
  private final Canvas chrome = new Canvas();
  private final Canvas decorativeBackdrop = new Canvas();
  private final SimpleDoubleProperty navigationWidth = new SimpleDoubleProperty(260);
  private final DoubleBinding expansion = navigationWidth.subtract(64).divide(196);
  private final DoubleBinding captionOpacity =
      Bindings.createDoubleBinding(
          () -> Math.max(0, Math.min(1, (expansion.get() - .15) / .65)), expansion);
  private final Timeline navigationAnimation = new Timeline();
  private final VBox content = new VBox(20);
  private final ScrollPane scroll = new ScrollPane(content);
  private final SmoothPageScroll smoothScroll;
  private final Button toggle;
  private final Button refreshButton;
  private final HBox headerActions = new HBox(8);
  private boolean sidebarVisible = true;
  private boolean manuallyCompact;
  private boolean compactLayout;
  private boolean homeMode;
  private boolean backdropEnabled = true;
  private double maxContentWidth = 1200;

  public WorkspaceShell(String appTitle, Runnable onRefresh) {
    this(appTitle, Icons.BRAND, appTitle, onRefresh);
  }

  public WorkspaceShell(
      String appTitle, String brandIconPath, String footerText, Runnable onRefresh) {
    this.brand = Ui.label(appTitle, "brand");
    this.headerBrandLabel = Ui.label(appTitle, "brand");
    this.footerLabel = Ui.label(footerText, "footer-name");

    var identity = new HBox(11);
    if (brandIconPath != null && !brandIconPath.isBlank()) {
      var mark = new StackPane(Icons.of(brandIconPath));
      mark.getStyleClass().add("brand-mark");
      identity.getChildren().add(mark);
    }
    identity.getChildren().add(brand);
    identity.setAlignment(Pos.CENTER_LEFT);
    identity.getStyleClass().add("workspace-name");
    brand.setMinWidth(0);
    brand.opacityProperty().bind(captionOpacity);

    headerBrand = new HBox(10);
    if (brandIconPath != null && !brandIconPath.isBlank()) {
      var headerMark = new StackPane(Icons.of(brandIconPath));
      headerMark.getStyleClass().add("brand-mark");
      headerBrand.getChildren().add(headerMark);
    }
    headerBrand.getChildren().add(headerBrandLabel);
    headerBrand.getStyleClass().add("header-brand");
    headerBrand.setAlignment(Pos.CENTER_LEFT);
    headerBrand.setVisible(false);
    headerBrand.setManaged(false);
    headerDivider.getStyleClass().add("header-divider");
    headerDivider.setVisible(false);
    headerDivider.setManaged(false);

    navigation.getStyleClass().add("navigation");
    navigation.setMinWidth(0);
    var navScroll = new ScrollPane(navigation);
    navScroll.getStyleClass().add("navigation-scroll");
    navScroll.setFitToWidth(true);
    navScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    navScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

    toggle =
        Ui.iconButton(
            DeskI18n.get("shell.sidebar.collapse"),
            "toggleNavigation",
            Icons.SIDEBAR,
            () -> {
              manuallyCompact = !manuallyCompact;
              updateLayout(getWidth(), scroll.getViewportBounds().getWidth());
            });
    var panelOutline =
        Icons.of("M5 4 H15 Q17 4 17 6 V14 Q17 16 15 16 H5 Q3 16 3 14 V6 Q3 4 5 4 Z");
    var panelDivider = Icons.of("M7.5 5 V15");
    panelOutline.setManaged(false);
    panelDivider.setManaged(false);
    panelDivider
        .translateXProperty()
        .bind(navigationWidth.negate().add(260).divide(196).multiply(5));
    var toggleIcon = new Pane(panelOutline, panelDivider);
    toggleIcon.setMinSize(20, 20);
    toggleIcon.setPrefSize(20, 20);
    toggleIcon.setMaxSize(20, 20);
    toggle.setGraphic(toggleIcon);
    var bottom = new HBox(toggle);
    bottom.setAlignment(Pos.CENTER_LEFT);
    bottom.getStyleClass().add("sidebar-bottom");

    sidebar.getStyleClass().add("sidebar");
    sidebar.minWidthProperty().bind(navigationWidth);
    sidebar.prefWidthProperty().bind(navigationWidth);
    sidebar.maxWidthProperty().bind(navigationWidth);
    var clip = new Rectangle();
    clip.widthProperty().bind(sidebar.widthProperty());
    clip.heightProperty().bind(sidebar.heightProperty());
    sidebar.setClip(clip);
    sidebar.setTop(identity);
    sidebar.setCenter(navScroll);
    sidebar.setBottom(bottom);

    refreshButton =
        Ui.iconButton(
            DeskI18n.get("shell.refresh"),
            "retry",
            Icons.REFRESH,
            onRefresh == null ? () -> {} : onRefresh);
    refreshButton.setVisible(onRefresh != null);
    refreshButton.setManaged(onRefresh != null);
    busy.setId("busy");
    busy.setMaxSize(16, 16);
    busy.setPrefSize(16, 16);
    busy.accessibleTextProperty().bind(DeskI18n.binding("shell.loading"));
    busy.setMouseTransparent(true);
    location.setMinWidth(0);
    setBusy(false);

    headerActions.setAlignment(Pos.CENTER_RIGHT);
    topBar =
        new HBox(
            12, headerBrand, headerDivider, location, Ui.spacer(), headerActions, busy, refreshButton);
    topBar.getStyleClass().add("header");
    topBar.setAlignment(Pos.CENTER_LEFT);

    footerBar = new HBox(footerLabel);
    footerBar.setAlignment(Pos.CENTER);
    footerBar.getStyleClass().add("workspace-footer");

    decorativeBackdrop.setId("decorativeGrid");
    decorativeBackdrop.setManaged(false);
    decorativeBackdrop.setMouseTransparent(true);
    var body = new StackPane(decorativeBackdrop, scroll);
    decorativeBackdrop.widthProperty().bind(body.widthProperty());
    decorativeBackdrop.heightProperty().bind(body.heightProperty());
    decorativeBackdrop.widthProperty().addListener((o, a, b) -> drawBackdrop());
    decorativeBackdrop.heightProperty().addListener((o, a, b) -> drawBackdrop());

    var workspace = new BorderPane(body, topBar, null, footerBar, null);
    frame = new BorderPane(workspace, null, null, null, sidebar);
    frame.getStyleClass().add("workspace-frame");
    getStyleClass().add("dashboard");

    scroll.getStyleClass().add("page-scroll");
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    content.getStyleClass().add("page");
    content.setFocusTraversable(true);
    smoothScroll = new SmoothPageScroll(scroll);

    toast.getStyleClass().add("connection-toast");
    toast.setId("toast");
    toast.setMaxWidth(380);
    toast.setMaxHeight(USE_PREF_SIZE);
    toast.setAlignment(Pos.TOP_LEFT);
    toastText.setWrapText(true);
    var dismiss =
        Ui.iconButton(
            DeskI18n.get("shell.toast.dismiss"),
            "dismissToast",
            Icons.CLOSE,
            () -> toast.setVisible(false));
    toast.getChildren().addAll(new VBox(4, toastTitle, toastText), Ui.spacer(), dismiss);
    toast.setVisible(false);
    toastLifetime.setOnFinished(event -> toast.setVisible(false));
    StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
    StackPane.setMargin(toast, new Insets(18, 18, 56, 18));

    chrome.setManaged(false);
    chrome.setMouseTransparent(true);
    chrome.widthProperty().bind(widthProperty());
    chrome.heightProperty().bind(heightProperty());
    getChildren().addAll(frame, chrome, toast);

    chrome.widthProperty().addListener((o, a, b) -> drawChrome());
    chrome.heightProperty().addListener((o, a, b) -> drawChrome());
    sidebar.widthProperty().addListener((o, a, b) -> drawChrome());
    topBar.heightProperty().addListener((o, a, b) -> drawChrome());
    footerBar.heightProperty().addListener((o, a, b) -> drawChrome());
    DeskThemeManager.revisionProperty()
        .addListener(
            (o, a, b) -> {
              drawChrome();
              drawBackdrop();
            });
    widthProperty()
        .addListener(
            (o, a, b) -> updateLayout(b.doubleValue(), scroll.getViewportBounds().getWidth()));
    scroll
        .viewportBoundsProperty()
        .addListener((o, a, b) -> updateLayout(getWidth(), b.getWidth()));
    updateLayout(1280, 1000);
  }

  /** Creates a DeskUI shell without a sidebar — ideal for focused single-flow or quiz apps. */
  public static WorkspaceShell minimal(String appTitle, String footerText) {
    return minimal(appTitle, null, footerText);
  }

  public static WorkspaceShell minimal(String appTitle, String brandIconPath, String footerText) {
    var shell = new WorkspaceShell(appTitle, brandIconPath, footerText, null);
    shell.setSidebarVisible(false);
    return shell;
  }

  @Override
  public StackPane overlayRoot() {
    return this;
  }

  /** Adds an automatic Light/Dark mode toggle icon button to {@link #getHeaderActions()}. */
  public Button addColorModeToggle() {
    var btn =
        Ui.iconButton(
            DeskI18n.get("shell.theme.toggle"),
            "toggleColorMode",
            DeskThemeManager.isDark() ? Icons.SUN : Icons.MOON,
            DeskThemeManager::toggleColorMode);
    Runnable syncIcon =
        () -> {
          boolean dark = DeskThemeManager.isDark();
          btn.setGraphic(Icons.of(dark ? Icons.SUN : Icons.MOON));
          String tip = DeskI18n.get(dark ? "shell.theme.light" : "shell.theme.dark");
          btn.setAccessibleText(tip);
          btn.setTooltip(new Tooltip(tip));
        };
    DeskThemeManager.colorModeProperty().addListener((o, prev, mode) -> syncIcon.run());
    DeskI18n.localeProperty().addListener((o, prev, loc) -> syncIcon.run());
    syncIcon.run();
    headerActions.getChildren().add(btn);
    return btn;
  }

  public void setAppTitle(String title) {
    brand.setText(title);
    headerBrandLabel.setText(title);
  }

  public void setFooterText(String text) {
    footerLabel.setText(text);
  }

  public void setSidebarVisible(boolean visible) {
    this.sidebarVisible = visible;
    frame.setLeft(visible ? sidebar : null);
    headerBrand.setVisible(!visible);
    headerBrand.setManaged(!visible);
    updateLocationDivider();
    updateLayout(getWidth(), scroll.getViewportBounds().getWidth());
  }

  public boolean isSidebarVisible() {
    return sidebarVisible;
  }

  public void setMaxContentWidth(double maxContentWidth) {
    this.maxContentWidth = Math.max(480, maxContentWidth);
    updateLayout(getWidth(), scroll.getViewportBounds().getWidth());
  }

  public VBox getContentContainer() {
    return content;
  }

  public ScrollPane getPageScroll() {
    return scroll;
  }

  public HBox getHeaderActions() {
    return headerActions;
  }

  /** Replaces the page content and scrolls cleanly back to the top. */
  public void setPage(Node... nodes) {
    smoothScroll.stop();
    scroll.setVvalue(0);
    content.getChildren().setAll(nodes);
  }

  public void clearNavigation() {
    navigation.getChildren().clear();
    navLinks.clear();
  }

  public Button addLink(String title, String id, String svgPath, Runnable action) {
    var link = Ui.button(title, id, action);
    var icon = Icons.of(svgPath);
    icon.setScaleX(.86);
    icon.setScaleY(.86);
    if (Icons.HOME.equals(svgPath)) icon.setTranslateY(-1);
    var iconSlot = new StackPane(icon);
    iconSlot.setMinSize(20, 20);
    iconSlot.setPrefSize(20, 20);
    iconSlot.setMaxSize(20, 20);
    var caption = Ui.label(title, "nav-caption");
    caption.setMinWidth(0);
    caption.opacityProperty().bind(captionOpacity);
    var graphic = new HBox(10, iconSlot, caption);
    graphic.setAlignment(Pos.CENTER_LEFT);
    graphic.setMinWidth(20);
    link.setGraphic(graphic);
    link.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    link.setMaxWidth(Double.MAX_VALUE);
    link.setMinWidth(0);
    link.setAccessibleText(title);
    link.setTooltip(new Tooltip(title));
    link.getStyleClass().add("nav-link");
    navigation.getChildren().add(link);
    navLinks.add(link);
    return link;
  }

  public Label addGroup(String title) {
    var label = Ui.label(title, "nav-group");
    label.setMinWidth(0);
    label.opacityProperty().bind(captionOpacity);
    var height = expansion.multiply(38).add(8);
    label.minHeightProperty().bind(height);
    label.prefHeightProperty().bind(height);
    label.maxHeightProperty().bind(height);
    navigation.getChildren().add(label);
    return label;
  }

  public void setActiveLink(Button active) {
    for (var link : navLinks) {
      link.pseudoClassStateChanged(CURRENT, link == active);
    }
  }

  public void setLocation(String value) {
    location.setText(value == null ? "" : value);
    updateLocationDivider();
  }

  private void updateLocationDivider() {
    boolean show = !sidebarVisible && location.getText() != null && !location.getText().isBlank();
    headerDivider.setVisible(show);
    headerDivider.setManaged(show);
  }

  public void setHomeMode(boolean value) {
    homeMode = value;
    content.pseudoClassStateChanged(HOME, homeMode);
    updateLayout(getWidth(), scroll.getViewportBounds().getWidth());
  }

  public void setDecorativeGridVisible(boolean visible) {
    this.backdropEnabled = visible;
    decorativeBackdrop.setVisible(visible);
    if (visible) drawBackdrop();
  }

  public void setBusy(boolean loading) {
    busy.setVisible(loading);
    busy.setManaged(loading);
  }

  public void showToast(String title, String detail, boolean warning) {
    showToast(title, detail, warning ? ToastTone.WARNING : ToastTone.INFO);
  }

  public void showToast(String title, String detail, ToastTone tone) {
    toastTitle.setText(title);
    toastText.setText(detail);
    ToastTone effective = tone == null ? ToastTone.INFO : tone;
    toast.pseudoClassStateChanged(WARNING, effective == ToastTone.WARNING);
    toast.pseudoClassStateChanged(SUCCESS, effective == ToastTone.SUCCESS);
    toast.pseudoClassStateChanged(DANGER, effective == ToastTone.DANGER);
    toast.setVisible(true);
    var reveal = new FadeTransition(DeskThemeManager.motion().fast(), toast);
    reveal.setFromValue(0);
    reveal.setToValue(1);
    reveal.play();
    toastLifetime.playFromStart();
  }

  private void updateLayout(double width, double viewport) {
    if (sidebarVisible) {
      boolean automatic = width > 0 && width < 890;
      boolean compact = automatic || manuallyCompact;
      if (compact != compactLayout) {
        compactLayout = compact;
        navigationAnimation.stop();
        navigationAnimation
            .getKeyFrames()
            .setAll(
                new KeyFrame(Duration.ZERO, new KeyValue(navigationWidth, navigationWidth.get())),
                new KeyFrame(
                    Duration.millis(280),
                    new KeyValue(
                        navigationWidth, compact ? 64 : 260, DeskThemeManager.motion().standardEasing())));
        navigationAnimation.play();
        navigationAnimation.setOnFinished(
            e -> {
              sidebar.pseudoClassStateChanged(COMPACT, compactLayout);
              drawChrome();
            });
      }
      toggle.setDisable(automatic);
      toggle.setAccessibleText(
          DeskI18n.get(compact ? "shell.sidebar.expand" : "shell.sidebar.collapse"));
    }
    double targetWidth = homeMode ? Math.min(1000, maxContentWidth) : maxContentWidth;
    double effectiveViewport =
        viewport > 0 ? viewport : (sidebarVisible ? Math.max(0, width - 260) : width);
    double margin = Math.max(24, (effectiveViewport - targetWidth) / 2);
    content.setPadding(new Insets(homeMode ? 52 : 30, margin, 48, margin));
    drawChrome();
  }

  private void drawChrome() {
    var g = chrome.getGraphicsContext2D();
    double width = chrome.getWidth(), height = chrome.getHeight();
    g.clearRect(0, 0, width, height);
    if (width <= 0 || height <= 0 || !DeskThemeManager.getTheme().drawHairlineChrome()) return;

    g.setLineWidth(1);
    g.setStroke(DeskThemeManager.palette().hairline());
    if (sidebarVisible) {
      double divider = Math.floor(sidebar.getWidth()) + .5;
      g.strokeLine(divider, 0, divider, height);
    }
    double topH = topBar.getHeight() > 0 ? topBar.getHeight() : 58;
    double footH = footerBar.getHeight() > 0 ? footerBar.getHeight() : 46;
    double top = Math.floor(topH) - .5;
    double bottom = Math.floor(height - footH) + .5;
    g.strokeLine(0, top, width, top);
    g.strokeLine(0, bottom, width, bottom);
  }

  private void drawBackdrop() {
    double width = decorativeBackdrop.getWidth();
    double height = decorativeBackdrop.getHeight();
    var g = decorativeBackdrop.getGraphicsContext2D();
    g.clearRect(0, 0, width, height);
    if (!backdropEnabled || width <= 0 || height <= 0) return;
    ColorMode mode = DeskThemeManager.getColorMode();
    DeskThemeManager.getTheme()
        .backdropRenderer()
        .render(g, width, height, DeskThemeManager.palette(), mode);
  }
}
