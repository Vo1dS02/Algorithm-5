package ru.chelgu.alg5.analysis;

/** Условная плотность синтетического графа. */
public enum Density {
    SPARSE("Разреженный", "E ≈ 2V", "E = 2V"),
    MEDIUM("Средний", "E ≈ V·√V", "E = V·√V"),
    DENSE("Плотный", "E ≈ V(V−1)/2", "E = V(V−1)/2");

    private final String label;
    private final String shortFormula;
    private final String edgeFormula;

    Density(String label, String shortFormula, String edgeFormula) {
        this.label = label;
        this.shortFormula = shortFormula;
        this.edgeFormula = edgeFormula;
    }

    public String label() {
        return label;
    }

    public String shortFormula() {
        return shortFormula;
    }

    public String edgeFormula() {
        return edgeFormula;
    }

    public double theoreticalEdges(double vertices) {
        double v = Math.max(2, vertices);
        double raw = switch (this) {
            case SPARSE -> Math.max(v - 1, 2 * v);
            case MEDIUM -> Math.max(v - 1, v * Math.sqrt(v));
            case DENSE -> v * (v - 1) / 2;
        };
        return Math.min(raw, v * (v - 1) / 2);
    }

    public int targetEdges(int vertices, int maxEdges) {
        return Math.min(maxEdges, rawEdges(vertices));
    }

    public int maxVerticesForEdges(int maxEdges) {
        int n = 4;
        while (n < 500 && rawEdges(n + 1) <= maxEdges) {
            n++;
        }
        return n;
    }

    private int rawEdges(int vertices) {
        return Math.max(vertices - 1, (int) Math.round(theoreticalEdges(vertices)));
    }

    @Override
    public String toString() {
        return label + " (" + shortFormula + ")";
    }
}
