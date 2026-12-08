package ru.chelgu.alg5.algorithms;

import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Обход графа в ширину и глубину с отдельным визуальным шагом на каждое действие. */
public final class TraversalAlgorithms {
    private static final List<String> BFS_CODE = List.of(
            "BFS(s):",
            "  discovered ← {s}; очередь ← [s]",
            "  пока очередь не пуста:",
            "    v ← очередь.извлечь()",
            "    посетить v",
            "    для каждой дуги (v, u):",
            "      если u не обнаружена:",
            "        discovered ← discovered ∪ {u}",
            "        дерево ← дерево ∪ {(v, u)}",
            "        очередь.добавить(u)",
            "  вернуть порядок обхода"
    );

    private static final List<String> DFS_CODE = List.of(
            "DFS(v):",
            "  посетить v",
            "  для каждой дуги (v, u):",
            "    если u не посещена:",
            "      дерево ← дерево ∪ {(v, u)}",
            "      DFS(u)",
            "  вернуться из DFS(v)"
    );

    private TraversalAlgorithms() {
    }

    public static AlgorithmRun run(Graph graph, String start, boolean breadthFirst) {
        return breadthFirst ? bfs(graph, start) : dfs(graph, start);
    }

    private static AlgorithmRun bfs(Graph graph, String start) {
        if (graph.getVertex(start) == null) {
            throw new IllegalArgumentException("Не выбрана стартовая вершина");
        }
        List<Step> steps = new ArrayList<>();
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        Map<String, EdgeVisual> edges = StepSupport.edges(graph);
        Set<String> treeEdges = new LinkedHashSet<>();
        Set<String> discovered = new LinkedHashSet<>();
        Set<String> visited = new LinkedHashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        Map<String, Integer> distance = new LinkedHashMap<>();
        List<String> order = new ArrayList<>();
        StringBuilder trace = new StringBuilder();

        discovered.add(start);
        queue.addLast(start);
        distance.put(start, 0);
        StepSupport.apply(nodes, start, NodeVisual.FRONTIER);

        steps.add(StepSupport.base("Инициализация BFS",
                        "Стартовая вершина " + start + " обнаружена и помещена в очередь. Расстояние d(" + start + ")=0.",
                        2)
                .nodes(nodes).edges(edges).edgeLabels(labels(graph))
                .badge(start, "старт · d=0")
                .variable("Очередь", StepSupport.queue(queue))
                .variable("Посещено", "∅")
                .variable("Старт", start)
                .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                .log("Очередь: [" + start + "]")
                .build());
        trace.append("discovered={").append(start).append("}, queue=[").append(start).append("]\n");

        int code = 2;
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            visited.add(current);
            order.add(current);
            StepSupport.apply(nodes, current, NodeVisual.CURRENT);
            for (String id : discovered) {
                if (!id.equals(current) && !visited.contains(id)) {
                    StepSupport.apply(nodes, id, NodeVisual.FRONTIER);
                }
            }
            for (String id : visited) {
                if (!id.equals(current)) {
                    StepSupport.apply(nodes, id, NodeVisual.VISITED);
                }
            }
            steps.add(StepSupport.base("Извлечение из очереди: " + current,
                            "Вершина " + current + " извлечена из очереди и посещена. Очередь после извлечения: "
                                    + StepSupport.queue(queue) + ".",
                            4)
                    .nodes(nodes).edges(edges).edgeLabels(labels(graph))
                    .badge(current, "текущая · d=" + distance.getOrDefault(current, 0))
                    .variable("Текущая", current)
                    .variable("Очередь", StepSupport.queue(queue))
                    .variable("Порядок", StepSupport.joined(order))
                    .variable("Посещено", visited.size() + " / " + graph.vertexCount())
                    .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                    .log("Извлечена " + current + ", очередь " + StepSupport.queue(queue))
                    .build());

            List<Graph.Incident> neighbours = StepSupport.neighbours(graph, current);
            for (Graph.Incident incident : neighbours) {
                Edge edge = incident.edge();
                String neighbour = incident.neighbor();
                code = 6;
                Map<String, EdgeVisual> scanEdges = new LinkedHashMap<>(edges);
                for (String key : treeEdges) {
                    scanEdges.put(key, EdgeVisual.TREE);
                }
                scanEdges.put(edge.key(), EdgeVisual.CONSIDERED);
                Map<String, NodeVisual> scanNodes = new LinkedHashMap<>(nodes);
                if (!discovered.contains(neighbour)) {
                    StepSupport.apply(scanNodes, neighbour, NodeVisual.FRONTIER);
                }

                if (!discovered.contains(neighbour)) {
                    discovered.add(neighbour);
                    distance.put(neighbour, distance.getOrDefault(current, 0) + 1);
                    queue.addLast(neighbour);
                    treeEdges.add(edge.key());
                    scanEdges.put(edge.key(), EdgeVisual.ACCEPTED);
                    StepSupport.apply(scanNodes, neighbour, NodeVisual.FRONTIER);
                    steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + ": новая вершина",
                                    "Вес ребра " + StepSupport.num(edge.getWeight()) + ". Вершина " + neighbour
                                            + " ещё не обнаружена. Добавляем её в очередь, d(" + neighbour + ")="
                                            + distance.get(neighbour) + ".",
                                    8)
                            .nodes(scanNodes).edges(scanEdges).edgeLabels(labels(graph))
                            .badge(current, "текущая")
                            .badge(neighbour, "в очереди · d=" + distance.get(neighbour))
                            .variable("Текущая", current)
                            .variable("Рассматривается", StepSupport.edgeName(edge) + " · вес " + StepSupport.num(edge.getWeight()))
                            .variable("Очередь", StepSupport.queue(queue))
                            .variable("Обнаружено", discovered.size() + " / " + graph.vertexCount())
                            .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                            .log("Ребро " + StepSupport.edgeName(edge) + " → " + neighbour + " в очередь")
                            .build());
                    trace.append("discover ").append(neighbour).append(" from ").append(current)
                            .append(", d=").append(distance.get(neighbour)).append('\n');
                } else {
                    scanEdges.put(edge.key(), treeEdges.contains(edge.key())
                            ? EdgeVisual.TREE : EdgeVisual.REJECTED);
                    String reason = visited.contains(neighbour)
                            ? "вершина уже посещена"
                            : "вершина уже находится в очереди";
                    steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + ": пропуск",
                                    "Вес ребра " + StepSupport.num(edge.getWeight()) + ". Вершина " + neighbour
                                            + " " + reason + ", повторно в очередь не добавляется.",
                                    7)
                            .nodes(scanNodes).edges(scanEdges).edgeLabels(labels(graph))
                            .badge(current, "текущая")
                            .variable("Текущая", current)
                            .variable("Рассматривается", StepSupport.edgeName(edge))
                            .variable("Очередь", StepSupport.queue(queue))
                            .variable("Причина", reason)
                            .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                            .log("Пропуск " + StepSupport.edgeName(edge) + ": " + reason)
                            .build());
                    trace.append("skip ").append(StepSupport.edgeName(edge)).append(": ").append(reason).append('\n');
                }
            }

            Map<String, NodeVisual> finishNodes = new LinkedHashMap<>(nodes);
            StepSupport.apply(finishNodes, current, NodeVisual.VISITED);
            steps.add(StepSupport.base("Вершина " + current + " обработана",
                            "Все инцидентные рёбра вершины " + current + " просмотрены. Переходим к следующей вершине очереди.",
                            0)
                    .nodes(finishNodes).edges(edgeTree(edges, treeEdges)).edgeLabels(labels(graph))
                    .variable("Текущая", current)
                    .variable("Очередь", StepSupport.queue(queue))
                    .variable("Порядок", StepSupport.joined(order))
                    .variable("Посещено", visited.size() + " / " + graph.vertexCount())
                    .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                    .log("Завершена " + current)
                    .build());
        }

        Map<String, NodeVisual> finalNodes = new LinkedHashMap<>();
        for (String id : graph.vertexIds()) {
            finalNodes.put(id, visited.contains(id) ? NodeVisual.VISITED : NodeVisual.NORMAL);
        }
        Map<String, EdgeVisual> finalEdges = edgeTree(edges, treeEdges);
        double treeWeight = 0;
        for (String key : treeEdges) {
            Edge edge = graph.findEdgeByKey(key);
            if (edge != null) {
                treeWeight += edge.getWeight();
            }
        }
        String summary = "Порядок обхода: " + StepSupport.joined(order)
                + ". Посещено " + visited.size() + " из " + graph.vertexCount()
                + ". Рёбер дерева обхода: " + treeEdges.size()
                + ". Справочно: суммарный вес рёбер дерева " + StepSupport.num(treeWeight)
                + " (веса не влияют на порядок обхода).";
        steps.add(StepSupport.base("Обход завершён",
                        "Очередь пуста. " + summary,
                        0)
                .nodes(finalNodes).edges(finalEdges).edgeLabels(labels(graph))
                .banner("BFS завершён")
                .variable("Порядок", StepSupport.joined(order))
                .variable("Посещено", visited.size() + " / " + graph.vertexCount())
                .variable("Рёбра дерева", Integer.toString(treeEdges.size()))
                .table(new String[]{"№", "Вершина", "d"}, orderRows(order, distance))
                .log(trace.toString().trim())
                .footnote(visited.size() < graph.vertexCount()
                        ? "Из стартовой вершины достижима только часть графа."
                        : "Все вершины достижимы из стартовой.")
                .build());
        return new AlgorithmRun("BFS", BFS_CODE, steps, summary, treeEdges, treeWeight, Map.of());
    }

    private static AlgorithmRun dfs(Graph graph, String start) {
        if (graph.getVertex(start) == null) {
            throw new IllegalArgumentException("Не выбрана стартовая вершина");
        }
        List<Step> steps = new ArrayList<>();
        Map<String, NodeVisual> baseNodes = StepSupport.nodes(graph);
        Map<String, EdgeVisual> baseEdges = StepSupport.edges(graph);
        Set<String> treeEdges = new LinkedHashSet<>();
        Set<String> visited = new LinkedHashSet<>();
        List<String> order = new ArrayList<>();
        Deque<Frame> stack = new ArrayDeque<>();
        int[] maxDepth = {0};
        StringBuilder trace = new StringBuilder();

        StepSupport.apply(baseNodes, start, NodeVisual.FRONTIER);
        steps.add(StepSupport.base("Инициализация DFS",
                        "Начинаем обход в глубину из вершины " + start + ". Стек вызовов пуст.",
                        0)
                .nodes(baseNodes).edges(baseEdges).edgeLabels(labels(graph))
                .badge(start, "старт")
                .variable("Стек вызовов", "∅")
                .variable("Старт", start)
                .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                .log("DFS(" + start + ")")
                .build());

        enter(graph, start, stack, visited, order, treeEdges, steps, baseEdges, 0,
                "Вход в DFS(" + start + "): вершина " + start + " посещена. Рекурсивный вызов верхнего уровня.");
        maxDepth[0] = Math.max(maxDepth[0], stack.size());
        trace.append("DFS(").append(start).append(") enter\n");

        while (!stack.isEmpty()) {
            Frame frame = stack.peekLast();
            if (frame.index < frame.neighbours.size()) {
                Graph.Incident incident = frame.neighbours.get(frame.index++);
                Edge edge = incident.edge();
                String neighbour = incident.neighbor();
                Map<String, EdgeVisual> scanEdges = edgeTree(baseEdges, treeEdges);
                scanEdges.put(edge.key(), EdgeVisual.CONSIDERED);
                Map<String, NodeVisual> scanNodes = stackNodes(graph, stack, visited);
                if (!visited.contains(neighbour)) {
                    StepSupport.apply(scanNodes, neighbour, NodeVisual.FRONTIER);
                }

                if (!visited.contains(neighbour)) {
                    treeEdges.add(edge.key());
                    scanEdges.put(edge.key(), EdgeVisual.ACCEPTED);
                    steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + ": переход вглубь",
                                    "Вес ребра " + StepSupport.num(edge.getWeight()) + ". Вершина " + neighbour
                                            + " не посещена. Добавляем ребро в дерево и выполняем рекурсивный вызов DFS("
                                            + neighbour + ").",
                                    5)
                            .nodes(scanNodes).edges(scanEdges).edgeLabels(labels(graph))
                            .badge(frame.vertex, "вызывает")
                            .badge(neighbour, "следующая")
                            .variable("Текущая", frame.vertex)
                            .variable("Рассматривается", StepSupport.edgeName(edge) + " · вес " + StepSupport.num(edge.getWeight()))
                            .variable("Стек вызовов", stackText(stack, neighbour))
                            .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                            .log("DFS(" + frame.vertex + ") → DFS(" + neighbour + ")")
                            .build());
                    trace.append("DFS(").append(frame.vertex).append(") -> DFS(").append(neighbour).append(")\n");
                    enter(graph, neighbour, stack, visited, order, treeEdges, steps, baseEdges,
                            stack.size(), "Вход в DFS(" + neighbour
                                    + "): вершина посещена, начинаем просмотр её рёбер.");
                    maxDepth[0] = Math.max(maxDepth[0], stack.size());
                    trace.append("DFS(").append(neighbour).append(") enter\n");
                } else {
                    scanEdges.put(edge.key(), treeEdges.contains(edge.key())
                            ? EdgeVisual.TREE : EdgeVisual.REJECTED);
                    steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + ": возврат",
                                    "Вес ребра " + StepSupport.num(edge.getWeight()) + ". Вершина " + neighbour
                                            + " уже посещена. Рекурсивный вызов не выполняется, переходим к следующему ребру.",
                                    3)
                            .nodes(scanNodes).edges(scanEdges).edgeLabels(labels(graph))
                            .badge(frame.vertex, "текущая")
                            .variable("Текущая", frame.vertex)
                            .variable("Рассматривается", StepSupport.edgeName(edge))
                            .variable("Стек вызовов", stackText(stack, null))
                            .variable("Причина", "вершина уже посещена")
                            .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                            .log("Пропуск " + StepSupport.edgeName(edge))
                            .build());
                    trace.append("skip ").append(StepSupport.edgeName(edge)).append('\n');
                }
            } else {
                String vertex = frame.vertex;
                Map<String, NodeVisual> finishNodes = stackNodes(graph, stack, visited);
                StepSupport.apply(finishNodes, vertex, NodeVisual.VISITED);
                steps.add(StepSupport.base("Выход из DFS(" + vertex + ")",
                                "Все рёбра вершины " + vertex + " просмотрены. Возвращаемся к вызывающей вершине, "
                                        + "вершина " + vertex + " получает статус «посещена окончательно».",
                                6)
                        .nodes(finishNodes).edges(edgeTree(baseEdges, treeEdges)).edgeLabels(labels(graph))
                        .badge(vertex, "выход")
                        .variable("Текущая", vertex)
                        .variable("Стек вызовов", stackText(stack, null))
                        .variable("Порядок", StepSupport.joined(order))
                        .variable("Посещено", visited.size() + " / " + graph.vertexCount())
                        .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                        .log("DFS(" + vertex + ") exit")
                        .build());
                trace.append("DFS(").append(vertex).append(") exit\n");
                stack.removeLast();
                if (!stack.isEmpty()) {
                    Map<String, NodeVisual> parentNodes = stackNodes(graph, stack, visited);
                    StepSupport.apply(parentNodes, stack.peekLast().vertex, NodeVisual.CURRENT);
                    steps.add(StepSupport.base("Возврат в DFS(" + stack.peekLast().vertex + ")",
                                    "Управление вернулось в DFS(" + stack.peekLast().vertex
                                            + "). Продолжаем перебор его рёбер.",
                                    6)
                            .nodes(parentNodes).edges(edgeTree(baseEdges, treeEdges)).edgeLabels(labels(graph))
                            .badge(stack.peekLast().vertex, "текущая")
                            .variable("Текущая", stack.peekLast().vertex)
                            .variable("Стек вызовов", stackText(stack, null))
                            .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                            .log("Возврат в DFS(" + stack.peekLast().vertex + ")")
                            .build());
                }
            }
        }

        Map<String, NodeVisual> finalNodes = new LinkedHashMap<>();
        for (String id : graph.vertexIds()) {
            finalNodes.put(id, visited.contains(id) ? NodeVisual.VISITED : NodeVisual.NORMAL);
        }
        double treeWeight = 0;
        for (String key : treeEdges) {
            Edge edge = graph.findEdgeByKey(key);
            if (edge != null) {
                treeWeight += edge.getWeight();
            }
        }
        String summary = "Порядок обхода: " + StepSupport.joined(order)
                + ". Посещено " + visited.size() + " из " + graph.vertexCount()
                + ". Рёбер дерева обхода: " + treeEdges.size()
                + ". Справочно: суммарный вес рёбер дерева " + StepSupport.num(treeWeight)
                + " (веса не влияют на порядок обхода).";
        steps.add(StepSupport.base("Обход завершён",
                        "Стек вызовов пуст. " + summary,
                        6)
                .nodes(finalNodes).edges(edgeTree(baseEdges, treeEdges)).edgeLabels(labels(graph))
                .banner("DFS завершён")
                .variable("Порядок", StepSupport.joined(order))
                .variable("Посещено", visited.size() + " / " + graph.vertexCount())
                .variable("Глубина рекурсии", Integer.toString(maxDepth[0]))
                .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                .log(trace.toString().trim())
                .footnote(visited.size() < graph.vertexCount()
                        ? "Из стартовой вершины достижима только часть графа."
                        : "Все вершины достижимы из стартовой.")
                .build());
        return new AlgorithmRun("DFS", DFS_CODE, steps, summary, treeEdges, treeWeight, Map.of());
    }

    private static void enter(Graph graph, String vertex, Deque<Frame> stack, Set<String> visited,
                              List<String> order, Set<String> treeEdges, List<Step> steps,
                              Map<String, EdgeVisual> baseEdges, int depth, String description) {
        visited.add(vertex);
        order.add(vertex);
        stack.addLast(new Frame(vertex, StepSupport.neighbours(graph, vertex)));
        Map<String, NodeVisual> nodes = stackNodes(graph, stack, visited);
        StepSupport.apply(nodes, vertex, NodeVisual.CURRENT);
        steps.add(StepSupport.base("Вход в DFS(" + vertex + ")", description, 1)
                .nodes(nodes).edges(edgeTree(baseEdges, treeEdges)).edgeLabels(labels(graph))
                .badge(vertex, "глубина " + depth)
                .variable("Текущая", vertex)
                .variable("Стек вызовов", stackText(stack, null))
                .variable("Порядок", StepSupport.joined(order))
                .table(new String[]{"№", "Вершина"}, orderRowsDepth(order))
                .log("DFS(" + vertex + ") enter")
                .build());
    }

    private static Map<String, NodeVisual> stackNodes(Graph graph, Deque<Frame> stack, Set<String> visited) {
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        for (String id : visited) {
            StepSupport.apply(nodes, id, NodeVisual.VISITED);
        }
        for (Frame frame : stack) {
            StepSupport.apply(nodes, frame.vertex, NodeVisual.FRONTIER);
        }
        if (!stack.isEmpty()) {
            StepSupport.apply(nodes, stack.peekLast().vertex, NodeVisual.CURRENT);
        }
        return nodes;
    }

    private static String stackText(Deque<Frame> stack, String next) {
        List<String> names = new ArrayList<>();
        for (Frame frame : stack) {
            names.add("DFS(" + frame.vertex + ")");
        }
        if (next != null) {
            names.add("DFS(" + next + ")");
        }
        return names.isEmpty() ? "∅" : String.join(" → ", names);
    }

    private static Map<String, EdgeVisual> edgeTree(Map<String, EdgeVisual> base, Set<String> tree) {
        Map<String, EdgeVisual> result = new LinkedHashMap<>(base);
        for (String key : tree) {
            result.put(key, EdgeVisual.TREE);
        }
        return result;
    }

    private static Map<String, String> labels(Graph graph) {
        Map<String, String> labels = new LinkedHashMap<>();
        for (Edge edge : graph.getEdges()) {
            labels.put(edge.key(), "w=" + StepSupport.num(edge.getWeight()));
        }
        return labels;
    }

    private static List<String[]> orderRows(List<String> order, Map<String, Integer> distance) {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            String id = order.get(i);
            rows.add(new String[]{Integer.toString(i + 1), id, Integer.toString(distance.getOrDefault(id, 0))});
        }
        return rows;
    }

    private static List<String[]> orderRowsDepth(List<String> order) {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            rows.add(new String[]{Integer.toString(i + 1), order.get(i)});
        }
        return rows;
    }

    private static final class Frame {
        private final String vertex;
        private final List<Graph.Incident> neighbours;
        private int index;

        private Frame(String vertex, List<Graph.Incident> neighbours) {
            this.vertex = vertex;
            this.neighbours = neighbours;
        }
    }
}
