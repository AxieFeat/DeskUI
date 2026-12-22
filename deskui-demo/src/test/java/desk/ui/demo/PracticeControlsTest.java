package desk.ui.demo;

import desk.ui.control.SelectableTile;
import desk.ui.control.feedback.SegmentedProgressBar;
import desk.ui.control.input.AnswerInputField;
import desk.ui.control.input.KeyPad;
import desk.ui.i18n.DeskI18n;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import static desk.ui.control.feedback.SegmentedProgressBar.StepState.*;
import static org.junit.jupiter.api.Assertions.*;

class PracticeControlsTest {
  private static boolean toolkitAvailable;

  @BeforeAll
  static void startJavaFx() throws InterruptedException {
    var ready = new CountDownLatch(1);
    Runnable started = () -> {
      Platform.setImplicitExit(false);
      ready.countDown();
    };
    try {
      Platform.startup(started);
    } catch (IllegalStateException alreadyStarted) {
      Platform.runLater(started);
    } catch (UnsupportedOperationException noDisplay) {
      return;
    }
    toolkitAvailable = ready.await(10, TimeUnit.SECONDS);
  }

  private static <T> T fx(Callable<T> code) throws Exception {
    Assumptions.assumeTrue(toolkitAvailable, "JavaFX display toolkit unavailable");
    var task = new FutureTask<>(code);
    Platform.runLater(task);
    return task.get(15, TimeUnit.SECONDS);
  }

  @Test
  void compactCountsSubmissionsNotCurrentQuestionAndNeverAllocatesPerQuestionNodes() throws Exception {
    fx(() -> {
      var previousLocale = DeskI18n.getLocale();
      try {
        DeskI18n.setLocale(DeskI18n.EN);
        var progress = SegmentedProgressBar.compact(10);
        var track = (ProgressBar) progress.lookup(".quiz-completion-track");
        var heading = (Label) progress.lookup(".quiz-progress-title");
        assertEquals(0, track.getProgress());
        assertEquals("Question 1 of 10", heading.getText());

        progress.update(5, List.of(CORRECT, PENDING, WRONG, CURRENT));
        assertEquals(0.2, track.getProgress(), 1e-8);
        assertEquals("Question 6 of 10", heading.getText());
        assertEquals("Answered: 2 of 10", track.getAccessibleText());

        DeskI18n.setLocale(DeskI18n.RU);
        assertEquals("Вопрос 6 из 10", heading.getText());
        assertEquals("Отвечено: 2 из 10", track.getAccessibleText());
        progress.reset(50_000);
        progress.setCountersVisible(true);
        assertEquals(0, track.getProgress());
        assertTrue(progress.lookupAll(".quiz-progress-step").isEmpty());
        assertTrue(progress.lookupAll(".status-chip").isEmpty());

        progress.reset(0);
        progress.update(Integer.MAX_VALUE, List.of(WRONG, CORRECT));
        assertEquals(1, track.getProgress());
        assertEquals("Вопрос 1 из 1", heading.getText());
        var steps = SegmentedProgressBar.compact(4, SegmentedProgressBar.LabelMode.STEPS);
        steps.update(1, List.of(CORRECT));
        assertEquals("Пройдено: 1 из 4", steps.lookup(".quiz-completion-track").getAccessibleText());

        var detailed = new SegmentedProgressBar(3);
        detailed.update(1, List.of(WRONG));
        assertEquals(3, detailed.lookupAll(".quiz-progress-step").size());
        var cells = detailed.lookupAll(".quiz-progress-step");
        for (String state : List.of("wrong", "current")) {
          var pseudoClass = PseudoClass.getPseudoClass(state);
          assertEquals(1, cells.stream().filter(c -> c.getPseudoClassStates().contains(pseudoClass)).count());
        }
        assertEquals(2, detailed.lookupAll(".status-chip").size());
      } finally {
        DeskI18n.setLocale(previousLocale);
      }
      return null;
    });
  }

  @Test
  void reusedChoicesAnnounceTheirCurrentAnswerAndStateWithoutOverwritingCustomNames() throws Exception {
    fx(() -> {
      var previousLocale = DeskI18n.getLocale();
      try {
        DeskI18n.setLocale(DeskI18n.EN);
        var tile = new SelectableTile("36", "First", "1");
        assertEquals("36. First", tile.getAccessibleText());
        tile.setTitle("42");
        tile.setSubtitle(" ");
        tile.setState(SelectableTile.State.CORRECT);
        assertEquals("42. Correct", tile.getAccessibleText());
        DeskI18n.setLocale(DeskI18n.RU);
        assertEquals("42. Верно", tile.getAccessibleText());
        tile.setState(SelectableTile.State.NORMAL);
        assertEquals("42", tile.getAccessibleText());

        var chosen = new AtomicInteger();
        tile.setOnChoose(chosen::incrementAndGet);
        tile.setLocked(true);
        tile.fire();
        assertEquals(0, chosen.get());
        assertFalse(tile.isFocusTraversable());
        tile.setLocked(false);
        tile.fire();
        assertEquals(1, chosen.get());
        // A caller can use Button.setOnAction instead of setOnChoose; locking still applies.
        tile.setOnAction(e -> chosen.incrementAndGet());
        tile.setLocked(true);
        tile.fire();
        assertEquals(1, chosen.get());
        tile.setAccessibleText("Карточка 2");
        tile.setTitle("63");
        assertEquals("Карточка 2", tile.getAccessibleText());
      } finally {
        DeskI18n.setLocale(previousLocale);
      }
      return null;
    });
  }

