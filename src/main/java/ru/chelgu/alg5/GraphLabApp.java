package ru.chelgu.alg5;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import ru.chelgu.alg5.ui.AbstractTaskView;
import ru.chelgu.alg5.ui.FlowView;
import ru.chelgu.alg5.ui.MstView;
import ru.chelgu.alg5.ui.ShortestPathView;
import ru.chelgu.alg5.ui.TraversalView;
import ru.chelgu.alg5.ui.Ui;

/** Единое JavaFX-приложение для четырёх заданий лабораторной работы. */
public final class GraphLabApp extends Application {
    private final StackPane content = new StackPane();
    private final ToggleGroup navigation = new ToggleGroup();
    private AbstractTaskView[] views;
    private int currentIndex;

    @Override
    public void start(Stage stage) {
        views = new AbstractTaskView[]{
                new TraversalView(),
                new FlowView(),
                new MstView(),
                new ShortestPathView()
        };
        for (AbstractTaskView view : views) {
            view.setVisible(false);
            content.getChildren().add(view);
        }

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-shell");
        root.setTop(header());
        root.setCenter(content);

        Scene scene;
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        // Оставляем запас на заголовок окна и панель задач, чтобы нижние
        // элементы управления не уходили за пределы рабочей области.
        double sceneWidth = Math.min(1540, Math.max(980, screen.getWidth() - 80));
        double sceneHeight = Math.min(920, Math.max(620, screen.getHeight() - 100));
        root.setPrefSize(sceneWidth, sceneHeight);
        scene = new Scene(root, sceneWidth, sceneHeight);
        String theme = getClass().getResource(Ui.THEME).toExternalForm();
        scene.getStylesheets().add(theme);
        stage.setScene(scene);
        stage.setTitle("GraphLab 5 — алгоритмы на графах");
        stage.setMinWidth(Math.min(1180, Math.max(900, screen.getWidth() - 120)));
        stage.setMinHeight(Math.min(720, Math.max(600, screen.getHeight() - 140)));
        installShortcuts(scene);
        select(0);
        stage.show();
    }

    private BorderPane header() {
        Label mark = Ui.label("◇", "brand-mark");
        Label name = Ui.label("GraphLab", "brand-name");
        Label edition = Ui.label("5 · ПРАКТИКУМ", "brand-edition");
        VBox brandText = new VBox(0, new HBox(7, name, edition),
                Ui.label("ЧелГУ · ИИТ — алгоритмы на графах", "brand-subtitle"));
        HBox brand = new HBox(11, mark, brandText);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.getStyleClass().add("brand");

        ToggleButton tab1 = tab("01", "Обход", 0);
        ToggleButton tab2 = tab("02", "Макс. поток", 1);
        ToggleButton tab3 = tab("03", "Остовное дерево", 2);
        ToggleButton tab4 = tab("04", "Кратчайший путь", 3);
        GridPane tabs = new GridPane();
        tabs.setHgap(5);
        tabs.setAlignment(Pos.CENTER);
        tabs.getStyleClass().add("nav-tabs");
        ToggleButton[] tabButtons = {tab1, tab2, tab3, tab4};
        for (int i = 0; i < tabButtons.length; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / tabButtons.length);
            column.setHgrow(Priority.ALWAYS);
            column.setFillWidth(true);
            tabs.getColumnConstraints().add(column);
            tabs.add(tabButtons[i], i, 0);
        }
        tabs.setMinWidth(420);
        tabs.setPrefWidth(680);
        tabs.setMaxWidth(Double.MAX_VALUE);

        Label university = Ui.label("ЧелГУ · ИИТ", "university-name");

        BorderPane header = new BorderPane();
        header.setLeft(brand);
        header.setCenter(tabs);
        header.setRight(university);
        BorderPane.setMargin(tabs, new Insets(0, 20, 0, 20));
        header.setPadding(new Insets(0, 22, 0, 18));
        header.getStyleClass().add("app-header");
        header.setPrefHeight(70);
        university.visibleProperty().bind(header.widthProperty().greaterThan(1240));
        university.managedProperty().bind(university.visibleProperty());
        return header;
    }

    private ToggleButton tab(String number, String title, int index) {
        ToggleButton button = new ToggleButton();
        Label numberLabel = Ui.label(number, "nav-number");
        Label titleLabel = Ui.label(title, "nav-title");
        HBox graphic = new HBox(7, numberLabel, titleLabel);
        graphic.setAlignment(Pos.CENTER);
        button.setGraphic(graphic);
        button.setToggleGroup(navigation);
        button.getStyleClass().add("nav-tab");
        button.setAlignment(Pos.CENTER);
        button.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(button, Priority.ALWAYS);
        button.setOnAction(event -> {
            if (!button.isSelected()) {
                button.setSelected(true);
                return;
            }
            select(index);
        });
        return button;
    }

    private void select(int index) {
        if (index < 0 || index >= views.length) {
            return;
        }
        currentIndex = index;
        for (int i = 0; i < views.length; i++) {
            views[i].setVisible(i == index);
            views[i].setManaged(i == index);
        }
        ToggleButton selected = (ToggleButton) navigation.getToggles().get(index);
        selected.setSelected(true);
    }

    private void installShortcuts(Scene scene) {
        for (int i = 0; i < 4; i++) {
            final int index = i;
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.valueOf("DIGIT" + (i + 1)), KeyCombination.ALT_DOWN),
                    () -> select(index));
        }
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.P, KeyCombination.ALT_DOWN),
                () -> views[currentIndex].openPresets());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
