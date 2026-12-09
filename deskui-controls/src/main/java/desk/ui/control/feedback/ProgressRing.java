package desk.ui.control.feedback;

import desk.ui.core.Ui;
import desk.ui.theme.DeskThemeManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Theme-aware animated circular progress ring gauge with customizable radius, stroke thickness,
 * color, and centered label.
 */
public final class ProgressRing extends StackPane {
  private final Circle trackRing;
  private final Arc progressArc;
  private final Label centerLabel;
  private Color explicitColor;
  private double progressValue;

  public ProgressRing(double size, double strokeWidth, double progress) {
    this(size, strokeWidth, progress, null);
  }

  public ProgressRing(double size, double strokeWidth, double progress, Color customColor) {
    this.explicitColor = customColor;
    double center = size / 2.0;
    double radius = (size - strokeWidth) / 2.0;

    trackRing = new Circle(center, center, radius);
    trackRing.setFill(Color.TRANSPARENT);
    trackRing.setStrokeWidth(strokeWidth);
    trackRing.setManaged(false);

    progressArc = new Arc(center, center, radius, radius, 90, 0);
    progressArc.setType(ArcType.OPEN);
    progressArc.setFill(Color.TRANSPARENT);
    progressArc.setStrokeWidth(strokeWidth);
    progressArc.setStrokeLineCap(StrokeLineCap.ROUND);
    progressArc.setManaged(false);

    var canvasPane = new Pane(trackRing, progressArc);
    canvasPane.setMinSize(size, size);
    canvasPane.setPrefSize(size, size);
    canvasPane.setMaxSize(size, size);

    centerLabel = Ui.label("", "strong");
    if (size >= 110) {
      centerLabel.getStyleClass().add("ring-value");
    }

    getChildren().addAll(canvasPane, centerLabel);
    setMinSize(size, size);
    setPrefSize(size, size);
    setMaxSize(size, size);

    DeskThemeManager.revisionProperty().addListener((o, a, b) -> syncColors());
    syncColors();
    setProgress(progress, true);
  }

  private void syncColors() {
    var palette = DeskThemeManager.palette();
    trackRing.setStroke(palette.gridLine());
    progressArc.setStroke(explicitColor != null ? explicitColor : palette.accent());
  }

  public void setAccentColor(Color color) {
    this.explicitColor = color;
    syncColors();
  }

  public void setCenterText(String text) {
    centerLabel.setText(text);
  }

  public double getProgress() {
    return progressValue;
  }

  public void setProgress(double value, boolean animate) {
    this.progressValue = Math.clamp(value, 0.0, 1.0);
    centerLabel.setText(Math.round(this.progressValue * 100) + "%");
    progressArc.setVisible(this.progressValue > 0.001);
    double targetAngle = -360.0 * this.progressValue;
    if (animate) {
      var motion = DeskThemeManager.motion();
      new Timeline(
              new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), progressArc.getLength())),
              new KeyFrame(
                  motion.slow(),
                  new KeyValue(progressArc.lengthProperty(), targetAngle, motion.expressiveEasing())))
          .play();
    } else {
      progressArc.setLength(targetAngle);
    }
  }
}
