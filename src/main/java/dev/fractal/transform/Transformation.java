package dev.fractal.transform;

/** Интерфейс для функций трансформации, используемых в генерации фрактального пламени. */
public interface Transformation {
    /**
     * Применяет трансформацию к данной точке.
     *
     * @param x координата x
     * @param y координата y
     * @return трансформированная точка как [x, y]
     */
    double[] transform(double x, double y);

    /**
     * Возвращает имя трансформации.
     *
     * @return имя трансформации
     */
    String getName();
}
