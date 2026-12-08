package ru.chelgu.alg5.analysis;

import java.util.List;

/** Результат серии экспериментов для выбранного алгоритма и плотности. */
public record BenchmarkResult(ComplexityKind kind, Density density, List<BenchmarkPoint> points) {
    public BenchmarkResult {
        points = List.copyOf(points);
    }
}
