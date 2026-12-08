package ru.chelgu.alg5.ui;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;
import ru.chelgu.alg5.analysis.BenchmarkPoint;
import ru.chelgu.alg5.analysis.BenchmarkResult;
import ru.chelgu.alg5.analysis.ComplexityBenchmark;
import ru.chelgu.alg5.analysis.ComplexityKind;
import ru.chelgu.alg5.analysis.Density;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Вкладка анализа теоретической и экспериментальной сложности алгоритмов. */
public final class ComplexityView extends BorderPane {
    private final ComboBox<ComplexityKind> algorithm = new ComboBox<>();
    private final ComboBox<Density> density = new ComboBox<>();
    private final Slider maxVertices = new Slider(20, 200, 100);
    private final Label maxValue = Ui.label("100", "speed-value");
    private final CheckBox logScale = new CheckBox("Логарифмическая шкала");
    private final Button build = new Button("Построить эксперимент");
    private final ProgressIndicator progress = new ProgressIndicator();
    private final Label status = Ui.label("", "complexity-status");
    private final LineChart<Number, Number> theoryChart = createChart(false);
    private final LineChart<Number, Number> experimentChart = createChart(true);
    private final TableView<BenchmarkPoint> table = new TableView<>();
    private final ObservableList<BenchmarkPoint> rows = FXCollections.observableArrayList();
    private final Label algorithmName = Ui.label("", "card-title");
    private final Label timeFormula = Ui.label("", "complexity-formula");
    private final Label memory = Ui.label("", "caption");
    private final Label densityFormula = Ui.label("", "info-badge");
    private final Label description = Ui.caption("");

    private BenchmarkResult result;
    private boolean running;
    private boolean autoStarted;

