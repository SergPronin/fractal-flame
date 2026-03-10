package dev.fractal.generator;

/** Утилитный класс для работы с массивами точек фрактала. */
public final class PointArrayUtils {
    private PointArrayUtils() {
        // Утилитный класс
    }

    /**
     * Добавляет точку в массивы количества попаданий и сумм цветов.
     *
     * @param x координата x
     * @param y координата y
     * @param r красная компонента цвета
     * @param g зеленая компонента цвета
     * @param b синяя компонента цвета
     * @param hitCount массив количества попаданий
     * @param colorSum массив сумм цветов
     */
    public static void addPointToArrays(
            int x, int y, double r, double g, double b, int[][][] hitCount, double[][][] colorSum) {
        hitCount[x][y][0]++;
        hitCount[x][y][1]++;
        hitCount[x][y][2]++;

        colorSum[x][y][0] += r;
        colorSum[x][y][1] += g;
        colorSum[x][y][2] += b;
    }
}
