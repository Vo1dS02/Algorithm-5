package ru.chelgu.alg5.algorithms;

import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Построение минимального остовного дерева алгоритмом Краскала.
 * Отдельный шаг создаётся для проверки каждого ребра, объединения компонент
 * и отклонения ребра, образующего цикл.
 */
public final class MstAlgorithms {
    private static final List<String> CODE = List.of(
            "Kruskal(G):",
            "  T ← ∅",
            "  для каждой вершины v: MakeSet(v)",
            "  отсортировать рёбра по весу",
            "  для каждого ребра (u, v, w) в порядке веса:",
            "    если Find(u) ≠ Find(v):",
            "      T ← T ∪ {(u, v)}",
            "      Union(u, v)",
            "    иначе:",
            "      отклонить ребро — оно образует цикл",
            "    если |T| = |V| − 1: остановиться",
            "  вернуть T"
    );

    private MstAlgorithms() {
    }

    public static AlgorithmRun run(Graph graph) {
        if (graph.vertexCount() == 0) {
            throw new IllegalArgumentException("Граф пуст");
        }
        List<Edge> sorted = new ArrayList<>(graph.getEdges());
        sorted.sort(Comparator.comparingDouble(Edge::getWeight)
                .thenComparing(Edge::getFrom)
                .thenComparing(Edge::getTo));

        List<Step> steps = new ArrayList<>();
        Map<String, NodeVisual> baseNodes = StepSupport.nodes(graph);
        Map<String, EdgeVisual> baseEdges = StepSupport.edges(graph);
        Set<String> treeEdges = new LinkedHashSet<>();
        Set<String> rejectedEdges = new LinkedHashSet<>();
        Map<String, String> status = new LinkedHashMap<>();
        for (Edge edge : sorted) {
            status.put(edge.key(), "ожидает");
        }
        Dsu dsu = new Dsu(graph.vertexIds());
        double total = 0;

        steps.add(StepSupport.base("Инициализация Краскала",
                        "Рёбра отсортированы по весу. Каждая вершина образует отдельную компоненту. "
                                + "Текущее число компонент: " + dsu.components() + ".",
                        3)
                .nodes(baseNodes)
                .edges(baseEdges)
                .edgeLabels(weights(graph))
                .variables(componentVariables(dsu, treeEdges, total))
                .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, -1))
                .log("Сортировка: " + edgeList(sorted))
                .build());

        int lastExamined = -1;
        for (int i = 0; i < sorted.size(); i++) {
            lastExamined = i;
            Edge edge = sorted.get(i);
            String rootFrom = dsu.find(edge.getFrom());
            String rootTo = dsu.find(edge.getTo());
            Map<String, EdgeVisual> before = visualEdges(baseEdges, treeEdges, rejectedEdges);
            before.put(edge.key(), EdgeVisual.CONSIDERED);
            Map<String, NodeVisual> currentNodes = visualNodes(graph, treeEdges, edge);
            steps.add(StepSupport.base("Проверка ребра " + (i + 1) + ": " + StepSupport.edgeName(edge),
                            "Вес ребра w=" + StepSupport.num(edge.getWeight()) + ". Корень компоненты "
                                    + edge.getFrom() + ": " + rootFrom + ", корень компоненты " + edge.getTo()
                                    + ": " + rootTo + ".",
                            5)
                    .nodes(currentNodes).edges(before).edgeLabels(weights(graph))
                    .badges(componentBadges(dsu))
                    .badge(edge.getFrom(), "u")
                    .badge(edge.getTo(), "v")
                    .variables(componentVariables(dsu, treeEdges, total))
                    .variable("Проверяется", StepSupport.edgeName(edge) + " · w=" + StepSupport.num(edge.getWeight()))
                    .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, i))
                    .log("Проверка " + StepSupport.edgeName(edge) + ": Find(" + edge.getFrom() + ")="
                            + rootFrom + ", Find(" + edge.getTo() + ")=" + rootTo)
                    .build());

            if (!rootFrom.equals(rootTo)) {
                treeEdges.add(edge.key());
                status.put(edge.key(), "в дереве");
                total += edge.getWeight();
                dsu.union(edge.getFrom(), edge.getTo());
                Map<String, EdgeVisual> accepted = visualEdges(baseEdges, treeEdges, rejectedEdges);
                accepted.put(edge.key(), EdgeVisual.ACCEPTED);
                Map<String, NodeVisual> acceptedNodes = visualNodes(graph, treeEdges, edge);
                StepSupport.apply(acceptedNodes, edge.getFrom(), NodeVisual.IN_TREE);
                StepSupport.apply(acceptedNodes, edge.getTo(), NodeVisual.IN_TREE);
                steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + " включено в дерево",
                                "Вершины " + edge.getFrom() + " и " + edge.getTo()
                                        + " находятся в разных компонентах. Добавляем ребро в остов, объединяем компоненты. "
                                        + "Вес дерева: " + StepSupport.num(total) + ".",
                                7)
                        .nodes(acceptedNodes).edges(accepted).edgeLabels(weights(graph))
                        .badges(componentBadges(dsu))
                        .badge(edge.getFrom(), "объединено")
                        .badge(edge.getTo(), "объединено")
                        .variables(componentVariables(dsu, treeEdges, total))
                        .variable("Добавлено", StepSupport.edgeName(edge))
                        .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, i))
                        .log("Принято " + StepSupport.edgeName(edge) + ", w=" + StepSupport.num(edge.getWeight())
                                + ", итог=" + StepSupport.num(total))
                        .build());
                if (treeEdges.size() == graph.vertexCount() - 1) {
                    steps.add(StepSupport.base("Остовное дерево построено",
                                    "Добавлено " + treeEdges.size() + " рёбер для " + graph.vertexCount()
                                            + " вершин. Дальнейшие рёбра рассматривать не нужно.",
                                    11)
                            .nodes(inTree(graph, treeEdges)).edges(treeVisual(baseEdges, treeEdges, Set.of()))
                            .edgeLabels(weights(graph))
                            .banner("Вес МСД = " + StepSupport.num(total))
                            .variables(componentVariables(dsu, treeEdges, total))
                            .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, i))
                            .log("Остановка: |T| = |V| − 1")
                            .build());
                    break;
                }
            } else {
                rejectedEdges.add(edge.key());
                status.put(edge.key(), "отклонено: цикл");
                Map<String, EdgeVisual> rejected = visualEdges(baseEdges, treeEdges, rejectedEdges);
                rejected.put(edge.key(), EdgeVisual.REJECTED);
                steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + " отклонено",
                                "Вершины " + edge.getFrom() + " и " + edge.getTo()
                                        + " уже лежат в одной компоненте (" + rootFrom
                                        + "). Добавление ребра образовало бы цикл.",
                                9)
                        .nodes(visualNodes(graph, treeEdges, edge)).edges(rejected).edgeLabels(weights(graph))
                        .badges(componentBadges(dsu))
                        .badge(edge.getFrom(), "цикл")
                        .badge(edge.getTo(), "цикл")
                        .variables(componentVariables(dsu, treeEdges, total))
                        .variable("Отклонено", StepSupport.edgeName(edge))
                        .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, i))
                        .log("Отклонено " + StepSupport.edgeName(edge) + ": цикл в компоненте " + rootFrom)
                        .build());
            }
        }

        boolean connected = dsu.components() == 1;
        String summary = "Вес минимального остовного дерева: " + StepSupport.num(total)
                + ". Рёбер в дереве: " + treeEdges.size()
                + (connected ? ". Граф связный." : ". Граф несвязный, получен минимальный остовный лес из "
                + dsu.components() + " компонент.");
        steps.add(StepSupport.base("Результат",
                        summary + " Рёбра остовного дерева выделены зелёным цветом.",
                        12)
                .nodes(inTree(graph, treeEdges)).edges(treeVisual(baseEdges, treeEdges, Set.of()))
                .edgeLabels(weights(graph))
                .banner("Вес МСД = " + StepSupport.num(total))
                .variables(componentVariables(dsu, treeEdges, total))
                .table(new String[]{"№", "Ребро", "Вес", "Статус"}, mstRows(sorted, status, lastExamined))
                .log("Ответ: " + StepSupport.num(total))
                .build());
        return new AlgorithmRun("Краскал", CODE, steps, summary,
                treeEdges, total, Map.of());
    }

    private static Map<String, EdgeVisual> visualEdges(Map<String, EdgeVisual> base,
                                                       Set<String> tree, Set<String> rejected) {
        Map<String, EdgeVisual> edges = new LinkedHashMap<>(base);
        for (String key : tree) {
            edges.put(key, EdgeVisual.TREE);
        }
        for (String key : rejected) {
            edges.put(key, EdgeVisual.REJECTED);
        }
        return edges;
    }

    private static Map<String, EdgeVisual> treeVisual(Map<String, EdgeVisual> base, Set<String> tree,
                                                      Set<String> rejected) {
        return visualEdges(base, tree, rejected);
    }

    private static Map<String, NodeVisual> visualNodes(Graph graph, Set<String> tree, Edge current) {
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        for (Edge edge : graph.getEdges()) {
            if (tree.contains(edge.key())) {
                StepSupport.apply(nodes, edge.getFrom(), NodeVisual.IN_TREE);
                StepSupport.apply(nodes, edge.getTo(), NodeVisual.IN_TREE);
            }
        }
        if (current != null) {
            StepSupport.apply(nodes, current.getFrom(), NodeVisual.CURRENT);
            StepSupport.apply(nodes, current.getTo(), NodeVisual.CURRENT);
        }
        return nodes;
    }

    private static Map<String, NodeVisual> inTree(Graph graph, Set<String> tree) {
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        for (Edge edge : graph.getEdges()) {
            if (tree.contains(edge.key())) {
                StepSupport.apply(nodes, edge.getFrom(), NodeVisual.IN_TREE);
                StepSupport.apply(nodes, edge.getTo(), NodeVisual.IN_TREE);
            }
        }
        return nodes;
    }

    private static Map<String, String> componentBadges(Dsu dsu) {
        Map<String, String> badges = new LinkedHashMap<>();
        Map<String, Integer> names = new LinkedHashMap<>();
        for (String id : dsu.ids) {
            String root = dsu.find(id);
            int number = names.computeIfAbsent(root, key -> names.size() + 1);
            badges.put(id, "K" + number);
        }
        return badges;
    }

    private static List<Step.Variable> componentVariables(Dsu dsu, Set<String> tree, double total) {
        return List.of(
                new Step.Variable("Компонент", Integer.toString(dsu.components())),
                new Step.Variable("Рёбер в T", Integer.toString(tree.size())),
                new Step.Variable("Вес T", StepSupport.num(total))
        );
    }

    private static Map<String, String> weights(Graph graph) {
        Map<String, String> labels = new LinkedHashMap<>();
        for (Edge edge : graph.getEdges()) {
            labels.put(edge.key(), "w=" + StepSupport.num(edge.getWeight()));
        }
        return labels;
    }

    private static List<String[]> mstRows(List<Edge> sorted, Map<String, String> status, int current) {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            Edge edge = sorted.get(i);
            String mark = status.getOrDefault(edge.key(), "ожидает");
            if (i == current) {
                mark = "→ " + mark;
            }
            rows.add(new String[]{
                    Integer.toString(i + 1),
                    StepSupport.edgeName(edge),
                    StepSupport.num(edge.getWeight()),
                    mark
            });
        }
        return rows;
    }

    private static String edgeList(List<Edge> edges) {
        StringBuilder builder = new StringBuilder();
        for (Edge edge : edges) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(StepSupport.edgeName(edge)).append(" (").append(StepSupport.num(edge.getWeight())).append(')');
        }
        return builder.toString();
    }

    private static final class Dsu {
        private final Map<String, String> parent = new LinkedHashMap<>();
        private final Map<String, Integer> rank = new LinkedHashMap<>();
        private final List<String> ids = new ArrayList<>();
        private int components;

        private Dsu(Set<String> ids) {
            for (String id : ids) {
                parent.put(id, id);
                rank.put(id, 0);
                this.ids.add(id);
            }
            components = ids.size();
        }

        private String find(String value) {
            String p = parent.get(value);
            if (p == null) {
                return value;
            }
            if (!p.equals(value)) {
                p = find(p);
                parent.put(value, p);
            }
            return p;
        }

        private void union(String a, String b) {
            String rootA = find(a);
            String rootB = find(b);
            if (rootA.equals(rootB)) {
                return;
            }
            int rankA = rank.getOrDefault(rootA, 0);
            int rankB = rank.getOrDefault(rootB, 0);
            if (rankA < rankB) {
                parent.put(rootA, rootB);
            } else if (rankA > rankB) {
                parent.put(rootB, rootA);
            } else {
                parent.put(rootB, rootA);
                rank.put(rootA, rankA + 1);
            }
            components--;
        }

        private int components() {
            return components;
        }
    }
}
