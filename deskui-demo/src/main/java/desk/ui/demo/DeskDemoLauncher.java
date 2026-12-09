package desk.ui.demo;

import javafx.application.Application;

/** Standard non-Application main entry point for running DeskUI Demo cleanly on JDK 21+. */
public final class DeskDemoLauncher {
  private DeskDemoLauncher() {}

  public static void main(String[] args) {
    Application.launch(DeskDemoApp.class, args);
  }
}
