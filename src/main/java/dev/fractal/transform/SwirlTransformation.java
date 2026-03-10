package dev.fractal.transform;

/** Вихревая трансформация. Создает эффект вихря вокруг начала координат. */
public class SwirlTransformation implements Transformation {
    @Override
    public double[] transform(double x, double y) {
        double r2 = x * x + y * y;
        double sinR2 = Math.sin(r2);
        double cosR2 = Math.cos(r2);
        return new double[] {x * sinR2 - y * cosR2, x * cosR2 + y * sinR2};
    }

    @Override
    public String getName() {
        return "swirl";
    }
}
