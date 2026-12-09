package desk.ui.chart;

import desk.ui.control.feedback.CursorHint;
import desk.ui.core.Ui;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Universal 2D matrix heatmap / mastery grid with row & column headers, 4 semantic intensity
 * tiers (empty, low, medium, high), hover hints, and optional cell click callbacks.
 *
 * <p>Works equally well for service SLA matrices, weekly activity heatmaps, and 10 × 10
 * multiplication mastery tables.
 */
public final class HeatmapGrid extends GridPane {
  public record CellData(String text, double score0to1, String tooltip) {}

  private final List<String> rowHeaders;
  private final List<String> colHeaders;
  private final StackPane[][] cells;
  private BiConsumer<Integer, Integer> onCellClick;

  public HeatmapGrid(List<String> rowHeaders, List<String> colHeaders) {
    this.rowHeaders = List.copyOf(rowHeaders);
    this.colHeaders = List.copyOf(colHeaders);
    this.cells = new StackPane[rowHeaders.size()][colHeaders.size()];

    setHgap(4);
    setVgap(4);

    int totalCols = colHeaders.size() + 1;
    for (int c = 0; c < totalCols; c++) {
      var cc = new ColumnConstraints();
      cc.setPercentWidth(100.0 / totalCols);
      cc.setHgrow(Priority.ALWAYS);
      getColumnConstraints().add(cc);
    }

    var corner = headerCell("×");
    add(corner, 0, 0);
    for (int c = 0; c < colHeaders.size(); c++) {
      add(headerCell(colHeaders.get(c)), c + 1, 0);
    }

    for (int r = 0; r < rowHeaders.size(); r++) {
      add(headerCell(rowHeaders.get(r)), 0, r + 1);
      for (int c = 0; c < colHeaders.size(); c++) {
        final int rr = r;
        final int cc = c;
        var label = Ui.label("", "heatmap-cell-label");
        var box = new StackPane(label);
        box.getStyleClass().add("heatmap-cell");
        box.setOnMouseClicked(
            e -> {
              if (onCellClick != null) onCellClick.accept(rr, cc);
            });
        cells[r][c] = box;
        add(box, c + 1, r + 1);
      }
    }
  }

  private static StackPane headerCell(String title) {
    var box = new StackPane(Ui.label(title, "heatmap-cell-label", "strong"));
    box.getStyleClass().addAll("heatmap-cell", "heat-header");
    return box;
  }

  public HeatmapGrid setOnCellClick(BiConsumer<Integer, Integer> handler) {
    this.onCellClick = handler;
    boolean clickable = handler != null;
    for (var row : cells) {
      for (var cell : row) {
        cell.setStyle(clickable ? "-fx-cursor: hand;" : "");
      }
    }
    return this;
  }

  public void setCell(int row, int col, CellData data) {
    if (row < 0 || row >= rowHeaders.size() || col < 0 || col >= colHeaders.size()) return;
    StackPane box = cells[row][col];
    box.getStyleClass().removeAll("heat-low", "heat-mid", "heat-high");
    var label = Ui.label(data.text() == null ? "" : data.text(), "heatmap-cell-label");
    box.getChildren().setAll(label);

    double score = data.score0to1();
    if (score >= 0.80) {
      box.getStyleClass().add("heat-high");
    } else if (score >= 0.45) {
      box.getStyleClass().add("heat-mid");
    } else if (score > 0.0) {
      box.getStyleClass().add("heat-low");
    }
    if (data.tooltip() != null && !data.tooltip().isBlank()) {
      CursorHint.install(box, data.tooltip());
    }
  }
}
