import java.util.*;

public class Main {
  static int numberOfVertices, numberOfEdges, targetCity;
  static List<Edge>[] adjacencyList;
  static int[] edgeEndpointU, edgeEndpointV;
  static int[] discoveryTime, lowLink;
  static boolean[] bridgeFlags;
  static int timeCounter;

  static int[] componentId;
  static int totalComponents;
  static List<Integer>[] bridgeTree;
  static int maxBinaryLog;
  static int[][] ancestorTable;
  static int[] nodeDepth;

  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    numberOfVertices = scanner.nextInt();
    numberOfEdges = scanner.nextInt();
    targetCity = scanner.nextInt() - 1;

    adjacencyList = new ArrayList[numberOfVertices];
    for (int vertexIndex = 0; vertexIndex < numberOfVertices; vertexIndex++) {
      adjacencyList[vertexIndex] = new ArrayList<>();
    }

    edgeEndpointU = new int[numberOfEdges];
    edgeEndpointV = new int[numberOfEdges];
    for (int edgeIndex = 0; edgeIndex < numberOfEdges; edgeIndex++) {
      int cityU = scanner.nextInt() - 1;
      int cityV = scanner.nextInt() - 1;
      edgeEndpointU[edgeIndex] = cityU;
      edgeEndpointV[edgeIndex] = cityV;
      adjacencyList[cityU].add(new Edge(cityV, edgeIndex));
      adjacencyList[cityV].add(new Edge(cityU, edgeIndex));
    }

    discoveryTime = new int[numberOfVertices];
    lowLink = new int[numberOfVertices];
    bridgeFlags = new boolean[numberOfEdges];
    Arrays.fill(discoveryTime, -1);
    Arrays.fill(lowLink, -1);

    findBridges();

    UnionFind unionFind = new UnionFind(numberOfVertices);
    for (int edgeIndex = 0; edgeIndex < numberOfEdges; edgeIndex++) {
      if (!bridgeFlags[edgeIndex]) {
        unionFind.union(edgeEndpointU[edgeIndex], edgeEndpointV[edgeIndex]);
      }
    }

    componentId = new int[numberOfVertices];
    int[] mapping = new int[numberOfVertices];
    Arrays.fill(mapping, -1);
    totalComponents = 0;
    for (int vertexIndex = 0; vertexIndex < numberOfVertices; vertexIndex++) {
      int root = unionFind.find(vertexIndex);
      if (mapping[root] < 0) {
        mapping[root] = totalComponents++;
      }
      componentId[vertexIndex] = mapping[root];
    }

    bridgeTree = new ArrayList[totalComponents];
    for (int componentIndex = 0; componentIndex < totalComponents; componentIndex++) {
      bridgeTree[componentIndex] = new ArrayList<>();
    }
    for (int edgeIndex = 0; edgeIndex < numberOfEdges; edgeIndex++) {
      if (bridgeFlags[edgeIndex]) {
        int compU = componentId[edgeEndpointU[edgeIndex]];
        int compV = componentId[edgeEndpointV[edgeIndex]];
        bridgeTree[compU].add(compV);
        bridgeTree[compV].add(compU);
      }
    }

    maxBinaryLog = 1;
    while ((1 << maxBinaryLog) <= totalComponents) {
      maxBinaryLog++;
    }
    ancestorTable = new int[maxBinaryLog][totalComponents];
    nodeDepth = new int[totalComponents];
    Arrays.fill(nodeDepth, -1);

    buildBridgeTree(componentId[targetCity]);

    for (int levelIndex = 1; levelIndex < maxBinaryLog; levelIndex++) {
      for (int nodeIndex = 0; nodeIndex < totalComponents; nodeIndex++) {
        int parent = ancestorTable[levelIndex - 1][nodeIndex];
        ancestorTable[levelIndex][nodeIndex] = parent < 0 ? -1 : ancestorTable[levelIndex - 1][parent];
      }
    }

