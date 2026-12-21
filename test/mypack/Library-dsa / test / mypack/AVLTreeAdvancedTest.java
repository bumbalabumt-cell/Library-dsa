
package mypack;

import java.util.Arrays;

public class AVLTreeAdvancedTest {

    public static void main(String[] args) {

        AVLTree<Integer, Integer> tree = new AVLTree<>();

        int[] keys = {40, 20, 60, 10, 30, 50, 70};

        for (int key : keys) {
            tree.insert(key, key);
        }

        check("Min", Integer.valueOf(10).equals(tree.min()));

        check("Max", Integer.valueOf(70).equals(tree.max()));

        check("Floor 25",
                Integer.valueOf(20).equals(tree.floor(25)));

        check("Floor exact",
                Integer.valueOf(30).equals(tree.floor(30)));

        check("Floor missing",
                tree.floor(5) == null);

        check("Ceiling 25",
                Integer.valueOf(30).equals(tree.ceiling(25)));

        check("Ceiling exact",
                Integer.valueOf(40).equals(tree.ceiling(40)));

        check("Ceiling missing",
                tree.ceiling(80) == null);

        check("Range search",
                tree.rangeSearch(20, 50).equals(
                    Arrays.asList(20, 30, 40, 50)));

        check("Range empty",
                tree.rangeSearch(80, 90).isEmpty());

        check("Range reversed",
                tree.rangeSearch(50, 20).isEmpty());

        check("In-order",
                tree.inOrder().equals(
                    Arrays.asList(10, 20, 30, 40, 50, 60, 70)));

        // Kiem tra cay rong
        AVLTree<Integer, Integer> empty = new AVLTree<>();

        check("Empty tree",
                empty.min() == null
                && empty.max() == null
                && empty.floor(10) == null
                && empty.ceiling(10) == null
                && empty.inOrder().isEmpty()
                && empty.rangeSearch(1, 10).isEmpty());

        // Kiem tra cay voi 100000 khoa tang dan
        AVLTree<Integer, Integer> large = new AVLTree<>();

        int n = 100000;

        for (int i = 1; i <= n; i++) {
            large.insert(i, i);
        }

        System.out.println("Number of nodes: " + n);
        System.out.println("AVL height: " + large.height());

        check("Large AVL height",
                large.height() <= 24);

        check("Large AVL search",
                Integer.valueOf(50000).equals(
                    large.search(50000)));

        System.out.println("-------------------------");
        System.out.println("ALL ADVANCED TESTS PASSED");
    }

    private static void check(
            String name, boolean passed) {

        if (!passed) {
            throw new AssertionError(name + ": FAIL");
        }

        System.out.println(name + ": PASS");
    }
}
