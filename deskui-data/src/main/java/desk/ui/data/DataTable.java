package desk.ui.data;

import desk.ui.control.display.StatusChip;
import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.theme.DeskThemeManager;
import desk.ui.util.RoundedCorners;
import desk.ui.util.SearchHighlight;
import desk.ui.util.SmoothListScroll;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.ListChangeListener;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.skin.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Callback;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

/**
 * Styled {@link TableView} configurator with independent column resizing, theme-aware animated
 * column dividers, column visibility gear menu, dual-chevron sort indicators, smooth scrolling,
 * and typed column factories (text, badge, custom graphic, row action).
 */
public final class DataTable {
  private static final double HEADER_HEIGHT = 44;
  private static final double TABLE_CHROME = HEADER_HEIGHT + 7;
  private static final double VERTICAL_BAR_WIDTH = 12;
  private static final double HORIZONTAL_BAR_THICKNESS = 12;
  private static final double HORIZONTAL_BAR_HEIGHT = 14;
  private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");
  private static final PseudoClass VERTICAL_SCROLLBAR =
      PseudoClass.getPseudoClass("vertical-scrollbar");
  private static final PseudoClass HORIZONTAL_SCROLLBAR =
      PseudoClass.getPseudoClass("horizontal-scrollbar");
  private static final PseudoClass LAST_DATA_ROW = PseudoClass.getPseudoClass("last-data-row");
  private static final PseudoClass PAINTED = PseudoClass.getPseudoClass("painted");
  private static final PseudoClass PAINT_START = PseudoClass.getPseudoClass("paint-start");
  private static final PseudoClass PAINT_END = PseudoClass.getPseudoClass("paint-end");
  private static final String ROW_FILL = "deskui-row-fill";
  private static final String ROW_HEIGHT = "deskui-row-height";
  private static final String ROW_SIZING = "deskui-row-sizing";
  private static final String VIEWPORT_FIT = "deskui-viewport-fit";

  private DataTable() {}

  public static <T> TableView<T> configure(TableView<T> table, String emptyText, double rowHeight) {
    table.getStyleClass().add("dashboard-table");
    table.setMinWidth(0);
    RoundedCorners.clipToThemeSurface(table);
    new SmoothListScroll(table);
    table.setColumnResizePolicy(new IndependentColumnResize());
    table.setFixedCellSize(rowHeight);
    table.setPlaceholder(
        Ui.label(
            emptyText == null || emptyText.isBlank() ? DeskI18n.get("common.empty") : emptyText,
            "chart-empty"));
    VBox.setVgrow(table, Priority.ALWAYS);
    table.getColumns().forEach(column -> prepareColumn(table, column));
    table
        .getColumns()
        .addListener(
            (ListChangeListener<TableColumn<T, ?>>)
                change -> {
                  while (change.next()) {
                    for (var column : change.getAddedSubList()) prepareColumn(table, column);
                  }
                });
    table
        .getSortOrder()
        .addListener(
            (InvalidationListener)
                observable -> {
                  for (var column : table.getColumns()) {
                    if (column.getGraphic() instanceof SortIndicator indicator) indicator.update();
                  }
                });
    fit(table);
    table.setSkin(new DashboardTableSkin<>(table));
    return table;
  }

  private static double tableChrome(TableView<?> table) {
    double borderInsets = table.snappedTopInset() + table.snappedBottomInset();
    double base = HEADER_HEIGHT + Math.max(8, borderInsets + 5);
    return base
        + (table.getPseudoClassStates().contains(HORIZONTAL_SCROLLBAR) ? HORIZONTAL_BAR_HEIGHT : 0);
  }

