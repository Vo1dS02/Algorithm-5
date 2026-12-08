package ru.chelgu.alg5.io;

import ru.chelgu.alg5.model.Edge;
import ru.chelgu.alg5.model.Graph;
import ru.chelgu.alg5.model.Vertex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Чтение и запись графов. Основной формат — текстовый GraphLab (*.graph),
 * дополнительно поддерживается импорт/экспорт матрицы смежности в CSV.
 */
public final class GraphIO {
    public static final String FORMAT = "GRAPHLAB-5";

    private GraphIO() {
    }

    public static void save(Graph graph, Path path) throws IOException {
        graph.validate();
        StringBuilder out = new StringBuilder();
        out.append(FORMAT).append('\n');
        out.append("# GraphLab 5 — файл графа\n");
        out.append("NAME=").append(oneLine(graph.getName())).append('\n');
        out.append("DIRECTED=").append(graph.isDirected()).append('\n');
        out.append("VERTICES\n");
        for (Vertex vertex : graph.getVertices()) {
            out.append(escape(vertex.getId())).append(';')
                    .append(num(vertex.getX())).append(';')
                    .append(num(vertex.getY())).append('\n');
        }
        out.append("EDGES\n");
        for (Edge edge : graph.getEdges()) {
            out.append(escape(edge.getFrom())).append(';')
                    .append(escape(edge.getTo())).append(';')
                    .append(num(edge.getWeight())).append(';')
                    .append(num(edge.getCapacity())).append(';')
                    .append(num(edge.getFlow())).append('\n');
        }
        out.append("END\n");
        Files.writeString(path, out.toString(), StandardCharsets.UTF_8);
    }

