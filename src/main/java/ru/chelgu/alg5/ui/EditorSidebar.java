package ru.chelgu.alg5.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Vertex;

import java.util.Locale;

/** Боковая панель редактирования вершин и рёбер. */
public final class EditorSidebar extends VBox {
    public interface Listener {
        void graphChanged();

        void matrixRequested();

        void edgeRequested(String from, String to);

        void status(String text);

        void selectionChanged();
    }

    private final Graph graph;
    private final GraphView view;
    private final boolean showWeight;
    private final boolean showCapacity;
    private final boolean directedEditable;
    private final Label stats = Ui.label("", "editor-stats");
    private final Label selectionTitle = Ui.label("Ничего не выбрано", "item-title");
    private final VBox inspector = new VBox(9);
    private final Label validation = Ui.label("", "validation-label");
    private Listener listener;
    private final ToggleGroup toolGroup = new ToggleGroup();
    private CheckBox directedCheck;
    private Label directedBadge;

    public EditorSidebar(Graph graph, GraphView view, boolean showWeight, boolean showCapacity,
                         boolean directedEditable) {
        this.graph = graph;
        this.view = view;
        this.showWeight = showWeight;
        this.showCapacity = showCapacity;
        this.directedEditable = directedEditable;
        getStyleClass().addAll("card", "editor-card");
        setSpacing(11);

        Label eyebrow = Ui.label("РЕДАКТОР", "eyebrow");
        Label title = Ui.label("Граф и свойства", "card-title");
        stats.getStyleClass().add("editor-stats");
        getChildren().addAll(eyebrow, title, stats, selectionBlock(), new Separator(),
                buildModeSwitcher(), buildDirectedRow(), new Separator());

        view.setListener(new GraphView.Listener() {
            @Override
            public void selectionChanged() {
                refreshSelection();
                if (listener != null) {
                    listener.selectionChanged();
                }
            }

            @Override
            public void graphChanged() {
                refresh();
                if (listener != null) {
                    listener.graphChanged();
                }
            }

            @Override
            public void edgeRequested(String from, String to) {
                if (listener != null) {
                    listener.edgeRequested(from, to);
                }
            }

            @Override
            public void statusChanged(String text) {
                if (listener != null) {
                    listener.status(text);
                }
            }
        });
        toolGroup.selectedToggleProperty().addListener((obs, oldToggle, selected) -> {
            if (selected == null && oldToggle != null) {
                oldToggle.setSelected(true);
            }
        });
        refresh();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void refresh() {
        stats.setText(graph.vertexCount() + " вершин   ·   " + graph.edgeCount() + " рёбер");
        if (directedCheck != null) {
            directedCheck.setSelected(graph.isDirected());
        }
        if (directedBadge != null) {
            directedBadge.setText(graph.isDirected() ? "Ориентированный граф" : "Неориентированный граф");
        }
        refreshSelection();
    }

    public void refreshSelection() {
        selectionTitle.setText(selectionName());
        inspector.getChildren().clear();
        validation.setText("");
        Vertex vertex = view.getSelectedVertex() == null ? null : graph.getVertex(view.getSelectedVertex());
        Edge edge = view.getSelectedEdge();
        if (vertex != null) {
            buildVertexInspector(vertex);
        } else if (edge != null) {
            buildEdgeInspector(edge);
        } else {
            Label hint = Ui.caption("Нажмите на вершину или ребро. Перетаскивание вершины меняет её положение.");
            inspector.getChildren().add(hint);
        }
    }

    private HBox buildModeSwitcher() {
        Label label = Ui.label("Инструмент", "field-label");
        GridPane grid = new GridPane();
        grid.setHgap(7);
        grid.setVgap(7);
        grid.add(tool("Выбор", GraphView.Mode.SELECT), 0, 0);
        grid.add(tool("+ Вершина", GraphView.Mode.ADD_NODE), 1, 0);
        grid.add(tool("+ Ребро", GraphView.Mode.ADD_EDGE), 0, 1);
        grid.add(tool("Удалить", GraphView.Mode.DELETE), 1, 1);
        javafx.scene.layout.ColumnConstraints left = new javafx.scene.layout.ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        javafx.scene.layout.ColumnConstraints right = new javafx.scene.layout.ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);
        HBox matrixRow = new HBox(7);
        Button matrix = new Button("Матрицы");
        matrix.getStyleClass().addAll("secondary-button", "small-button");
        matrix.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(matrix, Priority.ALWAYS);
        matrix.setOnAction(event -> {
            if (listener != null) {
                listener.matrixRequested();
            }
        });
        Button layout = new Button("Переразместить");
        layout.getStyleClass().addAll("secondary-button", "small-button");
        layout.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(layout, Priority.ALWAYS);
        layout.setOnAction(event -> {
            view.autoLayout();
            if (listener != null) {
                listener.status("Вершины размещены автоматически.");
            }
        });
        matrixRow.getChildren().addAll(matrix, layout);
        VBox box = new VBox(8, label, grid, matrixRow);
        return new HBox(box);
    }

