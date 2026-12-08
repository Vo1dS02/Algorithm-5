package ru.chelgu.alg5.ui;

import javafx.scene.paint.Color;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.NodeVisual;

/**
 * Единая палитра тёмно-синего холста. Цвета собраны в одном месте, чтобы
 * холст, миниатюры пресетов и легенда не расходились между собой.
 */
final class GraphPalette {
    private GraphPalette() {
    }

    // Фон холста и служебная графика.
    static final String CANVAS_0_HEX = "#0A1729";
    static final String CANVAS_1_HEX = "#0B1A30";
    static final String CANVAS_2_HEX = "#081424";
    static final String GRID_HEX = "#1E3352";
    static final String GLOW_HEX = "#10233F";
    static final String EMPTY_TITLE_HEX = "#DCE8F8";
    static final String EMPTY_HINT_HEX = "#8FA6C6";

    static final Color CANVAS_0 = Color.web(CANVAS_0_HEX);
    static final Color CANVAS_1 = Color.web(CANVAS_1_HEX);
    static final Color CANVAS_2 = Color.web(CANVAS_2_HEX);
    static final Color GRID = Color.web(GRID_HEX);
    static final Color GLOW = Color.web(GLOW_HEX);
    static final Color EMPTY_TITLE = Color.web(EMPTY_TITLE_HEX);
    static final Color EMPTY_HINT = Color.web(EMPTY_HINT_HEX);

    // Вершины.
    static final String NODE_NORMAL_FILL_HEX = "#10213B";
    static final String NODE_FRONTIER_FILL_HEX = "#392F17";
    static final String NODE_CURRENT_FILL_HEX = "#2F5FA8";
    static final String NODE_VISITED_FILL_HEX = "#103B2D";
    static final String NODE_SOURCE_FILL_HEX = "#0F3847";
    static final String NODE_SINK_FILL_HEX = "#3A1A27";
    static final String NODE_TREE_FILL_HEX = "#123B2E";
    static final String NODE_PATH_FILL_HEX = "#29224E";

    static final Color NODE_NORMAL_FILL = Color.web(NODE_NORMAL_FILL_HEX);
    static final Color NODE_FRONTIER_FILL = Color.web(NODE_FRONTIER_FILL_HEX);
    static final Color NODE_CURRENT_FILL = Color.web(NODE_CURRENT_FILL_HEX);
    static final Color NODE_VISITED_FILL = Color.web(NODE_VISITED_FILL_HEX);
    static final Color NODE_SOURCE_FILL = Color.web(NODE_SOURCE_FILL_HEX);
    static final Color NODE_SINK_FILL = Color.web(NODE_SINK_FILL_HEX);
    static final Color NODE_TREE_FILL = Color.web(NODE_TREE_FILL_HEX);
    static final Color NODE_PATH_FILL = Color.web(NODE_PATH_FILL_HEX);

    static final Color NODE_NORMAL_STROKE = Color.web("#4A6E9E");
    static final Color NODE_FRONTIER_STROKE = Color.web("#D9A441");
    static final Color NODE_CURRENT_STROKE = Color.web("#7FB2F5");
    static final Color NODE_VISITED_STROKE = Color.web("#45BE8E");
    static final Color NODE_SOURCE_STROKE = Color.web("#58C0DE");
    static final Color NODE_SINK_STROKE = Color.web("#D9667F");
    static final Color NODE_TREE_STROKE = Color.web("#45BE8E");
    static final Color NODE_PATH_STROKE = Color.web("#9482EC");

    static final Color NODE_NORMAL_TEXT = Color.web("#E8F0FB");
    static final Color NODE_FRONTIER_TEXT = Color.web("#F2D8A2");
    static final Color NODE_CURRENT_TEXT = Color.WHITE;
    static final Color NODE_VISITED_TEXT = Color.web("#A7F0CE");
    static final Color NODE_SOURCE_TEXT = Color.web("#A8E6F5");
    static final Color NODE_SINK_TEXT = Color.web("#F5B7C6");
    static final Color NODE_TREE_TEXT = Color.web("#A7F0CE");
    static final Color NODE_PATH_TEXT = Color.web("#D4CBFF");

    static final Color NODE_SHADOW = Color.web("#000000", 0.36);
    static final Color SELECTION_RING = Color.web("#6FA8F0");
    static final Color SELECTION_HALO = Color.web("#6FA8F0", 0.24);
    static final Color HOVER_RING = Color.web("#A9C4E6", 0.14);

