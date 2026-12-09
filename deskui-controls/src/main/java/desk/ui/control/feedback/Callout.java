package desk.ui.control.feedback;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Multi-line semantic alert callout with leading icon, title, body text, optional trailing action
 * and optional dismiss button.
 */
public final class Callout extends HBox {
  public enum Tone {
    INFO("", Icons.INFO),
    SUCCESS("callout-success", Icons.CHECK_CIRCLE),
    WARNING("callout-warning", Icons.ALERT_TRIANGLE),
    DANGER("callout-danger", Icons.ALERT_TRIANGLE);

    final String styleClass;
    final String defaultIcon;

    Tone(String styleClass, String defaultIcon) {
      this.styleClass = styleClass;
      this.defaultIcon = defaultIcon;
    }
  }

  public Callout(Tone tone, String title, String message, boolean dismissible, Node... actions) {
    super(12);
    getStyleClass().add("callout");
    Tone effective = tone == null ? Tone.INFO : tone;
    if (!effective.styleClass.isEmpty()) {
      getStyleClass().add(effective.styleClass);
    }
    setAlignment(Pos.TOP_LEFT);

    var iconBox = new StackPane(Icons.of(effective.defaultIcon));
    iconBox.getStyleClass().add("callout-icon");
    iconBox.setMinSize(22, 22);
    iconBox.setPrefSize(22, 22);
    iconBox.setMaxSize(22, 22);

    var titleLabel = Ui.label(title, "callout-title");
    titleLabel.setWrapText(true);

    var textBox = new VBox(4, titleLabel);
    if (message != null && !message.isBlank()) {
      var bodyLabel = Ui.label(message, "callout-body");
      bodyLabel.setWrapText(true);
      textBox.getChildren().add(bodyLabel);
    }
    if (actions != null && actions.length > 0) {
      textBox.getChildren().add(Ui.row(8, actions));
    }
    HBox.setHgrow(textBox, Priority.ALWAYS);
    getChildren().addAll(iconBox, textBox);

    if (dismissible) {
      var closeBtn =
          Ui.iconButton(
              DeskI18n.get("common.close"),
              Icons.CLOSE,
              () -> {
                setVisible(false);
                setManaged(false);
              });
      getChildren().add(closeBtn);
    }
  }
}