  @Test
  void touchKeysRespectSelectionCaretAndLockedAnswersAndDescribeTheirIcons() throws Exception {
    fx(() -> {
      var previousLocale = DeskI18n.getLocale();
      try {
        DeskI18n.setLocale(DeskI18n.EN);
        var field = new AnswerInputField("?", 3, Pattern.compile("[0-9]*"));
        var submissions = new AtomicInteger();
        var pad = KeyPad.forAnswerField(field, submissions::incrementAndGet);
        var buttons = pad.getChildren().stream().map(Button.class::cast).toList();
        var seven = buttons.stream().filter(b -> "7".equals(b.getText())).findFirst().orElseThrow();
        var erase = buttons.stream().filter(b -> "Backspace".equals(b.getAccessibleText())).findFirst().orElseThrow();
        var submit = buttons.stream().filter(b -> "Submit entry".equals(b.getAccessibleText())).findFirst().orElseThrow();

        field.setText("123");
        field.getTextField().selectRange(1, 2);
        seven.fire();
        assertEquals("173", field.getText());
        seven.fire();
        assertEquals("173", field.getText());
        erase.fire();
        assertEquals("13", field.getText());
        field.getTextField().selectAll();
        erase.fire();
        assertEquals("", field.getText());
        field.getTextField().replaceSelection("1234");
        assertEquals("", field.getText());

        // The existing explicit append/end-backspace API keeps its original semantics.
        field.setText("13");
        field.getTextField().selectRange(0, 1);
        field.appendInput("2");
        assertEquals("132", field.getText());
        field.getTextField().positionCaret(0);
        field.backspace();
        assertEquals("13", field.getText());
        field.clear();

        submit.fire();
        field.setLocked(true);
        assertFalse(field.getTextField().isFocusTraversable());
        seven.fire();
        submit.fire();
        assertEquals("", field.getText());
        assertEquals(1, submissions.get());
        DeskI18n.setLocale(DeskI18n.RU);
        assertEquals("Стереть", erase.getTooltip().getText());
        assertEquals("Подтвердить ввод", submit.getAccessibleText());
      } finally {
        DeskI18n.setLocale(previousLocale);
      }
      return null;
    });
  }

  @Test
  void keyboardFocusIsVisibleWithoutMovingTilesInLightAndDarkThemes() throws Exception {
    var previousLocale = fx(DeskI18n::getLocale);
    var previousTheme = fx(DeskThemeManager::getTheme);
    var previousMode = fx(DeskThemeManager::getColorMode);
    try {
      for (var theme : List.of(StudioTheme.INSTANCE, KidsTheme.INSTANCE)) {
        for (var mode : ColorMode.values()) {
          var preview = fx(() -> {
            DeskI18n.setLocale(DeskI18n.RU);
            return PracticePreview.show(SegmentedProgressBar.compact(8), theme, mode);
          });
          try {
            fx(() -> {
              preview.layout();
              var answer = preview.choices().get(1);
              var before = answer.getLayoutBounds();
              var bounds = answer.localToScene(before);
              var sample = answer.localToScene(-3, before.getHeight() / 2);
              var scene = preview.stage().getScene();
              var reader = scene.snapshot(null).getPixelReader();
              var x = (int) Math.round(sample.getX());
              var y = (int) Math.round(sample.getY());
              var idlePixel = reader.getColor(x, y);

              preview.focusSecondChoice();
              assertSame(answer, scene.getFocusOwner());
              assertTrue(answer.isFocusVisible());
              assertEquals(bounds, answer.localToScene(answer.getLayoutBounds()));
              var focusedPixel = scene.snapshot(null).getPixelReader().getColor(x, y);
              assertNotEquals(idlePixel, focusedPixel, "keyboard ring must be visible outside the answer tile");
              double ratio = contrast(idlePixel, focusedPixel);
              assertTrue(ratio >= 3, () -> theme.id() + "/" + mode + ": focus contrast " + ratio
                  + " (" + idlePixel + " vs " + focusedPixel + ")");

              var heading = (Region) preview.progress().lookup(".quiz-progress-title");
              var track = (Region) preview.progress().lookup(".quiz-completion-track");
              assertTrue(heading.getBoundsInParent().getMaxX() < track.getBoundsInParent().getMinX());
              assertTrue(preview.progress().getHeight() < 36);
              String output = System.getProperty("screenshotsDir", "");
              if (!output.isBlank()) {
                preview.save(Path.of(output, "practice-" + theme.id() + "-" + mode.name().toLowerCase(java.util.Locale.ROOT) + ".png"));
              }
              return null;
            });
          } finally {
            fx(() -> { preview.stage().close(); return null; });
          }
        }
      }
    } finally {
      fx(() -> {
        DeskI18n.setLocale(previousLocale);
        DeskThemeManager.setTheme(previousTheme);
        DeskThemeManager.setColorMode(previousMode);
        return null;
      });
    }
  }

  private static double contrast(Color first, Color second) {
    double a = luminance(first);
    double b = luminance(second);
    return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
  }

  private static double luminance(Color color) {
    return 0.2126 * linear(color.getRed()) + 0.7152 * linear(color.getGreen()) + 0.0722 * linear(color.getBlue());
  }

  private static double linear(double value) {
    return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
  }
}
