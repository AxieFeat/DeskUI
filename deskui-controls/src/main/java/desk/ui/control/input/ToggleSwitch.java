package desk.ui.control.input;

import desk.ui.theme.DeskThemeManager;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/** Compact rounded switch matching DeskUI track and thumb tokens with theme-aware motion. */
public final class ToggleSwitch extends ToggleButton {
  private final Region thumb = new Region();
  private final TranslateTransition slide = new TranslateTransition();

  public ToggleSwitch() {
    this("");
  }

  public ToggleSwitch(String text) {
    super(text);
    getStyleClass().remove("toggle-button");
    getStyleClass().add("switch-control");
    var track = new StackPane();
    track.getStyleClass().add("switch-track");
    track.setAlignment(Pos.CENTER_LEFT);
    thumb.getStyleClass().add("switch-thumb");
    track.getChildren().add(thumb);
    setGraphic(track);
    slide.setNode(thumb);
    selectedProperty()
        .addListener(
            (o, a, selected) -> {
              slide.stop();
              var motion = DeskThemeManager.motion();
              slide.setDuration(motion.fast());
              slide.setInterpolator(motion.expressiveEasing());
              slide.setToX(selected ? 16 : 0);
              slide.playFromStart();
            });
  }

  public ToggleSwitch(String text, boolean initiallySelected) {
    this(text);
    setSelected(initiallySelected);
    if (initiallySelected) thumb.setTranslateX(16);
  }
}
