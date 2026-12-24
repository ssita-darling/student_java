package edu.course.lab08;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CallablePreparationTest {
    @Test void receivesResultsInSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), CallablePreparation.runThreeTasks());
    }
}
