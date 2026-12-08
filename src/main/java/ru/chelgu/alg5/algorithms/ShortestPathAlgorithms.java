package ru.chelgu.alg5.algorithms;

import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Кратчайшие пути от одной вершины алгоритмом Дейкстры.
 * Каждая релаксация, каждое обновление расстояния и восстановление пути —
 * отдельные шаги с текстовым объяснением.
 */
public final class ShortestPathAlgorithms {
    private static final double EPS = 1.0e-9;

    private static final List<String> CODE = List.of(
            "Dijkstra(G, s):",
            "  dist[s] ← 0, dist[v] ← ∞ для v ≠ s",
            "  prev[v] ← null, S ← ∅",
            "  пока есть необработанная вершина с dist < ∞:",
            "    u ← вершина с минимальным dist",
            "    S ← S ∪ {u}",
            "    для каждого ребра (u, v, w):",
            "      если v ∉ S и dist[u] + w < dist[v]:",
            "        dist[v] ← dist[u] + w",
            "        prev[v] ← u",
            "  восстановить путь по prev от t к s"
    );

    private ShortestPathAlgorithms() {
    }

    public static AlgorithmRun run(Graph graph, String source, String target) {
        if (graph.getVertex(source) == null || graph.getVertex(target) == null) {
            throw new IllegalArgumentException("Выберите существующие начальную и конечную вершины");
        }
        if (source.equals(target)) {
            throw new IllegalArgumentException("Начальная и конечная вершины должны различаться");
        }
        for (Edge edge : graph.getEdges()) {
            if (edge.getWeight() < 0) {
                throw new IllegalArgumentException("Алгоритм Дейкстры неприменим: ребро "
                        + StepSupport.edgeName(edge) + " имеет отрицательный вес");
            }
        }

        List<Step> steps = new ArrayList<>();
        Map<String, EdgeVisual> baseEdges = StepSupport.edges(graph);
        Map<String, Double> dist = new LinkedHashMap<>();
        Map<String, String> previous = new LinkedHashMap<>();
        Map<String, Edge> previousEdge = new LinkedHashMap<>();
        Set<String> settled = new LinkedHashSet<>();
        Set<String> pathNodes = new LinkedHashSet<>();
        Set<String> pathEdges = new LinkedHashSet<>();
        for (String id : graph.vertexIds()) {
            dist.put(id, Double.POSITIVE_INFINITY);
        }
        dist.put(source, 0d);

        steps.add(StepSupport.base("Инициализация Дейкстры",
                        "Расстояние до начальной вершины " + source + " равно 0, до всех остальных — ∞. "
                                + "Множество окончательно обработанных вершин пусто.",
                        2)
                .nodes(nodeStates(graph, source, target, null, settled, pathNodes, dist))
                .edges(baseEdges).edgeLabels(weights(graph))
                .badges(distanceBadges(graph, dist, source, target))
                .variable("Начало", source)
                .variable("Финиш", target)
                .variable("Обработано", "0 / " + graph.vertexCount())
                .variable("dist[" + target + "]", "∞")
                .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                .log("dist[" + source + "]=0, остальные ∞")
                .build());

        String current = null;
        while (true) {
            current = pickMinimum(graph, dist, settled);
            if (current == null) {
                break;
            }
            StepSupport.apply(StepSupport.nodes(graph), current, NodeVisual.CURRENT);
            steps.add(StepSupport.base("Выбрана вершина " + current,
                            "Среди необработанных вершин минимальное расстояние имеет " + current + ": dist["
                                    + current + "]=" + StepSupport.num(dist.get(current))
                                    + ". Делаем её текущей.",
                            5)
                    .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                    .edges(edgeStates(graph, previousEdge, null, null, pathEdges))
                    .edgeLabels(weights(graph))
                    .badges(distanceBadges(graph, dist, source, target))
                    .badge(current, "минимум · " + StepSupport.num(dist.get(current)))
                    .variable("Текущая", current)
                    .variable("dist[" + current + "]", StepSupport.num(dist.get(current)))
                    .variable("Обработано", settled.size() + " / " + graph.vertexCount())
                    .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, current))
                    .log("Выбрана " + current + ", dist=" + StepSupport.num(dist.get(current)))
                    .build());

