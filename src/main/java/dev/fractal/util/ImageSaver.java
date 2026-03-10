package dev.fractal.util;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Утилитный класс для сохранения изображений в файлы. */
public class ImageSaver {
    private static final Logger LOGGER = LoggerFactory.getLogger(ImageSaver.class);

    public ImageSaver() {
        // Конструктор по умолчанию
    }

    /**
     * Сохраняет изображение в PNG файл.
     *
     * @param image изображение для сохранения
     * @param filePath путь к выходному файлу
     * @throws IOException если изображение не может быть сохранено
     */
    public void saveImage(BufferedImage image, String filePath) throws IOException {
        LOGGER.info("Сохранение изображения в: {}", filePath);
        Path outputPath = Path.of(filePath);
        Path parentDir = outputPath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                Files.createDirectories(parentDir);
            } catch (IOException e) {
                LOGGER.warn("Не удалось создать родительскую директорию: {}", parentDir, e);
            }
        }

        boolean success = ImageIO.write(image, "png", outputPath.toFile());
        if (!success) {
            throw new IOException("Не удалось записать PNG изображение в: " + filePath);
        }

        LOGGER.info("Изображение успешно сохранено в: {}", filePath);
    }
}
