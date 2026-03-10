package dev.fractal.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Tests for FractalConfig model. */
class FractalConfigTest {

    @Test
    void testDefaults() {
        FractalConfig defaults = FractalConfig.defaults();

        assertThat(defaults.size().width()).isEqualTo(1920);
        assertThat(defaults.size().height()).isEqualTo(1080);
        assertThat(defaults.iterationCount()).isEqualTo(2500);
        assertThat(defaults.outputPath()).isEqualTo("result.png");
        assertThat(defaults.threads()).isEqualTo(1);
        assertThat(defaults.seed()).isEqualTo(5L);
        assertThat(defaults.functions()).isEmpty();
        assertThat(defaults.affineParams()).isEmpty();
        assertThat(defaults.gammaCorrection()).isFalse();
        assertThat(defaults.gamma()).isEqualTo(2.2);
        assertThat(defaults.symmetryLevel()).isNull();
    }

    @Test
    void testMerge() {
        FractalConfig base = FractalConfig.defaults();
        FractalConfig override = new FractalConfig(
                new Size(800, 600),
                null, // Don't override iteration count
                "custom.png",
                null, // Don't override threads
                null,
                null,
                null,
                true,
                null,
                null);

        FractalConfig merged = base.merge(override);

        assertThat(merged.size().width()).isEqualTo(800);
        assertThat(merged.size().height()).isEqualTo(600);
        assertThat(merged.iterationCount()).isEqualTo(2500); // From base
        assertThat(merged.outputPath()).isEqualTo("custom.png");
        assertThat(merged.threads()).isEqualTo(1); // From base
        assertThat(merged.gammaCorrection()).isTrue();
    }

    @Test
    void testMergeFunctions() {
        FractalConfig base = FractalConfig.defaults();
        FractalConfig override = new FractalConfig(
                null,
                null,
                null,
                null,
                null,
                java.util.List.of(new FunctionConfig("swirl", 1.0)),
                null,
                null,
                null,
                null);

        FractalConfig merged = base.merge(override);

        assertThat(merged.functions()).hasSize(1);
        assertThat(merged.functions().get(0).name()).isEqualTo("swirl");
    }
}
