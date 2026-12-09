package desk.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Concise builders for styled primitives: labels, buttons, cards, headers and notices. */
public final class Ui {
  private static final PseudoClass WARNING = PseudoClass.getPseudoClass("warning");

  private Ui() {}

  public static Label label(String text, String... styleClasses) {
    var label = new Label(text);
    label.getStyleClass().addAll(styleClasses);
    return label;
  }

  public static Button button(String text, Runnable action) {
    return button(text, null, action);
  }

  public static Button button(String text, String id, Runnable action) {
    var button = new Button(text);
    if (id != null && !id.isEmpty()) button.setId(id);
    if (action != null) button.setOnAction(e -> action.run());
    return button;
  }

  public static Button primaryButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("primary");
    return button;
  }

  public static Button dangerButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("danger");
    return button;
  }

  public static Button textButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("text-button");
    return button;
  }

  public static Button iconButton(String tooltip, String id, String svgPath, Runnable action) {
    var button = button("", id, action);
    button.setGraphic(Icons.of(svgPath));
    button.setAccessibleText(tooltip);
    if (tooltip != null && !tooltip.isEmpty()) button.setTooltip(new Tooltip(tooltip));
    button.getStyleClass().add("icon-button");
    return button;
  }

  public static Region spacer() {
    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    return spacer;
  }

  public static VBox card(Node... children) {
    var box = new VBox(10, children);
    box.getStyleClass().add("card");
    return box;
  }

  public static VBox pageHeading(String title, String description, Node... trailingActions) {
    var titleLabel = label(title, "page-title");
    Node headerRow;
    if (trailingActions.length == 0) {
      headerRow = titleLabel;
    } else {
      var row = new HBox(10, titleLabel, spacer());
      row.getChildren().addAll(trailingActions);
      row.setAlignment(Pos.CENTER_LEFT);
      headerRow = row;
    }
    var box = new VBox(6, headerRow);
    if (description != null && !description.isBlank()) {
      var desc = label(description, "page-description");
      desc.setWrapText(true);
      box.getChildren().add(desc);
    }
    box.getStyleClass().add("page-heading");
    return box;
  }

  public static Label notice(String text, boolean warning) {
    var label = label(text, "notice");
    label.setWrapText(true);
    label.setMaxWidth(Double.MAX_VALUE);
    label.pseudoClassStateChanged(WARNING, warning);
    return label;
  }
}
