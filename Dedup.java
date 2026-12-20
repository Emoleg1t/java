import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

class Dedup {

    static final String COUNT_PREFIX = "# DUPLICATES_REMOVED: ";
    static final String ORDER_PREFIX = "# ORDER: ";

    public static void main(String[] args) throws IOException {
        Path source = Path.of("source.txt");
        Path compressed = Path.of("compressed.txt");
        Path restored = Path.of("restored.txt");

        if (!Files.exists(source)) {
            Files.write(source, List.of(
                    "строка 1", "строка 2", "строка 1", "строка 3",
                    "строка 2", "строка 1", "строка 4"));
        }

        compress(source, compressed);
        decompress(compressed, restored);

        System.out.println("Сжатый файл:");
        Files.readAllLines(compressed).forEach(System.out::println);

        boolean same = Files.readAllLines(source).equals(Files.readAllLines(restored));
        System.out.println("\nВосстановленный файл совпадает с исходным: " + same);
    }

    // сжатие: первая строка — сколько удалили, дальше уникальные строки, последняя — порядок
    static void compress(Path source, Path target) throws IOException {
        List<String> lines = Files.readAllLines(source);

        List<String> unique = new ArrayList<>();
        Map<String, Integer> indexOf = new HashMap<>();
        List<Integer> order = new ArrayList<>();

        for (String line : lines) {
            Integer idx = indexOf.get(line);
            if (idx == null) {
                idx = unique.size();
                unique.add(line);
                indexOf.put(line, idx);
            }
            order.add(idx);
        }

        int removed = lines.size() - unique.size();
        String orderPayload = order.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(" "));

        List<String> out = new ArrayList<>();
        out.add(COUNT_PREFIX + removed);
        out.addAll(unique);
        out.add(ORDER_PREFIX + orderPayload);

        Files.write(target, out);
    }

    // восстановление: берём уникальные строки и идём по сохранённому порядку
    static void decompress(Path compressed, Path target) throws IOException {
        List<String> lines = Files.readAllLines(compressed);

        String orderLine = lines.get(lines.size() - 1);
        if (!orderLine.startsWith(ORDER_PREFIX)) {
            throw new IOException("в файле нет строки с порядком");
        }

        List<String> unique = lines.subList(1, lines.size() - 1);
        String payload = orderLine.substring(ORDER_PREFIX.length()).trim();

        List<String> restored = new ArrayList<>();
        if (!payload.isEmpty()) {
            for (String num : payload.split("\\s+")) {
                restored.add(unique.get(Integer.parseInt(num)));
            }
        }

        Files.write(target, restored);
    }
}