import java.util.Scanner;

public class Main {
  private static Scanner in = new Scanner(System.in);

  public static void main(String[] args) {
    int countOfNumbers = in.nextInt();
    int numberOfOrderStatistic = in.nextInt();
    int[] arr = new int[countOfNumbers];
    for (int i = 0; i < 2; i++) {
      arr[i] = in.nextInt();
    }
    generateSequence(arr, countOfNumbers);

    System.out.print(QuickSortWithKStatistic.findKthOrderStatistic(arr, numberOfOrderStatistic - 1));
  }

  private static void generateSequence(int[] arr, int countOfNumbers) {
    for (int i = 2; i < countOfNumbers; i++) {
      arr[i] = (arr[i - 1] * 123 + arr[i - 2] * 45) % ((int) (Math.pow(10, 7)) + 4321);
    }
  }
}

class QuickSortWithKStatistic {

  public static int findKthOrderStatistic(int[] arr, int k) {
    return quickSelect(arr, 0, arr.length - 1, k);
  }

  private static int quickSelect(int[] arr, int low, int high, int k) {
    if (low == high) {
      return arr[low];
    }

    int pivotIndex = partition(arr, low, high);

    if (pivotIndex == k) {
      return arr[pivotIndex];
    } else if (pivotIndex > k) {
      return quickSelect(arr, low, pivotIndex - 1, k);
    } else {
      return quickSelect(arr, pivotIndex + 1, high, k);
    }
  }

  private static int partition(int[] arr, int low, int high) {
    int pivot = arr[high];
    int i = low - 1;

    for (int j = low; j < high; j++) {
      if (arr[j] <= pivot) {
        i++;
        swap(arr, i, j);
      }
    }

    swap(arr, i + 1, high);
    return i + 1;
  }

  private static void swap(int[] arr, int i, int j) {
    int temp = arr[i];
    arr[i] = arr[j];
    arr[j] = temp;
  }
}
