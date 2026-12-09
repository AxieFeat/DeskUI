package desk.ui.control.display;

import desk.ui.icon.Icons;
import javafx.scene.control.Label;

/** Compact pill badge with semantic tone variants and optional leading icon. */
public final class StatusChip extends Label {
  public enum Tone {
    DEFAULT(""),
    NEUTRAL("chip-neutral"),
    INFO("chip-info"),
    SUCCESS("chip-success"),
    WARNING("chip-warning"),
    DANGER("chip-danger");

    final String styleClass;

    Tone(String styleClass) {
      this.styleClass = styleClass;
    }
  }

  public StatusChip(String text, Tone tone) {
    this(text, tone, null);
  }

  public StatusChip(String text, Tone tone, String iconPath) {
    super(text);
    getStyleClass().add("status-chip");
    if (iconPath != null && !iconPath.isBlank()) {
      setGraphic(Icons.of(iconPath, 0.72));
      setGraphicTextGap(5);
    }
    setTone(tone);
  }

  public void setTone(Tone tone) {
    for (var t : Tone.values()) {
      if (!t.styleClass.isEmpty()) getStyleClass().remove(t.styleClass);
    }
    if (tone != null && !tone.styleClass.isEmpty()) {
      getStyleClass().add(tone.styleClass);
    }
  }
}
