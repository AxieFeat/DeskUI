package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Compact numeric stepper control with {@code -} and {@code +} buttons, keyboard arrow support,
 * and automatic clamping within {@code [min..max]}.
 */
public final class NumberSpinnerField extends HBox {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");

  private final IntegerProperty value = new SimpleIntegerProperty();
  private final int min;
  private final int max;
  private final int step;
  private final TextField editor = new TextField();
  private final Button decrementBtn;
  private final Button incrementBtn;
  private boolean syncing;

  public NumberSpinnerField(int initial, int min, int max, int step) {
    super(4);
    this.min = min;
    this.max = Math.max(min, max);
    this.step = Math.max(1, step);

    getStyleClass().add("input-group");
    setAlignment(Pos.CENTER_LEFT);

    editor.setAlignment(Pos.CENTER);
    editor.setPrefColumnCount(4);
    HBox.setHgrow(editor, Priority.ALWAYS);

    decrementBtn = Ui.button("", () -> stepBy(-this.step));
    decrementBtn.setGraphic(Icons.of(Icons.MINUS, 0.8));
    decrementBtn.getStyleClass().add("spinner-step-btn");
    decrementBtn.setFocusTraversable(false);

    incrementBtn = Ui.button("", () -> stepBy(this.step));
    incrementBtn.setGraphic(Icons.of(Icons.ADD, 0.8));
    incrementBtn.getStyleClass().add("spinner-step-btn");
    incrementBtn.setFocusTraversable(false);

    editor.focusedProperty().addListener((o, wasFocused, isFocused) -> {
      pseudoClassStateChanged(FOCUS_WITHIN, isFocused);
      if (!isFocused) commitEditor();
    });
    editor.setOnAction(e -> commitEditor());
    editor.addEventFilter(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.UP) {
            stepBy(this.step);
            e.consume();
          } else if (e.getCode() == KeyCode.DOWN) {
            stepBy(-this.step);
            e.consume();
          }
        });

    value.addListener(
        (o, prev, next) -> {
          int clamped = Math.clamp(next.intValue(), this.min, this.max);
          if (clamped != next.intValue()) {
            value.set(clamped);
            return;
          }
          syncEditorAndButtons();
        });

    getChildren().addAll(decrementBtn, editor, incrementBtn);
    value.set(Math.clamp(initial, this.min, this.max));
    syncEditorAndButtons();
  }

  public void stepBy(int delta) {
    commitEditor();
    setValue(Math.clamp(value.get() + delta, min, max));
  }

  private void commitEditor() {
    if (syncing) return;
    try {
      int parsed = Integer.parseInt(editor.getText().strip());
      setValue(Math.clamp(parsed, min, max));
    } catch (NumberFormatException ignored) {
      syncEditorAndButtons();
    }
  }

  private void syncEditorAndButtons() {
    syncing = true;
    editor.setText(Integer.toString(value.get()));
    decrementBtn.setDisable(value.get() <= min);
    incrementBtn.setDisable(value.get() >= max);
    syncing = false;
  }

  public IntegerProperty valueProperty() {
    return value;
  }

  public int getValue() {
    return value.get();
  }

  public void setValue(int newValue) {
    value.set(Math.clamp(newValue, min, max));
  }
}
