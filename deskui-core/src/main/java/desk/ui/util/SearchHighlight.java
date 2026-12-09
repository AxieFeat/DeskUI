package desk.ui.util;

import desk.ui.core.Ui;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Tokenized search matching and inline highlight fragment builder. */
public final class SearchHighlight {
  private SearchHighlight() {}

  public static String normalized(String text) {
    return Objects.toString(text, "").toLowerCase(Locale.ROOT).replace('ё', 'е');
  }

  public static List<String> tokens(String query) {
    return Arrays.stream(normalized(query).strip().split("\\s+"))
        .filter(s -> !s.isBlank())
        .distinct()
        .toList();
  }

  public static boolean matches(String query, String... values) {
    var text = normalized(String.join(" ", values));
    return tokens(query).stream().allMatch(text::contains);
  }

  public static Node highlight(String value, String query, String styleClass) {
    if (value == null || value.isEmpty()) {
      return Ui.label("", styleClass);
    }
    var tokens = tokens(query);
    if (tokens.isEmpty()) {
      return Ui.label(value, styleClass);
    }
    String text = normalized(value);
    boolean[] matched = new boolean[value.length()];
    for (String token : tokens) {
      for (int start = text.indexOf(token);
          start >= 0 && start < matched.length;
          start = text.indexOf(token, start + token.length())) {
        Arrays.fill(matched, start, Math.min(matched.length, start + token.length()), true);
      }
    }
    boolean any = false;
    for (boolean selected : matched) any |= selected;
    if (!any) return Ui.label(value, styleClass);
    var flow = new HBox();
    flow.setAlignment(Pos.CENTER_LEFT);
    flow.setFillHeight(false);
    flow.setMaxHeight(Region.USE_PREF_SIZE);
    flow.setMinWidth(0);
    var clip = new Rectangle();
    clip.widthProperty().bind(flow.widthProperty());
    clip.heightProperty().bind(flow.heightProperty());
    flow.setClip(clip);
    if (styleClass != null && !styleClass.isBlank()) {
      flow.getStyleClass().addAll("highlight-flow", styleClass);
    } else {
      flow.getStyleClass().add("highlight-flow");
    }
    for (int start = 0; start < value.length(); ) {
      int end = start + 1;
      while (end < value.length() && matched[end] == matched[start]) end++;
      var part = value.substring(start, end);
      var fragment =
          styleClass != null && !styleClass.isBlank() ? Ui.label(part, styleClass) : Ui.label(part);
      fragment.getStyleClass().add(matched[start] ? "match-highlight" : "highlight-text");
      fragment.setMinWidth(Region.USE_PREF_SIZE);
      flow.getChildren().add(fragment);
      start = end;
    }
    return flow;
  }
}