  public static void fillViewport(
      TableView<?> table, javafx.scene.control.ScrollPane scroll, int minRows) {
    int floorRows = Math.max(3, minRows);
    java.util.function.DoubleSupplier targetPref =
        () -> {
          double chrome = tableChrome(table);
          double minPreferred = chrome + rowHeight(table) * floorRows;
          double viewportHeight = scroll.getViewportBounds().getHeight();
          if (viewportHeight <= 0) return minPreferred;
          double bottomPadding = 32;
          if (table.getParent() instanceof Region parent && parent.getPadding() != null) {
            bottomPadding = Math.max(24, parent.getPadding().getBottom());
          }
          double topY = table.getLayoutY();
          if (topY <= 0
              && table.getParent() instanceof javafx.scene.Parent p
              && p.getChildrenUnmodifiable().indexOf(table) > 0) {
            return minPreferred;
          }
          double available = Math.floor(viewportHeight - topY - bottomPadding);
          return Math.max(minPreferred, available);
        };
    table.getProperties().put(VIEWPORT_FIT, targetPref);
    scroll.viewportBoundsProperty().addListener((o, a, b) -> fit(table));
    table.layoutYProperty().addListener((o, a, b) -> fit(table));
    table
        .sceneProperty()
        .addListener(
            (o, a, b) -> {
              if (b != null) Platform.runLater(() -> fit(table));
            });
    Platform.runLater(() -> fit(table));
  }

  public static void fit(TableView<?> table) {
    double rows = table.getItems().isEmpty() ? 68 : rowsHeight(table);
    double chrome = tableChrome(table);
    double full = chrome + rows;
    table.setMinHeight(Math.min(full, chrome + rowHeight(table) * 3));
    if (!table.prefHeightProperty().isBound()) {
      double preferred =
          table.getProperties().get(VIEWPORT_FIT) instanceof java.util.function.DoubleSupplier calc
              ? calc.getAsDouble()
              : chrome + rowHeight(table) * 7;
      table.setPrefHeight(Math.min(full, preferred));
    }
    table.setMaxHeight(full);
  }

  public static <T> void variableRows(
      TableView<T> table, double normalHeight, ToDoubleFunction<T> heights) {
    table.getProperties().put(ROW_HEIGHT, normalHeight);
    table.getProperties().put(ROW_SIZING, heights);
    table.setFixedCellSize(-1);
    fit(table);
  }

  /** Equal non-null keys form a continuous rounded colored group across adjacent rows. */
  public static <T> void rowFill(TableView<T> table, Function<T, String> fill) {
    table.getProperties().put(ROW_FILL, fill);
    table.requestLayout();
  }

  public static double rowHeight(TableView<?> table) {
    return table.getFixedCellSize() > 0
        ? table.getFixedCellSize()
        : (double) table.getProperties().getOrDefault(ROW_HEIGHT, 40.0);
  }

  @SuppressWarnings("unchecked")
  private static <T> double rowsHeight(TableView<T> table) {
    var sizing = (ToDoubleFunction<T>) table.getProperties().get(ROW_SIZING);
    return sizing == null
        ? table.getItems().size() * rowHeight(table)
        : table.getItems().stream().mapToDouble(sizing).sum();
  }

  public static void setUnavailable(TableView<?> table, String message) {
    table.getItems().clear();
    if (!(table.getPlaceholder() instanceof Label label) || !message.equals(label.getText())) {
      table.setPlaceholder(Ui.label(message, "muted"));
    }
    fit(table);
  }

