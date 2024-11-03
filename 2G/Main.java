import java.util.ArrayDeque;
import java.util.Scanner;

public class Main {
  public static Scanner in = new Scanner(System.in);

  public static void main(String[] args) {
    int n = in.nextInt();
    long[] arr = new long[n];
    for (int i = 0; i < n; i++) {
      arr[i] = in.nextLong();
    }

    RadixSort.radix_sort(arr);

    for (int i = 0; i < arr.length; i++) {
      System.out.println(arr[i]);
    }
  }
}

class RadixSort {

  public static void radix_sort(long[] arr) {
    ArrayDeque<Long>[] q = new ArrayDeque[1024];
    for (int i = 0; i < q.length; i++) {
      q[i] = new ArrayDeque<>();
    }

    for (int k = 0; k < 8; k++) {
      for (int i = 0; i < arr.length; i++) {
        int b = (int) ((arr[i] >> (8 * k)) & 1023);
        q[b].addLast(arr[i]);
      }

      int j = 0;
      for (ArrayDeque<Long> qi : q) {
        while (!qi.isEmpty()) {
          arr[j] = qi.removeFirst();
          ++j;
        }
      }
    }
  }
}
