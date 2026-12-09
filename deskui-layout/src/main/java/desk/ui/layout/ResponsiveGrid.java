package desk.ui.layout;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Region;

import java.util.List;

/**
 * CSS-Grid-like responsive auto-fit container that distributes child cards into 1..maxColumns
 * equal-width tracks based on available container width and {@code minColumnWidth}, matching row
 * heights cleanly across each row.
 */
public final class ResponsiveGrid extends Region {
  private final double minColumnWidth;
  private final int maxColumns;
  private final double hGap;
  private final double vGap;

  public ResponsiveGrid(double minColumnWidth, int maxColumns, Node... children) {
    this(minColumnWidth, maxColumns, 14, 14, children);
  }

  public ResponsiveGrid(
      double minColumnWidth, int maxColumns, double hGap, double vGap, Node... children) {
    this.minColumnWidth = Math.max(100, minColumnWidth);
    this.maxColumns = Math.max(1, maxColumns);
    this.hGap = hGap;
    this.vGap = vGap;
    setMinWidth(0);
    if (children != null && children.length > 0) {
      getChildren().addAll(children);
    }
  }

  public void setItems(List<? extends Node> items) {
    getChildren().setAll(items);
  }

  @Override
  public Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  private int resolveColumns(double totalWidth) {
    if (totalWidth <= 0) return Math.min(maxColumns, Math.max(1, getChildren().size()));
    int fit = (int) Math.floor((totalWidth + hGap) / (minColumnWidth + hGap));
    return Math.clamp(fit, 1, Math.min(maxColumns, Math.max(1, getChildren().size())));
  }

  @Override
  protected double computePrefWidth(double height) {
    int cols = Math.min(maxColumns, Math.max(1, getChildren().size()));
    return cols * minColumnWidth + (cols - 1) * hGap;
  }

  @Override
  protected double computeMinHeight(double width) {
    return computePrefHeight(width);
  }

  @Override
  protected double computePrefHeight(double width) {
    var visible = getManagedChildren();
    if (visible.isEmpty()) return 0;
    double effectiveW = width > 0 ? width : (getWidth() > 0 ? getWidth() : computePrefWidth(-1));
    int cols = resolveColumns(effectiveW);
    double colWidth = (effectiveW - (cols - 1) * hGap) / cols;

    double totalH = 0;
    for (int rowStart = 0; rowStart < visible.size(); rowStart += cols) {
      double rowH = 0;
      int rowEnd = Math.min(visible.size(), rowStart + cols);
      for (int i = rowStart; i < rowEnd; i++) {
        Node child = visible.get(i);
        rowH = Math.max(rowH, Math.max(child.minHeight(colWidth), child.prefHeight(colWidth)));
      }
      if (rowStart > 0) totalH += vGap;
      totalH += rowH;
    }
    return Math.ceil(totalH);
  }

  @Override
  protected void layoutChildren() {
    List<Node> visible = getManagedChildren();
    if (visible.isEmpty()) return;
    double w = getWidth();
    int cols = resolveColumns(w);
    double colWidth = Math.max(1, (w - (cols - 1) * hGap) / cols);

    double y = 0;
    for (int rowStart = 0; rowStart < visible.size(); rowStart += cols) {
      double rowH = 0;
      int rowEnd = Math.min(visible.size(), rowStart + cols);
      for (int i = rowStart; i < rowEnd; i++) {
        Node child = visible.get(i);
        rowH = Math.max(rowH, Math.max(child.minHeight(colWidth), child.prefHeight(colWidth)));
      }
      rowH = Math.ceil(rowH);
      for (int i = rowStart; i < rowEnd; i++) {
        int col = i - rowStart;
        double x = col * (colWidth + hGap);
        visible.get(i).resizeRelocate(x, y, colWidth, rowH);
      }
      y += rowH + vGap;
    }
  }
}
