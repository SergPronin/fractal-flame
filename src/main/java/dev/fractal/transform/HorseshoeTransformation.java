package dev.fractal.transform;

/** Трансформация "подкова". */
public class HorseshoeTransformation implements Transformation {
    @Override
    public double[] transform(double x, double y) {
        double r = Math.sqrt(x * x + y * y);
        if (r == 0) {
            return new double[] {0, 0};
        }
        double factor = 1.0 / r;
        return new double[] {factor * (x - y) * (x + y), factor * 2 * x * y};
    }

    @Override
    public String getName() {
        return "horseshoe";
    }
}