    int queryCount = scanner.nextInt();
    StringBuilder resultBuilder = new StringBuilder();
    for (int queryIndex = 0; queryIndex < queryCount; queryIndex++) {
      int startA = scanner.nextInt() - 1;
      int startC = scanner.nextInt() - 1;
      int lcaNode = findLCA(componentId[startA], componentId[startC]);
      resultBuilder.append(nodeDepth[lcaNode]).append('\n');
    }
    System.out.print(resultBuilder);
  }

  static void findBridges() {
    int[] iteratorPosition = new int[numberOfVertices];
    int[] parentEdgeMap = new int[numberOfVertices];
    Arrays.fill(parentEdgeMap, -1);
    Deque<Integer> stack = new ArrayDeque<>();
    stack.push(0);

    while (!stack.isEmpty()) {
      int currentVertex = stack.peek();
      if (iteratorPosition[currentVertex] == 0) {
        discoveryTime[currentVertex] = timeCounter;
        lowLink[currentVertex] = timeCounter;
        timeCounter++;
      }
      if (iteratorPosition[currentVertex] < adjacencyList[currentVertex].size()) {
        Edge edge = adjacencyList[currentVertex].get(iteratorPosition[currentVertex]++);
        int neighborVertex = edge.to;
        int edgeId = edge.id;
        if (edgeId == parentEdgeMap[currentVertex]) continue;
        if (discoveryTime[neighborVertex] < 0) {
          parentEdgeMap[neighborVertex] = edgeId;
          stack.push(neighborVertex);
        } else {
          lowLink[currentVertex] = Math.min(lowLink[currentVertex], discoveryTime[neighborVertex]);
        }
      } else {
        stack.pop();
        int parentEdgeId = parentEdgeMap[currentVertex];
        if (parentEdgeId >= 0) {
          int parentVertex = edgeEndpointU[parentEdgeId] == currentVertex ?
                  edgeEndpointV[parentEdgeId] :
                  edgeEndpointU[parentEdgeId];
          lowLink[parentVertex] = Math.min(lowLink[parentVertex], lowLink[currentVertex]);
          if (lowLink[currentVertex] > discoveryTime[parentVertex]) {
            bridgeFlags[parentEdgeId] = true;
          }
        }
      }
    }
  }

  static void buildBridgeTree(int rootComponent) {
    Deque<Integer> queue = new ArrayDeque<>();
    nodeDepth[rootComponent] = 0;
    ancestorTable[0][rootComponent] = -1;
    queue.add(rootComponent);
    while (!queue.isEmpty()) {
      int currentComponent = queue.poll();
      for (int adjacentComponent : bridgeTree[currentComponent]) {
        if (adjacentComponent != ancestorTable[0][currentComponent]) {
          nodeDepth[adjacentComponent] = nodeDepth[currentComponent] + 1;
          ancestorTable[0][adjacentComponent] = currentComponent;
          queue.add(adjacentComponent);
        }
      }
    }
  }

  static int findLCA(int aComponent, int bComponent) {
    if (nodeDepth[aComponent] < nodeDepth[bComponent]) {
      int temp = aComponent;
      aComponent = bComponent;
      bComponent = temp;
    }
    int depthDifference = nodeDepth[aComponent] - nodeDepth[bComponent];
    for (int levelIndex = 0; levelIndex < maxBinaryLog; levelIndex++) {
      if (((depthDifference >> levelIndex) & 1) != 0) {
        aComponent = ancestorTable[levelIndex][aComponent];
      }
    }
    if (aComponent == bComponent) return aComponent;
    for (int levelIndex = maxBinaryLog - 1; levelIndex >= 0; levelIndex--) {
      if (ancestorTable[levelIndex][aComponent] != ancestorTable[levelIndex][bComponent]) {
        aComponent = ancestorTable[levelIndex][aComponent];
        bComponent = ancestorTable[levelIndex][bComponent];
      }
    }
    return ancestorTable[0][aComponent];
  }
}

class Edge {
  final int to;
  final int id;
  Edge(int to, int id) {
    this.to = to;
    this.id = id;
  }
}

class UnionFind {
  private final int[] parent;
  UnionFind(int size) {
    parent = new int[size];
    for (int idx = 0; idx < size; idx++) parent[idx] = idx;
  }
  int find(int vertex) {
    return parent[vertex] == vertex ? vertex : (parent[vertex] = find(parent[vertex]));
  }
  void union(int sourceVertex, int targetVertex) {
    sourceVertex = find(sourceVertex);
    targetVertex = find(targetVertex);
    if (sourceVertex != targetVertex) parent[targetVertex] = sourceVertex;
  }
}
