package desk.ui;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** Compact rounded switch matching the Desk UI track and thumb styles. */
public final class ToggleSwitch extends ToggleButton {
  private final Region thumb = new Region();
  private final TranslateTransition slide = new TranslateTransition(Duration.millis(140), thumb);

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
    slide.setInterpolator(Interpolator.EASE_BOTH);
    selectedProperty()
        .addListener(
            (o, a, selected) -> {
              slide.stop();
              slide.setToX(selected ? 15 : 0);
              slide.playFromStart();
            });
  }
}
