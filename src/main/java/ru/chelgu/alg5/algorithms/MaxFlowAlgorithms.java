package ru.chelgu.alg5.algorithms;

import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Максимальный поток методом Эдмондса—Карпа. Каждый просмотр остаточной дуги,
 * каждый шаг BFS и каждое изменение потока оформлены отдельным визуальным шагом.
 */
public final class MaxFlowAlgorithms {
    private static final double EPS = 1.0e-9;

    private static final List<String> CODE = List.of(
            "Edmonds-Karp(G, s, t):",
            "  f ← 0 для всех дуг",
            "  повторять:",
            "    построить остаточную сеть Gf",
            "    BFS(s) в Gf",
            "    если t недостижим: завершить",
            "    P ← кратчайший путь s→t в Gf",
            "    δ ← min остаточная пропускная способность P",
            "    для каждой дуги (u, v) ∈ P:",
            "      если дуга обратная: f(u,v) ← f(u,v) − δ",
            "      иначе:              f(u,v) ← f(u,v) + δ",
            "    value ← value + δ",
            "  вернуть value"
    );

    private MaxFlowAlgorithms() {
    }

    public static AlgorithmRun run(Graph sourceGraph, String source, String sink) {
        if (sourceGraph.getVertex(source) == null || sourceGraph.getVertex(sink) == null) {
            throw new IllegalArgumentException("Выберите существующие исток и сток");
        }
        if (source.equals(sink)) {
            throw new IllegalArgumentException("Исток и сток должны быть разными вершинами");
        }
        for (Edge edge : sourceGraph.getEdges()) {
            if (edge.getCapacity() < 0) {
                throw new IllegalArgumentException("Ребро " + StepSupport.edgeName(edge)
                        + " имеет отрицательную пропускную способность");
            }
        }
        Graph graph = sourceGraph.copy();
        graph.clearFlows();
        List<Step> steps = new ArrayList<>();
        Set<String> resultEdges = new LinkedHashSet<>();
        int iteration = 0;
        double totalFlow = 0;

        steps.add(StepSupport.base("Инициализация",
                        "Поток во всех дугах равен нулю. Исток S=" + source + ", сток T=" + sink
                                + ". Строим остаточную сеть: для каждой дуги доступны прямое и обратное остаточные направления.",
                        1)
                .nodes(baseNodes(graph, source, sink, null, Set.of(), Set.of(), Map.of()))
                .edges(baseEdges(graph, Set.of(), Set.of(), null))
                .edgeLabels(flowLabels(graph))
                .residuals(residualArcs(graph, source))
                .badge(source, "исток")
                .badge(sink, "сток")
                .variable("Итерация", "0")
                .variable("Поток", "0")
                .variable("Дуги", Integer.toString(graph.edgeCount()))
                .table(flowHeaders(), flowRows(graph))
                .log("f(u,v)=0 для всех дуг")
                .build());

        while (true) {
            iteration++;
            Map<String, Arc> parent = new LinkedHashMap<>();
            Map<String, Integer> level = new LinkedHashMap<>();
            Set<String> discovered = new LinkedHashSet<>();
            Set<String> processed = new LinkedHashSet<>();
            Deque<String> queue = new ArrayDeque<>();
            discovered.add(source);
            level.put(source, 0);
            queue.addLast(source);

            Set<String> pathEdges = new LinkedHashSet<>();
            Set<String> pathNodes = new LinkedHashSet<>();
            steps.add(StepSupport.base("Итерация " + iteration + " · BFS в остаточной сети",
                            "Запускаем поиск в ширину из истока " + source
                                    + ". Очередь: [" + source + "]. Ищем кратчайший дополняющий путь до стока.",
                            5)
                    .nodes(baseNodes(graph, source, sink, null, Set.of(), Set.of(), Map.of(source, 0)))
                    .edges(baseEdges(graph, Set.of(), Set.of(), null))
                    .edgeLabels(flowLabels(graph))
                    .residuals(residualArcs(graph, source))
                    .badge(source, "исток · d=0")
                    .badge(sink, "сток")
                    .variable("Итерация", Integer.toString(iteration))
                    .variable("Очередь BFS", "[" + source + "]")
                    .variable("Поток", StepSupport.num(totalFlow))
                    .table(flowHeaders(), flowRows(graph))
                    .log("BFS: enqueue " + source)
                    .build());

            Arc foundArc = null;
            while (!queue.isEmpty()) {
                String current = queue.removeFirst();
                processed.add(current);
                if (!current.equals(source) && !current.equals(sink)) {
                    // состояние текущей вершины показывается ниже
                }
                steps.add(StepSupport.base("BFS: извлечена вершина " + current,
                                "Просматриваем остаточные дуги из " + current + ". Текущая очередь: "
                                        + StepSupport.queue(queue) + ".",
                                5)
                        .nodes(baseNodes(graph, source, sink, current, discovered, processed, level))
                        .edges(baseEdges(graph, Set.of(), Set.of(), null))
                        .edgeLabels(flowLabels(graph))
                        .residuals(residualArcs(graph, current))
                        .badge(source, "исток · d=0")
                        .badge(sink, "сток")
                        .badge(current, "текущая")
                        .variable("Текущая", current)
                        .variable("Очередь BFS", StepSupport.queue(queue))
                        .variable("d(" + current + ")", Integer.toString(level.getOrDefault(current, 0)))
                        .table(flowHeaders(), flowRows(graph))
                        .log("BFS: dequeue " + current)
                        .build());

                List<Arc> arcs = residualFrom(graph, current);
                for (Arc arc : arcs) {
                    double capacity = arc.residual;
                    boolean isNew = !discovered.contains(arc.to);
                    Set<String> activeOriginal = new LinkedHashSet<>();
                    if (!arc.reverse) {
                        activeOriginal.add(arc.edge.key());
                    }
                    if (isNew) {
                        discovered.add(arc.to);
                        parent.put(arc.to, arc);
                        level.put(arc.to, level.getOrDefault(current, 0) + 1);
                        queue.addLast(arc.to);
                    }
                    String outcome = isNew
                            ? "новая вершина, d(" + arc.to + ")=" + level.get(arc.to)
                            : "вершина уже обнаружена";
                    Step.Builder step = StepSupport.base("Проверка дуги " + arc.from + " → " + arc.to + ": " + outcome,
                                    "Остаточная пропускная способность c_f(" + arc.from + ", " + arc.to + ")="
                                            + StepSupport.num(capacity) + ". "
                                            + (arc.reverse ? "Это обратная дуга исходного ребра "
                                            + arc.edge.getTo() + " → " + arc.edge.getFrom() + ". "
                                            : "Это прямая дуга. ")
                                            + (isNew ? "Запоминаем предка " + arc.from
                                            + " и добавляем вершину в очередь."
                                            : "Вершина уже в очереди или обработана, повторно не добавляем."),
                                    5)
                            .nodes(baseNodes(graph, source, sink, current, discovered, processed, level))
                            .edges(baseEdges(graph, activeOriginal, Set.of(), null))
                            .edgeLabels(flowLabels(graph))
                            .residuals(residualArc(arc))
                            .badge(source, "исток")
                            .badge(sink, "сток")
                            .badge(isNew ? arc.to : current, isNew ? "d=" + level.get(arc.to) : "откуда")
                            .variable("Дуга", arc.from + " → " + arc.to)
                            .variable("Остаток", StepSupport.num(capacity))
                            .variable("Тип", arc.reverse ? "обратная" : "прямая")
                            .variable("Очередь BFS", StepSupport.queue(queue))
                            .table(flowHeaders(), flowRows(graph))
                            .log("Проверка " + arc.from + "→" + arc.to + ", c_f=" + StepSupport.num(capacity)
                                    + (isNew ? ", enqueue" : ", skip"));
                    if (isNew) {
                        step.variable("Добавлена", arc.to).variable("Предок", arc.from);
                    } else {
                        step.variable("Результат", "уже в BFS");
                    }
                    steps.add(step.build());

                    if (isNew && arc.to.equals(sink)) {
                        foundArc = arc;
                        steps.add(StepSupport.base("BFS: сток найден",
                                        "Сток " + sink + " достигнут. Кратчайший дополняющий путь найден, "
                                                + "поиск в ширину можно завершить.",
                                        5)
                                .nodes(baseNodes(graph, source, sink, current, discovered, processed, level))
                                .edges(baseEdges(graph, activeOriginal, Set.of(), null))
                                .edgeLabels(flowLabels(graph))
                                .residuals(residualArc(arc))
                                .badge(sink, "достигнут")
                                .variable("Сток", sink)
                                .variable("d(" + sink + ")", Integer.toString(level.get(sink)))
                                .table(flowHeaders(), flowRows(graph))
                                .log("BFS: sink " + sink + " found")
                                .build());
                        break;
                    }
                }
                if (foundArc != null) {
                    break;
                }
            }

            if (foundArc == null) {
                Set<String> reachable = new LinkedHashSet<>(discovered);
                List<Edge> cut = new ArrayList<>();
                Set<String> cutKeys = new LinkedHashSet<>();
                double cutCapacity = 0;
                for (Edge edge : graph.getEdges()) {
                    if (reachable.contains(edge.getFrom()) && !reachable.contains(edge.getTo())) {
                        cut.add(edge);
                        cutKeys.add(edge.key());
                        cutCapacity += edge.getCapacity();
                    }
                }
                StringBuilder cutText = new StringBuilder();
                for (Edge edge : cut) {
                    if (cutText.length() > 0) {
                        cutText.append(", ");
                    }
                    cutText.append(edge.getFrom()).append("→").append(edge.getTo());
                }
                if (cutText.length() == 0) {
                    cutText.append("нет дуг");
                }
                Map<String, EdgeVisual> cutEdges = baseEdges(graph, Set.of(), Set.of(), null);
                for (String key : cutKeys) {
                    cutEdges.put(key, EdgeVisual.CUT);
                }
                steps.add(StepSupport.base("Сток недостижим · минимальный разрез",
                                "В остаточной сети из истока " + source + " сток " + sink
                                        + " недостижим. Достижимые вершины: " + String.join(", ", reachable)
                                        + ". Разрез: {" + String.join(", ", cutText)
                                        + "}. Его пропускная способность " + StepSupport.num(cutCapacity)
                                        + " равна максимальному потоку. Алгоритм завершён.",
                                6)
                        .nodes(baseNodes(graph, source, sink, null, discovered, processed, Map.of()))
                        .edges(cutEdges)
                        .edgeLabels(flowLabels(graph))
                        .residuals(List.of())
                        .banner("Максимальный поток = " + StepSupport.num(totalFlow))
                        .badge(source, "исток")
                        .badge(sink, "сток")
                        .variable("Максимальный поток", StepSupport.num(totalFlow))
                        .variable("Пропускная способность разреза", StepSupport.num(cutCapacity))
                        .variable("Достижимо из S", Integer.toString(reachable.size()))
                        .table(flowHeaders(), flowRows(graph))
                        .log("Нет дополняющего пути. Разрез: " + cutText)
                        .footnote("Теорема Форда—Фалкерсона: величина максимального потока равна минимальной пропускной способности разреза.")
                        .build());
                break;
            }

            List<Arc> path = buildPath(parent, source, sink);
            double delta = Double.POSITIVE_INFINITY;
            for (Arc arc : path) {
                delta = Math.min(delta, arc.residual);
                pathEdges.add(arc.edge.key());
                pathNodes.add(arc.from);
                pathNodes.add(arc.to);
            }
            double bottleneck = delta;
            pathNodes.add(source);
            pathNodes.add(sink);
            String pathText = pathText(path);

            steps.add(StepSupport.base("Дополняющий путь найден",
                            "Путь в остаточной сети: " + pathText + ". Минимальная остаточная пропускная способность δ="
                                    + StepSupport.num(bottleneck) + ". Поток можно увеличить на эту величину.",
                            8)
                    .nodes(baseNodes(graph, source, sink, null, discovered, processed, Map.of(), pathNodes, Set.of()))
                    .edges(baseEdges(graph, Set.of(), pathEdges, null))
                    .edgeLabels(flowLabels(graph))
                    .residuals(residualArcs(path))
                    .badge(source, "исток")
                    .badge(sink, "сток")
                    .variable("Путь", pathText)
                    .variable("δ", StepSupport.num(bottleneck))
                    .variable("Итерация", Integer.toString(iteration))
                    .table(flowHeaders(), flowRows(graph))
                    .log("Дополняющий путь: " + pathText + ", δ=" + StepSupport.num(bottleneck))
                    .build());

            for (int i = 0; i < path.size(); i++) {
                Arc arc = path.get(i);
                Edge original = arc.edge;
                double oldFlow = original.getFlow();
                double newFlow;
                if (arc.reverse) {
                    newFlow = oldFlow - bottleneck;
                    if (newFlow < 0 && newFlow > -EPS) {
                        newFlow = 0;
                    }
                } else {
                    newFlow = oldFlow + bottleneck;
                    if (newFlow > original.getCapacity() && newFlow - original.getCapacity() < EPS) {
                        newFlow = original.getCapacity();
                    }
                }
                original.setFlow(newFlow);
                Set<String> changed = new LinkedHashSet<>();
                changed.add(original.key());
                totalFlow = flowValue(graph, source);
                steps.add(StepSupport.base("Увеличение потока · дуга " + arc.from + " → " + arc.to,
                                "Остаточная дуга " + arc.from + " → " + arc.to + (arc.reverse ? " обратная" : " прямая")
                                        + ". Изменяем поток исходного ребра " + StepSupport.arrow(original) + ": "
                                        + StepSupport.num(oldFlow) + " → " + StepSupport.num(newFlow)
                                        + ". Текущий поток из истока: " + StepSupport.num(totalFlow) + ".",
                                arc.reverse ? 10 : 11)
                        .nodes(baseNodes(graph, source, sink, null, discovered, processed, Map.of(), pathNodes, Set.of()))
                        .edges(baseEdges(graph, changed, pathEdges, arc.edge.key()))
                        .edgeLabels(flowLabels(graph))
                        .residuals(residualArcs(path))
                        .badge(source, "исток")
                        .badge(sink, "сток")
                        .variable("Изменяемая дуга", StepSupport.arrow(original))
                        .variable("Было", StepSupport.num(oldFlow))
                        .variable("Стало", StepSupport.num(newFlow))
                        .variable("δ", StepSupport.num(bottleneck))
                        .variable("Поток", StepSupport.num(totalFlow))
                        .table(flowHeaders(), flowRows(graph))
                        .log("f(" + original.getFrom() + "," + original.getTo() + "): "
                                + StepSupport.num(oldFlow) + " → " + StepSupport.num(newFlow))
                        .build());
            }

            steps.add(StepSupport.base("Итерация " + iteration + " завершена",
                            "Поток увеличен на δ=" + StepSupport.num(bottleneck) + ". Суммарный поток из истока: "
                                    + StepSupport.num(totalFlow) + ". Показываем остаточные дуги вдоль изменённого пути; "
                                    + "на следующем шаге BFS построит остаточную сеть заново.",
                            12)
                    .nodes(baseNodes(graph, source, sink, null, discovered, processed, Map.of(), pathNodes, Set.of()))
                    .edges(baseEdges(graph, Set.of(), Set.of(), null))
                    .edgeLabels(flowLabels(graph))
                    .residuals(residualArcs(path))
                    .badge(source, "исток")
                    .badge(sink, "сток")
                    .variable("Итерация", Integer.toString(iteration))
                    .variable("δ", StepSupport.num(bottleneck))
                    .variable("Поток", StepSupport.num(totalFlow))
                    .table(flowHeaders(), flowRows(graph))
                    .log("Итерация " + iteration + ": flow=" + StepSupport.num(totalFlow))
                    .build());
        }

        int saturatedEdges = 0;
        for (Edge edge : graph.getEdges()) {
            if (edge.getFlow() > EPS) {
                resultEdges.add(edge.key());
                if (Math.abs(edge.getCapacity() - edge.getFlow()) <= EPS) {
                    saturatedEdges++;
                }
            }
        }
        Map<String, Double> resultFlows = new LinkedHashMap<>();
        for (Edge edge : graph.getEdges()) {
            if (edge.getFlow() > EPS) {
                resultFlows.put(edge.key(), edge.getFlow());
            }
        }
        for (Edge edge : sourceGraph.getEdges()) {
            Edge computed = graph.findEdgeByKey(edge.key());
            edge.setFlow(computed == null ? 0 : computed.getFlow());
        }
        String summary = "Максимальный поток из " + source + " в " + sink + " равен "
                + StepSupport.num(totalFlow) + ". Итераций Эдмондса—Карпа: " + iteration
                + ". Насыщенных дуг: " + saturatedEdges + ".";
        steps.add(StepSupport.base("Результат",
                        summary + " Итоговые потоки показаны на дугах в формате f/c.",
                        0)
                .nodes(baseNodes(graph, source, sink, null, Set.of(), graph.vertexIds(), Map.of()))
                .edges(baseEdges(graph, Set.of(), Set.of(), null))
                .edgeLabels(flowLabels(graph))
                .residuals(List.of())
                .banner("Максимальный поток = " + StepSupport.num(totalFlow))
                .badge(source, "исток")
                .badge(sink, "сток")
                .variable("Максимальный поток", StepSupport.num(totalFlow))
                .variable("Итераций", Integer.toString(iteration))
                .variable("Дуги с потоком", Integer.toString(resultEdges.size()))
                .table(flowHeaders(), flowRows(graph))
                .log("Ответ: " + StepSupport.num(totalFlow))
                .build());

        return new AlgorithmRun("Эдмондс—Карп", CODE, steps, summary, resultEdges, totalFlow, resultFlows);
    }

