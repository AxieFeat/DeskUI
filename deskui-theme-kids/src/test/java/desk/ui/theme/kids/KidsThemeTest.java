package desk.ui.theme.kids;

import desk.ui.theme.ColorMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KidsThemeTest {

  @Test
  void kidsThemeExposesPlayfulConfigurationAndValidResources() {
    KidsTheme theme = KidsTheme.INSTANCE;
    assertEquals("kids", theme.id());
    assertFalse(theme.drawHairlineChrome());
    assertTrue(theme.motion().tactileBounce());
    assertEquals(16.0, theme.surfaceCornerRadius());

    assertEquals(3, theme.stylesheets(ColorMode.LIGHT).size());
    assertEquals(3, theme.stylesheets(ColorMode.DARK).size());
    assertEquals("Nunito", theme.palette(ColorMode.LIGHT).fontFamily());
    assertEquals("Nunito", theme.palette(ColorMode.DARK).fontFamily());
    assertNotNull(KidsTheme.class.getResource("/desk/ui/theme/kids/fonts/Nunito-Regular.ttf"));
    assertNotNull(KidsTheme.class.getResource("/desk/ui/theme/kids/fonts/Nunito-ExtraBold.ttf"));
  }
}
