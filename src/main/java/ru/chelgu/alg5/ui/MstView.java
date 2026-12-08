package ru.chelgu.alg5.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import ru.chelgu.alg5.algorithms.MstAlgorithms;
import ru.chelgu.alg5.io.DemoData;
import ru.chelgu.alg5.io.GraphIO;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Vertex;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

/** Задание 3: минимальное остовное дерево. */
public final class MstView extends AbstractTaskView {
    private final Button saveTree = new Button("Сохранить остовное дерево");

    public MstView() {
        super("03", "Остовное дерево", "Минимальное остовное дерево · алгоритм Краскала",
                DemoData.spanningTree(), true, false, false, false, 1);
        configureSaveTree();
        buildControls();
        refreshChoices();
    }

    private void configureSaveTree() {
        saveTree.getStyleClass().addAll("ghost-button", "small-button");
        saveTree.setMaxWidth(Double.MAX_VALUE);
        saveTree.setTooltip(new javafx.scene.control.Tooltip("Сохранить только рёбра минимального остовного дерева"));
        saveTree.setOnAction(event -> saveTreeToFile());
    }

    private void buildControls() {
        Label method = Ui.label("Алгоритм: Краскал", "info-badge");
        Label note = Ui.caption("Рёбра сортируются по весу. Система непересекающихся множеств "
                + "проверяет, образует ли ребро цикл. Каждое принятое и отклонённое ребро показывается отдельным шагом.");
        note.setWrapText(true);
        Button run = new Button("Построить МСД (Краскал)");
        run.getStyleClass().addAll("primary-button", "wide-button");
        run.setMaxWidth(Double.MAX_VALUE);
        run.setOnAction(event -> startRun(() -> MstAlgorithms.run(graph)));
        addAlgorithmControl(method, note, run, saveTree,
                Ui.caption("МСД (MST) — минимальное остовное дерево. После построения его можно сохранить "
                        + "отдельным файлом .graph; весь граф сохраняется кнопкой «Сохранить» в панели команд."));
    }

    private void saveTreeToFile() {
        if (run == null) {
            Dialogs.warning(owner(), "Дерево ещё не построено", "Сначала запустите алгоритм Краскала.");
            return;
        }
        if (run.getResultEdgeKeys().isEmpty()) {
            Dialogs.warning(owner(), "Пустое дерево", "В текущем результате нет рёбер остовного дерева.");
            return;
        }
        Graph tree = new Graph(graph.getName() + " — МСД", false);
        for (Vertex vertex : graph.getVertices()) {
            tree.addVertex(vertex.getId(), vertex.getX(), vertex.getY());
        }
        for (String key : run.getResultEdgeKeys()) {
            Edge edge = graph.findEdgeByKey(key);
            if (edge != null) {
                tree.addEdge(edge.getFrom(), edge.getTo(), edge.getWeight(), edge.getCapacity());
            }
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить остовное дерево");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("GraphLab граф", "*.graph"));
        chooser.setInitialFileName("mst.graph");
        File initial = new File(startDirectory());
        if (initial.isDirectory()) {
            chooser.setInitialDirectory(initial);
        }
        File chosen = chooser.showSaveDialog(owner());
        if (chosen == null) {
            return;
        }
        Path target = chosen.toPath().getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".graph")
                ? chosen.toPath() : Path.of(chosen.getPath() + ".graph");
        try {
            GraphIO.save(tree, target);
            setStatus("Остовное дерево сохранено: " + target.getFileName() + ".");
        } catch (IOException | RuntimeException ex) {
            Dialogs.error(owner(), "Не удалось сохранить дерево", ex.getMessage());
        }
    }

    @Override
    protected java.util.List<DemoData.Preset> presets() {
        return DemoData.mstPresets();
    }

    @Override
    protected void refreshChoices() {
    }
}
