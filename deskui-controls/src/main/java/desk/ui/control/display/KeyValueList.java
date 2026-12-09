package desk.ui.control.display;

import desk.ui.core.Ui;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Structured key-value details card displaying labeled attributes with Hairline row dividers.
 */
public final class KeyValueList extends VBox {
  private final List<HBox> rows = new ArrayList<>();

  public KeyValueList() {
    super(0);
    getStyleClass().add("details-card");
  }

  public KeyValueList addRow(String key, String value) {
    var valueBox = Ui.label(value, "details-value");
    return addRow(key, valueBox);
  }

  public KeyValueList addRow(String key, Node valueNode) {
    var keyLabel = Ui.label(key, "form-field-label");
    keyLabel.setMinWidth(140);
    var row = new HBox(16, keyLabel, Ui.spacer(), valueNode);
    row.setAlignment(Pos.CENTER_LEFT);
    row.getStyleClass().add("details-row");
    for (HBox prev : rows) {
      prev.getStyleClass().remove("details-row-last");
    }
    row.getStyleClass().add("details-row-last");
    rows.add(row);
    getChildren().add(row);
    return this;
  }
}
