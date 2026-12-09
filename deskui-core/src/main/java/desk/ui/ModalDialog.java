package desk.ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Callback;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Scene-embedded modal dialog with layered double-frame card, soft veil, focus trap,
 * Escape/backdrop dismissal and built-in confirmation / validated form helpers.
 *
 * <p>Requires the owner {@link javafx.scene.Scene}'s root to be a {@link StackPane}
 * (such as {@link WorkspaceShell}).
 */
public final class ModalDialog<R> {
  public record FieldSpec(
      String key, String label, String initialValue, int maxLength, Function<String, String> validator) {
    public static FieldSpec required(String key, String label, String initialValue, int maxLength) {
      return new FieldSpec(
          key,
          label,
          initialValue == null ? "" : initialValue,
          maxLength,
          value -> {
            int len = value.strip().length();
            return (len == 0 || len > maxLength)
                ? label + " — от 1 до " + maxLength + " знаков."
                : null;
          });
    }

    public static FieldSpec optional(String key, String label, String initialValue, int maxLength) {
      return new FieldSpec(
          key,
          label,
          initialValue == null ? "" : initialValue,
          maxLength,
          value -> value.strip().length() > maxLength ? label + " — не более " + maxLength + " знаков." : null);
    }
  }

  private static final Duration TRANSITION_TIME = Duration.millis(145);
  private final Window owner;
  private final StackPane host;
  private final FramedDialogPane pane = new FramedDialogPane(this::finish);
  private final Region backdrop = new Region();
  private final StackPane overlay = new StackPane(backdrop, pane);
  private Callback<ButtonType, R> converter;
  private R result;
  private ParallelTransition animation;
  private boolean closing;
  private Node previousFocus;

  private final ChangeListener<Node> focusGuard =
      (observable, previous, current) -> {
        if (isTop() && !inside(current)) Platform.runLater(this::restoreModalFocus);
      };

  private final EventHandler<KeyEvent> keyGuard =
      e -> {
        if (!isTop()) return;
        if (!(e.getTarget() instanceof Node node)
            || !inside(node)
            || e.getCode() == KeyCode.F5
            || (e.getCode() == KeyCode.K && e.isShortcutDown())) {
          e.consume();
        }
      };

  private final EventHandler<WindowEvent> hidden = e -> detach();

