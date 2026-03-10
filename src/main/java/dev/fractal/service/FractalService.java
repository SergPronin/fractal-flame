package dev.fractal.service;

import dev.fractal.generator.FractalGenerator;
import dev.fractal.model.FractalConfig;
import dev.fractal.parser.ConfigParser;
import dev.fractal.util.ImageSaver;
import dev.fractal.validator.ConfigValidator;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Сервис для координации процесса генерации фрактала. */
public class FractalService {
    private static final Logger LOGGER = LoggerFactory.getLogger(FractalService.class);

    private final ConfigParser configParser;
    private final ConfigValidator validator;
    private final ImageSaver imageSaver;

    public FractalService(ConfigParser configParser, ConfigValidator validator, ImageSaver imageSaver) {
        this.configParser = configParser;
        this.validator = validator;
        this.imageSaver = imageSaver;
    }

    /**
     * Генерирует изображение фрактала из конфигурации.
     *
     * @param config конфигурация фрактала
     * @return сгенерированное изображение
     * @throws IllegalArgumentException если конфигурация неверна
     * @throws RuntimeException если генерация не удалась
     */
    public BufferedImage generateFractal(FractalConfig config) {
        // Валидация конфигурации
        List<String> errors = validator.validate(config);
        if (!errors.isEmpty()) {
            LOGGER.error("Валидация конфигурации не прошла:");
            for (String error : errors) {
                LOGGER.error("Ошибка: {}", error);
            }
            throw new IllegalArgumentException("Неверная конфигурация");
        }

        LOGGER.info("Конфигурация загружена и проверена");
        LOGGER.debug("Конфигурация: {}", config);

        // Генерация фрактала
        FractalGenerator generator = new FractalGenerator(config);
        long startTime = System.currentTimeMillis();
        BufferedImage image = generator.generate();
        long endTime = System.currentTimeMillis();

        LOGGER.info("Генерация завершена за {} мс", endTime - startTime);

        // Сохранение изображения
        try {
            imageSaver.saveImage(image, config.outputPath());
            LOGGER.info("Генерация фрактального пламени успешно завершена!");
        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить изображение", e);
        }

        return image;
    }

    /**
     * Загружает конфигурацию из JSON файла.
     *
     * @param configPath путь к JSON файлу конфигурации
     * @return загруженная конфигурация
     * @throws IOException если файл не может быть прочитан
     */
    public FractalConfig loadConfigFromFile(String configPath) throws IOException {
        return configParser.parseJsonConfig(configPath);
    }
}
