import java.util.Locale;

public class Main {

    static class Vector {
        final double[] v;
        final int dim;

        Vector(double... values) {
            if (values == null || values.length == 0) {
                throw new IllegalArgumentException("Vector cannot be empty");
            }
            this.dim = values.length;
            this.v = values.clone();
        }

        Vector add(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] + o.v[i];
            return new Vector(res);
        }

        Vector sub(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] - o.v[i];
            return new Vector(res);
        }

        Vector mul(double scalar) {
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] * scalar;
            return new Vector(res);
        }

        double dot(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double sum = 0;
            for (int i = 0; i < this.dim; i++) sum += this.v[i] * o.v[i];
            return sum;
        }

        double norm() {
            return Math.sqrt(this.dot(this));
        }

        Vector normalize() {
            double n = norm();
            if (n < 1e-12) throw new ArithmeticException("Cannot normalize a zero vector");
            return this.mul(1.0 / n);
        }

        double angle(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double denom = this.norm() * o.norm();
            if (denom < 1e-12) throw new ArithmeticException("Cannot compute angle with a zero vector");
            double cos = Math.max(-1.0, Math.min(1.0, this.dot(o) / denom));
            return Math.acos(cos);
        }

        double angleDegrees(Vector o) {
            return Math.toDegrees(angle(o));
        }

        // Orthogonal projection of the current vector onto vector o
        Vector projectOnto(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double denom = o.dot(o);
            if (denom < 1e-12) throw new ArithmeticException("Cannot project onto a zero vector");
            return o.mul(this.dot(o) / denom);
        }

        // Checks if two vectors are perpendicular
        boolean isOrthogonalTo(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            return Math.abs(this.dot(o)) < 1e-9;
        }

        // Linear interpolation between the current vector and vector o by factor t
        Vector lerp(Vector o, double t) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) {
                res[i] = this.v[i] + (o.v[i] - this.v[i]) * t;
            }
            return new Vector(res);
        }

        private static String formatDouble(double val) {
            if (Math.abs(val - Math.rint(val)) < 1e-9) {
                return String.valueOf((long) Math.rint(val));
            }
            return String.format(Locale.US, "%.4f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("(");
            for (int i = 0; i < dim; i++) {
                sb.append(formatDouble(v[i]));
                if (i < dim - 1) sb.append(", ");
            }
            return sb.append(")").toString();
        }
    }
}
