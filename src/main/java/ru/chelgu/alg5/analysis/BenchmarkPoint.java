package ru.chelgu.alg5.analysis;

/** Одна экспериментальная точка: размер графа, число шагов и время построения визуализации. */
public record BenchmarkPoint(int vertices, int edges, int steps, long nanos) {
    public double millis() {
        return nanos / 1_000_000.0;
    }
}
