package dev.fractal.transform;

/** Сферическая трансформация. Создает эффект сферического искажения. */
public class SphericalTransformation implements Transformation {
    @Override
    public double[] transform(double x, double y) {
        double r2 = x * x + y * y;
        if (r2 == 0) {
            return new double[] {0, 0};
        }
        double factor = 1.0 / r2;
        return new double[] {factor * x, factor * y};
    }

    @Override
    public String getName() {
        return "spherical";
    }
}
