# Fractal Flame Generator

Высокопроизводительный генератор фрактального пламени на Java. Pet-проект: Core Java, многопоточность, паттерны проектирования.

*High-performance fractal flame image generator. Core Java, multithreading, design patterns.*

## Сборка и запуск

```bash
mvn clean package
java -jar target/fractal-flame-1.0.jar -f swirl:1.0,horseshoe:0.8 -i 5000 -o result.png
```

Или через Maven:

```bash
mvn compile exec:java -Dexec.mainClass="dev.fractal.Application" -Dexec.args="-f swirl:1.0 -i 5000 -o result.png"
```

## Параметры

| Параметр | Описание |
|----------|----------|
| `-f, --functions` | Трансформации: `name:weight,name:weight` (обязательно) |
| `-i, --iteration-count` | Количество итераций (по умолчанию: 2500) |
| `-o, --output-path` | Выходной файл (по умолчанию: result.png) |
| `-w, --width` | Ширина (1920) |
| `-h, --height` | Высота (1080) |
| `-t, --threads` | Потоки (1) |
| `--config` | Путь к JSON-конфигу |
| `-g, --gamma-correction` | Гамма-коррекция |
| `-s, --symmetry-level` | N-кратная симметрия |

**Трансформации:** `linear`, `swirl`, `horseshoe`, `polar`, `spherical`

## Примеры

```bash
# Многопоточная генерация
java -jar target/fractal-flame-1.0.jar -f swirl:1.0,polar:0.8 -t 4 -i 10000 -o flame.png

# С JSON-конфигом
java -jar target/fractal-flame-1.0.jar --config config-examples/simple.json
```

## Тестирование

```bash
mvn test
mvn jacoco:report   # отчёт в target/site/jacoco/index.html
# Blackbox-тесты (после сборки):
./tests/run.sh tests/cases target/fractal-flame-1.0.jar
```

## Стек

Java 24 · Maven · JUnit 5 · AssertJ · SpotBugs · PMD · Spotless
