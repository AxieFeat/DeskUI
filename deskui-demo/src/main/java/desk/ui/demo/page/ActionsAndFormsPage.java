package desk.ui.demo.page;

import desk.ui.control.ChipGroup;
import desk.ui.control.SegmentedControl;
import desk.ui.control.SelectableTile;
import desk.ui.control.SplitActionButton;
import desk.ui.control.date.DateRangePicker;
import desk.ui.control.display.Avatar;
import desk.ui.control.display.Badge;
import desk.ui.control.display.StatusChip;
import desk.ui.control.input.*;
import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.layout.Breadcrumbs;
import desk.ui.layout.ResponsiveColumns;
import desk.ui.layout.TabStrip;
import desk.ui.layout.WorkspaceShell;
import desk.ui.util.Validators;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;

import static desk.ui.demo.DeskDemoApp.tr;

/**
 * Showcase of action controls, navigation strips, badges/avatars, and rich validated form inputs.
 */
public final class ActionsAndFormsPage {
  private ActionsAndFormsPage() {}

  public static Node create(WorkspaceShell shell) {
    var crumbs =
        new Breadcrumbs()
            .addCrumb("DeskUI", () -> shell.showToast("Breadcrumb", "Root clicked", WorkspaceShell.ToastTone.INFO))
            .addCrumb(tr("Компоненты", "Components"), () -> {})
            .addCrumb(tr("Кнопки и Формы", "Buttons & Forms"), null);

    var heading =
        Ui.pageHeading(
            tr("Кнопки, Селекторы и Формы ввода", "Buttons, Selectors & Form Inputs"),
            tr(
                "Все элементы управления автоматически наследуют радиусы, шрифты, цвета и 3D-эффекты активной темы.",
                "Every control automatically inherits radii, typography, palette tokens and tactile depth from the active theme."));

    // 1. Buttons, SplitButton, Badges & Avatars
    var splitBtn =
        new SplitActionButton(
                tr("Опубликовать релиз", "Publish Release"),
                true,
                () ->
                    shell.showToast(
                        tr("Релиз запущен", "Release started"),
                        "v2.0.0 → production",
                        WorkspaceShell.ToastTone.SUCCESS))
            .addAction(
                tr("Опубликовать в Snapshots", "Publish to Snapshots"),
                () -> shell.showToast("Snapshots", "Published snapshot build", WorkspaceShell.ToastTone.INFO))
            .addAction(
                tr("Собрать локально (Maven Local)", "Publish to Maven Local"),
                () -> shell.showToast("Maven Local", "~/.m2/repository updated", WorkspaceShell.ToastTone.INFO));

    var buttonFlow =
        new FlowPane(
            10,
            10,
            Ui.primaryButton(tr("Основная", "Primary"), Icons.CHECK, () -> {}),
            Ui.button(tr("Обычная", "Secondary"), () -> {}),
            Ui.subtleButton(tr("Мягкая", "Subtle"), () -> {}),
            Ui.successButton(tr("Успех", "Success"), () -> {}),
            Ui.dangerButton(tr("Опасное действие", "Danger"), () -> {}),
            Ui.textButton(tr("Текстовая ссылка", "Text action"), () -> {}),
            splitBtn,
            new Badge(
                Ui.iconButton(tr("Уведомления", "Notifications"), Icons.BELL, () -> {}),
                7,
                Badge.Tone.DANGER));

    var chipsAndAvatars =
        new FlowPane(
            10,
            10,
            new Avatar("Kirill Dev", 36, true),
            new Avatar("Desk UI", 36, false),
            Avatar.ofIcon(Icons.ROCKET, 36, true),
            new StatusChip("Stable 2.0", StatusChip.Tone.SUCCESS, Icons.CHECK),
            new StatusChip("JavaFX 21", StatusChip.Tone.INFO, Icons.CODE),
            new StatusChip("Beta", StatusChip.Tone.WARNING),
            new StatusChip("Deprecated", StatusChip.Tone.DANGER),
            new StatusChip("MIT", StatusChip.Tone.NEUTRAL));

    var actionsCard =
        Ui.card(
            Ui.sectionHeading(tr("Варианты кнопок, Бейджи и Аватары", "Button Variants, Badges & Avatars")),
            buttonFlow,
            Ui.divider(),
            chipsAndAvatars);

    // 2. SegmentedControl, TabStrip, ChipGroup & SelectableTiles
    var segmented =
        new SegmentedControl<String>()
            .addOption("day", tr("День", "Day"))
            .addOption("week", tr("Неделя", "Week"), "7")
            .addOption("month", tr("Месяц", "Month"), "30");

    var dateRange =
        new DateRangePicker(
            DateRangePicker.Preset.DAYS_7.range(),
            r ->
                shell.showToast(
                    tr("Период обновлён", "Range updated"),
                    r.from() + " — " + r.to(),
                    WorkspaceShell.ToastTone.INFO));

    var filterChips =
        new ChipGroup<String>(true)
            .addChip("java", "Java 21", true)
            .addChip("javafx", "JavaFX", true)
            .addChip("css", "CSS Tokens", false)
            .addChip("gradle", "Gradle Kotlin DSL", false);

    var tabs =
        new TabStrip<String>()
            .addTab(
                "general",
                tr("Основные", "General"),
                Icons.HOME,
                Ui.muted(tr("Плавное скольжение индикатора вкладки.", "Smooth sliding underline tab content.")))
            .addTab(
                "security",
                tr("Безопасность", "Security"),
                Icons.SHIELD,
                Ui.muted(tr("Двухфакторная защита и ключи доступа.", "Two-factor protection and access tokens.")))
            .addTab(
                "appearance",
                tr("Внешний вид", "Appearance"),
                Icons.PALETTE,
                Ui.muted(tr("Настройки плотности и цветовых токенов.", "Density and semantic color token settings.")));

    var selectorsCard =
        Ui.card(
            Ui.sectionHeading(tr("Сегменты, Вкладки, Фильтр-чипы и Период дат", "Segments, Tabs, Filter Chips & Date Range")),
            Ui.row(12, segmented, Ui.spacer(), dateRange),
            filterChips,
            tabs);

    // 3. Validated Form Inputs (Left) & Specialized Controls (Right)
    var nameInput = new TextField();
    nameInput.setPromptText(tr("Например, Александр", "e.g. Jane Doe"));
    var nameField =
        new FormField<>(
                tr("Имя пользователя *", "Display Name *"),
                nameInput,
                tr("От 1 до 32 символов, отображается в профиле.", "1–32 characters shown on your profile."))
            .withValidator(Validators.required(tr("Имя", "Name"), 32));

    var emailInput = new TextField("invalid-email");
    var emailField =
        new FormField<>(tr("Рабочий Email *", "Work Email *"), emailInput)
            .withValidator(
                Validators.email(
                    tr("Введите корректный адрес электронной почты.", "Please enter a valid email address.")));
    emailField.validate();

    var passwordField =
        new FormField<>(
            tr("Пароль с переключением видимости", "Password with reveal toggle"),
            new PasswordInputField(tr("Минимум 8 символов", "At least 8 characters")));

    var notesArea = new TextArea();
    notesArea.setPromptText(tr("Дополнительное описание...", "Optional project notes..."));
    notesArea.setPrefRowCount(3);
    var notesField = new FormField<>(tr("Описание проекта", "Project Description"), notesArea);

    var validateBtn =
        Ui.primaryButton(
            tr("Проверить форму", "Validate Form"),
            Icons.CHECK_CIRCLE,
            () -> {
              boolean ok = nameField.validate() & emailField.validate();
              shell.showToast(
                  ok ? tr("Форма корректна", "Form is valid") : tr("Проверьте поля", "Validation failed"),
                  ok
                      ? tr("Все данные прошли валидацию.", "All fields passed validation.")
                      : tr("Исправьте выделенные красным поля.", "Please fix highlighted fields."),
                  ok ? WorkspaceShell.ToastTone.SUCCESS : WorkspaceShell.ToastTone.DANGER);
            });

    var leftFormCard =
        Ui.card(
            Ui.sectionHeading(tr("Форма с живой валидацией", "Validated Form Fields")),
            nameField,
            emailField,
            passwordField,
            notesField,
            Ui.row(10, Ui.spacer(), validateBtn));

    var spinner = new NumberSpinnerField(12, 1, 100, 1);
    var combo = new ComboBox<String>();
    combo.getItems().addAll("JDK 21 LTS", "JDK 23", "JDK 25 Early Access");
    combo.getSelectionModel().selectFirst();
    combo.setMaxWidth(Double.MAX_VALUE);

    var tags = new TagInputField("JavaFX", "UI-Kit", "Modular");
    var slider = new SliderField(tr("Масштаб анимаций", "Animation Speed"), 50, 200, 100, v -> Math.round(v) + "%");
    var rating = new RatingControl(5, 4);

    var sw1 = new ToggleSwitch(tr("Аппаратное ускорение Prism", "Prism GPU Acceleration"), true);
    var sw2 = new ToggleSwitch(tr("Компактный режим таблиц", "Compact table rows"), false);
    var cb = new CheckBox(tr("Сохранять выбранную тему", "Persist selected theme"));
    cb.setSelected(true);
    var tg = new ToggleGroup();
    var rb1 = new RadioButton(tr("Автосинхронизация", "Auto sync"));
    var rb2 = new RadioButton(tr("Вручную", "Manual"));
    rb1.setToggleGroup(tg);
    rb2.setToggleGroup(tg);
    rb1.setSelected(true);

    var rightControlsCard =
        Ui.card(
            Ui.sectionHeading(tr("Специализированные контролы ввода", "Specialized Input Controls")),
            new ResponsiveColumns(
                new FormField<>(tr("Счётчик (Up/Down)", "Number Spinner"), spinner),
                new FormField<>(tr("Целевая платформа", "Target Runtime"), combo),
                48,
                420,
                12),
            new FormField<>(tr("Теги (Enter / Backspace)", "Tag Input (Enter / Backspace)"), tags),
            slider,
            new FormField<>(tr("Интерактивный рейтинг", "Interactive Rating"), rating),
            Ui.divider(),
            sw1,
            sw2,
            Ui.row(16, cb, rb1, rb2));

    return Ui.column(
        18,
        crumbs,
        heading,
        actionsCard,
        selectorsCard,
        new ResponsiveColumns(leftFormCard, rightControlsCard, 50, 860, 18));
  }
}
