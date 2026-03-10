package dev.fractal.generator;

/** Преобразует индексы трансформаций в RGB цвета. */
public class ColorMapper {
    private final int transformationCount;

    public ColorMapper(int transformationCount) {
        this.transformationCount = transformationCount;
    }

    /**
     * Преобразует индекс трансформации в значения RGB цвета.
     *
     * @param transformIndex индекс трансформации
     * @param x координата x (используется как запасной вариант)
     * @param y координата y (используется как запасной вариант)
     * @return значения RGB цвета [r, g, b] в диапазоне [0, 1]
     */
    public double[] getColor(int transformIndex, double x, double y) {
        double r, g, b;
        if (transformationCount > 1) {
            // Цвет на основе индекса трансформации
            double hue = (double) transformIndex / transformationCount;
            r = (Math.sin(hue * 2 * Math.PI) + 1) / 2;
            g = (Math.sin(hue * 2 * Math.PI + 2 * Math.PI / 3) + 1) / 2;
            b = (Math.sin(hue * 2 * Math.PI + 4 * Math.PI / 3) + 1) / 2;
        } else {
            // Используем координаты для цвета
            r = (x + 3.0) / 6.0;
            g = (y + 3.0) / 6.0;
            b = ((x + y) / 6.0 + 1.0) / 2.0;
        }

        return new double[] {Math.max(0, Math.min(1, r)), Math.max(0, Math.min(1, g)), Math.max(0, Math.min(1, b))};
    }
}
