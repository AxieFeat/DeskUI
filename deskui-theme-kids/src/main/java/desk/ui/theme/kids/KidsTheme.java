package desk.ui.theme.kids;

import desk.ui.theme.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.SplittableRandom;

/**
 * Playful, game-inspired DeskUI theme pack ("Kids Arcade") crafted for ~10-year-old learners.
 *
 * <p>Demonstrates radical UI transformation without modifying component or screen code:
 * <ul>
 *   <li>Bundled rounded {@code Nunito} typography (Regular, Bold, ExtraBold, Black)</li>
 *   <li>3D tactile arcade buttons and selectable choice tiles with physical press feedback</li>
 *   <li>Both Light ("Sunny Classroom") and Dark ("Space Explorer") modes out of the box</li>
 *   <li>Open chrome (no corporate hairlines) + playful math & star constellation canvas backdrop</li>
 *   <li>Expressive spring-overshoot motion profile</li>
 * </ul>
 */
public final class KidsTheme implements DeskTheme {
  public static final KidsTheme INSTANCE = new KidsTheme();

  private static final String LIGHT_CSS = "/desk/ui/theme/kids/kids-light.css";
  private static final String DARK_CSS = "/desk/ui/theme/kids/kids-dark.css";
  private static final String STRUCTURAL_CSS = "/desk/ui/theme/kids/kids-theme.css";

  private static final String[] FONT_FILES = {
    "/desk/ui/theme/kids/fonts/Nunito-Regular.ttf",
    "/desk/ui/theme/kids/fonts/Nunito-SemiBold.ttf",
    "/desk/ui/theme/kids/fonts/Nunito-Bold.ttf",
    "/desk/ui/theme/kids/fonts/Nunito-ExtraBold.ttf",
    "/desk/ui/theme/kids/fonts/Nunito-Black.ttf"
  };

  private static volatile boolean fontsLoaded;

  private KidsTheme() {}

  @Override
  public String id() {
    return "kids";
  }

  @Override
  public String displayName() {
    return "Kids Arcade";
  }

  @Override
  public void onActivate() {
    if (fontsLoaded) return;
    synchronized (KidsTheme.class) {
      if (fontsLoaded) return;
      for (String path : FONT_FILES) {
        try (InputStream stream = KidsTheme.class.getResourceAsStream(path)) {
          if (stream != null) {
            Font.loadFont(stream, 15);
          }
        } catch (Exception ignored) {
          // Falls back gracefully to system sans-serif if font stream cannot be opened
        }
      }
      fontsLoaded = true;
    }
  }

  @Override
  public List<String> stylesheets(ColorMode mode) {
    String paletteUrl = resourceUrl(mode == ColorMode.DARK ? DARK_CSS : LIGHT_CSS);
    return List.of(
        paletteUrl,
        StudioTheme.resourceUrl(StudioTheme.BASE_CSS),
        resourceUrl(STRUCTURAL_CSS));
  }

  @Override
  public ThemePalette palette(ColorMode mode) {
    if (mode == ColorMode.DARK) {
      return new ThemePalette(
          Color.web("#131126"),
          Color.web("#1d1a36"),
          Color.web("#f5f3ff"),
          Color.web("#a59ec9"),
          Color.web("#342f5c"),
          Color.web("#2b264d"),
          Color.web("#7353ff"),
          Color.web("#18c998"),
          Color.web("#fbbf24"),
          Color.web("#fb4f72"),
          Color.web("#c084fc"),
          Color.web("#272347"),
          Color.web("#373163"),
          "Nunito");
    }
    return new ThemePalette(
        Color.web("#fffaf0"),
        Color.web("#ffffff"),
        Color.web("#1e1b4b"),
        Color.web("#64618c"),
        Color.web("#e7decb"),
        Color.web("#efe6d5"),
        Color.web("#4f46e5"),
        Color.web("#10b981"),
        Color.web("#f59e0b"),
        Color.web("#f43f5e"),
        Color.web("#8b5cf6"),
        Color.web("#f3ead8"),
        Color.web("#fffcf5"),
        "Nunito");
  }

