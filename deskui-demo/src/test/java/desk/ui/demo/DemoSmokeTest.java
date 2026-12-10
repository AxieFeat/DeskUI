package desk.ui.demo;

import desk.ui.all.DeskKit;
import desk.ui.control.overlay.CommandPalette;
import desk.ui.demo.page.*;
import desk.ui.layout.WorkspaceShell;
import desk.ui.theme.ColorMode;
import desk.ui.theme.DeskTheme;
import desk.ui.theme.DeskThemeManager;
import desk.ui.theme.StudioTheme;
import desk.ui.theme.kids.KidsTheme;
import javafx.application.Platform;
import javafx.scene.Scene;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNull;

class DemoSmokeTest {
  private static volatile boolean toolkitAvailable;

  @BeforeAll
  static void startJavaFx() {
    try {
      var latch = new CountDownLatch(1);
      Platform.startup(
          () -> {
            Platform.setImplicitExit(false);
            latch.countDown();
          });
      toolkitAvailable = latch.await(10, TimeUnit.SECONDS);
    } catch (IllegalStateException alreadyStarted) {
      Platform.runLater(() -> Platform.setImplicitExit(false));
      toolkitAvailable = true;
    } catch (Throwable unavailable) {
      toolkitAvailable = false;
    }
  }

  @Test
  void allPagesRenderCleanlyAcrossAllThemesAndColorModes() throws Exception {
    Assumptions.assumeTrue(toolkitAvailable, "JavaFX toolkit unavailable in headless environment");

    var failure = new AtomicReference<Throwable>();
    var latch = new CountDownLatch(1);

    Platform.runLater(
        () -> {
          try {
            var shell = new WorkspaceShell("SmokeTest", () -> {});
            shell.addColorModeToggle();
            var palette = new CommandPalette();
            var scene = new Scene(shell, 1280, 800);
            DeskKit.init(scene);

            List<DeskTheme> themes =
                List.of(StudioTheme.INSTANCE, KidsTheme.INSTANCE, DeskKit.NORDIC_THEME);

            for (DeskTheme theme : themes) {
              for (ColorMode mode : ColorMode.values()) {
                DeskThemeManager.setTheme(theme);
                DeskThemeManager.setColorMode(mode);

                shell.setPage(OverviewPage.create(shell, id -> {}));
                shell.applyCss();
                shell.layout();

                shell.setPage(MultiplicationTrainerPage.create(shell));
                shell.applyCss();
                shell.layout();

                shell.setPage(ActionsAndFormsPage.create(shell));
                shell.applyCss();
                shell.layout();

                shell.setPage(FeedbackAndOverlaysPage.create(shell, palette));
                shell.applyCss();
                shell.layout();

                shell.setPage(DataAndAnalyticsPage.create(shell));
                shell.applyCss();
                shell.layout();
              }
            }
          } catch (Throwable t) {
            failure.set(t);
          } finally {
            latch.countDown();
          }
        });

    latch.await(30, TimeUnit.SECONDS);
    assertNull(failure.get(), () -> "JavaFX render/CSS smoke test failed: " + failure.get());
  }
}
