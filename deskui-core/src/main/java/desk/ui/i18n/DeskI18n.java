package desk.ui.i18n;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reactive localization service for DeskUI components with built-in Russian and English bundles
 * and runtime {@link Locale} switching without rebuilding the scene graph.
 */
public final class DeskI18n {
  public static final Locale RU = Locale.forLanguageTag("ru");
  public static final Locale EN = Locale.ENGLISH;

  private static final Map<String, Map<String, String>> BUNDLES = new ConcurrentHashMap<>();
  private static final ObjectProperty<Locale> LOCALE =
      new SimpleObjectProperty<>(defaultLocale());

  static {
    registerDefaults();
  }

  private DeskI18n() {}

  private static Locale defaultLocale() {
    String lang = Locale.getDefault().getLanguage();
    return ("ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang))
        ? RU
        : EN;
  }

  public static ObjectProperty<Locale> localeProperty() {
    return LOCALE;
  }

  public static Locale getLocale() {
    return LOCALE.get();
  }

  public static void setLocale(Locale locale) {
    LOCALE.set(Objects.requireNonNull(locale, "locale"));
  }

  public static boolean isRussian() {
    return "ru".equalsIgnoreCase(getLocale().getLanguage());
  }

  public static void registerOverrides(Locale locale, Map<String, String> messages) {
    Objects.requireNonNull(locale, "locale");
    Objects.requireNonNull(messages, "messages");
    BUNDLES.computeIfAbsent(locale.getLanguage().toLowerCase(Locale.ROOT), k -> new ConcurrentHashMap<>())
        .putAll(messages);
    // Re-fire listeners if overrides affect active locale
    Locale current = LOCALE.get();
    if (current.getLanguage().equalsIgnoreCase(locale.getLanguage())) {
      LOCALE.set(Locale.ROOT);
      LOCALE.set(current);
    }
  }

  public static String get(String key) {
    String lang = getLocale().getLanguage().toLowerCase(Locale.ROOT);
    Map<String, String> primary = BUNDLES.get(lang);
    if (primary != null && primary.containsKey(key)) {
      return primary.get(key);
    }
    Map<String, String> fallback = BUNDLES.get("en");
    if (fallback != null && fallback.containsKey(key)) {
      return fallback.get(key);
    }
    return key;
  }

  public static String format(String key, Object... args) {
    String pattern = get(key);
    if (args == null || args.length == 0) {
      return pattern;
    }
    return new MessageFormat(pattern, getLocale()).format(args);
  }

  public static StringBinding binding(String key, Object... args) {
    return Bindings.createStringBinding(() -> format(key, args), LOCALE);
  }

  public static String pluralRecords(long count) {
    if (isRussian()) {
      long last = Math.abs(count) % 10;
      long tens = Math.abs(count) % 100;
      String noun =
          (tens >= 11 && tens <= 14)
              ? "записей"
              : (last == 1 ? "запись" : (last >= 2 && last <= 4 ? "записи" : "записей"));
      return count + " " + noun;
    }
    return count + (Math.abs(count) == 1 ? " record" : " records");
  }

  private static void registerDefaults() {
    Map<String, String> ru = new HashMap<>();
    ru.put("shell.sidebar.collapse", "Свернуть меню");
    ru.put("shell.sidebar.expand", "Развернуть меню");
    ru.put("shell.refresh", "Обновить данные");
    ru.put("shell.loading", "Загрузка данных");
    ru.put("shell.toast.dismiss", "Закрыть уведомление");
    ru.put("shell.theme.light", "Светлая тема");
    ru.put("shell.theme.dark", "Тёмная тема");
    ru.put("shell.theme.toggle", "Переключить тему");

    ru.put("common.apply", "Применить");
    ru.put("common.cancel", "Отмена");
    ru.put("common.confirm", "Подтвердить");
    ru.put("common.close", "Закрыть");
    ru.put("common.clear", "Очистить");
    ru.put("common.search", "Найти");
    ru.put("common.search.clear", "Очистить поиск");
    ru.put("common.search.placeholder", "Поиск...");
    ru.put("common.empty", "Нет данных");
    ru.put("common.actions", "Действия");
    ru.put("common.of", "{0} из {1}");
    ru.put("common.total", "Всего: {0}");
    ru.put("common.today", "Сегодня");

    ru.put("dialog.validation.required_range", "{0} — от 1 до {1} знаков.");
    ru.put("dialog.validation.max_length", "{0} — не более {1} знаков.");

    ru.put("table.columns.settings", "Настройки столбцов");
    ru.put("pagination.first", "Первая страница");
    ru.put("pagination.previous", "Предыдущая страница");
    ru.put("pagination.next", "Следующая страница");
    ru.put("pagination.last", "Последняя страница");
    ru.put("pagination.page", "Номер страницы");
    ru.put("pagination.of_last", "из {0}");
    ru.put("pagination.page_size", "Записей на странице");
    ru.put("pagination.rows_label", "Записей:");

    ru.put("date.preset.m30", "Последние 30 минут");
    ru.put("date.preset.h1", "Последний час");
    ru.put("date.preset.h6", "Последние 6 часов");
    ru.put("date.preset.h12", "Последние 12 часов");
    ru.put("date.preset.h24", "Последние 24 часа");
    ru.put("date.preset.d7", "Последние 7 дней");
    ru.put("date.preset.d30", "Последние 30 дней");
    ru.put("date.preset.d90", "Последние 90 дней");
    ru.put("date.start", "Начало");
    ru.put("date.end", "Конец");
    ru.put("date.format.prompt", "дд.мм.гггг чч:мм");
    ru.put("date.validation.error", "Проверьте даты и время.");
    ru.put("date.weekdays", "Пн,Вт,Ср,Чт,Пт,Сб,Вс");
    ru.put("date.months.short", "янв,фев,мар,апр,мая,июн,июл,авг,сен,окт,ноя,дек");

    ru.put("progress.step_of", "Шаг {0} из {1}");
    ru.put("progress.question_of", "Вопрос {0} из {1}");
    ru.put("progress.correct", "Верно: {0}");
    ru.put("progress.wrong", "Ошибки: {0}");

    ru.put("progress.answered_of", "Отвечено: {0} из {1}");
    ru.put("progress.completed_of", "Пройдено: {0} из {1}");
    ru.put("tile.selected", "Выбрано");
    ru.put("tile.correct", "Верно");
    ru.put("tile.wrong", "Неверно");
    ru.put("input.keypad.backspace", "Стереть");
    ru.put("input.keypad.submit", "Подтвердить ввод");

    ru.put("input.password.show", "Показать пароль");
    ru.put("input.password.hide", "Скрыть пароль");
    ru.put("input.tags.placeholder", "Введите тег и нажмите Enter");
    ru.put("command.placeholder", "Введите команду или раздел...");
    ru.put("command.empty", "Ничего не найдено");

    Map<String, String> en = new HashMap<>();
    en.put("shell.sidebar.collapse", "Collapse sidebar");
    en.put("shell.sidebar.expand", "Expand sidebar");
    en.put("shell.refresh", "Refresh data");
    en.put("shell.loading", "Loading data");
    en.put("shell.toast.dismiss", "Dismiss notification");
    en.put("shell.theme.light", "Light mode");
    en.put("shell.theme.dark", "Dark mode");
    en.put("shell.theme.toggle", "Toggle color mode");

    en.put("common.apply", "Apply");
    en.put("common.cancel", "Cancel");
    en.put("common.confirm", "Confirm");
    en.put("common.close", "Close");
    en.put("common.clear", "Clear");
    en.put("common.search", "Search");
    en.put("common.search.clear", "Clear search");
    en.put("common.search.placeholder", "Search...");
    en.put("common.empty", "No data");
    en.put("common.actions", "Actions");
    en.put("common.of", "{0} of {1}");
    en.put("common.total", "Total: {0}");
    en.put("common.today", "Today");

    en.put("dialog.validation.required_range", "{0} must be between 1 and {1} characters.");
    en.put("dialog.validation.max_length", "{0} must be at most {1} characters.");

    en.put("table.columns.settings", "Column settings");
    en.put("pagination.first", "First page");
    en.put("pagination.previous", "Previous page");
    en.put("pagination.next", "Next page");
    en.put("pagination.last", "Last page");
    en.put("pagination.page", "Page number");
    en.put("pagination.of_last", "of {0}");
    en.put("pagination.page_size", "Rows per page");
    en.put("pagination.rows_label", "Rows:");

    en.put("date.preset.m30", "Last 30 minutes");
    en.put("date.preset.h1", "Last hour");
    en.put("date.preset.h6", "Last 6 hours");
    en.put("date.preset.h12", "Last 12 hours");
    en.put("date.preset.h24", "Last 24 hours");
    en.put("date.preset.d7", "Last 7 days");
    en.put("date.preset.d30", "Last 30 days");
    en.put("date.preset.d90", "Last 90 days");
    en.put("date.start", "Start");
    en.put("date.end", "End");
    en.put("date.format.prompt", "dd.mm.yyyy hh:mm");
    en.put("date.validation.error", "Please check dates and times.");
    en.put("date.weekdays", "Mo,Tu,We,Th,Fr,Sa,Su");
    en.put("date.months.short", "Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec");

    en.put("progress.step_of", "Step {0} of {1}");
    en.put("progress.question_of", "Question {0} of {1}");
    en.put("progress.correct", "Correct: {0}");
    en.put("progress.wrong", "Mistakes: {0}");

    en.put("progress.answered_of", "Answered: {0} of {1}");
    en.put("progress.completed_of", "Completed: {0} of {1}");
    en.put("tile.selected", "Selected");
    en.put("tile.correct", "Correct");
    en.put("tile.wrong", "Incorrect");
    en.put("input.keypad.backspace", "Backspace");
    en.put("input.keypad.submit", "Submit entry");

    en.put("input.password.show", "Show password");
    en.put("input.password.hide", "Hide password");
    en.put("input.tags.placeholder", "Type a tag and press Enter");
    en.put("command.placeholder", "Type a command or page...");
    en.put("command.empty", "No matching commands");

    BUNDLES.put("ru", new ConcurrentHashMap<>(ru));
    BUNDLES.put("en", new ConcurrentHashMap<>(en));
  }
}
