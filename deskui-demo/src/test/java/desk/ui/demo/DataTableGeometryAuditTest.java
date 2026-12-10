package desk.ui.demo;

import desk.ui.all.DeskKit;
import desk.ui.control.display.StatusChip;
import desk.ui.core.Ui;
import desk.ui.data.DataTable;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskTheme;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DataTableGeometryAuditTest {
  private static final PseudoClass HOVER = PseudoClass.getPseudoClass("hover");
  private static volatile boolean toolkitAvailable;

  record AuditRow(int num, String expr, String format, int user, int right, String time, boolean ok) {}

  @BeforeAll
  static void bootFx() {
    try {
      var latch = new CountDownLatch(1);
      Platform.startup(
          () -> {
            Platform.setImplicitExit(false);
            latch.countDown();
          });
      toolkitAvailable = latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException alreadyStarted) {
      Platform.runLater(() -> Platform.setImplicitExit(false));
      toolkitAvailable = true;
    } catch (Throwable unavailable) {
      toolkitAvailable = false;
    }
  }

  @Test
  void rowFillsAndMarginsArePixelSymmetricWithAndWithoutScrollbarAcrossThemes() throws Exception {
    Assumptions.assumeTrue(toolkitAvailable, "JavaFX display toolkit unavailable");

    String outProp = System.getProperty("screenshotsDir");
    Path outDir = outProp == null || outProp.isBlank() ? null : Path.of(outProp);
    if (outDir != null) {
      Files.createDirectories(outDir);
    }

    var error = new AtomicReference<Throwable>();
    Stage[] stageHolder = new Stage[1];
    @SuppressWarnings("unchecked")
    TableView<AuditRow>[] tableHolder = new TableView[1];
    StackPane[] hostHolder = new StackPane[1];

    runFx(
        () -> {
          var table = buildAuditTable();
          var card = Ui.card(table);
          var host = new StackPane(card);
          host.setPadding(new Insets(24));
          var scene = new Scene(host, 960, 560);
          DeskKit.init(scene, KidsTheme.INSTANCE, ColorMode.DARK);
          var stage = new Stage();
          stage.setScene(scene);
          stage.show();
          stageHolder[0] = stage;
          tableHolder[0] = table;
          hostHolder[0] = host;
        },
        error);
    assertNull(error.get());
    Thread.sleep(200);

    // 1. KidsTheme Dark — 5 rows (NO scrollbar): Row 1 hovered painted, Row 2 painted, Row 4 hovered unpainted, Row 5 painted
    verifyNoScrollbarScenario(
        stageHolder[0],
        tableHolder[0],
        KidsTheme.INSTANCE,
        ColorMode.DARK,
        3,
        outDir,
        "01_kids_dark_no_scroll.png",
        error);

    // 2. KidsTheme Dark — 5 rows where Row 5 (last row) is UNPAINTED and HOVERED (tests bottom hover-fill margin!)
    verifyLastRowHoverScenario(
        stageHolder[0],
        tableHolder[0],
        KidsTheme.INSTANCE,
        ColorMode.DARK,
        3,
        outDir,
        "02_kids_dark_last_hover.png",
        error);

    // 3. KidsTheme Dark — 15 rows (WITH vertical scrollbar): Row 8 hovered unpainted, Rows 9..15 painted, scrolled to bottom
    verifyWithScrollbarScenario(
        stageHolder[0],
        tableHolder[0],
        KidsTheme.INSTANCE,
        ColorMode.DARK,
        3,
        outDir,
        "03_kids_dark_with_scroll_mid.png",
        "04_kids_dark_with_scroll_bottom.png",
        error);

    // 4. Dynamic switch KidsTheme -> StudioTheme Dark — 5 rows (NO scrollbar) & last-row hover & 15 rows (WITH scrollbar)
    verifyNoScrollbarScenario(
        stageHolder[0],
        tableHolder[0],
        StudioTheme.INSTANCE,
        ColorMode.DARK,
        2,
        outDir,
        "05_studio_dark_no_scroll.png",
        error);

    verifyLastRowHoverScenario(
        stageHolder[0],
        tableHolder[0],
        StudioTheme.INSTANCE,
        ColorMode.DARK,
        2,
        outDir,
        "06_studio_dark_last_hover.png",
        error);

    verifyWithScrollbarScenario(
        stageHolder[0],
        tableHolder[0],
        StudioTheme.INSTANCE,
        ColorMode.DARK,
        2,
        outDir,
        "07_studio_dark_with_scroll_mid.png",
        "08_studio_dark_with_scroll_bottom.png",
        error);

    // 5. Dynamic switch back StudioTheme -> KidsTheme Light — 5 rows (NO scrollbar)
    verifyNoScrollbarScenario(
        stageHolder[0],
        tableHolder[0],
        KidsTheme.INSTANCE,
        ColorMode.LIGHT,
        3,
        outDir,
        "09_kids_light_no_scroll.png",
        error);

    runFx(() -> stageHolder[0].close(), error);
    assertNull(error.get(), () -> "Geometry audit failed: " + error.get());
  }

  private static void verifyNoScrollbarScenario(
      Stage stage,
      TableView<AuditRow> table,
      DeskTheme theme,
      ColorMode mode,
      int expectedGap,
      Path outDir,
      String screenshotName,
      AtomicReference<Throwable> error)
      throws Exception {
    runFx(
        () -> {
          DeskThemeManager.setTheme(theme);
          DeskThemeManager.setColorMode(mode);
          var rows =
              List.of(
                  new AuditRow(1, "2 × 4", "Ввод числа", 0, 8, "1,9 с", false),
                  new AuditRow(2, "2 × 5", "Выбор карточки", 9, 10, "1,6 с", false),
                  new AuditRow(3, "6 × 7", "Ввод числа", 42, 42, "0,8 с ⚡", true),
                  new AuditRow(4, "5 × 3", "Выбор карточки", 15, 15, "0,4 с ⚡", true),
                  new AuditRow(5, "4 × 3", "Выбор карточки", 22, 12, "1,0 с", false));
          DataTable.updateRows(table, rows);
        },
        error);
    Thread.sleep(120);
    runFx(
        () -> {
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          // Hover row 0 (painted) and row 3 (unpainted)
          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr) {
              tr.pseudoClassStateChanged(HOVER, tr.getIndex() == 0 || tr.getIndex() == 3);
            }
          }
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();

          VirtualFlow<?> flow = (VirtualFlow<?>) table.lookup(".virtual-flow");
          assertNotNull(flow);
          assertEquals(
              5 * 46.0,
              flow.getHeight(),
              0.5,
              theme.id() + ": VirtualFlow height must equal exact rowsHeight without extra bottom gap");

          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr && !tr.isEmpty() && tr.getIndex() >= 0 && tr.getIndex() < 5) {
              assertEquals(0.0, tr.snappedLeftInset(), 0.01, "Row leftInset must be 0");
              assertEquals(0.0, tr.snappedRightInset(), 0.01, "Row rightInset must be 0");
              assertEquals(
                  flow.getWidth(),
                  tr.getWidth(),
                  0.5,
                  theme.id() + ": TableRow width must match VirtualFlow width (no overflow/clipping)");
            }
          }

          WritableImage img = snapshotTable(table, mode);
          saveIfRequested(img, outDir, screenshotName);
          assertPixelMargins(img, table, expectedGap, false, theme.id() + "-noScroll");
        },
        error);
    assertNull(error.get(), () -> "Failed in " + screenshotName + ": " + error.get());
  }

  private static void verifyLastRowHoverScenario(
      Stage stage,
      TableView<AuditRow> table,
      DeskTheme theme,
      ColorMode mode,
      int expectedGap,
      Path outDir,
      String screenshotName,
      AtomicReference<Throwable> error)
      throws Exception {
    runFx(
        () -> {
          DeskThemeManager.setTheme(theme);
          DeskThemeManager.setColorMode(mode);
          var rows =
              List.of(
                  new AuditRow(1, "2 × 4", "Ввод числа", 8, 8, "0,9 с ⚡", true),
                  new AuditRow(2, "2 × 5", "Выбор карточки", 10, 10, "0,6 с ⚡", true),
                  new AuditRow(3, "6 × 7", "Ввод числа", 42, 42, "0,8 с ⚡", true),
                  new AuditRow(4, "5 × 3", "Выбор карточки", 15, 15, "0,4 с ⚡", true),
                  new AuditRow(5, "4 × 3", "Выбор карточки", 12, 12, "1,0 с ⚡", true));
          DataTable.updateRows(table, rows);
        },
        error);
    Thread.sleep(100);
    runFx(
        () -> {
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr) {
              tr.pseudoClassStateChanged(HOVER, tr.getIndex() == 4);
            }
          }
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();

          WritableImage img = snapshotTable(table, mode);
          saveIfRequested(img, outDir, screenshotName);
          assertPixelMargins(img, table, expectedGap, false, theme.id() + "-lastHover");
        },
        error);
    assertNull(error.get(), () -> "Failed in " + screenshotName + ": " + error.get());
  }

  private static void verifyWithScrollbarScenario(
      Stage stage,
      TableView<AuditRow> table,
      DeskTheme theme,
      ColorMode mode,
      int expectedGap,
      Path outDir,
      String midName,
      String botName,
      AtomicReference<Throwable> error)
      throws Exception {
    runFx(
        () -> {
          DeskThemeManager.setTheme(theme);
          DeskThemeManager.setColorMode(mode);
          var list = new ArrayList<AuditRow>();
          for (int i = 1; i <= 15; i++) {
            boolean ok = i <= 8;
            list.add(
                new AuditRow(
                    i,
                    "5 × " + ((i % 8) + 2),
                    i % 2 == 0 ? "Выбор карточки" : "Ввод числа",
                    ok ? 15 : 1,
                    15,
                    "0,3 с",
                    ok));
          }
          DataTable.updateRows(table, list);
        },
        error);
    Thread.sleep(120);
    runFx(
        () -> {
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          VirtualFlow<?> flow = (VirtualFlow<?>) table.lookup(".virtual-flow");
          flow.setPosition(0.65);
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr) {
              tr.pseudoClassStateChanged(HOVER, tr.getIndex() == 7); // Row 8 hovered
            }
          }
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();

          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr && !tr.isEmpty() && tr.isVisible() && tr.getIndex() >= 0) {
              assertEquals(
                  flow.getWidth() - 12.0,
                  tr.getWidth(),
                  0.5,
                  theme.id() + ": With scrollbar, TableRow width must equal flowWidth - 12 (no right clipping)");
            }
          }
          saveIfRequested(snapshotTable(table, mode), outDir, midName);

          // Now scroll to 100% bottom and verify bottom + left + right gaps!
          flow.setPosition(1.0);
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          for (Node n : table.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> tr) {
              tr.pseudoClassStateChanged(HOVER, tr.getIndex() == 13);
            }
          }
          stage.getScene().getRoot().applyCss();
          stage.getScene().getRoot().layout();
          WritableImage botImg = snapshotTable(table, mode);
          saveIfRequested(botImg, outDir, botName);
          assertPixelMargins(botImg, table, expectedGap, true, theme.id() + "-withScrollBottom");
        },
        error);
    assertNull(error.get(), () -> "Failed in " + botName + ": " + error.get());
  }

  private static void assertPixelMargins(
      WritableImage img,
      TableView<?> table,
      int expectedGap,
      boolean hasScrollbar,
      String label) {
    PixelReader pr = img.getPixelReader();
    int w = (int) img.getWidth();
    int h = (int) img.getHeight();
    int border = (int) Math.round(table.snappedLeftInset());
    Color surface = pr.getColor(border, h / 2); // guaranteed inside left margin gap!

    // Sample vertical midpoint of the last row (23px above inner bottom edge)
    int sampleY = h - border - 23;
    int leftGap = 0;
    while (border + leftGap < w / 2 && colorDist(pr.getColor(border + leftGap, sampleY), surface) < 0.02) {
      leftGap++;
    }

    int rightBoundary = w - border - (hasScrollbar ? 12 : 0);
    int rightGap = 0;
    while (rightBoundary - 1 - rightGap > w / 2
        && colorDist(pr.getColor(rightBoundary - 1 - rightGap, sampleY), surface) < 0.02) {
      rightGap++;
    }

    int bottomSampleX = 80;
    int bottomGap = 0;
    while (h - border - 1 - bottomGap > h / 2
        && colorDist(pr.getColor(bottomSampleX, h - border - 1 - bottomGap), surface) < 0.02) {
      bottomGap++;
    }

    assertEquals(expectedGap, leftGap, label + ": unexpected left pixel gap");
    assertEquals(expectedGap, rightGap, label + ": right pixel gap must equal left pixel gap (no clipping!)");
    assertEquals(expectedGap, bottomGap, label + ": bottom pixel gap must equal side pixel gap");
  }

  private static double colorDist(Color a, Color b) {
    return Math.abs(a.getRed() - b.getRed())
        + Math.abs(a.getGreen() - b.getGreen())
        + Math.abs(a.getBlue() - b.getBlue());
  }

  private static WritableImage snapshotTable(TableView<?> table, ColorMode mode) {
    var params = new SnapshotParameters();
    params.setFill(mode == ColorMode.DARK ? Color.web("#161920") : Color.WHITE);
    return table.snapshot(params, null);
  }

  private static void saveIfRequested(WritableImage fxImg, Path outDir, String name) {
    if (outDir == null) return;
    int w = (int) fxImg.getWidth();
    int h = (int) fxImg.getHeight();
    BufferedImage awt = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    PixelReader reader = fxImg.getPixelReader();
    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        awt.setRGB(x, y, reader.getArgb(x, y));
      }
    }
    try {
      ImageIO.write(awt, "png", outDir.resolve(name).toFile());
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  private static TableView<AuditRow> buildAuditTable() {
    var table = DataTable.configure(new TableView<AuditRow>(), "Пусто", 46);
    var c1 = DataTable.<AuditRow>column("№", r -> Integer.toString(r.num()), 68);
    var c2 = DataTable.<AuditRow>column("Пример", AuditRow::expr, 115);
    var c3 = DataTable.<AuditRow>column("Формат", AuditRow::format, 155);
    var c4 = DataTable.<AuditRow>column("Твой ответ", r -> Integer.toString(r.user()), 115);
    var c5 = DataTable.<AuditRow>column("Правильно", r -> Integer.toString(r.right()), 115);
    var c6 = DataTable.<AuditRow>column("Время", AuditRow::time, 105);
    var c7 =
        DataTable.<AuditRow>badgeColumn(
            "Итог",
            r -> r.ok() ? "Верно +25" : "Ошибка",
            r -> r.ok() ? StatusChip.Tone.SUCCESS : StatusChip.Tone.DANGER,
            135);
    table.getColumns().addAll(List.of(c1, c2, c3, c4, c5, c6, c7));
    DataTable.rowFill(table, r -> r.ok() ? null : "wrong");
    table.setRowFactory(
        ignored ->
            new TableRow<>() {
              @Override
              protected void updateItem(AuditRow item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-danger");
                if (!empty && item != null && !item.ok()) {
                  getStyleClass().add("row-danger");
                }
              }
            });
    return table;
  }

  private static void runFx(Runnable action, AtomicReference<Throwable> error) throws Exception {
    if (error.get() != null) return;
    var latch = new CountDownLatch(1);
    Platform.runLater(
        () -> {
          try {
            action.run();
          } catch (Throwable t) {
            error.compareAndSet(null, t);
          } finally {
            latch.countDown();
          }
        });
    if (!latch.await(15, TimeUnit.SECONDS)) {
      error.compareAndSet(null, new IllegalStateException("FX timeout"));
    }
  }
}
