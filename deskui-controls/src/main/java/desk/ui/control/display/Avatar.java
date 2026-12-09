package desk.ui.control.display;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import javafx.scene.layout.StackPane;

import java.util.Locale;

/**
 * Circular or rounded-square avatar displaying user initials or a vector icon.
 */
public final class Avatar extends StackPane {
  public Avatar(String fullNameOrInitials, double size, boolean circular) {
    getStyleClass().add("desk-avatar");
    setMinSize(size, size);
    setPrefSize(size, size);
    setMaxSize(size, size);
    double radius = circular ? size / 2.0 : Math.max(6, size * 0.24);
    setStyle("-fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";");

    var label = Ui.label(extractInitials(fullNameOrInitials), "desk-avatar-label");
    label.setStyle("-fx-font-size: " + Math.round(size * 0.38) + "px;");
    getChildren().add(label);
  }

  public static Avatar ofIcon(String svgPath, double size, boolean circular) {
    var avatar = new Avatar("", size, circular);
    avatar.getChildren().setAll(Icons.of(svgPath, size / 34.0));
    return avatar;
  }

  private static String extractInitials(String text) {
    if (text == null || text.isBlank()) return "?";
    String[] parts = text.strip().split("\\s+");
    if (parts.length == 1) {
      String word = parts[0];
      return word.substring(0, Math.min(2, word.length())).toUpperCase(Locale.ROOT);
    }
    return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase(Locale.ROOT);
  }
}
