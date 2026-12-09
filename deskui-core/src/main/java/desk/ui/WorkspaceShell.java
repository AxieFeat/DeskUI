package desk.ui;

import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

/**
 * Fixed application chrome with optional collapsible sidebar, hairline canvas dividers,
 * subtle corner grid decoration, independent smooth page scrolling and toast overlay.
 *
 * <p>Use {@link #minimal(String, String)} or {@link #setSidebarVisible(boolean)} for
 * single-column / distraction-free apps without navigation sidebar.
 */
public final class WorkspaceShell extends StackPane {
  private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");
  private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
  private static final PseudoClass WARNING = PseudoClass.getPseudoClass("warning");
  private static final PseudoClass HOME = PseudoClass.getPseudoClass("home");
  private static final double GRID_CELL = 24;
  private static final long GRID_SEED = 0x6A43C021L;

  private final BorderPane frame;
  private final BorderPane sidebar = new BorderPane();
  private final VBox navigation = new VBox(1);
  private final List<Button> navLinks = new ArrayList<>();
  private final Label brand;
  private final HBox headerBrand;
  private final Region headerDivider = new Region();
  private final Label location = Ui.label("", "location");
  private final Label footerLabel;
  private final ProgressIndicator busy = new ProgressIndicator();
  private final HBox toast = new HBox(12);
  private final Label toastText = Ui.label("", "toast-label");
  private final Label toastTitle = Ui.label("", "toast-title");
  private final PauseTransition toastLifetime = new PauseTransition(Duration.seconds(7));
  private final Canvas chrome = new Canvas();
  private final Canvas decorativeGrid = new Canvas();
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
  private boolean decorativeGridEnabled = true;
  private double maxContentWidth = 1200;

  public WorkspaceShell(String appTitle, Runnable onRefresh) {
    this(appTitle, Icons.BRAND, appTitle, onRefresh);
  }

  public WorkspaceShell(
      String appTitle, String brandIconPath, String footerText, Runnable onRefresh) {
    this.brand = Ui.label(appTitle, "brand");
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

    // Compact brand shown directly inside the header when sidebar is hidden.
    headerBrand = new HBox(10);
    if (brandIconPath != null && !brandIconPath.isBlank()) {
      var headerMark = new StackPane(Icons.of(brandIconPath));
      headerMark.getStyleClass().add("brand-mark");
      headerBrand.getChildren().add(headerMark);
    }
    headerBrand.getChildren().add(Ui.label(appTitle, "brand"));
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
            "Свернуть меню",
            "toggleNavigation",
            "M3 4 H17 V16 H3 Z M8 4 V16",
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
            "Обновить данные", "retry", Icons.REFRESH, onRefresh == null ? () -> {} : onRefresh);
    refreshButton.setVisible(onRefresh != null);
    refreshButton.setManaged(onRefresh != null);
    busy.setId("busy");
    busy.setMaxSize(16, 16);
    busy.setPrefSize(16, 16);
    busy.setAccessibleText("Загрузка данных");
    busy.setMouseTransparent(true);
    location.setMinWidth(0);
    setBusy(false);

    headerActions.setAlignment(Pos.CENTER_RIGHT);
    var top =
        new HBox(12, headerBrand, headerDivider, location, Ui.spacer(), headerActions, busy, refreshButton);
    top.getStyleClass().add("header");
    top.setAlignment(Pos.CENTER_LEFT);

    var footer = new HBox(footerLabel);
    footer.setAlignment(Pos.CENTER);
    footer.getStyleClass().add("workspace-footer");

    decorativeGrid.setId("decorativeGrid");
    decorativeGrid.setManaged(false);
    decorativeGrid.setMouseTransparent(true);
    var body = new StackPane(decorativeGrid, scroll);
    decorativeGrid.widthProperty().bind(body.widthProperty());
    decorativeGrid.heightProperty().bind(body.heightProperty());
    decorativeGrid.widthProperty().addListener((o, a, b) -> drawDecorativeGrid());
    decorativeGrid.heightProperty().addListener((o, a, b) -> drawDecorativeGrid());

