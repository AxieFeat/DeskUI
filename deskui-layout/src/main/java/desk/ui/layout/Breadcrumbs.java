package desk.ui.layout;

import desk.ui.core.Ui;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

/** Hierarchical breadcrumb navigation bar. */
public final class Breadcrumbs extends HBox {
  public record Crumb(String label, Runnable action) {}

  private final List<Crumb> crumbs = new ArrayList<>();

  public Breadcrumbs() {
    super(4);
    getStyleClass().add("breadcrumbs");
  }

  public Breadcrumbs addCrumb(String label, Runnable action) {
    crumbs.add(new Crumb(label, action));
    rebuild();
    return this;
  }

  public Breadcrumbs setTrail(List<Crumb> trail) {
    crumbs.clear();
    if (trail != null) crumbs.addAll(trail);
    rebuild();
    return this;
  }

  private void rebuild() {
    getChildren().clear();
    for (int i = 0; i < crumbs.size(); i++) {
      Crumb crumb = crumbs.get(i);
      boolean last = i == crumbs.size() - 1;
      if (last || crumb.action() == null) {
        getChildren().add(Ui.label(crumb.label(), "breadcrumb-current"));
      } else {
        var btn = Ui.button(crumb.label(), crumb.action());
        btn.getStyleClass().add("breadcrumb-link");
        getChildren().add(btn);
      }
      if (!last) {
        getChildren().add(Ui.label("/", "breadcrumb-sep"));
      }
    }
  }
}
