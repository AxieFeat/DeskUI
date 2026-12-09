package desk.ui.control.display;

import desk.ui.core.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Vertical chronological event feed with semantic colored markers and connecting rails.
 */
public final class TimelineView extends VBox {
  public enum Tone {
    ACCENT(""),
    SUCCESS("dot-success"),
    WARNING("dot-warning"),
    DANGER("dot-danger");

    final String styleClass;

    Tone(String styleClass) {
      this.styleClass = styleClass;
    }
  }

  public record Entry(String title, String detail, String timestamp, Tone tone) {}

  private final List<Entry> entries = new ArrayList<>();

  public TimelineView() {
    super(0);
    getStyleClass().add("timeline-view");
  }

  public TimelineView addEntry(String title, String detail, String timestamp, Tone tone) {
    entries.add(new Entry(title, detail, timestamp, tone == null ? Tone.ACCENT : tone));
    rebuild();
    return this;
  }

  private void rebuild() {
    getChildren().clear();
    for (int i = 0; i < entries.size(); i++) {
      Entry entry = entries.get(i);
      boolean last = i == entries.size() - 1;

      var dot = new Region();
      dot.getStyleClass().add("timeline-dot");
      if (!entry.tone().styleClass.isEmpty()) {
        dot.getStyleClass().add(entry.tone().styleClass);
      }
      var markerCol = new VBox(0, dot);
      markerCol.setAlignment(Pos.TOP_CENTER);
      markerCol.setPadding(new Insets(4, 0, 0, 0));
      if (!last) {
        var rail = new Region();
        rail.getStyleClass().add("timeline-rail");
        rail.setMinHeight(26);
        VBox.setVgrow(rail, Priority.ALWAYS);
        markerCol.getChildren().add(rail);
      }

      var header = new HBox(10, Ui.label(entry.title(), "strong"), Ui.spacer());
      if (entry.timestamp() != null && !entry.timestamp().isBlank()) {
        header.getChildren().add(Ui.label(entry.timestamp(), "muted"));
      }
      header.setAlignment(Pos.CENTER_LEFT);

      var textCol = new VBox(3, header);
      if (entry.detail() != null && !entry.detail().isBlank()) {
        textCol.getChildren().add(Ui.muted(entry.detail()));
      }
      textCol.setPadding(new Insets(0, 0, last ? 0 : 16, 0));
      HBox.setHgrow(textCol, Priority.ALWAYS);

      var row = new HBox(14, markerCol, textCol);
      getChildren().add(row);
    }
  }
}