    var workspace = new BorderPane(body, top, null, footer, null);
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
    toast.setMaxWidth(365);
    toast.setMaxHeight(USE_PREF_SIZE);
    toast.setAlignment(Pos.TOP_LEFT);
    toastText.setWrapText(true);
    var dismiss =
        Ui.iconButton("Закрыть уведомление", "dismissToast", Icons.CLOSE, () -> toast.setVisible(false));
    toast.getChildren().addAll(new VBox(4, toastTitle, toastText), Ui.spacer(), dismiss);
    toast.setVisible(false);
    toastLifetime.setOnFinished(event -> toast.setVisible(false));
    StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
    StackPane.setMargin(toast, new Insets(18, 18, 52, 18));

    chrome.setManaged(false);
    chrome.setMouseTransparent(true);
    chrome.widthProperty().bind(widthProperty());
    chrome.heightProperty().bind(heightProperty());
    getChildren().addAll(frame, chrome, toast);

    chrome.widthProperty().addListener((o, a, b) -> drawChrome());
    chrome.heightProperty().addListener((o, a, b) -> drawChrome());
    sidebar.widthProperty().addListener((o, a, b) -> drawChrome());
    top.heightProperty().addListener((o, a, b) -> drawChrome());
    footer.heightProperty().addListener((o, a, b) -> drawChrome());
    widthProperty()
        .addListener(
            (o, a, b) -> updateLayout(b.doubleValue(), scroll.getViewportBounds().getWidth()));
    scroll
        .viewportBoundsProperty()
        .addListener((o, a, b) -> updateLayout(getWidth(), b.getWidth()));
    updateLayout(1280, 1000);
  }

  /** Creates a Desk UI shell without a sidebar — ideal for focused single-flow apps. */
  public static WorkspaceShell minimal(String appTitle, String footerText) {
    return minimal(appTitle, null, footerText);
  }

  /** Creates a sidebarless shell with an optional custom brand SVG path ({@code null} hides logo). */
  public static WorkspaceShell minimal(String appTitle, String brandIconPath, String footerText) {
    var shell = new WorkspaceShell(appTitle, brandIconPath, footerText, null);
    shell.setSidebarVisible(false);
    return shell;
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

  public void addGroup(String title) {
    var label = Ui.label(title, "nav-group");
    label.setMinWidth(0);
    label.opacityProperty().bind(captionOpacity);
    var height = expansion.multiply(38).add(8);
    label.minHeightProperty().bind(height);
    label.prefHeightProperty().bind(height);
    label.maxHeightProperty().bind(height);
    navigation.getChildren().add(label);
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
    this.decorativeGridEnabled = visible;
    decorativeGrid.setVisible(visible);
    if (visible) drawDecorativeGrid();
  }

  public void setBusy(boolean loading) {
    busy.setVisible(loading);
    busy.setManaged(loading);
  }

  public void showToast(String title, String detail, boolean warning) {
    toastTitle.setText(title);
    toastText.setText(detail);
    toast.pseudoClassStateChanged(WARNING, warning);
    toast.setVisible(true);
    var reveal = new FadeTransition(Duration.millis(160), toast);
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
                    Duration.millis(300),
                    new KeyValue(navigationWidth, compact ? 64 : 260, Interpolator.EASE_BOTH)));
        navigationAnimation.play();
        navigationAnimation.setOnFinished(
            e -> {
              sidebar.pseudoClassStateChanged(COMPACT, compactLayout);
              drawChrome();
            });
      }
      toggle.setDisable(automatic);
      toggle.setAccessibleText(compact ? "Развернуть меню" : "Свернуть меню");
    }
    double targetWidth = homeMode ? Math.min(1000, maxContentWidth) : maxContentWidth;
    double effectiveViewport = viewport > 0 ? viewport : (sidebarVisible ? Math.max(0, width - 260) : width);
    double margin = Math.max(24, (effectiveViewport - targetWidth) / 2);
    content.setPadding(new Insets(homeMode ? 54 : 31, margin, 48, margin));
    drawChrome();
  }

  private void drawChrome() {
    var g = chrome.getGraphicsContext2D();
    double width = chrome.getWidth(), height = chrome.getHeight();
    g.clearRect(0, 0, width, height);
    if (width <= 0 || height <= 0) return;
    g.setLineWidth(1);
    g.setStroke(Color.web("#dedfe2"));
    if (sidebarVisible) {
      double divider = Math.floor(sidebar.getWidth()) + .5;
      g.strokeLine(divider, 0, divider, height);
    }
    double top = 57.5, bottom = Math.floor(height - 46) + .5;
    g.strokeLine(0, top, width, top);
    g.strokeLine(0, bottom, width, bottom);
  }

  private void drawDecorativeGrid() {
    double width = decorativeGrid.getWidth();
    double height = decorativeGrid.getHeight();
    var g = decorativeGrid.getGraphicsContext2D();
    g.clearRect(0, 0, width, height);
    if (!decorativeGridEnabled || width <= 0 || height <= 0) return;
    g.setLineWidth(1);
    double right = Math.floor(width) - 16.5;
    double bottom = Math.floor(height) - .5;
    double spanX = Math.clamp(width * .53, 660, 1240);
    double spanY = Math.clamp(height * .34, 300, 450);
    drawGridDirection(g, true, right, bottom, spanY, spanX, GRID_SEED);
    drawGridDirection(g, false, right, bottom, spanX, spanY, ~GRID_SEED);
  }

  private static void drawGridDirection(
      GraphicsContext g,
      boolean horizontal,
      double right,
      double bottom,
      double spread,
      double reach,
      long seed) {
    for (int index = 0; ; index++) {
      double offset = 12 + index * GRID_CELL;
      double distance = offset / spread;
      if (distance > 1.4 || offset > (horizontal ? bottom : right)) break;
      var random = new SplittableRandom(seed + index * 0x9E3779B97F4A7C15L);
      double density = .91 * Math.clamp((1.4 - distance) / .64, 0, 1);
      if (random.nextDouble() > density) continue;
      double profile = Math.sqrt(Math.max(.025, 1 - distance * distance));
      double length = reach * profile * random.nextDouble(.68, 1.12);
      if (random.nextDouble() < .18) length += reach * random.nextDouble(.12, .38);
      if (length < GRID_CELL) continue;
      double x = horizontal ? right : right - offset;
      double y = horizontal ? bottom - offset : bottom;
      drawGridLine(g, horizontal, x, y, length, random);
    }
    g.setGlobalAlpha(1);
  }

  private static void drawGridLine(
      GraphicsContext g,
      boolean horizontal,
      double x,
      double y,
      double length,
      SplittableRandom random) {
    double outerX = horizontal ? x - length : x;
    double outerY = horizontal ? y : y - length;
    var color = Color.web("#dbe0e6", random.nextDouble(.46, .78));
    double fade = Math.min(.60, random.nextDouble(70, 180) / length);
    g.setStroke(
        new LinearGradient(
            outerX,
            outerY,
            x,
            y,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(fade, color),
            new Stop(1, color)));
    int cells = (int) (length / GRID_CELL);
    if (cells >= 6 && random.nextDouble() < .55) {
      double gapStart = random.nextInt(2, cells - 2) * GRID_CELL;
      double gapEnd = Math.min(length, gapStart + random.nextInt(1, 4) * GRID_CELL);
      strokeGridSegment(g, horizontal, x, y, 0, gapStart);
      strokeGridSegment(g, horizontal, x, y, gapEnd, length);
    } else {
      strokeGridSegment(g, horizontal, x, y, 0, length);
    }
  }

  private static void strokeGridSegment(
      GraphicsContext g, boolean horizontal, double x, double y, double from, double to) {
    if (to <= from) return;
    if (horizontal) g.strokeLine(x - from, y, x - to, y);
    else g.strokeLine(x, y - from, x, y - to);
  }
}
