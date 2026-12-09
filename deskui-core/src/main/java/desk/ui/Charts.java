package desk.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Reusable analytics tiles: interactive area/line trend charts with brush zoom,
 * animated ring gauges, hero metric counters, segmented distribution bars and horizontal bars.
 */
public final class Charts {
  public static final Color BLUE = Color.web("#3383e9");
  public static final Color GREEN = Color.web("#15977c");
  public static final Color AMBER = Color.web("#dc752d");
  public static final Color RED = Color.web("#c94a45");
  private static final Color GRID = Color.web("#e7e7e7");
  private static final Color MUTED = Color.web("#8a8a8a");
  private static final DateTimeFormatter TICK_DATE = DateTimeFormatter.ofPattern("dd.MM");
  private static final Duration ANIMATION_DURATION = Duration.millis(480);

  private Charts() {}

  /** One timestamped data point supporting 1 or 2 series. */
  public record TimePoint(LocalDateTime time, long primary, long secondary, boolean hourly) {
    public TimePoint(LocalDateTime time, long value, boolean hourly) {
      this(time, value, 0, hourly);
    }
  }

  /** One segment in a proportional distribution bar. */
  public record Segment(String label, long value, String styleClass, String hexColor) {}

  /** One row in a horizontal bar chart (single or two-part stacked). */
  public record BarRow(String label, long primary, long secondary) {
    public BarRow(String label, long value) {
      this(label, value, 0);
    }
  }

  public static VBox loadingCard(String title, boolean compactRingHeight) {
    var plot = new StackPane(Skeletons.wave(true));
    var tile = Ui.card(Ui.label(title, "metric-label"), Skeletons.bars(), plot);
    tile.getStyleClass().addAll(compactRingHeight ? "stock-metric-card" : "metric-card", "loading-chart");
    VBox.setVgrow(plot, Priority.ALWAYS);
    return tile;
  }

  public static VBox emptyCard(String title, long value, boolean compactRingHeight) {
    var plot = Skeletons.emptyChart();
    var tile = Ui.card(Ui.label(title, "metric-label"), Ui.label(Long.toString(value), "metric-value"), plot);
    tile.getStyleClass().add(compactRingHeight ? "stock-metric-card" : "metric-card");
    VBox.setVgrow(plot, Priority.ALWAYS);
    return tile;
  }

  public static VBox statCard(String title, String value, String tooltipHint) {
    var tile = Ui.card(Ui.label(title, "metric-label"), Ui.label(value, "metric-value"));
    tile.getStyleClass().add("stat-card");
    if (tooltipHint != null && !tooltipHint.isBlank()) CursorHint.install(tile, tooltipHint);
    return tile;
  }

