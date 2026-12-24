package edu.course.lab07;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataSampleTest {
    @Test void exposesObservationFields() {
        DataSample s = new DataSample("s-1", "cat", "camera", 8, SampleStatus.READY);
        assertEquals("s-1", s.getId());
        assertEquals("cat", s.getLabel());
        assertEquals("camera", s.getSource());
        assertEquals(8, s.getFeatureCount());
        assertEquals(SampleStatus.READY, s.getStatus());
    }
    @Test void rejectsInvalidFields() {
        assertThrows(IllegalArgumentException.class, () -> new DataSample("", "cat", "camera", 1, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("id", " ", "camera", 1, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("id", "cat", " ", 1, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("id", "cat", "camera", 0, SampleStatus.NEW));
        assertThrows(IllegalArgumentException.class, () -> new DataSample("id", "cat", "camera", 1, null));
    }
}
