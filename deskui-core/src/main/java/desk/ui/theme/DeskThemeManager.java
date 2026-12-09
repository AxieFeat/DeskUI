package desk.ui.theme;

import javafx.beans.property.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;

import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central runtime manager for active {@link DeskTheme}, {@link ColorMode} (Light/Dark), optional
 * custom accent color tinting, and automatic stylesheet synchronization across registered
 * {@link Scene}s and popups.
 */
public final class DeskThemeManager {
  private static final ObjectProperty<DeskTheme> THEME =
      new SimpleObjectProperty<>(StudioTheme.INSTANCE);
  private static final ObjectProperty<ColorMode> COLOR_MODE =
      new SimpleObjectProperty<>(ColorMode.LIGHT);
  private static final ObjectProperty<Color> ACCENT_OVERRIDE = new SimpleObjectProperty<>(null);
  private static final ReadOnlyIntegerWrapper REVISION = new ReadOnlyIntegerWrapper(0);

  private static final List<WeakReference<Scene>> SCENES = new CopyOnWriteArrayList<>();
  private static final Map<String, DeskTheme> REGISTRY = new LinkedHashMap<>();
  private static List<String> lastManagedStylesheets = List.of();

  static {
    registerTheme(StudioTheme.INSTANCE);
    THEME.addListener((o, prev, next) -> refreshAllScenes());
    COLOR_MODE.addListener((o, prev, next) -> refreshAllScenes());
    ACCENT_OVERRIDE.addListener((o, prev, next) -> refreshAllScenes());
  }

  private DeskThemeManager() {}

  public static synchronized void registerTheme(DeskTheme theme) {
    Objects.requireNonNull(theme, "theme");
    REGISTRY.put(theme.id(), theme);
  }

  public static synchronized Collection<DeskTheme> registeredThemes() {
    return List.copyOf(REGISTRY.values());
  }

  public static synchronized Optional<DeskTheme> findTheme(String id) {
    return Optional.ofNullable(REGISTRY.get(id));
  }

  /** Attaches DeskUI to a {@link Scene} and keeps it updated whenever theme or color mode changes. */
  public static void apply(Scene scene) {
    Objects.requireNonNull(scene, "scene");
    pruneDeadScenes();
    boolean exists = SCENES.stream().anyMatch(ref -> ref.get() == scene);
    if (!exists) {
      SCENES.add(new WeakReference<>(scene));
      scene
          .rootProperty()
          .addListener(
              (o, oldRoot, newRoot) -> {
                if (newRoot != null) applyRootClassesAndInlineTokens(newRoot);
              });
    }
    THEME.get().onActivate();
    applyToScene(scene, activeStylesheets());
  }

  /** Copies active DeskUI stylesheets and root theme classes onto a popup {@link Scene}. */
  public static void syncPopupScene(Scene popupScene, Scene ownerScene) {
    if (popupScene == null) return;
    if (ownerScene != null) {
      popupScene.getStylesheets().setAll(ownerScene.getStylesheets());
    } else {
      popupScene.getStylesheets().setAll(activeStylesheets());
    }
    if (popupScene.getRoot() != null) {
      applyRootClassesAndInlineTokens(popupScene.getRoot());
    }
  }

  public static ObjectProperty<DeskTheme> themeProperty() {
    return THEME;
  }

  public static DeskTheme getTheme() {
    return THEME.get();
  }

  public static void setTheme(DeskTheme theme) {
    Objects.requireNonNull(theme, "theme");
    registerTheme(theme);
    THEME.set(theme);
  }

  public static ObjectProperty<ColorMode> colorModeProperty() {
    return COLOR_MODE;
  }

  public static ColorMode getColorMode() {
    return COLOR_MODE.get();
  }

  public static void setColorMode(ColorMode mode) {
    COLOR_MODE.set(Objects.requireNonNull(mode, "mode"));
  }

  public static void toggleColorMode() {
    setColorMode(getColorMode().opposite());
  }

  public static boolean isDark() {
    return getColorMode().isDark();
  }

  public static ObjectProperty<Color> accentOverrideProperty() {
    return ACCENT_OVERRIDE;
  }

  public static Color getAccentOverride() {
    return ACCENT_OVERRIDE.get();
  }