  public static VBox heroMetricCard(String title, long count, String iconPath, String subtitle) {
    var mark = new StackPane(Icons.of(iconPath));
    mark.getStyleClass().add("hero-metric-icon");
    mark.setMaxSize(42, 42);
    mark.setPrefSize(42, 42);
    var number = Ui.label("0", "hero-metric-value");
    var animatedCount = new SimpleLongProperty(0);
    animatedCount.addListener((o, a, b) -> number.setText(Long.toString(b.longValue())));
    new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(animatedCount, 0L)),
            new KeyFrame(ANIMATION_DURATION, new KeyValue(animatedCount, count, Interpolator.EASE_OUT)))
        .play();
    var plot = new VBox(10, mark, number);
    plot.setAlignment(Pos.CENTER);
    plot.setMinHeight(144);
    plot.setPrefHeight(144);
    plot.setMaxHeight(144);
    var caption = Ui.label(subtitle, "muted");
    caption.setMaxWidth(Double.MAX_VALUE);
    caption.setAlignment(Pos.CENTER);
    var tile = Ui.card(Ui.label(title, "metric-label"), plot, caption);
    tile.getStyleClass().add("stock-metric-card");
    return tile;
  }

  public static VBox ringCard(String title, long count, long total, Color accentColor) {
    if (total <= 0) return emptyCard(title, 0, true);
    var ring = new Circle(64, 64, 54);
    ring.setFill(Color.TRANSPARENT);
    ring.setStroke(Color.web("#e9edf2"));
    ring.setStrokeWidth(10);
    var progress = new Arc(64, 64, 54, 54, 90, 0);
    progress.setType(ArcType.OPEN);
    progress.setFill(Color.TRANSPARENT);
    progress.setStrokeWidth(10);
    progress.setStrokeLineCap(StrokeLineCap.ROUND);
    progress.setStroke(accentColor);
    progress.setVisible(count > 0);
    var number = Ui.label(Long.toString(count), "ring-value");
    ring.setManaged(false);
    progress.setManaged(false);
    var fixedRing = new Pane(ring, progress);
    fixedRing.setMinSize(128, 128);
    fixedRing.setPrefSize(128, 128);
    fixedRing.setMaxSize(128, 128);
    var plot = new StackPane(fixedRing, number);
    plot.setMinHeight(144);
    plot.setPrefHeight(144);
    plot.setMaxHeight(144);
    new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progress.lengthProperty(), 0)),
            new KeyFrame(
                ANIMATION_DURATION,
                new KeyValue(
                    progress.lengthProperty(),
                    -360 * Math.clamp((double) count / total, 0, 1),
                    Interpolator.EASE_OUT)))
        .play();
    var caption = Ui.label(count + " из " + total, "muted");
    caption.setMaxWidth(Double.MAX_VALUE);
    caption.setAlignment(Pos.CENTER);
    var tile = Ui.card(Ui.label(title, "metric-label"), plot, caption);
    tile.getStyleClass().add("stock-metric-card");
    return tile;
  }

  /** Single-series trend card with interactive hover tooltip and drag-to-zoom range callback. */
  public static VBox singleTrendCard(
      String title,
      String seriesLabel,
      Color color,
      List<TimePoint> points,
      Consumer<DateRangePicker.Range> onZoom) {
    long total = points.stream().mapToLong(TimePoint::primary).sum();
    if (total == 0) return emptyCard(title, 0, false);
    var chart = new TrendPlot(points, seriesLabel, "", color, GREEN, true, onZoom);
    var plot = new StackPane(chart);
    var tile = Ui.card(Ui.label(title, "metric-label"), Ui.label(Long.toString(total), "metric-value"), plot);
    tile.getStyleClass().add("metric-card");
    VBox.setVgrow(plot, Priority.ALWAYS);
    return tile;
  }

  /** Two-series trend card with interactive toggleable legend pills and drag-to-zoom. */
  public static VBox dualTrendCard(
      String title,
      String primaryLabel,
      String primaryLegendClass,
      Color primaryColor,
      String secondaryLabel,
      String secondaryLegendClass,
      Color secondaryColor,
      List<TimePoint> points,
      Consumer<DateRangePicker.Range> onZoom) {
    long firstSum = points.stream().mapToLong(TimePoint::primary).sum();
    long secondSum = points.stream().mapToLong(TimePoint::secondary).sum();
    if (firstSum + secondSum == 0) return emptyCard(title, 0, false);
    var chart =
        new TrendPlot(points, primaryLabel, secondaryLabel, primaryColor, secondaryColor, false, onZoom);
    var firstToggle = legendToggle(primaryLabel + " " + firstSum, primaryLegendClass);
    var secondToggle = legendToggle(secondaryLabel + " " + secondSum, secondaryLegendClass);
    firstToggle.selectedProperty().addListener((o, a, b) -> chart.showSeries(b, secondToggle.isSelected()));
    secondToggle.selectedProperty().addListener((o, a, b) -> chart.showSeries(firstToggle.isSelected(), b));
    var legends = new HBox(10, firstToggle, secondToggle);
    legends.getStyleClass().add("metric-legend");
    var plot = new StackPane(chart);
    var tile =
        Ui.card(
            Ui.label(title, "metric-label"),
            Ui.label(Long.toString(firstSum + secondSum), "metric-value"),
            legends,
            plot);
    tile.getStyleClass().add("metric-card");
    VBox.setVgrow(plot, Priority.ALWAYS);
    return tile;
  }

  public static VBox segmentedBarCard(String title, List<Segment> segments) {
    long total = segments.stream().mapToLong(Segment::value).sum();
    var track = new HBox();
    track.getStyleClass().add("stock-track");
    RoundedCorners.clip(track, 6);
    var legends = new FlowPane(22, 6);
    for (var seg : segments) {
      if (total > 0) addSegment(track, seg.value(), total, seg.styleClass(), seg.label(), true);
      legends.getChildren().add(legendDot(seg.label(), seg.value(), seg.hexColor()));
    }
    var heading =
        new HBox(
            10,
            Ui.label(title, "section-title"),
            Ui.spacer(),
            Ui.label("Всего: " + total, "muted"));
    heading.setAlignment(Pos.CENTER_LEFT);
    var tile = Ui.card(heading, track, legends);
    tile.getStyleClass().add("stock-summary-card");
    return tile;
  }

  public static VBox horizontalBarsCard(
      String title,
      String primaryLabel,
      String secondaryLabel,
      List<BarRow> bars,
      boolean twoSeries) {
    long max = bars.stream().mapToLong(b -> b.primary() + b.secondary()).max().orElse(0);
    if (max == 0) return emptyCard(title, 0, false);
    var tile = Ui.card(Ui.label(title, "metric-label"));
    tile.getStyleClass().add("metric-card");
    if (twoSeries) {
      tile.getChildren()
          .add(
              new HBox(
                  18,
                  legendDot(primaryLabel, bars.stream().mapToLong(BarRow::primary).sum(), "#3383e9"),
                  legendDot(secondaryLabel, bars.stream().mapToLong(BarRow::secondary).sum(), "#15977c")));
    } else if (primaryLabel != null && !primaryLabel.isBlank()) {
      tile.getChildren().add(Ui.label(primaryLabel, "muted"));
    }
    var rows = new VBox(9);
    for (var item : bars) {
      var label = Ui.label(item.label(), "muted");
      double labelWidth = twoSeries ? 32 : 126;
      label.setMinWidth(labelWidth);
      label.setPrefWidth(labelWidth);
      label.setMaxWidth(labelWidth);
      Tooltip.install(label, new Tooltip(item.label()));
      var track = new HBox();
      track.getStyleClass().add("analytics-bar-track");
      RoundedCorners.clip(track, 4);
      addSegment(track, item.primary(), max, "segment-blue", primaryLabel, false);
      if (twoSeries) addSegment(track, item.secondary(), max, "segment-green", secondaryLabel, false);
      HBox.setHgrow(track, Priority.ALWAYS);
      var total = Ui.label(Long.toString(item.primary() + item.secondary()), "strong");
      total.setMinWidth(42);
      total.setAlignment(Pos.CENTER_RIGHT);
      var row = new HBox(10, label, track, total);
      row.setAlignment(Pos.CENTER_LEFT);
      rows.getChildren().add(row);
    }
    tile.getChildren().add(rows);
    return tile;
  }

  private static HBox legendDot(String title, long count, String hexColor) {
    var dot = new Circle(4.5, Color.web(hexColor));
    var legend =
        new HBox(7, dot, Ui.label(title, "muted"), Ui.label(Long.toString(count), "strong"));
    legend.setAlignment(Pos.CENTER_LEFT);
    return legend;
  }

  private static ToggleButton legendToggle(String text, String styleClass) {
    var toggle = new ToggleButton(text);
    toggle.setSelected(true);
    toggle.getStyleClass().addAll("legend-toggle", styleClass);
    return toggle;
  }

  private static void addSegment(
      HBox track, long value, long total, String styleClass, String label, boolean showTotal) {
    if (value <= 0) return;
    var segment = new Region();
    segment.getStyleClass().add(styleClass);
    segment.prefWidthProperty().bind(track.widthProperty().multiply((double) value / total));
    segment.setMaxWidth(Double.MAX_VALUE);
    Tooltip.install(segment, new Tooltip(label + ": " + value + (showTotal ? " из " + total : "")));
    track.getChildren().add(segment);
  }

  /** Interactive canvas area/line plot with hover crosshair, CursorHint card and range selection. */
  public static final class TrendPlot extends Region {
    private static final double LEFT = 3;
    private static final double RIGHT = 34;
    private static final double TOP = 12;
    private static final double BOTTOM = 22;
    private final Canvas canvas = new Canvas();
    private final VBox tooltip = new VBox(5);
    private final CursorHint hint = new CursorHint(tooltip);
    private final Label tooltipDate = Ui.label("", "chart-tooltip-date");
    private final Label firstValue = Ui.label("", "chart-tooltip-value");
    private final Label secondValue = Ui.label("", "chart-tooltip-value");
    private final List<TimePoint> points;
    private final String firstTitle;
    private final String secondTitle;
    private final Color firstColor;
    private final Color secondColor;
    private final Consumer<DateRangePicker.Range> onZoom;
    private final SimpleDoubleProperty progress = new SimpleDoubleProperty(0);
    private boolean showFirst = true;
    private boolean showSecond;
    private int hovered = -1;
    private int selectionStart = -1;
    private int selectionEnd = -1;

    public TrendPlot(
        List<TimePoint> points,
        String firstTitle,
        String secondTitle,
        Color firstColor,
        Color secondColor,
        boolean singleSeries,
        Consumer<DateRangePicker.Range> onZoom) {
      this.points = points;
      this.firstTitle = firstTitle;
      this.secondTitle = secondTitle;
      this.firstColor = firstColor;
      this.secondColor = secondColor;
      this.showSecond = !singleSeries;
      this.onZoom = onZoom;

      tooltip.getStyleClass().addAll("chart-tooltip-content", "chart-hover-card");
      tooltip.setPrefWidth(196);
      tooltip.setMinWidth(196);
      tooltip.setMaxWidth(196);
      getChildren().add(canvas);
      sceneProperty()
          .addListener(
              (o, a, b) -> {
                if (b == null) hint.hide();
              });
      setMinHeight(144);
      setPrefHeight(148);

      canvas.setOnMouseMoved(
          event -> {
            if (points.isEmpty()
                || event.getX() < LEFT
                || event.getX() > getWidth() - RIGHT
                || event.getY() < TOP
                || event.getY() > getHeight() - BOTTOM) {
              clearHover();
              return;
            }
            int current = index(event.getX());
            if (hovered != current || !hint.showing()) {
              hovered = current;
              var point = points.get(hovered);
              tooltipDate.setText(formatPointDate(point));
              firstValue.setText(Long.toString(point.primary()));
              secondValue.setText(Long.toString(point.secondary()));
              if (tooltip.getChildren().isEmpty()) {
                tooltip.getChildren().add(tooltipDate);
                if (showFirst) tooltip.getChildren().add(tooltipSeries(firstTitle, firstValue, firstColor));
                if (showSecond) tooltip.getChildren().add(tooltipSeries(secondTitle, secondValue, secondColor));
              }
              draw();
            }
            hint.show(canvas, event.getScreenX(), event.getScreenY());
          });
      canvas.setOnMouseExited(e -> clearHover());
      canvas.setOnMousePressed(
          e -> {
            if (onZoom == null || points.isEmpty() || e.getY() < TOP || e.getY() > getHeight() - BOTTOM) return;
            selectionStart = index(e.getX());
            selectionEnd = selectionStart;
            clearHover();
          });
      canvas.setOnMouseDragged(
          e -> {
            if (selectionStart < 0) return;
            selectionEnd = index(e.getX());
            draw();
          });
      canvas.setOnMouseReleased(
          e -> {
            if (selectionStart < 0) return;
            int first = Math.min(selectionStart, selectionEnd);
            int last = Math.max(selectionStart, selectionEnd);
            selectionStart = selectionEnd = -1;
            draw();
            if (last > first && onZoom != null) {
              var start = points.get(first);
              var end = points.get(last);
              onZoom.accept(
                  start.hourly()
                      ? new DateRangePicker.Range(start.time(), end.time().plusMinutes(59))
                      : new DateRangePicker.Range(
                          start.time().toLocalDate(), end.time().toLocalDate()));
            }
          });
      progress.addListener((o, a, b) -> draw());
      new Timeline(
              new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
              new KeyFrame(Duration.millis(380), new KeyValue(progress, 1, Interpolator.EASE_OUT)))
          .play();
    }

    public void showSeries(boolean first, boolean second) {
      this.showFirst = first;
      this.showSecond = second;
      tooltip.getChildren().clear();
      clearHover();
    }

    private int index(double x) {
      return Math.clamp(
          (int) Math.round((x - LEFT) * (points.size() - 1) / plotWidth()), 0, points.size() - 1);
    }

    private void clearHover() {
      hovered = -1;
      hint.hide();
      draw();
    }

    private static String formatPointDate(TimePoint point) {
      return point
          .time()
          .format(
              DateTimeFormatter.ofPattern(
                  point.hourly() ? "d MMMM, HH:mm:ss" : "d MMMM yyyy", Locale.forLanguageTag("ru")));
    }

    private static HBox tooltipSeries(String title, Label value, Color color) {
      var dot = new Circle(5.5, color);
      var row = new HBox(7, dot, Ui.label(title, "chart-tooltip-label"), Ui.spacer(), value);
      row.setAlignment(Pos.CENTER_LEFT);
      row.setMinWidth(134);
      return row;
    }

    @Override
    protected void layoutChildren() {
      canvas.setWidth(getWidth());
      canvas.setHeight(getHeight());
      draw();
    }

    private long peak() {
      return points.stream()
          .mapToLong(d -> Math.max(showFirst ? d.primary() : 0, showSecond ? d.secondary() : 0))
          .max()
          .orElse(0);
    }

    private void draw() {
      var g = canvas.getGraphicsContext2D();
      g.clearRect(0, 0, getWidth(), getHeight());
      if (getWidth() < 90 || getHeight() < 45 || points.isEmpty()) return;
      long peak = Math.max(1, peak());
      long step = Math.max(1, (long) Math.ceil((double) peak / 4));
      int ticks = Math.max(1, (int) Math.ceil((double) peak / step));
      double scale = step * ticks;
      g.setFont(Font.font("Segoe UI", 12));
      g.setLineWidth(1);
      g.setStroke(GRID);
      g.setFill(MUTED);
      g.setTextAlign(TextAlignment.LEFT);
      for (int i = 0; i <= ticks; i++) {
        double y = y(i * step, scale);
        g.strokeLine(LEFT, y, getWidth() - RIGHT, y);
        g.fillText(Long.toString(i * step), getWidth() - RIGHT + 7, y + 4, RIGHT - 9);
      }
      boolean longLabels =
          points.getFirst().hourly()
              && !points.getFirst().time().toLocalDate().equals(points.getLast().time().toLocalDate());
      int intervals =
          Math.min(points.size() - 1, (int) Math.max(1, plotWidth() / (longLabels ? 100 : 75)));
      g.setTextAlign(TextAlignment.CENTER);
      for (int i = 0; i <= intervals; i++) {
        int idx =
            intervals == 0 ? 0 : (int) Math.round((double) i * (points.size() - 1) / intervals);
        var point = points.get(idx);
        String text =
            point.hourly()
                ? point
                    .time()
                    .format(
                        DateTimeFormatter.ofPattern(
                            points.getFirst()
                                    .time()
                                    .toLocalDate()
                                    .equals(points.getLast().time().toLocalDate())
                                ? "HH:mm"
                                : "dd.MM HH:mm"))
                : point.time().format(TICK_DATE);
        g.fillText(
            text,
            Math.clamp(x(idx), longLabels ? 38 : 18, getWidth() - (longLabels ? 38 : RIGHT + 12)),
            getHeight() - 5);
      }
      if (showFirst) drawLine(false, firstColor, scale);
      if (showSecond) drawLine(true, secondColor, scale);
      if (selectionStart >= 0 && selectionEnd >= 0) {
        double left = x(Math.min(selectionStart, selectionEnd));
        double right = x(Math.max(selectionStart, selectionEnd));
        g.setFill(Color.web("#0069e9", .12));
        g.fillRect(left, TOP, Math.max(1, right - left), getHeight() - BOTTOM - TOP);
        g.setStroke(Color.web("#0069e9", .55));
        g.strokeLine(left, TOP, left, getHeight() - BOTTOM);
        g.strokeLine(right, TOP, right, getHeight() - BOTTOM);
      }
      if (hovered >= 0) {
        double hx = x(hovered);
        g.setStroke(Color.web("#a8a8a8"));
        g.setLineWidth(1);
        g.setLineDashes(3, 3);
        g.strokeLine(hx, TOP, hx, getHeight() - BOTTOM);
        g.setLineDashes();
        if (showFirst) drawDot(hx, y(points.get(hovered).primary(), scale), firstColor);
        if (showSecond) drawDot(hx, y(points.get(hovered).secondary(), scale), secondColor);
      }
    }

    private void drawLine(boolean secondary, Color color, double scale) {
      var g = canvas.getGraphicsContext2D();
      g.setStroke(color);
      g.setLineWidth(1.5);
      g.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), .08));
      g.beginPath();
      for (int i = 0; i < points.size(); i++) {
        double px = x(i);
        double py =
            y((secondary ? points.get(i).secondary() : points.get(i).primary()) * progress.get(), scale);
        if (i == 0) g.moveTo(px, py);
        else g.lineTo(px, py);
      }
      g.stroke();
      if (points.size() == 1) {
        drawDot(
            x(0),
            y((secondary ? points.getFirst().secondary() : points.getFirst().primary()) * progress.get(), scale),
            color);
      }
      g.lineTo(x(points.size() - 1), getHeight() - BOTTOM);
      g.lineTo(x(0), getHeight() - BOTTOM);
      g.closePath();
      g.fill();
    }

    private void drawDot(double x, double y, Color color) {
      var g = canvas.getGraphicsContext2D();
      g.setFill(Color.WHITE);
      g.fillOval(x - 4, y - 4, 8, 8);
      g.setStroke(color);
      g.setLineWidth(2);
      g.strokeOval(x - 4, y - 4, 8, 8);
    }

    private double plotWidth() {
      return Math.max(1, getWidth() - LEFT - RIGHT);
    }

    private double x(int index) {
      return LEFT + plotWidth() * (points.size() == 1 ? .5 : (double) index / (points.size() - 1));
    }

    private double y(double value, double maximum) {
      return getHeight() - BOTTOM - (getHeight() - BOTTOM - TOP) * value / maximum;
    }
  }
}
