package desk.ui.chart;

import desk.ui.theme.DeskThemeManager;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * Compact inline sparkline plot suitable for KPI stat cards and {@code DataTable} cells.
 */
public final class Sparkline extends Region {
  private final Canvas canvas = new Canvas();
  private final List<Double> values;
  private final Color explicitColor;

  public Sparkline(List<Double> values, double width, double height) {
    this(values, width, height, null);
  }

  public Sparkline(List<Double> values, double width, double height, Color explicitColor) {
    this.values = values == null ? List.of() : List.copyOf(values);
    this.explicitColor = explicitColor;
    setMinSize(width, height);
    setPrefSize(width, height);
    setMaxSize(width, height);
    getChildren().add(canvas);
    DeskThemeManager.revisionProperty().addListener((o, a, b) -> draw());
  }

  @Override
  protected void layoutChildren() {
    canvas.setWidth(getWidth());
    canvas.setHeight(getHeight());
    draw();
  }

  private void draw() {
    double w = getWidth(), h = getHeight();
    var g = canvas.getGraphicsContext2D();
    g.clearRect(0, 0, w, h);
    if (w <= 4 || h <= 4 || values.size() < 2) return;

    double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
    double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(1);
    double span = Math.max(0.0001, max - min);
    double pad = 2.5;

    Color stroke = explicitColor != null ? explicitColor : DeskThemeManager.palette().accent();
    g.setStroke(stroke);
    g.setLineWidth(1.75);
    g.setFill(Color.color(stroke.getRed(), stroke.getGreen(), stroke.getBlue(), 0.14));

    g.beginPath();
    for (int i = 0; i < values.size(); i++) {
      double x = pad + (w - pad * 2) * i / (values.size() - 1);
      double y = h - pad - (h - pad * 2) * (values.get(i) - min) / span;
      if (i == 0) g.moveTo(x, y);
      else g.lineTo(x, y);
    }
    g.stroke();
    g.lineTo(w - pad, h - pad);
    g.lineTo(pad, h - pad);
    g.closePath();
    g.fill();
  }
}
