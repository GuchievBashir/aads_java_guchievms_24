import java.util.*;

public class Main {
  static Scanner sc = new Scanner(System.in);

  public static void main(String[] args) {
    String s = sc.next();
    int n = s.length();

    SuffixArray sa = new SuffixArray(s + s);

    List<Integer> cyclicOrder = new ArrayList<>();
    for (int i = 0; i < sa.sa.length; i++) {
      int pos = sa.sa[i];
      if (pos < n) {
        cyclicOrder.add(pos);
      }
    }

    char[] bwt = new char[n];
    for (int i = 0; i < n; i++) {
      int start = cyclicOrder.get(i);
      int idx = (start + n - 1) % n;
      bwt[i] = s.charAt(idx);
    }
    System.out.println(new String(bwt));
  }
}

class SuffixArray {
  public final int[] sa;
  public final int[] rank;

  public SuffixArray(String s) {
    int n = s.length();
    sa = new int[n];
    rank = new int[n];

    Integer[] order = new Integer[n];
    for (int i = 0; i < n; i++) {
      sa[i] = i;
      rank[i] = s.charAt(i);
      order[i] = i;
    }

    int[] tmpRank = new int[n];
    for (int k = 1; k < n; k <<= 1) {
      final int K = k;
      Arrays.sort(
          order,
          new Comparator<Integer>() {
            public int compare(Integer a, Integer b) {
              if (rank[a] != rank[b]) {
                return Integer.compare(rank[a], rank[b]);
              }
              int ra = (a + K < n) ? rank[a + K] : -1;
              int rb = (b + K < n) ? rank[b + K] : -1;
              return Integer.compare(ra, rb);
            }
          });

      tmpRank[order[0]] = 0;
      for (int i = 1; i < n; i++) {
        int a = order[i - 1];
        int b = order[i];
        tmpRank[b] = tmpRank[a];
        boolean diffRank = (rank[a] != rank[b]);
        boolean diffNext = ((a + K < n ? rank[a + K] : -1) != (b + K < n ? rank[b + K] : -1));
        if (diffRank || diffNext) {
          tmpRank[b]++;
        }
      }
      for (int i = 0; i < n; i++) {
        rank[i] = tmpRank[i];
      }
    }
    for (int i = 0; i < n; i++) {
      sa[i] = order[i];
    }
  }
}
