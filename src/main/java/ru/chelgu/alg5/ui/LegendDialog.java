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
                nodeRow("#FFFFFF", "обычная вершина"),
                nodeRow("#6366F1", "текущая вершина (с ней сейчас работаем)"),
                nodeRow("#FEF3C7", "вершина в очереди / ещё не обработана"),
                nodeRow("#DCFCE7", "посещённая или закреплённая вершина"),
                nodeRow("#CFFAFE", "исток транспортной сети"),
                nodeRow("#FFE4E6", "сток транспортной сети"),
                nodeRow("#D1FAE5", "вершина уже в остовном дереве"),
                nodeRow("#EDE9FE", "вершина на найденном пути"),
                section("ЦВЕТА И СТИЛИ РЁБЕР"),
                edgeRow("#9AA8BD", "обычное ребро", false),
                edgeRow("#F59E0B", "рассматриваемое ребро", true),
                edgeRow("#10B981", "принятое ребро / ребро дерева", false),
                edgeRow("#F43F5E", "отклонённое ребро (образует цикл)", true),
                edgeRow("#8B5CF6", "ребро найденного пути", false),
                edgeRow("#0EA5E9", "ребро с потоком", false),
                edgeRow("#0F172A", "ребро минимального разреза", false),
                edgeRow("#0D9488", "остаточная дуга (пунктир)", true),
                edgeRow("#F97316", "обратная остаточная дуга (пунктир)", true),
                section("ОБОЗНАЧЕНИЯ"),
                termRow("d", "расстояние от начальной вершины или уровень BFS"),
                termRow("δ", "минимальная остаточная пропускная способность пути"),
                termRow("f/c", "текущий поток f и пропускная способность c"),
                termRow("K1, K2", "компоненты связности в алгоритме Краскала"),
                termRow("∅", "пустое множество или пустая очередь"),
                termRow("S, T", "исток и сток транспортной сети"),
                termRow("prev", "предыдущая вершина на кратчайшем пути"),
                termRow("dist", "текущее расстояние в алгоритме Дейкстры"),
                termRow("S", "множество окончательно обработанных вершин Дейкстры"),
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
        swatch.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 11; -fx-border-color: #CBD5E1; -fx-border-radius: 11;");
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
        name.setMinWidth(72);
        HBox row = new HBox(10, name, Ui.label(text, "legend-text"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static String taskHint(String taskIndex) {
        return switch (taskIndex) {
            case "01" -> "BFS и DFS показывают порядок обхода. Веса рёбер видны на графе, "
                    + "но не меняют порядок обхода; вес дерева приведён справочно.";
            case "02" -> "Сеть направленная. На каждой дуге подписано f/c. Пунктирные дуги — "
                    + "остаточная сеть; δ показывает, насколько ещё можно увеличить поток.";
            case "03" -> "Алгоритм Краскала добавляет рёбра по возрастанию веса. K1, K2 — "
                    + "компоненты; красное пунктирное ребро отклонено, потому что образовало бы цикл.";
            case "04" -> "Дейкстра ищет путь между выбранными вершинами. d — текущее расстояние, "
                    + "prev — предыдущая вершина; фиолетовым выделен итоговый путь.";
            default -> "Используйте подписи на холсте и панель шагов справа.";
        };
    }
}
