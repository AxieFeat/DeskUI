package desk.ui.icon;

import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Consistent 20 × 20 vector stroke icon set and helper factory.
 *
 * <p>All glyphs inherit {@code .glyph} CSS stroke/fill tokens so they automatically adapt to
 * light/dark modes, primary/danger button states, and custom themes.
 */
public final class Icons {
  // Core navigation & brand
  public static final String BRAND = "M2 2 H8 V12 H18 V18 H2 Z M10 2 H18 V10 H10 Z";
  public static final String HOME = "M2 9 L10 2 L18 9 M4 8 V18 H16 V8 M8 18 V12 H12 V18";
  public static final String SEARCH = "M8 3 A5 5 0 1 0 8 13 A5 5 0 1 0 8 3 M12 12 L17 17";
  public static final String MENU = "M3 5 H17 M3 10 H17 M3 15 H17";
  public static final String SIDEBAR = "M5 4 H15 Q17 4 17 6 V14 Q17 16 15 16 H5 Q3 16 3 14 V6 Q3 4 5 4 Z M7.5 4.5 V15.5";
  public static final String GRID =
      "M3 3 H8.5 V8.5 H3 Z M11.5 3 H17 V8.5 H11.5 Z M3 11.5 H8.5 V17 H3 Z M11.5 11.5 H17 V17 H11.5 Z";
  public static final String LIST = "M7 5 H17 M7 10 H17 M7 15 H17 M3.5 5 H4 M3.5 10 H4 M3.5 15 H4";
  public static final String LAYERS = "M10 3 L18 7.5 L10 12 L2 7.5 Z M2 12 L10 16.5 L18 12";
  public static final String COMPASS =
      "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M13.2 6.8 L11.4 11.4 L6.8 13.2 L8.6 8.6 Z";
  public static final String CATALOG =
      "M2.8 3 H5.2 Q6 3 6 3.8 V16.2 Q6 17 5.2 17 H2.8 Q2 17 2 16.2 V3.8 Q2 3 2.8 3 Z "
          + "M7.8 3 H10.2 Q11 3 11 3.8 V16.2 Q11 17 10.2 17 H7.8 Q7 17 7 16.2 V3.8 Q7 3 7.8 3 Z "
          + "M12.7 4.1 L15 3.4 Q15.8 3.2 16 4 L19.4 15.9 Q19.6 16.7 18.8 16.9 L16.5 17.6 Q15.7 17.8 15.5 17 L12.1 5.1 Q11.9 4.3 12.7 4.1 Z";
  public static final String BOOK =
      "M5 3 H15 Q17 3 17 5 V17 H5 Q3 17 3 15 V5 Q3 3 5 3 Z M6 3 V14 H17 M6 7 H13 M6 10 H11";
  public static final String FOLDER =
      "M2.5 5.5 Q2.5 4 4 4 H8 L9.8 6 H16 Q17.5 6 17.5 7.5 V15 Q17.5 16.5 16 16.5 H4 Q2.5 16.5 2.5 15 Z";

  // Arrows & chevrons
  public static final String CHEVRON_LEFT = "M12.5 5 L7.5 10 L12.5 15";
  public static final String CHEVRON_RIGHT = "M7.5 5 L12.5 10 L7.5 15";
  public static final String CHEVRON_UP = "M5 12.5 L10 7.5 L15 12.5";
  public static final String CHEVRON_DOWN = "M5 7.5 L10 12.5 L15 7.5";
  public static final String CHEVRON_FIRST = "M4 5 V15 M14 5 L9 10 L14 15";
  public static final String CHEVRON_LAST = "M16 5 V15 M6 5 L11 10 L6 15";
  public static final String ARROW_RIGHT = "M4 10 H16 M11 5 L16 10 L11 15";
  public static final String ARROW_LEFT = "M16 10 H4 M9 5 L4 10 L9 15";
  public static final String ARROW_UP = "M10 16 V4 M5 9 L10 4 L15 9";
  public static final String ARROW_DOWN = "M10 4 V16 M5 11 L10 16 L15 11";
  public static final String EXTERNAL_LINK = "M11 3 H17 V9 M17 3 L9.5 10.5 M15 12 V16 Q15 17 14 17 H4 Q3 17 3 16 V6 Q3 5 4 5 H8";

