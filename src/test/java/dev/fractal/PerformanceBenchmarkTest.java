package dev.fractal;

import static org.assertj.core.api.Assertions.assertThat;

import dev.fractal.generator.FractalGenerator;
import dev.fractal.model.AffineParams;
import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import dev.fractal.model.Size;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Performance benchmark tests for single-threaded vs multi-threaded generation. */
class PerformanceBenchmarkTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(PerformanceBenchmarkTest.class);

    @Test
    void benchmarkThreadingPerformance() {
        int iterations = 5000;
        FractalConfig baseConfig = new FractalConfig(
                new Size(800, 600),
                iterations,
                "benchmark.png",
                null,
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

        // Single-threaded
        long startSingle = System.currentTimeMillis();
        FractalGenerator singleGen = new FractalGenerator(new FractalConfig(
                baseConfig.size(),
                baseConfig.iterationCount(),
                baseConfig.outputPath(),
                1,
                baseConfig.seed(),
                baseConfig.functions(),
                baseConfig.affineParams(),
                baseConfig.gammaCorrection(),
                baseConfig.gamma(),
                baseConfig.symmetryLevel()));
        BufferedImage singleImage = singleGen.generate();
        long endSingle = System.currentTimeMillis();
        long timeSingle = endSingle - startSingle;

        LOGGER.info("Single-threaded: {} ms", timeSingle);

        // Multi-threaded (2 threads)
        long startMulti2 = System.currentTimeMillis();
        FractalGenerator multi2Gen = new FractalGenerator(new FractalConfig(
                baseConfig.size(),
                baseConfig.iterationCount(),
                baseConfig.outputPath(),
                2,
                baseConfig.seed(),
                baseConfig.functions(),
                baseConfig.affineParams(),
                baseConfig.gammaCorrection(),
                baseConfig.gamma(),
                baseConfig.symmetryLevel()));
        BufferedImage multi2Image = multi2Gen.generate();
        long endMulti2 = System.currentTimeMillis();
        long timeMulti2 = endMulti2 - startMulti2;

        LOGGER.info("Multi-threaded (2 threads): {} ms", timeMulti2);

        // Multi-threaded (4 threads)
        long startMulti4 = System.currentTimeMillis();
        FractalGenerator multi4Gen = new FractalGenerator(new FractalConfig(
                baseConfig.size(),
                baseConfig.iterationCount(),
                baseConfig.outputPath(),
                4,
                baseConfig.seed(),
                baseConfig.functions(),
                baseConfig.affineParams(),
                baseConfig.gammaCorrection(),
                baseConfig.gamma(),
                baseConfig.symmetryLevel()));
        BufferedImage multi4Image = multi4Gen.generate();
        long endMulti4 = System.currentTimeMillis();
        long timeMulti4 = endMulti4 - startMulti4;

        LOGGER.info("Multi-threaded (4 threads): {} ms", timeMulti4);

        // Multi-threaded (8 threads)
        long startMulti8 = System.currentTimeMillis();
        FractalGenerator multi8Gen = new FractalGenerator(new FractalConfig(
                baseConfig.size(),
                baseConfig.iterationCount(),
                baseConfig.outputPath(),
                8,
                baseConfig.seed(),
                baseConfig.functions(),
                baseConfig.affineParams(),
                baseConfig.gammaCorrection(),
                baseConfig.gamma(),
                baseConfig.symmetryLevel()));
        BufferedImage multi8Image = multi8Gen.generate();
        long endMulti8 = System.currentTimeMillis();
        long timeMulti8 = endMulti8 - startMulti8;

        LOGGER.info("Multi-threaded (8 threads): {} ms", timeMulti8);

        // Verify all images were generated
        assertThat(singleImage).isNotNull();
        assertThat(multi2Image).isNotNull();
        assertThat(multi4Image).isNotNull();
        assertThat(multi8Image).isNotNull();

        LOGGER.info("Performance comparison:");
        LOGGER.info("Performance comparison:");
        LOGGER.info("  1 thread:  {} ms", timeSingle);
        LOGGER.info("  2 threads: {} ms (speedup: {:.2f}x)", timeMulti2, (double) timeSingle / timeMulti2);
        LOGGER.info("  4 threads: {} ms (speedup: {:.2f}x)", timeMulti4, (double) timeSingle / timeMulti4);
        LOGGER.info("  8 threads: {} ms (speedup: {:.2f}x)", timeMulti8, (double) timeSingle / timeMulti8);
    }
}
