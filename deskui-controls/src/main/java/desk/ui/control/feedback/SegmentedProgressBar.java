package desk.ui.control.feedback;

import desk.ui.control.display.StatusChip;
import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Step-by-step progress for quizzes and wizards. The default presentation shows individual
 * results; {@link #compact(int)} shows just the current question and a single completion track.
 */
public final class SegmentedProgressBar extends VBox {
  public enum StepState {
    PENDING,
    CURRENT,
    CORRECT,
    WRONG
  }

  public enum LabelMode {
    QUESTIONS("progress.question_of", "progress.answered_of"),
    STEPS("progress.step_of", "progress.completed_of");

    final String i18nKey;
    final String completedKey;

    LabelMode(String i18nKey, String completedKey) {
      this.i18nKey = i18nKey;
      this.completedKey = completedKey;
    }
  }

  private static final PseudoClass CURRENT = PseudoClass.getPseudoClass("current");
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");
  private static final PseudoClass COMPACT = PseudoClass.getPseudoClass("compact");

  private final Label headingLabel = Ui.label("", "quiz-progress-title");
  private final LabelMode labelMode;
  private final HBox track;
  private final StatusChip correctChip;
  private final StatusChip wrongChip;
  private final ProgressBar compactTrack;
  private final List<Region> steps = new ArrayList<>();
  private final InvalidationListener localeListener = ignored -> updateLabels();

  private int totalSteps;
  private int shownStep;
  private int correct;
  private int wrong;

  public SegmentedProgressBar(int totalSteps) {
    this(totalSteps, LabelMode.QUESTIONS);
  }

  public SegmentedProgressBar(int totalSteps, LabelMode mode) {
    this(totalSteps, mode, false);
  }

  /**
   * Creates a quiet question indicator. Correct and incorrect answers advance the same track;
   * individual results and score chips are never displayed or allocated.
   */
  public static SegmentedProgressBar compact(int totalSteps) {
    return compact(totalSteps, LabelMode.QUESTIONS);
  }

  /** Like {@link #compact(int)}, with either question or step numbering. */
  public static SegmentedProgressBar compact(int totalSteps, LabelMode mode) {
    return new SegmentedProgressBar(totalSteps, mode, true);
  }

  private SegmentedProgressBar(int totalSteps, LabelMode mode, boolean compact) {
    super(10);
    labelMode = mode == null ? LabelMode.QUESTIONS : mode;
    getStyleClass().add("quiz-progress");
    pseudoClassStateChanged(COMPACT, compact);

    if (compact) {
      track = null;
      correctChip = null;
      wrongChip = null;
      compactTrack = new ProgressBar(0);
      compactTrack.getStyleClass().add("quiz-completion-track");
      compactTrack.setMinWidth(0);
      compactTrack.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(compactTrack, Priority.ALWAYS);
      headingLabel.setMinWidth(Region.USE_PREF_SIZE);
      var line = new HBox(12, headingLabel, compactTrack);
      line.setAlignment(Pos.CENTER_LEFT);
      getChildren().add(line);
    } else {
      compactTrack = null;
      track = new HBox(4);
      track.getStyleClass().add("quiz-progress-track");
      track.setAlignment(Pos.CENTER_LEFT);
      correctChip = new StatusChip("", StatusChip.Tone.SUCCESS);
      wrongChip = new StatusChip("", StatusChip.Tone.DANGER);
      var header = new HBox(8, headingLabel, Ui.spacer(), correctChip, wrongChip);
      header.setAlignment(Pos.CENTER_LEFT);
      getChildren().addAll(header, track);
    }

    DeskI18n.localeProperty().addListener(new WeakInvalidationListener(localeListener));
    reset(totalSteps);
  }

  /** Toggles score chips in the detailed presentation. Compact progress never shows score chips. */
  public SegmentedProgressBar setCountersVisible(boolean visible) {
    if (compactTrack == null) {
      correctChip.setVisible(visible);
      correctChip.setManaged(visible);
      wrongChip.setVisible(visible);
      wrongChip.setManaged(visible);
    }
    return this;
  }

  public void reset(int totalSteps) {
    this.totalSteps = Math.max(1, totalSteps);
    if (track != null) {
      track.getChildren().clear();
      steps.clear();
      for (int i = 0; i < this.totalSteps; i++) {
        var cell = new Region();
        cell.getStyleClass().add("quiz-progress-step");
        cell.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cell, Priority.ALWAYS);
        steps.add(cell);
        track.getChildren().add(cell);
      }
    }
    update(0, List.of());
  }

  public void update(int activeIndex, List<StepState> states) {
    int supplied = states == null ? 0 : Math.min(totalSteps, states.size());
    var suppliedStates = states == null ? Collections.<StepState>emptyIterator() : states.iterator();
    correct = 0;
    wrong = 0;
    // The compact track only needs submitted states, not one node or iteration per future step.
    int count = compactTrack == null ? totalSteps : supplied;
    for (int i = 0; i < count; i++) {
      StepState state = i < supplied ? suppliedStates.next() : StepState.PENDING;
      if (state == StepState.CORRECT) correct++;
      else if (state == StepState.WRONG) wrong++;

      if (track != null) {
        if (state == StepState.PENDING && i == activeIndex) state = StepState.CURRENT;
        var cell = steps.get(i);
        cell.pseudoClassStateChanged(CURRENT, state == StepState.CURRENT);
        cell.pseudoClassStateChanged(CORRECT, state == StepState.CORRECT);
        cell.pseudoClassStateChanged(WRONG, state == StepState.WRONG);
      }
    }
    shownStep = 1 + Math.max(0, Math.min(totalSteps - 1, activeIndex));
    if (compactTrack != null) compactTrack.setProgress((correct + wrong) / (double) totalSteps);
    updateLabels();
  }

  private void updateLabels() {
    headingLabel.setText(DeskI18n.format(labelMode.i18nKey, shownStep, totalSteps));
    if (compactTrack != null) {
      compactTrack.setAccessibleText(DeskI18n.format(labelMode.completedKey, correct + wrong, totalSteps));
    } else {
      correctChip.setText(DeskI18n.format("progress.correct", correct));
      wrongChip.setText(DeskI18n.format("progress.wrong", wrong));
    }
  }
}
