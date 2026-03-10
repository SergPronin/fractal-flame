package dev.fractal.generator;

import dev.fractal.model.AffineParams;
import dev.fractal.model.FractalConfig;
import dev.fractal.model.FunctionConfig;
import dev.fractal.transform.Transformation;
import dev.fractal.transform.TransformationFactory;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Генерирует изображения фрактального пламени используя алгоритм Chaos Game. */
@SuppressFBWarnings("DMI_RANDOM_USED_ONLY_ONCE")
public class FractalGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(FractalGenerator.class);
    private static final int COLOR_CHANNELS = 3;
    private static final double COORDINATE_SCALE_FACTOR = 5.0;
    private static final int DEFAULT_BURN_IN_ITERATIONS = 200;
    private static final double BURN_IN_RATIO = 0.1;
    private static final long DEFAULT_SEED = 5L;

    private final FractalConfig config;
    private final List<TransformationInfo> transformations;
    private final Random random;
    private final double[] totalWeights;
    private final ColorMapper colorMapper;
    private final ImageRenderer imageRenderer;
    private final SymmetryApplier symmetryApplier;

    /** Информация об одной трансформации, включая аффинные параметры и функцию. */
    private static class TransformationInfo {
        final AffineParams affine;
        final Transformation function;
        final double weight;

        TransformationInfo(AffineParams affine, Transformation function, double weight) {
            this.affine = affine;
            this.function = function;
            this.weight = weight;
        }
    }

    @SuppressFBWarnings("CT_CONSTRUCTOR_THROW")
    public FractalGenerator(FractalConfig config) {
        // Конфигурация валидируется в FractalService перед созданием генератора,
        // поэтому исключения здесь не ожидаются
        if (config.functions() == null || config.functions().isEmpty()) {
            throw new IllegalArgumentException("At least one transformation function must be specified");
        }
        this.config = config;
        this.random = new Random(config.seed() != null ? config.seed() : DEFAULT_SEED);
        TransformationFactory factory = new TransformationFactory();
        this.transformations = buildTransformations(config, factory);
        this.totalWeights = calculateTotalWeights(transformations);
        this.colorMapper = new ColorMapper(transformations.size());
        this.imageRenderer = new ImageRenderer(config);
        int symmetryLevel = config.symmetryLevel() != null ? config.symmetryLevel() : 1;
        this.symmetryApplier = new SymmetryApplier(
                symmetryLevel, config.size().width(), config.size().height());
    }

    /**
     * Генерирует изображение фрактального пламени.
     *
     * @return сгенерированное изображение
     */
    public BufferedImage generate() {
        LOGGER.info("Начало генерации фрактала с {} итерациями", config.iterationCount());
        LOGGER.info(
                "Размер изображения: {}x{}",
                config.size().width(),
                config.size().height());
        LOGGER.info("Используется {} поток(ов)", config.threads());

        int width = config.size().width();
        int height = config.size().height();

        int[][][] hitCount = new int[width][height][COLOR_CHANNELS];
        double[][][] colorSum = new double[width][height][COLOR_CHANNELS];

        double x = 0.0;
        double y = 0.0;

        int burnIn = Math.min(DEFAULT_BURN_IN_ITERATIONS, (int) (config.iterationCount() * BURN_IN_RATIO));
        for (int i = 0; i < burnIn; i++) {
            int transformIdx = selectRandomTransformationIndex();
            TransformationInfo info = transformations.get(transformIdx);
            double[] transformed = applyTransformation(x, y, info);
            x = transformed[0];
            y = transformed[1];
        }

        int threads = config.threads() != null ? config.threads() : 1;
        if (threads == 1) {
            generateSingleThreaded(hitCount, colorSum, x, y);
        } else {
            generateMultiThreaded(hitCount, colorSum, x, y, threads);
        }

        return imageRenderer.render(hitCount, colorSum);
    }

    private void generateSingleThreaded(int[][][] hitCount, double[][][] colorSum, double startX, double startY) {
        double x = startX;
        double y = startY;
        int totalIterations = config.iterationCount();
        int logInterval = Math.max(1, totalIterations / 100);

        for (int i = 0; i < totalIterations; i++) {
            int transformIdx = selectRandomTransformationIndex();
            TransformationInfo info = transformations.get(transformIdx);
            double[] transformed = applyTransformation(x, y, info);
            x = transformed[0];
            y = transformed[1];

            if (i % logInterval == 0) {
                int percent = (int) (i * 100.0 / totalIterations);
                LOGGER.debug("Прогресс: {}% ({} / {})", percent, i, totalIterations);
            }

            addPoint(x, y, hitCount, colorSum, false, transformIdx);
        }

        LOGGER.info("Генерация завершена: {} итераций", totalIterations);
    }

    private void generateMultiThreaded(
            int[][][] hitCount, double[][][] colorSum, double startX, double startY, int numThreads) {
        int totalIterations = config.iterationCount();
        int iterationsPerThread = totalIterations / numThreads;
        AtomicInteger completedIterations = new AtomicInteger(0);
        int logInterval = Math.max(1, totalIterations / 100);

        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            final int iterations =
                    (t == numThreads - 1) ? totalIterations - t * iterationsPerThread : iterationsPerThread;

            final long threadSeed = config.seed() != null ? config.seed() + threadId : DEFAULT_SEED + threadId;
            Thread thread = new Thread(() -> {
                Random threadRandom = new Random(threadSeed);
                // Инициализация начальных координат с небольшим случайным смещением
                double x = startX + (threadRandom.nextDouble() - 0.5) * 0.1;
                double y = startY + (threadRandom.nextDouble() - 0.5) * 0.1;

                for (int i = 0; i < iterations; i++) {
                    // Random используется многократно в цикле через selectRandomTransformationIndex
                    int transformIdx = selectRandomTransformationIndex(threadRandom);
                    TransformationInfo info = transformations.get(transformIdx);
                    double[] transformed = applyTransformation(x, y, info);
                    x = transformed[0];
                    y = transformed[1];

                    addPoint(x, y, hitCount, colorSum, true, transformIdx);

                    int completed = completedIterations.incrementAndGet();
                    if (completed % logInterval == 0) {
                        int percent = (int) (completed * 100.0 / totalIterations);
                        LOGGER.debug("Прогресс: {}% ({} / {})", percent, completed, totalIterations);
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Поток прерван", e);
            }
        }

        LOGGER.info("Многопоточная генерация завершена: {} итераций в {} потоков", totalIterations, numThreads);
    }

    private void addPoint(
            double x,
            double y,
            int[][][] hitCount,
            double[][][] colorSum,
            boolean useSynchronization,
            int transformIndex) {
        int width = config.size().width();
        int height = config.size().height();

        double scale = Math.min(width, height) / COORDINATE_SCALE_FACTOR;
        int imgX = (int) (width / 2.0 + x * scale);
        int imgY = (int) (height / 2.0 + y * scale);

        if (imgX >= 0 && imgX < width && imgY >= 0 && imgY < height) {
            double[] color = colorMapper.getColor(transformIndex, x, y);
            double r = color[0];
            double g = color[1];
            double b = color[2];

            if (useSynchronization) {
                synchronized (this) {
                    PointArrayUtils.addPointToArrays(imgX, imgY, r, g, b, hitCount, colorSum);
                }
            } else {
                PointArrayUtils.addPointToArrays(imgX, imgY, r, g, b, hitCount, colorSum);
            }

            if (config.symmetryLevel() != null && config.symmetryLevel() > 1) {
                symmetryApplier.applySymmetry(imgX, imgY, r, g, b, hitCount, colorSum, useSynchronization);
            }
        }
    }

    private int selectRandomTransformationIndex() {
        return selectRandomTransformationIndex(random);
    }

    private int selectRandomTransformationIndex(Random rng) {
        double randomValue = rng.nextDouble() * totalWeights[totalWeights.length - 1];
        for (int i = 0; i < transformations.size(); i++) {
            if (randomValue < totalWeights[i]) {
                return i;
            }
        }
        return transformations.size() - 1;
    }

    private double[] applyTransformation(double x, double y, TransformationInfo info) {
        double newX = info.affine.a() * x + info.affine.b() * y + info.affine.c();
        double newY = info.affine.d() * x + info.affine.e() * y + info.affine.f();
        return info.function.transform(newX, newY);
    }

    private List<TransformationInfo> buildTransformations(FractalConfig config, TransformationFactory factory) {
        List<TransformationInfo> result = new ArrayList<>();

        List<FunctionConfig> functions = config.functions();
        List<AffineParams> affineParams = config.affineParams();

        for (int i = 0; i < functions.size(); i++) {
            FunctionConfig func = functions.get(i);
            Transformation transform = factory.getTransformation(func.name());

            AffineParams affine;
            if (affineParams != null && i < affineParams.size()) {
                affine = affineParams.get(i);
            } else {
                double angle = 2.0 * Math.PI * i / functions.size();
                double scale = 0.6 + 0.2 * (i % 3) / 2.0;
                double cos = Math.cos(angle) * scale;
                double sin = Math.sin(angle) * scale;
                double offsetX = 0.3 * Math.cos(angle + Math.PI / 4);
                double offsetY = 0.3 * Math.sin(angle + Math.PI / 4);

                affine = new AffineParams(cos, -sin, offsetX, sin, cos, offsetY);
            }

            result.add(new TransformationInfo(affine, transform, func.weight()));
        }

        return result;
    }

    private double[] calculateTotalWeights(List<TransformationInfo> transformations) {
        double[] cumulative = new double[transformations.size()];
        double sum = 0.0;
        for (int i = 0; i < transformations.size(); i++) {
            sum += transformations.get(i).weight;
            cumulative[i] = sum;
        }
        return cumulative;
    }
}