    private static List<Arc> buildPath(Map<String, Arc> parent, String source, String sink) {
        List<Arc> reversed = new ArrayList<>();
        String current = sink;
        int guard = 0;
        while (!current.equals(source) && guard++ < 10_000) {
            Arc arc = parent.get(current);
            if (arc == null) {
                return List.of();
            }
            reversed.add(arc);
            current = arc.from;
        }
        List<Arc> result = new ArrayList<>();
        for (int i = reversed.size() - 1; i >= 0; i--) {
            result.add(reversed.get(i));
        }
        return result;
    }

    private static String pathText(List<Arc> path) {
        if (path.isEmpty()) {
            return "∅";
        }
        StringBuilder builder = new StringBuilder(path.get(0).from);
        for (Arc arc : path) {
            builder.append(" → ").append(arc.to);
        }
        return builder.toString();
    }

    private static double flowValue(Graph graph, String source) {
        double value = 0;
        for (Edge edge : graph.getEdges()) {
            if (edge.getFrom().equals(source)) {
                value += edge.getFlow();
            }
            if (edge.getTo().equals(source)) {
                value -= edge.getFlow();
            }
        }
        return Math.max(0, value);
    }

    private static List<Arc> residualFrom(Graph graph, String from) {
        List<Arc> arcs = new ArrayList<>();
        for (Edge edge : graph.getEdges()) {
            if (edge.getFrom().equals(from)) {
                double residual = edge.getCapacity() - edge.getFlow();
                if (residual > EPS) {
                    arcs.add(new Arc(edge, edge.getFrom(), edge.getTo(), residual, false));
                }
            }
            if (edge.getTo().equals(from)) {
                double residual = edge.getFlow();
                if (residual > EPS) {
                    arcs.add(new Arc(edge, edge.getTo(), edge.getFrom(), residual, true));
                }
            }
        }
        arcs.sort(Comparator.comparing(Arc::to).thenComparing(arc -> arc.reverse ? 1 : 0));
        return arcs;
    }

