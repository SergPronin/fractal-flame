package dev.fractal.generator;

import dev.fractal.model.FractalConfig;
import java.awt.Color;
import java.awt.image.BufferedImage;

/** Рендерит массивы данных фрактала в BufferedImage. */
public class ImageRenderer {
    private static final double INTENSITY_CURVE = 0.7;
    private static final double BRIGHTNESS_FACTOR = 0.8;
    private static final double BASE_BRIGHTNESS = 0.2;
    private static final double DEFAULT_GAMMA = 2.2;

    private final FractalConfig config;

    public ImageRenderer(FractalConfig config) {
        this.config = config;
    }

    /**
     * Рендерит массивы количества попаданий и сумм цветов в изображение.
     *
     * @param hitCount массив количества попаданий на пиксель на канал
     * @param colorSum массив сумм цветов на пиксель на канал
     * @return отрендеренное изображение
     */
    public BufferedImage render(int[][][] hitCount, double[][][] colorSum) {
        int width = config.size().width();
        int height = config.size().height();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int maxHits = findMaxHits(hitCount, width, height);

        boolean applyGamma = config.gammaCorrection() != null && config.gammaCorrection();
        double gamma = config.gamma() != null ? config.gamma() : DEFAULT_GAMMA;

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (hitCount[x][y][0] > 0) {
                    double r = colorSum[x][y][0] / hitCount[x][y][0];
                    double g = colorSum[x][y][1] / hitCount[x][y][1];
                    double b = colorSum[x][y][2] / hitCount[x][y][2];

                    double intensity = calculateIntensity(hitCount[x][y][0], maxHits);
                    r *= intensity;
                    g *= intensity;
                    b *= intensity;

                    r = Math.min(1.0, r * BRIGHTNESS_FACTOR + BASE_BRIGHTNESS);
                    g = Math.min(1.0, g * BRIGHTNESS_FACTOR + BASE_BRIGHTNESS);
                    b = Math.min(1.0, b * BRIGHTNESS_FACTOR + BASE_BRIGHTNESS);

                    if (applyGamma) {
                        r = Math.pow(r, 1.0 / gamma);
                        g = Math.pow(g, 1.0 / gamma);
                        b = Math.pow(b, 1.0 / gamma);
                    }

                    int red = (int) Math.max(0, Math.min(255, r * 255));
                    int green = (int) Math.max(0, Math.min(255, g * 255));
                    int blue = (int) Math.max(0, Math.min(255, b * 255));

                    image.setRGB(x, y, new Color(red, green, blue).getRGB());
                } else {
                    image.setRGB(x, y, Color.BLACK.getRGB());
                }
            }
        }

        return image;
    }

    private int findMaxHits(int[][][] hitCount, int width, int height) {
        int maxHits = 1;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                maxHits = Math.max(maxHits, hitCount[x][y][0]);
            }
        }
        return maxHits;
    }

    private double calculateIntensity(int hits, int maxHits) {
        double intensity = Math.sqrt(Math.log(1 + hits) / Math.log(1 + maxHits));
        return Math.pow(intensity, INTENSITY_CURVE);
    }
}
