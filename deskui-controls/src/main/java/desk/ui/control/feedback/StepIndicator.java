package desk.ui.control.feedback;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

/**
 * Horizontal multi-step wizard stepper with numbered step badges, checkmarks on completed steps,
 * and connecting progress lines.
 */
public final class StepIndicator extends HBox {
  private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
  private static final PseudoClass COMPLETED = PseudoClass.getPseudoClass("completed");

  private final List<String> titles;
  private final IntegerProperty activeStep = new SimpleIntegerProperty(0);
  private final List<HBox> stepNodes = new ArrayList<>();
  private final List<StackPane> stepCircles = new ArrayList<>();
  private final List<Region> connectors = new ArrayList<>();

  public StepIndicator(List<String> stepTitles) {
    super(10);
    this.titles = List.copyOf(stepTitles);
    getStyleClass().add("step-indicator");
    setAlignment(Pos.CENTER_LEFT);

    for (int i = 0; i < titles.size(); i++) {
      var circle = new StackPane();
      circle.getStyleClass().add("step-circle");
      var caption = Ui.label(titles.get(i), "strong");
      var stepNode = new HBox(8, circle, caption);
      stepNode.setAlignment(Pos.CENTER_LEFT);
      stepNode.getStyleClass().add("step-node");
      final int idx = i;
      stepNode.setOnMouseClicked(e -> setActiveStep(idx));
      stepNode.setStyle("-fx-cursor: hand;");

      stepCircles.add(circle);
      stepNodes.add(stepNode);
      getChildren().add(stepNode);

      if (i < titles.size() - 1) {
        var line = new Region();
        line.getStyleClass().add("step-connector");
        HBox.setHgrow(line, Priority.ALWAYS);
        connectors.add(line);
        getChildren().add(line);
      }
    }

    activeStep.addListener((o, prev, next) -> refresh());
    refresh();
  }

  private void refresh() {
    int current = activeStep.get();
    for (int i = 0; i < stepNodes.size(); i++) {
      boolean done = i < current;
      boolean active = i == current;
      HBox node = stepNodes.get(i);
      node.pseudoClassStateChanged(COMPLETED, done);
      node.pseudoClassStateChanged(CURRENT, active);

      StackPane circle = stepCircles.get(i);
      circle.getChildren().clear();
      if (done) {
        circle.getChildren().add(Icons.of(Icons.CHECK, 0.78));
      } else {
        circle.getChildren().add(Ui.label(Integer.toString(i + 1), "step-circle-label"));
      }
    }
    for (int i = 0; i < connectors.size(); i++) {
      connectors.get(i).pseudoClassStateChanged(COMPLETED, i < current);
    }
  }

  public IntegerProperty activeStepProperty() {
    return activeStep;
  }

  public int getActiveStep() {
    return activeStep.get();
  }

  public void setActiveStep(int index) {
    activeStep.set(Math.clamp(index, 0, Math.max(0, titles.size() - 1)));
  }
}
