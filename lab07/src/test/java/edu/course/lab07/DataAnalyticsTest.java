package edu.course.lab07;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();
    private List<DataSample> samples() {
        return new ArrayList<>(List.of(
            new DataSample("s-03", "Cat ", "camera", 8, SampleStatus.READY),
            new DataSample("s-02", "dog", "scanner", 3, SampleStatus.NEW),
            new DataSample("s-01", "bird", "camera", 3, SampleStatus.READY),
            new DataSample("s-04", "Dog", "sensor", 12, SampleStatus.PROCESSED)));
    }
    private List<String> ids(List<DataSample> items) {
        return items.stream().map(DataSample::getId).toList();
    }
    @Test void filtersByStatusAndHandlesMissingStatus() {
        assertEquals(List.of("s-03", "s-01"), ids(analytics.filterByStatus(samples(), SampleStatus.READY)));
        assertTrue(analytics.filterByStatus(List.of(), SampleStatus.NEW).isEmpty());
        assertTrue(analytics.filterByStatus(samples(), SampleStatus.PROCESSED).size() == 1);
    }
    @Test void mapsNormalizesAndSortsLabels() {
        assertEquals(List.of("BIRD", "CAT", "DOG", "DOG"), analytics.sortedNormalizedLabels(samples()));
        assertEquals(List.of(), analytics.sortedNormalizedLabels(List.of()));
    }
    @Test void groupsBySourceAndCounts() {
        assertEquals(Map.of("camera", 2L, "scanner", 1L, "sensor", 1L), analytics.countBySource(samples()));
        assertEquals(Map.of(), analytics.countBySource(List.of()));
    }
    @Test void usesOptionalForMaximumAndEmptyInput() {
        assertEquals("s-04", analytics.maxByFeatureCount(samples()).orElseThrow().getId());
        assertTrue(analytics.maxByFeatureCount(List.of()).isEmpty());
        assertEquals("solo", analytics.maxByFeatureCount(List.of(new DataSample("solo", "x", "cam", 2, SampleStatus.NEW))).orElseThrow().getId());
    }
    @Test void sortsTwoKeysWithoutMutatingInput() {
        List<DataSample> input = samples();
        List<String> oldIds = ids(input);
        List<DataSample> sorted = analytics.sortedByFeatureCountThenId(input);
        assertEquals(List.of("s-01", "s-02", "s-03", "s-04"), ids(sorted));
        assertEquals(oldIds, ids(input));
        assertNotSame(input, sorted);
    }
    @Test void handlesSingleElementAndEmptyLists() {
        DataSample only = new DataSample("solo", "only", "x", 1, SampleStatus.NEW);
        assertEquals(List.of(only), analytics.sortedByFeatureCountThenId(List.of(only)));
        assertTrue(analytics.sortedByFeatureCountThenId(List.of()).isEmpty());
        assertEquals(Map.of("x", 1L), analytics.countBySource(List.of(only)));
    }
    @Test void rejectsNullSample() {
        List<DataSample> items = new ArrayList<>();
        items.add(null);
        assertThrows(NullPointerException.class, () -> analytics.filterByStatus(items, SampleStatus.NEW));
        assertThrows(NullPointerException.class, () -> analytics.sortedNormalizedLabels(items));
        assertThrows(NullPointerException.class, () -> analytics.countBySource(items));
        assertThrows(NullPointerException.class, () -> analytics.maxByFeatureCount(items));
        assertThrows(NullPointerException.class, () -> analytics.sortedByFeatureCountThenId(items));
    }
}
