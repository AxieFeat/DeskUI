package desk.ui.util;

import desk.ui.i18n.DeskI18n;

import java.util.function.Function;
import java.util.regex.Pattern;

/** Composable string validators returning {@code null} when valid or a localized error message. */
public final class Validators {
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");

  private Validators() {}

  public static Function<String, String> required(String fieldLabel, int maxLength) {
    return value -> {
      int len = value == null ? 0 : value.strip().length();
      return (len == 0 || len > maxLength)
          ? DeskI18n.format("dialog.validation.required_range", fieldLabel, maxLength)
          : null;
    };
  }

  public static Function<String, String> maxLength(String fieldLabel, int maxLength) {
    return value -> {
      int len = value == null ? 0 : value.strip().length();
      return len > maxLength
          ? DeskI18n.format("dialog.validation.max_length", fieldLabel, maxLength)
          : null;
    };
  }

  public static Function<String, String> email(String errorMessage) {
    return value -> {
      String text = value == null ? "" : value.strip();
      return text.isEmpty() || !EMAIL_PATTERN.matcher(text).matches() ? errorMessage : null;
    };
  }

  public static Function<String, String> integerRange(int min, int max, String errorMessage) {
    return value -> {
      try {
        int parsed = Integer.parseInt(value == null ? "" : value.strip());
        return (parsed >= min && parsed <= max) ? null : errorMessage;
      } catch (NumberFormatException ex) {
        return errorMessage;
      }
    };
  }

  @SafeVarargs
  public static Function<String, String> compose(Function<String, String>... validators) {
    return value -> {
      for (var validator : validators) {
        if (validator == null) continue;
        String error = validator.apply(value);
        if (error != null && !error.isBlank()) return error;
      }
      return null;
    };
  }
}
