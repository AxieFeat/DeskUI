package desk.ui.util;

import desk.ui.theme.DeskThemeManager;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/** Prevents square children of virtualized controls from overflowing rounded borders. */
public final class RoundedCorners {
  private RoundedCorners() {}

  public static Rectangle clip(Region region, double radius) {
    var clip = new Rectangle();
    clip.widthProperty().bind(region.widthProperty());
    clip.heightProperty().bind(region.heightProperty());
    clip.setArcWidth(radius * 2);
    clip.setArcHeight(radius * 2);
    region.setClip(clip);
    return clip;
  }

  /** Clips {@code region} using the active {@code DeskTheme}'s surface corner radius dynamically. */
  public static Rectangle clipToThemeSurface(Region region) {
    var clip = clip(region, DeskThemeManager.getTheme().surfaceCornerRadius());
    DeskThemeManager.revisionProperty()
        .addListener(
            (o, a, b) -> {
              double r = DeskThemeManager.getTheme().surfaceCornerRadius();
              clip.setArcWidth(r * 2);
              clip.setArcHeight(r * 2);
            });
    return clip;
  }
}