    private ToggleButton tool(String text, GraphView.Mode mode) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(toolGroup);
        button.getStyleClass().add("tool-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setUserData(mode);
        if (mode == GraphView.Mode.SELECT) {
            button.setSelected(true);
        }
        button.setOnAction(event -> view.setMode(mode));
        return button;
    }

    private VBox buildDirectedRow() {
        Label label = Ui.label("Ориентация", "field-label");
        if (directedEditable) {
            CheckBox check = new CheckBox("Ориентированный граф");
            directedCheck = check;
            check.getStyleClass().add("directed-check");
            check.setSelected(graph.isDirected());
            check.setOnAction(event -> {
                boolean target = check.isSelected();
                if (!graph.setDirected(target)) {
                    check.setSelected(graph.isDirected());
                    String message = "В графе есть встречные рёбра. Нельзя сделать его "
                            + "неориентированным без потери ребра. Удалите одно из встречных рёбер.";
                    validation.setText(message);
                    if (listener != null) {
                        listener.status("Ориентация не изменена: " + message);
                    }
                    Dialogs.warning(view.getScene() == null ? null : view.getScene().getWindow(),
                            "Нельзя изменить ориентацию", message);
                    return;
                }
                view.clearSelection();
                refresh();
                if (listener != null) {
                    listener.graphChanged();
                }
            });
            return new VBox(6, label, check);
        }
        Label badge = Ui.label(graph.isDirected() ? "Ориентированный граф" : "Неориентированный граф", "info-badge");
        directedBadge = badge;
        return new VBox(6, label, badge);
    }

    private VBox selectionBlock() {
        Label label = Ui.label("Выбранный объект", "field-label");
        inspector.getStyleClass().add("inspector");
        VBox box = new VBox(8, label, selectionTitle, inspector, validation);
        return box;
    }

    private void buildVertexInspector(Vertex vertex) {
        Label idLabel = Ui.label("Идентификатор", "field-label");
        TextField id = new TextField(vertex.getId());
        id.getStyleClass().add("inspector-field");
        Label coords = Ui.caption(String.format(Locale.ROOT, "Позиция: x=%.0f, y=%.0f", vertex.getX(), vertex.getY()));
        Button apply = new Button("Применить");
        apply.getStyleClass().addAll("primary-button", "small-button");
        Button delete = new Button("Удалить");
        delete.getStyleClass().addAll("danger-button", "small-button");
        HBox actions = new HBox(7, apply, delete);
        apply.setMaxWidth(Double.MAX_VALUE);
        delete.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(apply, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);
        apply.setOnAction(event -> {
            String text = id.getText() == null ? "" : id.getText().trim();
            if (text.isBlank()) {
                validation.setText("Идентификатор не может быть пустым.");
                return;
            }
            if (text.contains(";") || text.contains("\n") || text.contains("\r") || text.length() > 12) {
                validation.setText("До 12 символов, без точки с запятой и переноса строки.");
                return;
            }
            String oldId = vertex.getId();
            if (!graph.renameVertex(oldId, text)) {
                validation.setText("Вершина с таким идентификатором уже существует.");
                return;
            }
            view.selectVertex(text);
            refresh();
            if (listener != null) {
                listener.graphChanged();
                listener.status("Вершина " + oldId + " переименована в " + text + ".");
            }
        });
        delete.setOnAction(event -> view.deleteSelection());
        inspector.getChildren().addAll(idLabel, id, coords, actions);
    }

