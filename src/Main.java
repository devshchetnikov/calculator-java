import java.util.*;

public class Calculator {

    private static String formatDouble(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-9) {
            return Long.toString(Math.round(val));
        }
        return String.format(Locale.US, "%.4f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // --- Fraction ---
    private static class Fraction extends Number implements Comparable<Fraction> {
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

        Fraction reciprocal() {
            if (num == 0) throw new ArithmeticException("Zero has no reciprocal");
            return of(denom, num);
        }

        Fraction abs() {
            return of(Math.abs(num), denom);
        }

        Fraction pow(int exponent) {
            if (exponent == 0) return of(1, 1);
            if (exponent < 0) return reciprocal().pow(-exponent);
            long resNum = 1;
            long resDenom = 1;
            for (int i = 0; i < exponent; i++) {
                resNum = Math.multiplyExact(resNum, num);
                resDenom = Math.multiplyExact(resDenom, denom);
            }
            return of(resNum, resDenom);
        }

        @Override
        public int compareTo(Fraction o) {
            long lhs = Math.multiplyExact(this.num, o.denom);
            long rhs = Math.multiplyExact(o.num, this.denom);
            return Long.compare(lhs, rhs);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Fraction)) return false;
            Fraction o = (Fraction) obj;
            return this.num == o.num && this.denom == o.denom;
        }

        @Override
        public int hashCode() {
            return Objects.hash(num, denom);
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

        Complex sqrt() {
            return pow(0.5);
        }

        Complex exp() {
            double expRe = Math.exp(re);
            return new Complex(expRe * Math.cos(im), expRe * Math.sin(im));
        }

        // Новое: главное значение натурального логарифма ln(z) = ln(|z|) + i*arg(z)
        Complex ln() {
            double mod = modulus();
            if (mod < 1e-12) throw new ArithmeticException("Logarithm is undefined for zero");
            return new Complex(Math.log(mod), argument());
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

        double distance(Vector o) {
            return this.sub(o).norm();
        }

        Vector normalize() {
            double n = norm();
            if (n < 1e-12) throw new ArithmeticException("Cannot normalize a zero vector");
            return mul(1.0 / n);
        }

        double angle(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double norms = this.norm() * o.norm();
            if (norms < 1e-12) throw new ArithmeticException("Angle is undefined for zero vector");
            double cosTheta = Math.max(-1.0, Math.min(1.0, this.dot(o) / norms));
            return Math.acos(cosTheta);
        }

        double angleDegrees(Vector o) {
            return Math.toDegrees(angle(o));
        }

        Vector projectOnto(Vector o) {
            double denom = o.dot(o);
            if (denom < 1e-12) throw new ArithmeticException("Cannot project onto a zero vector");
            return o.mul(this.dot(o) / denom);
        }

        // Новое: проверка перпендикулярности (ортогональности) двух векторов
        boolean isOrthogonal(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            return Math.abs(this.dot(o)) < 1e-9;
        }

        @Override
