import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.StringTokenizer;

public class Main {
  public static void main(String[] args) throws IOException {
    BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    StringTokenizer stInput = new StringTokenizer(br.readLine());
    int N = Integer.parseInt(stInput.nextToken());
    int M = Integer.parseInt(stInput.nextToken());
    int[] A = new int[N];
    stInput = new StringTokenizer(br.readLine());
    for (int i = 0; i < N; i++) {
      A[i] = Integer.parseInt(stInput.nextToken());
    }
    SegmentTree segmentTree = new SegmentTree(A);
    StringBuilder sb = new StringBuilder();
    for (int q = 0; q < M; q++) {
      stInput = new StringTokenizer(br.readLine());
      String type = stInput.nextToken();
      if (type.equals("SET")) {
        int pos = Integer.parseInt(stInput.nextToken()) - 1;
        int newVal = Integer.parseInt(stInput.nextToken());
        int oldVal = A[pos];
        A[pos] = newVal;
        segmentTree.update(pos, oldVal, newVal);
      } else if (type.equals("GET")) {
        int l = Integer.parseInt(stInput.nextToken()) - 1;
        int r = Integer.parseInt(stInput.nextToken()) - 1;
        int x = Integer.parseInt(stInput.nextToken());
        int y = Integer.parseInt(stInput.nextToken());
        int count = segmentTree.query(l, r, x, y);
        sb.append(count).append("\n");
      }
    }
    System.out.print(sb.toString());
  }
}

class SegmentTree {
  int size;
  ArrayList<Integer>[] tree;

  public SegmentTree(int[] A) {
    size = 1;
    while (size < A.length) size <<= 1;
    tree = new ArrayList[2 * size];
    for (int i = 0; i < 2 * size; i++) {
      tree[i] = new ArrayList<>();
    }
    for (int i = 0; i < A.length; i++) {
      tree[size + i].add(A[i]);
    }
    for (int i = size - 1; i >= 1; i--) {
      mergeNodes(i);
    }
  }

  private void mergeNodes(int node) {
    ArrayList<Integer> left = tree[2 * node];
    ArrayList<Integer> right = tree[2 * node + 1];
    tree[node] = new ArrayList<>(left.size() + right.size());
    int i = 0, j = 0;
    while (i < left.size() && j < right.size()) {
      if (left.get(i) <= right.get(j)) {
        tree[node].add(left.get(i++));
      } else {
        tree[node].add(right.get(j++));
      }
    }
    while (i < left.size()) {
      tree[node].add(left.get(i++));
    }
    while (j < right.size()) {
      tree[node].add(right.get(j++));
    }
  }

  public void update(int pos, int oldVal, int newVal) {
    pos += size;
    int index = Collections.binarySearch(tree[pos], oldVal);
    if (index >= 0) {
      tree[pos].remove(index);
    }
    int insertPos = Collections.binarySearch(tree[pos], newVal);
    if (insertPos < 0) insertPos = -insertPos - 1;
    tree[pos].add(insertPos, newVal);
    pos >>= 1;
    while (pos >= 1) {
      index = Collections.binarySearch(tree[pos], oldVal);
      if (index >= 0) {
        tree[pos].remove(index);
      }
      insertPos = Collections.binarySearch(tree[pos], newVal);
      if (insertPos < 0) insertPos = -insertPos - 1;
      tree[pos].add(insertPos, newVal);
      pos >>= 1;
    }
  }

  public int query(int l, int r, int x, int y) {
    l += size;
    r += size;
    int res = 0;
    while (l <= r) {
      if ((l % 2) == 1) {
        res += count(tree[l], x, y);
        l++;
      }
      if ((r % 2) == 0) {
        res += count(tree[r], x, y);
        r--;
      }
      l >>= 1;
      r >>= 1;
    }
    return res;
  }

  private int count(ArrayList<Integer> arr, int x, int y) {
    if (arr.isEmpty()) return 0;
    int left = lowerBound(arr, x);
    int right = upperBound(arr, y);
    return right - left;
  }

  private int lowerBound(ArrayList<Integer> arr, int key) {
    int l = 0, r = arr.size();
    while (l < r) {
      int m = l + (r - l) / 2;
      if (arr.get(m) >= key) {
        r = m;
      } else {
        l = m + 1;
      }
    }
    return l;
  }

  private int upperBound(ArrayList<Integer> arr, int key) {
    int l = 0, r = arr.size();
    while (l < r) {
      int m = l + (r - l) / 2;
      if (arr.get(m) > key) {
        r = m;
      } else {
        l = m + 1;
      }
    }
    return l;
  }
}
