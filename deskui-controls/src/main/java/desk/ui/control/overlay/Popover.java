package desk.ui.control.overlay;

import desk.ui.theme.DeskThemeManager;
import desk.ui.util.FxAnimations;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;

/**
 * Lightweight anchored double-frame popover window that automatically inherits the active
 * {@code DeskTheme} and dismisses on click-outside or Escape.
 */
public final class Popover {
  private final Popup popup = new Popup();
  private final StackPane shell = new StackPane();

  public Popover(Node content) {
    var body = new VBox(content);
    body.getStyleClass().add("popover-body");
    shell.getStyleClass().add("popover-shell");
    shell.getChildren().add(body);

    popup.setAutoHide(true);
    popup.setHideOnEscape(true);
    popup.setConsumeAutoHidingEvents(false);
    popup.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_LEFT);
    popup.getContent().add(shell);
  }

  public void toggle(Node anchor) {
    if (popup.isShowing()) {
      hide();
    } else {
      show(anchor);
    }
  }

  public void show(Node anchor) {
    if (anchor == null || anchor.getScene() == null) return;
    var bounds = anchor.localToScreen(anchor.getBoundsInLocal());
    if (bounds == null) return;
    DeskThemeManager.syncPopupScene(popup.getScene(), anchor.getScene());
    popup.show(anchor, bounds.getMinX(), bounds.getMaxY() + 6);
    DeskThemeManager.syncPopupScene(popup.getScene(), anchor.getScene());
    FxAnimations.popIn(shell);
  }

  public void hide() {
    popup.hide();
  }

  public boolean isShowing() {
    return popup.isShowing();
  }
}
