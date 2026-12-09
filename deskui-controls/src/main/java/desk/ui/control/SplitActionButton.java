package desk.ui.control;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.theme.DeskThemeManager;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;

/**
 * Compound button pairing an immediate primary/default action with an attached dropdown menu
 * for secondary actions.
 */
public final class SplitActionButton extends HBox {
  private final Button mainButton;
  private final Button triggerButton;
  private final ContextMenu menu = new ContextMenu();

  public SplitActionButton(String text, boolean primary, Runnable mainAction) {
    super(0);
    getStyleClass().add("split-action-button");
    setAlignment(Pos.CENTER_LEFT);

    mainButton = Ui.button(text, mainAction);
    mainButton.getStyleClass().add("split-main");
    triggerButton = Ui.button("", this::toggleMenu);
    triggerButton.setGraphic(Icons.of(Icons.CHEVRON_DOWN, 0.85));
    triggerButton.getStyleClass().add("split-trigger");
    menu.getStyleClass().add("column-settings-menu");

    if (primary) {
      getStyleClass().add("primary");
      mainButton.getStyleClass().add("primary");
      triggerButton.getStyleClass().add("primary");
    }

    getChildren().addAll(mainButton, triggerButton);
  }

  private void toggleMenu() {
    if (menu.isShowing()) {
      menu.hide();
    } else {
      var bounds = triggerButton.localToScreen(triggerButton.getBoundsInLocal());
      if (bounds == null) return;
      menu.show(triggerButton, bounds.getMinX(), bounds.getMaxY() + 4);
      DeskThemeManager.syncPopupScene(menu.getScene(), getScene());
      menu.setX(bounds.getMaxX() - menu.getWidth());
    }
  }

  public SplitActionButton addAction(String label, Runnable action) {
    var item = new MenuItem(label);
    if (action != null) item.setOnAction(e -> action.run());
    menu.getItems().add(item);
    return this;
  }

  public Button getMainButton() {
    return mainButton;
  }
}
