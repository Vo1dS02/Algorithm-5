package ru.chelgu.alg5.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import ru.chelgu.alg5.algorithms.StepSupport;
import ru.chelgu.alg5.io.GraphIO;
import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Step;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

/** Общий каркас задания: редактор, холст, панель шагов и файловые операции. */
public abstract class AbstractTaskView extends BorderPane {
    protected final Graph graph;
    protected final GraphView canvas;
    protected final EditorSidebar editor;
    protected final StepPanel stepPanel;
    protected final PlaybackBar playback;
    protected final VBox algorithmBody = new VBox(9);
    protected final VBox fileExtras = new VBox(7);
    protected final Label canvasStatus = new Label("Готово.");
    private final Label statusDot = Ui.label("●", "status-dot");
    private final Label graphName = Ui.label("", "canvas-graph-name");
    private final Label metaChips = Ui.label("", "canvas-meta");
    private final Label fileLabel = Ui.label("Новый граф", "file-name");
    private final boolean showWeight;
    private final boolean showCapacity;
    private final Boolean forcedDirected;
    private final double defaultCapacity;
    private final String startDirectory;
    private final Deque<Graph> undoStack = new ArrayDeque<>();
    private Graph lastGraphSnapshot;
    private Button undoButton;
    private ScrollPane leftScroll;
    private VBox leftColumn;

    protected AlgorithmRun run;
    protected int currentStep = -1;

    protected AbstractTaskView(String index, String title, String subtitle, Graph graph,
                               boolean showWeight, boolean showCapacity, Boolean forcedDirected,
                               boolean directedEditable, double defaultCapacity) {        this.graph = graph;
        this.showWeight = showWeight;
        this.showCapacity = showCapacity;
        this.forcedDirected = forcedDirected;
        this.defaultCapacity = defaultCapacity;
        this.startDirectory = Path.of("samples").toAbsolutePath().toString();
        if (forcedDirected != null) {
            graph.setDirected(forcedDirected);
        }

        getStyleClass().add("task-view");
        setPadding(new Insets(10, 14, 12, 14));
        canvas = new GraphView(graph);
        editor = new EditorSidebar(graph, canvas, showWeight, showCapacity, directedEditable);
        stepPanel = new StepPanel("Запустите алгоритм, затем используйте кнопки «Шаг», «Авто» и «Сброс». Скорость меняется ползунком.");
        playback = new PlaybackBar();

        setTop(taskHeader(index, title, subtitle));
        setCenter(buildMain());
        BorderPane.setMargin(getCenter(), new Insets(8, 0, 0, 0));

        editor.setListener(new EditorSidebar.Listener() {
            @Override
            public void graphChanged() {
                internalGraphChanged();
            }

            @Override
            public void matrixRequested() {
                MatrixDialog.show(graph, owner(), forceCapacity());
            }

            @Override
            public void edgeRequested(String from, String to) {
                createEdge(from, to);
            }

            @Override
            public void status(String text) {
                setStatus(text);
            }

            @Override
            public void selectionChanged() {
                scrollToEditor();
            }
        });
        playback.setListener(new PlaybackBar.Listener() {
            @Override
            public void onStep(int stepIndex) {
                if (stepIndex < 0) {
                    resetVisualization("Визуализация сброшена", "Нажмите «Шаг», чтобы начать показ с первого шага.");
                } else {
                    showStep(stepIndex);
                }
            }

            @Override
            public void onReset() {
                resetVisualization("Визуализация сброшена", "Нажмите «Шаг», чтобы начать показ с первого шага.");
            }
        });

        if (showCapacity) {
            canvas.setEdgeLabeler(edge -> StepSupport.num(edge.getFlow()) + "/" + StepSupport.num(edge.getCapacity()));
        } else {
            canvas.setEdgeLabeler(edge -> "w=" + StepSupport.num(edge.getWeight()));
        }
        canvas.setMode(GraphView.Mode.SELECT);
        refreshMeta();
        playback.setRun(0);
        lastGraphSnapshot = graph.copy();
        updateUndoButton();
    }

