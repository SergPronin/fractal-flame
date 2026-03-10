package dev.fractal.transform;

/** Полярная трансформация. Преобразует декартовы координаты в полярные и обратно. */
public class PolarTransformation implements Transformation {
    @Override
    public double[] transform(double x, double y) {
        double r = Math.sqrt(x * x + y * y);
        double theta = Math.atan2(y, x);
        return new double[] {theta / Math.PI, r - 1.0};
    }

    @Override
    public String getName() {
        return "polar";
    }
}
