package desk.ui;

import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/**
 * Interactive card-style button for option grids, difficulty selectors and quiz answers.
 * Supports crisp visual feedback states (selected, correct, wrong, dimmed), read-only locking
 * and accurate height calculation for wrapped text inside percentage-width grids.
 */
public final class SelectableTile extends Button {
  public enum State {
    NORMAL,
    SELECTED,
    CORRECT,
    WRONG,
    DIMMED
  }

  private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");
  private static final PseudoClass DIMMED = PseudoClass.getPseudoClass("dimmed");
  private static final PseudoClass LOCKED = PseudoClass.getPseudoClass("locked");

  private final Label titleLabel;
  private final StackPane statusSlot = new StackPane();
  private final HBox row = new HBox(12);
  private Runnable action = () -> {};
  private boolean locked;

  public SelectableTile(String title, String subtitle, String shortcutKey) {
    getStyleClass().add("selectable-tile");
    setMinWidth(0);
    setMaxWidth(Double.MAX_VALUE);
    setMaxHeight(Double.MAX_VALUE);
    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    setAccessibleText(subtitle == null || subtitle.isBlank() ? title : title + ". " + subtitle);

    titleLabel = Ui.label(title, "selectable-tile-title");
    titleLabel.setWrapText(true);
    titleLabel.setMinWidth(0);
    titleLabel.setMinHeight(Region.USE_PREF_SIZE);

    var textBox = new VBox(4, titleLabel);
    textBox.setAlignment(Pos.CENTER_LEFT);
    textBox.setMinWidth(0);
    if (subtitle != null && !subtitle.isBlank()) {
      var subLabel = Ui.label(subtitle, "selectable-tile-subtitle");
      subLabel.setWrapText(true);
      subLabel.setMinWidth(0);
      subLabel.setMinHeight(Region.USE_PREF_SIZE);
      textBox.getChildren().add(subLabel);
    }
    HBox.setHgrow(textBox, Priority.ALWAYS);

    statusSlot.setMinSize(22, 22);
    statusSlot.setPrefSize(22, 22);
    statusSlot.setMaxSize(22, 22);
    statusSlot.setAlignment(Pos.CENTER);
    statusSlot.getStyleClass().add("tile-status-icon");
    statusSlot.visibleProperty().bind(Bindings.isNotEmpty(statusSlot.getChildren()));
    statusSlot.managedProperty().bind(statusSlot.visibleProperty());

    row.setAlignment(Pos.CENTER_LEFT);
    row.setMinWidth(0);
    if (shortcutKey != null && !shortcutKey.isBlank()) {
      var keyBadge = Ui.label(shortcutKey, "keyboard-key");
      keyBadge.setMinWidth(22);
      keyBadge.setMinHeight(22);
      row.getChildren().add(keyBadge);
    }
    row.getChildren().addAll(textBox, statusSlot);
    setGraphic(row);

    super.setOnAction(
        e -> {
          if (!locked && action != null) action.run();
        });
  }

  public static SelectableTile choice(String text, String shortcutKey, Runnable onChoose) {
    var tile = new SelectableTile(text, null, shortcutKey);
    tile.getStyleClass().add("choice-tile");
    tile.setOnChoose(onChoose);
    return tile;
  }

  @Override
  public Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  @Override
  protected double computeMinHeight(double width) {
    return computePrefHeight(width);
  }

  @Override
  protected double computePrefHeight(double width) {
    double insetsX = snappedLeftInset() + snappedRightInset();
    double insetsY = snappedTopInset() + snappedBottomInset();
    double resolvedWidth = width > 0 ? width : (getWidth() > 0 ? getWidth() : 240);
    double contentWidth = Math.max(120, resolvedWidth - insetsX);
    double contentHeight = row.prefHeight(contentWidth);
    double cssMin = getMinHeight() > 0 ? getMinHeight() : 0;
    return Math.max(cssMin, Math.ceil(contentHeight + insetsY));
  }

  public void setOnChoose(Runnable onChoose) {
    this.action = onChoose == null ? () -> {} : onChoose;
  }

  public void setTitle(String title) {
    titleLabel.setText(title);
  }

  public void setState(State state) {
    pseudoClassStateChanged(SELECTED, state == State.SELECTED);
    pseudoClassStateChanged(CORRECT, state == State.CORRECT);
    pseudoClassStateChanged(WRONG, state == State.WRONG);
    pseudoClassStateChanged(DIMMED, state == State.DIMMED);

    statusSlot.getStyleClass().removeAll("status-correct", "status-wrong");
    statusSlot.getChildren().clear();
    if (state == State.CORRECT) {
      statusSlot.getStyleClass().add("status-correct");
      statusSlot.getChildren().add(Icons.of(Icons.CHECK));
    } else if (state == State.WRONG) {
      statusSlot.getStyleClass().add("status-wrong");
      statusSlot.getChildren().add(Icons.of(Icons.CLOSE));
    }
  }

  /** Locks interaction without washing out correct/wrong highlight colors. */
  public void setLocked(boolean locked) {
    this.locked = locked;
    pseudoClassStateChanged(LOCKED, locked);
    setFocusTraversable(!locked);
  }

  public boolean isLocked() {
    return locked;
  }
}
