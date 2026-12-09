package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Multi-tag pill input: typing a label and pressing {@code Enter} or {@code ,} appends a tag;
 * pressing {@code Backspace} on empty editor removes the last tag.
 */
public final class TagInputField extends FlowPane {
  private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");

  private final ObservableList<String> tags = FXCollections.observableArrayList();
  private final TextField editor = new TextField();

  public TagInputField(String... initialTags) {
    super(6, 6);
    getStyleClass().add("tag-input-box");
    editor.getStyleClass().add("tag-inline-editor");
    editor.promptTextProperty().bind(DeskI18n.binding("input.tags.placeholder"));
    editor.setPrefColumnCount(14);

    editor
        .focusedProperty()
        .addListener((o, a, focused) -> pseudoClassStateChanged(FOCUS_WITHIN, focused));
    editor.setOnAction(e -> commitCurrentText());
    editor.addEventFilter(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.COMMA) {
            commitCurrentText();
            e.consume();
          } else if (e.getCode() == KeyCode.BACK_SPACE
              && editor.getText().isEmpty()
              && !tags.isEmpty()) {
            tags.removeLast();
            e.consume();
          }
        });
    setOnMouseClicked(e -> editor.requestFocus());

    tags.addListener((ListChangeListener<String>) change -> rebuildPills());
    if (initialTags != null && initialTags.length > 0) {
      for (String t : initialTags) addTag(t);
    } else {
      rebuildPills();
    }
  }

  public void addTag(String raw) {
    if (raw == null) return;
    String cleaned = raw.replace(",", "").strip();
    if (!cleaned.isEmpty()
        && tags.stream().noneMatch(existing -> existing.equalsIgnoreCase(cleaned))) {
      tags.add(cleaned);
    }
  }

  public void removeTag(String tag) {
    tags.remove(tag);
  }

  public ObservableList<String> getTags() {
    return tags;
  }

  private void commitCurrentText() {
    String text = editor.getText();
    if (text != null && !text.isBlank()) {
      addTag(text);
      editor.clear();
    }
  }

  private void rebuildPills() {
    getChildren().clear();
    for (String tag : List.copyOf(tags)) {
      var removeBtn = Ui.button("", () -> removeTag(tag));
      removeBtn.setGraphic(Icons.of(Icons.CLOSE));
      removeBtn.getStyleClass().add("tag-pill-remove");
      removeBtn.setFocusTraversable(false);
      var pill = new HBox(4, Ui.label(tag, "tag-pill-text"), removeBtn);
      pill.setAlignment(Pos.CENTER_LEFT);
      pill.getStyleClass().add("tag-pill");
      getChildren().add(pill);
    }
    getChildren().add(editor);
  }
}
