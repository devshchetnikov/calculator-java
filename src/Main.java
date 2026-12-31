import java.util.Arrays;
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

        // Factory method to create a zero vector of a given dimension
        static Vector zero(int dim) {
            if (dim <= 0) {
                throw new IllegalArgumentException("Dimension must be positive");
            }
            return new Vector(new double[dim]);
        }

        private void checkDimensions(Vector o) {
            if (o == null || this.dim != o.dim) {
                throw new IllegalArgumentException("Vector dimensions must match");
            }
        }

        Vector add(Vector o) {
            checkDimensions(o);
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] + o.v[i];
            return new Vector(res);
        }

        Vector sub(Vector o) {
            checkDimensions(o);
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] - o.v[i];
            return new Vector(res);
        }

        Vector mul(double scalar) {
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] * scalar;
            return new Vector(res);
        }

        // Element-wise (Hadamard) product of two vectors
        Vector hadamard(Vector o) {
            checkDimensions(o);
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) res[i] = this.v[i] * o.v[i];
            return new Vector(res);
        }

        double dot(Vector o) {
            checkDimensions(o);
            double sum = 0;
            for (int i = 0; i < this.dim; i++) sum += this.v[i] * o.v[i];
            return sum;
        }

        // Cross product for 3D vectors
        Vector cross(Vector o) {
            checkDimensions(o);
            if (this.dim != 3) {
                throw new UnsupportedOperationException("Cross product is only defined for 3D vectors");
            }
            return new Vector(
                this.v[1] * o.v[2] - this.v[2] * o.v[1],
                this.v[2] * o.v[0] - this.v[0] * o.v[2],
                this.v[0] * o.v[1] - this.v[1] * o.v[0]
            );
        }

        // Scalar triple product: this · (b × c) for 3D vectors
        double tripleProduct(Vector b, Vector c) {
            checkDimensions(b);
            checkDimensions(c);
            return this.dot(b.cross(c));
        }

        double norm() {
            return Math.sqrt(this.dot(this));
        }

        // Checks if the vector is effectively a zero vector
        boolean isZero() {
            return norm() < 1e-12;
        }

        // Euclidean distance between two vectors
        double distanceTo(Vector o) {
            return this.sub(o).norm();
        }

        // Manhattan (L1) distance between two vectors
        double manhattanDistanceTo(Vector o) {
            checkDimensions(o);
            double sum = 0;
            for (int i = 0; i < this.dim; i++) {
                sum += Math.abs(this.v[i] - o.v[i]);
            }
            return sum;
        }

        // Chebyshev (L-infinity) distance between two vectors
        double chebyshevDistanceTo(Vector o) {
            checkDimensions(o);
            double maxDiff = 0;
            for (int i = 0; i < this.dim; i++) {
                maxDiff = Math.max(maxDiff, Math.abs(this.v[i] - o.v[i]));
            }
            return maxDiff;
        }

        Vector normalize() {
            double n = norm();
            if (n < 1e-12) throw new ArithmeticException("Cannot normalize a zero vector");
            return this.mul(1.0 / n);
        }

        // Limits the vector's magnitude to maxLength while preserving its direction
        Vector clampMagnitude(double maxLength) {
            if (maxLength < 0) {
                throw new IllegalArgumentException("Max length cannot be negative");
            }
            double n = norm();
            if (n > maxLength) {
                return this.mul(maxLength / n);
            }
            return new Vector(this.v);
        }

        // Rotates a 2D vector counter-clockwise by a given angle in radians
        Vector rotate2D(double angleRadians) {
            if (this.dim != 2) {
                throw new UnsupportedOperationException("2D rotation is only defined for 2D vectors");
            }
            double cos = Math.cos(angleRadians);
            double sin = Math.sin(angleRadians);
            return new Vector(
                this.v[0] * cos - this.v[1] * sin,
                this.v[0] * sin + this.v[1] * cos
            );
        }

        // Rotates a 3D vector around a given axis by angleRadians using Rodrigues' rotation formula
        Vector rotate3D(Vector axis, double angleRadians) {
            if (this.dim != 3) {
                throw new UnsupportedOperationException("3D rotation is only defined for 3D vectors");
            }
            checkDimensions(axis);
            Vector k = axis.normalize();
            double cos = Math.cos(angleRadians);
            double sin = Math.sin(angleRadians);

            Vector term1 = this.mul(cos);
            Vector term2 = k.cross(this).mul(sin);
            Vector term3 = k.mul(k.dot(this) * (1.0 - cos));
            return term1.add(term2).add(term3);
        }

        // Cosine similarity between two vectors in range [-1, 1]
        double cosineSimilarity(Vector o) {
            checkDimensions(o);
            double denom = this.norm() * o.norm();
            if (denom < 1e-12) throw new ArithmeticException("Cannot compute cosine similarity with a zero vector");
            return Math.max(-1.0, Math.min(1.0, this.dot(o) / denom));
        }

        double angle(Vector o) {
            return Math.acos(cosineSimilarity(o));
        }

        double angleDegrees(Vector o) {
            return Math.toDegrees(angle(o));
        }

        // Orthogonal projection of the current vector onto vector o
        Vector projectOnto(Vector o) {
            checkDimensions(o);
            double denom = o.dot(o);
            if (denom < 1e-12) throw new ArithmeticException("Cannot project onto a zero vector");
            return o.mul(this.dot(o) / denom);
        }

        // Orthogonal rejection of the current vector from vector o (component perpendicular to o)
        Vector rejectFrom(Vector o) {
            return this.sub(this.projectOnto(o));
        }

        // Reflects the current vector off a surface with the given normal vector
        Vector reflect(Vector normal) {
            checkDimensions(normal);
            Vector n = normal.normalize();
            return this.sub(n.mul(2.0 * this.dot(n)));
        }

        // Refracts the current incident vector through a surface using Snell's law (eta = n1 / n2)
        // Returns a zero vector in case of total internal reflection
        Vector refract(Vector normal, double eta) {
            checkDimensions(normal);
            Vector i = this.normalize();
            Vector n = normal.normalize();
            double cosI = -n.dot(i);
            double sinT2 = eta * eta * (1.0 - cosI * cosI);
            if (sinT2 > 1.0) {
                return Vector.zero(this.dim);
            }
            double cosT = Math.sqrt(1.0 - sinT2);
            return i.mul(eta).add(n.mul(eta * cosI - cosT));
        }

        // Checks if two vectors are perpendicular
        boolean isOrthogonalTo(Vector o) {
            checkDimensions(o);
            return Math.abs(this.dot(o)) < 1e-9;
        }

        // Checks if two non-zero vectors are parallel (collinear)
        boolean isParallelTo(Vector o) {
            checkDimensions(o);
            double denom = this.norm() * o.norm();
            if (denom < 1e-12) return false;
            double cos = Math.abs(this.dot(o) / denom);
            return Math.abs(cos - 1.0) < 1e-9;
        }

        // Linear interpolation between the current vector and vector o by factor t
        Vector lerp(Vector o, double t) {
            checkDimensions(o);
            double[] res = new double[this.dim];
            for (int i = 0; i < this.dim; i++) {
                res[i] = this.v[i] + (o.v[i] - this.v[i]) * t;
            }
            return new Vector(res);
        }

        // Spherical linear interpolation between two vectors by factor t
        Vector slerp(Vector o, double t) {
            checkDimensions(o);
            double dot = this.cosineSimilarity(o);
            double theta = Math.acos(dot);
            if (Math.abs(theta) < 1e-9) {
                return this.lerp(o, t);
            }
            double sinTheta = Math.sin(theta);
            double w1 = Math.sin((1.0 - t) * theta) / sinTheta;
            double w2 = Math.sin(t * theta) / sinTheta;
            return this.mul(w1).add(o.mul(w2));
        }

        private static String formatDouble(double val) {
            if (Math.abs(val - Math.rint(val)) < 1e-9) {
                return String.valueOf((long) Math.rint(val));
            }
            return String.format(Locale.US, "%.4f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Vector other)) return false;
            if (this.dim != other.dim) return false;
            for (int i = 0; i < this.dim; i++) {
                if (Math.abs(this.v[i] - other.v[i]) > 1e-9) return false;
            }
            return true;
        }

        @Override
        public int hashCode() {
