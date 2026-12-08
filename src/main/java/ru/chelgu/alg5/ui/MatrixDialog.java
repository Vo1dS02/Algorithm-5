package ru.chelgu.alg5.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import ru.chelgu.alg5.algorithms.StepSupport;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Vertex;

import java.util.ArrayList;
import java.util.List;

/** Окно просмотра матриц графа. */
public final class MatrixDialog {
    private MatrixDialog() {
    }

    public static void show(Graph graph, Window owner, boolean transport) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Матрицы графа");
        dialog.setResizable(true);
        if (owner != null) {
            dialog.initOwner(owner);
        }
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().add(new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE));
        Dialogs.style(pane, owner);

        Label heading = Ui.label("Матричное представление", "dialog-heading");
        Label subtitle = Ui.caption(graph.vertexCount() + " вершин · " + graph.edgeCount() + " рёбер · "
                + (graph.isDirected() ? "ориентированный граф" : "неориентированный граф")
                + ". Значения можно сверить с файлом CSV.");
        HBox summary = new HBox(10, chip(graph.vertexCount() + " вершин"), chip(graph.edgeCount() + " рёбер"));
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(tab("Смежности", adjacencyTable(graph)));
        tabs.getTabs().add(tab("Инцидентности", incidenceTable(graph)));
        if (transport) {
            tabs.getTabs().add(tab("Пропускные способности", capacityTable(graph)));
            tabs.getTabs().add(tab("Потоки", flowTable(graph)));
        }
        VBox content = new VBox(12, heading, subtitle, summary, tabs);
        content.setPadding(new Insets(2, 0, 0, 0));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        pane.setContent(content);
        pane.setPrefWidth(820);
        pane.setPrefHeight(590);
        dialog.showAndWait();
    }

    private static Label chip(String text) {
        Label label = Ui.label(text, "small-chip");
        return label;
    }

    private static Tab tab(String title, TableView<ObservableList<String>> table) {
        Tab tab = new Tab(title);
        VBox box = new VBox(table);
        VBox.setVgrow(table, Priority.ALWAYS);
        box.setPadding(new Insets(10, 0, 0, 0));
        tab.setContent(box);
        return tab;
    }

    private static TableView<ObservableList<String>> adjacencyTable(Graph graph) {
        List<String> headers = new ArrayList<>();
        headers.add("Вершина");
        for (Vertex vertex : graph.getVertices()) {
            headers.add(vertex.getId());
        }
        List<ObservableList<String>> rows = new ArrayList<>();
        for (Vertex row : graph.getVertices()) {
            ObservableList<String> values = FXCollections.observableArrayList();
            values.add(row.getId());
            for (Vertex column : graph.getVertices()) {
                Edge edge = graph.findEdge(row.getId(), column.getId());
                values.add(edge == null ? "—" : StepSupport.num(edge.getWeight()));
            }
            rows.add(values);
        }
        return table(headers, rows, 82);
    }

    private static TableView<ObservableList<String>> capacityTable(Graph graph) {
        List<String> headers = new ArrayList<>();
        headers.add("Из \\ в");
        for (Vertex vertex : graph.getVertices()) {
            headers.add(vertex.getId());
        }
        List<ObservableList<String>> rows = new ArrayList<>();
        for (Vertex row : graph.getVertices()) {
            ObservableList<String> values = FXCollections.observableArrayList();
            values.add(row.getId());
            for (Vertex column : graph.getVertices()) {
                Edge edge = graph.findEdge(row.getId(), column.getId());
                values.add(edge == null ? "—" : StepSupport.num(edge.getCapacity()));
            }
            rows.add(values);
        }
        return table(headers, rows, 82);
    }

    private static TableView<ObservableList<String>> flowTable(Graph graph) {
        List<String> headers = new ArrayList<>();
        headers.add("Из \\ в");
        for (Vertex vertex : graph.getVertices()) {
            headers.add(vertex.getId());
        }
        List<ObservableList<String>> rows = new ArrayList<>();
        for (Vertex row : graph.getVertices()) {
            ObservableList<String> values = FXCollections.observableArrayList();
            values.add(row.getId());
            for (Vertex column : graph.getVertices()) {
                Edge edge = graph.findEdge(row.getId(), column.getId());
                values.add(edge == null ? "—" : StepSupport.num(edge.getFlow()));
            }
            rows.add(values);
        }
        return table(headers, rows, 82);
    }

    private static TableView<ObservableList<String>> incidenceTable(Graph graph) {
        List<String> headers = new ArrayList<>();
        headers.add("Ребро");
        for (Vertex vertex : graph.getVertices()) {
            headers.add(vertex.getId());
        }
        List<ObservableList<String>> rows = new ArrayList<>();
        for (Edge edge : graph.getEdges()) {
            ObservableList<String> values = FXCollections.observableArrayList();
            values.add(edge.getFrom() + (graph.isDirected() ? "→" : "—") + edge.getTo());
            for (Vertex vertex : graph.getVertices()) {
                if (edge.getFrom().equals(vertex.getId())) {
                    values.add("1");
                } else if (edge.getTo().equals(vertex.getId())) {
                    values.add(graph.isDirected() ? "−1" : "1");
                } else {
                    values.add("0");
                }
            }
            rows.add(values);
        }
        return table(headers, rows, 105);
    }

    private static TableView<ObservableList<String>> table(List<String> headers,
                                                           List<ObservableList<String>> rows,
                                                           double firstWidth) {
        TableView<ObservableList<String>> table = new TableView<>();
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(36);
        table.getStyleClass().add("matrix-table");
        for (int i = 0; i < headers.size(); i++) {
            final int index = i;
            TableColumn<ObservableList<String>, String> column = new TableColumn<>(headers.get(i));
            column.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    index < data.getValue().size() ? data.getValue().get(index) : ""));
            column.setSortable(false);
            column.setPrefWidth(i == 0 ? firstWidth : 62);
            if (i == 0) {
                column.setStyle("-fx-font-weight: bold; -fx-alignment: CENTER_LEFT;");
            } else {
                column.setStyle("-fx-alignment: CENTER;");
            }
            table.getColumns().add(column);
        }
        table.setItems(FXCollections.observableArrayList(rows));
        return table;
    }
}
