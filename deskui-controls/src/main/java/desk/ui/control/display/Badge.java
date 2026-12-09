package desk.ui.control.display;

import desk.ui.core.Ui;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Wraps any target {@link Node} (icon button, avatar, card) with a top-right notification counter
 * pill that auto-hides when empty or zero.
 */
public final class Badge extends StackPane {
  public enum Tone {
    DANGER(""),
    ACCENT("badge-accent"),
    SUCCESS("badge-success"),
    WARNING("badge-warning");

    final String styleClass;

    Tone(String styleClass) {
      this.styleClass = styleClass;
    }
  }

  private final Label pill = Ui.label("", "desk-badge-pill");

  public Badge(Node target, int count, Tone tone) {
    setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    pill.setMouseTransparent(true);
    if (tone != null && !tone.styleClass.isEmpty()) {
      pill.getStyleClass().add(tone.styleClass);
    }
    StackPane.setAlignment(pill, Pos.TOP_RIGHT);
    pill.setTranslateX(5);
    pill.setTranslateY(-5);
    getChildren().addAll(target, pill);
    setCount(count);
  }

  public void setCount(int count) {
    pill.setVisible(count > 0);
    pill.setManaged(count > 0);
    pill.setText(count > 99 ? "99+" : Integer.toString(count));
  }

  public void setText(String text) {
    boolean show = text != null && !text.isBlank();
    pill.setVisible(show);
    pill.setManaged(show);
    pill.setText(show ? text : "");
  }
}