    private void buildEdgeInspector(Edge edge) {
        Label endpoints = Ui.caption("Начало и конец дуги можно изменить.");
        ComboBox<String> from = new ComboBox<>();
        from.getItems().addAll(graph.vertexIds());
        from.setValue(edge.getFrom());
        from.setMaxWidth(Double.MAX_VALUE);
        from.getStyleClass().add("inspector-combo");
        ComboBox<String> to = new ComboBox<>();
        to.getItems().addAll(graph.vertexIds());
        to.setValue(edge.getTo());
        to.setMaxWidth(Double.MAX_VALUE);
        to.getStyleClass().add("inspector-combo");
        HBox endpointsRow = new HBox(7, new VBox(4, Ui.label("Откуда", "mini-label"), from),
                new VBox(4, Ui.label("Куда", "mini-label"), to));
        HBox.setHgrow(endpointsRow.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(endpointsRow.getChildren().get(1), Priority.ALWAYS);

        TextField weight = null;
        TextField capacity = null;
        VBox values = new VBox(7);
        if (showWeight) {
            weight = new TextField(stepNumber(edge.getWeight()));
            weight.getStyleClass().add("inspector-field");
            values.getChildren().addAll(Ui.label("Вес", "mini-label"), weight);
        }
        if (showCapacity) {
            capacity = new TextField(stepNumber(edge.getCapacity()));
            capacity.getStyleClass().add("inspector-field");
            values.getChildren().addAll(Ui.label("Пропускная способность", "mini-label"), capacity);
        }

        Button apply = new Button("Применить");
        apply.getStyleClass().addAll("primary-button", "small-button");
        Button delete = new Button("Удалить");
        delete.getStyleClass().addAll("danger-button", "small-button");
        HBox actions = new HBox(7, apply, delete);
        HBox.setHgrow(apply, Priority.ALWAYS);
        HBox.setHgrow(delete, Priority.ALWAYS);
        apply.setMaxWidth(Double.MAX_VALUE);
        delete.setMaxWidth(Double.MAX_VALUE);

        TextField finalWeight = weight;
        TextField finalCapacity = capacity;
        apply.setOnAction(event -> {
            String newFrom = from.getValue();
            String newTo = to.getValue();
            if (newFrom == null || newTo == null || newFrom.equals(newTo)) {
                validation.setText("Выберите две разные вершины.");
                return;
            }
            for (Edge other : graph.getEdges()) {
                if (other != edge && other.connects(newFrom, newTo, graph.isDirected())) {
                    validation.setText("Между этими вершинами уже есть ребро.");
                    return;
                }
            }
            Double w = showWeight ? parse(finalWeight.getText()) : edge.getWeight();
            Double c = showCapacity ? parse(finalCapacity.getText()) : edge.getCapacity();
            if (w == null || c == null) {
                validation.setText("Вес и пропускная способность должны быть числами.");
                return;
            }
            if (showCapacity && c < 0) {
                validation.setText("Пропускная способность не может быть отрицательной.");
                return;
            }
            edge.setFrom(newFrom);
            edge.setTo(newTo);
            edge.setWeight(w);
            edge.setCapacity(c);
            if (edge.getFlow() > c) {
                edge.setFlow(0);
            }
            view.selectEdge(edge);
            refresh();
            if (listener != null) {
                listener.graphChanged();
                listener.status("Свойства ребра обновлены.");
            }
        });
        delete.setOnAction(event -> view.deleteSelection());

        VBox box = new VBox(8, endpoints, endpointsRow, values, actions);
        if (graph.isDirected()) {
            Button reverse = new Button("⇄  Поменять направление");
            reverse.getStyleClass().addAll("secondary-button", "small-button");
            reverse.setMaxWidth(Double.MAX_VALUE);
            reverse.setOnAction(event -> {
                if (!graph.reverseEdge(edge)) {
                    validation.setText("Между этими вершинами уже есть ребро. Удалите встречное ребро или измените направление вручную.");
                    return;
                }
                view.selectEdge(edge);
                refresh();
                if (listener != null) {
                    listener.graphChanged();
                    listener.status("Направление ребра изменено.");
                }
            });
            box.getChildren().add(reverse);
        }
        inspector.getChildren().add(box);
    }

    private String selectionName() {
        Vertex vertex = view.getSelectedVertex() == null ? null : graph.getVertex(view.getSelectedVertex());
        if (vertex != null) {
            return "Вершина " + vertex.getId();
        }
        Edge edge = view.getSelectedEdge();
        if (edge != null) {
            return "Ребро " + edge.getFrom() + (graph.isDirected() ? " → " : " — ") + edge.getTo();
        }
        return "Ничего не выбрано";
    }

    private Double parse(String text) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (Exception ex) {
            return null;
        }
    }

    private String stepNumber(double value) {
        return Math.abs(value - Math.rint(value)) < 1.0e-9
                ? Long.toString(Math.round(value))
                : String.format(Locale.ROOT, "%.2f", value);
    }
}
