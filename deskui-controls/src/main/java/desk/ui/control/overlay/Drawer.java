package desk.ui.control.overlay;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.theme.DeskThemeManager;
import desk.ui.util.OverlayHost;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Window;

/**
 * Non-blocking slide-over drawer panel anchored to the right or left edge of the scene,
 * complete with backdrop veil, scrollable body, optional footer bar and Escape dismissal.
 */
public final class Drawer {
  public enum Side {
    RIGHT,
    LEFT
  }

  private final StackPane host;
  private final Side side;
  private final double width;
  private final Region backdrop = new Region();
  private final BorderPane panel = new BorderPane();
  private final StackPane overlay = new StackPane();
  private boolean closing;

  public Drawer(Window owner, String title, Side side, double width, Node content, Node... footerActions) {
    this.host = OverlayHost.resolve(owner);
    this.side = side == null ? Side.RIGHT : side;
    this.width = Math.max(280, width);

    backdrop.getStyleClass().add("modal-veil");
    backdrop.setOnMousePressed(e -> close());

    panel.getStyleClass().add("drawer-panel");
    if (this.side == Side.LEFT) panel.getStyleClass().add("drawer-left");
    panel.setMinWidth(this.width);
    panel.setPrefWidth(this.width);
    panel.setMaxWidth(this.width);
    StackPane.setAlignment(panel, this.side == Side.RIGHT ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

    var closeBtn = Ui.iconButton(DeskI18n.get("common.close"), Icons.CLOSE, this::close);
    var header = new HBox(10, Ui.sectionTitle(title), Ui.spacer(), closeBtn);
    header.setAlignment(Pos.CENTER_LEFT);
    header.getStyleClass().add("drawer-header");
    panel.setTop(header);

    var bodyWrapper = new VBox(14, content);
    bodyWrapper.getStyleClass().add("drawer-content");
    var scroll = new ScrollPane(bodyWrapper);
    scroll.getStyleClass().add("page-scroll");
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    panel.setCenter(scroll);

    if (footerActions != null && footerActions.length > 0) {
      var footer = new HBox(10, Ui.spacer());
      footer.getChildren().addAll(footerActions);
      footer.setAlignment(Pos.CENTER_RIGHT);
      footer.getStyleClass().add("drawer-footer");
      panel.setBottom(footer);
    }

    overlay.getChildren().addAll(backdrop, panel);
    overlay.addEventHandler(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.ESCAPE) {
            e.consume();
            close();
          }
        });
  }

  public void show() {
    if (overlay.getParent() == host) return;
    closing = false;
    double offset = side == Side.RIGHT ? width : -width;
    backdrop.setOpacity(0);
    panel.setTranslateX(offset);
    host.getChildren().add(overlay);
    panel.requestFocus();

    var motion = DeskThemeManager.motion();
    var fade = new FadeTransition(motion.fast(), backdrop);
    fade.setToValue(1);
    var slide = new TranslateTransition(motion.medium(), panel);
    slide.setToX(0);
    slide.setInterpolator(motion.standardEasing());
    new ParallelTransition(fade, slide).play();
  }

  public void close() {
    if (closing || overlay.getParent() != host) return;
    closing = true;
    double offset = side == Side.RIGHT ? width : -width;
    var motion = DeskThemeManager.motion();
    var fade = new FadeTransition(motion.fast(), backdrop);
    fade.setToValue(0);
    var slide = new TranslateTransition(motion.fast(), panel);
    slide.setToX(offset);
    slide.setInterpolator(motion.standardEasing());
    var anim = new ParallelTransition(fade, slide);
    anim.setOnFinished(e -> host.getChildren().remove(overlay));
    anim.play();
  }
}
