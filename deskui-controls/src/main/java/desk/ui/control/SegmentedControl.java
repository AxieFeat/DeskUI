package desk.ui.control;

import desk.ui.core.Ui;
import desk.ui.theme.DeskThemeManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Horizontal segmented selector with a smoothly sliding elevated active indicator
 * adapting its easing curve to the active {@code DeskTheme}.
 */
public final class SegmentedControl<T> extends StackPane {
  private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

  private final ObjectProperty<T> value = new SimpleObjectProperty<>();
  private final Map<T, Button> buttons = new LinkedHashMap<>();
  private final Region indicator = new Region();
  private final HBox optionsRow = new HBox(3);
  private final SimpleDoubleProperty indicatorX = new SimpleDoubleProperty();
  private final SimpleDoubleProperty indicatorW = new SimpleDoubleProperty();
  private final Timeline slideAnimation = new Timeline();

  private Consumer<T> onChange = v -> {};
  private boolean equalWidths;
  private boolean initialized;
  private boolean animating;
  private double indicatorY;
  private double indicatorH;

  public SegmentedControl() {
    getStyleClass().add("segmented-control");
    setMaxWidth(Region.USE_PREF_SIZE);

    indicator.getStyleClass().add("segmented-indicator");
    indicator.setManaged(false);
    indicator.setMouseTransparent(true);
    indicator.setVisible(false);

    optionsRow.setAlignment(Pos.CENTER_LEFT);
    getChildren().addAll(indicator, optionsRow);

    indicatorX.addListener((o, a, b) -> applyIndicatorBounds());
    indicatorW.addListener((o, a, b) -> applyIndicatorBounds());

    value.addListener(
        (o, prev, current) -> {
          updateSelection();
          if (initialized && getScene() != null && getWidth() > 0) {
            animateToSelected();
          } else {
            requestLayout();
          }
          if (!Objects.equals(prev, current) && current != null) {
            onChange.accept(current);
          }
        });
  }

  public SegmentedControl<T> addOption(T optionValue, String label) {
    return addOption(optionValue, label, null);
  }

  public SegmentedControl<T> addOption(T optionValue, String label, String badgeText) {
    var button = Ui.button(label, null, () -> setValue(optionValue));
    button.getStyleClass().add("segmented-option");
    if (badgeText != null && !badgeText.isBlank()) {
      var badge = Ui.label(badgeText, "segmented-badge");
      var content = new HBox(7, Ui.label(label, "segmented-label"), badge);
      content.setAlignment(Pos.CENTER);
      button.setGraphic(content);
      button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
      button.setAccessibleText(label + " (" + badgeText + ")");
    }
    if (equalWidths) {
      button.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(button, Priority.ALWAYS);
    }
    buttons.put(optionValue, button);
    optionsRow.getChildren().add(button);
    if (value.get() == null) setValue(optionValue);
    else updateSelection();
    return this;
  }

  public SegmentedControl<T> setEqualWidths(boolean equal) {
    this.equalWidths = equal;
    setMaxWidth(equal ? Double.MAX_VALUE : Region.USE_PREF_SIZE);
    optionsRow.setMaxWidth(equal ? Double.MAX_VALUE : Region.USE_PREF_SIZE);
    for (var button : buttons.values()) {
      button.setMaxWidth(equal ? Double.MAX_VALUE : Region.USE_PREF_SIZE);
      HBox.setHgrow(button, equal ? Priority.ALWAYS : Priority.NEVER);
    }
    return this;
  }

  public ObjectProperty<T> valueProperty() {
    return value;
  }

  public T getValue() {
    return value.get();
  }

  public void setValue(T optionValue) {
    value.set(optionValue);
  }

  public SegmentedControl<T> setOnChange(Consumer<T> listener) {
    this.onChange = listener == null ? v -> {} : listener;
    return this;
  }

  @Override
  protected void layoutChildren() {
    super.layoutChildren();
    if (!animating) {
      snapIndicator();
    }
  }

  private void updateSelection() {
    T current = value.get();
    buttons.forEach(
        (key, btn) -> btn.pseudoClassStateChanged(SELECTED, Objects.equals(key, current)));
  }

  private Button selectedButton() {
    T current = value.get();
    return current == null ? null : buttons.get(current);
  }

  private void snapIndicator() {
    var target = selectedButton();
    if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) {
      indicator.setVisible(false);
      return;
    }
    double tx = optionsRow.getLayoutX() + target.getLayoutX();
    double ty = optionsRow.getLayoutY() + target.getLayoutY();
    double tw = target.getWidth();
    double th = target.getHeight();
    indicatorY = ty;
    indicatorH = th;
    indicatorX.set(tx);
    indicatorW.set(tw);
    indicator.setVisible(true);
    applyIndicatorBounds();
    initialized = true;
  }

  private void animateToSelected() {
    var target = selectedButton();
    if (target == null) return;

    double fromX = indicatorX.get();
    double fromW = indicatorW.get();

    slideAnimation.stop();
    animating = true;
    applyCss();
    layout();

    double tx = optionsRow.getLayoutX() + target.getLayoutX();
    double ty = optionsRow.getLayoutY() + target.getLayoutY();
    double tw = target.getWidth();
    double th = target.getHeight();
    if (tw <= 0 || th <= 0) {
      animating = false;
      snapIndicator();
      return;
    }
    indicatorY = ty;
    indicatorH = th;
    indicator.setVisible(true);

    var motion = DeskThemeManager.motion();
    slideAnimation
        .getKeyFrames()
        .setAll(
            new KeyFrame(
                Duration.ZERO,
                new KeyValue(indicatorX, fromX),
                new KeyValue(indicatorW, fromW)),
            new KeyFrame(
                motion.medium(),
                new KeyValue(indicatorX, tx, motion.expressiveEasing()),
                new KeyValue(indicatorW, tw, motion.expressiveEasing())));
    slideAnimation.setOnFinished(
        e -> {
          animating = false;
          snapIndicator();
        });
    slideAnimation.playFromStart();
  }

  private void applyIndicatorBounds() {
    double targetW = indicatorW.get();
    if (targetW <= 0 || indicatorH <= 0) return;

    double minX = optionsRow.getLayoutX() > 0 ? optionsRow.getLayoutX() : snappedLeftInset();
    double maxX =
        optionsRow.getWidth() > 0
            ? optionsRow.getLayoutX() + optionsRow.getWidth()
            : Math.max(minX, getWidth() - snappedRightInset());
    if (maxX <= minX) {
      indicator.resizeRelocate(indicatorX.get(), indicatorY, targetW, indicatorH);
      return;
    }

    double rawLeft = indicatorX.get();
    double rawRight = rawLeft + targetW;
    double minSquashedW = Math.min(maxX - minX, Math.max(16, targetW * 0.62));

    double clampedLeft = Math.clamp(rawLeft, minX, maxX);
    double clampedRight = Math.clamp(rawRight, minX, maxX);
    if (clampedRight - clampedLeft < minSquashedW) {
      if (rawLeft < minX) {
        clampedLeft = minX;
        clampedRight = minX + minSquashedW;
      } else if (rawRight > maxX) {
        clampedRight = maxX;
        clampedLeft = maxX - minSquashedW;
      } else {
        clampedRight = Math.min(maxX, clampedLeft + minSquashedW);
      }
    }

    indicator.resizeRelocate(clampedLeft, indicatorY, clampedRight - clampedLeft, indicatorH);
  }
}
