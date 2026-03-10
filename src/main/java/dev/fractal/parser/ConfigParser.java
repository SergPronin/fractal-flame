package dev.fractal.parser;

import dev.fractal.model.AffineParams;
import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Парсер для конфигурационных файлов и аргументов CLI. */
public class ConfigParser {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigParser.class);
    private final ObjectMapper objectMapper;

    public ConfigParser() {
        this.objectMapper = new ObjectMapper();
    }

    public ConfigParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Парсит JSON файл конфигурации.
     *
     * @param configPath путь к JSON файлу конфигурации
     * @return распарсенная конфигурация
     * @throws IOException если файл не может быть прочитан
     */
    public FractalConfig parseJsonConfig(String configPath) throws IOException {
        LOGGER.info("Загрузка конфигурации из файла: {}", configPath);
        Path path = Path.of(configPath);
        return objectMapper.readValue(path.toFile(), FractalConfig.class);
    }

    /**
     * Парсит аффинные параметры из строкового формата: a1,b1,c1,d1,e1,f1/a2,b2,c2,d2,e2,f2
     *
     * @param affineParamsStr строковое представление
     * @return список аффинных параметров
     */
    public List<AffineParams> parseAffineParams(String affineParamsStr) {
        if (affineParamsStr == null || affineParamsStr.isEmpty()) {
            return List.of();
        }

        List<AffineParams> params = new ArrayList<>();
        String[] parts = affineParamsStr.split("/");
        for (String part : parts) {
            String[] values = part.split(",");
            if (values.length != 6) {
                throw new IllegalArgumentException(
                        "Неверный формат аффинных параметров. Ожидается 6 значений, получено: " + values.length);
            }
            params.add(new AffineParams(
                    Double.parseDouble(values[0]),
                    Double.parseDouble(values[1]),
                    Double.parseDouble(values[2]),
                    Double.parseDouble(values[3]),
                    Double.parseDouble(values[4]),
                    Double.parseDouble(values[5])));
        }
        return params;
    }

    /**
     * Парсит функции из строкового формата: name1:weight1,name2:weight2
     *
     * @param functionsStr строковое представление
     * @return список конфигураций функций
     */
    public List<FunctionConfig> parseFunctions(String functionsStr) {
        if (functionsStr == null || functionsStr.isEmpty()) {
            return List.of();
        }

        List<FunctionConfig> functions = new ArrayList<>();
        String[] parts = functionsStr.split(",");
        for (String part : parts) {
            String[] nameWeight = part.split(":");
            if (nameWeight.length != 2) {
                throw new IllegalArgumentException(
                        "Неверный формат функции. Ожидается 'name:weight', получено: " + part);
            }
            functions.add(new FunctionConfig(nameWeight[0], Double.parseDouble(nameWeight[1])));
        }
        return functions;
    }
}
