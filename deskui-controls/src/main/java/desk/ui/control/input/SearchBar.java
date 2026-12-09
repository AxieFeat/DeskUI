package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.List;

/** Search input with leading icon, clear button, shortcut badge and responsive action toolbar. */
public final class SearchBar {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");

  private SearchBar() {}

  public static HBox create(TextField query, String id, String clearId, Runnable submit) {
    return create(query, id, clearId, submit, () -> {}, "Ctrl", "K");
  }

  public static HBox create(
      TextField query,
      String id,
      String clearId,
      Runnable submit,
      Runnable cleared,
      String... shortcutKeys) {
    if (query.getTextFormatter() == null) {
      query.setTextFormatter(
          new TextFormatter<>(c -> c.getControlNewText().length() <= 240 ? c : null));
    }
    if (query.getPromptText() == null || query.getPromptText().isEmpty()) {
      query.promptTextProperty().bind(DeskI18n.binding("common.search.placeholder"));
    }
    var search =
        Ui.iconButton(
            DeskI18n.get("common.search"),
            id,
            Icons.SEARCH,
            () -> {
              query.requestFocus();
              if (submit != null) submit.run();
            });
    search.setFocusTraversable(false);
    if (submit != null) {
      query.setOnAction(e -> submit.run());
    }

    var clear =
        Ui.button(
            "",
            clearId,
            () -> {
              query.clear();
              query.requestFocus();
              if (cleared != null) cleared.run();
            });
    clear.setGraphic(Icons.of(Icons.CLOSE));
    clear.getStyleClass().add("clear-search");
    clear.setFocusTraversable(false);
    clear.accessibleTextProperty().bind(DeskI18n.binding("common.search.clear"));
    clear.visibleProperty().bind(query.textProperty().isNotEmpty());
    clear.managedProperty().bind(clear.visibleProperty());

    var field = new HBox(5, search, query, clear);
    if (shortcutKeys != null && shortcutKeys.length > 0) {
      var hint = new HBox(3);
      hint.setAlignment(Pos.CENTER);
      for (String key : shortcutKeys) {
        hint.getChildren().add(Ui.label(key, "keyboard-key"));
      }
      field.getChildren().add(hint);
    }
    field.setAlignment(Pos.CENTER_LEFT);
    field.getStyleClass().add("search-field");
    query.focusedProperty().addListener((o, a, b) -> field.pseudoClassStateChanged(FOCUS_WITHIN, b));
    HBox.setHgrow(query, Priority.ALWAYS);
    HBox.setHgrow(field, Priority.ALWAYS);
    return field;
  }

  /** Responsive toolbar pairing a flexible search field with trailing action buttons. */
  public static GridPane toolbar(HBox field, Node... actions) {
    var bar = new GridPane();
    bar.setHgap(10);
    bar.setVgap(8);
    var searchTrack = new ColumnConstraints();
    searchTrack.setHgrow(Priority.ALWAYS);
    var actionTrack = new ColumnConstraints();
    actionTrack.setHgrow(Priority.NEVER);
    actionTrack.setFillWidth(false);
    var buttons = new HBox(10, actions);
    buttons.setAlignment(Pos.CENTER_RIGHT);
    bar.add(field, 0, 0);
    bar.add(buttons, 1, 0);
    bar.getColumnConstraints().addAll(searchTrack, actionTrack);
    Runnable adjust =
        () -> {
          boolean compact = bar.getWidth() < buttons.prefWidth(-1) + 230;
          if (compact == (GridPane.getRowIndex(buttons) == 1)) return;
          GridPane.setColumnIndex(buttons, compact ? 0 : 1);
          GridPane.setRowIndex(buttons, compact ? 1 : 0);
          bar.getColumnConstraints()
              .setAll(compact ? List.of(searchTrack) : List.of(searchTrack, actionTrack));
        };
    bar.widthProperty().addListener((o, a, b) -> adjust.run());
    buttons.widthProperty().addListener((o, a, b) -> adjust.run());
    bar.setMinWidth(0);
    return bar;
  }
}
