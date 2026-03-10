package dev.fractal.validator;

import static org.assertj.core.api.Assertions.assertThat;

import dev.fractal.model.AffineParams;
import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import dev.fractal.model.Size;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for configuration validator. */
class ConfigValidatorTest {
    private final ConfigValidator validator = new ConfigValidator();

    @Test
    void testValidConfig() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                4,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)),
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).isEmpty();
    }

    @Test
    void testMissingSize() {
        FractalConfig config = new FractalConfig(
                null, 2500, "result.png", 1, 5L, List.of(new FunctionConfig("swirl", 1.0)), null, false, 2.2, null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Size must be specified");
    }

    @Test
    void testInvalidWidth() {
        FractalConfig config = new FractalConfig(
                new Size(-1, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Width must be positive");
    }

    @Test
    void testInvalidHeight() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 0),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Height must be positive");
    }

    @Test
    void testInvalidIterationCount() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                -1,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Iteration count must be positive");
    }

    @Test
    void testInvalidThreads() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                0,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Thread count must be positive");
    }

    @Test
    void testUnknownFunction() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("unknown", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Unknown transformation function");
    }

    @Test
    void testNegativeFunctionWeight() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", -1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Function weight must be non-negative");
    }

    @Test
    void testMismatchedAffineParamsAndFunctions() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0), new AffineParams(0.3, 0.0, 0.0, 0.0, 0.3, 0.0)),
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("must match number of functions");
    }

    @Test
    void testAffineParamsWithoutFunctions() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                null,
                List.of(new AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.0)),
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(2);
        assertThat(errors).anyMatch(e -> e.contains("At least one transformation function"));
        assertThat(errors).anyMatch(e -> e.contains("Functions must be specified"));
    }

    @Test
    void testInvalidGamma() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                -1.0,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Gamma value must be positive");
    }

    @Test
    void testInvalidSymmetryLevel() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                "result.png",
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                0);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Symmetry level must be >= 1");
    }

    @Test
    void testMissingOutputPath() {
        FractalConfig config = new FractalConfig(
                new Size(1920, 1080),
                2500,
                null,
                1,
                5L,
                List.of(new FunctionConfig("swirl", 1.0)),
                null,
                false,
                2.2,
                null);

        List<String> errors = validator.validate(config);
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).contains("Output path must be specified");
    }
}
