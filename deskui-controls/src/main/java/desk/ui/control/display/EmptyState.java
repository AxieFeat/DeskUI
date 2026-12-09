package desk.ui.control.display;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Centered dashed placeholder card for empty lists, zero-result searches, or onboarding states.
 */
public final class EmptyState extends VBox {
  public EmptyState(String iconPath, String title, String description, Node... actions) {
    super(10);
    getStyleClass().add("empty-state");
    setAlignment(Pos.CENTER);

    if (iconPath != null && !iconPath.isBlank()) {
      var iconCircle = new StackPane(Icons.of(iconPath, 1.15));
      iconCircle.getStyleClass().add("empty-state-icon");
      getChildren().add(iconCircle);
    }

    var titleLabel = Ui.sectionTitle(title);
    titleLabel.setWrapText(true);
    getChildren().add(titleLabel);

    if (description != null && !description.isBlank()) {
      var descLabel = Ui.muted(description);
      descLabel.setMaxWidth(440);
      descLabel.setStyle("-fx-text-alignment: center;");
      getChildren().add(descLabel);
    }

    if (actions != null && actions.length > 0) {
      var bar = Ui.row(10, actions);
      bar.setAlignment(Pos.CENTER);
      getChildren().add(bar);
    }
  }
}
