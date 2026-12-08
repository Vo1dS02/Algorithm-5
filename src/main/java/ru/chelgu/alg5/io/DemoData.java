package ru.chelgu.alg5.io;

import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;

import java.util.List;

/** Демонстрационные графы и готовые варианты для быстрого старта. */
public final class DemoData {
    private DemoData() {
    }

    /**
     * Готовый исходный граф для галереи пресетов.
     * Прототип хранится отдельно и всегда копируется перед загрузкой в редактор.
     */
    public record Preset(String title, String caption, Graph prototype) {
        public Graph create() {
            return prototype.copy();
        }
    }

    private static final List<Preset> TRAVERSAL_PRESETS = List.of(
            new Preset("Классический обход",
                    "Базовый граф с 8 вершинами: удобно сравнить BFS и DFS.", traversal()),
            new Preset("Компактный граф",
                    "Меньше вершин и рёбер: обход проходит быстрее и проще.", traversalCompact()),
            new Preset("Кольцо с хордами",
                    "Цикл с хордами: хорошо видно пропуск уже посещённых вершин.", traversalRing()),
            new Preset("Сетка 3×3",
                    "Наглядная волна BFS и глубина DFS на одинаковых вершинах.", traversalGrid())
    );

    private static final List<Preset> FLOW_PRESETS = List.of(
            new Preset("Транспортная сеть",
                    "Исходная сеть с максимальным потоком 19.", transport()),
            new Preset("Сеть Форда—Фалкерсона",
                    "Многослойная сеть: поток 20 и несколько дополняющих путей.", flowClassic()),
            new Preset("Узкое горлышко",
                    "Минимальный разрез виден сразу: поток ограничен одной дугой.", flowBottleneck()),
            new Preset("Две ветви",
                    "Эдмондс—Карп распределяет поток между двумя ветвями сети.", flowBranches())
    );

    private static final List<Preset> MST_PRESETS = List.of(
            new Preset("Учебный граф",
                    "Исходный граф с весом минимального остовного дерева 16.", spanningTree()),
            new Preset("Города",
                    "Веса похожи на расстояния между городами: МСД соединяет все пункты.", mstCities()),
            new Preset("Классика с циклами",
                    "Плотный граф: Краскал часто отклоняет рёбра, образующие цикл.", mstCycles()),
            new Preset("Длинная цепочка",
                    "Цепочка вершин с одним тяжёлым замыкающим ребром.", mstChain())
    );

    private static final List<Preset> PATH_PRESETS = List.of(
            new Preset("Учебный ориентированный",
                    "Исходный граф: кратчайший путь A → G стоит 14.", shortestPath()),
            new Preset("Ловушка с прямым ребром",
                    "Прямое ребро дороже обхода: Дейкстра выбирает путь из коротких дуг.", pathTrap()),
            new Preset("Дорожная сеть",
                    "Неориентированная сеть: можно проверить путь в обе стороны.", pathRoads()),
            new Preset("Ориентированный лабиринт",
                    "Несколько путей одинаковой стоимости: видно работу массива prev.", pathMaze())
    );

    public static List<Preset> traversalPresets() {
        return TRAVERSAL_PRESETS;
    }

    public static List<Preset> flowPresets() {
        return FLOW_PRESETS;
    }

    public static List<Preset> mstPresets() {
        return MST_PRESETS;
    }

    public static List<Preset> pathPresets() {
        return PATH_PRESETS;
    }

    public static Graph traversal() {
        Graph graph = new Graph("Обход взвешенного графа", false);
        add(graph, "A", 105, 115);
        add(graph, "B", 305, 72);
        add(graph, "C", 315, 285);
        add(graph, "D", 525, 118);
        add(graph, "E", 118, 405);
        add(graph, "F", 350, 490);
        add(graph, "G", 590, 420);
        add(graph, "H", 745, 225);
        edge(graph, "A", "B", 4);
        edge(graph, "A", "C", 7);
        edge(graph, "B", "C", 2);
        edge(graph, "B", "D", 5);
        edge(graph, "C", "D", 3);
        edge(graph, "C", "E", 6);
        edge(graph, "D", "H", 8);
        edge(graph, "E", "F", 3);
        edge(graph, "F", "G", 5);
        edge(graph, "G", "H", 4);
        edge(graph, "D", "G", 2);
        edge(graph, "C", "F", 9);
        return graph;
    }

