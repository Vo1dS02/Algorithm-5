package ru.chelgu.alg5.analysis;

import ru.chelgu.alg5.algorithms.MaxFlowAlgorithms;
import ru.chelgu.alg5.algorithms.MstAlgorithms;
import ru.chelgu.alg5.algorithms.ShortestPathAlgorithms;
import ru.chelgu.alg5.algorithms.TraversalAlgorithms;
import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Graph;

/** Алгоритмы, для которых строится теоретическая и экспериментальная оценка сложности. */
public enum ComplexityKind {
    BFS("BFS — обход в ширину", "BFS",
            "O(V + E)", "O(V)",
            "Обход в ширину посещает каждую вершину и просматривает каждое ребро. "
                    + "Очередь хранит вершины текущего фронта.",
            GraphShape.UNDIRECTED, 200, 800),
    DFS("DFS — обход в глубину", "DFS",
            "O(V + E)", "O(V)",
            "Обход в глубину идёт по одному пути до конца и возвращается назад. "
                    + "Стек рекурсии хранит текущую ветвь.",
            GraphShape.UNDIRECTED, 200, 800),
    MAX_FLOW("Эдмондс—Карп", "Эдмондс—Карп",
            "O(V · E²)", "O(V + E)",
            "На каждой итерации строится остаточная сеть и выполняется BFS. "
                    + "Число дополняющих путей ограничено произведением V и E.",
            GraphShape.FLOW, 50, 260),
    MST("Краскал", "Краскал",
            "O(E log E)", "O(V)",
            "Рёбра сортируются по весу, а DSU проверяет, образует ли ребро цикл. "
                    + "Основной вклад даёт сортировка.",
            GraphShape.UNDIRECTED, 120, 800),
    DIJKSTRA("Дейкстра", "Дейкстра",
            "O(V² + E)", "O(V)",
            "В текущей реализации минимум ищется линейным просмотром массива расстояний. "
                    + "Для разреженных графов возможна очередь с приоритетом.",
            GraphShape.DIRECTED, 120, 800);

    private final String title;
    private final String shortTitle;
    private final String timeComplexity;
    private final String memoryComplexity;
    private final String description;
    private final GraphShape shape;
    private final int maxVertices;
    private final int maxEdges;

    ComplexityKind(String title, String shortTitle, String timeComplexity, String memoryComplexity,
                   String description, GraphShape shape, int maxVertices, int maxEdges) {
        this.title = title;
        this.shortTitle = shortTitle;
        this.timeComplexity = timeComplexity;
        this.memoryComplexity = memoryComplexity;
        this.description = description;
        this.shape = shape;
        this.maxVertices = maxVertices;
        this.maxEdges = maxEdges;
    }

    public String title() {
        return title;
    }

    public String shortTitle() {
        return shortTitle;
    }

    public String timeComplexity() {
        return timeComplexity;
    }

    public String memoryComplexity() {
        return memoryComplexity;
    }

    public String description() {
        return description;
    }

    public GraphShape shape() {
        return shape;
    }

    public int maxVertices() {
        return maxVertices;
    }

    public int maxEdges() {
        return maxEdges;
    }

    /** Оценка числа операций для теоретической кривой. */
    public double operations(double vertices, double edges) {
        double v = Math.max(1, vertices);
        double e = Math.max(0, edges);
        return switch (this) {
            case BFS, DFS -> v + e;
            case MAX_FLOW -> v * e * e;
            case MST -> e * (Math.log(Math.max(2, e)) / Math.log(2));
            case DIJKSTRA -> v * v + e;
        };
    }

    public AlgorithmRun run(Graph graph) {
        return switch (this) {
            case BFS -> TraversalAlgorithms.run(graph, firstVertex(graph), true);
            case DFS -> TraversalAlgorithms.run(graph, firstVertex(graph), false);
            case MAX_FLOW -> MaxFlowAlgorithms.run(graph, "S", "T");
            case MST -> MstAlgorithms.run(graph);
            case DIJKSTRA -> ShortestPathAlgorithms.run(graph, firstVertex(graph), lastVertex(graph));
        };
    }

    private static String firstVertex(Graph graph) {
        if (graph.vertexCount() == 0) {
            throw new IllegalArgumentException("В графе нет вершин");
        }
        return graph.getVertices().get(0).getId();
    }

    private static String lastVertex(Graph graph) {
        if (graph.vertexCount() == 0) {
            throw new IllegalArgumentException("В графе нет вершин");
        }
        return graph.getVertices().get(graph.vertexCount() - 1).getId();
    }

    @Override
    public String toString() {
        return title;
    }
}
