package edu.course.lab06;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Set;

/** Строит сводную аналитику по наблюдениям с помощью обычных циклов и коллекций. */
public final class SampleAnalytics {

    /** Возвращает количество наблюдений для каждого встретившегося статуса. */
    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("samples must not contain null");
            }
            counts.put(sample.getStatus(), counts.getOrDefault(sample.getStatus(), 0) + 1);
        }
        return counts;
    }

    /** Возвращает уникальные источники в порядке первого появления. */
    public Set<String> uniqueSources(List<DataSample> samples) {
        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("samples must not contain null");
            }
            sources.add(sample.getSource());
        }
        return sources;
    }

    /**
     * Создает новый список: сначала по количеству признаков,
     * затем по идентификатору. Исходный список не изменяется.
     */
    public List<DataSample> sortedByFeatureCount(List<DataSample> samples) {
        List<DataSample> sorted = new ArrayList<>(samples);
        for (DataSample sample : sorted) {
            if (sample == null) {
                throw new IllegalArgumentException("samples must not contain null");
            }
        }
        sorted.sort(Comparator.comparingInt(DataSample::getFeatureCount)
                .thenComparing(DataSample::getId));
        return sorted;
    }
}