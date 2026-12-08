package ru.chelgu.alg5.ui;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import ru.chelgu.alg5.algorithms.MaxFlowAlgorithms;
import ru.chelgu.alg5.io.DemoData;
import ru.chelgu.alg5.model.Graph;

/** Задание 2: транспортная сеть и максимальный поток. */
public final class FlowView extends AbstractTaskView {
    private final ComboBox<String> source = new ComboBox<>();
    private final ComboBox<String> sink = new ComboBox<>();

    public FlowView() {
        super("02", "Транспортная сеть", "Максимальный поток · алгоритм Эдмондса—Карпа",
                DemoData.transport(), false, true, true, false, 10);
        buildControls();
        refreshChoices();
    }

    private void buildControls() {
        Label note = Ui.caption("Ориентированная сеть. Пропускная способность и поток на каждой дуге "
                + "отображаются в формате f/c. Остаточные дуги показываются пунктиром в контексте текущего шага.");
        note.setWrapText(true);

        HBox ends = new HBox(8, field("Исток", source), field("Сток", sink));
        HBox.setHgrow(ends.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(ends.getChildren().get(1), Priority.ALWAYS);
        watchParameter(source);
        watchParameter(sink);

        Button run = new Button("Найти максимальный поток");
        run.getStyleClass().addAll("primary-button", "wide-button");
        run.setMaxWidth(Double.MAX_VALUE);
        run.setOnAction(event -> {
            if (source.getValue() == null || sink.getValue() == null) {
                Dialogs.warning(owner(), "Не выбраны вершины", "Укажите исток и сток транспортной сети.");
                setStatus("Проверьте: не выбраны исток и сток.");
                return;
            }
            startRun(() -> MaxFlowAlgorithms.run(graph, source.getValue(), sink.getValue()));
        });
        Button clear = new Button("Очистить потоки");
        clear.getStyleClass().addAll("ghost-button", "small-button");
        clear.setMaxWidth(Double.MAX_VALUE);
        clear.setOnAction(event -> {
            graph.clearFlows();
            invalidateRun("Потоки на всех дугах сброшены.");
            canvas.refresh();
            refreshMeta();
            setStatus("Потоки на всех дугах сброшены.");
        });
        addAlgorithmControl(note, ends, run, clear,
                Ui.caption("На каждой итерации выполняется BFS в остаточной сети, затем поток вдоль найденного пути увеличивается на минимум остаточных пропускных способностей."));
    }

    private javafx.scene.layout.VBox field(String title, ComboBox<String> combo) {
        combo.getStyleClass().add("app-combo");
        combo.setMaxWidth(Double.MAX_VALUE);
        Label label = Ui.label(title, "field-label");
        javafx.scene.layout.VBox box = new javafx.scene.layout.VBox(4, label, combo);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    @Override
    protected Graph demoGraph() {
        return DemoData.transport();
    }

    @Override
    protected void refreshChoices() {
        String oldSource = source.getValue();
        String oldSink = sink.getValue();
        source.getItems().setAll(graph.vertexIds());
        sink.getItems().setAll(graph.vertexIds());
        if (oldSource != null && graph.hasVertex(oldSource)) {
            source.setValue(oldSource);
        } else if (graph.hasVertex("S")) {
            source.setValue("S");
        } else if (!source.getItems().isEmpty()) {
            source.setValue(source.getItems().get(0));
        }
        if (oldSink != null && graph.hasVertex(oldSink)) {
            sink.setValue(oldSink);
        } else if (graph.hasVertex("T")) {
            sink.setValue("T");
        } else if (!sink.getItems().isEmpty()) {
            sink.setValue(sink.getItems().get(sink.getItems().size() - 1));
        }
    }

    @Override
    protected void parametersChanged() {
        if (run != null) {
            graph.clearFlows();
        }
        super.parametersChanged();
        canvas.refresh();
        refreshMeta();
    }

    @Override
    protected void onGraphChanged() {
        graph.clearFlows();
        canvas.refresh();
        refreshMeta();
        refreshChoices();
    }
}
