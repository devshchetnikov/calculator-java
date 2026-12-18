        double angleDegrees(Vector o) {
            return Math.toDegrees(angle(o));
        }

        // Новое: ортогональная проекция текущего вектора на вектор o
        Vector projectOnto(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            double denom = o.dot(o);
            if (denom < 1e-12) throw new ArithmeticException("Cannot project onto a zero vector");
            return o.mul(this.dot(o) / denom);
        }

        // Новое: проверка векторов на перпендикулярность
        boolean isOrthogonalTo(Vector o) {
            if (this.dim != o.dim) throw new IllegalArgumentException("Vector dimensions must match");
            return Math.abs(this.dot(o)) < 1e-9;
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
