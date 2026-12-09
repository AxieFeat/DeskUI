package desk.ui.control;

import desk.ui.icon.Icons;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.FlowPane;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Flow container of pill-shaped filter chips supporting either single-choice or multi-choice
 * filtering with automatic checkmark indicator.
 */
public final class ChipGroup<T> extends FlowPane {
  private final boolean multiSelect;
  private final Map<T, ToggleButton> chips = new LinkedHashMap<>();
  private final ObservableSet<T> selectedValues =
      FXCollections.observableSet(new LinkedHashSet<>());
  private Consumer<Set<T>> onSelectionChange = s -> {};
  private boolean updating;

  public ChipGroup(boolean multiSelect) {
    super(8, 8);
    this.multiSelect = multiSelect;
    getStyleClass().add("chip-group");
    selectedValues.addListener(
        (SetChangeListener<T>) change -> {
          if (!updating) {
            onSelectionChange.accept(Set.copyOf(selectedValues));
          }
        });
  }

  public ChipGroup<T> addChip(T value, String label, boolean initiallySelected) {
    var chip = new ToggleButton(label);
    chip.getStyleClass().remove("toggle-button");
    chip.getStyleClass().add("filter-chip");
    chip.setGraphicTextGap(6);
    chip.selectedProperty()
        .addListener(
            (o, prev, selected) -> {
              chip.setGraphic(selected ? Icons.of(Icons.CHECK, 0.78) : null);
              if (updating) return;
              updating = true;
              try {
                if (selected) {
                  if (!multiSelect) {
                    chips.forEach(
                        (k, other) -> {
                          if (other != chip) other.setSelected(false);
                        });
                    selectedValues.clear();
                  }
                  selectedValues.add(value);
                } else {
                  if (!multiSelect && selectedValues.size() == 1 && selectedValues.contains(value)) {
                    // Keep at least one active in single-select mode
                    chip.setSelected(true);
                  } else {
                    selectedValues.remove(value);
                  }
                }
              } finally {
                updating = false;
              }
              onSelectionChange.accept(Set.copyOf(selectedValues));
            });
    chips.put(value, chip);
    getChildren().add(chip);
    if (initiallySelected) {
      chip.setSelected(true);
    }
    return this;
  }

  public ObservableSet<T> getSelectedValues() {
    return selectedValues;
  }

  public List<T> selectedList() {
    return chips.keySet().stream().filter(selectedValues::contains).toList();
  }

  public ChipGroup<T> setOnSelectionChange(Consumer<Set<T>> listener) {
    this.onSelectionChange = listener == null ? s -> {} : listener;
    return this;
  }
}
