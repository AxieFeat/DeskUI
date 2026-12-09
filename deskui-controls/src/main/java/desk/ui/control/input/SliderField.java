package desk.ui.control.input;

import desk.ui.core.Ui;
import javafx.beans.property.DoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.DoubleFunction;

/**
 * Labeled slider control with a live formatted value badge in the header row.
 */
public final class SliderField extends VBox {
  private final Slider slider;
  private final Label valueLabel;

  public SliderField(
      String title, double min, double max, double initial, DoubleFunction<String> formatter) {
    super(6);
    getStyleClass().add("slider-field");
    slider = new Slider(min, max, initial);
    DoubleFunction<String> fmt =
        formatter != null ? formatter : v -> Long.toString(Math.round(v));
    valueLabel = Ui.label(fmt.apply(initial), "strong", "muted");
    slider.valueProperty().addListener((o, prev, next) -> valueLabel.setText(fmt.apply(next.doubleValue())));
    var header = new HBox(8, Ui.label(title, "form-field-label"), Ui.spacer(), valueLabel);
    header.setAlignment(Pos.CENTER_LEFT);
    getChildren().addAll(header, slider);
  }

  public Slider getSlider() {
    return slider;
  }

  public DoubleProperty valueProperty() {
    return slider.valueProperty();
  }
}
