import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {
  static Scanner sc = new Scanner(System.in);

  public static void main(String[] args) {
    int n = sc.nextInt();
    String[] words = new String[n];
    Map<String, Integer> wordsMap = new HashMap<>();

    for (int i = 0; i < n; i++) {
      String word = sc.next();
      words[i] = word;
      wordsMap.put(word, i);
    }

    Set<List<Integer>> resultPairs = new HashSet<>();

    for (int i = 0; i < n; i++) {
      String currentWord = words[i];

      for (int k = 0; k <= currentWord.length(); k++) {
        String prefix = currentWord.substring(0, k);
        String suffix = currentWord.substring(k);

        if (isPalindrome(suffix)) {
          String reversedPrefix = new StringBuilder(prefix).reverse().toString();
          Integer j = wordsMap.get(reversedPrefix);
          if (j != null && j != i) {
            resultPairs.add(List.of(i + 1, j + 1));
          }
        }

        if (isPalindrome(prefix)) {
          String reversedSuffix = new StringBuilder(suffix).reverse().toString();
          Integer j = wordsMap.get(reversedSuffix);
          if (j != null && j != i) {
            resultPairs.add(List.of(j + 1, i + 1));
          }
        }
      }
    }

    System.out.println(resultPairs.size());
    for (List<Integer> pair : resultPairs) {
      System.out.println(pair.get(0) + " " + pair.get(1));
    }
  }

  private static boolean isPalindrome(String s) {
    int left = 0;
    int right = s.length() - 1;
    while (left < right) {
      if (s.charAt(left) != s.charAt(right)) {
        return false;
      }
      left++;
      right--;
    }
    return true;
  }
}
