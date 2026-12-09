package desk.ui.demo.page;

import desk.ui.control.display.AccordionPane;
import desk.ui.control.display.EmptyState;
import desk.ui.control.display.KeyValueList;
import desk.ui.control.display.StatusChip;
import desk.ui.control.display.TimelineView;
import desk.ui.control.feedback.Callout;
import desk.ui.control.feedback.ProgressRing;
import desk.ui.control.feedback.Skeletons;
import desk.ui.control.feedback.StepIndicator;
import desk.ui.control.overlay.CommandPalette;
import desk.ui.control.overlay.Drawer;
import desk.ui.control.overlay.ModalDialog;
import desk.ui.control.overlay.Popover;
import desk.ui.core.Ui;
import desk.ui.icon.Icons;
import desk.ui.layout.ResponsiveColumns;
import desk.ui.layout.WorkspaceShell;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;

import java.util.List;

import static desk.ui.demo.DeskDemoApp.tr;

/**
 * Showcase of modals, slide-over drawers, anchored popovers, command palette, toasts, callouts,
 * wizard steppers, progress rings, accordions, timelines, empty states, and shimmer skeletons.
 */
public final class FeedbackAndOverlaysPage {
  private FeedbackAndOverlaysPage() {}

  public static Node create(WorkspaceShell shell, CommandPalette commandPalette) {
    var heading =
        Ui.pageHeading(
            tr("Оверлеи, Уведомления и Индикация", "Overlays, Feedback & Progress"),
            tr(
                "Модальные окна и панели встраиваются прямо в сцену (OverlayHost) с мягкой вуалью, ловушкой фокуса и поддержкой клавиши Esc.",
                "Modals and slide-over drawers mount directly inside the scene's OverlayHost with soft backdrop veil, focus trapping, and Escape dismissal."));

    // 1. Overlay launchers card
    var confirmBtn =
        Ui.buttonWithIcon(
            tr("Диалог подтверждения", "Confirmation Modal"),
            Icons.ALERT_TRIANGLE,
            () -> {
              boolean confirmed =
                  ModalDialog.confirm(
                      shell.getScene().getWindow(),
                      tr("Сбросить кэш аналитики?", "Reset analytics cache?"),
                      tr(
                          "Локальные индексы будут перестроены в фоновом потоке без остановки приложения.",
                          "Local indices will be rebuilt in the background without downtime."),
                      tr("Сбросить кэш", "Reset Cache"),
                      true);
              if (confirmed) {
                shell.showToast(
                    tr("Кэш очищен", "Cache cleared"),
                    tr("Переиндексация завершена.", "Re-indexing completed."),
                    WorkspaceShell.ToastTone.SUCCESS);
              }
            });

    var formModalBtn =
        Ui.primaryButton(
            tr("Модальная форма", "Validated Form Modal"),
            Icons.EDIT,
            () ->
                ModalDialog.form(
                        shell.getScene().getWindow(),
                        tr("Создать рабочее пространство", "Create Workspace"),
                        tr("Создать", "Create"),
                        List.of(
                            ModalDialog.FieldSpec.required(
                                "name", tr("Название проекта", "Workspace Name"), "DeskUI App", 40),
                            ModalDialog.FieldSpec.optional(
                                "owner", tr("Команда", "Owner Team"), "Platform UI", 40)))
                    .ifPresent(
                        values ->
                            shell.showToast(
                                tr("Создано: ", "Created: ") + values.get("name"),
                                tr("Команда: ", "Team: ") + values.get("owner"),
                                WorkspaceShell.ToastTone.SUCCESS)));

    var rightDrawerBtn =
        Ui.buttonWithIcon(
            tr("Боковая панель (Drawer)", "Slide-over Drawer"),
            Icons.SIDEBAR,
            () -> {
              var details =
                  new KeyValueList()
                      .addRow(tr("Архитектура", "Architecture"), "Multi-Module Gradle")
                      .addRow(tr("Java Toolchain", "Java Toolchain"), "JDK 21 LTS")
                      .addRow(
                          tr("Статус сборки", "Build Status"),
                          new StatusChip("Passing", StatusChip.Tone.SUCCESS, Icons.CHECK));
              Drawer[] ref = new Drawer[1];
              var closeAction = Ui.primaryButton(tr("Готово", "Done"), () -> ref[0].close());
              ref[0] =
                  new Drawer(
                      shell.getScene().getWindow(),
                      tr("Инспектор параметров", "Inspector Drawer"),
                      Drawer.Side.RIGHT,
                      400,
                      Ui.column(
                          14,
                          Ui.muted(
                              tr(
                                  "Drawer плавно выезжает сбоку и закрывается по клику на фон или Esc.",
                                  "Drawer slides over smoothly from either edge and closes on backdrop click or Escape.")),
                          details),
                      closeAction);
              ref[0].show();
            });

    var popover =
        new Popover(
            Ui.column(
                8,
                Ui.label(tr("Быстрый поповер", "Anchored Popover"), "strong"),
                Ui.muted(
                    tr(
                        "Наследует двойную рамку и активную тему (Light/Dark/Kids).",
                        "Inherits double-frame styling and active Light/Dark/Kids theme.")),
                Ui.code("new Popover(node).toggle(btn)")));
    var popoverBtn = Ui.buttonWithIcon("Popover", Icons.INFO, () -> {});
    popoverBtn.setOnAction(e -> popover.toggle(popoverBtn));

    var paletteBtn =
        Ui.subtleButton(
            "Command Palette (Ctrl+K)", () -> commandPalette.show(shell.getScene()));

    var toastSuccessBtn =
        Ui.successButton(
            "Toast: Success",
            () ->
                shell.showToast(
                    tr("Сохранено!", "Saved!"),
                    tr("Настройки успешно применены.", "Preferences applied cleanly."),
                    WorkspaceShell.ToastTone.SUCCESS));
    var toastWarnBtn =
        Ui.button(
            "Toast: Warning",
            () ->
                shell.showToast(
                    tr("Медленное соединение", "High latency"),
                    tr("Пинг до сервера 340 мс.", "Upstream latency is 340 ms."),
                    WorkspaceShell.ToastTone.WARNING));

    var overlaysCard =
        Ui.card(
            Ui.sectionHeading(tr("Интерактивные оверлеи и Тосты", "Interactive Overlays & Toasts")),
            new FlowPane(
                10,
                10,
                formModalBtn,
                confirmBtn,
                rightDrawerBtn,
                popoverBtn,
                paletteBtn,
                toastSuccessBtn,
                toastWarnBtn));

    // 2. Wizard StepIndicator + ProgressRings
    var stepper =
        new StepIndicator(
            List.of(
                tr("Архитектура", "Architecture"),
                tr("Токены темы", "Theme Tokens"),
                tr("Компоненты", "Components"),
                tr("Релиз", "Release")));
    stepper.setActiveStep(2);

    var ring1 = new ProgressRing(92, 8, 0.84);
    var ring2 = new ProgressRing(92, 8, 0.62);
    var prevStep = Ui.button(tr("← Назад", "← Back"), () -> stepper.setActiveStep(stepper.getActiveStep() - 1));
    var nextStep =
        Ui.primaryButton(
            tr("Далее →", "Next →"),
            () -> {
              stepper.setActiveStep(stepper.getActiveStep() + 1);
              ring1.setProgress((stepper.getActiveStep() + 1) / 4.0, true);
            });

    var stepperCard =
        Ui.card(
            Ui.sectionHeading(tr("Пошаговый мастер (StepIndicator) и Кольца прогресса", "Wizard Stepper & Progress Rings")),
            stepper,
            Ui.divider(),
            Ui.row(20, ring1, ring2, Ui.spacer(), prevStep, nextStep));

    // 3. Callouts & Notices (Left) + Accordion & Timeline (Right)
    var calloutsCol =
        Ui.column(
            12,
            new Callout(
                Callout.Tone.INFO,
                tr("Модульная изоляция", "Modular Isolation"),
                tr(
                    "Подключайте только нужные модули (deskui-core, deskui-controls) или весь набор через deskui-all.",
                    "Depend on individual modules (deskui-core, deskui-controls) or pull everything via deskui-all."),
                true),
            new Callout(
                Callout.Tone.SUCCESS,
                tr("Готово к продакшену", "Production Ready"),
                tr(
                    "Все Canvas-компоненты автоматически перерисовываются при смене темы.",
                    "All Canvas components repaint automatically when themes or color modes change."),
                false),
            new Callout(
                Callout.Tone.WARNING,
                tr("Обратите внимание", "Heads up"),
                tr("Уведомление можно закрыть кнопкой справа.", "Dismissible callouts collapse cleanly."),
                true),
            Ui.notice(tr("Компактная плашка Ui.notice(...) для быстрых подсказок.", "Compact Ui.notice(...) banner for inline hints."), Ui.NoticeTone.DANGER));

    var accordion =
        new AccordionPane(true)
            .addSection(
                tr("Как создать собственную тему?", "How do I build a custom theme?"),
                Ui.muted(
                    tr(
                        "Реализуйте интерфейс DeskTheme или используйте CustomDeskTheme.builder(\"id\", \"Name\") и вызовите DeskThemeManager.setTheme(...).",
                        "Implement DeskTheme or use CustomDeskTheme.builder(\"id\", \"Name\") and call DeskThemeManager.setTheme(...).")),
                true)
            .addSection(
                tr("Поддерживается ли тёмная тема из коробки?", "Is Dark Mode built in out of the box?"),
                Ui.muted(
                    tr(
                        "Да! Любая тема поддерживает ColorMode.LIGHT и ColorMode.DARK, а WorkspaceShell.addColorModeToggle() добавляет переключатель в шапку.",
                        "Yes! Every theme supports ColorMode.LIGHT and ColorMode.DARK, and WorkspaceShell.addColorModeToggle() adds a header button.")),
                false)
            .addSection(
                tr("Останавливаются ли анимации скелетонов вне экрана?", "Do shimmer skeletons stop off-screen?"),
                Ui.muted(
                    tr(
                        "Да, AnimationTimer автоматически останавливается при удалении узла со сцены (нулевая утечка CPU/памяти).",
                        "Yes, AnimationTimer automatically stops whenever detached from the Scene (zero CPU/memory leaks).")),
                false);

    var timeline =
        new TimelineView()
            .addEntry(
                "DeskUI 2.0 Architecture",
                tr("Разделение на 8 модулей и система токенов", "Split into 8 modules & semantic CSS tokens"),
                "10:00",
                TimelineView.Tone.SUCCESS)
            .addEntry(
                "Kids Arcade Theme Pack",
                tr("Добавлен шрифт Nunito и тактильные 3D-кнопки", "Bundled Nunito font & tactile 3D arcade buttons"),
                "12:30",
                TimelineView.Tone.ACCENT)
            .addEntry(
                "Light & Dark Modes",
                tr("Адаптация Canvas-графиков и скелетонов", "Adapted Canvas charts, dividers & skeletons"),
                "15:45",
                TimelineView.Tone.WARNING);

    var rightCol =
        Ui.column(
            16,
            Ui.card(Ui.sectionHeading("AccordionPane"), accordion),
            Ui.card(Ui.sectionHeading("TimelineView"), timeline));

    // 4. Shimmer Skeletons & EmptyState
    var skeletonCard =
        Ui.card(
            Ui.sectionHeading(tr("Шиммер-скелетоны загрузки (адаптируются к Light/Dark/Kids)", "Theme-Aware Shimmer Skeletons")),
            Skeletons.bars(),
            Skeletons.table(tr("Модуль", "Module"), tr("Пакет", "Package"), tr("Статус", "Status")));

    var emptyState =
        new EmptyState(
            Icons.FOLDER,
            tr("Нет закреплённых отчётов", "No pinned reports yet"),
            tr(
                "Компонент EmptyState оформляет пустые списки и экраны первого запуска.",
                "EmptyState provides a clean dashed placeholder for zero-data screens."),
            Ui.primaryButton(
                tr("Создать первый отчёт", "Create First Report"),
                Icons.ADD,
                () ->
                    shell.showToast(
                        tr("Отчёт создан", "Report created"),
                        "Q4-Summary.pdf",
                        WorkspaceShell.ToastTone.SUCCESS)));

    return Ui.column(
        18,
        heading,
        overlaysCard,
        stepperCard,
        new ResponsiveColumns(Ui.card(Ui.sectionHeading("Callout & Notices"), calloutsCol), rightCol, 48, 860, 18),
        new ResponsiveColumns(skeletonCard, emptyState, 54, 860, 18));
  }
}
