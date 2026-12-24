
package mypack;

import java.util.ArrayList;
import java.util.List;

public class AVLTree<K extends Comparable<K>, V> {

    private class Node {
        K key;
        V value;
        int height;
        Node left;
        Node right;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;

    // 1. CHIEU CAO VA CAN BANG

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    public int height() {
        return height(root);
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(
            height(node.left),
            height(node.right)
        );
    }

    private int balanceFactor(Node node) {
        if (node == null) {
            return 0;
        }

        return height(node.left) - height(node.right);
    }

    // 2. CAC PHEP XOAY AVL

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private Node rebalance(Node node) {
        if (node == null) {
            return null;
        }

        updateHeight(node);

        int balance = balanceFactor(node);

        if (balance > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }

            return rotateRight(node);
        }

        if (balance < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }

            return rotateLeft(node);
        }

        return node;
    }

    // 3. THEM PHAN TU

    public void insert(K key, V value) {
        root = insert(root, key, value);
    }

    private Node insert(Node node, K key, V value) {

        if (node == null) {
            return new Node(key, value);
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            node.left = insert(node.left, key, value);

        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);

        } else {
            node.value = value;
            return node;
        }

        return rebalance(node);
    }

    // 4. TIM KIEM

    public V search(K key) {

        Node current = root;

        while (current != null) {

            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                return current.value;
            }

            if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return null;
    }

    // 5. XOA PHAN TU

    public void delete(K key) {
        root = delete(root, key);
    }

    private Node delete(Node node, K key) {

        if (node == null) {
            return null;
        }

        int cmp = key.compareTo(node.key);

        if (cmp < 0) {
            node.left = delete(node.left, key);

        } else if (cmp > 0) {
            node.right = delete(node.right, key);

        } else {

            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            Node successor = node.right;

            while (successor.left != null) {
                successor = successor.left;
            }

            node.key = successor.key;
            node.value = successor.value;

            node.right = delete(
                node.right,
                successor.key
            );
        }

        return rebalance(node);
    }

    // 6. TIM KHOA NHO NHAT

    public K min() {

        if (root == null) {
            return null;
        }

        Node current = root;

        while (current.left != null) {
            current = current.left;
        }

        return current.key;
    }

    // 7. TIM KHOA LON NHAT

    public K max() {

        if (root == null) {
            return null;
        }

        Node current = root;

        while (current.right != null) {
            current = current.right;
        }

        return current.key;
    }

    // 8. FLOOR

    public K floor(K key) {

        Node current = root;
        K result = null;

        while (current != null) {

            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                return current.key;
            }

            if (cmp < 0) {
                current = current.left;

            } else {
                result = current.key;
                current = current.right;
            }
        }

        return result;
    }

    // 9. CEILING

    public K ceiling(K key) {

        Node current = root;
        K result = null;

        while (current != null) {

            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                return current.key;
            }

            if (cmp > 0) {
                current = current.right;

            } else {
                result = current.key;
                current = current.left;
            }
        }

        return result;
    }

    // 10. TIM KIEM THEO KHOANG
     

    public List<V> rangeSearch(K lo, K hi) {

        List<V> result = new ArrayList<>();

        if (lo.compareTo(hi) > 0) {
            return result;
        }

        rangeSearch(root, lo, hi, result);

        return result;
    }

    private void rangeSearch(
            Node node,
            K lo,
            K hi,
            List<V> result) {

        if (node == null) {
            return;
        }

        int cmpLo = lo.compareTo(node.key);
        int cmpHi = hi.compareTo(node.key);

        if (cmpLo < 0) {
            rangeSearch(node.left, lo, hi, result);
        }

        if (cmpLo <= 0 && cmpHi >= 0) {
            result.add(node.value);
        }

        if (cmpHi > 0) {
            rangeSearch(node.right, lo, hi, result);
        }
    }

    // 11. DUYET IN-ORDER
  
    public List<V> inOrder() {

        List<V> result = new ArrayList<>();

        inOrder(root, result);

        return result;
    }

    private void inOrder(Node node, List<V> result) {

        if (node == null) {
            return;
        }

        inOrder(node.left, result);

        result.add(node.value);

        inOrder(node.right, result);
    }
}
