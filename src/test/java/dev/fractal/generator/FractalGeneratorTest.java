package dev.fractal.generator;

import static org.assertj.core.api.Assertions.assertThat;

import dev.fractal.model.AffineParams;
import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import dev.fractal.model.Size;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for fractal generator. */
class FractalGeneratorTest {

    @Test
    void testGenerateSingleThreaded() {
        FractalConfig config = new FractalConfig(
                new Size(100, 100),
                100, // Small number for testing
                "test.png",
                1, // Single threaded
                42L,
                List.of(new FunctionConfig("linear", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)),
                false,
                2.2,
                null);

        FractalGenerator generator = new FractalGenerator(config);
        BufferedImage image = generator.generate();

        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(100);
        assertThat(image.getHeight()).isEqualTo(100);
        assertThat(image.getType()).isEqualTo(BufferedImage.TYPE_INT_RGB);
    }

    @Test
    void testGenerateMultiThreaded() {
        FractalConfig config = new FractalConfig(
                new Size(100, 100),
                100,
                "test.png",
                2, // Multi threaded
                42L,
                List.of(new FunctionConfig("swirl", 1.0), new FunctionConfig("linear", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0), new AffineParams(0.3, 0.0, 0.0, 0.0, 0.3, 0.0)),
                false,
                2.2,
                null);

        FractalGenerator generator = new FractalGenerator(config);
        BufferedImage image = generator.generate();

        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(100);
        assertThat(image.getHeight()).isEqualTo(100);
    }

    @Test
    void testGenerateWithGammaCorrection() {
        FractalConfig config = new FractalConfig(
                new Size(50, 50),
                50,
                "test.png",
                1,
                42L,
                List.of(new FunctionConfig("horseshoe", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)),
                true,
                2.2,
                null);

        FractalGenerator generator = new FractalGenerator(config);
        BufferedImage image = generator.generate();

        assertThat(image).isNotNull();
    }

    @Test
    void testGenerateWithSymmetry() {
        FractalConfig config = new FractalConfig(
                new Size(50, 50),
                50,
                "test.png",
                1,
                42L,
                List.of(new FunctionConfig("polar", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)),
                false,
                2.2,
                4); // 4-fold symmetry

        FractalGenerator generator = new FractalGenerator(config);
        BufferedImage image = generator.generate();

        assertThat(image).isNotNull();
    }

    @Test
    void testGenerateWithMultipleTransformations() {
        FractalConfig config = new FractalConfig(
                new Size(80, 80),
                80,
                "test.png",
                1,
                42L,
                List.of(
                        new FunctionConfig("swirl", 1.0),
                        new FunctionConfig("horseshoe", 0.8),
                        new FunctionConfig("polar", 0.6),
                        new FunctionConfig("spherical", 0.5)),
                List.of(
                        new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0),
                        new AffineParams(0.3, 0.0, 0.0, 0.0, 0.3, 0.0),
                        new AffineParams(0.4, 0.1, 0.0, -0.1, 0.4, 0.0),
                        new AffineParams(0.2, 0.2, 0.1, -0.2, 0.2, 0.1)),
                false,
                2.2,
                null);

        FractalGenerator generator = new FractalGenerator(config);
        BufferedImage image = generator.generate();

        assertThat(image).isNotNull();
        assertThat(image.getWidth()).isEqualTo(80);
        assertThat(image.getHeight()).isEqualTo(80);
    }
}