    private static Graph traversalCompact() {
        Graph graph = new Graph("Компактный граф для обхода", false);
        add(graph, "A", 120, 140);
        add(graph, "B", 330, 95);
        add(graph, "C", 560, 150);
        add(graph, "D", 230, 360);
        add(graph, "E", 470, 380);
        add(graph, "F", 720, 300);
        edge(graph, "A", "B", 2);
        edge(graph, "A", "D", 3);
        edge(graph, "B", "C", 4);
        edge(graph, "B", "D", 1);
        edge(graph, "C", "E", 5);
        edge(graph, "C", "F", 6);
        edge(graph, "D", "E", 2);
        edge(graph, "E", "F", 3);
        return graph;
    }

    private static Graph traversalRing() {
        Graph graph = new Graph("Кольцо с хордами", false);
        add(graph, "A", 450, 65);
        add(graph, "B", 650, 105);
        add(graph, "C", 790, 250);
        add(graph, "D", 760, 440);
        add(graph, "E", 590, 535);
        add(graph, "F", 380, 535);
        add(graph, "G", 205, 440);
        add(graph, "H", 150, 245);
        edge(graph, "A", "B", 3);
        edge(graph, "B", "C", 4);
        edge(graph, "C", "D", 2);
        edge(graph, "D", "E", 5);
        edge(graph, "E", "F", 3);
        edge(graph, "F", "G", 4);
        edge(graph, "G", "H", 2);
        edge(graph, "H", "A", 5);
        edge(graph, "A", "C", 7);
        edge(graph, "A", "E", 8);
        edge(graph, "C", "G", 6);
        edge(graph, "E", "H", 9);
        return graph;
    }

    private static Graph traversalGrid() {
        Graph graph = new Graph("Сетка 3×3 для обхода", false);
        add(graph, "A", 220, 110);
        add(graph, "B", 450, 110);
        add(graph, "C", 680, 110);
        add(graph, "D", 220, 300);
        add(graph, "E", 450, 300);
        add(graph, "F", 680, 300);
        add(graph, "G", 220, 490);
        add(graph, "H", 450, 490);
        add(graph, "I", 680, 490);
        edge(graph, "A", "B", 2);
        edge(graph, "B", "C", 3);
        edge(graph, "D", "E", 4);
        edge(graph, "E", "F", 5);
        edge(graph, "G", "H", 2);
        edge(graph, "H", "I", 6);
        edge(graph, "A", "D", 3);
        edge(graph, "D", "G", 4);
        edge(graph, "B", "E", 5);
        edge(graph, "E", "H", 2);
        edge(graph, "C", "F", 6);
        edge(graph, "F", "I", 3);
        return graph;
    }

    public static Graph transport() {
        Graph graph = new Graph("Транспортная сеть", true);
        add(graph, "S", 90, 280);
        add(graph, "A", 270, 120);
        add(graph, "B", 270, 435);
        add(graph, "C", 525, 105);
        add(graph, "D", 525, 325);
        add(graph, "T", 745, 280);
        capacity(graph, "S", "A", 10);
        capacity(graph, "S", "B", 10);
        capacity(graph, "A", "B", 2);
        capacity(graph, "A", "C", 4);
        capacity(graph, "A", "D", 8);
        capacity(graph, "B", "D", 9);
        capacity(graph, "C", "D", 3);
        capacity(graph, "C", "T", 10);
        capacity(graph, "D", "C", 6);
        capacity(graph, "D", "T", 10);
        return graph;
    }

    private static Graph flowClassic() {
        Graph graph = new Graph("Сеть Форда—Фалкерсона", true);
        add(graph, "S", 90, 280);
        add(graph, "A", 260, 120);
        add(graph, "B", 260, 430);
        add(graph, "C", 500, 120);
        add(graph, "D", 500, 430);
        add(graph, "T", 760, 280);
        capacity(graph, "S", "A", 16);
        capacity(graph, "S", "B", 13);
        capacity(graph, "A", "B", 10);
        capacity(graph, "A", "C", 12);
        capacity(graph, "B", "C", 4);
        capacity(graph, "B", "D", 14);
        capacity(graph, "C", "D", 9);
        capacity(graph, "C", "T", 20);
        capacity(graph, "D", "T", 4);
        return graph;
    }

