import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    Scanner input = new Scanner(System.in);
    int countOfStalls = input.nextInt();
    int countThestral = input.nextInt();
    int[] coords = new int[countOfStalls];
    for (int i = 0; i < countOfStalls; i++) {
      coords[i] = input.nextInt();
    }
    long low = -1;
    long high = coords[coords.length - 1] - coords[0] + 1;
    while (low + 1 < high) {
      long mid = (low + high) / 2;
      if (condcheckAllThestralsByStalls(countThestral, countOfStalls, mid, coords)) {
        low = mid;
      } else {
        high = mid;
      }
    }
    System.out.println(low);
  }

  private static boolean condcheckAllThestralsByStalls(int countThestral, int countOfStalls, long minDistance, int[] coords) {
    countThestral--;
    int last_coord = coords[0];
    for (int i = 1; i < countOfStalls; i++) {
      if ((coords[i] - last_coord) >= minDistance) {
        countThestral--;
        last_coord = coords[i];
      }
    }
    return (countThestral <= 0);
  }
}
