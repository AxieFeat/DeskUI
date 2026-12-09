package desk.ui.theme;

import javafx.scene.canvas.GraphicsContext;

/**
 * Pluggable procedural canvas background renderer used by application shells so radically different
 * themes can replace technical grid lines with playful illustrations, subtle dots, or clean space.
 */
@FunctionalInterface
public interface BackdropRenderer {
  BackdropRenderer NONE = (g, width, height, palette, mode) -> {};

  void render(
      GraphicsContext g, double width, double height, ThemePalette palette, ColorMode mode);
}
