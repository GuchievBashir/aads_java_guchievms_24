import java.util.Scanner;

public class Main {
  private static Scanner in = new Scanner(System.in);
  private static final int Max_Border = (int) Math.pow(10, 9);

  private static int sumMod(int number1, int number2) {
    if (number2 < 0) {
      return (number1 % Max_Border + ((number2 % Max_Border) + Max_Border)) % Max_Border;
    }
    return (number1 % Max_Border + number2 % Max_Border) % Max_Border;
  }

  public static void main(String[] args) {
    int numberOfQueries = in.nextInt();
    String[] queries = new String[numberOfQueries];
    int[] valuesForQueries = new int[numberOfQueries];
    TreeFind treeFind = new TreeFind();
    for (int i = 0; i < numberOfQueries; i++) {
      queries[i] = in.next();
      valuesForQueries[i] = in.nextInt();
    }
    treeFind.insert(valuesForQueries[0]);
    for (int i = 1; i < numberOfQueries; i++) {
      if (queries[i].equals("+") && queries[i - 1].equals("+")) {
        treeFind.insert(valuesForQueries[i]);
      } else if (queries[i].equals("+")) {
        treeFind.insert(sumMod(valuesForQueries[i], treeFind.next(valuesForQueries[i - 1])));
      } else {
        System.out.println(treeFind.next(valuesForQueries[i]));
      }
    }
  }
}

class Node {
  protected int key;
  protected Node left, right;
  protected int height;

  public Node(int key) {
    this.key = key;
    this.left = null;
    this.right = null;
    this.height = 1;
  }

  @Override
  public String toString() {
    return Integer.toString(key);
  }
}

class TreeFind {
  Node root;

  private void fixheight(Node node) {
    Node h1 = node.left;
    Node h2 = node.right;
    node.height = height(h1) > height(h2) ? height(h1) + 1 : height(h2) + 1;
  }

  public void insert(int key) {
    root = insert(key, root);
  }

  private Node insert(int key, Node node) {
    if (node == null) {
      return new Node(key);
    }
    if (node.key > key) {
      node.left = insert(key, node.left);
    } else if (node.key < key) {
      node.right = insert(key, node.right);
    } else {
      return balance(node);
    }
    return balance(node);
  }

  public Node find(int key, Node node) {
    if (node == null) {
      return null;
    }
    if (node.key == key) {
      return node;
    }
    if (node.key > key) {
      return find(key, node.left);
    } else {
      return find(key, node.right);
    }
  }

  private Node rotateLeft(Node node) {
    Node temp = node.right;
    node.right = temp.left;
    temp.left = node;
    fixheight(node);
    fixheight(temp);
    return temp;
  }

  private Node rotateRight(Node node) {
    Node temp = node.left;
    node.left = temp.right;
    temp.right = node;
    fixheight(node);
    fixheight(temp);
    return temp;
  }

  private Node bigLrotate(Node node) {
    node.right = rotateRight(node.right);
    node = rotateLeft(node);
    return node;
  }

  private Node bigRrotate(Node node) {
    node.left = rotateLeft(node.left);
    node = rotateRight(node);
    return node;
  }

  private int height(Node node) {
    return node == null ? 0 : node.height;
  }

  private int getdiff(Node node) {
    return height(node.left) - height(node.right);
  }

  private Node balance(Node node) {
    fixheight(node);
    if (getdiff(node) == 2) {
      if (getdiff(node.left) == -1) {
        return bigRrotate(node);
      }
      return rotateRight(node);
    }
    if (getdiff(node) == -2) {
      if (getdiff(node.right) == 1) {
        return bigLrotate(node);
      }
      return rotateLeft(node);
    }
    return node;
  }

  public int next(int key) {
    if (next(key, root) != null) {
      return next(key, root).key;
    }
    return -1;
  }

  private Node next(int key, Node node) {
    Node current = root;
    Node successor = null;
    while (current != null) {
      if (current.key >= key) {
        successor = current;
        current = current.left;
      } else {
        current = current.right;
      }
    }
    if (successor == null) {
      return null;
    }
    return successor;
  }

  public void printInOrder(Node node) {
    if (node == null) {
      return;
    }
    printInOrder(node.left);
    System.out.print(node.key + " ");
    printInOrder(node.right);
  }
}
