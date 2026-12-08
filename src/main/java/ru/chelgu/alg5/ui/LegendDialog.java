package ru.chelgu.alg5.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Встроенная легенда и краткая инструкция для неподготовленного пользователя.
 */
public final class LegendDialog {
    private LegendDialog() {
    }

    public static void show(Window owner, String taskIndex) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Легенда и как пользоваться");
        dialog.setResizable(true);
        if (owner != null) {
            dialog.initOwner(owner);
        }
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().add(new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE));
        Dialogs.style(pane, owner);

        VBox content = new VBox(14);
        content.setPadding(new Insets(2, 6, 10, 2));
        content.getChildren().addAll(
                Ui.label("КАК ПОЛЬЗОВАТЬСЯ", "eyebrow"),
                Ui.label("1. Выберите одно из четырёх заданий в верхней панели.", "legend-text"),
                Ui.label("2. Настройте граф мышью или оставьте демонстрационный.", "legend-text"),
                Ui.label("3. Нажмите кнопку запуска алгоритма в левой колонке.", "legend-text"),
                Ui.label("4. Листайте шаги кнопками «Шаг»/«‹»/«Авто» или нажмите на полосу прогресса.", "legend-text"),
                Ui.label("5. «Сброс» сбрасывает только показ, «Отменить» возвращает последнее изменение графа.", "legend-text"),
                section("ЦВЕТА ВЕРШИН"),
                nodeRow(GraphPalette.NODE_NORMAL_FILL_HEX, "обычная вершина"),
                nodeRow(GraphPalette.NODE_CURRENT_FILL_HEX, "текущая вершина (с ней сейчас работаем)"),
                nodeRow(GraphPalette.NODE_FRONTIER_FILL_HEX, "вершина в очереди / ещё не обработана"),
                nodeRow(GraphPalette.NODE_VISITED_FILL_HEX, "посещённая или закреплённая вершина"),
                nodeRow(GraphPalette.NODE_SOURCE_FILL_HEX, "исток транспортной сети"),
                nodeRow(GraphPalette.NODE_SINK_FILL_HEX, "сток транспортной сети"),
                nodeRow(GraphPalette.NODE_TREE_FILL_HEX, "вершина уже в остовном дереве"),
                nodeRow(GraphPalette.NODE_PATH_FILL_HEX, "вершина на найденном пути"),
                section("ЦВЕТА И СТИЛИ РЁБЕР"),
                edgeRow(GraphPalette.EDGE_NORMAL_HEX, "обычное ребро", false),
                edgeRow(GraphPalette.EDGE_CONSIDERED_HEX, "рассматриваемое ребро", true),
                edgeRow(GraphPalette.EDGE_ACCEPTED_HEX, "принятое ребро / ребро дерева", false),
                edgeRow(GraphPalette.EDGE_REJECTED_HEX, "отклонённое ребро (образует цикл)", true),
                edgeRow(GraphPalette.EDGE_PATH_HEX, "ребро найденного пути", false),
                edgeRow(GraphPalette.EDGE_FLOW_HEX, "ребро с потоком", false),
                edgeRow(GraphPalette.EDGE_CUT_HEX, "ребро минимального разреза", false),
                edgeRow(GraphPalette.EDGE_RESIDUAL_HEX, "остаточная дуга (пунктир)", true),
                edgeRow(GraphPalette.EDGE_REVERSE_RESIDUAL_HEX, "обратная остаточная дуга (пунктир)", true),
                section("ОБОЗНАЧЕНИЯ"),
                termRow("BFS", "Breadth First Search — обход графа в ширину"),
                termRow("DFS", "Depth First Search — обход графа в глубину"),
                termRow("G = (X, A)", "граф: X — множество вершин, A — множество рёбер или дуг"),
                termRow("A, B", "A — матрица смежности, B — матрица инцидентности"),
                termRow("d+, d−", "полустепень исхода и полустепень захода вершины"),
                termRow("w", "вес ребра; для транспортной сети c — пропускная способность дуги"),
                termRow("l(μ)", "стоимость (длина) пути μ — сумма весов входящих в него рёбер"),
                termRow("T = (G, C)", "транспортная сеть: G — орграф, C — пропускные способности дуг"),
                termRow("f", "поток по дуге; f/c — поток и пропускная способность"),
                termRow("|f|", "величина потока — суммарный поток по выходным дугам сети"),
                termRow("насыщенная", "дуга, поток по которой равен её пропускной способности"),
                termRow("разрез", "дуги, отделяющие исток от стока; минимальный разрез равен максимальному потоку"),
                termRow("δ", "минимальная остаточная пропускная способность дополняющего пути"),
                termRow("P", "дополняющий путь в остаточной сети"),
                termRow("d", "расстояние от начальной вершины или уровень BFS"),
                termRow("prev", "предыдущая вершина на кратчайшем пути"),
                termRow("dist", "текущее расстояние в алгоритме Дейкстры"),
                termRow("S, T", "исток и сток транспортной сети"),
                termRow("K1, K2", "компоненты связности в алгоритме Краскала"),
                termRow("Make-Set", "создать одноэлементное множество вершины (DSU)"),
                termRow("Find-Set", "найти корень компоненты вершины (DSU)"),
                termRow("Union", "объединить две компоненты связности (DSU)"),
                termRow("МСД / MST", "минимальное остовное дерево (minimum spanning tree)"),
                termRow("w(T)", "суммарный вес рёбер остовного дерева T"),
                termRow("∅", "пустое множество или пустая очередь"),
                section("ПОДСКАЗКА ДЛЯ ЭТОГО ЗАДАНИЯ"),
                Ui.label(taskHint(taskIndex), "legend-text")
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("thin-scroll");
        scroll.setPrefViewportHeight(560);
        pane.setContent(scroll);
        pane.setPrefWidth(700);
        pane.setPrefHeight(560);
        dialog.showAndWait();
    }

    private static Label section(String text) {
        Label label = Ui.label(text, "eyebrow");
        label.setPadding(new Insets(8, 0, 0, 0));
        return label;
    }

    private static HBox nodeRow(String color, String text) {
        Region swatch = new Region();
        swatch.setMinSize(22, 22);
        swatch.setMaxSize(22, 22);
        swatch.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 11; -fx-border-color: #4A6E9E; -fx-border-radius: 11;");
        HBox row = new HBox(10, swatch, Ui.label(text, "legend-text"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox edgeRow(String color, String text, boolean dashed) {
        Region swatch = new Region();
        swatch.setMinSize(30, 5);
        swatch.setMaxSize(30, 5);
        swatch.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 3;"
                + (dashed ? " -fx-border-color: " + color + "; -fx-border-style: dashed;" : ""));
        HBox row = new HBox(10, swatch, Ui.label(text, "legend-text"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static HBox termRow(String term, String text) {
        Label name = Ui.label(term, "legend-term");
        name.setMinWidth(108);
        HBox row = new HBox(10, name, Ui.label(text, "legend-text"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static String taskHint(String taskIndex) {
        return switch (taskIndex) {
            case "01" -> "BFS (Breadth First Search) и DFS (Depth First Search) показывают порядок обхода. "
                    + "Веса рёбер видны на графе, но не меняют порядок обхода; вес дерева приведён справочно.";
            case "02" -> "Сеть направленная. На каждой дуге подписано f/c. Пунктирные дуги — остаточная сеть; "
                    + "δ показывает, насколько ещё можно увеличить поток. Эдмондс—Карп — реализация метода "
                    + "Форда—Фалкерсона с поиском дополняющего пути в ширину.";
            case "03" -> "Алгоритм Краскала добавляет рёбра по возрастанию веса. МСД (MST) — минимальное остовное дерево. "
                    + "K1, K2 — компоненты; красное пунктирное ребро отклонено, потому что образовало бы цикл. "
                    + "Make-Set, Find-Set и Union — операции системы непересекающихся множеств (DSU).";
            case "04" -> "Дейкстра ищет путь между выбранными вершинами. d — текущее расстояние, "
                    + "prev — предыдущая вершина; фиолетовым выделен итоговый путь. Отрицательные веса недопустимы.";
            default -> "Используйте подписи на холсте и панель шагов справа.";
        };
    }
}
