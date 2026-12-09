package desk.ui.control.input;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.util.FxAnimations;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive or read-only 1..N star rating control with hover preview and celebratory pop.
 * Great for universal review forms as well as gamified 3-star lesson mastery indicators.
 */
public final class RatingControl extends HBox {
  private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");

  private final int maxStars;
  private final IntegerProperty rating = new SimpleIntegerProperty(0);
  private final List<Button> starButtons = new ArrayList<>();
  private boolean readOnly;
  private int hoveredStar = -1;

  public RatingControl(int maxStars, int initialRating) {
    this(maxStars, initialRating, false);
  }

  public RatingControl(int maxStars, int initialRating, boolean readOnly) {
    super(4);
    this.maxStars = Math.max(1, maxStars);
    this.readOnly = readOnly;
    getStyleClass().add("rating-control");
    setAlignment(Pos.CENTER_LEFT);

    for (int i = 1; i <= this.maxStars; i++) {
      final int starIndex = i;
      var btn =
          Ui.button(
              "",
              () -> {
                if (!this.readOnly) {
                  setRating(starIndex);
                  FxAnimations.pulse(starButtons.get(starIndex - 1));
                }
              });
      btn.setGraphic(Icons.of(Icons.STAR));
      btn.getStyleClass().add("rating-star-btn");
      btn.setOnMouseEntered(
          e -> {
            if (!this.readOnly) {
              hoveredStar = starIndex;
              refreshStars();
            }
          });
      btn.setOnMouseExited(
          e -> {
            if (!this.readOnly) {
              hoveredStar = -1;
              refreshStars();
            }
          });
      starButtons.add(btn);
      getChildren().add(btn);
    }

    rating.addListener((o, prev, next) -> refreshStars());
    setRating(initialRating);
    setReadOnly(readOnly);
  }

  private void refreshStars() {
    int shown = hoveredStar > 0 ? hoveredStar : rating.get();
    for (int i = 0; i < starButtons.size(); i++) {
      starButtons.get(i).pseudoClassStateChanged(ACTIVE, (i + 1) <= shown);
    }
  }

  public IntegerProperty ratingProperty() {
    return rating;
  }

  public int getRating() {
    return rating.get();
  }

  public void setRating(int value) {
    rating.set(Math.clamp(value, 0, maxStars));
  }

  public void setReadOnly(boolean readOnly) {
    this.readOnly = readOnly;
    for (Button btn : starButtons) {
      btn.setMouseTransparent(readOnly);
      btn.setFocusTraversable(!readOnly);
    }
  }
}
