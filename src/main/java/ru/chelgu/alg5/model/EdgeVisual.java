package ru.chelgu.alg5.model;

/** Визуальное состояние ребра на конкретном шаге алгоритма. */
public enum EdgeVisual {
    NORMAL,
    CONSIDERED,
    ACTIVE,
    ACCEPTED,
    REJECTED,
    CUT,
    TREE,
    PATH,
    FLOW,
    RESIDUAL
}
