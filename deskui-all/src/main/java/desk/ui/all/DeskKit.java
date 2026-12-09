package desk.ui.all;

import desk.ui.theme.*;
import desk.ui.theme.kids.KidsTheme;
import javafx.scene.Scene;
import javafx.scene.paint.Color;

import java.util.Objects;

/**
 * Convenience entry point for applications depending on {@code deskui-all} — registers all built-in
 * themes ({@link StudioTheme}, {@link KidsTheme}, and {@link #NORDIC_THEME}) and attaches DeskUI
 * to a {@link Scene}.
 */
public final class DeskKit {
  /** Calm Scandinavian teal-emerald enterprise variant built via {@link CustomDeskTheme}. */
  public static final DeskTheme NORDIC_THEME =
      CustomDeskTheme.builder("nordic", "Nordic Emerald")
          .extendStudioWith(
              Objects.requireNonNull(DeskKit.class.getResource("/desk/ui/all/nordic-light.css"))
                  .toExternalForm(),
              Objects.requireNonNull(DeskKit.class.getResource("/desk/ui/all/nordic-dark.css"))
                  .toExternalForm())
          .palette(
              ThemePalette.studioLight().withAccent(Color.web("#0d9488")),
              ThemePalette.studioDark().withAccent(Color.web("#14b8a6")))
          .surfaceCornerRadius(10.0)
          .build();

  static {
    registerBuiltInThemes();
  }

  private DeskKit() {}

  public static void registerBuiltInThemes() {
    DeskThemeManager.registerTheme(StudioTheme.INSTANCE);
    DeskThemeManager.registerTheme(KidsTheme.INSTANCE);
    DeskThemeManager.registerTheme(NORDIC_THEME);
  }

  public static void init(Scene scene) {
    registerBuiltInThemes();
    DeskThemeManager.apply(scene);
  }

  public static void init(Scene scene, DeskTheme theme, ColorMode mode) {
    registerBuiltInThemes();
    DeskThemeManager.setTheme(theme);
    DeskThemeManager.setColorMode(mode);
    DeskThemeManager.apply(scene);
  }
}