    public static Graph load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty()) {
            throw new IOException("Файл пуст");
        }
        int formatIndex = -1;
        for (int i = 0; i < lines.size(); i++) {
            String candidate = lines.get(i).trim().replace("\uFEFF", "");
            if (candidate.isEmpty() || candidate.startsWith("#")) {
                continue;
            }
            if (FORMAT.equals(candidate)) {
                formatIndex = i;
            }
            break;
        }
        if (formatIndex < 0) {
            throw new IOException("Это не файл GraphLab. Ожидается заголовок " + FORMAT);
        }

        Graph graph = new Graph("Загруженный граф", false);
        int section = 0;
        int lineNumber = 1;
        for (int i = formatIndex + 1; i < lines.size(); i++) {
            lineNumber = i + 1;
            String raw = lines.get(i);
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if ("VERTICES".equals(line)) {
                section = 1;
                continue;
            }
            if ("EDGES".equals(line)) {
                section = 2;
                continue;
            }
            if ("END".equals(line)) {
                break;
            }
            if (section == 0) {
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    throw new IOException("Строка " + lineNumber + ": ожидается параметр KEY=VALUE");
                }
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                switch (key) {
                    case "NAME" -> graph.setName(unescape(value));
                    case "DIRECTED" -> graph.setDirected(Boolean.parseBoolean(value));
                    default -> {
                        // Неизвестные параметры пропускаются: формат расширяемый.
                    }
                }
            } else if (section == 1) {
                String[] parts = split(line);
                if (parts.length < 3) {
                    throw new IOException("Строка " + lineNumber + ": вершина должна иметь вид ID;X;Y");
                }
                graph.addVertex(unescape(parts[0]), number(parts[1], lineNumber), number(parts[2], lineNumber));
            } else if (section == 2) {
                String[] parts = split(line);
                if (parts.length < 5) {
                    throw new IOException("Строка " + lineNumber + ": ребро должно иметь вид FROM;TO;WEIGHT;CAPACITY;FLOW");
                }
                Edge edge = graph.addEdge(unescape(parts[0]), unescape(parts[1]),
                        number(parts[2], lineNumber), number(parts[3], lineNumber));
                if (edge == null) {
                    throw new IOException("Строка " + lineNumber + ": ребро ссылается на отсутствующую вершину или повторяется");
                }
                edge.setFlow(number(parts[4], lineNumber));
            }
        }
        graph.validate();
        return graph;
    }

    public static void loadInto(Graph target, Path path) throws IOException {
        Graph loaded = load(path);
        if (loaded.getVertices().isEmpty()) {
            throw new IOException("В файле нет вершин");
        }
        target.replaceWith(loaded);
    }

    /** Экспорт матрицы смежности: первая строка и первый столбец — идентификаторы вершин. */
    public static void exportAdjacencyCsv(Graph graph, Path path, boolean capacities) throws IOException {
        StringBuilder out = new StringBuilder(";");
        for (Vertex vertex : graph.getVertices()) {
            out.append(csv(vertex.getId())).append(';');
        }
        out.setLength(out.length() - 1);
        out.append('\n');
        for (Vertex row : graph.getVertices()) {
            out.append(csv(row.getId()));
            for (Vertex column : graph.getVertices()) {
                Edge edge = graph.findEdge(row.getId(), column.getId());
                out.append(';');
                if (edge != null) {
                    double value = capacities ? edge.getCapacity() : edge.getWeight();
                    out.append(matrixCell(value));
                }
            }
            out.append('\n');
        }
        Files.writeString(path, out.toString(), StandardCharsets.UTF_8);
    }

    /** Экспорт матрицы инцидентности. */
    public static void exportIncidenceCsv(Graph graph, Path path) throws IOException {
        StringBuilder out = new StringBuilder("Ребро;");
        for (Vertex vertex : graph.getVertices()) {
            out.append(csv(vertex.getId())).append(';');
        }
        out.setLength(out.length() - 1);
        out.append('\n');
        for (Edge edge : graph.getEdges()) {
            out.append(csv(edge.getFrom() + "→" + edge.getTo()));
            for (Vertex vertex : graph.getVertices()) {
                double value = 0;
                if (edge.getFrom().equals(vertex.getId())) {
                    value = 1;
                } else if (edge.getTo().equals(vertex.getId())) {
                    value = graph.isDirected() ? -1 : 1;
                }
                out.append(';').append(num(value));
            }
            out.append('\n');
        }
        Files.writeString(path, out.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Импорт матрицы смежности из CSV. Поддерживаются разделители ; и ,,
     * необязательные заголовки строк/столбцов и пустые строки.
     */
    public static Graph importAdjacencyCsv(Path path, boolean directed) throws IOException {
        List<String> rawLines = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<String> lines = new ArrayList<>();
        for (String raw : rawLines) {
            String line = raw.replace("\uFEFF", "").trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                lines.add(line);
            }
        }
        if (lines.size() < 2) {
            throw new IOException("CSV-матрица слишком короткая");
        }
        char delimiter = lines.get(0).contains(";") ? ';' : ',';
        List<String[]> rows = new ArrayList<>();
        for (String line : lines) {
            rows.add(splitCsv(line, delimiter));
        }
        int width = 0;
        for (String[] row : rows) {
            width = Math.max(width, row.length);
        }
        boolean header = hasHeader(rows.get(0));
        int n = header ? Math.max(rows.size() - 1, width - 1) : Math.max(rows.size(), width);
        if (n <= 0) {
            throw new IOException("Не удалось определить размер матрицы");
        }

        List<String> ids = new ArrayList<>();
        if (header) {
            for (int j = 1; j <= n; j++) {
                String id = j < rows.get(0).length ? rows.get(0)[j].trim() : "";
                ids.add(id.isBlank() ? defaultId(j - 1) : id);
            }
        } else {
            for (int j = 0; j < n; j++) {
                ids.add(defaultId(j));
            }
        }

        Graph graph = new Graph("Матрица " + path.getFileName(), directed);
        Set<String> unique = new LinkedHashSet<>();
        for (String id : ids) {
            if (!unique.add(id)) {
                throw new IOException("Повторяющийся идентификатор вершины: " + id);
            }
            graph.addVertex(id, 0, 0);
        }

        int start = header ? 1 : 0;
        for (int i = 0; i < n; i++) {
            int rowIndex = i + start;
            if (rowIndex >= rows.size()) {
                continue;
            }
            String[] row = rows.get(rowIndex);
            int offset = header ? 1 : 0;
            String from = ids.get(i);
            if (header && row.length > 0 && !row[0].isBlank() && graph.hasVertex(row[0].trim())) {
                from = row[0].trim();
            }
            if (!graph.hasVertex(from)) {
                continue;
            }
            for (int j = 0; j < n; j++) {
                int cell = j + offset;
                if (cell >= row.length) {
                    continue;
                }
                String text = row[cell].trim();
                if (text.isEmpty()) {
                    continue;
                }
                String normalized = text.replace(',', '.');
                double value;
                try {
                    value = Double.parseDouble(normalized);
                } catch (NumberFormatException ex) {
                    throw new IOException("Ячейка (" + (i + 1) + ", " + (j + 1) + ") не является числом: " + text);
                }
                // «0» — отсутствие ребра (старый формат), «0.0»/«0,0» — ребро с нулевым весом.
                if (value == 0 && normalized.equals("0")) {
                    continue;
                }
                String to = ids.get(j);
                if (!directed && from.compareTo(to) > 0) {
                    continue;
                }
                if (graph.findEdge(from, to) == null) {
                    double capacity = Math.abs(value);
                    graph.addEdge(from, to, value, capacity);
                }
            }
        }
        if (graph.vertexCount() == 0) {
            throw new IOException("В матрице не найдено вершин");
        }
        graph.autoLayout();
        return graph;
    }

    private static boolean hasHeader(String[] firstRow) {
        if (firstRow.length == 0) {
            return false;
        }
        for (int i = 0; i < firstRow.length; i++) {
            String text = firstRow[i].trim();
            if (i == 0 && text.isEmpty()) {
                continue;
            }
            if (!isNumber(text)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNumber(String text) {
        if (text == null || text.isBlank()) {
            return true;
        }
        try {
            Double.parseDouble(text.trim().replace(',', '.'));
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static String defaultId(int index) {
        if (index < 26) {
            return String.valueOf((char) ('A' + index));
        }
        return "V" + (index + 1);
    }

    private static String[] splitCsv(String line, char delimiter) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quote = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                quote = !quote;
            } else if (c == delimiter && !quote) {
                parts.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString().trim());
        return parts.toArray(String[]::new);
    }

    private static String[] split(String line) {
        String[] parts = line.split(";", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private static double number(String text, int lineNumber) throws IOException {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IOException("Строка " + lineNumber + ": ожидается число, получено «" + text + "»");
        }
    }

    private static String num(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0e-9) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.4f", value).replace(',', '.');
    }

    /**
     * Отличает ребро с нулевым весом от отсутствия ребра: отсутствие ребра
     * кодируется пустой ячейкой, а существующее ребро с нулём — «0.0».
     */
    private static String matrixCell(double value) {
        return value == 0 ? "0.0" : num(value);
    }

    private static String oneLine(String value) {
        return value == null ? "" : value.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private static String escape(String value) {
        return oneLine(value).replace(';', '_');
    }

    private static String unescape(String value) {
        return value.trim();
    }

    private static String csv(String value) {
        String text = oneLine(value);
        if (text.contains(";") || text.contains(",") || text.contains("\"")) {
            return '"' + text.replace("\"", "\"\"") + '"';
        }
        return text;
    }
}
