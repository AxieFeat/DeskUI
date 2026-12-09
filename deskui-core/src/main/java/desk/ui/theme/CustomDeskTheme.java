package desk.ui.theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Fluent builder for creating custom {@link DeskTheme} variants without boilerplate — either
 * layering additional CSS overrides on top of {@link StudioTheme} or supplying an entirely new
 * design system.
 */
public final class CustomDeskTheme implements DeskTheme {
  private final String id;
  private final String displayName;
  private final Runnable activationHook;
  private final Function<ColorMode, List<String>> stylesheetsProvider;
  private final Function<ColorMode, ThemePalette> paletteProvider;
  private final MotionProfile motion;
  private final boolean hairlineChrome;
  private final BackdropRenderer backdrop;
  private final double cornerRadius;

  private CustomDeskTheme(Builder builder) {
    this.id = builder.id;
    this.displayName = builder.displayName;
    this.activationHook = builder.activationHook;
    this.stylesheetsProvider = builder.stylesheetsProvider;
    this.paletteProvider = builder.paletteProvider;
    this.motion = builder.motion;
    this.hairlineChrome = builder.hairlineChrome;
    this.backdrop = builder.backdrop;
    this.cornerRadius = builder.cornerRadius;
  }

  public static Builder builder(String id, String displayName) {
    return new Builder(id, displayName);
  }

  @Override
  public String id() {
    return id;
  }

  @Override
  public String displayName() {
    return displayName;
  }

  @Override
  public void onActivate() {
    activationHook.run();
  }

  @Override
  public List<String> stylesheets(ColorMode mode) {
    return stylesheetsProvider.apply(mode);
  }

  @Override
  public ThemePalette palette(ColorMode mode) {
    return paletteProvider.apply(mode);
  }

  @Override
  public MotionProfile motion() {
    return motion;
  }

  @Override
  public boolean drawHairlineChrome() {
    return hairlineChrome;
  }

  @Override
  public BackdropRenderer backdropRenderer() {
    return backdrop;
  }

  @Override
  public double surfaceCornerRadius() {
    return cornerRadius;
  }

  public static final class Builder {
    private final String id;
    private final String displayName;
    private Runnable activationHook = () -> {};
    private Function<ColorMode, List<String>> stylesheetsProvider =
        StudioTheme.INSTANCE::stylesheets;
    private Function<ColorMode, ThemePalette> paletteProvider = StudioTheme.INSTANCE::palette;
    private MotionProfile motion = MotionProfile.crisp();
    private boolean hairlineChrome = true;
    private BackdropRenderer backdrop = StudioTheme.INSTANCE.backdropRenderer();
    private double cornerRadius = 9.0;

    private Builder(String id, String displayName) {
      this.id = Objects.requireNonNull(id, "id");
      this.displayName = Objects.requireNonNull(displayName, "displayName");
    }

    public Builder onActivate(Runnable hook) {
      this.activationHook = Objects.requireNonNull(hook);
      return this;
    }

    public Builder extendStudioWith(String lightOverrideUrl, String darkOverrideUrl) {
      this.stylesheetsProvider =
          mode -> {
            var list = new ArrayList<>(StudioTheme.INSTANCE.stylesheets(mode));
            String extra = mode == ColorMode.DARK ? darkOverrideUrl : lightOverrideUrl;
            if (extra != null && !extra.isBlank()) list.add(extra);
            return List.copyOf(list);
          };
      return this;
    }

    public Builder stylesheets(Function<ColorMode, List<String>> provider) {
      this.stylesheetsProvider = Objects.requireNonNull(provider);
      return this;
    }

    public Builder palette(ThemePalette light, ThemePalette dark) {
      Objects.requireNonNull(light, "light");
      Objects.requireNonNull(dark, "dark");
      this.paletteProvider = mode -> mode == ColorMode.DARK ? dark : light;
      return this;
    }

    public Builder motion(MotionProfile motion) {
      this.motion = Objects.requireNonNull(motion);
      return this;
    }

    public Builder drawHairlineChrome(boolean enabled) {
      this.hairlineChrome = enabled;
      return this;
    }

    public Builder backdrop(BackdropRenderer backdrop) {
      this.backdrop = Objects.requireNonNull(backdrop);
      return this;
    }

    public Builder surfaceCornerRadius(double radius) {
      this.cornerRadius = radius;
      return this;
    }

    public CustomDeskTheme build() {
      return new CustomDeskTheme(this);
    }
  }
}
