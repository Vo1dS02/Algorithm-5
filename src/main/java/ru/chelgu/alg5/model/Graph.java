package ru.chelgu.alg5.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Изменяемая модель графа: вершины, рёбра, матрицы, служебные операции. */
public final class Graph {
    private String name;
    private boolean directed;
    private final List<Vertex> vertices = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();

    public Graph(String name, boolean directed) {
        this.name = name;
        this.directed = directed;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? "Граф" : name;
    }

    public boolean isDirected() {
        return directed;
    }

    /**
     * Проверяет, можно ли переключить ориентацию без потери рёбер.
     * В неориентированном графе не может быть двух встречных рёбер.
     */
    public boolean canSetDirected(boolean directed) {
        if (directed) {
            return true;
        }
        Set<String> keys = new LinkedHashSet<>();
        for (Edge edge : edges) {
            if (!keys.add(unorderedKey(edge.getFrom(), edge.getTo()))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Переключает ориентацию. Если при переходе к неориентированному графу
     * встречные рёбра были бы потеряны, состояние не меняется.
     *
     * @return true, если ориентация изменена; false, если операция отклонена
     */
    public boolean setDirected(boolean directed) {
        if (!canSetDirected(directed)) {
            return false;
        }
        this.directed = directed;
        return true;
    }

    public List<Vertex> getVertices() {
        return vertices;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public int vertexCount() {
        return vertices.size();
    }

    public int edgeCount() {
        return edges.size();
    }

    public boolean isEmpty() {
        return vertices.isEmpty();
    }

    public Vertex getVertex(String id) {
        if (id == null) {
            return null;
        }
        for (Vertex vertex : vertices) {
            if (vertex.getId().equals(id)) {
                return vertex;
            }
        }
        return null;
    }

    public boolean hasVertex(String id) {
        return getVertex(id) != null;
    }

    public Vertex addVertex(String id, double x, double y) {
        Objects.requireNonNull(id, "id");
        if (id.isBlank() || hasVertex(id)) {
            return null;
        }
        Vertex vertex = new Vertex(id, x, y);
        vertices.add(vertex);
        return vertex;
    }

    public Vertex addVertexAuto(double x, double y) {
        String id = nextVertexId();
        return addVertex(id, x, y);
    }

    public String nextVertexId() {
        for (char c = 'A'; c <= 'Z'; c++) {
            String candidate = String.valueOf(c);
            if (!hasVertex(candidate)) {
                return candidate;
            }
        }
        int index = 1;
        while (hasVertex("V" + index)) {
            index++;
        }
        return "V" + index;
    }

    public boolean removeVertex(String id) {
        Vertex vertex = getVertex(id);
        if (vertex == null) {
            return false;
        }
        vertices.remove(vertex);
        edges.removeIf(edge -> edge.getFrom().equals(id) || edge.getTo().equals(id));
        return true;
    }

    public boolean renameVertex(String oldId, String newId) {
        if (oldId == null || newId == null || newId.isBlank()) {
            return false;
        }
        if (!oldId.equals(newId) && hasVertex(newId)) {
            return false;
        }
        Vertex vertex = getVertex(oldId);
        if (vertex == null) {
            return false;
        }
        vertex.setId(newId);
        for (Edge edge : edges) {
            if (edge.getFrom().equals(oldId)) {
                edge.setFrom(newId);
            }
            if (edge.getTo().equals(oldId)) {
                edge.setTo(newId);
            }
        }
        return true;
    }

    public Edge findEdge(String from, String to) {
        for (Edge edge : edges) {
            if (edge.connects(from, to, directed)) {
                return edge;
            }
        }
        return null;
    }

    public Edge findEdgeByKey(String key) {
        for (Edge edge : edges) {
            if (edge.key().equals(key)) {
                return edge;
            }
        }
        return null;
    }

    public Edge addEdge(String from, String to, double weight, double capacity) {
        if (from == null || to == null || from.equals(to)) {
            return null;
        }
        if (!hasVertex(from) || !hasVertex(to)) {
            return null;
        }
        if (findEdge(from, to) != null) {
            return null;
        }
        Edge edge = new Edge(from, to, weight, capacity);
        edges.add(edge);
        return edge;
    }

    public boolean removeEdge(Edge edge) {
        return edge != null && edges.remove(edge);
    }

    /**
     * Меняет направление дуги, если после разворота не возникает дубликата.
     * Для неориентированного графа операция не имеет смысла и отклоняется.
     */
    public boolean reverseEdge(Edge edge) {
        if (!directed || edge == null || !edges.contains(edge)) {
            return false;
        }
        String newFrom = edge.getTo();
        String newTo = edge.getFrom();
        if (findEdge(newFrom, newTo) != null) {
            return false;
        }
        edge.setFrom(newFrom);
        edge.setTo(newTo);
        return true;
    }

    public void clear() {
        edges.clear();
        vertices.clear();
    }

    public void clearFlows() {
        for (Edge edge : edges) {
            edge.setFlow(0);
        }
    }

    public double totalWeight() {
        double sum = 0;
        for (Edge edge : edges) {
            sum += edge.getWeight();
        }
        return sum;
    }

    /** Исходящие дуги для ориентированного графа, все инцидентные — для неориентированного. */
    public List<Incident> outgoing(String id) {
        List<Incident> result = new ArrayList<>();
        for (Edge edge : edges) {
            if (edge.getFrom().equals(id)) {
                result.add(new Incident(edge, edge.getTo(), true));
            } else if (!directed && edge.getTo().equals(id)) {
                result.add(new Incident(edge, edge.getFrom(), false));
            }
        }
        return result;
    }

    /** Все инцидентные рёбра, включая входящие. */
    public List<Incident> incident(String id) {
        List<Incident> result = new ArrayList<>();
        for (Edge edge : edges) {
            if (edge.getFrom().equals(id)) {
                result.add(new Incident(edge, edge.getTo(), true));
            } else if (edge.getTo().equals(id)) {
                result.add(new Incident(edge, edge.getFrom(), false));
            }
        }
        return result;
    }

    public List<Incident> incoming(String id) {
        List<Incident> result = new ArrayList<>();
        for (Edge edge : edges) {
            if (edge.getTo().equals(id)) {
                result.add(new Incident(edge, edge.getFrom(), false));
            }
        }
        return result;
    }

    public Set<String> vertexIds() {
        Set<String> ids = new LinkedHashSet<>();
        for (Vertex vertex : vertices) {
            ids.add(vertex.getId());
        }
        return ids;
    }

    /** Матрица смежности: вес ребра, 0 — ребра нет. */
    public double[][] adjacencyMatrix() {
        int n = vertices.size();
        double[][] matrix = new double[n][n];
        Map<String, Integer> index = indexMap();
        for (Edge edge : edges) {
            int i = index.get(edge.getFrom());
            int j = index.get(edge.getTo());
            matrix[i][j] = edge.getWeight();
            if (!directed) {
                matrix[j][i] = edge.getWeight();
            }
        }
        return matrix;
    }

    /** Матрица пропускных способностей транспортной сети. */
    public double[][] capacityMatrix() {
        int n = vertices.size();
        double[][] matrix = new double[n][n];
        Map<String, Integer> index = indexMap();
        for (Edge edge : edges) {
            int i = index.get(edge.getFrom());
            int j = index.get(edge.getTo());
            matrix[i][j] = edge.getCapacity();
            if (!directed) {
                matrix[j][i] = edge.getCapacity();
            }
        }
        return matrix;
    }

    /** Матрица потоков транспортной сети. */
    public double[][] flowMatrix() {
        int n = vertices.size();
        double[][] matrix = new double[n][n];
        Map<String, Integer> index = indexMap();
        for (Edge edge : edges) {
            int i = index.get(edge.getFrom());
            int j = index.get(edge.getTo());
            matrix[i][j] = edge.getFlow();
        }
        return matrix;
    }

    /**
     * Матрица инцидентности. Для ориентированного графа: +1 у начала дуги,
     * -1 у конца. Для неориентированного: 1 у обоих концов.
     */
    public double[][] incidenceMatrix() {
        int n = vertices.size();
        double[][] matrix = new double[edges.size()][n];
        Map<String, Integer> index = indexMap();
        for (int row = 0; row < edges.size(); row++) {
            Edge edge = edges.get(row);
            int from = index.get(edge.getFrom());
            int to = index.get(edge.getTo());
            if (directed) {
                matrix[row][from] = 1;
                matrix[row][to] = -1;
            } else {
                matrix[row][from] = 1;
                matrix[row][to] = 1;
            }
        }
        return matrix;
    }

    public Map<String, Integer> indexMap() {
        Map<String, Integer> index = new LinkedHashMap<>();
        for (int i = 0; i < vertices.size(); i++) {
            index.put(vertices.get(i).getId(), i);
        }
        return index;
    }

    public Graph copy() {
        Graph copy = new Graph(name, directed);
        for (Vertex vertex : vertices) {
            copy.vertices.add(vertex.copy());
        }
        for (Edge edge : edges) {
            copy.edges.add(edge.copy());
        }
        return copy;
    }

    /** Заменяет содержимое графа, сохраняя ссылку на объект для всех панелей интерфейса. */
    public void replaceWith(Graph source) {
        Objects.requireNonNull(source, "source");
        this.name = source.name;
        this.directed = source.directed;
        this.vertices.clear();
        this.edges.clear();
        for (Vertex vertex : source.vertices) {
            this.vertices.add(vertex.copy());
        }
        for (Edge edge : source.edges) {
            this.edges.add(edge.copy());
        }
    }

    public boolean hasEdgeKey(String key) {
        return findEdgeByKey(key) != null;
    }

    public double totalCapacity() {
        double sum = 0;
        for (Edge edge : edges) {
            sum += edge.getCapacity();
        }
        return sum;
    }

    /** Автоматическая раскладка по окружности (для импорта и загрузки без координат). */
    public void autoLayout() {
        autoLayout(860, 540);
    }

    public void autoLayout(double width, double height) {
        int n = vertices.size();
        if (n == 0) {
            return;
        }
        double margin = 90;
        double cx = width / 2;
        double cy = height / 2;
        double radius = Math.max(60, Math.min(width, height) / 2 - margin);
        if (n == 1) {
            vertices.get(0).setX(cx);
            vertices.get(0).setY(cy);
            return;
        }
        for (int i = 0; i < n; i++) {
            double angle = -Math.PI / 2 + 2 * Math.PI * i / n;
            vertices.get(i).setX(cx + radius * Math.cos(angle));
            vertices.get(i).setY(cy + radius * Math.sin(angle));
        }
    }

    /** Проверка целостности после загрузки из файла. */
    public void validate() {
        Set<String> ids = new LinkedHashSet<>();
        for (Vertex vertex : vertices) {
            if (vertex.getId() == null || vertex.getId().isBlank()) {
                throw new IllegalArgumentException("Вершина с пустым идентификатором");
            }
            if (!ids.add(vertex.getId())) {
                throw new IllegalArgumentException("Повторяющийся идентификатор вершины: " + vertex.getId());
            }
        }
        Set<String> keys = new LinkedHashSet<>();
        for (Edge edge : edges) {
            if (!ids.contains(edge.getFrom()) || !ids.contains(edge.getTo())) {
                throw new IllegalArgumentException("Ребро ссылается на отсутствующую вершину: " + edge);
            }
            if (edge.getFrom().equals(edge.getTo())) {
                throw new IllegalArgumentException("Петля не поддерживается: " + edge);
            }
            String key = directed ? edge.key() : unorderedKey(edge.getFrom(), edge.getTo());
            if (!keys.add(key)) {
                throw new IllegalArgumentException("Повторяющееся ребро: " + edge);
            }
        }
    }

    public static String unorderedKey(String a, String b) {
        return a.compareTo(b) <= 0 ? a + "\u0001" + b : b + "\u0001" + a;
    }

    public Collection<Edge> edgesSnapshot() {
        return new ArrayList<>(edges);
    }

    /** Пара «ребро + сосед» для обходов. */
    public record Incident(Edge edge, String neighbor, boolean outgoing) {
    }
}
