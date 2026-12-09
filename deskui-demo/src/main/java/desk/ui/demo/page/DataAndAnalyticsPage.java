package desk.ui.demo.page;

import desk.ui.chart.Charts;
import desk.ui.chart.Charts.BarRow;
import desk.ui.chart.Charts.Segment;
import desk.ui.chart.Charts.TimePoint;
import desk.ui.chart.Sparkline;
import desk.ui.control.display.StatusChip;
import desk.ui.control.feedback.Skeletons;
import desk.ui.control.input.SearchBar;
import desk.ui.core.Ui;
import desk.ui.data.DataTable;
import desk.ui.data.PaginationBar;
import desk.ui.icon.Icons;
import desk.ui.layout.ResponsiveColumns;
import desk.ui.layout.ResponsiveGrid;
import desk.ui.layout.WorkspaceShell;
import desk.ui.util.SearchHighlight;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static desk.ui.demo.DeskDemoApp.tr;

/**
 * Showcase of {@link DataTable} (live search highlighting, column visibility gear menu, inline
 * sparklines, status chips, synchronized pagination, shimmer loading state) and {@link Charts}.
 */
public final class DataAndAnalyticsPage {
  public record ServiceRow(
      String name,
      String module,
      String latency,
      StatusChip.Tone tone,
      String statusText,
      List<Double> trend) {}

  private DataAndAnalyticsPage() {}

  public static Node create(WorkspaceShell shell) {
    var heading =
        Ui.pageHeading(
            tr("Таблицы данных и Интерактивные графики", "Data Tables & Interactive Analytics"),
            tr(
                "Выделите область мышью на графике тренда для зума периода, скройте столбцы через шестерёнку в шапке таблицы или включите режим скелетона.",
                "Drag across a trend chart to brush-zoom a date range, toggle table columns via the header gear icon, or test shimmer table loading."));

    // 1. Analytics Charts Grid
    var baseDate = LocalDate.now().minusDays(13).atStartOfDay();
    var points = new ArrayList<TimePoint>();
    long[] p1 = {120, 148, 136, 175, 190, 215, 205, 240, 265, 250, 290, 318, 305, 348};
    long[] p2 = {80, 95, 102, 110, 128, 134, 140, 152, 160, 172, 185, 198, 210, 226};
    for (int i = 0; i < p1.length; i++) {
      points.add(new TimePoint(baseDate.plusDays(i), p1[i], p2[i], false));
    }

    var dualTrend =
        Charts.dualTrendCard(
            tr("Активные сессии (выделите мышью для зума)", "Active Sessions (drag to brush-zoom)"),
            "Desktop",
            "legend-blue",
            null,
            "Classroom",
            "legend-green",
            null,
            points,
            range ->
                shell.showToast(
                    tr("Выбран диапазон на графике", "Chart range zoomed"),
                    range.from() + " — " + range.to(),
                    WorkspaceShell.ToastTone.INFO));

    var ringGauge =
        Charts.ringCard(
            tr("Успешных ответов", "Accuracy Score"), 432, 480, null);

    var heroCounter =
        Charts.heroMetricCard(
            tr("Решено задач за неделю", "Problems Solved This Week"),
            1_840,
            Icons.TROPHY,
            tr("+18% к прошлой неделе", "+18% vs last week"));

    var chartsTop = new ResponsiveGrid(260, 3, dualTrend, ringGauge, heroCounter);

    var distBar =
        Charts.segmentedBarCard(
            tr("Распределение компонентов по модулям", "Component Distribution Across Modules"),
            List.of(
                new Segment("deskui-controls", 22, "segment-blue", "#3b8eff"),
                new Segment("deskui-core", 9, "segment-green", "#15977c"),
                new Segment("deskui-layout", 5, "segment-amber", "#e27e35"),
                new Segment("deskui-data & charts", 5, "segment-red", "#c94a45")));

    var hBars =
        Charts.horizontalBarsCard(
            tr("Производительность рендеринга (FPS / сцены)", "Rendering Throughput"),
            "Light",
            "Dark",
            List.of(
                new BarRow("Studio", 60, 60),
                new BarRow("Kids", 60, 60),
                new BarRow("Table", 59, 60),
                new BarRow("Charts", 60, 59)),
            true);

    var chartsMid = new ResponsiveColumns(distBar, hBars, 52, 860, 16);

    // 2. Interactive DataTable + SearchHighlight + PaginationBar
    List<ServiceRow> allRows = sampleRows();
    var queryField = new TextField();
    var table = new TableView<ServiceRow>();

    var colName = DataTable.column(tr("Компонент", "Component"), ServiceRow::name, 190);
    var colModule = DataTable.column(tr("Модуль", "Module"), ServiceRow::module, 160);
    DataTable.highlight(colName, queryField.textProperty(), "table-text");
    DataTable.highlight(colModule, queryField.textProperty(), "muted");

    var colTrend =
        DataTable.<ServiceRow>graphicColumn(
            tr("Динамика", "Trend"), 120, false, row -> new Sparkline(row.trend(), 88, 24));
    var colLatency = DataTable.column(tr("Отклик", "Render Time"), ServiceRow::latency, 110);
    var colStatus =
        DataTable.badgeColumn(
            tr("Статус", "Status"), ServiceRow::statusText, ServiceRow::tone, 130);
    var colAction =
        DataTable.<ServiceRow>actionColumn(
            "",
            tr("Инфо", "Inspect"),
            row ->
                shell.showToast(
                    row.name(),
                    tr("Модуль: ", "Module: ") + row.module() + " • " + row.latency(),
                    WorkspaceShell.ToastTone.INFO),
            105);

    table.getColumns().addAll(List.of(colName, colModule, colTrend, colLatency, colStatus, colAction));
    DataTable.configure(table, tr("Ничего не найдено", "No matching components"), 44);

    var pageModel = new PaginationBar.Model(1, 10);
    var pagination = new PaginationBar(pageModel, "components", "Bottom", List.of(5, 10, 25));

    boolean[] loadingMode = {false};
    Runnable refreshTable =
        () -> {
          if (loadingMode[0]) return;
          String q = queryField.getText();
          List<ServiceRow> filtered =
              allRows.stream()
                  .filter(r -> SearchHighlight.matches(q, r.name(), r.module(), r.statusText()))
                  .toList();
          pageModel.setCount(filtered.size());
          int from = Math.max(0, (pageModel.page() - 1) * pageModel.size());
          int to = Math.min(filtered.size(), from + pageModel.size());
          DataTable.updateRows(table, from < to ? filtered.subList(from, to) : List.of());
        };

    pageModel.onChange(refreshTable);
    queryField
        .textProperty()
        .addListener(
            (o, a, b) -> {
              pageModel.reset();
              refreshTable.run();
            });

    var shimmerToggleBtn =
        Ui.buttonWithIcon(
            tr("Тест загрузки (Skeleton)", "Toggle Shimmer Loading"),
            Icons.REFRESH,
            () -> {
              loadingMode[0] = !loadingMode[0];
              if (loadingMode[0]) {
                Skeletons.showTableLoading(table, 6);
              } else {
                table.setPlaceholder(Ui.label(tr("Ничего не найдено", "No matching components"), "chart-empty"));
                refreshTable.run();
              }
            });

    var searchBox =
        SearchBar.create(queryField, "tableSearch", "clearTableSearch", refreshTable, refreshTable);
    var toolbar = SearchBar.toolbar(searchBox, shimmerToggleBtn);

    refreshTable.run();

    var tableCard =
        Ui.card(
            Ui.sectionHeading(
                tr("Реестр компонентов DeskUI (DataTable + SearchHighlight + PaginationBar)", "DeskUI Component Registry")),
            toolbar,
            table,
            pagination);

    return Ui.column(18, heading, chartsTop, chartsMid, tableCard);
  }