  // Actions & editing
  public static final String ADD = "M3 10 H17 M10 3 V17";
  public static final String MINUS = "M4 10 H16";
  public static final String CLOSE = "M5 5 L15 15 M15 5 L5 15";
  public static final String CHECK = "M4 10.5 L8.2 14.5 L16 6";
  public static final String PLAY =
      "M5.6 5.4 Q5.6 3.7 7.1 4.55 L15.1 9.15 Q16.6 10.0 15.1 10.85 L7.1 15.45 Q5.6 16.3 5.6 14.6 Z";
  public static final String REFRESH = "M16 8 A6 6 0 1 0 15 14 M16 3 V9 H10";
  public static final String EDIT = "M13.5 3.5 L16.5 6.5 L7 16 H4 V13 Z M11.8 5.2 L14.8 8.2";
  public static final String COPY =
      "M7 7 H15 Q16.5 7 16.5 8.5 V15.5 Q16.5 17 15 17 H7 Q5.5 17 5.5 15.5 V8.5 Q5.5 7 7 7 Z M4.5 13 H4 Q3 13 3 12 V4.5 Q3 3 4.5 3 H12 Q13 3 13 4 V4.5";
  public static final String DELETE =
      "M2.5 5 H17.5 M7 5 V3.5 Q7 2.5 8 2.5 H12 Q13 2.5 13 3.5 V5 M4.5 5 L5.3 16.2 Q5.4 17.5 6.8 17.5 H13.2 Q14.6 17.5 14.7 16.2 L15.5 5 M8 8.5 V14 M12 8.5 V14";
  public static final String DOWNLOAD = "M10 3 V13 M6 9.5 L10 13.5 L14 9.5 M3.5 16.5 H16.5";
  public static final String UPLOAD = "M10 13.5 V3.5 M6 7 L10 3 L14 7 M3.5 16.5 H16.5";
  public static final String FILTER = "M3 4.5 H17 L11.8 10.5 V15.5 L8.2 17 V10.5 Z";
  public static final String SLIDERS =
      "M3 6 H17 M3 14 H17 M7 3.5 V8.5 M13 11.5 V16.5";
  public static final String GEAR =
      "M15.85 8.65 L17.81 8.83 A7.9 7.9 0 0 1 17.81 11.17 L15.85 11.35 "
          + "A6.0 6.0 0 0 1 15.09 13.18 L16.35 14.70 A7.9 7.9 0 0 1 14.70 16.35 L13.18 15.09 "
          + "A6.0 6.0 0 0 1 11.35 15.85 L11.17 17.81 A7.9 7.9 0 0 1 8.83 17.81 L8.65 15.85 "
          + "A6.0 6.0 0 0 1 6.82 15.09 L5.30 16.35 A7.9 7.9 0 0 1 3.65 14.70 L4.91 13.18 "
          + "A6.0 6.0 0 0 1 4.15 11.35 L2.19 11.17 A7.9 7.9 0 0 1 2.19 8.83 L4.15 8.65 "
          + "A6.0 6.0 0 0 1 4.91 6.82 L3.65 5.30 A7.9 7.9 0 0 1 5.30 3.65 L6.82 4.91 "
          + "A6.0 6.0 0 0 1 8.65 4.15 L8.83 2.19 A7.9 7.9 0 0 1 11.17 2.19 L11.35 4.15 "
          + "A6.0 6.0 0 0 1 13.18 4.91 L14.70 3.65 A7.9 7.9 0 0 1 16.35 5.30 L15.09 6.82 "
          + "A6.0 6.0 0 0 1 15.85 8.65 Z "
          + "M10 7.45 A2.55 2.55 0 1 0 10 12.55 A2.55 2.55 0 1 0 10 7.45";
  public static final String BACKSPACE =
      "M7 4.5 H16.5 Q17.5 4.5 17.5 5.5 V14.5 Q17.5 15.5 16.5 15.5 H7 L2.5 10 Z M9.5 7.5 L14 12.5 M14 7.5 L9.5 12.5";
  public static final String SEND = "M17.5 2.5 L9 11 M17.5 2.5 L12 17.5 L9 11 L2.5 8 Z";
  public static final String CODE = "M7 6 L3 10 L7 14 M13 6 L17 10 L13 14 M11 4 L9 16";
  public static final String TERMINAL = "M3.5 6 L8 10 L3.5 14 M10 14.5 H16.5";

