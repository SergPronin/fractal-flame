package dev.fractal.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Полная конфигурация для генерации фрактального пламени. */
public record FractalConfig(
        @JsonProperty("size") Size size,
        @JsonProperty("iteration_count") Integer iterationCount,
        @JsonProperty("output_path") String outputPath,
        @JsonProperty("threads") Integer threads,
        @JsonProperty("seed") Long seed,
        @JsonProperty("functions") List<FunctionConfig> functions,
        @JsonProperty("affine_params") List<AffineParams> affineParams,
        @JsonProperty("gamma_correction") Boolean gammaCorrection,
        @JsonProperty("gamma") Double gamma,
        @JsonProperty("symmetry_level") Integer symmetryLevel) {

    /** Создает конфигурацию по умолчанию. */
    public static FractalConfig defaults() {
        return new FractalConfig(
                new Size(1920, 1080), 2500, "result.png", 1, 5L, List.of(), List.of(), false, 2.2, null);
    }

    /** Объединяет эту конфигурацию с другой, другая конфигурация имеет приоритет для не-null значений. */
    public FractalConfig merge(FractalConfig other) {
        return new FractalConfig(
                other.size != null ? other.size : this.size,
                other.iterationCount != null ? other.iterationCount : this.iterationCount,
                other.outputPath != null ? other.outputPath : this.outputPath,
                other.threads != null ? other.threads : this.threads,
                other.seed != null ? other.seed : this.seed,
                other.functions != null && !other.functions.isEmpty() ? other.functions : this.functions,
                other.affineParams != null && !other.affineParams.isEmpty() ? other.affineParams : this.affineParams,
                other.gammaCorrection != null ? other.gammaCorrection : this.gammaCorrection,
                other.gamma != null ? other.gamma : this.gamma,
                other.symmetryLevel != null ? other.symmetryLevel : this.symmetryLevel);
    }
}
