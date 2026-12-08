package ru.chelgu.alg5.ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Vertex;

/** Небольшая неинтерактивная миниатюра графа для галереи пресетов. */
final class GraphPreview extends Pane {
    private final Canvas canvas = new Canvas();
    private Graph graph;

    GraphPreview(Graph graph) {
        this.graph = graph;
        getStyleClass().add("preset-preview");
        getChildren().add(canvas);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        canvas.widthProperty().addListener((obs, oldValue, newValue) -> draw());
        canvas.heightProperty().addListener((obs, oldValue, newValue) -> draw());
        setMinSize(120, 92);
        setPrefSize(320, 108);
    }

    void setGraph(Graph graph) {
        this.graph = graph;
        draw();
    }

    private void draw() {
        double width = Math.max(1, canvas.getWidth());
        double height = Math.max(1, canvas.getHeight());
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, width, height);
        g.setFill(GraphPalette.CANVAS_1);
        g.fillRoundRect(0, 0, width, height, 10, 10);
        g.setFill(GraphPalette.GRID.deriveColor(0, 1, 1, 0.7));
        for (double x = 12; x < width; x += 22) {
            for (double y = 12; y < height; y += 22) {
                g.fillOval(x, y, 1.4, 1.4);
            }
        }
        if (graph == null || graph.vertexCount() == 0) {
            g.setFill(GraphPalette.EMPTY_HINT);
            g.setFont(Font.font("Segoe UI", 11));
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText("Пустой граф", width / 2, height / 2);
            return;
        }

        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (Vertex vertex : graph.getVertices()) {
            minX = Math.min(minX, vertex.getX());
            minY = Math.min(minY, vertex.getY());
            maxX = Math.max(maxX, vertex.getX());
            maxY = Math.max(maxY, vertex.getY());
        }
        double margin = 18;
        double spanX = Math.max(1, maxX - minX);
        double spanY = Math.max(1, maxY - minY);
        double scale = Math.min((width - margin * 2) / spanX, (height - margin * 2) / spanY);
        double offsetX = width / 2 - (minX + maxX) / 2 * scale;
        double offsetY = height / 2 - (minY + maxY) / 2 * scale;
        double radius = Math.max(7, Math.min(10, 8 * scale / 0.8));

        for (Edge edge : graph.getEdges()) {
            Vertex a = graph.getVertex(edge.getFrom());
            Vertex b = graph.getVertex(edge.getTo());
            if (a == null || b == null) {
                continue;
            }
            double ax = a.getX() * scale + offsetX;
            double ay = a.getY() * scale + offsetY;
            double bx = b.getX() * scale + offsetX;
            double by = b.getY() * scale + offsetY;
            double dx = bx - ax;
            double dy = by - ay;
            double length = Math.hypot(dx, dy);
            if (length < 1) {
                continue;
            }
            double ux = dx / length;
            double uy = dy / length;
            double sx = ax + ux * (radius + 1);
            double sy = ay + uy * (radius + 1);
            double ex = bx - ux * (radius + (graph.isDirected() ? 5 : 1));
            double ey = by - uy * (radius + (graph.isDirected() ? 5 : 1));
            g.setStroke(GraphPalette.EDGE_NORMAL.deriveColor(0, 1, 1, 0.9));
            g.setLineWidth(1.5);
            g.strokeLine(sx, sy, ex, ey);
            if (graph.isDirected()) {
                drawArrow(g, ex, ey, ux, uy);
            }
        }

        for (Vertex vertex : graph.getVertices()) {
            double x = vertex.getX() * scale + offsetX;
            double y = vertex.getY() * scale + offsetY;
            g.setFill(GraphPalette.NODE_SHADOW);
            g.fillOval(x - radius + 1, y - radius + 2, radius * 2, radius * 2);
            g.setFill(GraphPalette.NODE_NORMAL_FILL);
            g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            g.setStroke(GraphPalette.NODE_NORMAL_STROKE);
            g.setLineWidth(1.2);
            g.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
            g.setFill(GraphPalette.NODE_NORMAL_TEXT);
            g.setFont(Font.font("Segoe UI", FontWeight.BOLD, radius < 9 ? 7.5 : 8.5));
            g.setTextAlign(TextAlignment.CENTER);
            g.setTextBaseline(VPos.CENTER);
            g.fillText(vertex.getId(), x, y + 0.5);
        }
    }

    private static void drawArrow(GraphicsContext g, double x, double y, double ux, double uy) {
        double angle = Math.atan2(uy, ux);
        double left = angle + Math.PI * 0.84;
        double right = angle - Math.PI * 0.84;
        double size = 5;
        g.setFill(GraphPalette.EDGE_NORMAL);
        g.fillPolygon(
                new double[]{x, x + Math.cos(left) * size, x + Math.cos(right) * size},
                new double[]{y, y + Math.sin(left) * size, y + Math.sin(right) * size},
                3);
    }
}
