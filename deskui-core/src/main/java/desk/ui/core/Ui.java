package desk.ui.core;

import desk.ui.icon.Icons;
import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Concise fluent builders for styled DeskUI primitives: typography, buttons, cards, spacers,
 * dividers, page headers and notices.
 */
public final class Ui {
  private static final PseudoClass WARNING = PseudoClass.getPseudoClass("warning");
  private static final PseudoClass SUCCESS = PseudoClass.getPseudoClass("success");
  private static final PseudoClass DANGER = PseudoClass.getPseudoClass("danger");

  public enum NoticeTone {
    INFO,
    SUCCESS,
    WARNING,
    DANGER
  }

  private Ui() {}

  // Typography
  public static Label label(String text, String... styleClasses) {
    var label = new Label(text);
    if (styleClasses != null && styleClasses.length > 0) {
      label.getStyleClass().addAll(styleClasses);
    }
    return label;
  }

  public static Label heroTitle(String text) {
    return label(text, "hero-title");
  }

  public static Label pageTitle(String text) {
    return label(text, "page-title");
  }

  public static Label sectionTitle(String text) {
    return label(text, "section-title");
  }

  public static Label muted(String text) {
    var label = label(text, "muted");
    label.setWrapText(true);
    return label;
  }

  public static Label kbd(String keyText) {
    return label(keyText, "keyboard-key");
  }

  public static Label code(String snippet) {
    return label(snippet, "inline-code");
  }

  // Buttons
  public static Button button(String text, Runnable action) {
    return button(text, null, action);
  }

  public static Button button(String text, String id, Runnable action) {
    var button = new Button(text);
    if (id != null && !id.isEmpty()) button.setId(id);
    if (action != null) button.setOnAction(e -> action.run());
    return button;
  }

  public static Button buttonWithIcon(String text, String svgPath, Runnable action) {
    var button = button(text, action);
    if (svgPath != null && !svgPath.isBlank()) {
      button.setGraphic(Icons.of(svgPath));
      button.setGraphicTextGap(8);
    }
    return button;
  }

  public static Button primaryButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("primary");
    return button;
  }

  public static Button primaryButton(String text, String svgPath, Runnable action) {
    var button = buttonWithIcon(text, svgPath, action);
    button.getStyleClass().add("primary");
    return button;
  }

  public static Button successButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("success");
    return button;
  }

  public static Button dangerButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("danger");
    return button;
  }

  public static Button subtleButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("subtle-button");
    return button;
  }

  public static Button textButton(String text, Runnable action) {
    var button = button(text, action);
    button.getStyleClass().add("text-button");
    return button;
  }

  public static Button iconButton(String tooltip, String svgPath, Runnable action) {
    return iconButton(tooltip, null, svgPath, action);
  }

  public static Button iconButton(String tooltip, String id, String svgPath, Runnable action) {
    var button = button("", id, action);
    button.setGraphic(Icons.of(svgPath));
    button.setAccessibleText(tooltip);
    if (tooltip != null && !tooltip.isEmpty()) button.setTooltip(new Tooltip(tooltip));
    button.getStyleClass().add("icon-button");
    return button;
  }

  // Layout primitives
  public static Region spacer() {
    var spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    return spacer;
  }

  public static Region vSpacer() {
    var spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);
    return spacer;
  }

  public static Separator divider() {
    var sep = new Separator(Orientation.HORIZONTAL);
    sep.getStyleClass().add("desk-divider");
    return sep;
  }

  public static Separator vDivider() {
    var sep = new Separator(Orientation.VERTICAL);
    sep.getStyleClass().add("desk-divider");
    return sep;
  }

  public static HBox row(double spacing, Node... children) {
    var box = new HBox(spacing, children);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  public static VBox column(double spacing, Node... children) {
    return new VBox(spacing, children);
  }

  public static VBox card(Node... children) {
    var box = new VBox(10, children);
    box.getStyleClass().add("card");
    return box;
  }

  public static VBox elevatedCard(Node... children) {
    var box = card(children);
    box.getStyleClass().add("card-elevated");
    return box;
  }

  public static VBox subtleCard(Node... children) {
    var box = card(children);
    box.getStyleClass().add("surface-plate");
    return box;
  }

  public static VBox pageHeading(String title, String description, Node... trailingActions) {
    var titleLabel = label(title, "page-title");
    titleLabel.setWrapText(true);
    titleLabel.setMinWidth(160);
    titleLabel.setMinHeight(Region.USE_PREF_SIZE);
    Node headerRow;
    if (trailingActions == null || trailingActions.length == 0) {
      headerRow = titleLabel;
    } else {
      var actionsBox = new HBox(8);
      actionsBox.setAlignment(Pos.CENTER_RIGHT);
      actionsBox.setMinWidth(Region.USE_PREF_SIZE);
      for (Node action : trailingActions) {
        if (action instanceof Region r) {
          r.setMinWidth(Region.USE_PREF_SIZE);
        }
        actionsBox.getChildren().add(action);
      }
      HBox.setHgrow(titleLabel, Priority.ALWAYS);
      titleLabel.setMaxWidth(Double.MAX_VALUE);
      var row = new HBox(16, titleLabel, actionsBox);
      row.setAlignment(Pos.CENTER_LEFT);
      headerRow = row;
    }
    boolean hasActions = trailingActions != null && trailingActions.length > 0;
    var box = new VBox(hasActions ? 15 : 8, headerRow);
    if (description != null && !description.isBlank()) {
      var desc = label(description, "page-description");
      desc.setWrapText(true);
      desc.setMinHeight(Region.USE_PREF_SIZE);
      box.getChildren().add(desc);
    }
    box.getStyleClass().add("page-heading");
    return box;
  }

  public static HBox sectionHeading(String title, Node... trailingActions) {
    var titleLabel = sectionTitle(title);
    titleLabel.setWrapText(true);
    titleLabel.setMinHeight(Region.USE_PREF_SIZE);
    var row = new HBox(10, titleLabel, spacer());
    if (trailingActions != null && trailingActions.length > 0) {
      for (Node action : trailingActions) {
        if (action instanceof Region r) {
          r.setMinWidth(Region.USE_PREF_SIZE);
        }
        row.getChildren().add(action);
      }
    }
    row.setAlignment(Pos.CENTER_LEFT);
    row.getStyleClass().add("section-line");
    return row;
  }

  public static Label notice(String text, boolean warning) {
    return notice(text, warning ? NoticeTone.WARNING : NoticeTone.INFO);
  }

  public static Label notice(String text, NoticeTone tone) {
    var label = label(text, "notice");
    label.setWrapText(true);
    label.setMaxWidth(Double.MAX_VALUE);
    label.pseudoClassStateChanged(WARNING, tone == NoticeTone.WARNING);
    label.pseudoClassStateChanged(SUCCESS, tone == NoticeTone.SUCCESS);
    label.pseudoClassStateChanged(DANGER, tone == NoticeTone.DANGER);
    return label;
  }
}
