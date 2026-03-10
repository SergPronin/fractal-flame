package dev.fractal.generator;

/** Применяет N-кратную симметрию к точкам, вращая их вокруг центра изображения. */
public class SymmetryApplier {
    private final int symmetryLevel;
    private final int centerX;
    private final int centerY;
    private final int width;
    private final int height;

    public SymmetryApplier(int symmetryLevel, int width, int height) {
        this.symmetryLevel = symmetryLevel;
        this.width = width;
        this.height = height;
        this.centerX = width / 2;
        this.centerY = height / 2;
    }

    /**
     * Применяет симметрию к точке и добавляет её в массивы количества попаданий и сумм цветов.
     *
     * @param centerX координата x исходной точки
     * @param centerY координата y исходной точки
     * @param r красная компонента
     * @param g зеленая компонента
     * @param b синяя компонента
     * @param hitCount массив количества попаданий
     * @param colorSum массив сумм цветов
     * @param useSynchronization использовать ли синхронизацию
     */
    public void applySymmetry(
            int centerX,
            int centerY,
            double r,
            double g,
            double b,
            int[][][] hitCount,
            double[][][] colorSum,
            boolean useSynchronization) {
        if (symmetryLevel <= 1) {
            return;
        }

        double angleStep = 2.0 * Math.PI / symmetryLevel;
        double dx = centerX - this.centerX;
        double dy = centerY - this.centerY;

        for (int i = 1; i < symmetryLevel; i++) {
            double angle = i * angleStep;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            int symX = (int) (this.centerX + dx * cos - dy * sin);
            int symY = (int) (this.centerY + dx * sin + dy * cos);

            if (symX >= 0 && symX < width && symY >= 0 && symY < height) {
                if (useSynchronization) {
                    synchronized (this) {
                        PointArrayUtils.addPointToArrays(symX, symY, r, g, b, hitCount, colorSum);
                    }
                } else {
                    PointArrayUtils.addPointToArrays(symX, symY, r, g, b, hitCount, colorSum);
                }
            }
        }
    }
}
