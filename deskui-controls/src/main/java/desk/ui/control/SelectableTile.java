package desk.ui.control;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.util.FxAnimations;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Objects;

/**
 * Interactive card-style button for option grids, mode selectors and quiz choices.
 * Supports visual states ({@code NORMAL}, {@code SELECTED}, {@code CORRECT}, {@code WRONG},
 * {@code DIMMED}), optional leading icon or keyboard shortcut badge, and read-only locking.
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
  private final Label subLabel;
  private final StackPane statusSlot = new StackPane();
  private final HBox row = new HBox(12);
  private final InvalidationListener localeListener = ignored -> refreshAccessibleText();
  private String defaultAccessibleText;
  private Runnable action = () -> {};
  private boolean locked;
  private State currentState = State.NORMAL;

  public SelectableTile(String title, String subtitle, String shortcutKey) {
    this(title, subtitle, shortcutKey, null);
  }

  public SelectableTile(String title, String subtitle, String shortcutKey, String iconPath) {
    getStyleClass().add("selectable-tile");
    setMinWidth(0);
    setMaxWidth(Double.MAX_VALUE);
    setMaxHeight(Double.MAX_VALUE);
    setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

    titleLabel = Ui.label(title, "selectable-tile-title");
    titleLabel.setWrapText(true);
    titleLabel.setMinWidth(0);
    titleLabel.setMinHeight(Region.USE_PREF_SIZE);

    subLabel = Ui.label(subtitle == null ? "" : subtitle, "selectable-tile-subtitle");
    subLabel.setWrapText(true);
    subLabel.setMinWidth(0);
    subLabel.setMinHeight(Region.USE_PREF_SIZE);
    boolean hasSub = subtitle != null && !subtitle.isBlank();
    subLabel.setVisible(hasSub);
    subLabel.setManaged(hasSub);

    var textBox = new VBox(4, titleLabel, subLabel);
    textBox.setAlignment(Pos.CENTER_LEFT);
    textBox.setMinWidth(0);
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
    if (iconPath != null && !iconPath.isBlank()) {
      var iconBox = Icons.slot(iconPath, 34);
      iconBox.getStyleClass().add("hero-metric-icon");
      row.getChildren().add(iconBox);
    }
    if (shortcutKey != null && !shortcutKey.isBlank()) {
      var keyBadge = Ui.label(shortcutKey, "keyboard-key");
      keyBadge.setMinWidth(24);
      keyBadge.setMinHeight(24);
      row.getChildren().add(keyBadge);
    }
    row.getChildren().addAll(textBox, statusSlot);
    setGraphic(row);
    DeskI18n.localeProperty().addListener(new WeakInvalidationListener(localeListener));
    refreshAccessibleText();

    super.setOnAction(e -> action.run());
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
    return Math.max(cssMin, Math.ceil(contentHeight + insetsY + 6));
  }

  @Override
  public void fire() {
    if (!locked) super.fire();
  }

  public SelectableTile setOnChoose(Runnable onChoose) {
    this.action = onChoose == null ? () -> {} : onChoose;
    return this;
  }

  public void setTitle(String title) {
    titleLabel.setText(title);
    refreshAccessibleText();
  }

  public String getTitle() {
    return titleLabel.getText();
  }

  public void setSubtitle(String subtitle) {
    boolean hasSub = subtitle != null && !subtitle.isBlank();
    subLabel.setText(hasSub ? subtitle : "");
    subLabel.setVisible(hasSub);
    subLabel.setManaged(hasSub);
    refreshAccessibleText();
  }

  public State getState() {
    return currentState;
  }

  public void setState(State state) {
    State prev = this.currentState;
    this.currentState = state == null ? State.NORMAL : state;
    if (prev == currentState) return;
    refreshAccessibleText();
    pseudoClassStateChanged(SELECTED, currentState == State.SELECTED);
    pseudoClassStateChanged(CORRECT, currentState == State.CORRECT);
    pseudoClassStateChanged(WRONG, currentState == State.WRONG);
    pseudoClassStateChanged(DIMMED, currentState == State.DIMMED);

    statusSlot.getStyleClass().removeAll("status-correct", "status-wrong");
    statusSlot.getChildren().clear();
    if (currentState == State.CORRECT) {
      statusSlot.getStyleClass().add("status-correct");
      statusSlot.getChildren().add(Icons.of(Icons.CHECK));
      if (prev != State.CORRECT && getScene() != null) FxAnimations.pulse(this);
    } else if (currentState == State.WRONG) {
      statusSlot.getStyleClass().add("status-wrong");
      statusSlot.getChildren().add(Icons.of(Icons.CLOSE));
      if (prev != State.WRONG && getScene() != null) FxAnimations.shake(this);
    }
  }

  private void refreshAccessibleText() {
    String name = Objects.toString(titleLabel.getText(), "");
    if (subLabel.isManaged()) name += ". " + subLabel.getText();
    String stateKey =
        switch (currentState) {
          case SELECTED -> "tile.selected";
          case CORRECT -> "tile.correct";
          case WRONG -> "tile.wrong";
          default -> null;
        };
    if (stateKey != null) name += ". " + DeskI18n.get(stateKey);
    // Keep an explicit accessible name supplied by the app; only replace our own default.
    if (!accessibleTextProperty().isBound() && (getAccessibleText() == null
        || Objects.equals(getAccessibleText(), defaultAccessibleText))) {
      setAccessibleText(name);
    }
    defaultAccessibleText = name;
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