  private static List<ServiceRow> sampleRows() {
    return List.of(
        new ServiceRow("WorkspaceShell", "deskui-layout", "0.4 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(3.0, 4.0, 4.2, 4.8, 5.0, 5.2)),
        new ServiceRow("DeskThemeManager", "deskui-core", "0.2 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(2.0, 3.0, 3.5, 4.0, 4.6, 5.0)),
        new ServiceRow("KidsTheme (10+)", "deskui-theme-kids", "0.5 ms", StatusChip.Tone.INFO, "New 2.0", List.of(1.0, 2.5, 3.8, 4.5, 5.4, 6.0)),
        new ServiceRow("DataTable", "deskui-data", "0.8 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(4.0, 4.1, 4.3, 4.2, 4.5, 4.7)),
        new ServiceRow("TrendPlot & Charts", "deskui-charts", "0.7 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(3.2, 3.8, 3.6, 4.4, 4.9, 5.3)),
        new ServiceRow("HeatmapGrid", "deskui-charts", "0.3 ms", StatusChip.Tone.INFO, "New 2.0", List.of(1.5, 2.2, 3.0, 3.9, 4.4, 5.1)),
        new ServiceRow("ModalDialog", "deskui-controls", "0.3 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(4.0, 4.0, 4.2, 4.3, 4.5, 4.5)),
        new ServiceRow("Drawer & Popover", "deskui-controls", "0.3 ms", StatusChip.Tone.INFO, "New 2.0", List.of(1.2, 2.0, 2.9, 3.7, 4.5, 4.9)),
        new ServiceRow("CommandPalette", "deskui-controls", "0.3 ms", StatusChip.Tone.INFO, "New 2.0", List.of(1.0, 1.8, 2.7, 3.5, 4.2, 4.8)),
        new ServiceRow("SelectableTile", "deskui-controls", "0.2 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(3.5, 3.9, 4.1, 4.6, 4.9, 5.5)),
        new ServiceRow("AnswerInputField", "deskui-controls", "0.2 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(3.0, 3.4, 3.9, 4.3, 4.8, 5.2)),
        new ServiceRow("KeyPad & Rating", "deskui-controls", "0.2 ms", StatusChip.Tone.INFO, "New 2.0", List.of(1.0, 2.1, 3.2, 4.0, 4.7, 5.4)),
        new ServiceRow("DateRangePicker", "deskui-controls", "0.6 ms", StatusChip.Tone.SUCCESS, "Ready", List.of(3.8, 3.9, 4.0, 4.2, 4.1, 4.4)));
  }
}
