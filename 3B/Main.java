import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final int MAX_BORDER = 1000000000;

    private static int sumMod(int number1, int number2) {
        if (number2 < 0) {
            return (number1 % MAX_BORDER + ((number2 % MAX_BORDER) + MAX_BORDER)) % MAX_BORDER;
        }
        return (number1 % MAX_BORDER + number2 % MAX_BORDER) % MAX_BORDER;
    }

    public static void main(String[] args) {
        int numberOfQueries = IN.nextInt();
        String[] queries = new String[numberOfQueries];
        int[] valuesForQueries = new int[numberOfQueries];

        TreeFind<Integer> treeFind = new TreeFind<>();
        for (int i = 0; i < numberOfQueries; i++) {
            queries[i] = IN.next();
            valuesForQueries[i] = IN.nextInt();
        }

        if (numberOfQueries > 0) {
            treeFind.insert(valuesForQueries[0]);
        }

        for (int i = 1; i < numberOfQueries; i++) {
            if ("+".equals(queries[i]) && "+".equals(queries[i - 1])) {
                treeFind.insert(valuesForQueries[i]);
            } else if ("+".equals(queries[i])) {
                Integer nextValue = treeFind.next(valuesForQueries[i - 1]);
                treeFind.insert(nextValue != null ? sumMod(valuesForQueries[i], nextValue) : valuesForQueries[i]);
            } else {
                Integer nextValue = treeFind.next(valuesForQueries[i]);
                System.out.println(nextValue != null ? nextValue : -1);
            }
        }
    }
}

class TreeFind<T extends Comparable<T>> {
    private class Node {
        private T key;
        private Node left;
        private Node right;
        private int height;

        public Node(T key) {
            this.key = key;
            this.left = null;
            this.right = null;
            this.height = 1;
        }
    }

    private Node root;

    public void insert(T key) {
        root = insert(key, root);
    }

    public T next(T key) {
        Node result = next(key, root);
        return (result != null) ? result.key : null;
    }

    public void printInOrder() {
        printInOrder(root);
        System.out.println();
    }

    private Node insert(T key, Node node) {
        if (node == null) {
            return new Node(key);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(key, node.left);
        } else if (cmp > 0) {
            node.right = insert(key, node.right);
        } else {
            return balance(node);
        }
        return balance(node);
    }

    private Node find(T key, Node node) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp == 0) {
            return node;
        } else if (cmp < 0) {
            return find(key, node.left);
        } else {
            return find(key, node.right);
        }
    }

    private Node rotateLeft(Node node) {
        Node temp = node.right;
        node.right = temp.left;
        temp.left = node;
        fixHeight(node);
        fixHeight(temp);
        return temp;
    }

    private Node rotateRight(Node node) {
        Node temp = node.left;
        node.left = temp.right;
        temp.right = node;
        fixHeight(node);
        fixHeight(temp);
        return temp;
    }

    private Node bigLRotate(Node node) {
        node.right = rotateRight(node.right);
        return rotateLeft(node);
    }

    private Node bigRRotate(Node node) {
        node.left = rotateLeft(node.left);
        return rotateRight(node);
    }

    private int height(Node node) {
        return (node == null) ? 0 : node.height;
    }

    private void fixHeight(Node node) {
        int leftHeight = height(node.left);
        int rightHeight = height(node.right);
        node.height = Math.max(leftHeight, rightHeight) + 1;
    }

    private int getDiff(Node node) {
        return height(node.left) - height(node.right);
    }

    private Node balance(Node node) {
        fixHeight(node);
        int diff = getDiff(node);

        if (diff == 2) {
            if (getDiff(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }

        if (diff == -2) {
            if (getDiff(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    private Node next(T key, Node node) {
        Node current = node;
        Node successor = null;

        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp <= 0) {
                successor = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return successor;
    }

    private void printInOrder(Node node) {
        if (node == null) {
            return;
        }
        printInOrder(node.left);
        System.out.print(node.key + " ");
        printInOrder(node.right);
    }
}
