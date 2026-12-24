package edu.course.lab07;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class StringPipelineTest {
    @Test void transformsWithoutChangingOriginalList() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(input);
        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), StringPipeline.normalizeAndSort(input));
        assertEquals(original, input);
    }
    @Test void handlesEmptyInput() {
        assertTrue(StringPipeline.normalizeAndSort(List.of()).isEmpty());
    }
    @Test void sortsSameLengthAlphabetically() {
        assertEquals(List.of("ABC", "BCD"), StringPipeline.normalizeAndSort(List.of("bcd", "abc")));
    }
}
