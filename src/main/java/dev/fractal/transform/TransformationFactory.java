package dev.fractal.transform;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Фабрика для создания экземпляров трансформаций по имени. */
public class TransformationFactory {
    private final Map<String, Transformation> transformations;

    public TransformationFactory() {
        this.transformations = new HashMap<>();
        initializeTransformations();
    }

    private void initializeTransformations() {
        transformations.put("linear", new LinearTransformation());
        transformations.put("swirl", new SwirlTransformation());
        transformations.put("horseshoe", new HorseshoeTransformation());
        transformations.put("polar", new PolarTransformation());
        transformations.put("spherical", new SphericalTransformation());
    }

    /**
     * Получает трансформацию по имени.
     *
     * @param name имя трансформации
     * @return экземпляр трансформации
     * @throws IllegalArgumentException если имя трансформации неизвестно
     */
    public Transformation getTransformation(String name) {
        Transformation transform = transformations.get(name.toLowerCase());
        if (transform == null) {
            throw new IllegalArgumentException("Неизвестная трансформация: " + name);
        }
        return transform;
    }

    /**
     * Возвращает все доступные имена трансформаций.
     *
     * @return множество имен трансформаций
     */
    public Set<String> getAvailableTransformations() {
        return transformations.keySet();
    }
}