    private static List<Step.ResidualArc> residualArcs(Graph graph) {
        List<Step.ResidualArc> arcs = new ArrayList<>();
        for (Edge edge : graph.getEdges()) {
            double forward = edge.getCapacity() - edge.getFlow();
            if (forward > EPS) {
                arcs.add(new Step.ResidualArc(edge.getFrom(), edge.getTo(), forward, false));
            }
            if (edge.getFlow() > EPS) {
                arcs.add(new Step.ResidualArc(edge.getTo(), edge.getFrom(), edge.getFlow(), true));
            }
        }
        return arcs;
    }

    /** Остаточные дуги, выходящие из указанной вершины. */
    private static List<Step.ResidualArc> residualArcs(Graph graph, String from) {
        List<Step.ResidualArc> arcs = new ArrayList<>();
        for (Step.ResidualArc arc : residualArcs(graph)) {
            if (arc.from().equals(from)) {
                arcs.add(arc);
            }
        }
        return arcs;
    }

    /** Остаточные дуги только вдоль текущего дополняющего пути. */
    private static List<Step.ResidualArc> residualArcs(List<Arc> path) {
        List<Step.ResidualArc> arcs = new ArrayList<>();
        for (Arc arc : path) {
            arcs.add(new Step.ResidualArc(arc.from, arc.to, arc.residual, arc.reverse));
        }
        return arcs;
    }

