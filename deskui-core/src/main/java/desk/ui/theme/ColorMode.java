package desk.ui.theme;

/** Color appearance mode supported out of the box by every {@link DeskTheme}. */
public enum ColorMode {
  LIGHT("mode-light"),
  DARK("mode-dark");

  private final String styleClass;

  ColorMode(String styleClass) {
    this.styleClass = styleClass;
  }

  public String styleClass() {
    return styleClass;
  }

  public boolean isDark() {
    return this == DARK;
  }

  public ColorMode opposite() {
    return this == LIGHT ? DARK : LIGHT;
  }
}
