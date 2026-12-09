package desk.ui;

import javafx.scene.Scene;

import java.util.Objects;

/** Entry point for attaching the Desk UI stylesheet to any JavaFX {@link Scene}. */
public final class DeskTheme {
  public static final String STYLESHEET_PATH = "desk/ui/desk-ui.css";

  private DeskTheme() {}

  public static String stylesheetUrl() {
    return Objects.requireNonNull(
            DeskTheme.class.getResource(STYLESHEET_PATH),
            "Missing stylesheet resource: " + STYLESHEET_PATH)
        .toExternalForm();
  }

  /** Applies the Desk UI theme to the scene without duplicating existing entries. */
  public static void apply(Scene scene) {
    String url = stylesheetUrl();
    if (!scene.getStylesheets().contains(url)) {
      scene.getStylesheets().add(url);
    }
  }
}
