package desk.ui.demo.page;

import desk.ui.chart.HeatmapGrid;
import desk.ui.control.ChipGroup;
import desk.ui.control.SegmentedControl;
import desk.ui.control.SelectableTile;
import desk.ui.control.display.StatusChip;
import desk.ui.control.feedback.FeedbackBanner;
import desk.ui.control.feedback.SegmentedProgressBar;
import desk.ui.control.feedback.SegmentedProgressBar.StepState;
import desk.ui.control.input.AnswerInputField;
import desk.ui.control.input.KeyPad;
import desk.ui.control.input.RatingControl;
import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.layout.ResponsiveColumns;
import desk.ui.layout.ResponsiveGrid;
import desk.ui.layout.WorkspaceShell;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;

import static desk.ui.demo.DeskDemoApp.tr;

/**
 * Real-world customer case study: Interactive Multiplication Table Trainer built 100% with standard
 * DeskUI components ({@link SelectableTile}, {@link AnswerInputField}, {@link KeyPad},
 * {@link SegmentedProgressBar}, {@link FeedbackBanner}, {@link RatingControl}, {@link HeatmapGrid}).
 *
 * <p>Toggling {@link KidsTheme} vs {@link StudioTheme} radically transforms this exact screen
 * between a 10-year-old playful learning game and a strict enterprise assessment view.
 */
public final class MultiplicationTrainerPage {
  private static final int ROUND_LENGTH = 8;

  private MultiplicationTrainerPage() {}

  public static Node create(WorkspaceShell shell) {
    var rng = new Random();

    // Quick 1-click theme comparison toggle button right inside the page header!
    var quickSkinBtn = Ui.primaryButton("", Icons.SPARKLES, () -> {});
    Runnable syncSkinBtn =
        () -> {
          boolean isKids = DeskThemeManager.getTheme() == KidsTheme.INSTANCE;
          quickSkinBtn.setText(
              isKids
                  ? tr("Сравнить со строгим стилем (Desk Studio)", "Compare with Strict Style (Desk Studio)")
                  : tr("Включить детский стиль 10+ (Kids Arcade)!", "Activate 10yo Kids Arcade Theme!"));
        };
    quickSkinBtn.setOnAction(
        e -> {
          boolean isKids = DeskThemeManager.getTheme() == KidsTheme.INSTANCE;
          DeskThemeManager.setTheme(isKids ? StudioTheme.INSTANCE : KidsTheme.INSTANCE);
          syncSkinBtn.run();
        });
    DeskThemeManager.themeProperty().addListener((o, a, b) -> syncSkinBtn.run());
    syncSkinBtn.run();

    var heading =
        Ui.pageHeading(
            tr("Тренажёр таблицы умножения", "Multiplication Table Trainer"),
            tr(
                "Демонстрация кейса заказчика: один и тот же Java-код экрана мгновенно превращается из строгого теста в яркую детскую игру при включении KidsTheme.",
                "Customer case study: the exact same Java screen code transforms from an enterprise quiz into a playful 10-year-old game when KidsTheme is active."),
            quickSkinBtn);

    // State
    int[] factorA = {6};
    int[] factorB = {7};
    int[] streak = {0};
    int[] stepIndex = {0};
    boolean[] answered = {false};
    List<StepState> stepStates = new ArrayList<>();
    double[][] mastery = new double[9][9]; // factors 2..10
    for (int r = 0; r < 9; r++) {
      for (int c = 0; c < 9; c++) {
        mastery[r][c] = (r <= 2 && c <= 3) ? 0.85 : ((r + c) % 3 == 0 ? 0.55 : 0.0);
      }
    }

    // Top bar: Mode switch (Choices vs Keypad Input), Streak chip, Rating stars
    var modeSelect = new SegmentedControl<String>();
    modeSelect
        .addOption("choices", tr("Выбор ответа (4 плитки)", "4-Tile Choice"))
        .addOption("keypad", tr("Ввод с клавиатуры / KeyPad", "Input + KeyPad"));

    var factorChips = new ChipGroup<Integer>(true);
    for (int f = 2; f <= 9; f++) {
      factorChips.addChip(f, "×" + f, f >= 6 && f <= 8);
    }

    var streakChip = new StatusChip(tr("Серия: 0", "Streak: 0"), StatusChip.Tone.WARNING, Icons.FLAME);
    var stars = new RatingControl(3, 1, true);
    var progressBar = SegmentedProgressBar.compact(ROUND_LENGTH);

    // Prompt Card
    var questionTag = new StatusChip(tr("Найди произведение", "Solve the product"), StatusChip.Tone.INFO, Icons.ROCKET);
    var expressionLabel = Ui.label("6 × 7 = ?", "math-expression");
    expressionLabel.setAlignment(Pos.CENTER);
    expressionLabel.setMaxWidth(Double.MAX_VALUE);

    var feedback = new FeedbackBanner();
    var nextButton =
        Ui.primaryButton(tr("Следующий пример", "Next Question"), Icons.ARROW_RIGHT, () -> {});
    nextButton.setVisible(false);
    nextButton.setManaged(false);

    // Mode A: 2x2 SelectableTile choices
    List<SelectableTile> choiceTiles = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      choiceTiles.add(SelectableTile.choice("", Integer.toString(i + 1), () -> {}));
    }
    var choicesGrid =
        new ResponsiveGrid(
            180, 2, 12, 12, choiceTiles.toArray(new Node[0]));