    private Node taskHeader(String index, String title, String subtitle) {
        Label number = Ui.label(index, "task-number");
        Label titleLabel = Ui.label(title, "task-title");
        Label subtitleLabel = Ui.label(subtitle, "task-subtitle");
        VBox titles = new VBox(2, titleLabel, subtitleLabel);
        HBox left = new HBox(13, number, titles);
        left.setAlignment(Pos.CENTER_LEFT);
        Button legend = new Button("Легенда");
        legend.getStyleClass().addAll("ghost-button", "small-button");
        legend.setTooltip(new Tooltip("Обозначения и как пользоваться"));
        legend.setOnAction(event -> LegendDialog.show(owner(), index));
        undoButton = new Button("↶  Отменить");
        undoButton.getStyleClass().addAll("ghost-button", "small-button");
        undoButton.setTooltip(new Tooltip("Отменить последнее изменение графа"));
        undoButton.setOnAction(event -> undoGraphChange());
        Label badge = Ui.label("ПОШАГОВАЯ ВИЗУАЛИЗАЦИЯ", "header-badge");
        HBox header = new HBox(8, left, Ui.spacer(), legend, undoButton, badge);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("task-header");
        return header;
    }

    private Node buildMain() {
        leftColumn = new VBox(9, algorithmCard(), fileCard(), editor);
        leftColumn.setPrefWidth(272);
        leftColumn.setMinWidth(228);
        leftColumn.setMaxWidth(294);

        leftScroll = new ScrollPane(leftColumn);
        leftScroll.setFitToWidth(true);
        leftScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        leftScroll.getStyleClass().add("left-scroll");
        leftScroll.setPrefWidth(280);
        leftScroll.setMinWidth(234);
        leftScroll.setMaxWidth(300);

        VBox center = new VBox(8, canvasCard(), playback);
        HBox.setHgrow(center, Priority.ALWAYS);
        VBox.setVgrow(center, Priority.ALWAYS);
        center.setMinWidth(298);

        VBox right = new VBox(stepPanel);
        right.setPrefWidth(368);
        right.setMinWidth(302);
        right.setMaxWidth(404);
        VBox.setVgrow(stepPanel, Priority.ALWAYS);

        HBox main = new HBox(10, leftScroll, center, right);
        main.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(main, Priority.ALWAYS);
        return main;
    }

    private Node algorithmCard() {
        VBox card = Ui.card("algorithm-card");
        VBox header = new VBox(2, Ui.label("АЛГОРИТМ", "eyebrow"), Ui.label("Параметры запуска", "card-title"));
        card.getChildren().addAll(header, algorithmBody);
        return card;
    }

    private Node fileCard() {
        VBox card = Ui.card("file-card");
        Label eyebrow = Ui.label("ФАЙЛЫ", "eyebrow");
        Label title = Ui.label("Сохранение и загрузка", "card-title");
        Button open = new Button("Открыть");
        Button save = new Button("Сохранить");
        open.getStyleClass().addAll("secondary-button", "small-button");
        save.getStyleClass().addAll("secondary-button", "small-button");
        open.setMaxWidth(Double.MAX_VALUE);
        save.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(open, Priority.ALWAYS);
        HBox.setHgrow(save, Priority.ALWAYS);
        open.setOnAction(event -> openGraph());
        save.setOnAction(event -> saveGraph());

        Button importCsv = new Button("CSV импорт");
        Button exportCsv = new Button("CSV экспорт");
        importCsv.getStyleClass().addAll("ghost-button", "small-button");
        exportCsv.getStyleClass().addAll("ghost-button", "small-button");
        importCsv.setMaxWidth(Double.MAX_VALUE);
        exportCsv.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(importCsv, Priority.ALWAYS);
        HBox.setHgrow(exportCsv, Priority.ALWAYS);
        importCsv.setOnAction(event -> importCsv());
        exportCsv.setOnAction(event -> exportCsv());

        Button demo = new Button("Демо-граф");
        demo.getStyleClass().addAll("ghost-button", "small-button");
        demo.setMaxWidth(Double.MAX_VALUE);
        demo.setTooltip(new Tooltip("Загрузить демонстрационный граф"));
        demo.setOnAction(event -> loadDemo());
        Button clear = new Button("Очистить");
        clear.getStyleClass().addAll("danger-ghost-button", "small-button");
        clear.setMaxWidth(Double.MAX_VALUE);
        clear.setTooltip(new Tooltip("Удалить все вершины и рёбра"));
        clear.setOnAction(event -> clearGraph());

        HBox row1 = new HBox(7, open, save);
        HBox row2 = new HBox(7, importCsv, exportCsv);
        HBox row3 = new HBox(7, demo, clear);
        fileLabel.setWrapText(true);
        card.getChildren().addAll(eyebrow, title, fileLabel, row1, row2, row3, fileExtras);
        return card;
    }

