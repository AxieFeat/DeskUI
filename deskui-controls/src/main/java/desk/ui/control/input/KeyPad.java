package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.function.Consumer;

/**
 * Universal 3 × 4 on-screen numeric keypad with backspace and submit keys — ideal for touch
 * kiosks, PIN entry, POS terminals, and kid-friendly math practice without keyboard hunting.
 */
public final class KeyPad extends GridPane {
  private Consumer<String> onDigit = d -> {};
  private Runnable onBackspace = () -> {};
  private Runnable onSubmit = () -> {};

  public KeyPad() {
    getStyleClass().add("keypad-grid");
    setHgap(8);
    setVgap(8);
    for (int col = 0; col < 3; col++) {
      var cc = new ColumnConstraints();
      cc.setPercentWidth(100.0 / 3.0);
      cc.setHgrow(Priority.ALWAYS);
      getColumnConstraints().add(cc);
    }

    int digit = 1;
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        String text = Integer.toString(digit++);
        add(createKey(text, () -> onDigit.accept(text)), col, row);
      }
    }

    var backBtn = createIconKey(Icons.BACKSPACE, "input.keypad.backspace", () -> onBackspace.run());
    backBtn.getStyleClass().add("subtle-button");

    var zeroBtn = createKey("0", () -> onDigit.accept("0"));

    var okBtn = createIconKey(Icons.CHECK, "input.keypad.submit", () -> onSubmit.run());
    okBtn.getStyleClass().add("primary");

    add(backBtn, 0, 3);
    add(zeroBtn, 1, 3);
    add(okBtn, 2, 3);
  }

  /** Wires this keypad directly to an {@link AnswerInputField} and a submit handler. */
  public static KeyPad forAnswerField(AnswerInputField field, Runnable submitAction) {
    var input = field.getTextField();
    return new KeyPad()
        .setOnDigit(digit -> {
          if (!field.isLocked()) input.replaceSelection(digit);
        })
        .setOnBackspace(() -> {
          if (!field.isLocked()) input.deletePreviousChar();
        })
        .setOnSubmit(() -> {
          if (!field.isLocked() && submitAction != null) submitAction.run();
        });
  }

  private static Button createKey(String label, Runnable action) {
    var btn = Ui.button(label, action);
    btn.getStyleClass().add("keypad-key");
    btn.setMaxWidth(Double.MAX_VALUE);
    btn.setFocusTraversable(false);
    return btn;
  }

  private static Button createIconKey(String iconPath, String labelKey, Runnable action) {
    var button = createKey("", action);
    button.setGraphic(Icons.of(iconPath));
    var label = DeskI18n.binding(labelKey);
    button.accessibleTextProperty().bind(label);
    var tooltip = new Tooltip();
    tooltip.textProperty().bind(label);
    button.setTooltip(tooltip);
    return button;
  }

  public KeyPad setOnDigit(Consumer<String> listener) {
    this.onDigit = listener == null ? d -> {} : listener;
    return this;
  }

  public KeyPad setOnBackspace(Runnable listener) {
    this.onBackspace = listener == null ? () -> {} : listener;
    return this;
  }

  public KeyPad setOnSubmit(Runnable listener) {
    this.onSubmit = listener == null ? () -> {} : listener;
    return this;
  }
}