    // Mode B: AnswerInputField + KeyPad
    var answerField = new AnswerInputField(tr("Ответ...", "Answer..."), 3);
    var checkBtn = Ui.primaryButton(tr("Проверить", "Check Answer"), Icons.CHECK, () -> {});
    checkBtn.setMaxWidth(Double.MAX_VALUE);
    var keyPad = KeyPad.forAnswerField(answerField, checkBtn::fire);
    var keypadPane =
        new ResponsiveColumns(
            Ui.column(12, answerField, checkBtn),
            keyPad,
            52,
            500,
            16);
    keypadPane.setVisible(false);
    keypadPane.setManaged(false);

    // Mastery 9x9 Heatmap (2..10 × 2..10)
    List<String> headers = List.of("2", "3", "4", "5", "6", "7", "8", "9", "10");
    var heatmap = new HeatmapGrid(headers, headers);
    Runnable refreshHeatmap =
        () -> {
          for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
              int a = r + 2, b = c + 2;
              double score = mastery[r][c];
              String cellText = score >= 0.80 ? Integer.toString(a * b) : (a + "×" + b);
              String tip =
                  a
                      + " × "
                      + b
                      + " = "
                      + (a * b)
                      + " • "
                      + (score >= 0.80
                          ? tr("Освоено!", "Mastered!")
                          : (score > 0 ? tr("В процессе", "Practicing") : tr("Ещё не решали", "Not practiced yet")));
              heatmap.setCell(r, c, new HeatmapGrid.CellData(cellText, score, tip));
            }
          }
        };
    refreshHeatmap.run();

    // Evaluation & Question Generator
    Runnable[] generateQuestion = new Runnable[1];

    java.util.function.IntConsumer submitAnswer =
        given -> {
          if (answered[0]) return;
          answered[0] = true;
          int expected = factorA[0] * factorB[0];
          boolean ok = (given == expected);

          if (ok) {
            streak[0]++;
            mastery[factorA[0] - 2][factorB[0] - 2] = 1.0;
            mastery[factorB[0] - 2][factorA[0] - 2] =
                Math.max(mastery[factorB[0] - 2][factorA[0] - 2], 0.85);
            feedback.show(
                true,
                tr("Отлично! Верный ответ: ", "Awesome! Correct answer: ") + expected,
                streak[0] >= 3
                    ? tr("Супер-серия! Так держать — ", "Hot streak! ") + streak[0] + " 🔥"
                    : tr("Быстро и точно!", "Fast and accurate!"));
          } else {
            streak[0] = 0;
            mastery[factorA[0] - 2][factorB[0] - 2] = 0.25;
            int stepHint = factorA[0] * (factorB[0] - 1);
            feedback.show(
                false,
                tr("Почти! Правильный ответ: ", "Close! The right answer is ") + expected,
                tr("Подсказка: ", "Tip: ")
                    + factorA[0]
                    + " × "
                    + (factorB[0] - 1)
                    + " = "
                    + stepHint
                    + ", + "
                    + factorA[0]
                    + " = "
                    + expected);
          }

          streakChip.setText(tr("Серия: ", "Streak: ") + streak[0]);
          stars.setRating(streak[0] >= 5 ? 3 : (streak[0] >= 2 ? 2 : 1));
          refreshHeatmap.run();

          stepStates.add(ok ? StepState.CORRECT : StepState.WRONG);
          progressBar.update(stepIndex[0], stepStates);

          for (SelectableTile tile : choiceTiles) {
            tile.setLocked(true);
            int val = Integer.parseInt(tile.getTitle());
            if (val == expected) tile.setState(SelectableTile.State.CORRECT);
            else if (val == given) tile.setState(SelectableTile.State.WRONG);
            else tile.setState(SelectableTile.State.DIMMED);
          }
          answerField.setResultState(ok);
          answerField.setLocked(true);
          checkBtn.setDisable(true);

          nextButton.setText(
              stepStates.size() >= ROUND_LENGTH
                  ? tr("Начать новый раунд", "Start New Round")
                  : tr("Следующий пример", "Next Question"));
          nextButton.setVisible(true);
          nextButton.setManaged(true);
          nextButton.requestFocus();
        };

    generateQuestion[0] =
        () -> {
          if (stepStates.size() >= ROUND_LENGTH) {
            stepStates.clear();
            stepIndex[0] = 0;
            progressBar.reset(ROUND_LENGTH);
            shell.showToast(
                tr("Новый раунд!", "New Round!"),
                tr("Попробуй побить свой рекорд серии!", "Try to beat your streak record!"),
                WorkspaceShell.ToastTone.SUCCESS);
          } else {
            stepIndex[0] = stepStates.size();
          }

          answered[0] = false;
          feedback.hide();
          nextButton.setVisible(false);
          nextButton.setManaged(false);

          List<Integer> pool = factorChips.selectedList();
          factorA[0] = pool.isEmpty() ? (2 + rng.nextInt(8)) : pool.get(rng.nextInt(pool.size()));
          factorB[0] = 2 + rng.nextInt(9);
          int answer = factorA[0] * factorB[0];
          expressionLabel.setText(factorA[0] + " × " + factorB[0] + " = ?");

          // Build 4 plausible distinct options
          Set<Integer> options = new LinkedHashSet<>();
          options.add(answer);
          int[] offsets = {-factorA[0], factorA[0], -factorB[0], factorB[0], 2, -2, 10, -10};
          for (int off : offsets) {
            if (options.size() >= 4) break;
            int cand = answer + off;
            if (cand > 1 && cand != answer) options.add(cand);
          }
          while (options.size() < 4) options.add(4 + rng.nextInt(86));
          List<Integer> shuffled = new ArrayList<>(options);
          Collections.shuffle(shuffled, rng);

          for (int i = 0; i < 4; i++) {
            int val = shuffled.get(i);
            SelectableTile tile = choiceTiles.get(i);
            tile.setTitle(Integer.toString(val));
            tile.setState(SelectableTile.State.NORMAL);
            tile.setLocked(false);
            tile.setOnChoose(() -> submitAnswer.accept(val));
          }

          answerField.clear();
          checkBtn.setDisable(false);
          progressBar.update(stepIndex[0], stepStates);
          if ("keypad".equals(modeSelect.getValue())) {
            answerField.focusInput();
          }
        };

    checkBtn.setOnAction(
        e -> {
          String raw = answerField.getText().strip();
          if (raw.isEmpty()) return;
          submitAnswer.accept(Integer.parseInt(raw));
        });
    answerField.setOnSubmit(checkBtn::fire);
    nextButton.setOnAction(e -> generateQuestion[0].run());

    // Click any cell in the heatmap to practice that exact pair immediately!
    heatmap.setOnCellClick(
        (r, c) -> {
          if (answered[0]) {
            if (stepStates.size() >= ROUND_LENGTH) {
              stepStates.clear();
              progressBar.reset(ROUND_LENGTH);
            }
            stepIndex[0] = stepStates.size();
          }
          factorA[0] = r + 2;
          factorB[0] = c + 2;
          answered[0] = false;
          feedback.hide();
          nextButton.setVisible(false);
          nextButton.setManaged(false);
          int answer = factorA[0] * factorB[0];
          expressionLabel.setText(factorA[0] + " × " + factorB[0] + " = ?");
          List<Integer> opts =
              new ArrayList<>(
                  List.of(answer, answer + factorA[0], Math.max(2, answer - factorB[0]), answer + 2));
          Collections.shuffle(opts, rng);
          for (int i = 0; i < 4; i++) {
            int v = opts.get(i);
            SelectableTile t = choiceTiles.get(i);
            t.setTitle(Integer.toString(v));
            t.setState(SelectableTile.State.NORMAL);
            t.setLocked(false);
            t.setOnChoose(() -> submitAnswer.accept(v));
          }
          answerField.clear();
          checkBtn.setDisable(false);
        });

    modeSelect.setOnChange(
        mode -> {
          boolean choices = "choices".equals(mode);
          choicesGrid.setVisible(choices);
          choicesGrid.setManaged(choices);
          keypadPane.setVisible(!choices);
          keypadPane.setManaged(!choices);
          if (!choices) answerField.focusInput();
        });

    var controlsCard =
        Ui.card(
            Ui.row(12, modeSelect, Ui.spacer(), streakChip, stars),
            Ui.row(10, Ui.label(tr("Множители:", "Tables:"), "form-field-label"), factorChips));

    var promptHeader = new HBox(10, questionTag, Ui.spacer(), nextButton);
    promptHeader.setAlignment(Pos.CENTER_LEFT);
    var trainerCard =
        Ui.card(promptHeader, expressionLabel, choicesGrid, keypadPane, feedback);
    trainerCard.getStyleClass().add("math-prompt-card");

    var matrixCard =
        Ui.card(
            Ui.sectionHeading(
                tr("Карта освоения таблицы (кликни на ячейку для тренировки)", "Mastery Matrix (click any cell to practice)"),
                new StatusChip("2×2 .. 10×10", StatusChip.Tone.SUCCESS)),
            heatmap);

    generateQuestion[0].run();

    var mainSplit =
        new ResponsiveColumns(
            Ui.column(16, progressBar, trainerCard),
            matrixCard,
            56,
            920,
            18);

    return Ui.column(18, heading, controlsCard, mainSplit);
  }
}