  // Appearance & theme
  public static final String SUN =
      "M10 6 A4 4 0 1 0 10 14 A4 4 0 1 0 10 6 M10 1.8 V3.6 M10 16.4 V18.2 M1.8 10 H3.6 M16.4 10 H18.2 "
          + "M4.2 4.2 L5.5 5.5 M14.5 14.5 L15.8 15.8 M15.8 4.2 L14.5 5.5 M5.5 14.5 L4.2 15.8";
  public static final String MOON =
      "M15.8 12.6 A6.8 6.8 0 0 1 7.4 4.2 A6.8 6.8 0 1 0 15.8 12.6 Z";
  public static final String PALETTE =
      "M10 2.2 A7.8 7.8 0 1 0 10 17.8 Q11.8 17.8 11.8 16.1 Q11.8 14.6 13.3 14.6 H14.8 A3 3 0 0 0 17.8 11.6 A7.8 7.8 0 0 0 10 2.2 Z "
          + "M6.5 8.5 A.8 .8 0 1 0 6.5 10.1 A.8 .8 0 1 0 6.5 8.5 M9.5 6 A.8 .8 0 1 0 9.5 7.6 A.8 .8 0 1 0 9.5 6 M13.2 7.5 A.8 .8 0 1 0 13.2 9.1 A.8 .8 0 1 0 13.2 7.5";
  public static final String SPARKLES =
      "M10 2.5 L11.6 7.4 L16.5 9 L11.6 10.6 L10 15.5 L8.4 10.6 L3.5 9 L8.4 7.4 Z M16 13.5 V17.5 M14 15.5 H18";

  // State, security & users
  public static final String EYE =
      "M2 10 Q10 1 18 10 Q10 19 2 10 Z M10 7 A3 3 0 1 0 10 13 A3 3 0 1 0 10 7";
  public static final String EYE_OFF = EYE + " M3 3 L17 17";
  public static final String LOCK =
      "M5 9 H15 Q16.5 9 16.5 10.5 V16 Q16.5 17.5 15 17.5 H5 Q3.5 17.5 3.5 16 V10.5 Q3.5 9 5 9 Z M6.5 9 V6.2 A3.5 3.5 0 0 1 13.5 6.2 V9";
  public static final String UNLOCK =
      "M5 9 H15 Q16.5 9 16.5 10.5 V16 Q16.5 17.5 15 17.5 H5 Q3.5 17.5 3.5 16 V10.5 Q3.5 9 5 9 Z M6.5 9 V6.2 A3.5 3.5 0 0 1 13.2 4.8";
  public static final String SHIELD =
      "M10 2.2 L16.5 4.8 V9.8 Q16.5 14.8 10 17.8 Q3.5 14.8 3.5 9.8 V4.8 Z";
  public static final String USER =
      "M10 2.5 A3.5 3.5 0 1 1 10 9.5 A3.5 3.5 0 1 1 10 2.5 M3 17 V15 Q3 11 10 11 Q17 11 17 15 V17";
  public static final String BELL =
      "M6 8.5 A4 4 0 0 1 14 8.5 V13 L16 15 H4 L6 13 Z M8.5 17 A1.6 1.6 0 0 0 11.5 17";
  public static final String MAIL =
      "M3 5 H17 Q18 5 18 6 V14 Q18 15 17 15 H3 Q2 15 2 14 V6 Q2 5 3 5 Z M2.5 5.8 L10 11 L17.5 5.8";
  public static final String GLOBE =
      "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M2.4 10 H17.6 M10 2 Q13.5 6 13.5 10 Q13.5 14 10 18 Q6.5 14 6.5 10 Q6.5 6 10 2";