            List<Graph.Incident> neighbours = StepSupport.neighbours(graph, current);
            for (Graph.Incident incident : neighbours) {
                Edge edge = incident.edge();
                String neighbour = incident.neighbor();
                Set<String> active = new LinkedHashSet<>();
                active.add(edge.key());
                if (settled.contains(neighbour)) {
                    steps.add(StepSupport.base("Ребро " + StepSupport.edgeName(edge) + ": вершина уже обработана",
                                    "Вершина " + neighbour + " уже входит в S, её расстояние окончательное. "
                                            + "Релаксация не выполняется.",
                                    8)
                            .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                            .edges(edgeStates(graph, previousEdge, active, null, pathEdges))
                            .edgeLabels(weights(graph))
                            .badges(distanceBadges(graph, dist, source, target))
                            .badge(neighbour, "в S")
                            .variable("Текущая", current)
                            .variable("Ребро", StepSupport.edgeName(edge))
                            .variable("Причина", "v ∈ S")
                            .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, current))
                            .log("Пропуск " + StepSupport.edgeName(edge) + ": " + neighbour + " уже в S")
                            .build());
                    continue;
                }

                double candidate = dist.get(current) + edge.getWeight();
                steps.add(StepSupport.base("Проверка ребра " + StepSupport.edgeName(edge),
                                "w(" + StepSupport.edgeName(edge) + ")=" + StepSupport.num(edge.getWeight())
                                        + ". Новое расстояние: dist[" + current + "] + w = "
                                        + StepSupport.num(dist.get(current)) + " + " + StepSupport.num(edge.getWeight())
                                        + " = " + StepSupport.num(candidate) + ". Сравниваем с dist[" + neighbour
                                        + "]=" + (dist.get(neighbour).isInfinite() ? "∞" : StepSupport.num(dist.get(neighbour))) + ".",
                                8)
                        .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                        .edges(edgeStates(graph, previousEdge, active, null, pathEdges))
                        .edgeLabels(weights(graph))
                        .badges(distanceBadges(graph, dist, source, target))
                        .badge(neighbour, "кандидат " + StepSupport.num(candidate))
                        .variable("Текущая", current)
                        .variable("Сосед", neighbour)
                        .variable("Кандидат", StepSupport.num(candidate))
                        .variable("Сейчас", dist.get(neighbour).isInfinite() ? "∞" : StepSupport.num(dist.get(neighbour)))
                        .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, current))
                        .log("Проверка " + StepSupport.edgeName(edge) + ": " + StepSupport.num(candidate))
                        .build());

                if (candidate + EPS < dist.get(neighbour)) {
                    double old = dist.get(neighbour);
                    dist.put(neighbour, candidate);
                    previous.put(neighbour, current);
                    previousEdge.put(neighbour, edge);
                    Set<String> improved = new LinkedHashSet<>();
                    improved.add(edge.key());
                    steps.add(StepSupport.base("Расстояние до " + neighbour + " уменьшено",
                                    "Кандидат " + StepSupport.num(candidate) + " меньше прежнего значения "
                                            + (Double.isInfinite(old) ? "∞" : StepSupport.num(old))
                                            + ". Обновляем dist[" + neighbour + "]=" + StepSupport.num(candidate)
                                            + ", prev[" + neighbour + "]=" + current + ".",
                                    9)
                            .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                            .edges(edgeStates(graph, previousEdge, active, improved, pathEdges))
                            .edgeLabels(weights(graph))
                            .badges(distanceBadges(graph, dist, source, target))
                            .badge(neighbour, "dist=" + StepSupport.num(candidate))
                            .variable("Обновлена", neighbour)
                            .variable("Было", Double.isInfinite(old) ? "∞" : StepSupport.num(old))
                            .variable("Стало", StepSupport.num(candidate))
                            .variable("Предок", current)
                            .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, current))
                            .log("dist[" + neighbour + "] = " + StepSupport.num(candidate) + ", prev=" + current)
                            .build());
                } else {
                    steps.add(StepSupport.base("Обновление не требуется",
                                    "Кандидат " + StepSupport.num(candidate) + " не меньше текущего dist["
                                            + neighbour + "]=" + (dist.get(neighbour).isInfinite() ? "∞"
                                            : StepSupport.num(dist.get(neighbour))) + ". Оставляем прежнее значение.",
                                    8)
                            .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                            .edges(edgeStates(graph, previousEdge, active, null, pathEdges))
                            .edgeLabels(weights(graph))
                            .badges(distanceBadges(graph, dist, source, target))
                            .badge(neighbour, "без изменений")
                            .variable("Текущая", current)
                            .variable("Сосед", neighbour)
                            .variable("Кандидат", StepSupport.num(candidate))
                            .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, current))
                            .log("Без изменений: " + neighbour)
                            .build());
                }
            }

            settled.add(current);
            steps.add(StepSupport.base("Вершина " + current + " закреплена",
                            "Все рёбра из " + current + " просмотрены. Расстояние dist[" + current + "]="
                                    + StepSupport.num(dist.get(current)) + " окончательное; вершина добавляется в S.",
                            6)
                    .nodes(nodeStates(graph, source, target, current, settled, pathNodes, dist))
                    .edges(edgeStates(graph, previousEdge, null, null, pathEdges))
                    .edgeLabels(weights(graph))
                    .badges(distanceBadges(graph, dist, source, target))
                    .badge(current, "готово")
                    .variable("Обработано", settled.size() + " / " + graph.vertexCount())
                    .variable("dist[" + current + "]", StepSupport.num(dist.get(current)))
                    .variable("dist[" + target + "]", dist.get(target).isInfinite() ? "∞" : StepSupport.num(dist.get(target)))
                    .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                    .log("S = S ∪ {" + current + "}")
                    .build());

            if (current.equals(target)) {
                break;
            }
        }

        if (dist.get(target).isInfinite()) {
            String summary = "Путь из " + source + " в " + target + " не существует: конечная вершина недостижима.";
            steps.add(StepSupport.base("Путь не найден", summary, 10)
                    .nodes(nodeStates(graph, source, target, null, settled, pathNodes, dist))
                    .edges(baseEdges).edgeLabels(weights(graph))
                    .badges(distanceBadges(graph, dist, source, target))
                    .banner("Путь не существует")
                    .variables(List.of(
                            new Step.Variable("Начало", source),
                            new Step.Variable("Финиш", target),
                            new Step.Variable("dist[" + target + "]", "∞")
                    ))
                    .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                    .log("target unreachable")
                    .build());
            return new AlgorithmRun("Дейкстра", CODE, steps, summary, Set.of(),
                    Double.POSITIVE_INFINITY, Map.of());
        }

        List<String> path = new ArrayList<>();
        List<Edge> pathEdgeList = new ArrayList<>();
        String cursor = target;
        path.add(cursor);
        int guard = 0;
        while (!cursor.equals(source) && guard++ < graph.vertexCount() + 2) {
            Edge edge = previousEdge.get(cursor);
            if (edge == null) {
                break;
            }
            pathEdgeList.add(edge);
            cursor = previous.get(cursor);
            if (cursor == null) {
                break;
            }
            path.add(cursor);
        }
        java.util.Collections.reverse(path);
        java.util.Collections.reverse(pathEdgeList);
        pathNodes.addAll(path);
        for (Edge edge : pathEdgeList) {
            pathEdges.add(edge.key());
        }

        StepSupport.apply(StepSupport.nodes(graph), target, NodeVisual.SINK);
        steps.add(StepSupport.base("Восстановление пути",
                        "Конечное расстояние dist[" + target + "]=" + StepSupport.num(dist.get(target))
                                + ". Начинаем с конечной вершины " + target + " и идём по массиву prev к началу.",
                        11)
                .nodes(nodeStates(graph, source, target, null, settled, Set.of(target), dist))
                .edges(edgeStates(graph, previousEdge, null, null, Set.of()))
                .edgeLabels(weights(graph))
                .badges(distanceBadges(graph, dist, source, target))
                .variable("Текущая", target)
                .variable("Стоимость", StepSupport.num(dist.get(target)))
                .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                .log("Восстановление из " + target)
                .build());

        Set<String> rebuiltNodes = new LinkedHashSet<>();
        Set<String> rebuiltEdges = new LinkedHashSet<>();
        rebuiltNodes.add(target);
        for (int i = pathEdgeList.size() - 1; i >= 0; i--) {
            Edge edge = pathEdgeList.get(i);
            String from = path.get(i);
            String to = path.get(i + 1);
            rebuiltEdges.add(edge.key());
            rebuiltNodes.add(from);
            steps.add(StepSupport.base("Путь: добавляем " + StepSupport.edgeName(edge),
                            "prev[" + to + "]=" + from + ". Добавляем ребро "
                                    + StepSupport.edgeName(edge) + " с весом " + StepSupport.num(edge.getWeight())
                                    + " и переходим к вершине " + from + ".",
                            11)
                    .nodes(nodeStates(graph, source, target, null, settled, rebuiltNodes, dist))
                    .edges(edgeStates(graph, previousEdge, null, null, rebuiltEdges))
                    .edgeLabels(weights(graph))
                    .badges(distanceBadges(graph, dist, source, target))
                    .variable("Добавлено ребро", StepSupport.edgeName(edge))
                    .variable("Суммарный вес", StepSupport.num(dist.get(target)))
                    .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                    .log("path edge " + StepSupport.edgeName(edge))
                    .build());
        }

        String pathText = String.join(" → ", path);
        String summary = "Кратчайший путь " + pathText + ". Стоимость: " + StepSupport.num(dist.get(target)) + ".";
        Set<String> resultEdges = new LinkedHashSet<>(pathEdges);
        Map<String, NodeVisual> finalNodes = StepSupport.nodes(graph);
        for (String node : pathNodes) {
            StepSupport.apply(finalNodes, node, NodeVisual.PATH);
        }
        StepSupport.apply(finalNodes, source, NodeVisual.SOURCE);
        StepSupport.apply(finalNodes, target, NodeVisual.SINK);
        Map<String, EdgeVisual> finalEdges = StepSupport.edges(graph);
        for (String key : pathEdges) {
            finalEdges.put(key, EdgeVisual.PATH);
        }
        steps.add(StepSupport.base("Кратчайший путь найден",
                        summary + " Путь выделен на графе.",
                        11)
                .nodes(finalNodes)
                .edges(finalEdges)
                .edgeLabels(weights(graph))
                .banner("Стоимость пути = " + StepSupport.num(dist.get(target)))
                .badges(finalDistanceBadges(graph, dist, source, target, pathNodes))
                .variable("Путь", pathText)
                .variable("Стоимость", StepSupport.num(dist.get(target)))
                .variable("Рёбер", Integer.toString(pathEdgeList.size()))
                .table(new String[]{"Вершина", "dist", "prev", "Статус"}, distanceRows(graph, dist, previous, settled, null))
                .log("Ответ: " + pathText + ", " + StepSupport.num(dist.get(target)))
                .build());
        return new AlgorithmRun("Дейкстра", CODE, steps, summary, resultEdges,
                dist.get(target), Map.of());
    }

    private static String pickMinimum(Graph graph, Map<String, Double> dist, Set<String> settled) {
        String best = null;
        double bestValue = Double.POSITIVE_INFINITY;
        for (String id : graph.vertexIds()) {
            if (settled.contains(id)) {
                continue;
            }
            double value = dist.getOrDefault(id, Double.POSITIVE_INFINITY);
            if (value < bestValue - EPS) {
                bestValue = value;
                best = id;
            }
        }
        return best;
    }

    private static Map<String, NodeVisual> nodeStates(Graph graph, String source, String target,
                                                      String current, Set<String> settled,
                                                      Set<String> pathNodes, Map<String, Double> dist) {
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        for (String id : settled) {
            if (!id.equals(source) && !id.equals(target)) {
                StepSupport.apply(nodes, id, NodeVisual.VISITED);
            }
        }
        for (Map.Entry<String, Double> entry : dist.entrySet()) {
            if (!settled.contains(entry.getKey()) && !Double.isInfinite(entry.getValue())
                    && !entry.getKey().equals(source) && !entry.getKey().equals(target)) {
                StepSupport.apply(nodes, entry.getKey(), NodeVisual.FRONTIER);
            }
        }
        for (String id : pathNodes) {
            StepSupport.apply(nodes, id, NodeVisual.PATH);
        }
        StepSupport.apply(nodes, source, NodeVisual.SOURCE);
        StepSupport.apply(nodes, target, NodeVisual.SINK);
        if (current != null) {
            StepSupport.apply(nodes, current, NodeVisual.CURRENT);
        }
        return nodes;
    }

    private static Map<String, EdgeVisual> edgeStates(Graph graph, Map<String, Edge> previousEdge,
                                                      Set<String> active, Set<String> improved,
                                                      Set<String> pathEdges) {
        Map<String, EdgeVisual> edges = StepSupport.edges(graph);
        for (Edge edge : previousEdge.values()) {
            edges.put(edge.key(), EdgeVisual.TREE);
        }
        if (active != null) {
            for (String key : active) {
                edges.put(key, EdgeVisual.ACTIVE);
            }
        }
        if (improved != null) {
            for (String key : improved) {
                edges.put(key, EdgeVisual.ACCEPTED);
            }
        }
        for (String key : pathEdges) {
            edges.put(key, EdgeVisual.PATH);
        }
        return edges;
    }

    private static Map<String, String> weights(Graph graph) {
        Map<String, String> labels = new LinkedHashMap<>();
        for (Edge edge : graph.getEdges()) {
            labels.put(edge.key(), "w=" + StepSupport.num(edge.getWeight()));
        }
        return labels;
    }

    private static Map<String, String> distanceBadges(Graph graph, Map<String, Double> dist,
                                                      String source, String target) {
        Map<String, String> badges = new LinkedHashMap<>();
        for (String id : graph.vertexIds()) {
            String value = dist.getOrDefault(id, Double.POSITIVE_INFINITY).isInfinite()
                    ? "∞" : StepSupport.num(dist.get(id));
            String prefix = id.equals(source) ? "старт " : id.equals(target) ? "финиш " : "";
            badges.put(id, prefix + "d=" + value);
        }
        return badges;
    }

    private static Map<String, String> finalDistanceBadges(Graph graph, Map<String, Double> dist,
                                                           String source, String target,
                                                           Set<String> pathNodes) {
        Map<String, String> badges = new LinkedHashMap<>();
        for (String id : graph.vertexIds()) {
            if (!pathNodes.contains(id)) {
                continue;
            }
            String value = dist.getOrDefault(id, Double.POSITIVE_INFINITY).isInfinite()
                    ? "∞" : StepSupport.num(dist.get(id));
            String prefix = id.equals(source) ? "старт " : id.equals(target) ? "финиш " : "";
            badges.put(id, prefix + "d=" + value);
        }
        return badges;
    }

    private static List<String[]> distanceRows(Graph graph, Map<String, Double> dist,
                                               Map<String, String> previous, Set<String> settled,
                                               String current) {
        List<String[]> rows = new ArrayList<>();
        for (String id : graph.vertexIds()) {
            double value = dist.getOrDefault(id, Double.POSITIVE_INFINITY);
            String status;
            if (id.equals(current)) {
                status = "текущая";
            } else if (settled.contains(id)) {
                status = "готово";
            } else if (Double.isInfinite(value)) {
                status = "∞";
            } else {
                status = "в очереди";
            }
            rows.add(new String[]{
                    id,
                    Double.isInfinite(value) ? "∞" : StepSupport.num(value),
                    previous.getOrDefault(id, "—"),
                    status
            });
        }
        return rows;
    }
}
