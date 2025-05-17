import java.util.*;

public class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    int personCount = scanner.nextInt();
    int trustCount = scanner.nextInt();

    long totalMacs = 0;
    long[] initialLoad = new long[personCount];
    for (int index = 0; index < personCount; index++) {
      initialLoad[index] = scanner.nextLong();
      totalMacs += initialLoad[index];
    }

    List<int[]> trustPairs = new ArrayList<>();
    for (int index = 0; index < trustCount; index++) {
      int fromPerson = scanner.nextInt() - 1;
      int toPerson = scanner.nextInt() - 1;
      trustPairs.add(new int[]{fromPerson, toPerson});
    }

    int sourceNode = 0;
    int sinkNode = personCount + 1;
    long answer = findMinimalMaxLoad(sourceNode, sinkNode, initialLoad, trustPairs, totalMacs);
    System.out.println(answer);
  }

  private static long findMinimalMaxLoad(int source, int sink, long[] loads, List<int[]> trustPairs, long totalMacs) {
    long low = 0, high = totalMacs;
    while (low < high) {
      long mid = (low + high) / 2;
      FlowNetwork network = buildFlowNetwork(source, sink, loads, trustPairs, totalMacs, mid);
      long maxFlow = network.computeMaxFlow(source, sink);
      if (maxFlow == totalMacs) {
        high = mid;
      } else {
        low = mid + 1;
      }
    }
    return low;
  }

  private static FlowNetwork buildFlowNetwork(int source, int sink, long[] loads, List<int[]> trustPairs, long infiniteCapacity, long limit) {
    int totalNodes = sink + 1;
    FlowNetwork network = new FlowNetwork(totalNodes);
    for (int i = 0; i < loads.length; i++) {
      network.addEdge(source, i + 1, loads[i]);
    }
    for (int[] pair : trustPairs) {
      int from = pair[0] + 1;
      int to = pair[1] + 1;
      network.addEdge(from, to, infiniteCapacity);
    }
    for (int i = 0; i < loads.length; i++) {
      network.addEdge(i + 1, sink, limit);
    }
    return network;
  }
}

class FlowNetwork {
  private final List<List<Edge>> adjacencyList;
  private final int[] level;
  private final int[] nextEdgeIndex;

  FlowNetwork(int nodeCount) {
    adjacencyList = new ArrayList<>(nodeCount);
    for (int i = 0; i < nodeCount; i++) adjacencyList.add(new ArrayList<>());
    level = new int[nodeCount];
    nextEdgeIndex = new int[nodeCount];
  }

  void addEdge(int from, int to, long capacity) {
    adjacencyList.get(from).add(new Edge(to, adjacencyList.get(to).size(), capacity));
    adjacencyList.get(to).add(new Edge(from, adjacencyList.get(from).size() - 1, 0));
  }

  long computeMaxFlow(int source, int sink) {
    long flow = 0;
    while (buildLevelGraph(source, sink)) {
      Arrays.fill(nextEdgeIndex, 0);
      long pushed;
      while ((pushed = sendFlow(source, sink, Long.MAX_VALUE)) > 0) flow += pushed;
    }
    return flow;
  }

  private boolean buildLevelGraph(int source, int sink) {
    Arrays.fill(level, -1);
    Queue<Integer> queue = new ArrayDeque<>();
    level[source] = 0;
    queue.add(source);
    while (!queue.isEmpty()) {
      int current = queue.poll();
      for (Edge edge : adjacencyList.get(current)) {
        if (level[edge.to] < 0 && edge.capacity > 0) {
          level[edge.to] = level[current] + 1;
          queue.add(edge.to);
        }
      }
    }
    return level[sink] >= 0;
  }

  private long sendFlow(int current, int sink, long limit) {
    if (current == sink) return limit;
    for (int i = nextEdgeIndex[current]; i < adjacencyList.get(current).size(); i++) {
      Edge edge = adjacencyList.get(current).get(i);
      if (edge.capacity > 0 && level[edge.to] == level[current] + 1) {
        long pushed = sendFlow(edge.to, sink, Math.min(limit, edge.capacity));
        if (pushed > 0) {
          edge.capacity -= pushed;
          adjacencyList.get(edge.to).get(edge.reverseIndex).capacity += pushed;
          return pushed;
        }
      }
      nextEdgeIndex[current]++;
    }
    return 0;
  }
}

class Edge {
  final int to;
  final int reverseIndex;
  long capacity;

  Edge(int to, int reverseIndex, long capacity) {
    this.to = to;
    this.reverseIndex = reverseIndex;
    this.capacity = capacity;
  }
}
