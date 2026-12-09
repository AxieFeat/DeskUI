package desk.ui.util;

import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.MotionProfile;
import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;

/** Theme-aware micro-animations (fade, pop, shake, tactile press) respecting {@link MotionProfile}. */
public final class FxAnimations {
  private FxAnimations() {}

  public static void fadeIn(Node node) {
    MotionProfile m = DeskThemeManager.motion();
    var fade = new FadeTransition(m.fast(), node);
    fade.setFromValue(0);
    fade.setToValue(1);
    fade.setInterpolator(m.standardEasing());
    fade.play();
  }

  /** Playful scale + fade entrance; uses expressive spring overshoot when the active theme enables it. */
  public static void popIn(Node node) {
    MotionProfile m = DeskThemeManager.motion();
    node.setOpacity(0);
    double startScale = m.tactileBounce() ? 0.92 : 0.97;
    node.setScaleX(startScale);
    node.setScaleY(startScale);
    var fade = new FadeTransition(m.fast(), node);
    fade.setFromValue(0);
    fade.setToValue(1);
    var scale = new ScaleTransition(m.medium(), node);
    scale.setFromX(startScale);
    scale.setFromY(startScale);
    scale.setToX(1.0);
    scale.setToY(1.0);
    scale.setInterpolator(m.expressiveEasing());
    new ParallelTransition(fade, scale).play();
  }

  /** Horizontal attention shake for invalid inputs or incorrect quiz answers. */
  public static void shake(Node node) {
    node.setTranslateX(0);
    var timeline =
        new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(node.translateXProperty(), 0)),
            new KeyFrame(Duration.millis(55), new KeyValue(node.translateXProperty(), -7)),
            new KeyFrame(Duration.millis(115), new KeyValue(node.translateXProperty(), 7)),
            new KeyFrame(Duration.millis(175), new KeyValue(node.translateXProperty(), -5)),
            new KeyFrame(Duration.millis(235), new KeyValue(node.translateXProperty(), 4)),
            new KeyFrame(Duration.millis(290), new KeyValue(node.translateXProperty(), 0)));
    timeline.play();
  }

  /** Celebratory pulse animation for badges, streaks or correct answer feedback. */
  public static void pulse(Node node) {
    MotionProfile m = DeskThemeManager.motion();
    double peak = m.tactileBounce() ? 1.09 : 1.03;
    var up = new ScaleTransition(Duration.millis(120), node);
    up.setToX(peak);
    up.setToY(peak);
    up.setInterpolator(Interpolator.EASE_OUT);
    var down = new ScaleTransition(Duration.millis(180), node);
    down.setToX(1.0);
    down.setToY(1.0);
    down.setInterpolator(m.expressiveEasing());
    new SequentialTransition(up, down).play();
  }
}