  @Override
  public MotionProfile motion() {
    return MotionProfile.playful();
  }

  @Override
  public boolean drawHairlineChrome() {
    return false;
  }

  @Override
  public BackdropRenderer backdropRenderer() {
    return KidsTheme::drawPlayfulBackdrop;
  }

  @Override
  public double surfaceCornerRadius() {
    return 16.0;
  }

  private static String resourceUrl(String path) {
    return Objects.requireNonNull(
            KidsTheme.class.getResource(path), "Missing KidsTheme resource: " + path)
        .toExternalForm();
  }

  private static void drawPlayfulBackdrop(
      GraphicsContext g, double width, double height, ThemePalette palette, ColorMode mode) {
    if (width <= 0 || height <= 0) return;

    Color[] accents =
        mode.isDark()
            ? new Color[] {
              Color.web("#7c5cff", 0.22),
              Color.web("#22d3a6", 0.20),
              Color.web("#fbbf24", 0.22),
              Color.web("#fb4f72", 0.18),
              Color.web("#38bdf8", 0.20)
            }
            : new Color[] {
              Color.web("#6366f1", 0.14),
              Color.web("#10b981", 0.15),
              Color.web("#f59e0b", 0.17),
              Color.web("#f43f5e", 0.13),
              Color.web("#0ea5e9", 0.15)
            };

    g.setLineCap(StrokeLineCap.ROUND);

    // Soft ambient corner glow circles
    g.setFill(accents[0].deriveColor(0, 1, 1, mode.isDark() ? 0.28 : 0.34));
    g.fillOval(width - 210, height - 190, 260, 260);
    g.setFill(accents[2].deriveColor(0, 1, 1, mode.isDark() ? 0.22 : 0.32));
    g.fillOval(-90, height - 180, 210, 210);

    // Deterministic playful math & star doodles along outer margins
    var rng = new SplittableRandom(0x4B494453L);
    int count = 22;
    for (int i = 0; i < count; i++) {
      boolean rightSide = (i % 2 == 0);
      double normY = rng.nextDouble(0.08, 0.94);
      double marginBand = rng.nextDouble(22, 165);
      double x = rightSide ? (width - marginBand) : marginBand;
      double y = height * normY;
      if (x < 16 || x > width - 16) continue;

      Color c = accents[i % accents.length];
      g.setStroke(c);
      g.setFill(c);
      g.setLineWidth(2.4);
      double size = rng.nextDouble(7, 13);

      switch (i % 4) {
        case 0 -> { // Multiplication cross '×'
          g.strokeLine(x - size * 0.6, y - size * 0.6, x + size * 0.6, y + size * 0.6);
          g.strokeLine(x + size * 0.6, y - size * 0.6, x - size * 0.6, y + size * 0.6);
        }
        case 1 -> { // Plus '+'
          g.strokeLine(x - size * 0.7, y, x + size * 0.7, y);
          g.strokeLine(x, y - size * 0.7, x, y + size * 0.7);
        }
        case 2 -> // Ring bubble
            g.strokeOval(x - size * 0.65, y - size * 0.65, size * 1.3, size * 1.3);
        default -> // Sparkle diamond/star
            drawFourPointStar(g, x, y, size * 0.95);
      }
    }
  }

  private static void drawFourPointStar(GraphicsContext g, double cx, double cy, double r) {
    double inner = r * 0.34;
    double[] xs = {cx, cx + inner, cx + r, cx + inner, cx, cx - inner, cx - r, cx - inner};
    double[] ys = {cy - r, cy - inner, cy, cy + inner, cy + r, cy + inner, cy, cy - inner};
    g.fillPolygon(xs, ys, 8);
  }
}
