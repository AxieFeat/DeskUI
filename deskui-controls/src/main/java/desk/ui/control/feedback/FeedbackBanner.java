package desk.ui.control.feedback;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.util.FxAnimations;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Inline immediate-feedback banner for correct/success or incorrect/error outcomes with
 * theme-aware pop-in animation.
 */
public final class FeedbackBanner extends HBox {
  private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");
  private static final PseudoClass WRONG = PseudoClass.getPseudoClass("wrong");

  private final StackPane iconSlot = new StackPane();
  private final Label titleLabel = Ui.label("", "feedback-title");
  private final Label detailLabel = Ui.label("", "feedback-detail");

  public FeedbackBanner() {
    super(12);
    getStyleClass().add("feedback-banner");
    setAlignment(Pos.CENTER_LEFT);
    iconSlot.setMinSize(22, 22);
    iconSlot.setPrefSize(22, 22);
    iconSlot.setMaxSize(22, 22);
    titleLabel.setWrapText(true);
    detailLabel.setWrapText(true);
    detailLabel.managedProperty().bind(detailLabel.visibleProperty());
    getChildren().addAll(iconSlot, new VBox(2, titleLabel, detailLabel));
    hide();
  }

  public void show(boolean correct, String title, String detail) {
    pseudoClassStateChanged(CORRECT, correct);
    pseudoClassStateChanged(WRONG, !correct);
    iconSlot.getChildren().setAll(Icons.of(correct ? Icons.CHECK : Icons.CLOSE));
    titleLabel.setText(title);
    boolean hasDetail = detail != null && !detail.isBlank();
    detailLabel.setText(hasDetail ? detail : "");
    detailLabel.setVisible(hasDetail);
    setManaged(true);
    setVisible(true);
    FxAnimations.popIn(this);
  }

  public void hide() {
    setVisible(false);
    setManaged(false);
  }
}
