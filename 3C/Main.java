import java.util.*;

public class Main {
  private static class Node<K extends Comparable<K>, V> {
    private K key;
    private V value;
    private Node<K, V> leftChild;
    private Node<K, V> rightChild;
    private Node<K, V> parentNode;

    Node(K key, V value) {
      this.key = key;
      this.value = value;
    }
  }

  private static class SplayTree<K extends Comparable<K>, V> {
    private Node<K, V> root;

    private void rightRotate(Node<K, V> currentNode) {
      Node<K, V> leftChild = currentNode.leftChild;
      currentNode.leftChild = leftChild.rightChild;
      if (leftChild.rightChild != null) {
        leftChild.rightChild.parentNode = currentNode;
      }
      leftChild.parentNode = currentNode.parentNode;
      if (currentNode.parentNode == null) {
        root = leftChild;
      } else if (currentNode == currentNode.parentNode.rightChild) {
        currentNode.parentNode.rightChild = leftChild;
      } else {
        currentNode.parentNode.leftChild = leftChild;
      }
      leftChild.rightChild = currentNode;
      currentNode.parentNode = leftChild;
    }

    private void leftRotate(Node<K, V> currentNode) {
      Node<K, V> rightChild = currentNode.rightChild;
      currentNode.rightChild = rightChild.leftChild;
      if (rightChild.leftChild != null) {
        rightChild.leftChild.parentNode = currentNode;
      }
      rightChild.parentNode = currentNode.parentNode;
      if (currentNode.parentNode == null) {
        root = rightChild;
      } else if (currentNode == currentNode.parentNode.leftChild) {
        currentNode.parentNode.leftChild = rightChild;
      } else {
        currentNode.parentNode.rightChild = rightChild;
      }
      rightChild.leftChild = currentNode;
      currentNode.parentNode = rightChild;
    }

    private void splay(Node<K, V> currentNode) {
      while (currentNode.parentNode != null) {
        if (currentNode.parentNode.parentNode == null) {
          if (currentNode.parentNode.leftChild == currentNode) {
            rightRotate(currentNode.parentNode);
          } else {
            leftRotate(currentNode.parentNode);
          }
        } else if (currentNode.parentNode.leftChild == currentNode
            && currentNode.parentNode.parentNode.leftChild == currentNode.parentNode) {
          rightRotate(currentNode.parentNode.parentNode);
          rightRotate(currentNode.parentNode);
        } else if (currentNode.parentNode.rightChild == currentNode
            && currentNode.parentNode.parentNode.rightChild == currentNode.parentNode) {
          leftRotate(currentNode.parentNode.parentNode);
          leftRotate(currentNode.parentNode);
        } else if (currentNode.parentNode.leftChild == currentNode
            && currentNode.parentNode.parentNode.rightChild == currentNode.parentNode) {
          rightRotate(currentNode.parentNode);
          leftRotate(currentNode.parentNode);
        } else {
          leftRotate(currentNode.parentNode);
          rightRotate(currentNode.parentNode);
        }
      }
    }

    public void insert(K key, V value) {
      Node<K, V> currentNode = root;
      Node<K, V> parentNode = null;
      while (currentNode != null) {
        parentNode = currentNode;
        if (key.compareTo(currentNode.key) < 0) {
          currentNode = currentNode.leftChild;
        } else {
          currentNode = currentNode.rightChild;
        }
      }
      Node<K, V> newNode = new Node<>(key, value);
      newNode.parentNode = parentNode;

      if (parentNode == null) {
        root = newNode;
      } else if (key.compareTo(parentNode.key) < 0) {
        parentNode.leftChild = newNode;
      } else {
        parentNode.rightChild = newNode;
      }
      splay(newNode);
    }

    public V search(K key) {
      Node<K, V> currentNode = root;
      while (currentNode != null) {
        if (key.compareTo(currentNode.key) < 0) {
          currentNode = currentNode.leftChild;
        } else if (key.compareTo(currentNode.key) > 0) {
          currentNode = currentNode.rightChild;
        } else {
          splay(currentNode);
          return currentNode.value;
        }
      }
      return null;
    }
  }

  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    SplayTree<String, String> driverToCarMap = new SplayTree<>();
    SplayTree<String, String> carToDriverMap = new SplayTree<>();

    int numberOfParticipants = scanner.nextInt();
    scanner.nextLine();

    for (int participantIndex = 0; participantIndex < numberOfParticipants; participantIndex++) {
      String inputLine = scanner.nextLine().trim();
      String[] participantPair = inputLine.split(" ");
      String driverCallSign = participantPair[0];
      String carName = participantPair[1];
      driverToCarMap.insert(driverCallSign, carName);
      carToDriverMap.insert(carName, driverCallSign);
    }

    int numberOfQueries = scanner.nextInt();
    scanner.nextLine();

    StringBuilder outputBuilder = new StringBuilder();
    for (int queryIndex = 0; queryIndex < numberOfQueries; queryIndex++) {
      String query = scanner.nextLine().trim();
      String result = driverToCarMap.search(query);
      if (result != null) {
        outputBuilder.append(result).append('\n');
      } else {
        result = carToDriverMap.search(query);
        if (result != null) {
          outputBuilder.append(result).append('\n');
        }
      }
    }
    scanner.close();
    System.out.print(outputBuilder);
  }
}
