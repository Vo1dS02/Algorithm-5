package ru.chelgu.alg5;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.chelgu.alg5.algorithms.MaxFlowAlgorithms;
import ru.chelgu.alg5.algorithms.MstAlgorithms;
import ru.chelgu.alg5.algorithms.ShortestPathAlgorithms;
import ru.chelgu.alg5.algorithms.TraversalAlgorithms;
import ru.chelgu.alg5.io.DemoData;
import ru.chelgu.alg5.io.GraphIO;
import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.EdgeVisual;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.NodeVisual;
import ru.chelgu.alg5.model.Step;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphAlgorithmsTest {
    @Test
    void bfsAndDfsVisitAllVertices() {
        Graph graph = DemoData.traversal();
        AlgorithmRun bfs = TraversalAlgorithms.run(graph, "A", true);
        AlgorithmRun dfs = TraversalAlgorithms.run(graph, "A", false);

        assertEquals(7, bfs.getResultEdgeKeys().size());
        assertEquals(7, dfs.getResultEdgeKeys().size());
        assertTrue(bfs.getSummary().contains("Посещено 8 из 8"));
        assertTrue(dfs.getSummary().contains("Посещено 8 из 8"));
        assertTrue(bfs.getSummary().contains("A → B → C → D → E → F → G → H"));
        assertTrue(dfs.getSummary().contains("A → B → C → D → G → F → E → H"));
        assertTrue(bfs.getSummary().contains("веса не влияют на порядок обхода"));
        assertTrue(dfs.getSummary().contains("веса не влияют на порядок обхода"));
    }

    @Test
    void traversalNeverShowsTreeEdgesAsRejected() {
        for (AlgorithmRun run : new AlgorithmRun[]{
                TraversalAlgorithms.run(DemoData.traversal(), "A", true),
                TraversalAlgorithms.run(DemoData.traversal(), "A", false)}) {
            for (Step step : run.getSteps()) {
                String title = step.getTitle().toLowerCase();
                if (!title.contains("пропуск") && !title.contains("возврат")) {
                    continue;
                }
                for (String key : run.getResultEdgeKeys()) {
                    assertNotEquals(EdgeVisual.REJECTED, step.getEdgeVisuals().get(key));
                }
            }
        }
    }

    @Test
    void edmondsKarpFindsMaximumFlowAndMinimumCutValue() {
        AlgorithmRun run = MaxFlowAlgorithms.run(DemoData.transport(), "S", "T");
        assertEquals(19.0, run.getResultValue(), 1.0e-9);
        assertTrue(run.getSummary().contains("равен 19"));
        assertTrue(run.getSummary().contains("Насыщенных дуг: 4"));
    }

    @Test
    void kruskalBuildsMinimumSpanningTree() {
        AlgorithmRun run = MstAlgorithms.run(DemoData.spanningTree());
        assertEquals(16.0, run.getResultValue(), 1.0e-9);
        assertEquals(6, run.getResultEdgeKeys().size());

        Step last = run.getSteps().get(run.getSteps().size() - 1);
        String markedStatus = null;
        for (String[] row : last.getTableRows()) {
            if (row[3].startsWith("→")) {
                markedStatus = row[3];
            }
        }
        assertTrue(markedStatus != null && !markedStatus.contains("ожидает"),
                "final MST table must point at an edge that was actually examined");
    }

    @Test
    void dijkstraFindsShortestPath() {
        AlgorithmRun run = ShortestPathAlgorithms.run(DemoData.shortestPath(), "A", "G");
        assertEquals(14.0, run.getResultValue(), 1.0e-9);
        assertEquals(4, run.getResultEdgeKeys().size());
        assertTrue(run.getSummary().contains("A → B → D → E → G"));
    }

    @Test
    void undirectedDijkstraDescribesActualPredecessors() {
        Graph graph = new Graph("undirected", false);
        graph.addVertex("A", 0, 0);
        graph.addVertex("B", 10, 0);
        graph.addVertex("C", 20, 0);
        graph.addEdge("B", "A", 1, 1);
        graph.addEdge("C", "B", 1, 1);

        AlgorithmRun run = ShortestPathAlgorithms.run(graph, "A", "C");
        StringBuilder pathDescriptions = new StringBuilder();
        for (Step step : run.getSteps()) {
            if (step.getTitle().startsWith("Путь:")) {
                pathDescriptions.append(step.getDescription()).append('\n');
            }
        }
        assertTrue(pathDescriptions.toString().contains("prev[B]=A"));
        assertTrue(pathDescriptions.toString().contains("prev[C]=B"));
        assertFalse(pathDescriptions.toString().contains("prev[A]=B"));
        assertFalse(pathDescriptions.toString().contains("prev[B]=C"));
    }

    @Test
    void maxFlowMarksMinimumCutEdgesAsCut() {
        AlgorithmRun run = MaxFlowAlgorithms.run(DemoData.transport(), "S", "T");
        Step cutStep = run.getSteps().stream()
                .filter(step -> step.getTitle().contains("минимальный разрез"))
                .findFirst()
                .orElseThrow();
        assertEquals(EdgeVisual.CUT, cutStep.getEdgeVisuals().get(Edge.key("S", "A")));
        assertEquals(EdgeVisual.CUT, cutStep.getEdgeVisuals().get(Edge.key("B", "D")));
    }

    @Test
    void maxFlowKeepsProcessedBfsVerticesVisited() {
        AlgorithmRun run = MaxFlowAlgorithms.run(DemoData.transport(), "S", "T");
        Step dequeueB = run.getSteps().stream()
                .filter(step -> step.getTitle().equals("BFS: извлечена вершина B"))
                .findFirst()
                .orElseThrow();
        assertEquals(NodeVisual.VISITED, dequeueB.getNodeVisuals().get("A"));
    }

    @Test
    void presetGraphsAreValidAndRunnable() {
        assertTrue(DemoData.traversalPresets().size() >= 3);
        assertTrue(DemoData.flowPresets().size() >= 3);
        assertTrue(DemoData.mstPresets().size() >= 3);
        assertTrue(DemoData.pathPresets().size() >= 3);

        for (DemoData.Preset preset : DemoData.traversalPresets()) {
            Graph graph = preset.create();
            graph.validate();
            assertFalse(graph.isEmpty(), preset.title());
            assertFalse(graph.isDirected(), preset.title());
            assertFalse(preset.caption().isBlank(), preset.title());
            String start = graph.getVertices().get(0).getId();
            AlgorithmRun bfs = TraversalAlgorithms.run(graph, start, true);
            AlgorithmRun dfs = TraversalAlgorithms.run(graph, start, false);
            assertTrue(bfs.getSummary().contains("Посещено " + graph.vertexCount()
                    + " из " + graph.vertexCount()), preset.title());
            assertTrue(dfs.getSummary().contains("Посещено " + graph.vertexCount()
                    + " из " + graph.vertexCount()), preset.title());
        }

        for (DemoData.Preset preset : DemoData.flowPresets()) {
            Graph graph = preset.create();
            graph.validate();
            assertTrue(graph.isDirected(), preset.title());
            assertTrue(graph.hasVertex("S"), preset.title());
            assertTrue(graph.hasVertex("T"), preset.title());
            assertTrue(graph.incoming("S").isEmpty(), preset.title());
            assertTrue(graph.outgoing("T").isEmpty(), preset.title());
            for (Edge edge : graph.getEdges()) {
                assertTrue(edge.getCapacity() > 0, preset.title() + ": " + edge);
            }
            AlgorithmRun flow = MaxFlowAlgorithms.run(graph, "S", "T");
            assertTrue(flow.getResultValue() > 0, preset.title());
        }

        for (DemoData.Preset preset : DemoData.mstPresets()) {
            Graph graph = preset.create();
            graph.validate();
            assertFalse(graph.isDirected(), preset.title());
            assertFalse(graph.isEmpty(), preset.title());
            AlgorithmRun mst = MstAlgorithms.run(graph);
            assertEquals(graph.vertexCount() - 1, mst.getResultEdgeKeys().size(), preset.title());
            assertTrue(mst.getResultValue() > 0, preset.title());
        }

        for (DemoData.Preset preset : DemoData.pathPresets()) {
            Graph graph = preset.create();
            graph.validate();
            assertFalse(graph.isEmpty(), preset.title());
            for (Edge edge : graph.getEdges()) {
                assertTrue(edge.getWeight() >= 0, preset.title() + ": " + edge);
            }
            String from = graph.getVertices().get(0).getId();
            String to = graph.getVertices().get(graph.vertexCount() - 1).getId();
            AlgorithmRun path = ShortestPathAlgorithms.run(graph, from, to);
            assertTrue(path.getResultValue() > 0, preset.title());
        }

        assertEquals(19.0, MaxFlowAlgorithms.run(
                DemoData.flowPresets().get(0).create(), "S", "T").getResultValue(), 1.0e-9);
        assertEquals(20.0, MaxFlowAlgorithms.run(
                DemoData.flowPresets().get(1).create(), "S", "T").getResultValue(), 1.0e-9);
        assertEquals(16.0, MstAlgorithms.run(
                DemoData.mstPresets().get(0).create()).getResultValue(), 1.0e-9);
        assertEquals(14.0, ShortestPathAlgorithms.run(
                DemoData.pathPresets().get(0).create(), "A", "G").getResultValue(), 1.0e-9);
    }

    @Test
    void invalidInputIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MaxFlowAlgorithms.run(DemoData.transport(), "S", "S"));
        assertThrows(IllegalArgumentException.class,
                () -> ShortestPathAlgorithms.run(DemoData.shortestPath(), "A", "A"));
        Graph negative = new Graph("negative", true);
        negative.addVertex("A", 0, 0);
        negative.addVertex("B", 10, 10);
        negative.addEdge("A", "B", -1, 1);
        assertThrows(IllegalArgumentException.class,
                () -> ShortestPathAlgorithms.run(negative, "A", "B"));
    }

    @Test
    void reverseEdgeRejectsDuplicate() {
        Graph graph = new Graph("reverse", true);
        graph.addVertex("A", 0, 0);
        graph.addVertex("B", 10, 10);
        Edge edge = graph.addEdge("A", "B", 1, 1);
        graph.addEdge("B", "A", 2, 2);

        assertFalse(graph.reverseEdge(edge));
        assertEquals("A", edge.getFrom());
        assertEquals("B", edge.getTo());

        graph.removeEdge(graph.findEdge("B", "A"));
        assertTrue(graph.reverseEdge(edge));
        assertEquals("B", edge.getFrom());
        assertEquals("A", edge.getTo());
    }

    @Test
    void cannotLoseAntiparallelEdgesWhenSwitchingToUndirected() {
        Graph graph = new Graph("orientation", true);
        graph.addVertex("A", 0, 0);
        graph.addVertex("B", 10, 10);
        graph.addEdge("A", "B", 1, 1);
        graph.addEdge("B", "A", 2, 2);

        assertFalse(graph.setDirected(false));
        assertTrue(graph.isDirected());
        assertEquals(2, graph.edgeCount());

        graph.removeEdge(graph.findEdge("B", "A"));
        assertTrue(graph.setDirected(false));
        assertFalse(graph.isDirected());
        assertEquals(1, graph.edgeCount());
    }

    @Test
    void zeroWeightEdgeSurvivesCsvRoundTrip(@TempDir Path temp) throws Exception {
        Graph graph = new Graph("zero", false);
        graph.addVertex("A", 0, 0);
        graph.addVertex("B", 10, 10);
        graph.addEdge("A", "B", 0, 1);

        Path csv = temp.resolve("zero.csv");
        GraphIO.exportAdjacencyCsv(graph, csv, false);
        Graph imported = GraphIO.importAdjacencyCsv(csv, false);

        Edge edge = imported.findEdge("A", "B");
        assertNotNull(edge);
        assertEquals(0.0, edge.getWeight(), 1.0e-9);

        Path commaCsv = temp.resolve("zero-comma.csv");
        Files.writeString(commaCsv, ";A;B\nA;0;0,0\nB;0,0;0\n");
        Graph commaImported = GraphIO.importAdjacencyCsv(commaCsv, false);
        assertNotNull(commaImported.findEdge("A", "B"));
    }

    @Test
    void graphAndMatrixRoundTrip(@TempDir Path temp) throws Exception {
        Graph graph = DemoData.transport();
        Path file = temp.resolve("network.graph");
        GraphIO.save(graph, file);
        Graph loaded = GraphIO.load(file);

        assertEquals(graph.vertexCount(), loaded.vertexCount());
        assertEquals(graph.edgeCount(), loaded.edgeCount());
        assertEquals(graph.isDirected(), loaded.isDirected());
        assertEquals(19.0, MaxFlowAlgorithms.run(loaded, "S", "T").getResultValue(), 1.0e-9);

        Path csv = temp.resolve("matrix.csv");
        GraphIO.exportAdjacencyCsv(DemoData.traversal(), csv, false);
        Graph imported = GraphIO.importAdjacencyCsv(csv, false);
        assertEquals(8, imported.vertexCount());
        assertEquals(12, imported.edgeCount());

        Graph capacities = GraphIO.importAdjacencyCsv(Path.of("samples/transport-capacities.csv"), true);
        assertEquals(4.0, capacities.findEdge("A", "C").getCapacity(), 1.0e-9);
        assertEquals(10.0, capacities.findEdge("S", "A").getCapacity(), 1.0e-9);
    }
}