  // Time, metrics & feedback
  public static final String CLOCK = "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M10 5 V10 L13.5 12";
  public static final String CALENDAR =
      "M5 4 H15 Q18 4 18 7 V16 Q18 18 16 18 H4 Q2 18 2 16 V7 Q2 4 5 4 M6 2 V6 M14 2 V6 M2 8 H18 M6 12 H7 M10 12 H11 M14 12 H15 M6 15 H7 M10 15 H11";
  public static final String STATS = "M3 17 H18 M5 13 V8 M10 13 V3 M15 13 V6";
  public static final String INFO = "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M10 9 V14 M10 6 V6.5";
  public static final String CHECK_CIRCLE =
      "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M6.5 10.2 L9 12.7 L13.8 7.5";
  public static final String ALERT_TRIANGLE =
      "M10 3 L18 16.5 H2 Z M10 8 V12 M10 14.3 V14.7";
  public static final String HELP_CIRCLE =
      "M10 2 A8 8 0 1 0 10 18 A8 8 0 1 0 10 2 M7.8 7.6 A2.3 2.3 0 1 1 11.2 9.8 Q10 10.5 10 12 M10 14.5 V15";
  public static final String TAG =
      "M3 10.2 V4 Q3 3 4 3 H10.2 L17 9.8 L10.2 16.6 Z M6.5 6.5 H6.8";
  public static final String HASH =
      "M7.5 3.5 L5.5 16.5 M14.5 3.5 L12.5 16.5 M3.5 7.5 H16.5 M3 12.5 H16";

  // Gamification & learning (universal + kids friendly)
  public static final String TROPHY =
      "M6 3 H14 V8.5 A4 4 0 0 1 6 8.5 Z M6 5 H3.5 V7.5 A2.5 2.5 0 0 0 6 10 "
          + "M14 5 H16.5 V7.5 A2.5 2.5 0 0 1 14 10 M10 12.5 V16 M7 17 H13";
  public static final String STAR =
      "M10 2.4 L12.3 7.1 L17.5 7.8 L13.7 11.5 L14.6 16.7 L10 14.2 L5.4 16.7 L6.3 11.5 L2.5 7.8 L7.7 7.1 Z";
  public static final String HEART =
      "M10 16.8 L4.1 11.1 A3.9 3.9 0 0 1 9.6 5.6 L10 6.1 L10.4 5.6 A3.9 3.9 0 0 1 15.9 11.1 Z";
  public static final String FLAME =
      "M10.5 2.2 Q14.8 6.4 14.8 11.2 A4.8 4.8 0 1 1 5.2 11.2 Q5.2 8.4 7.4 6.2 Q7.3 8.5 8.8 9.2 Q8.3 5.5 10.5 2.2 Z";
  public static final String LIGHTBULB =
      "M7.5 14 H12.5 M8.3 16.8 H11.7 M7 12 Q4.8 10.2 4.8 7.5 A5.2 5.2 0 1 1 15.2 7.5 Q15.2 10.2 13 12 Z";
  public static final String ROCKET =
      "M12.5 7.5 L16.8 3.2 Q17 8.5 13 12.5 L9.5 13.5 L6.5 10.5 L7.5 7 Q11.5 3 16.8 3.2 M6.5 10.5 L3.5 11.5 L4.5 14.5 M9.5 13.5 L8.5 16.5 L5.5 15.5";

  private static final Map<String, String> ICON_CATALOG;

