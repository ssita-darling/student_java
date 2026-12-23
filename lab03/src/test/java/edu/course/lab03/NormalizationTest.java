package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NormalizationTest {

    // ---------- MinMaxNormalization ----------

    @Test
    void minMaxScalesToZeroOneRange() {
        NormalizationStrategy strategy = new MinMaxNormalization();

        double[] result = strategy.normalize(new double[] {2.0, 4.0, 6.0});

        assertArrayEquals(new double[] {0.0, 0.5, 1.0}, result, 1e-9);
    }

    @Test
    void minMaxReturnsZerosForEqualValues() {
        NormalizationStrategy strategy = new MinMaxNormalization();

        double[] result = strategy.normalize(new double[] {5.0, 5.0});

        assertArrayEquals(new double[] {0.0, 0.0}, result, 1e-9);
    }

    @Test
    void minMaxDoesNotChangeInput() {
        double[] input = {2.0, 4.0, 6.0};

        new MinMaxNormalization().normalize(input);

        assertArrayEquals(new double[] {2.0, 4.0, 6.0}, input, 1e-9);
    }

    @Test
    void minMaxRejectsEmptyArray() {
        assertThrows(IllegalArgumentException.class,
                () -> new MinMaxNormalization().normalize(new double[0]));
    }

    // ---------- MeanCenteringNormalization ----------

    @Test
    void meanCenteringSubtractsMean() {
        NormalizationStrategy strategy = new MeanCenteringNormalization();

        double[] result = strategy.normalize(new double[] {1.0, 2.0, 3.0});

        assertArrayEquals(new double[] {-1.0, 0.0, 1.0}, result, 1e-9);
    }

    @Test
    void meanCenteringDoesNotChangeInput() {
        double[] input = {1.0, 2.0, 3.0};

        new MeanCenteringNormalization().normalize(input);

        assertArrayEquals(new double[] {1.0, 2.0, 3.0}, input, 1e-9);
    }

    @Test
    void meanCenteringRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new MeanCenteringNormalization().normalize(null));
    }

    // ---------- FeatureProcessor: замена стратегии ----------

    @Test
    void processorUsesGivenStrategy() {
        double[] features = {2.0, 4.0, 6.0};
        FeatureProcessor minMax = new FeatureProcessor(new MinMaxNormalization());
        FeatureProcessor centering = new FeatureProcessor(new MeanCenteringNormalization());

        assertArrayEquals(new double[] {0.0, 0.5, 1.0}, minMax.process(features), 1e-9);
        assertArrayEquals(new double[] {-2.0, 0.0, 2.0}, centering.process(features), 1e-9);
    }
}