    private static List<Step.ResidualArc> residualArc(Arc arc) {
        return List.of(new Step.ResidualArc(arc.from, arc.to, arc.residual, arc.reverse));
    }

    private static Map<String, NodeVisual> baseNodes(Graph graph, String source, String sink,
                                                     String current, Set<String> discovered,
                                                     Set<String> processed, Map<String, Integer> level) {
        return baseNodes(graph, source, sink, current, discovered, processed, level, Set.of(), Set.of());
    }

    private static Map<String, NodeVisual> baseNodes(Graph graph, String source, String sink,
                                                     String current, Set<String> discovered,
                                                     Set<String> processed, Map<String, Integer> level,
                                                     Set<String> pathNodes, Set<String> cutNodes) {
        Map<String, NodeVisual> nodes = StepSupport.nodes(graph);
        for (String id : discovered) {
            StepSupport.apply(nodes, id, NodeVisual.FRONTIER);
        }
        for (String id : processed) {
            StepSupport.apply(nodes, id, NodeVisual.VISITED);
        }
        for (String id : pathNodes) {
            StepSupport.apply(nodes, id, NodeVisual.PATH);
        }
        StepSupport.apply(nodes, source, NodeVisual.SOURCE);
        StepSupport.apply(nodes, sink, NodeVisual.SINK);
        if (current != null) {
            StepSupport.apply(nodes, current, NodeVisual.CURRENT);
        }
        if (level.containsKey(source)) {
            // уровни отображаются через подписи, состояние вершины важнее
        }
        return nodes;
    }

