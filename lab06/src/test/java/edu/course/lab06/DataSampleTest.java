package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {

    @Test
    void createsObservationWithAllFields() {
        DataSample sample = new DataSample(
                "obs-1", "cat", "camera", 5, SampleStatus.READY);

        assertEquals("obs-1", sample.getId());
        assertEquals("cat", sample.getLabel());
        assertEquals("camera", sample.getSource());
        assertEquals(5, sample.getFeatureCount());
        assertEquals(SampleStatus.READY, sample.getStatus());
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample(" ", "cat", "camera", 5, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("id", "", "camera", 5, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("id", "cat", " ", 5, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("id", "cat", "camera", 0, SampleStatus.READY));
        assertThrows(IllegalArgumentException.class,
                () -> new DataSample("id", "cat", "camera", 5, null));
    }
}