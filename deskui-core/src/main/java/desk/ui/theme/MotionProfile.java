package desk.ui.theme;

import javafx.animation.Interpolator;
import javafx.util.Duration;

/**
 * Theme-driven motion tokens controlling transition durations, easing curves and tactile bounce.
 */
public record MotionProfile(
    Duration fast,
    Duration medium,
    Duration slow,
    Interpolator standardEasing,
    Interpolator expressiveEasing,
    boolean tactileBounce) {

  /** Smooth overshoot curve (back-out) without violating JavaFX SPLINE [0..1] control bounds. */
  public static final Interpolator SPRING_OVERSHOOT =
      new Interpolator() {
        @Override
        protected double curve(double t) {
          double c1 = 1.70158;
          double c3 = c1 + 1.0;
          double p = t - 1.0;
          return 1.0 + c3 * p * p * p + c1 * p * p;
        }
      };

  public static final Interpolator CRISP_SPLINE = Interpolator.SPLINE(0.22, 0.61, 0.36, 1.0);

  public static MotionProfile crisp() {
    return new MotionProfile(
        Duration.millis(140),
        Duration.millis(220),
        Duration.millis(380),
        Interpolator.EASE_BOTH,
        CRISP_SPLINE,
        false);
  }

  public static MotionProfile playful() {
    return new MotionProfile(
        Duration.millis(170),
        Duration.millis(280),
        Duration.millis(460),
        CRISP_SPLINE,
        SPRING_OVERSHOOT,
        true);
  }
}
