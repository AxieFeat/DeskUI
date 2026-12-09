package desk.ui.control.display;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.theme.DeskThemeManager;
import desk.ui.util.FxAnimations;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Stack of collapsible card items with animated chevron indicators and optional single-open mode.
 */
public final class AccordionPane extends VBox {
  private final boolean singleExpanded;
  private final List<Item> items = new ArrayList<>();

  public AccordionPane(boolean singleExpanded) {
    super(8);
    this.singleExpanded = singleExpanded;
    getStyleClass().add("accordion-pane");
  }

  public AccordionPane addSection(String title, Node content, boolean initiallyExpanded) {
    var item = new Item(title, content);
    items.add(item);
    getChildren().add(item);
    item.setExpanded(initiallyExpanded, false);
    return this;
  }

  private final class Item extends VBox {
    private final Node chevron = Icons.of(Icons.CHEVRON_DOWN, 0.85);
    private final VBox bodyWrapper;
    private boolean expanded;

    Item(String title, Node content) {
      super(0);
      getStyleClass().add("accordion-item");
      var headerRow = new HBox(10, Ui.label(title, "strong"), Ui.spacer(), chevron);
      headerRow.setAlignment(Pos.CENTER_LEFT);
      var headerBtn =
          Ui.button(
              title,
              () -> {
                boolean next = !expanded;
                if (next && singleExpanded) {
                  for (Item other : items) {
                    if (other != this) other.setExpanded(false, true);
                  }
                }
                setExpanded(next, true);
              });
      headerBtn.getStyleClass().add("accordion-header");
      headerBtn.setGraphic(headerRow);
      headerBtn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
      headerBtn.setMaxWidth(Double.MAX_VALUE);

      bodyWrapper = new VBox(content);
      bodyWrapper.getStyleClass().add("accordion-body");
      getChildren().addAll(headerBtn, bodyWrapper);
    }

    void setExpanded(boolean value, boolean animate) {
      this.expanded = value;
      bodyWrapper.setVisible(value);
      bodyWrapper.setManaged(value);
      double angle = value ? 180 : 0;
      if (animate) {
        var rot = new RotateTransition(DeskThemeManager.motion().fast(), chevron);
        rot.setToAngle(angle);
        rot.play();
        if (value) FxAnimations.fadeIn(bodyWrapper);
      } else {
        chevron.setRotate(angle);
      }
    }
  }
}
