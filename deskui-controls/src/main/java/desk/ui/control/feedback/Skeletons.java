package desk.ui.control.feedback;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.theme.DeskThemeManager;
import desk.ui.util.RoundedCorners;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import javafx.scene.paint.*;

import java.util.Arrays;

/**
 * Lightweight, scene-scoped shimmer skeletons that auto-stop when detached from the scene and
 * dynamically read shimmer colors from {@link DeskThemeManager#palette()}.
 */
public final class Skeletons {
  public static final String ROW_HEIGHT_PROP = "deskui-row-height";

  private Skeletons() {}

  public static Region bars() {
    return new Skeleton(28, Kind.BARS, 1, 1, true);
  }

  public static Region wave(boolean animated) {
    return new Skeleton(148, Kind.WAVE, 1, 1, animated);
  }

  public static StackPane emptyChart() {
    return emptyChart(DeskI18n.get("common.empty"));
  }

  public static StackPane emptyChart(String badgeText) {
    var badge = Ui.label(badgeText, "chart-empty");
    badge.setMouseTransparent(true);
    return new StackPane(wave(false), badge);
  }

  public static Region tableRows(int columns, int rows, double rowHeight) {
    return new Skeleton(rows * rowHeight, Kind.TABLE, columns, rows, true);
  }

  public static VBox table(String... columns) {
    var heading = new HBox(0);
    heading.getStyleClass().add("skeleton-table-heading");
    for (var column : columns) {
      var label = Ui.label(column, "muted");
      label.setMaxWidth(Double.MAX_VALUE);
      label.setPrefWidth(0);
      HBox.setHgrow(label, Priority.ALWAYS);
      heading.getChildren().add(label);
    }
    var table = new VBox(heading, tableRows(columns.length, 5, 40));
    table.getStyleClass().add("skeleton-table");
    RoundedCorners.clipToThemeSurface(table);
    return table;
  }

  public static void showTableLoading(TableView<?> table, int rows) {
    double rh =
        table.getFixedCellSize() > 0
            ? table.getFixedCellSize()
            : (double) table.getProperties().getOrDefault(ROW_HEIGHT_PROP, 40.0);
    table.getItems().clear();
    var placeholder =
        new Skeleton(rows * rh, Kind.TABLE, Math.max(1, table.getColumns().size()), rows, true);
    placeholder.table = table;
    table.setPlaceholder(placeholder);
    double height = 52 + rows * rh;
    table.setMinHeight(height);
    if (!table.prefHeightProperty().isBound()) table.setPrefHeight(height);
    table.setMaxHeight(height);
  }

  private enum Kind {
    BARS,
    WAVE,
    TABLE
  }

  private static final class Skeleton extends Region {
    private static final double[] WAVE = {
      .52, .57, .53, .65, .68, .62, .75, .66, .29, .43, .69, .66, .57, .60, .48, .54, .42, .49, .79,
      .69, .48
    };
    private final Canvas canvas = new Canvas();
    private final Kind kind;
    private final int columns;
    private final int rows;
    private final boolean animated;
    private TableView<?> table;
    private double phase;
    private long start;
    private long lastFrame;
    private final AnimationTimer timer =
        new AnimationTimer() {
          @Override
          public void handle(long now) {
            if (start == 0) start = now;
            if (now - lastFrame < 30_000_000) return;
            lastFrame = now;
            phase = ((now - start) / 1_000_000.0 % 1550) / 1550;
            draw();
          }
        };

    Skeleton(double height, Kind kind, int columns, int rows, boolean animated) {
      this.kind = kind;
      this.columns = columns;
      this.rows = rows;
      this.animated = animated;
      getStyleClass().add(animated ? "loading-skeleton" : "empty-chart-wave");
      setPrefHeight(height);
      setMinHeight(height);
      setMaxHeight(height);
      setMaxWidth(Double.MAX_VALUE);
      setMouseTransparent(true);
      canvas.setManaged(false);
      getChildren().add(canvas);
      DeskThemeManager.revisionProperty().addListener((o, a, b) -> draw());
      if (animated) {
        sceneProperty()
            .addListener(
                (o, a, b) -> {
                  if (b == null) timer.stop();
                  else {
                    start = 0;
                    lastFrame = 0;
                    timer.start();
                  }
                });
      }
    }

