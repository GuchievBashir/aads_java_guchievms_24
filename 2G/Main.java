import java.util.ArrayDeque;
import java.util.Scanner;

public class Main {
  private static Scanner in = new Scanner(System.in);

  public static void main(String[] args) {
    int countOfNumbers = in.nextInt();
    long[] arr = new long[countOfNumbers];
    for (int i = 0; i < countOfNumbers; i++) {
      arr[i] = in.nextLong();
    }

    RadixSort.radixSort(arr);

    for (int i = 0; i < arr.length; i++) {
      System.out.println(arr[i]);
    }
  }
}

class RadixSort {

  public static void radixSort(long[] array) {
    ArrayDeque<Long>[] buckets = new ArrayDeque[1024];
    for (int bucketIndex = 0; bucketIndex < buckets.length; bucketIndex++) {
      buckets[bucketIndex] = new ArrayDeque<>();
    }

    for (int bytePosition = 0; bytePosition < 8; bytePosition++) {
      for (int arrayIndex = 0; arrayIndex < array.length; arrayIndex++) {
        int bucketNumber = (int) ((array[arrayIndex] >> (8 * bytePosition)) & 1023);
        buckets[bucketNumber].addLast(array[arrayIndex]);
      }

      int arrayPosition = 0;
      for (ArrayDeque<Long> bucket : buckets) {
        while (!bucket.isEmpty()) {
          array[arrayPosition] = bucket.removeFirst();
          ++arrayPosition;
        }
      }
    }
  }
}

