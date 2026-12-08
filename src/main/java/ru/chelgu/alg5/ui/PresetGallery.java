package ru.chelgu.alg5.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import ru.chelgu.alg5.io.DemoData;

import java.util.List;
import java.util.function.Consumer;

/** Галерея готовых исходных графов с миниатюрами. */
public final class PresetGallery {
    private PresetGallery() {
    }

    public static void show(Window owner, String taskTitle, List<DemoData.Preset> presets,
                            Consumer<DemoData.Preset> onChoose) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Готовые графы");
        dialog.setResizable(true);
        if (owner != null) {
            dialog.initOwner(owner);
        }
        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().add(new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE));
        Dialogs.style(pane, owner);

        Label heading = Ui.label("Готовые графы", "dialog-heading");
        Label subtitle = Ui.label("Задание " + taskTitle
                + ". Выберите похожий исходник — алгоритмы и их шаги не меняются.", "caption");
        subtitle.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.getStyleClass().add("preset-grid");
        for (int i = 0; i < 2; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);
            column.setFillWidth(true);
            grid.getColumnConstraints().add(column);
        }

        for (int i = 0; i < presets.size(); i++) {
            DemoData.Preset preset = presets.get(i);
            Button card = presetCard(preset);
            card.setOnAction(event -> {
                onChoose.accept(preset);
                dialog.close();
            });
            grid.add(card, i % 2, i / 2);
        }

        HBox hintRow = new HBox(8, Ui.label("СОВЕТ", "eyebrow"),
                Ui.caption("Клик по карточке сразу загружает граф в редактор."));
        hintRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(12, heading, subtitle, grid, hintRow);
        content.setPadding(new Insets(2, 4, 4, 2));
        VBox.setVgrow(grid, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("thin-scroll");
        scroll.setPrefViewportHeight(560);
        pane.setContent(scroll);
        pane.setPrefWidth(980);
        pane.setPrefHeight(660);

        dialog.showAndWait();
    }

    private static Button presetCard(DemoData.Preset preset) {
        GraphPreview preview = new GraphPreview(preset.prototype());
        preview.setMaxWidth(Double.MAX_VALUE);
        preview.setPrefHeight(108);

        Label title = Ui.label(preset.title(), "preset-title");
        title.setWrapText(true);
        Label meta = Ui.label(meta(preset.prototype()), "preset-meta");
        Label caption = Ui.label(preset.caption(), "preset-caption");
        caption.setWrapText(true);
        caption.setMaxWidth(Double.MAX_VALUE);

        VBox graphic = new VBox(7, preview, title, meta, caption);
        graphic.setAlignment(Pos.TOP_LEFT);
        graphic.setPrefWidth(420);
        graphic.setMaxWidth(Double.MAX_VALUE);

        Button card = new Button();
        card.getStyleClass().add("preset-card");
        card.setGraphic(graphic);
        card.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        card.setMinHeight(226);
        card.setPrefHeight(226);
        GridPane.setHgrow(card, Priority.ALWAYS);
        GridPane.setVgrow(card, Priority.ALWAYS);
        return card;
    }

    private static String meta(ru.chelgu.alg5.model.Graph graph) {
        return graph.vertexCount() + " вершин · " + graph.edgeCount() + " рёбер · "
                + (graph.isDirected() ? "ориентированный" : "неориентированный");
    }
}
