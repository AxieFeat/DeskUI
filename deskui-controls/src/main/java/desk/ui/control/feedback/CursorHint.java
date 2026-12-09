package desk.ui.control.feedback;

import desk.ui.theme.DeskThemeManager;
import desk.ui.util.OverlayHost;
import desk.ui.util.ScrollDismissRegistry;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;
import javafx.stage.Screen;

/**
 * Pointer-tracking tooltip card rendered directly inside an {@link OverlayHost} root stack
 * (zero window creation overhead) or falling back to a theme-synced floating {@link Popup}.
 */
public final class CursorHint {
  private static final double OFFSET = 16;
  private static CursorHint active;

  static {
    ScrollDismissRegistry.register(CursorHint::hideActive);
  }

  private final Popup popup = new Popup();
  private final Region content;
  private Pane layer;

  public CursorHint(Region content) {
    this.content = content;
    content.setMouseTransparent(true);
    popup.setAutoFix(false);
    popup.setAutoHide(false);
    popup.setHideOnEscape(true);
    popup.setOnHidden(
        e -> {
          if (active == this) active = null;
        });
    popup.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_LEFT);
  }

  public void show(Node owner, double x, double y) {
    if (owner.getScene() == null
        || owner.getScene().getWindow() == null
        || !owner.getScene().getWindow().isShowing()) return;
    if (active != null && active != this) active.hide();
    active = this;
    if (owner.getScene().getRoot() instanceof OverlayHost overlayHost) {
      var shell = overlayHost.overlayRoot();
      if (layer != shell) {
        popup.hide();
        popup.getContent().clear();
        layer = shell;
        content.setManaged(false);
        layer.getChildren().add(content);
        content.applyCss();
        content.autosize();
        content.layout();
      }
      var point = shell.screenToLocal(x, y);
      if (point == null) return;
      double width = content.getWidth(), height = content.getHeight();
      content.relocate(
          point.getX() + OFFSET + width <= shell.getWidth()
              ? point.getX() + OFFSET
              : point.getX() - OFFSET - width,
          point.getY() + OFFSET + height <= shell.getHeight()
              ? point.getY() + OFFSET
              : point.getY() - OFFSET - height);
      return;
    }
    if (!popup.isShowing()) {
      content.setManaged(true);
      popup.getContent().setAll(content);
      DeskThemeManager.syncPopupScene(popup.getScene(), owner.getScene());
      popup.show(owner, x + OFFSET, y + OFFSET);
      DeskThemeManager.syncPopupScene(popup.getScene(), owner.getScene());
      content.applyCss();
      content.autosize();
      content.layout();
    }
    double width = content.getWidth(), height = content.getHeight();
    var screens = Screen.getScreensForRectangle(new Rectangle2D(x, y, 1, 1));
    var bounds = (screens.isEmpty() ? Screen.getPrimary() : screens.getFirst()).getVisualBounds();
    popup.setAnchorX(x + OFFSET + width <= bounds.getMaxX() ? x + OFFSET : x - OFFSET - width);
    popup.setAnchorY(y + OFFSET + height <= bounds.getMaxY() ? y + OFFSET : y - OFFSET - height);
  }

  public void hide() {
    if (layer != null) {
      layer.getChildren().remove(content);
      layer = null;
    }
    popup.hide();
    if (active == this) active = null;
  }

  public static boolean hideActive() {
    if (active == null) return false;
    active.hide();
    return true;
  }

  public boolean showing() {
    return layer != null || popup.isShowing();
  }

  public static void install(Node owner, String message) {
    var label = new Label(message);
    label.setWrapText(true);
    label.setMaxWidth(340);
    label.getStyleClass().add("cursor-hint");
    var hint = new CursorHint(label);
    owner.addEventHandler(
        MouseEvent.MOUSE_ENTERED, e -> hint.show(owner, e.getScreenX(), e.getScreenY()));
    owner.addEventHandler(
        MouseEvent.MOUSE_MOVED, e -> hint.show(owner, e.getScreenX(), e.getScreenY()));
    owner.addEventHandler(MouseEvent.MOUSE_EXITED, e -> hint.hide());
    owner
        .sceneProperty()
        .addListener(
            (o, a, b) -> {
              if (b == null) hint.hide();
            });
  }
}
