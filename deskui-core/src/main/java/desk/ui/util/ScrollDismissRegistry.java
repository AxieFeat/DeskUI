package desk.ui.util;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Decoupled hook notified whenever smooth wheel scrolling starts so floating hints or transient
 * popovers in higher modules can auto-hide cleanly.
 */
public final class ScrollDismissRegistry {
  private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

  private ScrollDismissRegistry() {}

  public static void register(Runnable onScroll) {
    if (onScroll != null && !LISTENERS.contains(onScroll)) {
      LISTENERS.add(onScroll);
    }
  }

  public static void notifyScrolled() {
    for (Runnable listener : LISTENERS) {
      listener.run();
    }
  }
}
