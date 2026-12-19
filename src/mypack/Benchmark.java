package mypack;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Benchmark {
    private static final int BOOK_COUNT = 100000;
    private static final int QUERY_COUNT = 10000;
    private static final int ROUNDS = 5;
    private static final long SEED = 42;

    // Chi can ma sach de do thao tac tim theo ma
    private static List<String> loadIds(Path path) throws IOException {
        List<String> ids = new ArrayList<>(BOOK_COUNT);
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !firstField(header).replace("\uFEFF", "")
                    .equalsIgnoreCase("bookId")) {
                throw new IOException("Cot dau tien cua CSV phai la bookId");
            }
            String line;
            while ((line = reader.readLine()) != null && ids.size() < BOOK_COUNT) {
                if (line.isBlank()) {
                    continue;
                }
                String id = firstField(line).toUpperCase(Locale.ROOT);
                if (!id.matches("B[0-9]{3,}")) {
                    throw new IOException("Ma sach khong hop le: " + id);
                }
                ids.add(id);
            }
        }
        if (ids.size() != BOOK_COUNT) {
            throw new IOException("Can du " + BOOK_COUNT + " ma sach");
        }
        return ids;
    }

    private static String firstField(String line) {
        int comma = line.indexOf(',');
        String value = (comma < 0 ? line : line.substring(0, comma)).trim();
        if (value.startsWith("\uFEFF")) {
            value = value.substring(1);
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value.trim();
    }

    private static List<String> sampleIds() {
        List<String> ids = new ArrayList<>(BOOK_COUNT);
        for (int i = 1; i <= BOOK_COUNT; i++) {
            String number = Integer.toString(i);
            ids.add("B" + (number.length() < 3 ? "0".repeat(3 - number.length()) : "") + number);
        }
        Collections.shuffle(ids, new Random(SEED));
        return ids;
    }

    private static int linearSearch(List<String> ids, String key) {
        for (int i = 0; i < ids.size(); i++) {
            if (ids.get(i).equals(key)) {
                return i;
            }
        }
        return -1;
    }

    private static long queryAvl(AVLTree<String, Integer> tree, String[] queries, int count) {
        long checksum = 0;
        for (int i = 0; i < count; i++) {
            Integer index = tree.search(queries[i]);
            checksum += index == null ? -1 : index;
        }
        return checksum;
    }

    private static long queryLinear(List<String> ids, String[] queries, int count) {
        long checksum = 0;
        for (int i = 0; i < count; i++) {
            checksum += linearSearch(ids, queries[i]);
        }
        return checksum;
    }

    private static void compareHeight(List<String> ids) {
        List<String> sorted = new ArrayList<>(ids);
        Collections.sort(sorted);
        AVLTree<String, Integer> ascending = new AVLTree<>();
        for (int i = 0; i < sorted.size(); i++) {
            ascending.insert(sorted.get(i), i);
        }
        // BST chen khoa tang dan tao mot nhanh phai dai n nut
        System.out.println("BST height (ascending, theoretical): " + sorted.size());
        System.out.println("AVL height (ascending, measured): " + ascending.height());
    }

    public static void main(String[] args) {
        boolean sample = args.length == 1 && args[0].equals("--sample");
        String filename = args.length == 0 ? "data/books_100k.csv" : args[0];

        List<String> ids;
        try {
            ids = sample ? sampleIds() : loadIds(Path.of(filename));
        } catch (IOException e) {
            System.err.println("Khong the nap CSV: " + e.getMessage());
            System.err.println("Thu chay voi --sample de kiem tra doc lap.");
            return;
        }

        AVLTree<String, Integer> tree = new AVLTree<>();
        for (int i = 0; i < ids.size(); i++) {
            if (tree.search(ids.get(i)) != null) {
                throw new IllegalArgumentException("Trung ma sach: " + ids.get(i));
            }
            tree.insert(ids.get(i), i);
        }

        Random random = new Random(SEED);
        String[] queries = new String[QUERY_COUNT];
        long expected = 0;
        for (int i = 0; i < queries.length; i++) {
            int index = random.nextInt(ids.size());
            queries[i] = new String(ids.get(index));
            expected += index;
        }

        // Khoi dong JVM truoc khi do
        queryAvl(tree, queries, 1000);
        queryLinear(ids, queries, 1000);

        System.out.println("Dataset: " + (sample ? "SYNTHETIC SAMPLE" : filename));
        System.out.println("Books: " + ids.size());
        System.out.println("Queries per round: " + QUERY_COUNT);
        System.out.printf("%-8s %15s %15s%n", "Round", "AVL (ms)", "Linear (ms)");

        double avlTotal = 0;
        double linearTotal = 0;

        for (int round = 1; round <= ROUNDS; round++) {
            long avlTime;
            long linearTime;
            long avlChecksum;
            long linearChecksum;
            long start;

            // Doi thu tu do de giam anh huong thu tu chay
            if (round % 2 == 1) {
                start = System.nanoTime();
                avlChecksum = queryAvl(tree, queries, QUERY_COUNT);
                avlTime = System.nanoTime() - start;
                start = System.nanoTime();
                linearChecksum = queryLinear(ids, queries, QUERY_COUNT);
                linearTime = System.nanoTime() - start;
            } else {
                start = System.nanoTime();
                linearChecksum = queryLinear(ids, queries, QUERY_COUNT);
                linearTime = System.nanoTime() - start;
                start = System.nanoTime();
                avlChecksum = queryAvl(tree, queries, QUERY_COUNT);
                avlTime = System.nanoTime() - start;
            }

            if (avlChecksum != expected || linearChecksum != expected) {
                throw new AssertionError("Ket qua tim kiem khong khop");
            }

            double avlMs = avlTime / 1000000.0;
            double linearMs = linearTime / 1000000.0;
            avlTotal += avlMs;
            linearTotal += linearMs;
            System.out.printf(Locale.ROOT, "%-8d %15.3f %15.3f%n",
                    round, avlMs, linearMs);
        }

        double avlAverage = avlTotal / ROUNDS;
        double linearAverage = linearTotal / ROUNDS;
        System.out.printf(Locale.ROOT, "%-8s %15.3f %15.3f%n",
                "Average", avlAverage, linearAverage);
        System.out.printf(Locale.ROOT, "Speedup: %.2fx%n", linearAverage / avlAverage);
        compareHeight(ids);
        System.out.println("BENCHMARK COMPLETED");
    }
}
