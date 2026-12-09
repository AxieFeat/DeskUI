package desk.ui;

import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/** Prevents square children of virtualized controls from covering their rounded corners. */
public final class RoundedCorners {
  private RoundedCorners() {}

  public static void clip(Region region, double radius) {
    var clip = new Rectangle();
    clip.widthProperty().bind(region.widthProperty());
    clip.heightProperty().bind(region.heightProperty());
    clip.setArcWidth(radius * 2);
    clip.setArcHeight(radius * 2);
    region.setClip(clip);
  }
}
