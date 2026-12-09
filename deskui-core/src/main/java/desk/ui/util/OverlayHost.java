package desk.ui.util;

import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;

/**
 * Marker interface for scene roots (such as {@code WorkspaceShell}) capable of hosting in-scene
 * overlays (modals, slide-over drawers, toasts, command palettes, cursor hints).
 */
public interface OverlayHost {
  StackPane overlayRoot();

  /** Resolves the {@link StackPane} overlay host for any {@link Window} or {@link Scene}. */
  static StackPane resolve(Window window) {
    if (window == null || window.getScene() == null) {
      throw new IllegalStateException("Owner window has no attached JavaFX Scene.");
    }
    return resolve(window.getScene());
  }

  static StackPane resolve(Scene scene) {
    if (scene == null) {
      throw new IllegalStateException("Scene cannot be null.");
    }
    if (scene.getRoot() instanceof OverlayHost host) {
      return host.overlayRoot();
    }
    if (scene.getRoot() instanceof StackPane stack) {
      return stack;
    }
    throw new IllegalStateException(
        "DeskUI overlays require a StackPane or OverlayHost scene root (e.g. WorkspaceShell).");
  }
}