    private static Graph flowBottleneck() {
        Graph graph = new Graph("Сеть с узким горлышком", true);
        add(graph, "S", 90, 280);
        add(graph, "A", 270, 110);
        add(graph, "B", 270, 430);
        add(graph, "C", 520, 150);
        add(graph, "D", 520, 420);
        add(graph, "T", 770, 280);
        capacity(graph, "S", "A", 10);
        capacity(graph, "S", "B", 8);
        capacity(graph, "A", "B", 3);
        capacity(graph, "A", "C", 6);
        capacity(graph, "B", "C", 5);
        capacity(graph, "B", "D", 7);
        capacity(graph, "C", "D", 2);
        capacity(graph, "C", "T", 6);
        capacity(graph, "D", "T", 9);
        return graph;
    }

    private static Graph flowBranches() {
        Graph graph = new Graph("Сеть с двумя ветвями", true);
        add(graph, "S", 90, 280);
        add(graph, "A", 250, 100);
        add(graph, "B", 250, 460);
        add(graph, "C", 470, 100);
        add(graph, "D", 470, 280);
        add(graph, "E", 470, 470);
        add(graph, "T", 770, 280);
        capacity(graph, "S", "A", 8);
        capacity(graph, "S", "B", 7);
        capacity(graph, "A", "C", 4);
        capacity(graph, "A", "D", 5);
        capacity(graph, "B", "D", 6);
        capacity(graph, "B", "E", 4);
        capacity(graph, "C", "D", 2);
        capacity(graph, "C", "T", 3);
        capacity(graph, "D", "T", 9);
        capacity(graph, "D", "E", 3);
        capacity(graph, "E", "T", 6);
        return graph;
    }

    public static Graph spanningTree() {
        Graph graph = new Graph("Взвешенный граф для МСД", false);
        add(graph, "A", 115, 115);
        add(graph, "B", 320, 80);
        add(graph, "C", 510, 140);
        add(graph, "D", 730, 92);
        add(graph, "E", 195, 380);
        add(graph, "F", 430, 430);
        add(graph, "G", 700, 355);
        edge(graph, "A", "B", 4);
        edge(graph, "A", "C", 3);
        edge(graph, "B", "C", 1);
        edge(graph, "B", "D", 2);
        edge(graph, "C", "D", 4);
        edge(graph, "C", "E", 6);
        edge(graph, "D", "G", 7);
        edge(graph, "E", "F", 2);
        edge(graph, "E", "G", 8);
        edge(graph, "F", "G", 3);
        edge(graph, "C", "F", 5);
        return graph;
    }

    private static Graph mstCities() {
        Graph graph = new Graph("Города — минимальное остовное дерево", false);
        add(graph, "A", 110, 140);
        add(graph, "B", 320, 90);
        add(graph, "C", 560, 120);
        add(graph, "D", 770, 250);
        add(graph, "E", 300, 340);
        add(graph, "F", 540, 390);
        add(graph, "G", 730, 480);
        edge(graph, "A", "B", 12);
        edge(graph, "A", "E", 20);
        edge(graph, "B", "C", 25);
        edge(graph, "B", "E", 18);
        edge(graph, "C", "D", 23);
        edge(graph, "C", "F", 16);
        edge(graph, "D", "G", 22);
        edge(graph, "E", "F", 14);
        edge(graph, "F", "G", 24);
        edge(graph, "B", "F", 30);
        return graph;
    }

    private static Graph mstCycles() {
        Graph graph = new Graph("Плотный граф для Краскала", false);
        add(graph, "A", 120, 150);
        add(graph, "B", 350, 90);
        add(graph, "C", 610, 130);
        add(graph, "D", 180, 400);
        add(graph, "E", 430, 430);
        add(graph, "F", 700, 380);
        edge(graph, "A", "B", 4);
        edge(graph, "A", "C", 3);
        edge(graph, "A", "D", 8);
        edge(graph, "B", "C", 1);
        edge(graph, "B", "D", 2);
        edge(graph, "B", "E", 5);
        edge(graph, "C", "E", 6);
        edge(graph, "C", "F", 5);
        edge(graph, "D", "E", 2);
        edge(graph, "D", "F", 7);
        edge(graph, "E", "F", 3);
        return graph;
    }