  /** Dynamically overrides the primary accent token across CSS and Canvas, or {@code null} to reset. */
  public static void setAccentOverride(Color accent) {
    ACCENT_OVERRIDE.set(accent);
  }

  /** Increments every time theme, color mode, or accent override changes — handy for Canvas redraws. */
  public static ReadOnlyIntegerProperty revisionProperty() {
    return REVISION.getReadOnlyProperty();
  }

  public static ThemePalette palette() {
    return getTheme().palette(getColorMode()).withAccent(getAccentOverride());
  }

  public static MotionProfile motion() {
    return getTheme().motion();
  }

  public static List<String> activeStylesheets() {
    return getTheme().stylesheets(getColorMode());
  }

  private static void refreshAllScenes() {
    DeskTheme current = THEME.get();
    current.onActivate();
    List<String> urls = activeStylesheets();
    pruneDeadScenes();
    for (WeakReference<Scene> ref : SCENES) {
      Scene scene = ref.get();
      if (scene != null) {
        applyToScene(scene, urls);
      }
    }
    lastManagedStylesheets = urls;
    REVISION.set(REVISION.get() + 1);
  }

  private static void applyToScene(Scene scene, List<String> targetUrls) {
    // Preserve any user-appended custom stylesheets while replacing managed DeskUI ones
    var existing = new ArrayList<>(scene.getStylesheets());
    existing.removeAll(lastManagedStylesheets);
    for (DeskTheme registered : registeredThemes()) {
      existing.removeAll(registered.stylesheets(ColorMode.LIGHT));
      existing.removeAll(registered.stylesheets(ColorMode.DARK));
    }
    var merged = new ArrayList<>(targetUrls);
    for (String custom : existing) {
      if (!merged.contains(custom)) merged.add(custom);
    }
    if (!scene.getStylesheets().equals(merged)) {
      scene.getStylesheets().setAll(merged);
    }
    scene.setFill(palette().workspaceBg());
    if (scene.getRoot() != null) {
      applyRootClassesAndInlineTokens(scene.getRoot());
    }
  }

  private static void applyRootClassesAndInlineTokens(Parent root) {
    root.getStyleClass()
        .removeIf(cls -> cls.startsWith("theme-") || cls.equals("mode-light") || cls.equals("mode-dark"));
    root.getStyleClass().add("theme-" + getTheme().id());
    root.getStyleClass().add(getColorMode().styleClass());

    Color customAccent = getAccentOverride();
    if (customAccent != null) {
      String base = toHex(customAccent);
      String hover = toHex(customAccent.deriveColor(0, 1.04, getColorMode().isDark() ? 1.12 : 0.90, 1));
      String pressed = toHex(customAccent.deriveColor(0, 1.06, getColorMode().isDark() ? 0.92 : 0.80, 1));
      String wash =
          toRgba(customAccent, getColorMode().isDark() ? 0.20 : 0.11);
      String border =
          toRgba(customAccent, getColorMode().isDark() ? 0.50 : 0.35);
      root.setStyle(
          "-desk-accent: "
              + base
              + "; -desk-accent-hover: "
              + hover
              + "; -desk-accent-pressed: "
              + pressed
              + "; -desk-accent-wash: "
              + wash
              + "; -desk-accent-border: "
              + border
              + "; -desk-accent-ink: "
              + base
              + "; -fx-accent: "
              + base
              + ";");
    } else if (root.getStyle() != null && root.getStyle().contains("-desk-accent:")) {
      root.setStyle("");
    }
  }

  public static String toHex(Color color) {
    int r = (int) Math.round(color.getRed() * 255);
    int g = (int) Math.round(color.getGreen() * 255);
    int b = (int) Math.round(color.getBlue() * 255);
    return String.format(Locale.ROOT, "#%02x%02x%02x", r, g, b);
  }

  private static String toRgba(Color color, double alpha) {
    int r = (int) Math.round(color.getRed() * 255);
    int g = (int) Math.round(color.getGreen() * 255);
    int b = (int) Math.round(color.getBlue() * 255);
    return String.format(Locale.ROOT, "rgba(%d, %d, %d, %.3f)", r, g, b, alpha);
  }

  private static void pruneDeadScenes() {
    SCENES.removeIf(ref -> ref.get() == null);
  }
}
