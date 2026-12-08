package ru.chelgu.alg5.ui;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;
import ru.chelgu.alg5.model.Vertex;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Интерактивный холст графа. Поддерживает перемещение вершин, создание и
 * удаление вершин/рёбер, выделение, отображение пошагового состояния алгоритма.
 */
public final class GraphView extends Pane {
    public enum Mode {
        SELECT, ADD_NODE, ADD_EDGE, DELETE
    }

    public interface Listener {
        void selectionChanged();

        void graphChanged();

        void edgeRequested(String from, String to);

        void statusChanged(String text);
    }

    private static final double R = 26;
    private double viewScale = 1;
    private double viewTx;
    private double viewTy;
    private double viewR = R;

    private final Graph graph;
    private final Canvas canvas = new Canvas();
    private Mode mode = Mode.SELECT;
    private Listener listener;
    private Step step;
    private Function<Edge, String> edgeLabeler = edge -> "w=" + trim(edge.getWeight());
    private final List<Bounds> edgeLabelBounds = new ArrayList<>();
    private final List<Bounds> badgeBounds = new ArrayList<>();

    private String selectedVertex;
    private String selectedEdgeKey;
    private String pendingVertex;
    private String hoverVertex;
    private String hoverEdgeKey;
    private String draggingVertex;
    private double dragOffsetX;
    private double dragOffsetY;
    private boolean moved;

