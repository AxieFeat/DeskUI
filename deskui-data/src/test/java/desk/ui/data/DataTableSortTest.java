package desk.ui.data;

import desk.ui.control.display.StatusChip;
import javafx.application.Platform;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class DataTableSortTest {
  private static volatile boolean toolkitAvailable;

  record SampleRow(int index, String expression, String durationText, boolean correct, int xp) {}

  @BeforeAll
  static void bootJavaFx() {
    try {
      var latch = new CountDownLatch(1);
      Platform.startup(latch::countDown);
      toolkitAvailable = latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException alreadyRunning) {
      toolkitAvailable = true;
    } catch (Throwable unavailable) {
      toolkitAvailable = false;
    }
  }

  @Test
  void naturalComparatorSortsNumbersDecimalsExpressionsAndThousandsProperly() {
    var numbers = new ArrayList<>(List.of("1", "10", "2", "20", "3", "19"));
    numbers.sort(DataTable.NATURAL_COMPARATOR);
    assertEquals(List.of("1", "2", "3", "10", "19", "20"), numbers);

    var durations = new ArrayList<>(List.of("10,2 с", "0,5 с ⚡", "2,1 с", "0,3 с ⚡"));
    durations.sort(DataTable.NATURAL_COMPARATOR);
    assertEquals(List.of("0,3 с ⚡", "0,5 с ⚡", "2,1 с", "10,2 с"), durations);

    var expressions = new ArrayList<>(List.of("10 × 2", "7 × 10", "2 × 8", "7 × 4"));
    expressions.sort(DataTable.NATURAL_COMPARATOR);
    assertEquals(List.of("2 × 8", "7 × 4", "7 × 10", "10 × 2"), expressions);

    var prices = new ArrayList<>(List.of("12 400 ₽", "850 ₽", "1 250 ₽", "—"));
    prices.sort(DataTable.NATURAL_COMPARATOR);
    assertEquals(List.of("850 ₽", "1 250 ₽", "12 400 ₽", "—"), prices);
  }

  @Test
  void tableSortingAndThirdClickDisablingRestoresInitialRowOrder() throws Exception {
    Assumptions.assumeTrue(toolkitAvailable, "JavaFX toolkit unavailable");

    var initial =
        List.of(
            new SampleRow(1, "9 × 8", "3,4 с", false, 0),
            new SampleRow(2, "2 × 5", "0,4 с ⚡", true, 25),
            new SampleRow(10, "7 × 6", "10,2 с", false, 0),
            new SampleRow(3, "10 × 2", "1,1 с ⚡", true, 15));

    var error = new AtomicReference<Throwable>();
    var latch = new CountDownLatch(1);
    Platform.runLater(
        () -> {
          try {
            var table = DataTable.configure(new TableView<SampleRow>(), "Empty", 44);
            var numCol =
                DataTable.<SampleRow>column("№", r -> Integer.toString(r.index()), 64);
            var timeCol = DataTable.<SampleRow>column("Время", SampleRow::durationText, 100);
            var statusCol =
                DataTable.<SampleRow>badgeColumn(
                    "Итог",
                    r -> r.correct() ? "Верно +" + r.xp() : "Ошибка",
                    r -> r.correct() ? StatusChip.Tone.SUCCESS : StatusChip.Tone.DANGER,
                    120);
            table.getColumns().addAll(List.of(numCol, timeCol, statusCol));
            DataTable.updateRows(table, initial);

            // 1st click: Ascending sort by № -> 1, 2, 3, 10 (not 1, 10, 2, 3!)
            numCol.setSortType(TableColumn.SortType.ASCENDING);
            table.getSortOrder().setAll(List.of(numCol));
            assertEquals(
                List.of(1, 2, 3, 10),
                table.getItems().stream().map(SampleRow::index).toList());

            // 2nd click: Descending sort by № -> 10, 3, 2, 1
            numCol.setSortType(TableColumn.SortType.DESCENDING);
            table.sort();
            assertEquals(
                List.of(10, 3, 2, 1),
                table.getItems().stream().map(SampleRow::index).toList());

            // 3rd click: Clear sortOrder -> MUST restore exact initial order (1, 2, 10, 3)!
            table.getSortOrder().clear();
            assertEquals(
                initial,
                List.copyOf(table.getItems()),
                "Disabling sort must restore exact original row order");

            // Badge column sorting + reset
            statusCol.setSortType(TableColumn.SortType.ASCENDING);
            table.getSortOrder().setAll(List.of(statusCol));
            assertEquals(
                List.of(3, 2, 1, 10),
                table.getItems().stream().map(SampleRow::index).toList(),
                "Badge column should sort naturally by badge text ('Верно +15', 'Верно +25', 'Ошибка')");

            table.getSortOrder().clear();
            assertEquals(initial, List.copyOf(table.getItems()));
          } catch (Throwable t) {
            error.set(t);
          } finally {
            latch.countDown();
          }
        });
    assertTrue(latch.await(10, TimeUnit.SECONDS));
    if (error.get() != null) {
      throw new AssertionError("FX sort test failed", error.get());
    }
  }
}
