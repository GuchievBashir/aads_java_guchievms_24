import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int numberOfElements = scanner.nextInt();
        int numberOfQueries = scanner.nextInt();
        int[] array = readArray(scanner, numberOfElements);
        SegmentTree segmentTree = new SegmentTree(array);

        for (int i = 0; i < numberOfQueries; i++) {
            String queryType = scanner.next();
            if ("SET".equals(queryType)) {
                handleSetQuery(scanner, array, segmentTree);
            } else if ("GET".equals(queryType)) {
                handleGetQuery(scanner, segmentTree);
            }
        }
        scanner.close();
    }

    private static int[] readArray(Scanner scanner, int size) {
        int[] arr = new int[size];
        for(int i = 0; i < size; i++) {
            arr[i] = scanner.nextInt();
        }
        return arr;
    }

    private static void handleSetQuery(Scanner scanner, int[] array, SegmentTree segmentTree) {
        int position = scanner.nextInt() - 1;
        int newValue = scanner.nextInt();
        int oldValue = array[position];
        array[position] = newValue;
        segmentTree.update(position, oldValue, newValue);
    }

    private static void handleGetQuery(Scanner scanner, SegmentTree segmentTree) {
        int left = scanner.nextInt() - 1;
        int right = scanner.nextInt() - 1;
        int lowerBound = scanner.nextInt();
        int upperBound = scanner.nextInt();
        int count = segmentTree.query(left, right, lowerBound, upperBound);
        System.out.println(count);
    }
}

class SegmentTree {
    private final int size;
    private final ArrayList<Integer>[] tree;

    @SuppressWarnings("unchecked")
    public SegmentTree(int[] array) {
        int computedSize = 1;
        while (computedSize < array.length) computedSize <<= 1;
        size = computedSize;
        tree = (ArrayList<Integer>[]) new ArrayList[2 * size];
        for (int i = 0; i < 2 * size; i++) {
            tree[i] = new ArrayList<>();
        }
        for (int i = 0; i < array.length; i++) {
            tree[size + i].add(array[i]);
        }
        for (int i = size - 1; i >= 1; i--) {
            mergeNodes(i);
        }
    }

    private void mergeNodes(int node) {
        ArrayList<Integer> leftChild = tree[2 * node];
        ArrayList<Integer> rightChild = tree[2 * node + 1];
        ArrayList<Integer> merged = new ArrayList<>(leftChild.size() + rightChild.size());

        int leftIndex = 0;
        int rightIndex = 0;
        while (leftIndex < leftChild.size() && rightIndex < rightChild.size()) {
            if (leftChild.get(leftIndex) <= rightChild.get(rightIndex)) {
                merged.add(leftChild.get(leftIndex++));
            } else {
                merged.add(rightChild.get(rightIndex++));
            }
        }
        while (leftIndex < leftChild.size()) {
            merged.add(leftChild.get(leftIndex++));
        }
        while (rightIndex < rightChild.size()) {
            merged.add(rightChild.get(rightIndex++));
        }
        tree[node] = merged;
    }

    public void update(int position, int oldValue, int newValue) {
        int node = position + size;
        removeValue(tree[node], oldValue);
        insertValue(tree[node], newValue);

        node >>= 1;
        while (node >= 1) {
            removeValue(tree[node], oldValue);
            insertValue(tree[node], newValue);
            node >>= 1;
        }
    }

    private void removeValue(ArrayList<Integer> list, int value) {
        int index = Collections.binarySearch(list, value);
        if (index >= 0) {
            list.remove(index);
        }
    }

    private void insertValue(ArrayList<Integer> list, int value) {
        int insertPos = Collections.binarySearch(list, value);
        if (insertPos < 0) {
            insertPos = -insertPos - 1;
        }
        list.add(insertPos, value);
    }

    public int query(int left, int right, int lowerBound, int upperBound) {
        left += size;
        right += size;
        int result = 0;
        while (left <= right) {
            if ((left & 1) == 1) {
                result += countInRange(tree[left], lowerBound, upperBound);
                left++;
            }
            if ((right & 1) == 0) {
                result += countInRange(tree[right], lowerBound, upperBound);
                right--;
            }
            left >>= 1;
            right >>= 1;
        }
        return result;
    }

    private int countInRange(ArrayList<Integer> sortedList, int lower, int upper) {
        if (sortedList.isEmpty()) return 0;
        int leftIndex = lowerBound(sortedList, lower);
        int rightIndex = upperBound(sortedList, upper);
        return rightIndex - leftIndex;
    }

    private int lowerBound(ArrayList<Integer> sortedList, int key) {
        int left = 0, right = sortedList.size();
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (sortedList.get(mid) >= key) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }
        return left;
    }

    private int upperBound(ArrayList<Integer> sortedList, int key) {
        int left = 0, right = sortedList.size();
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (sortedList.get(mid) > key) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }
        return left;
    }
}
