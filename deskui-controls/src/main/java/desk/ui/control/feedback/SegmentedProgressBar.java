package desk.ui.control.feedback;

import desk.ui.control.display.StatusChip;
import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Step-by-step segmented progress bar displaying active/completed step pills alongside optional
 * live counts of correct and incorrect answers.
 */
public final class SegmentedProgressBar extends VBox {
  public enum StepState {
    PENDING,
    CURRENT,
    CORRECT,
    WRONG
  }

  public enum LabelMode {
    QUESTIONS("progress.question_of"),
    STEPS("progress.step_of");

    final String i18nKey;

    LabelMode(String i18nKey) {
      this.i18nKey = i18nKey;
    }
  }

  private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");

  private final Label headingLabel = Ui.label("", "quiz-progress-title");
  private final StatusChip correctChip = new StatusChip("", StatusChip.Tone.SUCCESS);
  private final StatusChip wrongChip = new StatusChip("", StatusChip.Tone.DANGER);
  private final HBox track = new HBox(4);
  private final List<Region> steps = new ArrayList<>();
  private LabelMode labelMode = LabelMode.QUESTIONS;
  private int lastActiveIndex;
  private List<StepState> lastStates = List.of();

  public SegmentedProgressBar(int totalSteps) {
    this(totalSteps, LabelMode.QUESTIONS);
  }

  public SegmentedProgressBar(int totalSteps, LabelMode mode) {
    super(10);
    this.labelMode = mode == null ? LabelMode.QUESTIONS : mode;
    getStyleClass().add("quiz-progress");
    track.getStyleClass().add("quiz-progress-track");
    track.setAlignment(Pos.CENTER_LEFT);

    var header = new HBox(8, headingLabel, Ui.spacer(), correctChip, wrongChip);
    header.setAlignment(Pos.CENTER_LEFT);
    getChildren().addAll(header, track);

    DeskI18n.localeProperty().addListener((o, a, b) -> update(lastActiveIndex, lastStates));
    reset(totalSteps);
  }

  public SegmentedProgressBar setCountersVisible(boolean visible) {
    correctChip.setVisible(visible);
    correctChip.setManaged(visible);
    wrongChip.setVisible(visible);
    wrongChip.setManaged(visible);
    return this;
  }

  public void reset(int totalSteps) {
    track.getChildren().clear();
    steps.clear();
    int count = Math.max(1, totalSteps);
    for (int i = 0; i < count; i++) {
      var cell = new Region();
      cell.getStyleClass().add("quiz-progress-step");
      cell.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(cell, Priority.ALWAYS);
      steps.add(cell);
      track.getChildren().add(cell);
    }
    update(0, List.of());
  }

  public void update(int activeIndex, List<StepState> states) {
    this.lastActiveIndex = activeIndex;
    this.lastStates = states == null ? List.of() : List.copyOf(states);

    int total = steps.size();
    int correct = 0;
    int wrong = 0;
    for (int i = 0; i < total; i++) {
      StepState state = i < lastStates.size() ? lastStates.get(i) : StepState.PENDING;
      if (state == StepState.PENDING && i == activeIndex) state = StepState.CURRENT;
      if (state == StepState.CORRECT) correct++;
      else if (state == StepState.WRONG) wrong++;

      var cell = steps.get(i);
      cell.pseudoClassStateChanged(CURRENT, state == StepState.CURRENT);
      cell.pseudoClassStateChanged(CORRECT, state == StepState.CORRECT);
      cell.pseudoClassStateChanged(WRONG, state == StepState.WRONG);
    }
    int shownStep = Math.min(total, Math.max(1, activeIndex + 1));
    headingLabel.setText(DeskI18n.format(labelMode.i18nKey, shownStep, total));
    correctChip.setText(DeskI18n.format("progress.correct", correct));
    wrongChip.setText(DeskI18n.format("progress.wrong", wrong));
  }
}
