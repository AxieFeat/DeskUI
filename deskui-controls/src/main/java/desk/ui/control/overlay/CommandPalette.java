package desk.ui.control.overlay;

import desk.ui.core.Ui;
import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.util.FxAnimations;
import desk.ui.util.OverlayHost;
import desk.ui.util.SearchHighlight;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Keyboard-first {@code Ctrl+K} quick command palette overlay for jumping to pages, toggling
 * themes, or invoking actions.
 */
public final class CommandPalette {
  private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");

  public record Command(String title, String subtitle, String iconPath, String shortcut, Runnable action) {}

  private final List<Command> commands = new ArrayList<>();
  private StackPane activeOverlay;
  private int selectedIndex;
  private final List<Command> filtered = new ArrayList<>();
  private final List<Button> itemButtons = new ArrayList<>();

  public CommandPalette addCommand(
      String title, String subtitle, String iconPath, String shortcut, Runnable action) {
    commands.add(new Command(title, subtitle, iconPath, shortcut, action));
    return this;
  }

  public void clearCommands() {
    commands.clear();
  }

  /** Installs a {@code Ctrl+K} / {@code Cmd+K} shortcut handler on {@code scene}. */
  public CommandPalette installShortcut(Scene scene) {
    scene.addEventFilter(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.K && e.isShortcutDown()) {
            e.consume();
            toggle(scene);
          }
        });
    return this;
  }

  public void toggle(Scene scene) {
    if (activeOverlay != null && activeOverlay.getParent() != null) {
      close();
    } else {
      show(scene);
    }
  }

  public void show(Scene scene) {
    StackPane host = OverlayHost.resolve(scene);
    if (activeOverlay != null && activeOverlay.getParent() == host) return;

    var backdrop = new Region();
    backdrop.getStyleClass().add("modal-veil");
    backdrop.setOnMousePressed(e -> close());

    var searchInput = new TextField();
    searchInput.setPromptText(DeskI18n.get("command.placeholder"));
    HBox.setHgrow(searchInput, Priority.ALWAYS);
    var searchRow =
        new HBox(10, Icons.of(Icons.SEARCH), searchInput, Ui.kbd("Esc"));
    searchRow.setAlignment(Pos.CENTER_LEFT);
    searchRow.getStyleClass().add("command-search-row");

    var resultsBox = new VBox(2);
    resultsBox.setPadding(new Insets(6, 2, 2, 2));
    var scroll = new ScrollPane(resultsBox);
    scroll.getStyleClass().add("page-scroll");
    scroll.setFitToWidth(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.setMaxHeight(320);

    var inner = new VBox(4, searchRow, scroll);
    inner.getStyleClass().add("command-palette-inner");

    var card = new StackPane(inner);
    card.getStyleClass().add("command-palette-card");
    card.setMaxWidth(540);
    card.setMaxHeight(Region.USE_PREF_SIZE);
    StackPane.setAlignment(card, Pos.TOP_CENTER);
    StackPane.setMargin(card, new Insets(76, 24, 24, 24));

    Runnable renderResults =
        () -> {
          String q = searchInput.getText();
          filtered.clear();
          itemButtons.clear();
          resultsBox.getChildren().clear();
          for (Command cmd : commands) {
            if (q == null || q.isBlank() || SearchHighlight.matches(q, cmd.title(), cmd.subtitle())) {
              filtered.add(cmd);
            }
          }
          if (filtered.isEmpty()) {
            var empty = Ui.muted(DeskI18n.get("command.empty"));
            empty.setPadding(new Insets(14));
            resultsBox.getChildren().add(empty);
            selectedIndex = -1;
            return;
          }
          selectedIndex = 0;
          for (int i = 0; i < filtered.size(); i++) {
            Command cmd = filtered.get(i);
            var row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            if (cmd.iconPath() != null && !cmd.iconPath().isBlank()) {
              row.getChildren().add(Icons.slot(cmd.iconPath(), 20));
            }
            var textCol = new VBox(1, Ui.label(cmd.title(), "strong"));
            if (cmd.subtitle() != null && !cmd.subtitle().isBlank()) {
              textCol.getChildren().add(Ui.label(cmd.subtitle(), "muted"));
            }
            HBox.setHgrow(textCol, Priority.ALWAYS);
            row.getChildren().add(textCol);
            if (cmd.shortcut() != null && !cmd.shortcut().isBlank()) {
              row.getChildren().add(Ui.kbd(cmd.shortcut()));
            }
            var btn =
                Ui.button(
                    cmd.title(),
                    () -> {
                      close();
                      if (cmd.action() != null) cmd.action().run();
                    });
            btn.getStyleClass().add("command-item");
            btn.setGraphic(row);
            btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            btn.setMaxWidth(Double.MAX_VALUE);
            itemButtons.add(btn);
            resultsBox.getChildren().add(btn);
          }
          highlightSelection();
        };

    searchInput.textProperty().addListener((o, a, b) -> renderResults.run());
    searchInput.addEventFilter(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.DOWN && !itemButtons.isEmpty()) {
            selectedIndex = (selectedIndex + 1) % itemButtons.size();
            highlightSelection();
            e.consume();
          } else if (e.getCode() == KeyCode.UP && !itemButtons.isEmpty()) {
            selectedIndex = (selectedIndex - 1 + itemButtons.size()) % itemButtons.size();
            highlightSelection();
            e.consume();
          } else if (e.getCode() == KeyCode.ENTER && selectedIndex >= 0 && selectedIndex < filtered.size()) {
            Command chosen = filtered.get(selectedIndex);
            close();
            if (chosen.action() != null) chosen.action().run();
            e.consume();
          }
        });

    activeOverlay = new StackPane(backdrop, card);
    activeOverlay.addEventFilter(
        KeyEvent.KEY_PRESSED,
        e -> {
          if (e.getCode() == KeyCode.ESCAPE) {
            e.consume();
            close();
          }
        });
    renderResults.run();
    host.getChildren().add(activeOverlay);
    FxAnimations.popIn(card);
    Platform.runLater(searchInput::requestFocus);
  }

  private void highlightSelection() {
    for (int i = 0; i < itemButtons.size(); i++) {
      itemButtons.get(i).pseudoClassStateChanged(ACTIVE, i == selectedIndex);
    }
  }

  public void close() {
    if (activeOverlay != null && activeOverlay.getParent() instanceof Pane parent) {
      parent.getChildren().remove(activeOverlay);
    }
    activeOverlay = null;
  }
}
