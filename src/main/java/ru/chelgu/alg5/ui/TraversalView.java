package ru.chelgu.alg5.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import ru.chelgu.alg5.algorithms.TraversalAlgorithms;
import ru.chelgu.alg5.io.DemoData;
import ru.chelgu.alg5.model.Graph;

/** Задание 1: обход взвешенного графа в ширину и глубину. */
public final class TraversalView extends AbstractTaskView {
    private final ComboBox<String> start = new ComboBox<>();
    private final ToggleButton bfs = new ToggleButton("BFS · в ширину");
    private final ToggleButton dfs = new ToggleButton("DFS · в глубину");
    private final ToggleGroup method = new ToggleGroup();

    public TraversalView() {
        super("01", "Обход графа", "BFS и DFS с визуализацией каждого шага",
                DemoData.traversal(), true, false, null, true, 1);
        buildControls();
        refreshChoices();
        if (!start.getItems().isEmpty()) {
            start.setValue(start.getItems().get(0));
        }
    }

    private void buildControls() {
        Label methodLabel = Ui.label("Метод обхода", "field-label");
        bfs.setToggleGroup(method);
        dfs.setToggleGroup(method);
        bfs.getStyleClass().add("segment-button");
        dfs.getStyleClass().add("segment-button");
        bfs.setMaxWidth(Double.MAX_VALUE);
        dfs.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bfs, Priority.ALWAYS);
        HBox.setHgrow(dfs, Priority.ALWAYS);
        bfs.setSelected(true);
        method.selectedToggleProperty().addListener((obs, oldToggle, selected) -> {
            if (selected == null && oldToggle != null) {
                oldToggle.setSelected(true);
                return;
            }
            if (oldToggle != null && selected != null) {
                parametersChanged();
            }
        });
        HBox methods = new HBox(6, bfs, dfs);

        Label startLabel = Ui.label("Стартовая вершина", "field-label");
        start.getStyleClass().add("app-combo");
        start.setMaxWidth(Double.MAX_VALUE);
        watchParameter(start);

        Button run = new Button("Показать обход");
        run.getStyleClass().addAll("primary-button", "wide-button");
        run.setMaxWidth(Double.MAX_VALUE);
        run.setOnAction(event -> runTraversal());

        Label note = Ui.caption("Веса рёбер отображаются на графе, но не влияют на порядок BFS/DFS. "
                + "BFS использует очередь, DFS — стек рекурсивных вызовов. Стартовая вершина задаётся пользователем.");
        note.setWrapText(true);
        addAlgorithmControl(methodLabel, methods, startLabel, start, run, note);
    }

    private void runTraversal() {
        String selected = start.getValue();
        if (selected == null) {
            Dialogs.warning(owner(), "Нет стартовой вершины", "Добавьте вершину или выберите её в списке.");
            setStatus("Проверьте: не выбрана стартовая вершина.");
            return;
        }
        boolean breadthFirst = bfs.isSelected();
        startRun(() -> TraversalAlgorithms.run(graph, selected, breadthFirst));
    }

    @Override
    protected Graph demoGraph() {
        return DemoData.traversal();
    }

    @Override
    protected void refreshChoices() {
        String previous = start.getValue();
        start.getItems().setAll(graph.vertexIds());
        if (previous != null && graph.hasVertex(previous)) {
            start.setValue(previous);
        } else if (!start.getItems().isEmpty()) {
            start.setValue(start.getItems().get(0));
        } else {
            start.setValue(null);
        }
    }

    @Override
    protected void onGraphChanged() {
        refreshChoices();
    }
}
