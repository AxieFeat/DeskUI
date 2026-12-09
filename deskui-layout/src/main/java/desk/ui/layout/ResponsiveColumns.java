package desk.ui.layout;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Region;

/** Two-column responsive container that collapses into a vertical stack below a breakpoint. */
public final class ResponsiveColumns extends Region {
  private final double gap;
  private final Node first;
  private final Node second;
  private final double ratio;
  private final double breakpoint;

  public ResponsiveColumns(Node first, Node second, double firstPercent, double breakpoint) {
    this(first, second, firstPercent, breakpoint, 14);
  }

  public ResponsiveColumns(
      Node first, Node second, double firstPercent, double breakpoint, double gap) {
    this.first = first;
    this.second = second;
    this.ratio = firstPercent / 100.0;
    this.breakpoint = breakpoint;
    this.gap = gap;
    setMinWidth(0);
    getChildren().addAll(first, second);
  }

  public boolean isWide() {
    return getWidth() >= breakpoint;
  }

  @Override
  public Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  @Override
  protected double computePrefWidth(double height) {
    return Math.max(breakpoint, first.prefWidth(-1) + gap + second.prefWidth(-1));
  }

  @Override
  protected double computePrefHeight(double width) {
    if (width < 0) width = computePrefWidth(-1);
    if (width >= breakpoint) {
      double available = width - gap;
      return Math.max(
          preferredHeight(first, available * ratio),
          preferredHeight(second, available * (1 - ratio)));
    }
    return preferredHeight(first, width) + gap + preferredHeight(second, width);
  }

  @Override
  protected void layoutChildren() {
    double width = getWidth();
    if (isWide()) {
      double firstWidth = (width - gap) * ratio;
      first.resizeRelocate(0, 0, firstWidth, getHeight());
      second.resizeRelocate(firstWidth + gap, 0, width - gap - firstWidth, getHeight());
    } else {
      double firstHeight = preferredHeight(first, width);
      first.resizeRelocate(0, 0, width, firstHeight);
      second.resizeRelocate(0, firstHeight + gap, width, preferredHeight(second, width));
    }
  }

  private static double preferredHeight(Node node, double width) {
    return Math.max(node.minHeight(width), node.prefHeight(width));
  }
}
