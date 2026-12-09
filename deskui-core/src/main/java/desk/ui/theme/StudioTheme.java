package desk.ui.theme;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.util.List;
import java.util.Objects;
import java.util.SplittableRandom;

/**
 * Default DeskUI theme ("Studio") featuring layered double-frame surfaces, crisp hairlines,
 * restrained motion and subtle architectural grid lines in both Light and Dark modes.
 */
public final class StudioTheme implements DeskTheme {
  public static final StudioTheme INSTANCE = new StudioTheme();

  public static final String BASE_CSS = "/desk/ui/css/desk-base.css";
  public static final String LIGHT_CSS = "/desk/ui/css/desk-light.css";
  public static final String DARK_CSS = "/desk/ui/css/desk-dark.css";

  private static final double GRID_CELL = 24;
  private static final long GRID_SEED = 0x6A43C021L;

  private StudioTheme() {}

  @Override
  public String id() {
    return "studio";
  }

  @Override
  public String displayName() {
    return "Desk Studio";
  }

  @Override
  public List<String> stylesheets(ColorMode mode) {
    String paletteCss = mode == ColorMode.DARK ? DARK_CSS : LIGHT_CSS;
    return List.of(resourceUrl(paletteCss), resourceUrl(BASE_CSS));
  }

  @Override
  public ThemePalette palette(ColorMode mode) {
    return mode == ColorMode.DARK ? ThemePalette.studioDark() : ThemePalette.studioLight();
  }

  @Override
  public BackdropRenderer backdropRenderer() {
    return StudioTheme::drawArchitecturalGrid;
  }

  public static String resourceUrl(String classpathLocation) {
    return Objects.requireNonNull(
            StudioTheme.class.getResource(classpathLocation),
            "Missing stylesheet resource: " + classpathLocation)
        .toExternalForm();
  }

  private static void drawArchitecturalGrid(
      GraphicsContext g, double width, double height, ThemePalette palette, ColorMode mode) {
    if (width <= 0 || height <= 0) return;
    g.setLineWidth(1);
    double right = Math.floor(width) - 16.5;
    double bottom = Math.floor(height) - .5;
    double spanX = Math.clamp(width * .53, 660, 1240);
    double spanY = Math.clamp(height * .34, 300, 450);
    Color baseLine = mode.isDark() ? Color.web("#2b3444") : Color.web("#dbe0e6");
    drawGridDirection(g, true, right, bottom, spanY, spanX, GRID_SEED, baseLine);
    drawGridDirection(g, false, right, bottom, spanX, spanY, ~GRID_SEED, baseLine);
  }

  private static void drawGridDirection(
      GraphicsContext g,
      boolean horizontal,
      double right,
      double bottom,
      double spread,
      double reach,
      long seed,
      Color baseColor) {
    for (int index = 0; ; index++) {
      double offset = 12 + index * GRID_CELL;
      double distance = offset / spread;
      if (distance > 1.4 || offset > (horizontal ? bottom : right)) break;
      var random = new SplittableRandom(seed + index * 0x9E3779B97F4A7C15L);
      double density = .91 * Math.clamp((1.4 - distance) / .64, 0, 1);
      if (random.nextDouble() > density) continue;
      double profile = Math.sqrt(Math.max(.025, 1 - distance * distance));
      double length = reach * profile * random.nextDouble(.68, 1.12);
      if (random.nextDouble() < .18) length += reach * random.nextDouble(.12, .38);
      if (length < GRID_CELL) continue;
      double x = horizontal ? right : right - offset;
      double y = horizontal ? bottom - offset : bottom;
      drawGridLine(g, horizontal, x, y, length, random, baseColor);
    }
    g.setGlobalAlpha(1);
  }

  private static void drawGridLine(
      GraphicsContext g,
      boolean horizontal,
      double x,
      double y,
      double length,
      SplittableRandom random,
      Color baseColor) {
    double outerX = horizontal ? x - length : x;
    double outerY = horizontal ? y : y - length;
    var color =
        Color.color(
            baseColor.getRed(),
            baseColor.getGreen(),
            baseColor.getBlue(),
            random.nextDouble(.42, .76));
    double fade = Math.min(.60, random.nextDouble(70, 180) / length);
    g.setStroke(
        new LinearGradient(
            outerX,
            outerY,
            x,
            y,
            false,
            CycleMethod.NO_CYCLE,
            new Stop(0, Color.TRANSPARENT),
            new Stop(fade, color),
            new Stop(1, color)));
    int cells = (int) (length / GRID_CELL);
    if (cells >= 6 && random.nextDouble() < .55) {
      double gapStart = random.nextInt(2, cells - 2) * GRID_CELL;
      double gapEnd = Math.min(length, gapStart + random.nextInt(1, 4) * GRID_CELL);
      strokeGridSegment(g, horizontal, x, y, 0, gapStart);
      strokeGridSegment(g, horizontal, x, y, gapEnd, length);
    } else {
      strokeGridSegment(g, horizontal, x, y, 0, length);
    }
  }

  private static void strokeGridSegment(
      GraphicsContext g, boolean horizontal, double x, double y, double from, double to) {
    if (to <= from) return;
    if (horizontal) g.strokeLine(x - from, y, x - to, y);
    else g.strokeLine(x, y - from, x, y - to);
  }
}