    public GraphView(Graph graph) {
        this.graph = graph;
        getStyleClass().add("graph-view");
        setMinSize(300, 260);
        setFocusTraversable(true);
        getChildren().add(canvas);
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.setArcWidth(34);
        clip.setArcHeight(34);
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        canvas.widthProperty().addListener((obs, oldValue, newValue) -> draw());
        canvas.heightProperty().addListener((obs, oldValue, newValue) -> draw());

        canvas.setOnMousePressed(event -> {
            requestFocus();
            if (event.getButton() == MouseButton.PRIMARY) {
                onPressed(event.getX(), event.getY());
            } else if (event.getButton() == MouseButton.SECONDARY) {
                onSecondary(event.getX(), event.getY());
            }
        });
        canvas.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                onDragged(event.getX(), event.getY());
            }
        });
        canvas.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                onReleased();
            }
        });
        canvas.setOnMouseMoved(event -> onMoved(event.getX(), event.getY()));
        canvas.setOnMouseExited(event -> {
            hoverVertex = null;
            hoverEdgeKey = null;
            draw();
        });
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) {
                deleteSelection();
            }
        });
        widthProperty().addListener((obs, oldValue, newValue) -> draw());
        heightProperty().addListener((obs, oldValue, newValue) -> draw());
    }

    public void refresh() {
        if (selectedVertex != null && graph.getVertex(selectedVertex) == null) {
            selectedVertex = null;
        }
        if (selectedEdgeKey != null && graph.findEdgeByKey(selectedEdgeKey) == null) {
            selectedEdgeKey = null;
        }
        if (pendingVertex != null && graph.getVertex(pendingVertex) == null) {
            pendingVertex = null;
        }
        draw();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setMode(Mode mode) {
        this.mode = mode == null ? Mode.SELECT : mode;
        pendingVertex = null;
        setCursor(switch (this.mode) {
            case SELECT -> Cursor.HAND;
            case ADD_NODE, ADD_EDGE -> Cursor.CROSSHAIR;
            case DELETE -> Cursor.DISAPPEAR;
        });
        status(switch (this.mode) {
            case SELECT -> "Выбор: нажмите на вершину или ребро, вершину можно перетаскивать.";
            case ADD_NODE -> "Добавление вершины: нажмите на свободное место холста.";
            case ADD_EDGE -> "Добавление ребра: последовательно нажмите две вершины.";
            case DELETE -> "Удаление: нажмите на вершину или ребро.";
        });
        draw();
    }

    public Mode getMode() {
        return mode;
    }

    public void setStep(Step step) {
        this.step = step;
        draw();
    }

    public void clearStep() {
        this.step = null;
        draw();
    }

    public void setEdgeLabeler(Function<Edge, String> edgeLabeler) {
        this.edgeLabeler = edgeLabeler == null ? edge -> "w=" + trim(edge.getWeight()) : edgeLabeler;
        draw();
    }

    public void autoLayout() {
        graph.autoLayout(900, 600);
        refresh();
        notifyGraphChanged();
    }

    public String getSelectedVertex() {
        return selectedVertex;
    }

    public Edge getSelectedEdge() {
        return selectedEdgeKey == null ? null : graph.findEdgeByKey(selectedEdgeKey);
    }

    public void selectVertex(String id) {
        selectedVertex = id;
        selectedEdgeKey = null;
        pendingVertex = null;
        notifySelection();
        draw();
    }

    public void selectEdge(Edge edge) {
        selectedVertex = null;
        selectedEdgeKey = edge == null ? null : edge.key();
        pendingVertex = null;
        notifySelection();
        draw();
    }

    public void clearSelection() {
        selectedVertex = null;
        selectedEdgeKey = null;
        pendingVertex = null;
        notifySelection();
        draw();
    }

    public void deleteSelection() {
        if (selectedVertex != null) {
            String id = selectedVertex;
            if (graph.removeVertex(id)) {
                selectedVertex = null;
                notifyGraphChanged();
                status("Вершина " + id + " удалена вместе с инцидентными рёбрами.");
            }
        } else {
            Edge edge = getSelectedEdge();
            if (edge != null && graph.removeEdge(edge)) {
                selectedEdgeKey = null;
                notifyGraphChanged();
                status("Ребро " + edge.getFrom() + " — " + edge.getTo() + " удалено.");
            }
        }
        notifySelection();
        draw();
    }

    private void onPressed(double x, double y) {
        moved = false;
        Vertex node = hitNode(x, y);
        Edge edge = node == null ? hitEdge(x, y) : null;

        switch (mode) {
            case ADD_NODE -> {
                if (node != null) {
                    status("Вершины не должны пересекаться: выберите свободное место.");
                    return;
                }
                if (graph.vertexCount() >= 40) {
                    status("Достигнут предел 40 вершин для визуального редактора.");
                    return;
                }
                double px = toModelX(clampScreenX(x));
                double py = toModelY(clampScreenY(y));
                Vertex added = graph.addVertexAuto(px, py);
                if (added != null) {
                    selectedVertex = added.getId();
                    selectedEdgeKey = null;
                    notifyGraphChanged();
                    notifySelection();
                    status("Добавлена вершина " + added.getId() + ". Задайте её свойства в левой панели.");
                }
            }
            case ADD_EDGE -> {
                if (node == null) {
                    status("Нажмите на вершину — начало будущего ребра.");
                    return;
                }
                if (pendingVertex == null) {
                    pendingVertex = node.getId();
                    selectedVertex = pendingVertex;
                    selectedEdgeKey = null;
                    status("Начало ребра: " + pendingVertex + ". Теперь нажмите вторую вершину.");
                    notifySelection();
                } else if (pendingVertex.equals(node.getId())) {
                    status("Петли не поддерживаются: выберите другую вершину.");
                } else {
                    String from = pendingVertex;
                    String to = node.getId();
                    pendingVertex = null;
                    listener.edgeRequested(from, to);
                }
            }
            case DELETE -> {
                if (node != null) {
                    String id = node.getId();
                    graph.removeVertex(id);
                    if (id.equals(selectedVertex)) {
                        selectedVertex = null;
                    }
                    if (id.equals(pendingVertex)) {
                        pendingVertex = null;
                    }
                    selectedEdgeKey = null;
                    notifyGraphChanged();
                    notifySelection();
                    status("Вершина " + id + " удалена вместе с инцидентными рёбрами.");
                } else if (edge != null) {
                    graph.removeEdge(edge);
                    if (edge.key().equals(selectedEdgeKey)) {
                        selectedEdgeKey = null;
                    }
                    notifyGraphChanged();
                    notifySelection();
                    status("Ребро " + edge.getFrom() + " — " + edge.getTo() + " удалено.");
                } else {
                    status("Нажмите на вершину или ребро, которое нужно удалить.");
                }
            }
            case SELECT -> {
                if (node != null) {
                    selectedVertex = node.getId();
                    selectedEdgeKey = null;
                    draggingVertex = node.getId();
                    dragOffsetX = (x - screenX(node)) / viewScale;
                    dragOffsetY = (y - screenY(node)) / viewScale;
                    notifySelection();
                } else if (edge != null) {
                    selectedVertex = null;
                    selectedEdgeKey = edge.key();
                    notifySelection();
                } else {
                    selectedVertex = null;
                    selectedEdgeKey = null;
                    notifySelection();
                }
            }
        }
        draw();
    }

    private void onDragged(double x, double y) {
        if (mode != Mode.SELECT || draggingVertex == null) {
            return;
        }
        Vertex vertex = graph.getVertex(draggingVertex);
        if (vertex == null) {
            return;
        }
        double nx = toModelX(clampScreenX(x)) - dragOffsetX;
        double ny = toModelY(clampScreenY(y)) - dragOffsetY;
        if (Math.abs(vertex.getX() - nx) > 0.2 || Math.abs(vertex.getY() - ny) > 0.2) {
            vertex.setX(nx);
            vertex.setY(ny);
            moved = true;
            draw();
        }
    }

    private void onReleased() {
        draggingVertex = null;
        if (moved) {
            notifyGraphChanged();
            status("Положение вершины изменено.");
        }
        moved = false;
    }

    private void onMoved(double x, double y) {
        Vertex node = hitNode(x, y);
        Edge edge = node == null ? hitEdge(x, y) : null;
        String nextNode = node == null ? null : node.getId();
        String nextEdge = edge == null ? null : edge.key();
        if (!java.util.Objects.equals(nextNode, hoverVertex) || !java.util.Objects.equals(nextEdge, hoverEdgeKey)) {
            hoverVertex = nextNode;
            hoverEdgeKey = nextEdge;
            draw();
        }
    }

    private void onSecondary(double x, double y) {
        Vertex node = hitNode(x, y);
        Edge edge = node == null ? hitEdge(x, y) : null;
        javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu();
        if (node != null) {
            selectedVertex = node.getId();
            selectedEdgeKey = null;
            javafx.scene.control.MenuItem delete = new javafx.scene.control.MenuItem("Удалить вершину " + node.getId());
            delete.setOnAction(event -> {
                graph.removeVertex(node.getId());
                selectedVertex = null;
                notifyGraphChanged();
                notifySelection();
                draw();
            });
            javafx.scene.control.MenuItem edit = new javafx.scene.control.MenuItem("Свойства вершины");
            edit.setOnAction(event -> notifySelection());
            menu.getItems().addAll(edit, delete);
        } else if (edge != null) {
            selectedVertex = null;
            selectedEdgeKey = edge.key();
            javafx.scene.control.MenuItem delete = new javafx.scene.control.MenuItem("Удалить ребро");
            delete.setOnAction(event -> {
                graph.removeEdge(edge);
                selectedEdgeKey = null;
                notifyGraphChanged();
                notifySelection();
                draw();
            });
            javafx.scene.control.MenuItem edit = new javafx.scene.control.MenuItem("Свойства ребра");
            edit.setOnAction(event -> notifySelection());
            menu.getItems().addAll(edit, delete);
        }
        if (!menu.getItems().isEmpty()) {
            notifySelection();
            draw();
            menu.show(this, x + 8, y + 8);
        }
    }

    private Vertex hitNode(double x, double y) {
        Vertex result = null;
        double hitRadius = viewR + 8;
        for (Vertex vertex : graph.getVertices()) {
            double dx = x - screenX(vertex);
            double dy = y - screenY(vertex);
            if (dx * dx + dy * dy <= hitRadius * hitRadius) {
                result = vertex;
            }
        }
        return result;
    }

    private Edge hitEdge(double x, double y) {
        Edge best = null;
        double bestDistance = 10;
        for (Edge edge : graph.getEdges()) {
            Vertex a = graph.getVertex(edge.getFrom());
            Vertex b = graph.getVertex(edge.getTo());
            if (a == null || b == null) {
                continue;
            }
            double distance = distanceToSegment(x, y, screenX(a), screenY(a), screenX(b), screenY(b));
            if (distance < bestDistance) {
                bestDistance = distance;
                best = edge;
            }
        }
        return best;
    }

    private static double distanceToSegment(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length2 = dx * dx + dy * dy;
        if (length2 < 1.0e-9) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / length2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(px - (x1 + t * dx), py - (y1 + t * dy));
    }

    private double clampScreenX(double x) {
        return Math.max(24, Math.min(Math.max(24, getWidth() - 24), x));
    }

    private double clampScreenY(double y) {
        return Math.max(24, Math.min(Math.max(24, getHeight() - 24), y));
    }

    private double toModelX(double x) {
        return (x - viewTx) / viewScale;
    }

    private double toModelY(double y) {
        return (y - viewTy) / viewScale;
    }

    private double screenX(Vertex vertex) {
        return vertex.getX() * viewScale + viewTx;
    }

    private double screenY(Vertex vertex) {
        return vertex.getY() * viewScale + viewTy;
    }

    private void updateTransform(double width, double height) {
        if (width < 20 || height < 20) {
            viewScale = 1;
            viewTx = 0;
            viewTy = 0;
            viewR = R;
            return;
        }
        double worldWidth = 900;
        double worldHeight = 600;
        double margin = 34;
        double availableW = Math.max(80, width - margin * 2);
        double availableH = Math.max(80, height - margin * 2);
        viewScale = Math.min(1.0, Math.min(availableW / worldWidth, availableH / worldHeight));
        viewScale = Math.max(0.32, viewScale);
        viewTx = width / 2 - worldWidth * viewScale / 2;
        viewTy = height / 2 - worldHeight * viewScale / 2;
        viewR = Math.max(17.5, R * viewScale);
    }

    private void draw() {
        double width = Math.max(1, canvas.getWidth());
        double height = Math.max(1, canvas.getHeight());
        GraphicsContext g = canvas.getGraphicsContext2D();
        edgeLabelBounds.clear();
        badgeBounds.clear();
        g.clearRect(0, 0, width, height);
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, GraphPalette.CANVAS_0),
                new Stop(0.55, GraphPalette.CANVAS_1),
                new Stop(1, GraphPalette.CANVAS_2)));
        g.fillRect(0, 0, width, height);
        drawGrid(g, width, height);
        updateTransform(width, height);

        if (graph.vertexCount() == 0) {
            drawEmpty(g, width, height);
            return;
        }

        if (step != null && !step.getResidualArcs().isEmpty()) {
            drawResidualArcs(g, width, height);
        }

        Map<String, EdgeVisual> edgeVisuals = step == null ? Map.of() : step.getEdgeVisuals();
        for (Edge edge : graph.getEdges()) {
            drawEdge(g, edge, edgeVisuals.getOrDefault(edge.key(), EdgeVisual.NORMAL));
        }
        if (pendingVertex != null) {
            drawPendingMarker(g);
        }
        for (Vertex vertex : graph.getVertices()) {
            drawNode(g, vertex);
        }
    }

    private void drawGrid(GraphicsContext g, double width, double height) {
        g.setFill(GraphPalette.GRID);
        for (double x = 18; x < width; x += 24) {
            for (double y = 18; y < height; y += 24) {
                g.fillOval(x - 1, y - 1, 2, 2);
            }
        }
        g.setFill(GraphPalette.GLOW.deriveColor(0, 1, 1, 0.55));
        g.fillOval(width - 190, -100, 260, 260);
        g.fillOval(-90, height - 150, 210, 210);
    }

    private void drawEmpty(GraphicsContext g, double width, double height) {
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFill(GraphPalette.EMPTY_TITLE);
        g.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 22));
        g.fillText("Граф пока пуст", width / 2, height / 2 - 16);
        g.setFont(Font.font("Segoe UI", 13));
        g.setFill(GraphPalette.EMPTY_HINT);
        g.fillText("Выберите «+ Вершина» и нажмите на холст", width / 2, height / 2 + 18);
    }

    private void drawEdge(GraphicsContext g, Edge edge, EdgeVisual visual) {
        Vertex a = graph.getVertex(edge.getFrom());
        Vertex b = graph.getVertex(edge.getTo());
        if (a == null || b == null) {
            return;
        }
        double ax = screenX(a);
        double ay = screenY(a);
        double bx = screenX(b);
        double by = screenY(b);
        double dx = bx - ax;
        double dy = by - ay;
        double length = Math.hypot(dx, dy);
        if (length < 1) {
            return;
        }
        double ux = dx / length;
        double uy = dy / length;
        double sx = ax + ux * (viewR + 2);
        double sy = ay + uy * (viewR + 2);
        double ex = bx - ux * (viewR + (graph.isDirected() ? 8 : 2));
        double ey = by - uy * (viewR + (graph.isDirected() ? 8 : 2));

        boolean selected = edge.key().equals(selectedEdgeKey);
        boolean hover = edge.key().equals(hoverEdgeKey);
        Color color = edgeColor(visual);
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        if (selected || hover) {
            g.setStroke(selected ? GraphPalette.SELECTION_HALO : GraphPalette.HOVER_RING);
            g.setLineWidth(selected ? 11 : 8);
            g.setLineDashes();
            g.strokeLine(sx, sy, ex, ey);
        }
        g.setStroke(color);
        g.setLineWidth(edgeWidth(visual, selected));
        if (visual == EdgeVisual.REJECTED) {
            g.setLineDashes(8, 6);
        } else if (visual == EdgeVisual.CONSIDERED) {
            g.setLineDashes(5, 5);
        } else {
            g.setLineDashes();
        }
        g.strokeLine(sx, sy, ex, ey);
        g.setLineDashes();
        if (graph.isDirected()) {
            drawArrow(g, ex, ey, ux, uy, color, Math.max(9, edgeWidth(visual, selected) + 4));
        }

        String label = step != null && step.getEdgeLabels().get(edge.key()) != null
                ? step.getEdgeLabels().get(edge.key())
                : edgeLabeler.apply(edge);
        if (label != null && !label.isBlank()) {
            double mx = (sx + ex) / 2 - uy * 15;
            double my = (sy + ey) / 2 + ux * 15;
            drawPill(g, label, mx, my, color, selected);
        }
    }

    private void drawArrow(GraphicsContext g, double x, double y, double ux, double uy, Color color, double size) {
        double angle = Math.atan2(uy, ux);
        double left = angle + Math.PI * 0.82;
        double right = angle - Math.PI * 0.82;
        double x1 = x + Math.cos(left) * size;
        double y1 = y + Math.sin(left) * size;
        double x2 = x + Math.cos(right) * size;
        double y2 = y + Math.sin(right) * size;
        g.setFill(color);
        g.fillPolygon(new double[]{x, x1, x2}, new double[]{y, y1, y2}, 3);
    }

    private void drawNode(GraphicsContext g, Vertex vertex) {
        NodeVisual visual = step == null ? NodeVisual.NORMAL : step.getNodeVisuals().getOrDefault(vertex.getId(), NodeVisual.NORMAL);
        boolean selected = vertex.getId().equals(selectedVertex);
        boolean hover = vertex.getId().equals(hoverVertex);
        boolean pending = vertex.getId().equals(pendingVertex);
        Color fill = nodeFill(visual);
        Color stroke = nodeStroke(visual);
        double x = screenX(vertex);
        double y = screenY(vertex);
        double r = viewR;

        g.setFill(GraphPalette.NODE_SHADOW);
        g.fillOval(x - r + 2, y - r + 6, r * 2, r * 2);
        if (selected || pending) {
            g.setStroke(GraphPalette.SELECTION_HALO);
            g.setLineWidth(8);
            g.strokeOval(x - r - 6, y - r - 6, r * 2 + 12, r * 2 + 12);
            g.setStroke(GraphPalette.SELECTION_RING);
            g.setLineWidth(2.5);
            g.strokeOval(x - r - 6, y - r - 6, r * 2 + 12, r * 2 + 12);
        } else if (hover) {
            g.setStroke(GraphPalette.HOVER_RING);
            g.setLineWidth(6);
            g.strokeOval(x - r - 4, y - r - 4, r * 2 + 8, r * 2 + 8);
        }
        g.setFill(fill);
        g.fillOval(x - r, y - r, r * 2, r * 2);
        g.setStroke(stroke);
        g.setLineWidth(2.3);
        g.strokeOval(x - r, y - r, r * 2, r * 2);

        String label = vertex.getId();
        g.setFill(nodeText(visual));
        double fontSize = r < 20 ? 11 : (label.length() > 2 ? 13 : 15);
        g.setFont(Font.font("Segoe UI", FontWeight.BOLD, fontSize));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(label, x, y + 0.5);

        String badge = step == null ? null : step.getNodeBadges().get(vertex.getId());
        if (badge != null && !badge.isBlank()) {
            drawBadge(g, badge, x, y - r - 17);
        } else if (pending) {
            drawBadge(g, "начало", x, y - r - 17);
        }
    }

    private void drawPendingMarker(GraphicsContext g) {
        Vertex vertex = graph.getVertex(pendingVertex);
        if (vertex == null) {
            return;
        }
        g.setStroke(GraphPalette.SELECTION_RING.deriveColor(0, 1, 1, 0.65));
        g.setLineWidth(2);
        g.setLineDashes(5, 5);
        g.strokeOval(screenX(vertex) - viewR - 12, screenY(vertex) - viewR - 12,
                viewR * 2 + 24, viewR * 2 + 24);
        g.setLineDashes();
    }

    private void drawResidualArcs(GraphicsContext g, double width, double height) {
        g.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        for (Step.ResidualArc arc : step.getResidualArcs()) {
            Vertex a = graph.getVertex(arc.from());
            Vertex b = graph.getVertex(arc.to());
            if (a == null || b == null) {
                continue;
            }
            double ax = screenX(a);
            double ay = screenY(a);
            double bx = screenX(b);
            double by = screenY(b);
            double dx = bx - ax;
            double dy = by - ay;
            double length = Math.hypot(dx, dy);
            if (length < 1) {
                continue;
            }
            double nx = -dy / length;
            double ny = dx / length;
            double offset = (arc.reverse() ? 23 : -23) * Math.max(0.7, viewScale);
            double sx = ax + dx / length * (viewR + 3) + nx * offset;
            double sy = ay + dy / length * (viewR + 3) + ny * offset;
            double ex = bx - dx / length * (viewR + 9) + nx * offset;
            double ey = by - dy / length * (viewR + 9) + ny * offset;
            double cx = (ax + bx) / 2 + nx * (offset * 1.9);
            double cy = (ay + by) / 2 + ny * (offset * 1.9);
            g.setStroke(arc.reverse()
                    ? GraphPalette.EDGE_REVERSE_RESIDUAL.deriveColor(0, 1, 1, 0.88)
                    : GraphPalette.EDGE_RESIDUAL.deriveColor(0, 1, 1, 0.92));
            g.setLineWidth(1.8);
            g.setLineDashes(5, 5);
            g.beginPath();
            g.moveTo(sx, sy);
            g.quadraticCurveTo(cx, cy, ex, ey);
            g.stroke();
            g.setLineDashes();
            double tx = ex - cx;
            double ty = ey - cy;
            double tangent = Math.hypot(tx, ty);
            if (tangent > 0.1) {
                drawArrow(g, ex, ey, tx / tangent, ty / tangent,
                        arc.reverse() ? GraphPalette.EDGE_REVERSE_RESIDUAL : GraphPalette.EDGE_RESIDUAL,
                        7.5);
            }
            g.setFill(arc.reverse() ? GraphPalette.REVERSE_RESIDUAL_LABEL : GraphPalette.RESIDUAL_LABEL);
            g.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11));
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText("δ=" + trim(arc.residual()), cx, cy - 8);
        }
    }

    private void drawPill(GraphicsContext g, String text, double cx, double cy, Color color, boolean selected) {
        g.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11.5));
        double tw = measure(text, Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11.5));
        double w = tw + 14;
        double h = 19;
        for (int attempt = 0; attempt < 8; attempt++) {
            Bounds candidate = new BoundingBox(cx - w / 2, cy - h / 2, w, h);
            if (!intersectsAny(edgeLabelBounds, candidate)) {
                break;
            }
            cy -= h + 4;
        }
        g.setFill(GraphPalette.PILL_BACKGROUND);
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, 9, 9);
        g.setStroke(selected ? GraphPalette.SELECTION_RING : color.deriveColor(0, 1, 1, 0.72));
        g.setLineWidth(1);
        g.strokeRoundRect(cx - w / 2, cy - h / 2, w, h, 9, 9);
        g.setFill(selected ? GraphPalette.PILL_SELECTED_TEXT : color.interpolate(Color.WHITE, 0.58));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(text, cx, cy + 0.5);
        edgeLabelBounds.add(new BoundingBox(cx - w / 2, cy - h / 2, w, h));
    }

    private void drawBadge(GraphicsContext g, String text, double cx, double cy) {
        Font font = Font.font("Segoe UI", FontWeight.SEMI_BOLD, 11);
        g.setFont(font);
        double tw = measure(text, font);
        double w = tw + 14;
        double h = 20;
        for (int attempt = 0; attempt < 8; attempt++) {
            Bounds candidate = new BoundingBox(cx - w / 2, cy - h / 2, w, h);
            if (!intersectsAny(edgeLabelBounds, candidate) && !intersectsAny(badgeBounds, candidate)) {
                break;
            }
            cy -= h + 4;
        }
        g.setFill(GraphPalette.BADGE_BACKGROUND);
        g.fillRoundRect(cx - w / 2, cy - h / 2, w, h, 10, 10);
        g.setStroke(GraphPalette.BADGE_BORDER);
        g.setLineWidth(1);
        g.strokeRoundRect(cx - w / 2, cy - h / 2, w, h, 10, 10);
        g.setFill(GraphPalette.BADGE_TEXT);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(text, cx, cy + 0.5);
        badgeBounds.add(new BoundingBox(cx - w / 2, cy - h / 2, w, h));
    }

    private static boolean intersectsAny(List<Bounds> bounds, Bounds candidate) {
        for (Bounds item : bounds) {
            if (item.intersects(candidate)) {
                return true;
            }
        }
        return false;
    }

    private static double measure(String text, Font font) {
        Text helper = new Text(text);
        helper.setFont(font);
        return helper.getLayoutBounds().getWidth();
    }

    private static Color edgeColor(EdgeVisual visual) {
        return GraphPalette.edgeColor(visual);
    }

    private static double edgeWidth(EdgeVisual visual, boolean selected) {
        double width = switch (visual) {
            case NORMAL -> 2.4;
            case CONSIDERED -> 3.0;
            case ACTIVE -> 3.8;
            case ACCEPTED -> 4.2;
            case REJECTED -> 2.8;
            case CUT -> 5.0;
            case TREE -> 4.2;
            case PATH -> 4.4;
            case FLOW -> 3.8;
            case RESIDUAL -> 3.0;
        };
        return selected ? width + 1 : width;
    }

    private static Color nodeFill(NodeVisual visual) {
        return GraphPalette.nodeFill(visual);
    }

    private static Color nodeStroke(NodeVisual visual) {
        return GraphPalette.nodeStroke(visual);
    }

    private static Color nodeText(NodeVisual visual) {
        return GraphPalette.nodeText(visual);
    }

    private static String trim(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0e-9) {
            return Long.toString(Math.round(value));
        }
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    private void notifySelection() {
        if (listener != null) {
            listener.selectionChanged();
        }
    }

    private void notifyGraphChanged() {
        if (listener != null) {
            listener.graphChanged();
        }
    }

    private void status(String text) {
        if (listener != null) {
            listener.statusChanged(text);
        }
    }
}