  static {
    Map<String, String> ordered = new LinkedHashMap<>();
    ordered.put("BRAND", BRAND);
    ordered.put("HOME", HOME);
    ordered.put("SEARCH", SEARCH);
    ordered.put("MENU", MENU);
    ordered.put("SIDEBAR", SIDEBAR);
    ordered.put("GRID", GRID);
    ordered.put("LIST", LIST);
    ordered.put("LAYERS", LAYERS);
    ordered.put("COMPASS", COMPASS);
    ordered.put("CATALOG", CATALOG);
    ordered.put("BOOK", BOOK);
    ordered.put("FOLDER", FOLDER);
    ordered.put("CHEVRON_LEFT", CHEVRON_LEFT);
    ordered.put("CHEVRON_RIGHT", CHEVRON_RIGHT);
    ordered.put("CHEVRON_UP", CHEVRON_UP);
    ordered.put("CHEVRON_DOWN", CHEVRON_DOWN);
    ordered.put("ARROW_RIGHT", ARROW_RIGHT);
    ordered.put("ARROW_LEFT", ARROW_LEFT);
    ordered.put("ARROW_UP", ARROW_UP);
    ordered.put("ARROW_DOWN", ARROW_DOWN);
    ordered.put("EXTERNAL_LINK", EXTERNAL_LINK);
    ordered.put("ADD", ADD);
    ordered.put("MINUS", MINUS);
    ordered.put("CLOSE", CLOSE);
    ordered.put("CHECK", CHECK);
    ordered.put("PLAY", PLAY);
    ordered.put("REFRESH", REFRESH);
    ordered.put("EDIT", EDIT);
    ordered.put("COPY", COPY);
    ordered.put("DELETE", DELETE);
    ordered.put("DOWNLOAD", DOWNLOAD);
    ordered.put("UPLOAD", UPLOAD);
    ordered.put("FILTER", FILTER);
    ordered.put("SLIDERS", SLIDERS);
    ordered.put("GEAR", GEAR);
    ordered.put("BACKSPACE", BACKSPACE);
    ordered.put("SEND", SEND);
    ordered.put("CODE", CODE);
    ordered.put("TERMINAL", TERMINAL);
    ordered.put("SUN", SUN);
    ordered.put("MOON", MOON);
    ordered.put("PALETTE", PALETTE);
    ordered.put("SPARKLES", SPARKLES);
    ordered.put("EYE", EYE);
    ordered.put("EYE_OFF", EYE_OFF);
    ordered.put("LOCK", LOCK);
    ordered.put("UNLOCK", UNLOCK);
    ordered.put("SHIELD", SHIELD);
    ordered.put("USER", USER);
    ordered.put("BELL", BELL);
    ordered.put("MAIL", MAIL);
    ordered.put("GLOBE", GLOBE);
    ordered.put("CLOCK", CLOCK);
    ordered.put("CALENDAR", CALENDAR);
    ordered.put("STATS", STATS);
    ordered.put("INFO", INFO);
    ordered.put("CHECK_CIRCLE", CHECK_CIRCLE);
    ordered.put("ALERT_TRIANGLE", ALERT_TRIANGLE);
    ordered.put("HELP_CIRCLE", HELP_CIRCLE);
    ordered.put("TAG", TAG);
    ordered.put("HASH", HASH);
    ordered.put("TROPHY", TROPHY);
    ordered.put("STAR", STAR);
    ordered.put("HEART", HEART);
    ordered.put("FLAME", FLAME);
    ordered.put("LIGHTBULB", LIGHTBULB);
    ordered.put("ROCKET", ROCKET);
    ICON_CATALOG = Collections.unmodifiableMap(ordered);
  }

  private Icons() {}

  public static SVGPath of(String path) {
    var glyph = new SVGPath();
    glyph.setContent(path);
    glyph.getStyleClass().add("glyph");
    return glyph;
  }

  public static SVGPath of(String path, double scale) {
    var glyph = of(path);
    glyph.setScaleX(scale);
    glyph.setScaleY(scale);
    return glyph;
  }

  public static SVGPath filled(String path) {
    var glyph = of(path);
    glyph.getStyleClass().add("filled-glyph");
    return glyph;
  }

  /** Fixed 20 × 20 centered icon slot ensuring consistent alignment across variable glyph bounds. */
  public static StackPane slot(String path, double size) {
    var box = new StackPane(of(path));
    box.setAlignment(Pos.CENTER);
    box.setMinSize(size, size);
    box.setPrefSize(size, size);
    box.setMaxSize(size, size);
    box.getStyleClass().add("icon-slot");
    return box;
  }

  public static Map<String, String> catalog() {
    return ICON_CATALOG;
  }
}
