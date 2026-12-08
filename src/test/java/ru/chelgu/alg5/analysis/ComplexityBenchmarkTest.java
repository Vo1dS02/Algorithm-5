package ru.chelgu.alg5.analysis;

import org.junit.jupiter.api.Test;
import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComplexityBenchmarkTest {
    private static final double EPS = 1.0e-9;

    @Test
    void theoreticalFormulasMatchComplexityClasses() {
        assertEquals(30.0, ComplexityKind.BFS.operations(10, 20), EPS);
        assertEquals(30.0, ComplexityKind.DFS.operations(10, 20), EPS);
        assertEquals(4_000.0, ComplexityKind.MAX_FLOW.operations(10, 20), EPS);
        assertEquals(20 * Math.log(20) / Math.log(2), ComplexityKind.MST.operations(10, 20), EPS);
        assertEquals(120.0, ComplexityKind.DIJKSTRA.operations(10, 20), EPS);
    }

    @Test
    void densityProducesExpectedEdgeCounts() {
        assertEquals(20.0, Density.SPARSE.theoreticalEdges(10), EPS);
        assertEquals(10 * Math.sqrt(10), Density.MEDIUM.theoreticalEdges(10), EPS);
        assertEquals(45.0, Density.DENSE.theoreticalEdges(10), EPS);

        assertEquals(20, Density.SPARSE.targetEdges(10, 100));
        assertEquals(45, Density.DENSE.targetEdges(10, 100));
        assertEquals(30, Density.DENSE.targetEdges(10, 30));
        assertTrue(Density.DENSE.maxVerticesForEdges(800) >= 20);
    }

    @Test
    void syntheticGraphsAreValidForEveryAlgorithmAndDensity() {
        for (ComplexityKind kind : ComplexityKind.values()) {
            for (Density density : Density.values()) {
                for (int n : new int[]{8, 12, 20}) {
                    int targetEdges = density.targetEdges(n, kind.maxEdges());
                    Graph graph = SyntheticGraphs.create(kind, n, targetEdges, 42L);
                    graph.validate();
                    assertEquals(n, graph.vertexCount(), kind.title() + " / " + density);
                    assertTrue(graph.edgeCount() >= n - 1, kind.title() + " / " + density);
                    for (Edge edge : graph.getEdges()) {
                        assertTrue(edge.getWeight() >= 0, kind.title() + ": " + edge);
                    }
                    if (kind.shape() == GraphShape.FLOW) {
                        assertTrue(graph.isDirected());
                        assertTrue(graph.incoming("S").isEmpty(), kind.title());
                        assertTrue(graph.outgoing("T").isEmpty(), kind.title());
                        for (Edge edge : graph.getEdges()) {
                            assertTrue(edge.getCapacity() > 0, kind.title() + ": " + edge);
                        }
                    } else if (kind.shape() == GraphShape.DIRECTED) {
                        assertTrue(graph.isDirected());
                    } else {
                        assertFalse(graph.isDirected());
                    }
                }
            }
        }
    }

    @Test
    void benchmarkProducesPositiveStepsForEveryAlgorithm() {
        for (ComplexityKind kind : ComplexityKind.values()) {
            BenchmarkResult result = ComplexityBenchmark.benchmark(kind, Density.SPARSE, 30, 42L, null);
            assertNotNull(result);
            assertEquals(kind, result.kind());
            assertFalse(result.points().isEmpty(), kind.title());
            for (BenchmarkPoint point : result.points()) {
                assertTrue(point.vertices() >= 4, kind.title());
                assertTrue(point.edges() >= point.vertices() - 1, kind.title());
                assertTrue(point.steps() > 0, kind.title());
                assertTrue(point.nanos() >= 0, kind.title());
            }
        }
    }
}