  public static <T> TableColumn<T, String> column(
      String title, Function<T, String> value, double prefWidth) {
    var column = new TableColumn<T, String>(title);
    column.setPrefWidth(prefWidth);
    column.setMinWidth(Math.max(prefWidth * .72, title.length() * 8.5 + 58));
    column.setReorderable(false);
    column.setCellValueFactory(e -> new ReadOnlyStringWrapper(value.apply(e.getValue())));
    column.setCellFactory(
        ignored ->
            new TableCell<>() {
              @Override
              protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                setAlignment(Pos.CENTER_LEFT);
                setText(empty ? null : text);
              }
            });
    return column;
  }

  /** Creates a status badge column rendering a semantic {@link StatusChip}. */
  public static <T> TableColumn<T, T> badgeColumn(
      String title,
      Function<T, String> textExtractor,
      Function<T, StatusChip.Tone> toneExtractor,
      double prefWidth) {
    return graphicColumn(
        title,
        prefWidth,
        true,
        row -> new StatusChip(textExtractor.apply(row), toneExtractor.apply(row)));
  }

  /** Creates a row-action button column. */
  public static <T> TableColumn<T, T> actionColumn(
      String title, String actionLabel, Consumer<T> onAction, double prefWidth) {
    return graphicColumn(
        title,
        prefWidth,
        false,
        row -> {
          var btn = Ui.button(actionLabel, () -> onAction.accept(row));
          btn.getStyleClass().add("row-action-button");
          return btn;
        });
  }

  /** Creates a custom graphic cell column for arbitrary nodes (sparklines, avatars, action bars). */
  public static <T> TableColumn<T, T> graphicColumn(
      String title, double prefWidth, boolean sortable, Function<T, Node> nodeFactory) {
    var column = new TableColumn<T, T>(title);
    column.setPrefWidth(prefWidth);
    column.setMinWidth(Math.max(prefWidth * .72, 76));
    column.setSortable(sortable);
    column.setReorderable(false);
    column.setCellValueFactory(e -> new ReadOnlyObjectWrapper<>(e.getValue()));
    column.setCellFactory(
        ignored ->
            new TableCell<>() {
              @Override
              protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setAlignment(Pos.CENTER_LEFT);
                setText(null);
                setGraphic(empty || item == null ? null : nodeFactory.apply(item));
              }
            });
    return column;
  }

  public static <T> void highlight(
      TableColumn<T, String> column, ObservableValue<String> query, String styleClass) {
    column.setCellFactory(
        ignored ->
            new TableCell<>() {
              private final ChangeListener<String> changed = (o, a, b) -> updateGraphic();

              {
                query.addListener(new WeakChangeListener<>(changed));
                setAlignment(Pos.CENTER_LEFT);
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
              }

              @Override
              protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                updateGraphic();
              }

              private void updateGraphic() {
                setText(null);
                setGraphic(
                    isEmpty() || getItem() == null
                        ? null
                        : SearchHighlight.highlight(getItem(), query.getValue(), styleClass));
              }
            });
  }

  /** Diff-applies updated rows to minimize virtualized cell churn and updates table height. */
  public static <T> void updateRows(TableView<T> table, List<T> rows) {
    var items = table.getItems();
    if (!items.equals(rows)) {
      int prefix = 0, suffix = 0;
      while (prefix < Math.min(items.size(), rows.size())
          && Objects.equals(items.get(prefix), rows.get(prefix))) prefix++;
      while (suffix < Math.min(items.size(), rows.size()) - prefix
          && Objects.equals(
              items.get(items.size() - 1 - suffix), rows.get(rows.size() - 1 - suffix))) suffix++;
      if (prefix == 0 && suffix == 0) {
        items.setAll(rows);
      } else {
        items.remove(prefix, items.size() - suffix);
        items.addAll(prefix, rows.subList(prefix, rows.size() - suffix));
      }
    }
    fit(table);
  }

  private static void prepareColumn(TableView<?> table, TableColumn<?, ?> column) {
    column.setReorderable(false);
    if (column.getGraphic() instanceof SortIndicator) return;
    var indicator = new SortIndicator(table, column);
    column.setGraphic(column.isSortable() ? indicator : null);
    column.sortableProperty().addListener((o, a, b) -> column.setGraphic(b ? indicator : null));
    column.sortTypeProperty().addListener((o, a, b) -> indicator.update());
    var hiddenSortNode = new Region();
    hiddenSortNode.setMinSize(0, 0);
    hiddenSortNode.setPrefSize(0, 0);
    hiddenSortNode.setMaxSize(0, 0);
    hiddenSortNode.setMouseTransparent(true);
    column.setSortNode(hiddenSortNode);
    indicator.update();
  }

  private static final class IndependentColumnResize
      implements Callback<TableView.ResizeFeatures, Boolean> {
    private boolean manuallySized;

    @SuppressWarnings({"rawtypes", "unchecked"})
    void fitToWidth(TableView<?> table, double width) {
      if (manuallySized || width <= 0 || table.getVisibleLeafColumns().isEmpty()) return;
      var columns = table.getVisibleLeafColumns();
      double minimum = columns.stream().mapToDouble(c -> Math.ceil(c.getMinWidth())).sum();
      double total = Math.max(minimum, Math.floor(width));
      double current = columns.stream().mapToDouble(TableColumn::getWidth).sum();
      if (Math.abs(current - total) <= .25) return;
      double extra = total - minimum;
      double weight =
          columns.stream().mapToDouble(c -> Math.max(1, c.getPrefWidth() - c.getMinWidth())).sum();
      var features = new TableView.ResizeFeatures(table, null, 0.0);
      double assigned = 0;
      for (int i = 0; i < columns.size(); i++) {
        var column = columns.get(i);
        double target =
            i == columns.size() - 1
                ? total - assigned
                : Math.ceil(column.getMinWidth())
                    + Math.floor(
                        extra * Math.max(1, column.getPrefWidth() - column.getMinWidth()) / weight);
        features.setColumnWidth(column, target);
        assigned += column.getWidth();
      }
    }

    @Override
    public Boolean call(TableView.ResizeFeatures features) {
      if (features.getColumn() != null) {
        manuallySized = true;
        boolean resized = TableView.UNCONSTRAINED_RESIZE_POLICY.call(features);
        TableView<?> table = features.getTable();
        double width =
            table.getVisibleLeafColumns().stream().mapToDouble(TableColumn::getWidth).sum();
        if (features.getContentWidth() > 0
            && width > features.getContentWidth() + .5
            && !table.getPseudoClassStates().contains(HORIZONTAL_SCROLLBAR)) {
          table.pseudoClassStateChanged(HORIZONTAL_SCROLLBAR, true);
          fit(table);
        }
        return resized;
      }
      if (!manuallySized && features.getContentWidth() > 0) {
        fitToWidth(features.getTable(), features.getContentWidth());
        return true;
      }
      return true;
    }
  }

  private static final class DashboardTableSkin<T> extends TableViewSkin<T> {
    DashboardTableSkin(TableView<T> table) {
      super(table);
      var flow = (DashboardFlow<T>) getVirtualFlow();
      flow.table = table;
      var verticalVisible = flow.verticalBar().visibleProperty().and(flow.suppressVertical.not());
      verticalVisible.addListener((o, a, b) -> table.pseudoClassStateChanged(VERTICAL_SCROLLBAR, b));
      flow.verticalVisible = verticalVisible;
      var horizontalVisible =
          flow.horizontalBar().visibleProperty().and(flow.suppressHorizontal.not());
      flow.horizontalVisible = horizontalVisible;
      horizontalVisible.addListener(
          (o, a, b) -> {
            table.pseudoClassStateChanged(HORIZONTAL_SCROLLBAR, b);
            Platform.runLater(() -> fit(table));
          });
      table.pseudoClassStateChanged(VERTICAL_SCROLLBAR, verticalVisible.get());
      table.pseudoClassStateChanged(HORIZONTAL_SCROLLBAR, horizontalVisible.get());
      fit(table);
    }

    @Override
    protected VirtualFlow<TableRow<T>> createVirtualFlow() {
      return new DashboardFlow<>();
    }

    @Override
    protected TableHeaderRow createTableHeaderRow() {
      return new DashboardHeaderRow(this);
    }
  }

  private static final class DashboardHeaderRow extends TableHeaderRow {
    private final TableView<?> table;
    private final Button settings;
    private final Region settingsBackdrop = new Region();
    private final ContextMenu menu = new ContextMenu();

    DashboardHeaderRow(TableViewSkinBase<?, ?, ?, ?, ?> skin) {
      super(skin);
      table = (TableView<?>) skin.getSkinnable();
      ((DashboardRootHeader) getRootHeader()).attach(table);
      settings =
          Ui.button(
              "",
              null,
              () -> {
                if (menu.isShowing()) menu.hide();
                else openSettings();
              });
      settings.getStyleClass().add("table-settings-button");
      settings.setGraphic(Icons.of(Icons.GEAR));
      settings.accessibleTextProperty().bind(DeskI18n.binding("table.columns.settings"));
      settings.setManaged(false);
      settingsBackdrop.setManaged(false);
      settingsBackdrop.setMouseTransparent(true);
      settingsBackdrop.getStyleClass().add("table-settings-backdrop");
      menu.getStyleClass().add("column-settings-menu");
      getChildren().addAll(settingsBackdrop, settings);
    }

    @Override
    protected void layoutChildren() {
      super.layoutChildren();
      if (settings == null) return;
      settingsBackdrop.toFront();
      settings.toFront();
      double backdropWidth = Math.min(60, getWidth());
      settingsBackdrop.resizeRelocate(
          getWidth() - backdropWidth, 0, backdropWidth, Math.max(0, getHeight() - 1));
      settings.resizeRelocate(Math.max(0, getWidth() - 34), (getHeight() - 28) / 2, 28, 28);
    }

    private void openSettings() {
      menu.getItems().clear();
      var checks = new LinkedHashMap<TableColumn<?, ?>, CheckBox>();
      Runnable update =
          () -> {
            long visible = table.getColumns().stream().filter(TableColumn::isVisible).count();
            checks.forEach(
                (column, check) -> {
                  check.setSelected(column.isVisible());
                  check.setDisable(visible == 1 && column.isVisible());
                });
          };
      for (var column : table.getColumns()) {
        var check =
            new CheckBox(
                column.getText().isBlank() ? DeskI18n.get("common.actions") : column.getText());
        check.getStyleClass().add("column-settings-check");
        check.setMaxWidth(Double.MAX_VALUE);
        checks.put(column, check);
        var item = new CustomMenuItem(check, false);
        item.getStyleClass().add("column-settings-item");
        menu.getItems().add(item);
        check.setOnAction(
            e -> {
              if (check.isSelected()
                  || table.getColumns().stream().filter(TableColumn::isVisible).count() > 1) {
                column.setVisible(check.isSelected());
                if (!check.isSelected()) table.getSortOrder().remove(column);
                table.requestLayout();
              }
              update.run();
            });
      }
      update.run();
      var bounds = settings.localToScreen(settings.getBoundsInLocal());
      if (bounds == null) return;
      DeskThemeManager.syncPopupScene(menu.getScene(), table.getScene());
      menu.show(settings, bounds.getMinX(), bounds.getMaxY() + 4);
      DeskThemeManager.syncPopupScene(menu.getScene(), table.getScene());
      menu.setX(bounds.getMaxX() - menu.getWidth());
    }

    @Override
    protected NestedTableColumnHeader createRootHeader() {
      return new DashboardRootHeader();
    }
  }

  private static final class DashboardRootHeader extends NestedTableColumnHeader {
    private final Group dividers = new Group();
    private final Map<Rectangle, AnimatedDivider> handles = new LinkedHashMap<>();
    private TableView<?> table;

    DashboardRootHeader() {
      super(null);
      dividers.setManaged(false);
      dividers.setMouseTransparent(true);
    }

    void attach(TableView<?> table) {
      this.table = table;
      syncDividers();
    }

    @Override
    protected void layoutChildren() {
      super.layoutChildren();
      if (table == null) return;
      syncDividers();
      if (getChildren().getLast() != dividers) dividers.toFront();
    }

    private void syncDividers() {
      var current =
          getChildrenUnmodifiable().stream()
              .filter(node -> node instanceof Rectangle)
              .map(node -> (Rectangle) node)
              .toList();
      handles
          .entrySet()
          .removeIf(
              entry -> {
                if (current.contains(entry.getKey())) return false;
                entry.getValue().dispose();
                return true;
              });
      for (var handle : current) {
        handles.computeIfAbsent(handle, rectangle -> new AnimatedDivider(rectangle, table));
      }
      var lines = handles.values().stream().map(divider -> divider.line).toList();
      if (!dividers.getChildren().equals(lines)) dividers.getChildren().setAll(lines);
      if (!getChildren().contains(dividers)) getChildren().add(dividers);
    }
  }

  private static final class AnimatedDivider {
    private static final double REST_HEIGHT = 21;
    private static final double DURATION_MS = 150;
    private final Rectangle line = new Rectangle();
    private final SimpleDoubleProperty progress = new SimpleDoubleProperty();
    private final Timeline animation = new Timeline();
    private boolean hovered;
    private boolean dragging;
    private double target;

    AnimatedDivider(Rectangle handle, TableView<?> table) {
      handle.getStyleClass().add("column-width-handle");
      line.getStyleClass().add("column-divider-line");
      line.getProperties().put("TableColumn", handle.getProperties().get("TableColumn"));
      line.setMouseTransparent(true);
      line.widthProperty().bind(progress.add(1));
      line.heightProperty()
          .bind(
              Bindings.createDoubleBinding(
                  () -> {
                    double full = handle.getHeight();
                    double rest = Math.min(REST_HEIGHT, full);
                    return rest + (full - rest) * progress.get();
                  },
                  handle.heightProperty(),
                  progress));
      line.xProperty()
          .bind(
              handle
                  .layoutXProperty()
                  .add(handle.xProperty())
                  .add(handle.widthProperty().divide(2))
                  .subtract(1));
      line.yProperty()
          .bind(
              handle
                  .layoutYProperty()
                  .add(handle.yProperty())
                  .add(handle.heightProperty().divide(2))
                  .subtract(line.heightProperty().divide(2)));
      line.fillProperty()
          .bind(
              Bindings.createObjectBinding(
                  () -> {
                    var palette = DeskThemeManager.palette();
                    return palette.hairline().interpolate(palette.accent(), progress.get());
                  },
                  progress,
                  DeskThemeManager.revisionProperty()));
      line.visibleProperty().bind(handle.visibleProperty());
      line.opacityProperty()
          .bind(
              Bindings.createDoubleBinding(
                  () -> {
                    var columns = table.getVisibleLeafColumns();
                    return !columns.isEmpty()
                            && columns.getLast() == line.getProperties().get("TableColumn")
                        ? progress.get()
                        : 1;
                  },
                  table.getVisibleLeafColumns(),
                  progress));
      handle
          .hoverProperty()
          .addListener(
              (o, a, b) -> {
                hovered = b;
                animate();
              });
      handle.addEventFilter(
          MouseEvent.MOUSE_ENTERED,
          e -> {
            hovered = true;
            animate();
          });
      handle.addEventFilter(
          MouseEvent.MOUSE_EXITED,
          e -> {
            hovered = false;
            animate();
          });
      handle.addEventFilter(
          MouseEvent.MOUSE_PRESSED,
          e -> {
            dragging = true;
            animate();
          });
      handle.addEventFilter(
          MouseEvent.MOUSE_RELEASED,
          e -> {
            dragging = false;
            animate();
          });
      hovered = handle.isHover();
      animate();
    }

    private void animate() {
      double next = hovered || dragging ? 1 : 0;
      if (target == next) return;
      target = next;
      animation.stop();
      animation
          .getKeyFrames()
          .setAll(
              new KeyFrame(
                  Duration.millis(Math.max(1, DURATION_MS * Math.abs(next - progress.get()))),
                  new KeyValue(progress, next, Interpolator.EASE_BOTH)));
      animation.playFromStart();
    }

    void dispose() {
      animation.stop();
      line.xProperty().unbind();
      line.yProperty().unbind();
      line.widthProperty().unbind();
      line.heightProperty().unbind();
      line.fillProperty().unbind();
      line.visibleProperty().unbind();
      line.opacityProperty().unbind();
    }
  }

  private static final class DashboardFlow<T> extends VirtualFlow<TableRow<T>> {
    private final SimpleBooleanProperty suppressVertical = new SimpleBooleanProperty();
    private final SimpleBooleanProperty suppressHorizontal = new SimpleBooleanProperty();
    @SuppressWarnings("unused")
    private BooleanBinding verticalVisible;
    @SuppressWarnings("unused")
    private BooleanBinding horizontalVisible;
    private TableView<T> table;

    DashboardFlow() {
      var width = Bindings.when(suppressVertical).then(0.0).otherwise(VERTICAL_BAR_WIDTH);
      verticalBar().minWidthProperty().bind(width);
      verticalBar().prefWidthProperty().bind(width);
      verticalBar().maxWidthProperty().bind(width);
      verticalBar().opacityProperty().bind(Bindings.when(suppressVertical).then(0.0).otherwise(1.0));
      verticalBar().mouseTransparentProperty().bind(suppressVertical);

      var height = Bindings.when(suppressHorizontal).then(0.0).otherwise(HORIZONTAL_BAR_THICKNESS);
      horizontalBar().minHeightProperty().bind(height);
      horizontalBar().prefHeightProperty().bind(height);
      horizontalBar().maxHeightProperty().bind(height);
      horizontalBar()
          .opacityProperty()
          .bind(Bindings.when(suppressHorizontal).then(0.0).otherwise(1.0));
      horizontalBar().mouseTransparentProperty().bind(suppressHorizontal);
    }

    ScrollBar verticalBar() {
      return getVbar();
    }

    ScrollBar horizontalBar() {
      return getHbar();
    }

    @Override
    protected void setCellIndex(TableRow<T> row, int index) {
      super.setCellIndex(row, index);
      markLast(row);
    }

    @Override
    protected void layoutChildren() {
      updateScrollbarSpace();
      if (suppressVertical.get() && getPosition() > 0) setPosition(0);
      if (suppressHorizontal.get() && horizontalBar().getValue() != horizontalBar().getMin()) {
        horizontalBar().setValue(horizontalBar().getMin());
      }
      super.layoutChildren();
      if (updateScrollbarSpace()) Platform.runLater(this::requestLayout);
      if (suppressHorizontal.get() && horizontalBar().getValue() != horizontalBar().getMin()) {
        horizontalBar().setValue(horizontalBar().getMin());
      }
      for (var row : getCells()) markLast(row);
    }

    private boolean updateScrollbarSpace() {
      if (table == null || getWidth() <= 0 || getHeight() <= 0) return false;
      double columns =
          table.getVisibleLeafColumns().stream().mapToDouble(TableColumn::getWidth).sum();
      double rows = rowsHeight(table);
      boolean vertical = rows > getHeight() + 1.5;
      if (table.getColumnResizePolicy() instanceof IndependentColumnResize policy
          && !policy.manuallySized) {
        policy.fitToWidth(table, getWidth() - (vertical ? VERTICAL_BAR_WIDTH : 0));
        columns = table.getVisibleLeafColumns().stream().mapToDouble(TableColumn::getWidth).sum();
      }
      boolean horizontal = columns > getWidth() - (vertical ? VERTICAL_BAR_WIDTH : 0) + .5;
      if (horizontal && rows > getHeight() - HORIZONTAL_BAR_THICKNESS) vertical = true;
      horizontal = columns > getWidth() - (vertical ? VERTICAL_BAR_WIDTH : 0) + .5;
      boolean hideVertical = !vertical;
      boolean hideHorizontal = !horizontal;
      boolean changed =
          suppressVertical.get() != hideVertical || suppressHorizontal.get() != hideHorizontal;
      suppressVertical.set(hideVertical);
      suppressHorizontal.set(hideHorizontal);
      return changed;
    }

    @SuppressWarnings("unchecked")
    private void markLast(TableRow<T> row) {
      row.pseudoClassStateChanged(
          LAST_DATA_ROW,
          !row.isEmpty() && row.getIndex() >= 0 && row.getIndex() == getCellCount() - 1);
      var fill = table == null ? null : (Function<T, String>) table.getProperties().get(ROW_FILL);
      int index = row.getIndex();
      boolean dataRow =
          table != null && !row.isEmpty() && index >= 0 && index < table.getItems().size();
      String color = dataRow && fill != null ? fill.apply(table.getItems().get(index)) : null;
      boolean previous =
          color != null && index > 0 && color.equals(fill.apply(table.getItems().get(index - 1)));
      boolean next =
          color != null
              && index + 1 < table.getItems().size()
              && color.equals(fill.apply(table.getItems().get(index + 1)));
      row.pseudoClassStateChanged(PAINTED, color != null);
      row.pseudoClassStateChanged(PAINT_START, color != null && !previous);
      row.pseudoClassStateChanged(PAINT_END, color != null && !next);
    }
  }

  private static final class SortIndicator extends Group {
    private final TableView<?> table;
    private final TableColumn<?, ?> column;
    private final SVGPath up = chevron("M0 3 L2.5 0.5 L5 3");
    private final SVGPath down = chevron("M0 6 L2.5 8.5 L5 6");

    SortIndicator(TableView<?> table, TableColumn<?, ?> column) {
      this.table = table;
      this.column = column;
      getStyleClass().add("column-sort-indicator");
      getChildren().addAll(up, down);
      setMouseTransparent(true);
    }

    void update() {
      boolean sorted = table.getSortOrder().contains(column);
      up.pseudoClassStateChanged(
          ACTIVE, sorted && column.getSortType() == TableColumn.SortType.ASCENDING);
      down.pseudoClassStateChanged(
          ACTIVE, sorted && column.getSortType() == TableColumn.SortType.DESCENDING);
    }

    private static SVGPath chevron(String path) {
      var shape = new SVGPath();
      shape.setContent(path);
      shape.getStyleClass().add("column-sort-chevron");
      return shape;
    }
  }
}
