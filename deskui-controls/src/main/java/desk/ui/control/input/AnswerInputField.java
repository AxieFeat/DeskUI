package desk.ui.control.input;

import desk.ui.util.FxAnimations;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.regex.Pattern;

/**
 * Framed verification / answer / PIN input matching DeskUI's double-frame shell, supporting
 * numeric or custom pattern filtering, read-only locking, and immediate correct/wrong states
 * with theme-aware micro-animations.
 */
public final class AnswerInputField extends HBox {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");

  private final TextField input = new TextField();
  private final int maxLength;
  private Runnable onSubmit = () -> {};

  public AnswerInputField(String prompt, int maxDigits) {
    this(prompt, maxDigits, Pattern.compile("[0-9]{0," + Math.max(1, maxDigits) + "}"));
  }

  public AnswerInputField(String prompt, int maxLength, Pattern allowedPattern) {
    super(8);
    this.maxLength = Math.max(1, maxLength);
    getStyleClass().add("answer-field");
    setAlignment(Pos.CENTER_LEFT);
    input.setPromptText(prompt);
    if (allowedPattern != null) {
      input.setTextFormatter(
          new TextFormatter<>(
              c -> allowedPattern.matcher(c.getControlNewText()).matches() ? c : null));
    }
    input.setOnAction(e -> {
      if (!isLocked() && onSubmit != null) onSubmit.run();
    });
    HBox.setHgrow(input, Priority.ALWAYS);
    getChildren().add(input);

    input
        .focusedProperty()
        .addListener((o, a, focused) -> pseudoClassStateChanged(FOCUS_WITHIN, focused));
  }

  public AnswerInputField setOnSubmit(Runnable onSubmit) {
    this.onSubmit = onSubmit == null ? () -> {} : onSubmit;
    return this;
  }

  public TextField getTextField() {
    return input;
  }

  public String getText() {
    return input.getText();
  }

  public void setText(String text) {
    input.setText(text == null ? "" : text);
  }

  public void appendInput(String text) {
    if (isLocked() || text == null || text.isEmpty()) return;
    String candidate = input.getText() + text;
    if (candidate.length() <= maxLength) {
      input.setText(candidate);
      input.positionCaret(input.getText().length());
    }
  }

  public void backspace() {
    if (isLocked()) return;
    String current = input.getText();
    if (!current.isEmpty()) {
      input.setText(current.substring(0, current.length() - 1));
      input.positionCaret(input.getText().length());
    }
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
    if (getScene() != null) {
      if (Boolean.TRUE.equals(correct)) FxAnimations.pulse(this);
      else if (Boolean.FALSE.equals(correct)) FxAnimations.shake(this);
    }
  }

  public void setLocked(boolean locked) {
    input.setEditable(!locked);
    if (locked) pseudoClassStateChanged(FOCUS_WITHIN, false);
  }

  public boolean isLocked() {
    return !input.isEditable();
  }

  public void focusInput() {
    input.requestFocus();
    input.positionCaret(input.getText().length());
  }
}