  public ModalDialog(Window owner, String title) {
    this.owner = owner;
    var ownerScene = owner.getScene();
    if (!(ownerScene.getRoot() instanceof StackPane rootStack)) {
      throw new IllegalStateException("ModalDialog requires a StackPane scene root (e.g. WorkspaceShell).");
    }
    this.host = rootStack;
    double clientWidth = ownerScene.getWidth();
    overlay.setId("dialogOverlay");
    overlay.setMinSize(0, 0);
    overlay.getStyleClass().add("dialog-overlay");
    backdrop.setId("dialogBackdrop");
    backdrop.getStyleClass().add("modal-veil");
    backdrop.setOnMousePressed(
        e -> {
          e.consume();
          close();
        });
    pane.setId("dialogCard");
    pane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
    double width = Math.min(680, Math.max(0, clientWidth - 72));
    if (!host.getChildren().isEmpty()
        && host.getChildren().getLast().lookup("#dialogCard") instanceof DialogPane parent) {
      width = Math.min(clientWidth - 24, Math.max(width, parent.getWidth() + 32));
      pane.setMinHeight(parent.getHeight() + 24);
      pane.setPrefHeight(Region.USE_COMPUTED_SIZE);
    }
    pane.setPrefWidth(width);
    pane.setTitle(title);
    overlay.addEventHandler(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.ESCAPE && !e.isConsumed()) {
            e.consume();
            close();
          }
        });
    overlay.setOpacity(0);
    pane.setScaleX(.98);
    pane.setScaleY(.98);
  }

  public DialogPane getDialogPane() {
    return pane;
  }

  public void setContent(Node content) {
    pane.setFormContent(content);
  }

  public boolean isShowing() {
    return overlay.getParent() == host && !closing;
  }

  public void setResultConverter(Callback<ButtonType, R> converter) {
    this.converter = converter;
  }

  public Optional<R> showAndWait() {
    previousFocus = owner.getScene().getFocusOwner();
    host.getChildren().add(overlay);
    owner.getScene().focusOwnerProperty().addListener(focusGuard);
    owner.getScene().addEventFilter(KeyEvent.KEY_PRESSED, keyGuard);
    owner.addEventHandler(WindowEvent.WINDOW_HIDDEN, hidden);
    pane.setFocusTraversable(true);
    pane.requestFocus();
    Platform.runLater(
        () -> {
          if (isTop()) pane.requestFocus();
        });
    animate(true);
    Platform.enterNestedEventLoop(this);
    return Optional.ofNullable(result);
  }

  public void close() {
    finish(ButtonType.CANCEL);
  }

  public static boolean confirm(Window owner, String title, String message, String confirmLabel, boolean danger) {
    var dialog = new ModalDialog<ButtonType>(owner, title);
    var pane = dialog.getDialogPane();
    pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
    ((Button) pane.lookupButton(ButtonType.CANCEL)).setText("Отмена");
    var okButton = (Button) pane.lookupButton(ButtonType.OK);
    okButton.setText(confirmLabel);
    if (danger) okButton.getStyleClass().add("danger");
    var description = Ui.label(message, "page-description");
    description.getStyleClass().add("dialog-fields");
    description.setWrapText(true);
    dialog.setContent(description);
    dialog.setResultConverter(button -> button);
    return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
  }

  public static Optional<Map<String, String>> form(
      Window owner, String title, String submitText, List<FieldSpec> specs) {
    var dialog = new ModalDialog<Map<String, String>>(owner, title);
    var ok = new ButtonType(submitText, ButtonBar.ButtonData.OK_DONE);
    var pane = dialog.getDialogPane();
    pane.getButtonTypes().addAll(ok, ButtonType.CANCEL);
    var submit = (Button) pane.lookupButton(ok);
    submit.setId("confirm");
    ((Button) pane.lookupButton(ButtonType.CANCEL)).setText("Отмена");

    var form = new VBox(16);
    form.getStyleClass().add("dialog-fields");
    var inputs = new LinkedHashMap<FieldSpec, TextField>();
    boolean allEmpty = true;
    for (var spec : specs) {
      var field = new TextField(spec.initialValue() == null ? "" : spec.initialValue());
      if (!field.getText().isEmpty()) allEmpty = false;
      field.setId(spec.key());
      field.setMaxWidth(Double.MAX_VALUE);
      field.setAccessibleText(spec.label());
      var label = Ui.label(spec.label(), "form-label");
      label.setLabelFor(field);
      form.getChildren().add(new VBox(7, label, field));
      inputs.put(spec, field);
    }

    var hint = Ui.label("", "form-error");
    hint.setWrapText(true);
    hint.managedProperty().bind(hint.visibleProperty());
    form.getChildren().add(hint);

    Runnable validate =
        () -> {
          String error = null;
          for (var entry : inputs.entrySet()) {
            var validator = entry.getKey().validator();
            if (validator != null) {
              error = validator.apply(entry.getValue().getText());
              if (error != null && !error.isEmpty()) break;
            }
          }
          boolean hasError = error != null && !error.isEmpty();
          hint.setText(hasError ? error : "");
          hint.setVisible(hasError);
          submit.setDisable(hasError);
        };
    inputs.values().forEach(f -> f.textProperty().addListener((o, a, b) -> validate.run()));
    validate.run();
    if (allEmpty) hint.setVisible(false);

    dialog.setContent(form);
    dialog.setResultConverter(
        button -> {
          if (button != ok) return null;
          var values = new LinkedHashMap<String, String>();
          inputs.forEach((spec, field) -> values.put(spec.key(), field.getText().strip()));
          return values;
        });
    return dialog.showAndWait();
  }

  private void restoreModalFocus() {
    if (isTop() && !inside(owner.getScene().getFocusOwner())) pane.requestFocus();
  }

  private boolean isTop() {
    return overlay.getParent() == host && host.getChildren().getLast() == overlay;
  }

  private boolean inside(Node node) {
    for (Node current = node; current != null; current = current.getParent()) {
      if (current == overlay) return true;
    }
    return false;
  }

  private void detach() {
    if (overlay.getParent() != host) return;
    if (animation != null) animation.stop();
    owner.getScene().focusOwnerProperty().removeListener(focusGuard);
    owner.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, keyGuard);
    owner.removeEventHandler(WindowEvent.WINDOW_HIDDEN, hidden);
    host.getChildren().remove(overlay);
    if (previousFocus != null && previousFocus.getScene() == owner.getScene()) {
      previousFocus.requestFocus();
    }
    Platform.exitNestedEventLoop(this, null);
  }

  private void finish(ButtonType button) {
    if (closing || !isTop()) return;
    closing = true;
    result = converter == null ? null : converter.call(button);
    pane.setMouseTransparent(true);
    animate(false);
  }

  private void animate(boolean showing) {
    if (animation != null) animation.stop();
    var fade = new FadeTransition(TRANSITION_TIME, overlay);
    fade.setToValue(showing ? 1 : 0);
    var scale = new ScaleTransition(TRANSITION_TIME, pane);
    scale.setToX(showing ? 1 : .98);
    scale.setToY(showing ? 1 : .98);
    animation = new ParallelTransition(fade, scale);
    if (!showing) animation.setOnFinished(e -> detach());
    animation.play();
  }

  private static final class FramedDialogPane extends DialogPane {
    private final Consumer<ButtonType> finish;
    private final VBox body = new VBox(16);
    private final Label title = Ui.label("", "dialog-title");

    FramedDialogPane(Consumer<ButtonType> finish) {
      this.finish = finish;
      body.getStyleClass().add("dialog-body");
      title.setWrapText(true);
      body.getChildren().add(title);
      setContent(body);
    }

    void setTitle(String value) {
      title.setText(value);
    }

    void setFormContent(Node content) {
      body.getChildren().setAll(title, content);
    }

    @Override
    protected Node createButton(ButtonType type) {
      var button = (Button) super.createButton(type);
      button
          .getStyleClass()
          .add(type.getButtonData().isCancelButton() ? "dialog-cancel" : "dialog-confirm");
      button.setOnAction(e -> finish.accept(type));
      return button;
    }

    @Override
    protected Node createButtonBar() {
      var actions = new HBox(8);
      actions.setAlignment(Pos.CENTER_LEFT);
      actions.getStyleClass().add("dialog-actions");
      Runnable update =
          () -> {
            var buttons = new ArrayList<Node>();
            getButtonTypes().stream()
                .filter(type -> type.getButtonData().isCancelButton())
                .map(this::lookupButton)
                .forEach(buttons::add);
            buttons.add(Ui.spacer());
            getButtonTypes().stream()
                .filter(type -> !type.getButtonData().isCancelButton())
                .map(this::lookupButton)
                .forEach(buttons::add);
            actions.getChildren().setAll(buttons);
          };
      getButtonTypes().addListener((ListChangeListener<ButtonType>) change -> update.run());
      update.run();
      return actions;
    }
  }
}
