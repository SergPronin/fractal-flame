package dev.fractal.transform;

/** Линейная трансформация (тождественная). */
public class LinearTransformation implements Transformation {
    @Override
    public double[] transform(double x, double y) {
        return new double[] {x, y};
    }

    @Override
    public String getName() {
        return "linear";
    }
}
