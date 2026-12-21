
package mypack;

public class AVLTreeTest {

    public static void main(String[] args) {

        // 1. Kiem tra 4 truong hop xoay
        testRotation("LL", 30, 20, 10);
        testRotation("RR", 10, 20, 30);
        testRotation("LR", 30, 10, 20);
        testRotation("RL", 10, 30, 20);

        // 2. Kiem tra tim kiem
        AVLTree<Integer, String> tree = new AVLTree<>();

        tree.insert(10, "Book A");
        tree.insert(20, "Book B");
        tree.insert(30, "Book C");

        check("Search existing",
                "Book B".equals(tree.search(20)));

        check("Search missing",
                tree.search(99) == null);

        // 3. Kiem tra cap nhat key trung
        tree.insert(20, "Book B Updated");

        check("Update duplicate key",
                "Book B Updated".equals(tree.search(20)));

        // 4. Kiem tra xoa nut la
        tree = new AVLTree<>();

        tree.insert(20, "A");
        tree.insert(10, "B");
        tree.insert(30, "C");

        tree.delete(10);

        check("Delete leaf",
                tree.search(10) == null
                && "A".equals(tree.search(20))
                && "C".equals(tree.search(30))
                && tree.height() == 2);

        // 5. Kiem tra xoa nut co mot con
        tree = new AVLTree<>();

        tree.insert(20, "A");
        tree.insert(10, "B");
        tree.insert(30, "C");
        tree.insert(25, "D");

        tree.delete(30);

        check("Delete one child",
                tree.search(30) == null
                && "D".equals(tree.search(25))
                && "A".equals(tree.search(20))
                && "B".equals(tree.search(10))
                && tree.height() == 2);

        // 6. Kiem tra xoa nut co hai con
        tree = new AVLTree<>();

        tree.insert(20, "A");
        tree.insert(10, "B");
        tree.insert(30, "C");
        tree.insert(25, "D");
        tree.insert(40, "E");

        tree.delete(20);

        check("Delete two children",
                tree.search(20) == null
                && "B".equals(tree.search(10))
                && "C".equals(tree.search(30))
                && "D".equals(tree.search(25))
                && "E".equals(tree.search(40))
                && tree.height() == 3);

        // 7. Kiem tra xoa key khong ton tai
        int oldHeight = tree.height();

        tree.delete(999);

        check("Delete missing key",
                tree.height() == oldHeight
                && "B".equals(tree.search(10))
                && "C".equals(tree.search(30))
                && "D".equals(tree.search(25))
                && "E".equals(tree.search(40)));

        // 8. Kiem tra can bang sau khi xoa
        tree = new AVLTree<>();

        tree.insert(30, "A");
        tree.insert(20, "B");
        tree.insert(40, "C");
        tree.insert(10, "D");
        tree.insert(25, "E");

        tree.delete(40);

        check("Rebalance after delete",
                tree.height() == 3
                && tree.search(40) == null
                && "A".equals(tree.search(30))
                && "B".equals(tree.search(20))
                && "D".equals(tree.search(10))
                && "E".equals(tree.search(25)));

        tree.delete(30);

        check("Height after rebalance",
                tree.height() == 2
                && tree.search(30) == null
                && "B".equals(tree.search(20))
                && "D".equals(tree.search(10))
                && "E".equals(tree.search(25)));

        // 9. Kiem tra xoa toan bo cay
        tree.delete(10);
        tree.delete(20);
        tree.delete(25);

        check("Delete all nodes",
                tree.height() == 0
                && tree.search(10) == null
                && tree.search(20) == null
                && tree.search(25) == null);

        // 10. Kiem tra xoa tren cay rong
        tree.delete(100);

        check("Delete from empty tree",
                tree.height() == 0);

        System.out.println("-------------------------");
        System.out.println("ALL TESTS PASSED");
    }

    // Ham kiem tra cac truong hop xoay
    private static void testRotation(
            String name, int a, int b, int c) {

        AVLTree<Integer, String> tree = new AVLTree<>();

        tree.insert(a, "A");
        tree.insert(b, "B");
        tree.insert(c, "C");

        boolean passed =
                tree.height() == 2
                && "A".equals(tree.search(a))
                && "B".equals(tree.search(b))
                && "C".equals(tree.search(c));

        check(name, passed);
    }

    // Ham hien thi ket qua kiem thu
    private static void check(
            String name, boolean passed) {

        if (!passed) {
            throw new AssertionError(name + ": FAIL");
        }

        System.out.println(name + ": PASS");
    }
}
