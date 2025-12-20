import java.util.*;

public class Main {
  static final Scanner scanner = new Scanner(System.in);

  public static void main(String[] args) {
    int degA = scanner.nextInt();
    int[] coefA = new int[degA + 1];
    for (int i = 0; i <= degA; i++) {
      coefA[i] = scanner.nextInt();
    }

    int degB = scanner.nextInt();
    int[] coefB = new int[degB + 1];
    for (int i = 0; i <= degB; i++) {
      coefB[i] = scanner.nextInt();
    }

    int[] product = PolynomialUtils.multiply(coefA, coefB);

    System.out.print(product.length - 1);
    for (int x : product) {
      System.out.print(" " + x);
    }
    System.out.println();
  }
}

class Complex {
  final double re, im;

  Complex(double real, double imag) {
    this.re = real;
    this.im = imag;
  }

  Complex add(Complex other) {
    return new Complex(this.re + other.re, this.im + other.im);
  }

  Complex sub(Complex other) {
    return new Complex(this.re - other.re, this.im - other.im);
  }

  Complex mul(Complex other) {
    return new Complex(
        this.re * other.re - this.im * other.im, this.re * other.im + this.im * other.re);
  }

  Complex scale(double factor) {
    return new Complex(this.re * factor, this.im * factor);
  }
}

class PolynomialUtils {

  static void fft(Complex[] a, boolean invert) {
    int n = a.length;
    for (int i = 1, j = 0; i < n; i++) {
      int bit = n >> 1;
      while (j >= bit) {
        j -= bit;
        bit >>= 1;
      }
      j += bit;
      if (i < j) {
        Complex tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
      }
    }
    for (int len = 2; len <= n; len <<= 1) {
      double angle = 2 * Math.PI / len * (invert ? -1 : 1);
      Complex wLen = new Complex(Math.cos(angle), Math.sin(angle));
      for (int i = 0; i < n; i += len) {
        Complex w = new Complex(1, 0);
        for (int j = 0; j < len / 2; j++) {
          Complex u = a[i + j];
          Complex v = a[i + j + len / 2].mul(w);
          a[i + j] = u.add(v);
          a[i + j + len / 2] = u.sub(v);
          w = w.mul(wLen);
        }
      }
    }
    if (invert) {
      for (int i = 0; i < n; i++) {
        a[i] = a[i].scale(1.0 / n);
      }
    }
  }

  static int[] multiply(int[] a, int[] b) {
    int need = a.length + b.length - 1;
    int size = 1;
    while (size < need) {
      size <<= 1;
    }

    Complex[] fa = new Complex[size];
    Complex[] fb = new Complex[size];

    for (int i = 0; i < size; i++) {
      if (i < a.length) {
        fa[i] = new Complex(a[i], 0);
      } else {
        fa[i] = new Complex(0, 0);
      }
      if (i < b.length) {
        fb[i] = new Complex(b[i], 0);
      } else {
        fb[i] = new Complex(0, 0);
      }
    }
    fft(fa, false);
    fft(fb, false);

    for (int i = 0; i < size; i++) {
      fa[i] = fa[i].mul(fb[i]);
    }

    fft(fa, true);

    int[] result = new int[need];
    for (int i = 0; i < need; i++) {
      result[i] = (int) Math.round(fa[i].re);
    }
    return result;
  }
}
