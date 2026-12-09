package desk.ui.core;

import desk.ui.i18n.DeskI18n;
import desk.ui.icon.Icons;
import desk.ui.theme.*;
import desk.ui.util.SearchHighlight;
import desk.ui.util.Validators;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeskCoreTest {

  @Test
  void studioThemeProvidesDistinctLightAndDarkPalettesAndStylesheets() {
    var lightUrls = StudioTheme.INSTANCE.stylesheets(ColorMode.LIGHT);
    var darkUrls = StudioTheme.INSTANCE.stylesheets(ColorMode.DARK);
    assertEquals(2, lightUrls.size());
    assertEquals(2, darkUrls.size());
    assertNotEquals(lightUrls, darkUrls);

    ThemePalette light = StudioTheme.INSTANCE.palette(ColorMode.LIGHT);
    ThemePalette dark = StudioTheme.INSTANCE.palette(ColorMode.DARK);
    assertTrue(light.workspaceBg().getBrightness() > 0.85);
    assertTrue(dark.workspaceBg().getBrightness() < 0.20);
  }

  @Test
  void themeManagerSwitchesColorModesAndCustomAccents() {
    DeskThemeManager.setTheme(StudioTheme.INSTANCE);
    DeskThemeManager.setColorMode(ColorMode.LIGHT);
    DeskThemeManager.setAccentOverride(null);

    int revBefore = DeskThemeManager.revisionProperty().get();
    DeskThemeManager.toggleColorMode();
    assertEquals(ColorMode.DARK, DeskThemeManager.getColorMode());
    assertTrue(DeskThemeManager.revisionProperty().get() > revBefore);

    Color custom = Color.web("#7c3aed");
    DeskThemeManager.setAccentOverride(custom);
    assertEquals(custom, DeskThemeManager.palette().accent());

    DeskThemeManager.setAccentOverride(null);
    DeskThemeManager.setColorMode(ColorMode.LIGHT);
  }

  @Test
  void springOvershootInterpolatorStartsAtZeroAndEndsAtOne() {
    double start = MotionProfile.SPRING_OVERSHOOT.interpolate(0.0, 100.0, 0.0);
    double mid = MotionProfile.SPRING_OVERSHOOT.interpolate(0.0, 100.0, 0.65);
    double end = MotionProfile.SPRING_OVERSHOOT.interpolate(0.0, 100.0, 1.0);
    assertEquals(0.0, start, 0.001);
    assertTrue(mid > 100.0, "Spring overshoot should gently exceed 100% mid-flight");
    assertEquals(100.0, end, 0.001);
  }

  @Test
  void localizationSupportsRussianAndEnglishAndPluralization() {
    DeskI18n.setLocale(DeskI18n.RU);
    assertEquals("1 запись", DeskI18n.pluralRecords(1));
    assertEquals("3 записи", DeskI18n.pluralRecords(3));
    assertEquals("12 записей", DeskI18n.pluralRecords(12));

    DeskI18n.setLocale(DeskI18n.EN);
    assertEquals("1 record", DeskI18n.pluralRecords(1));
    assertEquals("5 records", DeskI18n.pluralRecords(5));
    assertEquals("Apply", DeskI18n.get("common.apply"));
  }

  @Test
  void validatorsAndSearchHighlightBehaveAccurately() {
    var emailVal = Validators.email("Invalid email");
    assertNull(emailVal.apply("dev@deskui.io"));
    assertEquals("Invalid email", emailVal.apply("broken-email"));

    var rangeVal = Validators.integerRange(2, 9, "Out of range");
    assertNull(rangeVal.apply("7"));
    assertEquals("Out of range", rangeVal.apply("15"));

    assertTrue(SearchHighlight.matches("kids theme", "KidsTheme", "Playful 10+ Theme Pack"));
    assertFalse(SearchHighlight.matches("postgres", "KidsTheme", "JavaFX"));
  }

  @Test
  void iconCatalogContainsAllNamedVectorGlyphs() {
    assertTrue(Icons.catalog().size() >= 50);
    Icons.catalog()
        .forEach(
            (name, svg) -> {
              assertNotNull(svg, "Missing SVG path for " + name);
              assertFalse(svg.isBlank(), "Blank SVG path for " + name);
            });
  }
}
