package desk.ui.demo;

import desk.ui.all.DeskKit;
import desk.ui.control.SelectableTile;
import desk.ui.control.feedback.SegmentedProgressBar;
import desk.ui.core.Ui;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskTheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.PixelFormat;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static desk.ui.control.feedback.SegmentedProgressBar.StepState.CORRECT;
import static desk.ui.control.feedback.SegmentedProgressBar.StepState.WRONG;

/** The same child-size, keyboard-operated fixture is used for all theme and progress comparisons. */
record PracticePreview(Stage stage, SegmentedProgressBar progress, List<SelectableTile> choices) {
  static PracticePreview show(SegmentedProgressBar progress, DeskTheme theme, ColorMode mode) {
    progress.update(2, List.of(CORRECT, WRONG));
    var expression = Ui.label("6 × 7 = ?", "math-expression");
    expression.setAlignment(Pos.CENTER);
    expression.setMaxWidth(Double.MAX_VALUE);

    var grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(12);
    var choices = new ArrayList<SelectableTile>();
    for (int col = 0; col < 2; col++) {
      var constraint = new ColumnConstraints();
      constraint.setPercentWidth(50);
      grid.getColumnConstraints().add(constraint);
    }
    for (String value : List.of("36", "42", "48", "54")) {
      int i = choices.size();
      var choice = SelectableTile.choice(value, null, null);
      grid.add(choice, i % 2, i / 2);
      choices.add(choice);
    }
    var card = Ui.card(expression, grid);
    var root = new VBox(16, Ui.sectionTitle("Таблица умножения"), progress, card);
    root.setPadding(new Insets(24));
    for (var child : root.getChildren()) {
      if (child instanceof Region region) region.setMaxWidth(Double.MAX_VALUE);
    }
    var scene = new Scene(root, 456, 472);
    DeskKit.init(scene, theme, mode);
    var stage = new Stage();
    stage.setScene(scene);
    stage.show();
    return new PracticePreview(stage, progress, choices);
  }

  void focusSecondChoice() {
    var first = choices.getFirst();
    first.requestFocus();
    first.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false, false, false));
    layout();
  }

  void layout() {
    var root = stage.getScene().getRoot();
    root.applyCss();
    root.layout();
  }

  void save(Path path) throws IOException {
    layout();
    var image = stage.getScene().snapshot(null);
    int w = (int) image.getWidth();
    int h = (int) image.getHeight();
    int[] pixels = new int[w * h];
    image.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
    var buffered = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    buffered.setRGB(0, 0, w, h, pixels, 0, w);
    Files.createDirectories(path.getParent());
    ImageIO.write(buffered, "png", path.toFile());
  }
}
