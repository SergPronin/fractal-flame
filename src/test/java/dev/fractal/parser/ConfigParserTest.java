package dev.fractal.parser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.fractal.model.AffineParams;
import dev.fractal.model.FunctionConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for configuration parser. */
class ConfigParserTest {
    private final ConfigParser parser = new ConfigParser();

    @Test
    void testParseAffineParams() {
        String input = "1.0,2.0,3.0,4.0,5.0,6.0";
        List<AffineParams> params = parser.parseAffineParams(input);

        assertThat(params).hasSize(1);
        AffineParams p = params.get(0);
        assertThat(p.a()).isEqualTo(1.0);
        assertThat(p.b()).isEqualTo(2.0);
        assertThat(p.c()).isEqualTo(3.0);
        assertThat(p.d()).isEqualTo(4.0);
        assertThat(p.e()).isEqualTo(5.0);
        assertThat(p.f()).isEqualTo(6.0);
    }

    @Test
    void testParseMultipleAffineParams() {
        String input = "1.0,2.0,3.0,4.0,5.0,6.0/0.1,0.2,0.3,0.4,0.5,0.6";
        List<AffineParams> params = parser.parseAffineParams(input);

        assertThat(params).hasSize(2);
        assertThat(params.get(0).a()).isEqualTo(1.0);
        assertThat(params.get(1).a()).isEqualTo(0.1);
    }

    @Test
    void testParseAffineParamsInvalidFormat() {
        assertThatThrownBy(() -> parser.parseAffineParams("1,2,3"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ожидается 6 значений");
    }

    @Test
    void testParseAffineParamsNull() {
        List<AffineParams> params = parser.parseAffineParams(null);
        assertThat(params).isEmpty();
    }

    @Test
    void testParseAffineParamsEmpty() {
        List<AffineParams> params = parser.parseAffineParams("");
        assertThat(params).isEmpty();
    }

    @Test
    void testParseFunctions() {
        String input = "swirl:1.0";
        List<FunctionConfig> functions = parser.parseFunctions(input);

        assertThat(functions).hasSize(1);
        assertThat(functions.get(0).name()).isEqualTo("swirl");
        assertThat(functions.get(0).weight()).isEqualTo(1.0);
    }

    @Test
    void testParseMultipleFunctions() {
        String input = "swirl:1.0,horseshoe:0.8";
        List<FunctionConfig> functions = parser.parseFunctions(input);

        assertThat(functions).hasSize(2);
        assertThat(functions.get(0).name()).isEqualTo("swirl");
        assertThat(functions.get(0).weight()).isEqualTo(1.0);
        assertThat(functions.get(1).name()).isEqualTo("horseshoe");
        assertThat(functions.get(1).weight()).isEqualTo(0.8);
    }

    @Test
    void testParseFunctionsInvalidFormat() {
        assertThatThrownBy(() -> parser.parseFunctions("swirl"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ожидается 'name:weight'");
    }

    @Test
    void testParseFunctionsNull() {
        List<FunctionConfig> functions = parser.parseFunctions(null);
        assertThat(functions).isEmpty();
    }

    @Test
    void testParseFunctionsEmpty() {
        List<FunctionConfig> functions = parser.parseFunctions("");
        assertThat(functions).isEmpty();
    }

    @Test
    void testParseJsonConfig(@TempDir Path tempDir) throws IOException {
        String json =
                """
                {
                  "size": {
                    "width": 800,
                    "height": 600
                  },
                  "iteration_count": 1000,
                  "output_path": "test.png",
                  "threads": 2,
                  "seed": 42,
                  "functions": [
                    {
                      "name": "swirl",
                      "weight": 1.0
                    }
                  ],
                  "affine_params": [
                    {
                      "a": 0.5,
                      "b": 0.0,
                      "c": 0.0,
                      "d": 0.0,
                      "e": 0.5,
                      "f": 0.0
                    }
                  ]
                }
                """;

        Path configFile = tempDir.resolve("config.json");
        Files.writeString(configFile, json);

        var config = parser.parseJsonConfig(configFile.toString());

        assertThat(config.size().width()).isEqualTo(800);
        assertThat(config.size().height()).isEqualTo(600);
        assertThat(config.iterationCount()).isEqualTo(1000);
        assertThat(config.outputPath()).isEqualTo("test.png");
        assertThat(config.threads()).isEqualTo(2);
        assertThat(config.seed()).isEqualTo(42L);
        assertThat(config.functions()).hasSize(1);
        assertThat(config.functions().get(0).name()).isEqualTo("swirl");
        assertThat(config.affineParams()).hasSize(1);
    }

    @Test
    void testParseJsonConfigWithBonusFeatures(@TempDir Path tempDir) throws IOException {
        String json =
                """
                {
                  "size": {
                    "width": 1920,
                    "height": 1080
                  },
                  "iteration_count": 2500,
                  "gamma_correction": true,
                  "gamma": 2.5,
                  "symmetry_level": 4
                }
                """;

        Path configFile = tempDir.resolve("config.json");
        Files.writeString(configFile, json);

        var config = parser.parseJsonConfig(configFile.toString());

        assertThat(config.gammaCorrection()).isTrue();
        assertThat(config.gamma()).isEqualTo(2.5);
        assertThat(config.symmetryLevel()).isEqualTo(4);
    }
}
