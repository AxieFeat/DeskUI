package desk.ui;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Framed numeric/text answer input matching Desk UI's layered shell, with non-destructive
 * read-only locking and immediate correct/wrong visual states.
 */
public final class AnswerInputField extends HBox {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");

  private final TextField input = new TextField();

  public AnswerInputField(String prompt, int maxDigits) {
    super(8);
    getStyleClass().add("answer-field");
    setAlignment(Pos.CENTER_LEFT);
    input.setPromptText(prompt);
    input.setTextFormatter(
        new TextFormatter<>(
            c -> c.getControlNewText().matches("[0-9]{0," + maxDigits + "}") ? c : null));
    HBox.setHgrow(input, Priority.ALWAYS);
    getChildren().add(input);

    input
        .focusedProperty()
        .addListener((o, a, focused) -> pseudoClassStateChanged(FOCUS_WITHIN, focused));
  }

  public TextField getTextField() {
    return input;
  }

  public String getText() {
    return input.getText();
  }

  public void clear() {
    input.clear();
    setResultState(null);
    setLocked(false);
  }

  /** Pass {@code true} for correct, {@code false} for wrong, or {@code null} for neutral. */
  public void setResultState(Boolean correct) {
    pseudoClassStateChanged(CORRECT, Boolean.TRUE.equals(correct));
    pseudoClassStateChanged(WRONG, Boolean.FALSE.equals(correct));
  }

  public void setLocked(boolean locked) {
    input.setEditable(!locked);
    if (locked) pseudoClassStateChanged(FOCUS_WITHIN, false);
  }

  public void focusInput() {
    input.requestFocus();
    input.positionCaret(input.getText().length());
  }
}
