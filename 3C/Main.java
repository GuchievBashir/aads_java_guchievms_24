import java.util.*;

public class Main {
  static class Node {
    String key;
    String value;
    Node leftChild, rightChild, parentNode;

    Node(String key, String value) {
      this.key = key;
      this.value = value;
    }
  }

  static class SplayTree {
    private Node root;

    private void rightRotate(Node currentNode) {
      Node leftChild = currentNode.leftChild;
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

    private void leftRotate(Node currentNode) {
      Node rightChild = currentNode.rightChild;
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

    private void splay(Node currentNode) {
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

    public void insert(String key, String value) {
      Node currentNode = root;
      Node parentNode = null;
      while (currentNode != null) {
        parentNode = currentNode;
        if (key.compareTo(currentNode.key) < 0) {
          currentNode = currentNode.leftChild;
        } else {
          currentNode = currentNode.rightChild;
        }
      }
      Node newNode = new Node(key, value);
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

    public String search(String key) {
      Node currentNode = root;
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
    SplayTree driverToCarMap = new SplayTree();
    SplayTree carToDriverMap = new SplayTree();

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
