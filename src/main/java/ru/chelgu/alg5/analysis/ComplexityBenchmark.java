package ru.chelgu.alg5.analysis;

import ru.chelgu.alg5.model.AlgorithmRun;
import ru.chelgu.alg5.model.Graph;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.DoubleConsumer;

/** Серия экспериментов на синтетических графах возрастающего размера. */
public final class ComplexityBenchmark {
    private static final int[] BASE_SIZES = {
            4, 5, 6, 8, 10, 12, 16, 20, 25, 30, 40, 50, 60, 80, 100, 120, 160, 200
    };

    private ComplexityBenchmark() {
    }

    public static BenchmarkResult benchmark(ComplexityKind kind, Density density, int maxVertices,
                                            long seed, DoubleConsumer progress) {
        int limit = Math.max(4, Math.min(maxVertices,
                Math.min(kind.maxVertices(), density.maxVerticesForEdges(kind.maxEdges()))));
        List<Integer> sizes = sizes(limit);
        List<BenchmarkPoint> points = new ArrayList<>(sizes.size());
        Random random = new Random(seed);
        for (int i = 0; i < sizes.size(); i++) {
            int n = sizes.get(i);
            int edges = density.targetEdges(n, kind.maxEdges());
            Graph graph = SyntheticGraphs.create(kind, n, edges, random.nextLong());
            long start = System.nanoTime();
            AlgorithmRun run = kind.run(graph);
            long nanos = Math.max(0, System.nanoTime() - start);
            points.add(new BenchmarkPoint(graph.vertexCount(), graph.edgeCount(),
                    run.getSteps().size(), nanos));
            if (progress != null) {
                progress.accept((i + 1.0) / sizes.size());
            }
        }
        return new BenchmarkResult(kind, density, points);
    }

    static List<Integer> sizes(int maxVertices) {
        Set<Integer> result = new LinkedHashSet<>();
        for (int size : BASE_SIZES) {
            if (size <= maxVertices) {
                result.add(size);
            }
        }
        result.add(maxVertices);
        return new ArrayList<>(result);
    }
}
