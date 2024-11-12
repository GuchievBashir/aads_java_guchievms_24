import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    Scanner input = new Scanner(System.in);
    int n = input.nextInt(), k = input.nextInt();
    int[] coords = new int[n];
    for (int i = 0; i < n; i++) {
      coords[i] = input.nextInt();
    }
    long low = -1;
    long high = coords[coords.length - 1] - coords[0] + 1;
    while (low + 1 < high) {
      long mid = (low + high) / 2;
      if (condcheck(k, n, mid, coords)) {
        low = mid;
      } else {
        high = mid;
      }
    }
    System.out.println(low);
  }

  public static boolean condcheck(int k, int n, long l, int[] coords) {
    k--;
    int last_coord = coords[0];
    for (int i = 1; i < n; i++) {
      if ((coords[i] - last_coord) >= l) {
        k--;
        last_coord = coords[i];
      }
    }
    return (k <= 0);
  }
}
