package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.beans.property.StringProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Password field with an inline reveal/mask toggle button inside a seamless input group frame.
 */
public final class PasswordInputField extends HBox {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");

  private final PasswordField masked = new PasswordField();
  private final TextField revealed = new TextField();
  private final Button toggleButton;
  private boolean showingPlain;

  public PasswordInputField(String promptText) {
    super(6);
    getStyleClass().add("input-group");
    setAlignment(Pos.CENTER_LEFT);

    masked.setPromptText(promptText);
    revealed.setPromptText(promptText);
    revealed.textProperty().bindBidirectional(masked.textProperty());

    revealed.setVisible(false);
    revealed.setManaged(false);

    HBox.setHgrow(masked, Priority.ALWAYS);
    HBox.setHgrow(revealed, Priority.ALWAYS);

    toggleButton = Ui.iconButton(DeskI18n.get("input.password.show"), Icons.EYE, this::toggleVisibility);
    toggleButton.getStyleClass().add("spinner-step-btn");
    toggleButton.setFocusTraversable(false);

    masked.focusedProperty().addListener((o, a, b) -> updateFocus());
    revealed.focusedProperty().addListener((o, a, b) -> updateFocus());

    getChildren().addAll(masked, revealed, toggleButton);
  }

  public void toggleVisibility() {
    showingPlain = !showingPlain;
    masked.setVisible(!showingPlain);
    masked.setManaged(!showingPlain);
    revealed.setVisible(showingPlain);
    revealed.setManaged(showingPlain);
    toggleButton.setGraphic(Icons.of(showingPlain ? Icons.EYE_OFF : Icons.EYE));
    toggleButton.setAccessibleText(
        DeskI18n.get(showingPlain ? "input.password.hide" : "input.password.show"));
    var active = showingPlain ? revealed : masked;
    active.requestFocus();
    active.positionCaret(active.getText().length());
  }

  private void updateFocus() {
    pseudoClassStateChanged(FOCUS_WITHIN, masked.isFocused() || revealed.isFocused());
  }

  public StringProperty textProperty() {
    return masked.textProperty();
  }

  public String getText() {
    return masked.getText();
  }

  public void setText(String value) {
    masked.setText(value);
  }
}