    private static Graph mstChain() {
        Graph graph = new Graph("Длинная цепочка для МСД", false);
        add(graph, "A", 100, 300);
        add(graph, "B", 220, 150);
        add(graph, "C", 360, 90);
        add(graph, "D", 500, 150);
        add(graph, "E", 620, 280);
        add(graph, "F", 520, 430);
        add(graph, "G", 360, 500);
        add(graph, "H", 210, 430);
        edge(graph, "A", "B", 4);
        edge(graph, "B", "C", 2);
        edge(graph, "C", "D", 3);
        edge(graph, "D", "E", 5);
        edge(graph, "E", "F", 6);
        edge(graph, "F", "G", 2);
        edge(graph, "G", "H", 3);
        edge(graph, "H", "A", 5);
        edge(graph, "D", "G", 9);
        return graph;
    }

    public static Graph shortestPath() {
        Graph graph = new Graph("Граф для поиска кратчайшего пути", true);
        add(graph, "A", 95, 285);
        add(graph, "B", 260, 105);
        add(graph, "C", 280, 425);
        add(graph, "D", 465, 250);
        add(graph, "E", 505, 475);
        add(graph, "F", 675, 135);
        add(graph, "G", 735, 370);
        edge(graph, "A", "B", 4);
        edge(graph, "A", "C", 2);
        edge(graph, "B", "C", 1);
        edge(graph, "B", "D", 5);
        edge(graph, "C", "D", 8);
        edge(graph, "C", "E", 11);
        edge(graph, "D", "E", 2);
        edge(graph, "D", "F", 6);
        edge(graph, "D", "G", 12);
        edge(graph, "E", "G", 3);
        edge(graph, "F", "G", 4);
        return graph;
    }

    private static Graph pathTrap() {
        Graph graph = new Graph("Ловушка с прямым ребром", true);
        add(graph, "A", 100, 280);
        add(graph, "B", 270, 110);
        add(graph, "C", 430, 180);
        add(graph, "D", 590, 280);
        add(graph, "E", 430, 390);
        add(graph, "F", 760, 280);
        edge(graph, "A", "F", 20);
        edge(graph, "A", "B", 2);
        edge(graph, "B", "C", 2);
        edge(graph, "C", "D", 2);
        edge(graph, "D", "E", 2);
        edge(graph, "E", "F", 2);
        edge(graph, "A", "D", 7);
        edge(graph, "B", "E", 9);
        return graph;
    }

    private static Graph pathRoads() {
        Graph graph = new Graph("Дорожная сеть", false);
        add(graph, "A", 90, 300);
        add(graph, "B", 240, 120);
        add(graph, "C", 250, 470);
        add(graph, "D", 430, 270);
        add(graph, "E", 600, 120);
        add(graph, "F", 600, 460);
        add(graph, "G", 780, 280);
        add(graph, "H", 430, 520);
        edge(graph, "A", "B", 4);
        edge(graph, "A", "C", 6);
        edge(graph, "A", "D", 5);
        edge(graph, "B", "D", 3);
        edge(graph, "B", "E", 8);
        edge(graph, "C", "D", 2);
        edge(graph, "C", "F", 5);
        edge(graph, "D", "E", 4);
        edge(graph, "D", "F", 6);
        edge(graph, "E", "G", 3);
        edge(graph, "F", "H", 2);
        edge(graph, "G", "H", 7);
        return graph;
    }

    private static Graph pathMaze() {
        Graph graph = new Graph("Ориентированный лабиринт", true);
        add(graph, "A", 80, 300);
        add(graph, "B", 220, 130);
        add(graph, "C", 230, 470);
        add(graph, "D", 390, 130);
        add(graph, "E", 390, 470);
        add(graph, "F", 550, 300);
        add(graph, "G", 700, 130);
        add(graph, "H", 700, 470);
        add(graph, "I", 820, 300);
        edge(graph, "A", "B", 3);
        edge(graph, "A", "C", 2);
        edge(graph, "B", "D", 4);
        edge(graph, "B", "E", 7);
        edge(graph, "C", "D", 6);
        edge(graph, "C", "E", 3);
        edge(graph, "D", "F", 2);
        edge(graph, "D", "G", 9);
        edge(graph, "E", "F", 4);
        edge(graph, "E", "H", 8);
        edge(graph, "F", "G", 3);
        edge(graph, "F", "H", 5);
        edge(graph, "G", "I", 4);
        edge(graph, "H", "I", 2);
        return graph;
    }

    private static void add(Graph graph, String id, double x, double y) {
        graph.addVertex(id, x, y);
    }

    private static Edge edge(Graph graph, String from, String to, double weight) {
        return graph.addEdge(from, to, weight, 1);
    }

    private static Edge capacity(Graph graph, String from, String to, double capacity) {
        return graph.addEdge(from, to, 0, capacity);
    }
}