    public ComplexityView() {
        getStyleClass().add("complexity-view");
        setPadding(new Insets(10, 14, 12, 14));

        algorithm.getItems().setAll(ComplexityKind.values());
        algorithm.setValue(ComplexityKind.BFS);
        algorithm.getStyleClass().add("app-combo");
        algorithm.setMaxWidth(Double.MAX_VALUE);

        density.getItems().setAll(Density.values());
        density.setValue(Density.SPARSE);
        density.getStyleClass().add("app-combo");
        density.setMaxWidth(Double.MAX_VALUE);

        maxVertices.setBlockIncrement(5);
        maxVertices.setMajorTickUnit(20);
        maxVertices.setMinorTickCount(3);
        maxVertices.setShowTickMarks(true);
        maxVertices.setShowTickLabels(false);
        maxVertices.getStyleClass().add("speed-slider");

        experimentChart.getStyleClass().add("experiment-chart");
        logScale.getStyleClass().add("complexity-check");
        progress.getStyleClass().add("complexity-progress");
        progress.setPrefSize(30, 30);
        progress.setMaxSize(30, 30);
        progress.setVisible(false);
        progress.setManaged(false);

        build.getStyleClass().addAll("primary-button", "wide-button");
        build.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(build, Priority.ALWAYS);
        build.setOnAction(event -> runBenchmark());

        table.getStyleClass().add("matrix-table");
        table.setItems(rows);
        table.setFixedCellSize(28);
        table.setPrefHeight(250);
        table.setMinHeight(180);
        table.setMaxHeight(Double.MAX_VALUE);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(Ui.caption("Нажмите «Построить эксперимент»."));
        configureTable();

        setTop(header());
        setCenter(buildMain());
        BorderPane.setMargin(getCenter(), new Insets(8, 0, 0, 0));

        algorithm.valueProperty().addListener((obs, oldValue, newValue) -> {
            updateControlsForAlgorithm();
            updateInfo();
            invalidateExperiment("Параметры изменены. Нажмите «Построить эксперимент».");
            updateTheoryChart();
        });
        density.valueProperty().addListener((obs, oldValue, newValue) -> {
            updateInfo();
            invalidateExperiment("Параметры изменены. Нажмите «Построить эксперимент».");
            updateTheoryChart();
        });
        maxVertices.valueProperty().addListener((obs, oldValue, newValue) -> {
            updateMaxValue();
            invalidateExperiment("Размер изменён. Нажмите «Построить эксперимент».");
            updateTheoryChart();
        });
        logScale.selectedProperty().addListener((obs, oldValue, newValue) -> {
            updateTheoryChart();
            updateExperimentChart();
        });
        visibleProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue && !autoStarted) {
                autoStarted = true;
                Platform.runLater(this::runBenchmark);
            }
        });

        updateControlsForAlgorithm();
        updateInfo();
        updateTheoryChart();
        status.setText("Теория строится сразу, эксперимент — по кнопке.");
    }

    private Node header() {
        Label number = Ui.label("05", "task-number");
        Label title = Ui.label("Анализ сложности", "task-title");
        Label subtitle = Ui.label("Теоретические оценки и эксперимент на синтетических графах",
                "task-subtitle");
        VBox titles = new VBox(2, title, subtitle);
        HBox left = new HBox(13, number, titles);
        left.setAlignment(Pos.CENTER_LEFT);
        Label badge = Ui.label("ТЕОРИЯ + ЭКСПЕРИМЕНТ", "header-badge");
        HBox header = new HBox(8, left, Ui.spacer(), badge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("task-header");
        return header;
    }

    private Node buildMain() {
        VBox left = new VBox(9, controlCard());
        left.setPrefWidth(272);
        left.setMinWidth(228);
        left.setMaxWidth(294);
        ScrollPane leftScroll = new ScrollPane(left);
        leftScroll.setFitToWidth(true);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        leftScroll.getStyleClass().add("left-scroll");
        leftScroll.setPrefWidth(280);
        leftScroll.setMinWidth(234);
        leftScroll.setMaxWidth(300);

        VBox theoryCard = chartCard("ТЕОРЕТИЧЕСКАЯ ОЦЕНКА",
                "Как растёт оценка числа операций при выбранной плотности.", theoryChart);
        VBox experimentCard = chartCard("ЭКСПЕРИМЕНТ",
                "Сколько шагов визуализации создаёт алгоритм на синтетических графах.", experimentChart);
        VBox charts = new VBox(10, theoryCard, experimentCard);
        HBox.setHgrow(charts, Priority.ALWAYS);
        VBox.setVgrow(theoryCard, Priority.ALWAYS);
        VBox.setVgrow(experimentCard, Priority.ALWAYS);
        charts.setMinWidth(298);

        VBox info = infoCard();
        VBox measurements = tableCard();
        VBox right = new VBox(10, info, measurements);
        right.setPrefWidth(380);
        right.setMinWidth(330);
        right.setMaxWidth(430);
        VBox.setVgrow(measurements, Priority.ALWAYS);

        HBox main = new HBox(10, leftScroll, charts, right);
        main.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(main, Priority.ALWAYS);
        return main;
    }

    private VBox controlCard() {
        VBox card = Ui.card("complexity-card");
        Label eyebrow = Ui.label("ПАРАМЕТРЫ", "eyebrow");
        Label title = Ui.label("Что исследуем", "card-title");

        HBox maxRow = new HBox(8, maxVertices, maxValue);
        maxRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(maxVertices, Priority.ALWAYS);
        maxValue.setMinWidth(40);

        HBox buildRow = new HBox(10, build, progress);
        buildRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                eyebrow,
                title,
                field("Алгоритм", algorithm),
                field("Плотность графа", density),
                field("Максимальное число вершин", maxRow),
                logScale,
                buildRow,
                status,
                Ui.caption("Эксперимент считает количество шагов визуализации. "
                        + "Время в таблице включает построение шагов и зависит от компьютера."),
                Ui.caption("Для устойчивости интерфейса размер эксперимента ограничен: "
                        + "плотные графы и Эдмондс—Карп считаются на меньшем диапазоне V.")
        );
        return card;
    }

    private VBox infoCard() {
        VBox card = Ui.card("complexity-card");
        Label eyebrow = Ui.label("ФОРМУЛА", "eyebrow");
        timeFormula.getStyleClass().add("complexity-formula");
        description.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().addAll(eyebrow, algorithmName, timeFormula, memory, densityFormula, description);
        return card;
    }

    private VBox tableCard() {
        VBox card = Ui.card("complexity-card");
        Label eyebrow = Ui.label("ЗАМЕРЫ", "eyebrow");
        Label title = Ui.label("Экспериментальные точки", "card-title");
        VBox.setVgrow(table, Priority.ALWAYS);
        card.getChildren().addAll(eyebrow, title, table);
        return card;
    }

    private VBox chartCard(String title, String subtitle, LineChart<Number, Number> chart) {
        VBox card = Ui.card("complexity-chart-card");
        Label eyebrow = Ui.label(title, "eyebrow");
        Label caption = Ui.caption(subtitle);
        VBox.setVgrow(chart, Priority.ALWAYS);
        card.getChildren().addAll(eyebrow, caption, chart);
        return card;
    }

    private VBox field(String title, Node control) {
        Label label = Ui.label(title, "field-label");
        VBox box = new VBox(4, label, control);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private void configureTable() {
        TableColumn<BenchmarkPoint, Number> vertices = new TableColumn<>("V");
        vertices.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().vertices()));
        vertices.setPrefWidth(54);

        TableColumn<BenchmarkPoint, Number> edges = new TableColumn<>("E");
        edges.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().edges()));
        edges.setPrefWidth(62);

        TableColumn<BenchmarkPoint, Number> steps = new TableColumn<>("Шаги");
        steps.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().steps()));
        steps.setPrefWidth(100);

        TableColumn<BenchmarkPoint, String> time = new TableColumn<>("Время, мс");
        time.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                String.format(Locale.ROOT, "%.2f", data.getValue().millis())));
        time.setPrefWidth(100);

        table.getColumns().addAll(vertices, edges, steps, time);
    }

    private void updateControlsForAlgorithm() {
        ComplexityKind kind = algorithm.getValue();
        if (kind == null) {
            return;
        }
        maxVertices.setMax(kind.maxVertices());
        if (maxVertices.getValue() > kind.maxVertices()) {
            maxVertices.setValue(kind.maxVertices());
        }
        if (maxVertices.getValue() < 20) {
            maxVertices.setValue(20);
        }
        updateMaxValue();
    }

    private void updateMaxValue() {
        maxValue.setText(Integer.toString((int) Math.round(maxVertices.getValue())));
    }

    private void updateInfo() {
        ComplexityKind kind = algorithm.getValue();
        Density densityValue = density.getValue();
        if (kind == null || densityValue == null) {
            return;
        }
        algorithmName.setText(kind.title());
        timeFormula.setText(kind.timeComplexity());
        memory.setText("Память: " + kind.memoryComplexity());
        densityFormula.setText(densityValue.label() + " · " + densityValue.edgeFormula());
        description.setText(kind.description());
    }

    private void updateTheoryChart() {
        ComplexityKind kind = algorithm.getValue();
        Density densityValue = density.getValue();
        if (kind == null || densityValue == null) {
            return;
        }
        int maxV = Math.max(20, (int) Math.round(maxVertices.getValue()));
        int step = Math.max(1, maxV / 40);
        List<XYChart.Data<Number, Number>> points = new ArrayList<>();
        int last = 0;
        for (int v = Math.max(5, step); v <= maxV; v += step) {
            points.add(theoryPoint(kind, densityValue, v));
            last = v;
        }
        if (last != maxV) {
            points.add(theoryPoint(kind, densityValue, maxV));
        }
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(kind.shortTitle() + " · " + densityValue.label());
        series.getData().addAll(points);
        theoryChart.getData().clear();
        theoryChart.getData().add(series);
        configureAxes(theoryChart, "Число операций (оценка)");
    }

    private XYChart.Data<Number, Number> theoryPoint(ComplexityKind kind, Density densityValue, int v) {
        double edges = densityValue.theoreticalEdges(v);
        double operations = kind.operations(v, edges);
        double plotted = logScale.isSelected() ? Math.log10(1 + operations) : operations;
        return new XYChart.Data<>(v, plotted);
    }

    private void updateExperimentChart() {
        experimentChart.getData().clear();
        if (result == null) {
            return;
        }
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Шаги визуализации");
        for (BenchmarkPoint point : result.points()) {
            double value = logScale.isSelected()
                    ? Math.log10(1 + point.steps())
                    : point.steps();
            series.getData().add(new XYChart.Data<>(point.vertices(), value));
        }
        experimentChart.getData().add(series);
        configureAxes(experimentChart, "Шаги визуализации");
    }

    private void configureAxes(LineChart<Number, Number> chart, String yLabel) {
        NumberAxis xAxis = (NumberAxis) chart.getXAxis();
        NumberAxis yAxis = (NumberAxis) chart.getYAxis();
        xAxis.setLabel("V — число вершин");
        yAxis.setLabel(logScale.isSelected() ? "log₁₀(" + yLabel + " + 1)" : yLabel);
        yAxis.setForceZeroInRange(!logScale.isSelected());
        xAxis.setTickLabelFormatter(compactFormatter(false));
        yAxis.setTickLabelFormatter(compactFormatter(logScale.isSelected()));
    }

    private void invalidateExperiment(String message) {
        result = null;
        rows.clear();
        experimentChart.getData().clear();
        if (!running) {
            status.setText(message);
        }
    }

    private void runBenchmark() {
        if (running) {
            return;
        }
        ComplexityKind kind = algorithm.getValue();
        Density densityValue = density.getValue();
        if (kind == null || densityValue == null) {
            return;
        }
        int limit = Math.max(20, (int) Math.round(maxVertices.getValue()));
        running = true;
        setControlsDisabled(true);
        progress.setVisible(true);
        progress.setManaged(true);
        progress.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        status.setText("Считаем эксперимент…");

        Task<BenchmarkResult> task = new Task<>() {
            @Override
            protected BenchmarkResult call() {
                return ComplexityBenchmark.benchmark(kind, densityValue, limit, System.nanoTime(),
                        fraction -> updateProgress(fraction, 1));
            }
        };
        progress.progressProperty().bind(task.progressProperty());
        task.setOnSucceeded(event -> {
            result = task.getValue();
            rows.setAll(result.points());
            updateExperimentChart();
            BenchmarkPoint lastPoint = result.points().isEmpty()
                    ? null : result.points().get(result.points().size() - 1);
            status.setText("Готово: " + result.points().size() + " точек"
                    + (lastPoint == null ? "." : ", до V=" + lastPoint.vertices()
                    + ", E=" + lastPoint.edges() + "."));
            finishBenchmark();
        });
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            String message = error == null || error.getMessage() == null
                    ? "Не удалось выполнить эксперимент." : error.getMessage();
            status.setText("Ошибка: " + message);
            Dialogs.error(owner(), "Ошибка эксперимента", message);
            finishBenchmark();
        });
        Thread worker = new Thread(task, "complexity-benchmark");
        worker.setDaemon(true);
        worker.start();
    }

    private void finishBenchmark() {
        progress.progressProperty().unbind();
        progress.setProgress(0);
        progress.setVisible(false);
        progress.setManaged(false);
        setControlsDisabled(false);
        running = false;
    }

    private void setControlsDisabled(boolean disabled) {
        algorithm.setDisable(disabled);
        density.setDisable(disabled);
        maxVertices.setDisable(disabled);
        build.setDisable(disabled);
    }

    private Window owner() {
        return getScene() == null ? null : getScene().getWindow();
    }

    private static LineChart<Number, Number> createChart(boolean symbols) {
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setForceZeroInRange(true);
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCreateSymbols(symbols);
        chart.setAlternativeColumnFillVisible(false);
        chart.setAlternativeRowFillVisible(false);
        chart.setHorizontalGridLinesVisible(true);
        chart.setVerticalGridLinesVisible(true);
        chart.setMinHeight(220);
        chart.setPrefHeight(280);
        chart.setPadding(new Insets(4, 4, 0, 4));
        chart.getStyleClass().add("complexity-chart");
        return chart;
    }

    private static StringConverter<Number> compactFormatter(boolean log) {
        return new StringConverter<>() {
            @Override
            public String toString(Number value) {
                if (value == null) {
                    return "";
                }
                double number = value.doubleValue();
                if (log) {
                    return String.format(Locale.ROOT, "%.0f", number);
                }
                if (Math.abs(number) >= 1_000_000_000) {
                    return String.format(Locale.ROOT, "%.1fB", number / 1_000_000_000);
                }
                if (Math.abs(number) >= 1_000_000) {
                    return String.format(Locale.ROOT, "%.1fM", number / 1_000_000);
                }
                if (Math.abs(number) >= 1_000) {
                    return String.format(Locale.ROOT, "%.1fk", number / 1_000);
                }
                if (Math.abs(number - Math.rint(number)) < 1.0e-9) {
                    return Long.toString(Math.round(number));
                }
                return String.format(Locale.ROOT, "%.1f", number);
            }

            @Override
            public Number fromString(String text) {
                return 0;
            }
        };
    }
}