    private Node canvasCard() {
        VBox card = new VBox();
        card.getStyleClass().add("canvas-card");
        Label eyebrow = Ui.label("ХОЛСТ", "eyebrow");
        HBox header = new HBox(10, eyebrow, graphName, Ui.spacer(), metaChips);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("canvas-header");
        VBox.setVgrow(canvas, Priority.ALWAYS);
        canvasStatus.getStyleClass().add("canvas-status");
        canvasStatus.setWrapText(true);
        HBox status = new HBox(8, statusDot, canvasStatus);
        status.setAlignment(Pos.CENTER_LEFT);
        status.getStyleClass().add("canvas-status-bar");
        card.getChildren().addAll(header, canvas, status);
        VBox.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    protected void addAlgorithmControl(Node... nodes) {
        algorithmBody.getChildren().addAll(nodes);
    }

    protected void setStatus(String text) {
        String value = text == null ? "" : text;
        canvasStatus.setText(value);
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        if (value.startsWith("Ошибка") || lower.contains("не удалось") || lower.contains("некоррект")) {
            statusDot.getStyleClass().setAll("status-dot", "status-dot-error");
        } else if (value.startsWith("Проверьте") || value.startsWith("Нет ")
                || lower.contains("нельзя") || lower.contains("не изменена") || lower.contains("не изменён")
                || lower.contains("не должны") || lower.contains("не поддерживаются")
                || lower.contains("не выбраны") || lower.contains("предел")
                || lower.contains("недопустим") || lower.contains("неприменим")
                || lower.contains("должны различаться") || lower.contains("граф пуст")) {
            statusDot.getStyleClass().setAll("status-dot", "status-dot-warning");
        } else {
            statusDot.getStyleClass().setAll("status-dot");
        }
    }

    protected Window owner() {
        return getScene() == null ? null : getScene().getWindow();
    }

    protected boolean forceCapacity() {
        return showCapacity;
    }

    protected void startRun(Supplier<AlgorithmRun> supplier) {
        try {
            canvas.clearSelection();
            AlgorithmRun result = supplier.get();
            if (result.getSteps().isEmpty()) {
                Dialogs.warning(owner(), "Нет шагов", "Алгоритм не сформировал ни одного шага.");
                setStatus("Проверьте: алгоритм не сформировал ни одного шага.");
                return;
            }
            run = result;
            currentStep = -1;
            playback.setRun(result.getSteps().size());
            setStatus("Алгоритм выполнен: " + result.getSteps().size() + " шагов. Используйте «Шаг» или «Авто».");
            if (!result.getSteps().isEmpty()) {
                showStep(0);
            }
        } catch (IllegalArgumentException ex) {
            Dialogs.warning(owner(), "Проверьте данные", ex.getMessage());
            setStatus("Проверьте: " + ex.getMessage());
        } catch (RuntimeException ex) {
            Dialogs.error(owner(), "Ошибка выполнения", ex.getMessage() == null ? ex.toString() : ex.getMessage());
            setStatus("Ошибка: " + ex.getMessage());
        }
    }

    protected void showStep(int index) {
        if (run == null || index < 0 || index >= run.getSteps().size()) {
            return;
        }
        currentStep = index;
        Step step = run.getSteps().get(index);
        canvas.setStep(step);
        stepPanel.showStep(step, index, run.getSteps().size(), run.getName(),
                run.getPseudocode(), index == run.getSteps().size() - 1);
        playback.setCurrent(index);
        setStatus("Шаг " + (index + 1) + " из " + run.getSteps().size() + ": " + step.getTitle());
    }

    protected void resetVisualization(String heading, String text) {
        currentStep = -1;
        canvas.clearStep();
        stepPanel.showPlaceholder(heading, text);
        playback.setCurrent(-1);
        setStatus(heading + ".");
    }

    protected void invalidateRun(String reason) {
        invalidateRun("Граф изменён", reason);
    }

    protected void invalidateRun(String heading, String reason) {
        if (run != null) {
            run = null;
            currentStep = -1;
            playback.setRun(0);
            canvas.clearStep();
            stepPanel.showPlaceholder(heading, "Пошаговая визуализация сброшена. Запустите алгоритм заново.");
        }
        setStatus(reason);
    }

    /**
     * Подписывает выпадающий список на сброс устаревшей визуализации.
     */
    protected void watchParameter(ComboBox<String> combo) {
        combo.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (oldValue != null && !oldValue.equals(newValue)) {
                parametersChanged();
            }
        });
    }

    /**
     * Вызывается при изменении параметров запуска (метод, стартовая вершина,
     * исток/сток, начало/конец пути), чтобы не показывать устаревший результат.
     */
    protected void parametersChanged() {
        if (run != null) {
            invalidateRun("Параметры изменены",
                    "Параметры запуска изменены. Запустите алгоритм заново.");
        }
    }

    protected void internalGraphChanged() {
        if (lastGraphSnapshot != null) {
            undoStack.push(lastGraphSnapshot);
            while (undoStack.size() > 50) {
                undoStack.removeLast();
            }
        }
        canvas.refresh();
        refreshMeta();
        if (run != null) {
            invalidateRun("Граф изменён. Запустите алгоритм заново.");
        } else {
            setStatus("Граф изменён.");
        }
        onGraphChanged();
        lastGraphSnapshot = graph.copy();
        updateUndoButton();
    }

    private void undoGraphChange() {
        if (undoStack.isEmpty()) {
            return;
        }
        Graph previous = undoStack.pop();
        graph.replaceWith(previous);
        canvas.clearSelection();
        canvas.clearStep();
        canvas.refresh();
        run = null;
        currentStep = -1;
        playback.setRun(0);
        stepPanel.showPlaceholder("Изменение отменено",
                "Последнее изменение графа отменено. Запустите алгоритм заново, если нужно.");
        lastGraphSnapshot = graph.copy();
        refreshMeta();
        refreshChoices();
        updateUndoButton();
        setStatus("Последнее изменение графа отменено.");
    }

    private void updateUndoButton() {
        if (undoButton != null) {
            undoButton.setDisable(undoStack.isEmpty());
        }
    }

    private void scrollToEditor() {
        if (leftScroll == null || leftColumn == null) {
            return;
        }
        Platform.runLater(() -> {
            leftColumn.applyCss();
            leftColumn.layout();
            double content = leftColumn.getBoundsInLocal().getHeight();
            double viewport = leftScroll.getViewportBounds().getHeight();
            double max = content - viewport;
            if (max <= 0) {
                return;
            }
            double y = editor.getBoundsInParent().getMinY();
            leftScroll.setVvalue(Math.max(0, Math.min(1, (y - 4) / max)));
        });
    }

    protected void refreshMeta() {
        graphName.setText(graph.getName());
        metaChips.setText(graph.vertexCount() + " V   ·   " + graph.edgeCount() + " E   ·   "
                + (graph.isDirected() ? "DIRECTED" : "UNDIRECTED"));
        editor.refresh();
    }

    protected void onGraphChanged() {
    }

    protected abstract Graph demoGraph();

    protected abstract void refreshChoices();

    protected void afterGraphReplaced(String message) {
        boolean orientationApplied = forcedDirected == null || graph.setDirected(forcedDirected);
        undoStack.clear();
        lastGraphSnapshot = graph.copy();
        updateUndoButton();
        canvas.clearSelection();
        canvas.clearStep();
        canvas.refresh();
        run = null;
        currentStep = -1;
        playback.setRun(0);
        stepPanel.showPlaceholder("Загружен новый граф", "Запустите алгоритм, чтобы построить новую визуализацию.");
        refreshMeta();
        refreshChoices();
        if (!orientationApplied) {
            String warning = "Граф загружен, но ориентацию задания применить нельзя: "
                    + "в графе есть встречные рёбра.";
            setStatus(warning);
            Dialogs.warning(owner(), "Ориентация не изменена", warning);
            return;
        }
        setStatus(message);
    }

    private void createEdge(String from, String to) {
        if (graph.findEdge(from, to) != null) {
            Dialogs.warning(owner(), "Ребро уже существует", "Между вершинами " + from + " и " + to + " уже есть ребро.");
            return;
        }
        double initialWeight = 1;
        double initialCapacity = defaultCapacity;
        Dialogs.edgeDialog(owner(), from, to, showWeight, showCapacity,
                        initialWeight, initialCapacity, graph.isDirected())
                .ifPresent(input -> {
                    Edge edge = graph.addEdge(from, to, input.weight(), input.capacity());
                    if (edge == null) {
                        Dialogs.warning(owner(), "Не удалось создать ребро",
                                "Проверьте вершины и отсутствие повторяющегося ребра.");
                        return;
                    }
                    canvas.selectEdge(edge);
                    editor.refresh();
                    internalGraphChanged();
                    setStatus("Добавлено ребро " + from + " — " + to
                            + (showCapacity ? ", пропускная способность " + StepSupport.num(input.capacity()) : "")
                            + (showWeight ? ", вес " + StepSupport.num(input.weight()) : "") + ".");
                });
    }

    private void openGraph() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Открыть граф");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("GraphLab граф", "*.graph"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );
        File initial = new File(startDirectory);
        if (initial.isDirectory()) {
            chooser.setInitialDirectory(initial);
        }
        File chosen = chooser.showOpenDialog(owner());
        if (chosen == null) {
            return;
        }
        try {
            Graph loaded = GraphIO.load(chosen.toPath());
            if (forcedDirected != null && !loaded.setDirected(forcedDirected)) {
                Dialogs.warning(owner(), "Нельзя открыть граф",
                        "В графе есть встречные рёбра, а задание требует "
                                + (forcedDirected ? "ориентированный" : "неориентированный")
                                + " граф. Удалите одно из встречных рёбер в файле.");
                return;
            }
            graph.replaceWith(loaded);
            fileLabel.setText(chosen.getName());
            afterGraphReplaced("Загружен файл " + chosen.getName() + ".");
        } catch (IOException | RuntimeException ex) {
            Dialogs.error(owner(), "Не удалось открыть файл", ex.getMessage());
        }
    }

    private void saveGraph() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить граф");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("GraphLab граф", "*.graph"));
        chooser.setInitialFileName(safeName() + ".graph");
        File initial = new File(startDirectory);
        if (initial.isDirectory()) {
            chooser.setInitialDirectory(initial);
        }
        File chosen = chooser.showSaveDialog(owner());
        if (chosen == null) {
            return;
        }
        Path target = ensureExtension(chosen.toPath(), ".graph");
        try {
            GraphIO.save(graph, target);
            fileLabel.setText(target.getFileName().toString());
            setStatus("Граф сохранён: " + target.getFileName() + ".");
        } catch (IOException | RuntimeException ex) {
            Dialogs.error(owner(), "Не удалось сохранить файл", ex.getMessage());
        }
    }

    private void importCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Импорт матрицы смежности");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("CSV матрица", "*.csv"),
                new FileChooser.ExtensionFilter("Все файлы", "*.*")
        );
        File initial = new File(startDirectory);
        if (initial.isDirectory()) {
            chooser.setInitialDirectory(initial);
        }
        File chosen = chooser.showOpenDialog(owner());
        if (chosen == null) {
            return;
        }
        try {
            Graph imported = GraphIO.importAdjacencyCsv(chosen.toPath(), graph.isDirected());
            graph.replaceWith(imported);
            if (forcedDirected != null) {
                graph.setDirected(forcedDirected);
            }
            graph.autoLayout(900, 600);
            fileLabel.setText(chosen.getName());
            afterGraphReplaced("Импортирована матрица " + chosen.getName() + ": "
                    + graph.vertexCount() + " вершин, " + graph.edgeCount() + " рёбер.");
        } catch (IOException | RuntimeException ex) {
            Dialogs.error(owner(), "Не удалось импортировать матрицу", ex.getMessage());
        }
    }

    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(showCapacity ? "Экспорт матрицы пропускных способностей" : "Экспорт матрицы весов");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        chooser.setInitialFileName(showCapacity ? "capacities.csv" : "adjacency.csv");
        File chosen = chooser.showSaveDialog(owner());
        if (chosen == null) {
            return;
        }
        Path target = ensureExtension(chosen.toPath(), ".csv");
        try {
            GraphIO.exportAdjacencyCsv(graph, target, showCapacity);
            setStatus("Матрица сохранена: " + target.getFileName() + ".");
        } catch (IOException ex) {
            Dialogs.error(owner(), "Не удалось сохранить CSV", ex.getMessage());
        }
    }

    private void loadDemo() {
        graph.replaceWith(demoGraph());
        fileLabel.setText("Демонстрационные данные");
        afterGraphReplaced("Загружен демонстрационный граф.");
    }

    private void clearGraph() {
        if (!Dialogs.confirm(owner(), "Очистить граф", "Удалить все вершины и рёбра? Это действие нельзя отменить.")) {
            return;
        }
        graph.clear();
        graph.setName("Новый граф");
        fileLabel.setText("Новый граф");
        afterGraphReplaced("Холст очищен. Добавьте вершины инструментом «+ Вершина».");
    }

    private static Path ensureExtension(Path path, String extension) {
        return path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(extension)
                ? path : Path.of(path + extension);
    }

    private String safeName() {
        String name = graph.getName() == null ? "graph" : graph.getName();
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    protected String startDirectory() {
        return startDirectory;
    }

    protected boolean showWeight() {
        return showWeight;
    }

    protected boolean showCapacity() {
        return showCapacity;
    }
}
