package dev.fractal.transform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Tests for transformation functions. */
class TransformationTest {

    @Test
    void testLinearTransformation() {
        Transformation transform = new LinearTransformation();
        double[] result = transform.transform(1.0, 2.0);
        assertThat(result).hasSize(2);
        assertThat(result[0]).isEqualTo(1.0);
        assertThat(result[1]).isEqualTo(2.0);
    }

    @Test
    void testSwirlTransformation() {
        Transformation transform = new SwirlTransformation();
        double[] result = transform.transform(1.0, 0.0);
        assertThat(result).hasSize(2);
        // Swirl should rotate the point
        assertThat(result[0]).isNotEqualTo(1.0);
        assertThat(result[1]).isNotEqualTo(0.0);
    }

    @Test
    void testHorseshoeTransformation() {
        Transformation transform = new HorseshoeTransformation();
        double[] result = transform.transform(1.0, 1.0);
        assertThat(result).hasSize(2);
        // Should transform the point
        assertThat(result[0]).isFinite();
        assertThat(result[1]).isFinite();
    }

    @Test
    void testHorseshoeTransformationAtOrigin() {
        Transformation transform = new HorseshoeTransformation();
        double[] result = transform.transform(0.0, 0.0);
        assertThat(result).hasSize(2);
        assertThat(result[0]).isEqualTo(0.0);
        assertThat(result[1]).isEqualTo(0.0);
    }

    @Test
    void testPolarTransformation() {
        Transformation transform = new PolarTransformation();
        double[] result = transform.transform(1.0, 0.0);
        assertThat(result).hasSize(2);
        assertThat(result[0]).isFinite();
        assertThat(result[1]).isFinite();
    }

    @Test
    void testSphericalTransformation() {
        Transformation transform = new SphericalTransformation();
        double[] result = transform.transform(1.0, 1.0);
        assertThat(result).hasSize(2);
        assertThat(result[0]).isFinite();
        assertThat(result[1]).isFinite();
    }

    @Test
    void testSphericalTransformationAtOrigin() {
        Transformation transform = new SphericalTransformation();
        double[] result = transform.transform(0.0, 0.0);
        assertThat(result).hasSize(2);
        assertThat(result[0]).isEqualTo(0.0);
        assertThat(result[1]).isEqualTo(0.0);
    }

    @Test
    void testTransformationFactory() {
        TransformationFactory factory = new TransformationFactory();
        assertThat(factory.getTransformation("linear")).isInstanceOf(LinearTransformation.class);
        assertThat(factory.getTransformation("swirl")).isInstanceOf(SwirlTransformation.class);
        assertThat(factory.getTransformation("horseshoe")).isInstanceOf(HorseshoeTransformation.class);
        assertThat(factory.getTransformation("polar")).isInstanceOf(PolarTransformation.class);
        assertThat(factory.getTransformation("spherical")).isInstanceOf(SphericalTransformation.class);
    }

    @Test
    void testTransformationFactoryCaseInsensitive() {
        TransformationFactory factory = new TransformationFactory();
        assertThat(factory.getTransformation("LINEAR")).isInstanceOf(LinearTransformation.class);
        assertThat(factory.getTransformation("SwIrL")).isInstanceOf(SwirlTransformation.class);
    }

    @Test
    void testTransformationFactoryUnknown() {
        TransformationFactory factory = new TransformationFactory();
        try {
            factory.getTransformation("unknown");
            assertThat(false).as("Should throw exception").isTrue();
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage()).contains("Неизвестная трансформация");
        }
    }

    @Test
    void testTransformationFactoryAvailableTransformations() {
        TransformationFactory factory = new TransformationFactory();
        var available = factory.getAvailableTransformations();
        assertThat(available).contains("linear", "swirl", "horseshoe", "polar", "spherical");
        assertThat(available.size()).isGreaterThanOrEqualTo(5);
    }
}