    private static Map<String, EdgeVisual> baseEdges(Graph graph, Set<String> active,
                                                     Set<String> path, String currentKey) {
        Map<String, EdgeVisual> edges = StepSupport.edges(graph);
        for (Edge edge : graph.getEdges()) {
            if (edge.getFlow() > EPS) {
                edges.put(edge.key(), EdgeVisual.FLOW);
            }
        }
        for (String key : active) {
            edges.put(key, EdgeVisual.ACTIVE);
        }
        for (String key : path) {
            edges.put(key, EdgeVisual.PATH);
        }
        if (currentKey != null) {
            edges.put(currentKey, EdgeVisual.ACCEPTED);
        }
        return edges;
    }

    private static Map<String, String> flowLabels(Graph graph) {
        Map<String, String> labels = new LinkedHashMap<>();
        for (Edge edge : graph.getEdges()) {
            labels.put(edge.key(), StepSupport.num(edge.getFlow()) + "/" + StepSupport.num(edge.getCapacity()));
        }
        return labels;
    }

    private static String[] flowHeaders() {
        return new String[]{"Дуга", "c", "f", "c−f"};
    }

    private static List<String[]> flowRows(Graph graph) {
        List<String[]> rows = new ArrayList<>();
        for (Edge edge : graph.getEdges()) {
            rows.add(new String[]{
                    edge.getFrom() + "→" + edge.getTo(),
                    StepSupport.num(edge.getCapacity()),
                    StepSupport.num(edge.getFlow()),
                    StepSupport.num(edge.getCapacity() - edge.getFlow())
            });
        }
        return rows;
    }

    private record Arc(Edge edge, String from, String to, double residual, boolean reverse) {
    }
}
