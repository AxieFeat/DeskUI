package desk.ui.theme;

import java.util.List;

/**
 * Pluggable visual theme contract capable of transforming DeskUI from an enterprise SaaS look
 * ({@link StudioTheme}) into radically different visual languages (such as a playful 10-year-old
 * learning arcade UI) in both {@link ColorMode#LIGHT} and {@link ColorMode#DARK}.
 */
public interface DeskTheme {
  /** Unique lowercase identifier, also applied as {@code .theme-<id>} on the scene root. */
  String id();

  /** Human-readable display name. */
  String displayName();

  /** Invoked before stylesheets are attached (e.g., to register bundled TTF fonts). */
  default void onActivate() {}

  /** Ordered list of external-form stylesheet URLs for the requested {@link ColorMode}. */
  List<String> stylesheets(ColorMode mode);

  /** Programmatic palette tokens matching {@code mode} for Canvas & procedural drawing. */
  ThemePalette palette(ColorMode mode);

  /** Animation timings and easing personality for this theme. */
  default MotionProfile motion() {
    return MotionProfile.crisp();
  }

  /** Whether application shells should draw 1px architectural hairline dividers on canvas. */
  default boolean drawHairlineChrome() {
    return true;
  }

  /** Procedural background decoration rendered behind scrollable page content. */
  default BackdropRenderer backdropRenderer() {
    return BackdropRenderer.NONE;
  }

  /** Corner radius used to clip virtualized controls such as {@code TableView}. */
  default double surfaceCornerRadius() {
    return 9.0;
  }
}
