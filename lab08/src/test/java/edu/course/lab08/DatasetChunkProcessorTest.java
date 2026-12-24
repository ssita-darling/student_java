package edu.course.lab08;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatasetChunkProcessorTest {
    @Test void calculatesSumAndMean() {
        ChunkStatistics stats = DatasetChunkProcessor.analyze(new double[] {2, 4, 6});
        assertEquals(12.0, stats.sum(), 1e-9);
        assertEquals(4.0, stats.mean(), 1e-9);
    }
    @Test void rejectsInvalidChunks() {
        assertThrows(IllegalArgumentException.class, () -> DatasetChunkProcessor.analyze(null));
        assertThrows(IllegalArgumentException.class, () -> DatasetChunkProcessor.analyze(new double[0]));
        assertThrows(IllegalArgumentException.class, () -> DatasetChunkProcessor.analyze(new double[] {1, Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> DatasetChunkProcessor.analyze(new double[] {Double.POSITIVE_INFINITY}));
    }
}
