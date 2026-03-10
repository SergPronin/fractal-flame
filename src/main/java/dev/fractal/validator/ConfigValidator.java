package dev.fractal.validator;

import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import dev.fractal.transform.TransformationFactory;
import java.util.ArrayList;
import java.util.List;

/** Валидирует параметры конфигурации фрактала. */
public class ConfigValidator {
    private final TransformationFactory transformationFactory;

    public ConfigValidator() {
        this.transformationFactory = new TransformationFactory();
    }

    public ConfigValidator(TransformationFactory transformationFactory) {
        this.transformationFactory = transformationFactory;
    }

    /**
     * Валидирует конфигурацию и возвращает список ошибок валидации.
     *
     * @param config конфигурация для валидации
     * @return список сообщений об ошибках, пустой если конфигурация валидна
     */
    public List<String> validate(FractalConfig config) {
        List<String> errors = new ArrayList<>();

        if (config.size() == null) {
            errors.add("Size must be specified");
        } else {
            if (config.size().width() <= 0) {
                errors.add("Width must be positive, got: " + config.size().width());
            }
            if (config.size().height() <= 0) {
                errors.add("Height must be positive, got: " + config.size().height());
            }
        }

        if (config.iterationCount() != null && config.iterationCount() <= 0) {
            errors.add("Iteration count must be positive, got: " + config.iterationCount());
        }

        if (config.threads() != null && config.threads() <= 0) {
            errors.add("Thread count must be positive, got: " + config.threads());
        }

        if (config.functions() == null || config.functions().isEmpty()) {
            errors.add("At least one transformation function must be specified");
        }

        if (config.functions() != null && !config.functions().isEmpty()) {
            for (FunctionConfig func : config.functions()) {
                if (!transformationFactory
                        .getAvailableTransformations()
                        .contains(func.name().toLowerCase())) {
                    errors.add("Unknown transformation function: " + func.name());
                }
                if (func.weight() < 0) {
                    errors.add("Function weight must be non-negative, got: " + func.weight() + " for " + func.name());
                }
            }
        }

        if (config.affineParams() != null && !config.affineParams().isEmpty()) {
            if (config.functions() == null || config.functions().isEmpty()) {
                errors.add("Functions must be specified when affine parameters are provided");
            } else if (config.affineParams().size() != config.functions().size()) {
                errors.add("Number of affine parameter sets must match number of functions. "
                        + "Got " + config.affineParams().size() + " affine sets and "
                        + config.functions().size() + " functions");
            }
        }

        if (config.gamma() != null && config.gamma() <= 0) {
            errors.add("Gamma value must be positive, got: " + config.gamma());
        }

        if (config.symmetryLevel() != null && config.symmetryLevel() < 1) {
            errors.add("Symmetry level must be >= 1, got: " + config.symmetryLevel());
        }

        if (config.outputPath() == null || config.outputPath().isEmpty()) {
            errors.add("Output path must be specified");
        }

        return errors;
    }
}
