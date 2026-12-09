package desk.ui.control.input;

import desk.ui.core.Ui;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.VBox;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Structured form field wrapper providing a title label, optional helper description,
 * live validation error message, and {@code :invalid} pseudo-class toggling.
 */
public final class FormField<C extends Node> extends VBox {
  private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final C control;
  private final Label titleLabel;
  private final Label helperLabel;
  private final Label errorLabel;
  private Supplier<String> valueExtractor = () -> "";
  private Function<String, String> validator;

  public FormField(String labelText, C control) {
    this(labelText, control, null);
  }

  public FormField(String labelText, C control, String helperText) {
    super(6);
    this.control = control;
    getStyleClass().add("form-field");

    titleLabel = Ui.label(labelText, "form-field-label");
    titleLabel.setLabelFor(control);

    helperLabel = Ui.label(helperText == null ? "" : helperText, "form-field-helper");
    helperLabel.setWrapText(true);
    boolean hasHelper = helperText != null && !helperText.isBlank();
    helperLabel.setVisible(hasHelper);
    helperLabel.setManaged(hasHelper);

    errorLabel = Ui.label("", "form-field-error");
    errorLabel.setWrapText(true);
    errorLabel.setVisible(false);
    errorLabel.managedProperty().bind(errorLabel.visibleProperty());

    getChildren().addAll(titleLabel, control, helperLabel, errorLabel);

    if (control instanceof TextInputControl textInput) {
      valueExtractor = textInput::getText;
      textInput
          .textProperty()
          .addListener(
              (o, prev, next) -> {
                if (errorLabel.isVisible()) validate();
              });
      textInput
          .focusedProperty()
          .addListener(
              (o, wasFocused, isFocused) -> {
                if (!isFocused && validator != null) validate();
              });
    }
  }

  public FormField<C> withValidator(
      Supplier<String> extractor, Function<String, String> validator) {
    if (extractor != null) this.valueExtractor = extractor;
    this.validator = validator;
    return this;
  }

  public FormField<C> withValidator(Function<String, String> validator) {
    this.validator = validator;
    return this;
  }

  public C getControl() {
    return control;
  }

  public boolean validate() {
    if (validator == null) {
      setError(null);
      return true;
    }
    String error = validator.apply(valueExtractor.get());
    setError(error);
    return error == null || error.isBlank();
  }

  public void setError(String message) {
    boolean hasError = message != null && !message.isBlank();
    errorLabel.setText(hasError ? message : "");
    errorLabel.setVisible(hasError);
    control.pseudoClassStateChanged(INVALID, hasError);
  }
}
