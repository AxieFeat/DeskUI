package desk.ui.data;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.List;

/** Synchronized pagination bar; multiple bars can bind to a single {@link Model}. */
public final class PaginationBar extends BorderPane {
  public static final class Model {
    public final StringProperty pageText = new SimpleStringProperty();
    public final ObjectProperty<Integer> size = new SimpleObjectProperty<>();
    public final LongProperty count = new SimpleLongProperty();
    public final IntegerProperty last = new SimpleIntegerProperty(1);
    private Runnable changed = () -> {};
    private boolean quiet;
    private boolean countKnown;
    private boolean commitRequested;

    public Model(int page, int pageSize) {
      pageText.set(Integer.toString(page));
      size.set(pageSize);
      pageText.addListener(
          (o, a, b) -> {
            if (!quiet) changed.run();
          });
      size.addListener(
          (o, a, b) -> {
            if (b == null) return;
            reset();
            updateLast();
            changed.run();
          });
    }

    public void onChange(Runnable change) {
      this.changed = change == null ? () -> {} : change;
    }

    public int page() {
      try {
        return Integer.parseInt(pageText.get());
      } catch (NumberFormatException ignored) {
        return 0;
      }
    }

    public int size() {
      return size.get();
    }

    public boolean outOfRange() {
      return page() < 1 || (countKnown && page() > last.get());
    }

    public void setCount(long value) {
      countKnown = true;
      count.set(value);
      updateLast();
      if (commitRequested) {
        commitRequested = false;
        commit();
      }
    }

    public void invalidateCount() {
      countKnown = false;
      commitRequested = false;
    }

    private void updateLast() {
      last.set(Math.max(1, (int) Math.min(Integer.MAX_VALUE, (count.get() + size() - 1) / size())));
    }

    public void reset() {
      quiet = true;
      pageText.set("1");
      quiet = false;
    }

    public void go(int target) {
      pageText.set(Integer.toString(Math.clamp(target, 1, last.get())));
    }

    public void commit() {
      if (!countKnown && page() > 0) {
        commitRequested = true;
        return;
      }
      if (outOfRange()) go(page());
      else if (!pageText.get().equals(Integer.toString(page()))) go(page());
    }
  }

  public PaginationBar(Model model, String kind, String place) {
    this(model, kind, place, List.of(10, 25, 50, 100));
  }

  public PaginationBar(Model model, String kind, String place, List<Integer> pageSizes) {
    getStyleClass().add("pagination-bar");
    String suffix =
        (kind == null || kind.isEmpty()
                ? ""
                : Character.toUpperCase(kind.charAt(0)) + kind.substring(1))
            + (place == null ? "" : place);
    var first =
        arrow(
            Icons.CHEVRON_FIRST,
            "first" + suffix,
            "pagination.first",
            () -> model.go(1));
    var previous =
        arrow(
            Icons.CHEVRON_LEFT,
            "previous" + suffix,
            "pagination.previous",
            () -> model.go(model.page() - 1));
    var next =
        arrow(
            Icons.CHEVRON_RIGHT,
            "next" + suffix,
            "pagination.next",
            () -> model.go(model.page() + 1));
    var end =
        arrow(
            Icons.CHEVRON_LAST,
            "last" + suffix,
            "pagination.last",
            () -> model.go(model.last.get()));
    first
        .disableProperty()
        .bind(Bindings.createBooleanBinding(() -> model.page() <= 1, model.pageText));
    previous.disableProperty().bind(first.disableProperty());
    next.disableProperty()
        .bind(
            Bindings.createBooleanBinding(
                () -> model.page() >= model.last.get(), model.pageText, model.last));
    end.disableProperty().bind(next.disableProperty());

    var number = new TextField();
    number.setId(kind + "Page" + place);
    number.getStyleClass().add("page-number");
    number.setTextFormatter(
        new TextFormatter<>(c -> c.getControlNewText().matches("[0-9]{0,9}") ? c : null));
    number.textProperty().bindBidirectional(model.pageText);
    number.accessibleTextProperty().bind(DeskI18n.binding("pagination.page"));
    number.setOnAction(e -> model.commit());
    number
        .focusedProperty()
        .addListener(
            (o, a, b) -> {
              if (!b) model.commit();
            });
    var total = Ui.label("", "pagination-total");
    total
        .textProperty()
        .bind(
            Bindings.createStringBinding(
                () -> DeskI18n.format("pagination.of_last", model.last.get()),
                model.last,
                DeskI18n.localeProperty()));
    var indicator = new HBox(6, number, total);
    indicator.setAlignment(Pos.CENTER);
    indicator.getStyleClass().add("pagination-indicator");
    var controls = new HBox(2, first, previous, indicator, next, end);
    controls.getStyleClass().add("pagination-controls");
    controls.setAlignment(Pos.CENTER);
    controls.setMaxWidth(Region.USE_PREF_SIZE);

    var caption = Ui.label("", "table-count");
    caption.setId(kind + "Count" + place);
    caption
        .textProperty()
        .bind(
            Bindings.createStringBinding(
                () -> DeskI18n.pluralRecords(model.count.get()),
                model.count,
                DeskI18n.localeProperty()));
    var left = new HBox(caption);
    left.setAlignment(Pos.CENTER_LEFT);

    var size = new ComboBox<Integer>(FXCollections.observableArrayList(pageSizes));
    size.setId(kind + "Size" + place);
    size.getStyleClass().add("page-size");
    size.accessibleTextProperty().bind(DeskI18n.binding("pagination.page_size"));
    size.valueProperty().bindBidirectional(model.size);
    var sizeCaption = Ui.label("", "pagination-total");
    sizeCaption.textProperty().bind(DeskI18n.binding("pagination.rows_label"));
    sizeCaption.setMinWidth(Region.USE_PREF_SIZE);
    var right = new HBox(6, sizeCaption, size);
    right.setAlignment(Pos.CENTER_RIGHT);
    left.setPrefWidth(148);
    right.setPrefWidth(148);
    sizeCaption.visibleProperty().bind(widthProperty().greaterThan(540));
    sizeCaption.managedProperty().bind(sizeCaption.visibleProperty());

    setLeft(left);
    setCenter(controls);
    setRight(right);
    BorderPane.setAlignment(controls, Pos.CENTER);
  }

  private static Button arrow(String path, String id, String titleKey, Runnable action) {
    var button = Ui.button("", id, action);
    button.setGraphic(Icons.of(path));
    button.getStyleClass().add("page-control");
    var tip = new Tooltip();
    tip.textProperty().bind(DeskI18n.binding(titleKey));
    button.setTooltip(tip);
    button.accessibleTextProperty().bind(DeskI18n.binding(titleKey));
    return button;
  }
}