    // Рёбра и дуги.
    static final String EDGE_NORMAL_HEX = "#4F6E9A";
    static final String EDGE_CONSIDERED_HEX = "#D9A441";
    static final String EDGE_ACTIVE_HEX = "#E08A4A";
    static final String EDGE_ACCEPTED_HEX = "#45BE8E";
    static final String EDGE_REJECTED_HEX = "#D9667F";
    static final String EDGE_CUT_HEX = "#D9E6FA";
    static final String EDGE_TREE_HEX = "#45BE8E";
    static final String EDGE_PATH_HEX = "#9482EC";
    static final String EDGE_FLOW_HEX = "#4FA8D8";
    static final String EDGE_RESIDUAL_HEX = "#4CC4B0";
    static final String EDGE_REVERSE_RESIDUAL_HEX = "#E08A4A";

    static final Color EDGE_NORMAL = Color.web(EDGE_NORMAL_HEX);
    static final Color EDGE_CONSIDERED = Color.web(EDGE_CONSIDERED_HEX);
    static final Color EDGE_ACTIVE = Color.web(EDGE_ACTIVE_HEX);
    static final Color EDGE_ACCEPTED = Color.web(EDGE_ACCEPTED_HEX);
    static final Color EDGE_REJECTED = Color.web(EDGE_REJECTED_HEX);
    static final Color EDGE_CUT = Color.web(EDGE_CUT_HEX);
    static final Color EDGE_TREE = Color.web(EDGE_TREE_HEX);
    static final Color EDGE_PATH = Color.web(EDGE_PATH_HEX);
    static final Color EDGE_FLOW = Color.web(EDGE_FLOW_HEX);
    static final Color EDGE_RESIDUAL = Color.web(EDGE_RESIDUAL_HEX);
    static final Color EDGE_REVERSE_RESIDUAL = Color.web(EDGE_REVERSE_RESIDUAL_HEX);

    static final Color RESIDUAL_LABEL = Color.web("#8FE0D2");
    static final Color REVERSE_RESIDUAL_LABEL = Color.web("#F0B27A");

    // Подписи на холсте.
    static final Color PILL_BACKGROUND = Color.web("#0B172A", 0.96);
    static final Color PILL_SELECTED_TEXT = Color.web("#D6E8FF");
    static final Color BADGE_BACKGROUND = Color.web("#DDE9FA", 0.95);
    static final Color BADGE_TEXT = Color.web("#0A1729");
    static final Color BADGE_BORDER = Color.web("#7FA6D8", 0.75);

    static Color edgeColor(EdgeVisual visual) {
        return switch (visual) {
            case NORMAL -> EDGE_NORMAL;
            case CONSIDERED -> EDGE_CONSIDERED;
            case ACTIVE -> EDGE_ACTIVE;
            case ACCEPTED -> EDGE_ACCEPTED;
            case REJECTED -> EDGE_REJECTED;
            case CUT -> EDGE_CUT;
            case TREE -> EDGE_TREE;
            case PATH -> EDGE_PATH;
            case FLOW -> EDGE_FLOW;
            case RESIDUAL -> EDGE_RESIDUAL;
        };
    }

    static Color nodeFill(NodeVisual visual) {
        return switch (visual) {
            case NORMAL -> NODE_NORMAL_FILL;
            case FRONTIER -> NODE_FRONTIER_FILL;
            case CURRENT -> NODE_CURRENT_FILL;
            case VISITED -> NODE_VISITED_FILL;
            case SOURCE -> NODE_SOURCE_FILL;
            case SINK -> NODE_SINK_FILL;
            case IN_TREE -> NODE_TREE_FILL;
            case PATH -> NODE_PATH_FILL;
        };
    }

    static Color nodeStroke(NodeVisual visual) {
        return switch (visual) {
            case NORMAL -> NODE_NORMAL_STROKE;
            case FRONTIER -> NODE_FRONTIER_STROKE;
            case CURRENT -> NODE_CURRENT_STROKE;
            case VISITED -> NODE_VISITED_STROKE;
            case SOURCE -> NODE_SOURCE_STROKE;
            case SINK -> NODE_SINK_STROKE;
            case IN_TREE -> NODE_TREE_STROKE;
            case PATH -> NODE_PATH_STROKE;
        };
    }

    static Color nodeText(NodeVisual visual) {
        return switch (visual) {
            case NORMAL -> NODE_NORMAL_TEXT;
            case FRONTIER -> NODE_FRONTIER_TEXT;
            case CURRENT -> NODE_CURRENT_TEXT;
            case VISITED -> NODE_VISITED_TEXT;
            case SOURCE -> NODE_SOURCE_TEXT;
            case SINK -> NODE_SINK_TEXT;
            case IN_TREE -> NODE_TREE_TEXT;
            case PATH -> NODE_PATH_TEXT;
        };
    }
}
