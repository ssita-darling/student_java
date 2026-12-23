package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {
    @TempDir Path tempDir;

    @Test void loadsValidUtf8FileIncludingUnicode() throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of("id;label;source;featureCount;status",
                "S-101;кошка;camera-1;128;READY"), StandardCharsets.UTF_8);
        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(1, result.getSamples().size());
        assertEquals("кошка", result.getSamples().get(0).getLabel());
        assertEquals(SampleStatus.READY, result.getSamples().get(0).getStatus());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test void returnsErrorsAndContinuesAfterInvalidRows() throws IOException {
        Path file = tempDir.resolve("mixed.txt");
        Files.write(file, List.of("id;label;source;featureCount;status",
                "S-1;cat;cam;128;READY",
                "S-2;;cam;abc;READY",
                "S-3;dog;cam;64;UNKNOWN",
                "S-4;bird;cam;32;NEW;extra",
                "S-5;fox;cam;16;PROCESSED"), StandardCharsets.UTF_8);
        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(2, result.getSamples().size());
        assertEquals(4, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals("label", result.getErrors().get(0).getField());
        assertEquals("featureCount", result.getErrors().get(1).getField());
        assertEquals("status", result.getErrors().get(2).getField());
        assertEquals("row", result.getErrors().get(3).getField());
    }

    @Test void reportsEmptyFieldsAndNonPositiveFeatureCount() throws IOException {
        Path file = tempDir.resolve("invalid.txt");
        Files.write(file, List.of("id;label;source;featureCount;status",
                "S-1;cat;;0;READY"), StandardCharsets.UTF_8);
        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(0, result.getSamples().size());
        assertEquals(2, result.getErrors().size());
    }

    @Test void rejectsInvalidHeader() throws IOException {
        Path file = tempDir.resolve("header.txt");
        Files.write(file, List.of("wrong;header"), StandardCharsets.UTF_8);
        assertThrows(DataLoadingException.class, () -> new SampleFileLoader().load(file));
    }

    @Test void wrapsMissingFileAndPreservesCause() {
        Path missing = tempDir.resolve("missing.txt");
        DataLoadingException exception = assertThrows(DataLoadingException.class,
                () -> new SampleFileLoader().load(missing));
        assertNotNull(exception.getCause());
    }
}