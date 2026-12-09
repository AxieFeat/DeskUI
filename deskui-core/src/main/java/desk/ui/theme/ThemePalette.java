package desk.ui.theme;

import javafx.scene.paint.Color;

/**
 * Programmatic color tokens mirroring CSS variables for JavaFX {@code Canvas} and procedural
 * graphics (hairline chrome, decorative backdrops, chart axes/dots, animated dividers, skeletons).
 */
public record ThemePalette(
    Color workspaceBg,
    Color surfaceBg,
    Color ink,
    Color mutedInk,
    Color hairline,
    Color gridLine,
    Color accent,
    Color success,
    Color warning,
    Color danger,
    Color purple,
    Color shimmerBase,
    Color shimmerHighlight,
    String fontFamily) {

  public static ThemePalette studioLight() {
    return new ThemePalette(
        Color.web("#f8f8f8"),
        Color.web("#ffffff"),
        Color.web("#171717"),
        Color.web("#626770"),
        Color.web("#dedfe2"),
        Color.web("#e7e9ed"),
        Color.web("#0069e9"),
        Color.web("#15977c"),
        Color.web("#dc752d"),
        Color.web("#c94a45"),
        Color.web("#7c3aed"),
        Color.web("#eeeeee"),
        Color.web("#fafafa"),
        "Segoe UI");
  }

  public static ThemePalette studioDark() {
    return new ThemePalette(
        Color.web("#0f1217"),
        Color.web("#171b22"),
        Color.web("#f0f3f8"),
        Color.web("#8f98a8"),
        Color.web("#272e3b"),
        Color.web("#232a36"),
        Color.web("#3b8eff"),
        Color.web("#22c39e"),
        Color.web("#f29649"),
        Color.web("#ef5d58"),
        Color.web("#a78bfa"),
        Color.web("#202632"),
        Color.web("#2b3344"),
        "Segoe UI");
  }

  public ThemePalette withAccent(Color customAccent) {
    return customAccent == null
        ? this
        : new ThemePalette(
            workspaceBg,
            surfaceBg,
            ink,
            mutedInk,
            hairline,
            gridLine,
            customAccent,
            success,
            warning,
            danger,
            purple,
            shimmerBase,
            shimmerHighlight,
            fontFamily);
  }
}
