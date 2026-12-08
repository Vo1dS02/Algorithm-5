package ru.chelgu.alg5.analysis;

import ru.chelgu.alg5.model.Graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Генераторы синтетических графов для экспериментов со сложностью. */
public final class SyntheticGraphs {
    private SyntheticGraphs() {
    }

    public static Graph create(ComplexityKind kind, int vertices, int targetEdges, long seed) {
        Random random = new Random(seed);
        return switch (kind.shape()) {
            case UNDIRECTED -> undirected(kind, vertices, targetEdges, random);
            case DIRECTED -> directed(kind, vertices, targetEdges, random);
            case FLOW -> flow(kind, vertices, targetEdges, random);
        };
    }

    private static Graph undirected(ComplexityKind kind, int vertices, int targetEdges, Random random) {
        int n = Math.max(2, vertices);
        Graph graph = new Graph("Синтетический граф · " + kind.shortTitle(), false);
        for (int i = 0; i < n; i++) {
            graph.addVertex("V" + i, 0, 0);
        }
        // Случайное дерево гарантирует связность.
        for (int i = 1; i < n; i++) {
            int parent = random.nextInt(i);
            graph.addEdge("V" + parent, "V" + i, weight(random), 1);
        }
        int edges = Math.min(targetEdges, n * (n - 1) / 2);
        int attempts = 0;
        while (graph.edgeCount() < edges && attempts < edges * 40 + 100) {
            attempts++;
            int a = random.nextInt(n);
            int b = random.nextInt(n);
            if (a == b) {
                continue;
            }
            graph.addEdge("V" + a, "V" + b, weight(random), 1);
        }
        graph.validate();
        return graph;
    }

    private static Graph directed(ComplexityKind kind, int vertices, int targetEdges, Random random) {
        int n = Math.max(3, vertices);
        Graph graph = new Graph("Синтетический граф · " + kind.shortTitle(), true);
        for (int i = 0; i < n; i++) {
            graph.addVertex("V" + i, 0, 0);
        }
        // Путь V0 -> V1 -> ... -> Vn-1 гарантирует достижимость последней вершины.
        for (int i = 1; i < n; i++) {
            graph.addEdge("V" + (i - 1), "V" + i, weight(random), 1);
        }
        int edges = Math.min(targetEdges, n * (n - 1) / 2);
        int attempts = 0;
        while (graph.edgeCount() < edges && attempts < edges * 40 + 100) {
            attempts++;
            int a = random.nextInt(n - 1);
            int b = a + 1 + random.nextInt(n - a - 1);
            graph.addEdge("V" + a, "V" + b, weight(random), 1);
        }
        graph.validate();
        return graph;
    }

    private static Graph flow(ComplexityKind kind, int vertices, int targetEdges, Random random) {
        int n = Math.max(4, vertices);
        Graph graph = new Graph("Синтетическая сеть · " + kind.shortTitle(), true);
        List<String> ordered = new ArrayList<>();
        ordered.add("S");
        graph.addVertex("S", 0, 0);
        for (int i = 1; i <= n - 2; i++) {
            String id = "V" + i;
            ordered.add(id);
            graph.addVertex(id, 0, 0);
        }
        ordered.add("T");
        graph.addVertex("T", 0, 0);

        // Путь через все внутренние вершины: у S нет входящих, у T нет исходящих.
        for (int i = 0; i < ordered.size() - 1; i++) {
            graph.addEdge(ordered.get(i), ordered.get(i + 1), 0, capacity(random));
        }
        int maxEdges = ordered.size() * (ordered.size() - 1) / 2;
        int edges = Math.min(targetEdges, maxEdges);
        int attempts = 0;
        while (graph.edgeCount() < edges && attempts < edges * 40 + 100) {
            attempts++;
            int a = random.nextInt(ordered.size() - 1);
            int b = a + 1 + random.nextInt(ordered.size() - a - 1);
            graph.addEdge(ordered.get(a), ordered.get(b), 0, capacity(random));
        }
        graph.validate();
        return graph;
    }

    private static double weight(Random random) {
        return 1 + random.nextInt(20);
    }

    private static double capacity(Random random) {
        return 1 + random.nextInt(20);
    }
}
