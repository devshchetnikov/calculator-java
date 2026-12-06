import java.util.*;

public class Calculator {

    private static String formatDouble(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-9) {
            return Long.toString(Math.round(val));
        }
        return String.format(Locale.US, "%.4f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // --- Fraction ---
    private static class Fraction extends Number {
        private final long num;
        private final long denom;

        Fraction(long num, long denom) {
            if (denom == 0) throw new ArithmeticException("Division by zero");
            if (denom < 0) { num = -num; denom = -denom; }
            long g = gcd(Math.abs(num), denom);
            this.num = num / g;
            this.denom = denom / g;
        }

        private static Fraction of(long num, long denom) {
            return new Fraction(num, denom);
        }

        Fraction add(Fraction o) {
            return of(Math.addExact(Math.multiplyExact(num, o.denom), Math.multiplyExact(o.num, denom)),
                      Math.multiplyExact(denom, o.denom));
        }

        Fraction sub(Fraction o) {
            return of(Math.subtractExact(Math.multiplyExact(num, o.denom), Math.multiplyExact(o.num, denom)),
                      Math.multiplyExact(denom, o.denom));
        }

        Fraction mul(Fraction o) {
            return of(Math.multiplyExact(num, o.num), Math.multiplyExact(denom, o.denom));
        }

        Fraction div(Fraction o) {
            if (o.num == 0) throw new ArithmeticException("Division by zero");
            return of(Math.multiplyExact(num, o.denom), Math.multiplyExact(denom, o.num));
        }

        @Override public int intValue() { return (int) toDouble(); }
        @Override public long longValue() { return (long) toDouble(); }
        @Override public float floatValue() { return (float) toDouble(); }
        @Override public double doubleValue() { return toDouble(); }

        double toDouble() { return (double) num / (double) denom; }

        @Override
        public String toString() {
            if (denom == 1) return Long.toString(num);
            if (Math.abs(num) > denom) {
                long whole = num / denom;
                long rest = Math.abs(num % denom);
                return (num < 0 ? "-" : "") + Math.abs(whole) + " " + rest + "/" + denom;
            }
            return num + "/" + denom;
        }

        private static long gcd(long a, long b) {
            while (b != 0) { long t = b; b = a % b; a = t; }
            return a;
        }
    }

    // --- Complex ---
    private static class Complex {
        private final double re;
        private final double im;

        Complex(double re, double im) {
            this.re = re;
            this.im = im;
        }

        double modulus() { return Math.hypot(re, im); }
        double argument() { return Math.atan2(im, re); }
        double argumentDegrees() { return Math.toDegrees(argument()); }

        Complex add(Complex o) { return new Complex(re + o.re, im + o.im); }
        Complex sub(Complex o) { return new Complex(re - o.re, im - o.im); }
        Complex mul(Complex o) { return new Complex(re * o.re - im * o.im, re * o.im + im * o.re); }
        Complex div(Complex o) {
            double denom = o.re * o.re + o.im * o.im;
            if (denom < 1e-12) throw new ArithmeticException("Division by zero");
            return new Complex((re * o.re + im * o.im) / denom, (im * o.re - re * o.im) / denom);
        }

        Complex conjugate() { return new Complex(re, -im); }

        Complex pow(double exponent) {
            double r = Math.hypot(re, im);
            double theta = Math.atan2(im, re);
            double newR = Math.pow(r, exponent);
            return new Complex(newR * Math.cos(exponent * theta), newR * Math.sin(exponent * theta));
        }

        @Override
        public String toString() {
            if (Math.abs(re) <= 1e-9 && Math.abs(im) > 1e-9) {
                return String.format(Locale.US, "%.6f∠%.1f°", modulus(), argumentDegrees());
            }
            StringBuilder sb = new StringBuilder();
            if (Math.abs(re) > 1e-9) sb.append(formatDouble(re));
            if (Math.abs(im) > 1e-9) {
                if (sb.length() > 0 && im >= 0) sb.append("+");
                if (Math.abs(im - 1.0) < 1e-9) {
                    sb.append("i");
                } else if (Math.abs(im + 1.0) < 1e-9) {
                    sb.append("-i");
                } else {
                    sb.append(formatDouble(im)).append("i");
                }
            }
            if (sb.length() == 0) return "0";
            return sb.toString();
        }
    }

    // --- Vector ---
    private static class Vector {
        private final double[] v;
        private final int dim;

        Vector(double[] data) {
            if (data.length == 0) {
                throw new IllegalArgumentException("Vector dimension cannot be zero");
            }
            this.dim = data.length;
            this.v = data.clone();
        }

        int getDim() { return dim; }

        Vector add(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double[] res = new double[dim];
            for (int i = 0; i < dim; i++) res[i] = this.v[i] + o.v[i];
            return new Vector(res);
        }

        Vector sub(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double[] res = new double[dim];
            for (int i = 0; i < dim; i++) res[i] = this.v[i] - o.v[i];
            return new Vector(res);
        }

        Vector mul(double scalar) {
            double[] res = new double[dim];
            for (int i = 0; i < dim; i++) res[i] = this.v[i] * scalar;
            return new Vector(res);
        }

        double dot(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double sum = 0;
            for (int i = 0; i < dim; i++) sum += this.v[i] * o.v[i];
            return sum;
        }

        Vector cross(Vector o) {
            if (this.dim != 3 || o.dim != 3) {
                throw new IllegalArgumentException("Cross product is defined only for 3D vectors");
            }
            return new Vector(new double[]{
                this.v[1] * o.v[2] - this.v[2] * o.v[1],
                this.v[2] * o.v[0] - this.v[0] * o.v[2],
                this.v[0] * o.v[1] - this.v[1] * o.v[0]
            });
        }

        double norm() {
            double sum = 0;
            for (double val : v) sum += val * val;
            return Math.sqrt(sum);
        }

        Vector normalize() {
            double n = norm();
            if (n < 1e-12) throw new ArithmeticException("Cannot normalize a zero vector");
            return mul(1.0 / n);
        }

        double angle(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double n1 = this.norm();
            double n2 = o.norm();
            if (n1 < 1e-12 || n2 < 1e-12) {
                throw new ArithmeticException("Cannot compute angle with a zero vector");
            }
            double cos = this.dot(o) / (n1 * n2);
            cos = Math.max(-1.0, Math.min(1.0, cos));
            return Math.acos(cos);
        }

        double angleDegrees(Vector o) {
            return Math.toDegrees(angle(o));
        }

        boolean isOrthogonal(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            return Math.abs(this.dot(o)) < 1e-12;
        }

        Vector projectOnto(Vector o) {
            double denom = o.dot(o);
            if (Math.abs(denom) < 1e-12) {
                throw new ArithmeticException("Cannot project onto a zero vector");
            }
            double scale = this.dot(o) / denom;
            return o.mul(scale);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("(");
            for (int i = 0; i < dim; i++) {
                sb.append(formatDouble(v[i]));
                if (i < dim - 1) sb.append(", ");
            }
            sb.append(")");
            return sb.toString();
        }
    }

    // --- Matrix ---
    private static class Matrix {
        private final double[][] m;
        private final int rows;
        private final int cols;

        Matrix(double[][] data) {
            if (data == null || data.length == 0 || data[0].length == 0) {
                throw new IllegalArgumentException("Matrix dimensions cannot be zero");
            }
            this.rows = data.length;
            this.cols = data[0].length;
            this.m = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                if (data[i].length != cols) {
                    throw new IllegalArgumentException("All matrix rows must have the same length");
                }
                this.m[i] = data[i].clone();
            }
        }

        Matrix add(Matrix o) {
            if (this.rows != o.rows || this.cols != o.cols) {
                throw new IllegalArgumentException("Matrix dimensions must match for addition");
            }
            double[][] res = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    res[i][j] = this.m[i][j] + o.m[i][j];
                }
            }
            return new Matrix(res);
        }

        Matrix sub(Matrix o) {
            if (this.rows != o.rows || this.cols != o.cols) {
                throw new IllegalArgumentException("Matrix dimensions must match for subtraction");
            }
            double[][] res = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    res[i][j] = this.m[i][j] - o.m[i][j];
                }
            }
            return new Matrix(res);
        }

        Matrix mul(double scalar) {
            double[][] res = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    res[i][j] = this.m[i][j] * scalar;
                }
            }
            return new Matrix(res);
        }

        Matrix mul(Matrix o) {
            if (this.cols != o.rows) {
                throw new IllegalArgumentException("Invalid dimensions for matrix multiplication");
            }
            double[][] res = new double[this.rows][o.cols];
            for (int i = 0; i < this.rows; i++) {
                for (int j = 0; j < o.cols; j++) {
                    for (int k = 0; k < this.cols; k++) {
                        res[i][j] += this.m[i][k] * o.m[k][j];
                    }
                }
            }
            return new Matrix(res);
        }

        Matrix transpose() {
            double[][] res = new double[cols][rows];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    res[j][i] = this.m[i][j];
                }
            }
            return new Matrix(res);
        }

        double determinant() {
            if (rows != cols) {
                throw new IllegalArgumentException("Determinant is defined only for square matrices");
            }
            double[][] temp = new double[rows][cols];
            for (int i = 0; i < rows; i++) temp[i] = this.m[i].clone();
            double det = 1.0;
            for (int i = 0; i < rows; i++) {
                int pivot = i;
                for (int j = i + 1; j < rows; j++) {
                    if (Math.abs(temp[j][i]) > Math.abs(temp[pivot][i])) {
                        pivot = j;
                    }
                }
                if (Math.abs(temp[pivot][i]) < 1e-12) return 0.0;
                if (pivot != i) {
                    double[] swap = temp[i];
                    temp[i] = temp[pivot];
                    temp[pivot] = swap;
                    det = -det;
                }
                det *= temp[i][i];
                for (int j = i + 1; j < rows; j++) {
                    double factor = temp[j][i] / temp[i][i];
                    for (int k = i + 1; k < cols; k++) {
                        temp[j][k] -= factor * temp[i][k];
                    }
                }
            }
            return det;
        }

        // --- New: inverse via Gauss-Jordan on the augmented matrix ---
        Matrix inverse() {
            if (rows != cols) {
                throw new IllegalArgumentException("Inverse is defined only for square matrices");
            }
            double[][] a = new double[rows][cols];
            for (int i = 0; i < rows; i++) a[i] = this.m[i].clone();
            double[][] inv = new double[rows][rows];
            for (int i = 0; i < rows; i++) inv[i][i] = 1.0;

            for (int col = 0; col < rows; col++) {
                int pivot = col;
                for (int r = col + 1; r < rows; r++) {
                    if (Math.abs(a[r][col]) > Math.abs(a[pivot][col])) pivot = r;
                }
                if (Math.abs(a[pivot][col]) < 1e-12) {
                    throw new ArithmeticException("Matrix is singular and cannot be inverted");
                }
                if (pivot != col) {
                    double[] tmp = a[col]; a[col] = a[pivot]; a[pivot] = tmp;
                    double[] tmpI = inv[col]; inv[col] = inv[pivot]; inv[pivot] = tmpI;
                }
                double div = a[col][col];
                for (int j = 0; j < cols; j++) a[col][j] /= div;
                for (int j = 0; j < rows; j++) inv[col][j] /= div;

                for (int r = 0; r < rows; r++) {
                    if (r == col) continue;
                    double factor = a[r][col];
                    for (int j = 0; j < cols; j++) a[r][j] -= factor * a[col][j];
                    for (int j = 0; j < rows; j++) inv[r][j] -= factor * inv[col][j];
                }
            }
            return new Matrix(inv);
        }

        // --- New: integer power (non-negative exponent) ---
        Matrix pow(int exponent) {
            if (rows != cols) {
                throw new IllegalArgumentException("Power is defined only for square matrices");
            }
            if (exponent < 0) {
                throw new IllegalArgumentException("Negative exponent: use inverse() for ^-1");
            }
            Matrix result = identity(rows);
            Matrix base = this;
            int e = exponent;
            while (e > 0) {
                if ((e & 1) == 1) result = result.mul(base);
                base = base.mul(base);
                e >>= 1;
            }
            return result;
        }

        private static Matrix identity(int n) {
            double[][] d = new double[n][n];
            for (int i = 0; i < n; i++) d[i][i] = 1.0;
            return new Matrix(d);
        }

        // --- New: approximate equality (tolerance) ---
        boolean approxEquals(Matrix o, double eps) {
            if (this.rows != o.rows || this.cols != o.cols) return false;
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (Math.abs(this.m[i][j] - o.m[i][j]) > eps) return false;
                }
            }
            return true;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < rows; i++) {
                sb.append("[");
                for (int j = 0; j < cols; j++) {
                    sb.append(formatDouble(m[i][j]));
                    if (j < cols - 1) sb.append(", ");
                }
                sb.append("]");
                if (i < rows - 1) sb.append("\n");
            }
            return sb.toString();
        }
    }

    // --- Main ---
    public static void main(String[] args) {
        System.out.println("=== Fractions ===");
        Fraction f1 = new Fraction(3, 4);
        Fraction f2 = new Fraction(5, 6);
        System.out.println(f1 + " + " + f2 + " = " + f1.add(f2));

        System.out.println("\n=== Complex Numbers ===");
        Complex c1 = new Complex(3, 4);
        Complex c2 = new Complex(1, -2);
        System.out.println("(" + c1 + ") * (" + c2 + ") = " + c1.mul(c2));

        System.out.println("\n=== Vectors ===");
        Vector v1 = new Vector(new double[]{1, 2, 3});
        Vector v2 = new Vector(new double[]{4, 5, 6});
        System.out.println("Cross product: " + v1.cross(v2));
        System.out.println("Angle (deg): " + formatDouble(v1.angleDegrees(v2)));

        System.out.println("\n=== Matrices ===");
        Matrix m1 = new Matrix(new double[][]{{1, 2}, {3, 4}});
        Matrix m2 = new Matrix(new double[][]{{2, 0}, {1, 2}});
        System.out.println("m1 * m2:\n" + m1.mul(m2));
        System.out.println("det(m1) = " + formatDouble(m1.determinant()));

        System.out.println("\n=== New: inverse, power, equality ===");
        Matrix inv = m1.inverse();
        System.out.println("m1^-1:\n" + inv);
        System.out.println("m1 * m1^-1 ≈ I: " + m1.mul(inv).approxEquals(Matrix.identity(2), 1e-9));

        Matrix sq = m1.pow(2);
        System.out.println("m1^2:\n" + sq);
        System.out.println("m1^2 == m1*m1: " + sq.approxEquals(m1.mul(m1), 1e-12));
    }
}