    @Override
    protected void layoutChildren() {
      canvas.setWidth(getWidth());
      canvas.setHeight(getHeight());
      draw();
    }

    private Paint shimmer(double width) {
      var palette = DeskThemeManager.palette();
      double x = -width * .5 + phase * width * 2;
      return new LinearGradient(
          x - width * .23,
          0,
          x + width * .23,
          0,
          false,
          CycleMethod.NO_CYCLE,
          new Stop(0, palette.shimmerBase()),
          new Stop(.5, palette.shimmerHighlight()),
          new Stop(1, palette.shimmerBase()));
    }

    private void draw() {
      double w = canvas.getWidth(), h = canvas.getHeight();
      if (w <= 0 || h <= 0) return;
      var palette = DeskThemeManager.palette();
      var g = canvas.getGraphicsContext2D();
      g.clearRect(0, 0, w, h);
      switch (kind) {
        case BARS -> {
          g.setFill(shimmer(w));
          double first = Math.min(96, w * .47);
          g.fillRoundRect(0, 8, first, 9, 4, 4);
          g.fillRoundRect(first + 8, 8, Math.min(64, w * .30), 9, 4, 4);
        }
        case TABLE -> {
          g.setFill(shimmer(w));
          var widths =
              table == null
                  ? new double[0]
                  : table.getVisibleLeafColumns().stream()
                      .mapToDouble(TableColumn::getWidth)
                      .toArray();
          double totalWidth = Arrays.stream(widths).sum();
          int count = totalWidth > 0 ? widths.length : columns;
          for (int row = 0; row < rows; row++) {
            double y = h * row / rows;
            double x = 0;
            for (int col = 0; col < count; col++) {
              double step = totalWidth > 0 ? w * widths[col] / totalWidth : w / count;
              double length = Math.max(0, (step - 26) * (.54 + ((row * 3 + col * 7) % 5) * .09));
              g.fillRoundRect(x + 16, y + (h / rows - 9) / 2, length, 9, 5, 5);
              x += step;
            }
            if (row + 1 < rows) {
              g.setStroke(palette.gridLine());
              g.strokeLine(0, y + h / rows - .5, w, y + h / rows - .5);
            }
          }
        }
        case WAVE -> drawWave(g, w, h, palette.shimmerBase(), palette.surfaceBg());
      }
    }

    private void drawWave(GraphicsContext g, double w, double h, Color base, Color surface) {
      g.beginPath();
      g.moveTo(0, WAVE[0] * h);
      for (int i = 1; i < WAVE.length; i++) {
        double x0 = (i - 1) * w / (WAVE.length - 1), x1 = i * w / (WAVE.length - 1);
        double y0 = WAVE[i - 1] * h, y1 = WAVE[i] * h;
        double center = (x0 + x1) / 2;
        g.bezierCurveTo(center, y0, center, y1, x1, y1);
      }
      g.setStroke(animated ? shimmer(w) : base);
      g.setLineWidth(1);
      g.stroke();
      g.lineTo(w, h);
      g.lineTo(0, h);
      g.closePath();
      g.setFill(
          new LinearGradient(
              0,
              h * .22,
              0,
              h,
              false,
              CycleMethod.NO_CYCLE,
              new Stop(0, Color.color(base.getRed(), base.getGreen(), base.getBlue(), 0.72)),
              new Stop(1, Color.color(surface.getRed(), surface.getGreen(), surface.getBlue(), 0.0))));
      g.fill();
    }
  }
}
