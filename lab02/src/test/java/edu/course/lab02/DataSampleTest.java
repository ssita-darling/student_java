package edu.course.lab02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataSampleTest {

    private DataSample createSample() {
        return new DataSample("S-1", "cat", SampleStatus.NEW, new double[] {1.0, 2.0, 3.0});
    }

    @Test
    void createsCorrectSample() {
        DataSample sample = createSample();

        assertEquals("S-1", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals(SampleStatus.NEW, sample.getStatus());
        assertArrayEquals(new double[] {1.0, 2.0, 3.0}, sample.getFeatures(), 1e-9);
    }

    @Test
    void rejectsNullId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(null, "cat", SampleStatus.NEW, new double[] {1.0}));
    }

    @Test
    void rejectsEmptyId() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("  ", "cat", SampleStatus.NEW, new double[] {1.0}));
    }

    @Test
    void rejectsEmptyLabel() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "", SampleStatus.NEW, new double[] {1.0}));
    }

    @Test
    void rejectsNullStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", null, new double[] {1.0}));
    }

    @Test
    void rejectsEmptyFeatures() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", SampleStatus.NEW, new double[0]));
    }

    @Test
    void rejectsNaNFeature() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("S-1", "cat", SampleStatus.NEW, new double[] {Double.NaN}));
    }

    @Test
    void changeStatusMakesSampleReady() {
        DataSample sample = createSample();
        assertFalse(sample.isReady());

        sample.changeStatus(SampleStatus.READY);

        assertTrue(sample.isReady());
    }

    @Test
    void changeStatusRejectsNull() {
        DataSample sample = createSample();

        assertThrows(IllegalArgumentException.class, () -> sample.changeStatus(null));
    }

    @Test
    void calculatesAverageFeature() {
        DataSample sample = createSample();

        assertEquals(2.0, sample.averageFeature(), 1e-9);
    }

    @Test
    void changingOriginalArrayDoesNotChangeSample() {
        double[] features = {1.0, 2.0};
        DataSample sample = new DataSample("S-1", "cat", SampleStatus.NEW, features);

        features[0] = 100.0;

        assertEquals(1.0, sample.getFeatures()[0], 1e-9);
    }

    @Test
    void changingReturnedArrayDoesNotChangeSample() {
        DataSample sample = createSample();

        double[] returned = sample.getFeatures();
        returned[0] = 100.0;

        assertEquals(1.0, sample.getFeatures()[0], 1e-9);
    }
}
