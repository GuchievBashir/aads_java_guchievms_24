import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

public class Main {
  public static void main(String[] args) throws IOException {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    StringTokenizer st = new StringTokenizer(br.readLine());
    int vertices = Integer.parseInt(st.nextToken());
    int edges = Integer.parseInt(st.nextToken());

    Graph graph = new DirectedGraph(vertices);
    for (int i = 0; i < edges; i++) {
      st = new StringTokenizer(br.readLine());
      int from = Integer.parseInt(st.nextToken()) - 1;
      int to = Integer.parseInt(st.nextToken()) - 1;
      graph.addEdge(from, to);
    }

    int[] components = KosarajuSCC.computeSCC(graph);
    int maxComponent = Arrays.stream(components).max().orElse(0);
    System.out.println(maxComponent);
    for (int comp : components) {
      System.out.print(comp + " ");
    }
  }
}

interface Graph {
  int countVertices();

  List<Integer> getNeighbors(int vertex);

  void addEdge(int from, int to);

  Graph getTranspose();
}

class DirectedGraph implements Graph {
  private final int vertices;
  private final List<List<Integer>> adjacencyList;

  public DirectedGraph(int vertices) {
    this.vertices = vertices;
    adjacencyList = new ArrayList<>();
    for (int i = 0; i < vertices; i++) {
      adjacencyList.add(new ArrayList<>());
    }
  }

  @Override
  public int countVertices() {
    return vertices;
  }

  @Override
  public List<Integer> getNeighbors(int vertex) {
    return adjacencyList.get(vertex);
  }

  @Override
  public void addEdge(int from, int to) {
    adjacencyList.get(from).add(to);
  }

  @Override
  public Graph getTranspose() {
    DirectedGraph transposed = new DirectedGraph(vertices);
    for (int i = 0; i < vertices; i++) {
      for (int neighbor : adjacencyList.get(i)) {
        transposed.addEdge(neighbor, i);
      }
    }
    return transposed;
  }
}

interface DfsVisitor {
  void onVertexEnter(int vertex);

  void onVertexExit(int vertex);
}

class DFSTraversal {
  private static class StackFrame {
    int vertex;
    int index;

    StackFrame(int vertex, int index) {
      this.vertex = vertex;
      this.index = index;
    }
  }

  public static void dfs(Graph graph, int start, boolean[] visited, DfsVisitor visitor) {
    Stack<StackFrame> stack = new Stack<>();
    visited[start] = true;
    visitor.onVertexEnter(start);
    stack.push(new StackFrame(start, 0));
    while (!stack.isEmpty()) {
      StackFrame frame = stack.peek();
      List<Integer> neighbors = graph.getNeighbors(frame.vertex);
      if (frame.index < neighbors.size()) {
        int neighbor = neighbors.get(frame.index);
        frame.index++;
        if (!visited[neighbor]) {
          visited[neighbor] = true;
          visitor.onVertexEnter(neighbor);
          stack.push(new StackFrame(neighbor, 0));
        }
      } else {
        visitor.onVertexExit(frame.vertex);
        stack.pop();
      }
    }
  }
}

class KosarajuSCC {
  public static int[] computeSCC(Graph graph) {
    int n = graph.countVertices();
    boolean[] visited = new boolean[n];
    List<Integer> finishOrder = new ArrayList<>();
    for (int i = 0; i < n; i++) {
      if (!visited[i]) {
        DFSTraversal.dfs(
                graph,
                i,
                visited,
                new DfsVisitor() {
                  @Override
                  public void onVertexEnter(int vertex) {}

                  @Override
                  public void onVertexExit(int vertex) {
                    finishOrder.add(vertex);
                  }
                });
      }
    }
    Graph transposed = graph.getTranspose();
    Arrays.fill(visited, false);
    int[] component = new int[n];
    int componentId = 0;
    Collections.reverse(finishOrder);
    for (int vertex : finishOrder) {
      if (!visited[vertex]) {
        componentId++;
        markComponent(transposed, vertex, visited, component, componentId);
      }
    }
    return component;
  }

  private static void markComponent(
          Graph graph, int start, boolean[] visited, int[] component, int componentId) {
    Stack<Integer> stack = new Stack<>();
    stack.push(start);
    visited[start] = true;
    while (!stack.isEmpty()) {
      int vertex = stack.pop();
      component[vertex] = componentId;
      for (int neighbor : graph.getNeighbors(vertex)) {
        if (!visited[neighbor]) {
          visited[neighbor] = true;
          stack.push(neighbor);
        }
      }
    }
  }
}
