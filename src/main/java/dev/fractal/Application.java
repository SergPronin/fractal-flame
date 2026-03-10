package dev.fractal;

import dev.fractal.model.FractalConfig;
import dev.fractal.model.Size;
import dev.fractal.parser.ConfigParser;
import dev.fractal.service.FractalService;
import dev.fractal.util.ImageSaver;
import dev.fractal.validator.ConfigValidator;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "fractal-flame",
        version = "Fractal Flame Generator 1.0",
        mixinStandardHelpOptions = true,
        description = "Генерирует изображения фрактального пламени используя алгоритм Chaos Game")
public class Application implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

    private final FractalService fractalService;

    public Application() {
        ConfigParser configParser = new ConfigParser();
        ConfigValidator validator = new ConfigValidator();
        ImageSaver imageSaver = new ImageSaver();
        this.fractalService = new FractalService(configParser, validator, imageSaver);
    }

    @Option(
            names = {"-w", "--width"},
            description = "Ширина изображения (по умолчанию: 1920)")
    private Integer width;

    @Option(
            names = {"-h", "--height"},
            description = "Высота изображения (по умолчанию: 1080)")
    private Integer height;

    @Option(
            names = {"--seed"},
            description = "Начальное значение генератора (по умолчанию: 5)")
    private Long seed;

    @Option(
            names = {"-i", "--iteration-count"},
            description = "Количество итераций (по умолчанию: 2500)")
    private Integer iterationCount;

    @Option(
            names = {"-o", "--output-path"},
            description = "Путь к выходному файлу (по умолчанию: result.png)")
    private String outputPath;

    @Option(
            names = {"-t", "--threads"},
            description = "Количество потоков (по умолчанию: 1)")
    private Integer threads;

    @Option(
            names = {"-ap", "--affine-params"},
            description = "Аффинные параметры: a1,b1,c1,d1,e1,f1/a2,b2,c2,d2,e2,f2")
    private String affineParams;

    @Option(
            names = {"-f", "--functions"},
            description = "Функции: name1:weight1,name2:weight2")
    private String functions;

    @Option(
            names = {"--config"},
            description = "Путь к JSON файлу конфигурации")
    private String configPath;

    @Option(
            names = {"-g", "--gamma-correction"},
            description = "Включить гамма-коррекцию (по умолчанию: false)")
    private Boolean gammaCorrection;

    @Option(
            names = {"--gamma"},
            description = "Значение гаммы для коррекции (по умолчанию: 2.2)")
    private Double gamma;

    @Option(
            names = {"-s", "--symmetry-level"},
            description = "Уровень симметрии N (повороты вокруг центра, по умолчанию: отключено)")
    private Integer symmetryLevel;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        try {
            FractalConfig config = loadConfig();
            fractalService.generateFractal(config);
        } catch (Exception e) {
            LOGGER.error("Ошибка при генерации фрактала", e);
            throw new RuntimeException("Генерация фрактала не удалась", e);
        }
    }

    private FractalConfig loadConfig() {
        // Начинаем с значений по умолчанию
        FractalConfig config = FractalConfig.defaults();

        // Загружаем из JSON файла, если указан (приоритет: CLI > JSON > defaults)
        if (configPath != null) {
            try {
                FractalConfig jsonConfig = fractalService.loadConfigFromFile(configPath);
                config = config.merge(jsonConfig);
                LOGGER.info("Конфигурация загружена из файла: {}", configPath);
            } catch (IOException e) {
                throw new UncheckedIOException("Не удалось загрузить файл конфигурации: " + configPath, e);
            }
        }

        // Переопределяем параметрами CLI
        FractalConfig cliConfig = buildConfigFromCli();
        config = config.merge(cliConfig);

        return config;
    }

    private FractalConfig buildConfigFromCli() {
        Size size = null;
        if (width != null || height != null) {
            size = new Size(width != null ? width : 1920, height != null ? height : 1080);
        }

        ConfigParser parser = new ConfigParser();
        var functionList = functions != null ? parser.parseFunctions(functions) : null;
        var affineList = affineParams != null ? parser.parseAffineParams(affineParams) : null;

        return new FractalConfig(
                size,
                iterationCount,
                outputPath,
                threads,
                seed,
                functionList,
                affineList,
                gammaCorrection,
                gamma,
                symmetryLevel);
    }
}
