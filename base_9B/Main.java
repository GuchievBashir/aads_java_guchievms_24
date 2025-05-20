import java.util.*;

public class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    int numberOfVertices = scanner.nextInt();
    int numberOfEdges = scanner.nextInt();

    Edge[] edgeList = new Edge[numberOfEdges];
    for (int edgeIndex = 0; edgeIndex < numberOfEdges; edgeIndex++) {
      int source = scanner.nextInt() - 1;
      int destination = scanner.nextInt() - 1;
      int weight = scanner.nextInt();
      edgeList[edgeIndex] = new Edge(source, destination, weight);
    }

    Arrays.sort(edgeList);
    DSU unionFind = new DSU(numberOfVertices);
    long totalWeight = 0;
    for (Edge currentEdge : edgeList) {
      if (unionFind.find(currentEdge.source) != unionFind.find(currentEdge.destination)) {
        unionFind.union(currentEdge.source, currentEdge.destination);
        totalWeight += currentEdge.weight;
      }
    }

    System.out.println(totalWeight);
  }
}

class Edge implements Comparable<Edge> {
  final int source;
  final int destination;
  final int weight;

  Edge(int source, int destination, int weight) {
    this.source = source;
    this.destination = destination;
    this.weight = weight;
  }

  @Override
  public int compareTo(Edge other) {
    return Integer.compare(this.weight, other.weight);
  }
}

class DSU {
  private final int[] parent;
  private final int[] rank;

  DSU(int size) {
    parent = new int[size];
    rank = new int[size];
    for (int index = 0; index < size; index++) {
      parent[index] = index;
      rank[index] = 0;
    }
  }

  public int find(int vertex) {
    if (parent[vertex] != vertex) {
      parent[vertex] = find(parent[vertex]);
    }
    return parent[vertex];
  }

  public void union(int vertexU, int vertexV) {
    int rootU = find(vertexU);
    int rootV = find(vertexV);
    if (rootU != rootV) {
      if (rank[rootU] < rank[rootV]) {
        parent[rootU] = rootV;
      } else if (rank[rootV] < rank[rootU]) {
        parent[rootV] = rootU;
      } else {
        parent[rootV] = rootU;
        rank[rootU]++;
      }
    }
  }
}
