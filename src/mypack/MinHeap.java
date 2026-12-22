package mypack;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Random;

public class MinHeapTest {
    private static final int OPS = 100_000;

    public static void main(String[] args) {
        boolean ok = true;
        ok &= runInts("so nguyen, nho nhat truoc", Comparator.naturalOrder(), 1);
        ok &= runInts("so nguyen, lon nhat truoc", Comparator.reverseOrder(), 2);
        ok &= runInts("nhieu gia tri trung (0..9)", Comparator.naturalOrder(), 3, 10);
        ok &= runStrings();
        ok &= runEmpty();
        System.out.println(ok ? "TAT CA DEU DUNG" : "CO LOI");
        if (!ok) {
            System.exit(1);
        }
    }

    private static boolean runInts(String name, Comparator<Integer> cmp, long seed) {
        return runInts(name, cmp, seed, 1_000_000);
    }

    private static boolean runInts(String name, Comparator<Integer> cmp, long seed, int bound) {
        Random rnd = new Random(seed);
        MinHeap<Integer> heap = new MinHeap<>(cmp);
        PriorityQueue<Integer> pq = new PriorityQueue<>(cmp);

        for (int i = 0; i < OPS; i++) {
            if (rnd.nextInt(100) < 60) {
                int v = rnd.nextInt(bound);
                heap.push(v);
                pq.add(v);
            } else {
                Integer a = heap.pop();
                Integer b = pq.poll();
                if (!same(a, b)) {
                    return fail(name, "pop khac nhau o buoc " + i + ": " + a + " vs " + b);
                }
            }
            if (heap.size() != pq.size() || !same(heap.peek(), pq.peek())) {
                return fail(name, "size/peek khac nhau o buoc " + i);
            }
        }
        while (!pq.isEmpty()) {
            if (!same(heap.pop(), pq.poll())) {
                return fail(name, "khi rut can dong");
            }
        }
        if (!heap.isEmpty() || heap.pop() != null) {
            return fail(name, "dong khong rong sau khi rut can");
        }
        System.out.println("OK: " + name);
        return true;
    }

    private static boolean runStrings() {
        String name = "chuoi theo do dai";
        Random rnd = new Random(4);
        Comparator<String> cmp = Comparator.comparingInt(String::length);
        MinHeap<String> heap = new MinHeap<>(cmp);
        PriorityQueue<String> pq = new PriorityQueue<>(cmp);

        for (int i = 0; i < OPS; i++) {
            if (rnd.nextInt(100) < 55) {
                StringBuilder sb = new StringBuilder();
                int len = 1 + rnd.nextInt(30);
                for (int k = 0; k < len; k++) {
                    sb.append((char) ('a' + rnd.nextInt(26)));
                }
                heap.push(sb.toString());
                pq.add(sb.toString());
            } else {
                String a = heap.pop();
                String b = pq.poll();
                if ((a == null) != (b == null) || (a != null && a.length() != b.length())) {
                    return fail(name, "pop khac nhau o buoc " + i);
                }
            }
            if (heap.size() != pq.size()) {
                return fail(name, "size khac nhau o buoc " + i);
            }
        }
        System.out.println("OK: " + name);
        return true;
    }

    private static boolean runEmpty() {
        MinHeap<Integer> heap = new MinHeap<>(Comparator.naturalOrder());
        if (heap.peek() != null || heap.pop() != null || !heap.isEmpty() || heap.size() != 0) {
            return fail("dong rong", "peek/pop tren dong rong phai tra ve null");
        }
        System.out.println("OK: dong rong");
        return true;
    }

    private static boolean same(Integer a, Integer b) {
        return a == null ? b == null : a.equals(b);
    }

    private static boolean fail(String name, String msg) {
        System.out.println("LOI [" + name + "]: " + msg);
        return false;
    }
}
