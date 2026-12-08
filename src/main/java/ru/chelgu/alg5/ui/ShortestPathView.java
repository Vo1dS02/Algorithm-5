package ru.chelgu.alg5.ui;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ru.chelgu.alg5.algorithms.ShortestPathAlgorithms;
import ru.chelgu.alg5.io.DemoData;
import ru.chelgu.alg5.model.Graph;

/** Задание 4: кратчайший путь между выбранными вершинами. */
public final class ShortestPathView extends AbstractTaskView {
    private final ComboBox<String> from = new ComboBox<>();
    private final ComboBox<String> to = new ComboBox<>();

    public ShortestPathView() {
        super("04", "Кратчайший путь", "Алгоритм Дейкстры · выбор начальной и конечной вершин",
                DemoData.shortestPath(), true, false, null, true, 1);
        buildControls();
        refreshChoices();
    }

    private void buildControls() {
        Label note = Ui.caption("Выберите две вершины. Дейкстра последовательно закрепляет вершину "
                + "с минимальным расстоянием и релаксирует все её рёбра.");
        note.setWrapText(true);

        VBox fromBox = field("Начальная вершина", from);
        VBox toBox = field("Конечная вершина", to);
        HBox endpoints = new HBox(8, fromBox, toBox);
        HBox.setHgrow(fromBox, Priority.ALWAYS);
        HBox.setHgrow(toBox, Priority.ALWAYS);
        watchParameter(from);
        watchParameter(to);

        Button swap = new Button("⇄  Поменять местами");
        swap.getStyleClass().addAll("ghost-button", "small-button");
        swap.setMaxWidth(Double.MAX_VALUE);
        swap.setOnAction(event -> {
            String a = from.getValue();
            from.setValue(to.getValue());
            to.setValue(a);
        });

        Button run = new Button("Найти кратчайший путь");
        run.getStyleClass().addAll("primary-button", "wide-button");
        run.setMaxWidth(Double.MAX_VALUE);
        run.setOnAction(event -> {
            if (from.getValue() == null || to.getValue() == null) {
                Dialogs.warning(owner(), "Не выбраны вершины", "Укажите начальную и конечную вершины.");
                setStatus("Проверьте: не выбраны начальная и конечная вершины.");
                return;
            }
            startRun(() -> ShortestPathAlgorithms.run(graph, from.getValue(), to.getValue()));
        });
        addAlgorithmControl(note, endpoints, swap, run,
                Ui.caption("Отрицательные веса недопустимы для алгоритма Дейкстры. При попытке запуска программа "
                        + "покажет пояснение и не начнёт визуализацию."));
    }

    private VBox field(String title, ComboBox<String> combo) {
        combo.getStyleClass().add("app-combo");
        combo.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(4, Ui.label(title, "field-label"), combo);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    @Override
    protected Graph demoGraph() {
        return DemoData.shortestPath();
    }

    @Override
    protected void refreshChoices() {
        String oldFrom = from.getValue();
        String oldTo = to.getValue();
        from.getItems().setAll(graph.vertexIds());
        to.getItems().setAll(graph.vertexIds());
        if (oldFrom != null && graph.hasVertex(oldFrom)) {
            from.setValue(oldFrom);
        } else if (!from.getItems().isEmpty()) {
            from.setValue(from.getItems().get(0));
        }
        if (oldTo != null && graph.hasVertex(oldTo)) {
            to.setValue(oldTo);
        } else if (!to.getItems().isEmpty()) {
            to.setValue(to.getItems().get(to.getItems().size() - 1));
        }
    }

    @Override
    protected void onGraphChanged() {
        refreshChoices();
    }
}
