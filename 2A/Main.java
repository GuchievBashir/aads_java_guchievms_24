import java.util.Scanner;

public class SparceTable {
  private static Scanner in = new Scanner(System.in);

  public static void main(String[] args) {
    int sizeArray = in.nextInt();
    int[] arr = new int[sizeArray];
    for (int i = 0; i < sizeArray; i++) {
      arr[i] = in.nextInt();
    }
    int numberOfMovement = in.nextInt();
    if (numberOfMovement > 0) {
      int left = 0;
      int right = 0;
      QueueWithMaximum<Integer> queueWithMaximum = new QueueWithMaximum<>();
      queueWithMaximum.add(arr[0]);
      for (int i = 0; i < numberOfMovement; i++) {
        String s = in.next();
        if (s.equals("R")) {
          right++;
          queueWithMaximum.add(arr[right]);
        } else {
          left++;
          queueWithMaximum.remove();
        }
        System.out.print(queueWithMaximum.max() + " ");
      }
    }
  }
}

class StackWithMaximum<T extends Comparable<T>> {
  private int top;
  private Object[] elementsInStack;
  private static final int INITIAL_CAPACITY = 10;

  public StackWithMaximum() {
    top = -1;
    elementsInStack = new Object[INITIAL_CAPACITY];
  }

  private void realloc() {
    Object[] temp = new Object[(elementsInStack.length * 3) / 2];
    System.arraycopy(elementsInStack, 0, temp, 0, elementsInStack.length);
    elementsInStack = temp;
  }

  public void push(T data) {
    if (top == elementsInStack.length - 1) {
      realloc();
    }
    T max = data;
    if (top >= 0) {
      T currentMax = getMax_top();
      if (currentMax.compareTo(max) > 0) {
        max = currentMax;
      }
    }
    top++;
    elementsInStack[top] = new Entry<>(data, max);
  }

  public void pop() {
    if (this.isEmpty()) {
      throw new IllegalStateException("Stack is empty");
    } else {
      top--;
    }
  }

  public T peek() {
    if (this.isEmpty()) {
      throw new IllegalStateException("Stack is empty");
    }
    Entry<T> entry = (Entry<T>) elementsInStack[top];
    return entry.data;
  }

  public boolean isEmpty() {
    return top == -1;
  }

  public T getMax_top() {
    if (isEmpty()) {
      return null;
    }
    Entry<T> entry = (Entry<T>) elementsInStack[top];
    return entry.max;
  }

  private static class Entry<T> {
    T data;
    T max;

    Entry(T data, T max) {
      this.data = data;
      this.max = max;
    }
  }
}

class QueueWithMaximum<T extends Comparable<T>> {
  private StackWithMaximum<T> left;
  private StackWithMaximum<T> right;

  public QueueWithMaximum() {
    left = new StackWithMaximum<>();
    right = new StackWithMaximum<>();
  }

  public void add(T data) {
    right.push(data);
  }

  public void remove() {
    if (left.isEmpty()) {
      while (!right.isEmpty()) {
        left.push(right.peek());
        right.pop();
      }
    }
    if (left.isEmpty()) {
      throw new IllegalStateException("Queue is empty");
    }
    left.pop();
  }

  public T first() {
    if (left.isEmpty()) {
      while (!right.isEmpty()) {
        left.push(right.peek());
        right.pop();
      }
    }
    if (left.isEmpty()) {
      throw new IllegalStateException("Queue is empty");
    }
    return left.peek();
  }

  public T max() {
    if (left.isEmpty() && right.isEmpty()) {
      throw new IllegalStateException("Queue is empty");
    }
    T leftMax = left.getMax_top();
    T rightMax = right.getMax_top();
    if (leftMax == null) return rightMax;
    if (rightMax == null) return leftMax;
    return leftMax.compareTo(rightMax) > 0 ? leftMax : rightMax;
  }
}


