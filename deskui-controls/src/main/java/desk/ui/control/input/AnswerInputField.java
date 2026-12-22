package desk.ui.control.input;

import desk.ui.util.FxAnimations;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Skin;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.skin.TextFieldSkin;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.shape.Path;
import javafx.scene.text.Text;

import java.util.regex.Pattern;

/**
 * Framed verification / answer / PIN input matching DeskUI's double-frame shell, supporting
 * numeric or custom pattern filtering, read-only locking, and immediate correct/wrong states
 * with theme-aware micro-animations.
 */
public final class AnswerInputField extends HBox {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass LOCKED = PseudoClass.getPseudoClass("locked");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");

  private final TextField input =
      new TextField() {
        @Override
        protected Skin<?> createDefaultSkin() {
          return new CenteredPromptTextFieldSkin(this);
        }
      };
  private Runnable onSubmit = () -> {};

  public AnswerInputField(String prompt, int maxDigits) {
    this(prompt, maxDigits, Pattern.compile("[0-9]{0," + Math.max(1, maxDigits) + "}"));
  }

  public AnswerInputField(String prompt, int maxLength, Pattern allowedPattern) {
    super(8);
    int limit = Math.max(1, maxLength);
    getStyleClass().add("answer-field");
    setAlignment(Pos.CENTER_LEFT);
    input.setPromptText(prompt);
    input.setTextFormatter(
        new TextFormatter<>(
            change -> {
              String next = change.getControlNewText();
              boolean valid = next.length() <= limit
                  && (allowedPattern == null || allowedPattern.matcher(next).matches());
              return valid ? change : null;
            }));
    input.setOnAction(e -> {
      if (!isLocked() && onSubmit != null) onSubmit.run();
    });
    HBox.setHgrow(input, Priority.ALWAYS);
    getChildren().add(input);

    input
        .focusedProperty()
        .addListener((o, a, focused) -> pseudoClassStateChanged(FOCUS_WITHIN, focused && !isLocked()));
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

  /** Appends input at the end, irrespective of selection. */
  public void appendInput(String text) {
    if (!isLocked() && text != null && !text.isEmpty()) input.appendText(text);
  }

  /** Removes the final character, irrespective of selection. */
  public void backspace() {
    int length = input.getLength();
    if (!isLocked() && length > 0) input.deleteText(length - 1, length);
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
    input.setFocusTraversable(!locked);
    pseudoClassStateChanged(LOCKED, locked);
    pseudoClassStateChanged(FOCUS_WITHIN, !locked && input.isFocused());
  }

  public boolean isLocked() {
    return !input.isEditable();
  }

  public void focusInput() {
    input.requestFocus();
    input.positionCaret(input.getText().length());
  }

  /**
   * Fixes OpenJFX {@link TextFieldSkin}'s centered-prompt caret bug where {@code promptNode} is
   * centered on empty text without updating {@code textTranslateX}, leaving {@code caretPath} at X=0
   * initially or stranded in the middle of the prompt text after deleting characters.
   */
  private static final class CenteredPromptTextFieldSkin extends TextFieldSkin {
    CenteredPromptTextFieldSkin(TextField control) {
      super(control);
      control
          .textProperty()
          .addListener(
              (obs, oldText, newText) -> {
                control.requestLayout();
                syncCaretWithPrompt();
              });
      control
          .promptTextProperty()
          .addListener(
              (obs, oldPrompt, newPrompt) -> {
                control.requestLayout();
                syncCaretWithPrompt();
              });
      control
          .focusedProperty()
          .addListener(
              (obs, oldFocused, newFocused) -> {
                control.requestLayout();
                syncCaretWithPrompt();
              });
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
      super.layoutChildren(x, y, w, h);
      syncCaretWithPrompt();
    }

    private void syncCaretWithPrompt() {
      TextField field = getSkinnable();
      if (field == null) return;

      Pane textGroup = null;
      for (Node child : getChildren()) {
        if (child instanceof Pane pane) {
          textGroup = pane;
          break;
        }
      }
      if (textGroup == null) return;

      Path caret = null;
      for (Node child : textGroup.getChildren()) {
        if (child instanceof Group group) {
          for (Node gc : group.getChildren()) {
            if (gc instanceof Path p) {
              caret = p;
              break;
            }
          }
        } else if (child instanceof Path p && p.getStroke() != null) {
          caret = p;
        }
      }
      if (caret == null) return;

      String currentText = field.getText();
      if ((currentText != null && !currentText.isEmpty())
          || field.getAlignment().getHpos() != javafx.geometry.HPos.CENTER) {
        caret.setTranslateX(0.0);
        return;
      }

      String promptString = field.getPromptText();
      Text promptNode = null;
      if (promptString != null && !promptString.isEmpty()) {
        for (Node child : textGroup.getChildren()) {
          if (child instanceof Text text
              && text.isVisible()
              && promptString.equals(text.getText())) {
            promptNode = text;
            break;
          }
        }
      }

      double caretOriginX = caret.getLayoutX() + caret.getLayoutBounds().getMinX();
      if (promptNode != null) {
        double targetX = Math.max(1.0, promptNode.getLayoutX() - 2.0);
        caret.setTranslateX(targetX - caretOriginX);
      } else if (textGroup.getWidth() > 0) {
        double targetX = Math.max(1.0, textGroup.getWidth() / 2.0);
        caret.setTranslateX(targetX - caretOriginX);
      }
    }
  }
}
