package desk.ui.layout;

import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.theme.DeskThemeManager;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Underline tab navigation strip with an animated active indicator and optional bound content slot.
 */
public final class TabStrip<T> extends VBox {
  private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

  private final ObjectProperty<T> value = new SimpleObjectProperty<>();
  private final Map<T, Button> tabButtons = new LinkedHashMap<>();
  private final Map<T, Node> tabViews = new LinkedHashMap<>();
  private final HBox row = new HBox(4);
  private final Region underline = new Region();
  private final StackPane headerPane = new StackPane();
  private final StackPane viewSlot = new StackPane();
  private final SimpleDoubleProperty lineX = new SimpleDoubleProperty();
  private final SimpleDoubleProperty lineW = new SimpleDoubleProperty();
  private final Timeline anim = new Timeline();
  private boolean animating;
  private Consumer<T> onChange = v -> {};

  public TabStrip() {
    super(16);
    headerPane.getStyleClass().add("tab-strip");
    row.setAlignment(Pos.CENTER_LEFT);
    underline.getStyleClass().add("tab-strip-underline");
    underline.setManaged(false);
    underline.setMouseTransparent(true);
    headerPane.getChildren().addAll(row, underline);

    viewSlot.setAlignment(Pos.TOP_LEFT);
    viewSlot.setVisible(false);
    viewSlot.setManaged(false);
    getChildren().addAll(headerPane, viewSlot);

    lineX.addListener((o, a, b) -> positionUnderline());
    lineW.addListener((o, a, b) -> positionUnderline());
    headerPane.widthProperty().addListener((o, a, b) -> snapUnderline());
    headerPane.heightProperty().addListener((o, a, b) -> snapUnderline());

    value.addListener(
        (o, prev, current) -> {
          tabButtons.forEach(
              (k, btn) -> btn.pseudoClassStateChanged(SELECTED, Objects.equals(k, current)));
          if (current != null && tabViews.containsKey(current)) {
            viewSlot.getChildren().setAll(tabViews.get(current));
            viewSlot.setVisible(true);
            viewSlot.setManaged(true);
          }
          if (getScene() != null && headerPane.getWidth() > 0) animateUnderline();
          else snapUnderline();
          if (!Objects.equals(prev, current) && current != null) onChange.accept(current);
        });
  }

  public TabStrip<T> addTab(T tabKey, String title, String iconPath, Node content) {
    var btn =
        iconPath != null && !iconPath.isBlank()
            ? Ui.buttonWithIcon(title, iconPath, () -> setValue(tabKey))
            : Ui.button(title, () -> setValue(tabKey));
    btn.getStyleClass().add("tab-strip-item");
    btn.widthProperty().addListener((o, a, b) -> {
      if (!animating && Objects.equals(value.get(), tabKey)) snapUnderline();
    });
    tabButtons.put(tabKey, btn);
    if (content != null) tabViews.put(tabKey, content);
    row.getChildren().add(btn);
    if (value.get() == null) setValue(tabKey);
    return this;
  }

  public void setValue(T tabKey) {
    value.set(tabKey);
  }

  public T getValue() {
    return value.get();
  }

  public TabStrip<T> setOnChange(Consumer<T> listener) {
    this.onChange = listener == null ? v -> {} : listener;
    return this;
  }

  private void snapUnderline() {
    Button active = value.get() == null ? null : tabButtons.get(value.get());
    if (active == null || active.getWidth() <= 0) return;
    lineX.set(row.getLayoutX() + active.getLayoutX() + 6);
    lineW.set(Math.max(12, active.getWidth() - 12));
    positionUnderline();
  }

  private void animateUnderline() {
    Button active = value.get() == null ? null : tabButtons.get(value.get());
    if (active == null) return;
    anim.stop();
    animating = true;
    headerPane.applyCss();
    headerPane.layout();
    double targetX = row.getLayoutX() + active.getLayoutX() + 6;
    double targetW = Math.max(12, active.getWidth() - 12);
    if (active.getWidth() <= 0) {
      animating = false;
      return;
    }
    var motion = DeskThemeManager.motion();
    anim.getKeyFrames()
        .setAll(
            new KeyFrame(Duration.ZERO, new KeyValue(lineX, lineX.get()), new KeyValue(lineW, lineW.get())),
            new KeyFrame(
                motion.medium(),
                new KeyValue(lineX, targetX, motion.expressiveEasing()),
                new KeyValue(lineW, targetW, motion.expressiveEasing())));
    anim.setOnFinished(
        e -> {
          animating = false;
          snapUnderline();
        });
    anim.playFromStart();
  }

  private void positionUnderline() {
    double h = headerPane.getHeight() > 0 ? headerPane.getHeight() : 39;
    underline.resizeRelocate(lineX.get(), h - 2.5, lineW.get(), 2.5);
  }
}
