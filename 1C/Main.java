import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    Scanner input = new Scanner(System.in);
    int numberOfIntervals = input.nextInt();
    int numberOfQueries;
    int[][] inter = new int[numberOfIntervals][3];
    for (int i = 0; i < numberOfIntervals; i++) {
      inter[i][0] = input.nextInt();
      inter[i][1] = input.nextInt();
      inter[i][2] = input.nextInt();
    }
    long[] dist = new long[inter[numberOfIntervals - 1][1] + 1];
    dist[0] = 0;
    long speed = inter[0][2];
    int indsp = 0;
    findDistance(inter, dist, speed, numberOfIntervals);
    numberOfQueries = input.nextInt();
    for (int i = 0; i < numberOfQueries; i++) {
      long number = input.nextLong();
      System.out.println(binarySearch(dist, number));
    }
  }

  private static void findDistance(int[][] inter, long[] dist, long speed, int n) {
    int indsp = 0;
    for (int i = 1; i < inter[n - 1][1] + 1; i++) {
      dist[i] = dist[i - 1] + speed;
      if (i == inter[indsp][1]) {
        indsp += 1;
      }
      if (indsp != n) {
        speed += inter[indsp][2];
      }
    }
  }

  private static int binarySearch(long[] arr, long key) {
    int low = -1;
    int high = arr.length;
    while (low + 1 < high) {
      int mid = (low + high) / 2;
      if (arr[mid] > key) {
        high = mid;
      } else if (arr[mid] < key) {
        low = mid;
      } else {
        return mid;
      }
    }
    return high;
  }
}
