import java.util.Scanner;

public class Main {
  static Scanner in = new Scanner(System.in);

  public static void main(String[] args) {
    int n = in.nextInt();
    int[] arr = new int[n];
    for (int i = 0; i < n; i++) {
      arr[i] = in.nextInt();
    }
    int m = in.nextInt();
    if (m > 0) {
      int l = 0;
      int r = 0;
      Queue queue = new Queue();
      queue.add(arr[0]);
      for (int i = 0; i < m; i++) {
        String s = in.next();
        if (s.equals("R")) {
          r++;
          queue.add(arr[r]);
        } else {
          l++;
          queue.remove();
        }
        System.out.print(queue.max() + " ");
      }
    }
  }
}

class Stack {
  private int top;
  private int[][] elstack;
  final int inf = (int) -(10e9 + 1);

  public Stack() {
    top = -1;
    elstack = new int[10][2];
  }

  public void Realloc() {
    int[][] temp = new int[(elstack.length * 3) / 2][2];
    for (int i = 0; i < elstack.length; i++) {
      temp[i][0] = elstack[i][0];
      temp[i][1] = elstack[i][1];
    }
    elstack = temp;
  }

  public void push(int data) {
    if (top == elstack.length - 1) {
      Realloc();
    }
    int index = top + 1;
    elstack[index][0] = data;
    elstack[index][1] = Math.max(this.getMax_top(), data);
    top++;
  }

  public void pop() {
    if (this.isEmpty()) {
      throw new ArrayIndexOutOfBoundsException("Stack is empty");
    } else {
      top--;
    }
  }

  public int peek() {
    if (this.isEmpty()) {
      throw new ArrayIndexOutOfBoundsException("Stack is empty");
    }
    return elstack[top][0];
  }

  public boolean isEmpty() {
    return top == -1;
  }

  public int getMax_top() {
    if (isEmpty()) {
      return inf;
    }
    return elstack[top][1];
  }
}

class Queue {
  private Stack left;
  private Stack right;

  public Queue() {
    left = new Stack();
    right = new Stack();
  }

  public void add(int data) {
    right.push(data);
  }

  public void remove() {
    if (left.isEmpty()) {
      while (!right.isEmpty()) {
        left.push(right.peek());
        right.pop();
      }
    }
    left.pop();
  }

  public int first() {
    if (left.isEmpty()) {
      while (!right.isEmpty()) {
        left.push(right.peek());
        right.pop();
      }
    }
    return left.peek();
  }

  public int max() {
    if (left.isEmpty()) {
      while (!right.isEmpty()) {
        left.push(right.peek());
        right.pop();
      }
    }
    return Math.max(right.getMax_top(), left.getMax_top());
  }
}
