package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** Последовательная обработка данных с помощью Stream API. */
public final class DataAnalytics {

    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        Objects.requireNonNull(samples, "samples");
        Objects.requireNonNull(status, "status");
        return samples.stream().map(Objects::requireNonNull)
                .filter(s -> s.getStatus() == status)
                .toList();
    }

    /** Удаляет пробелы по краям, переводит метки в верхний регистр и сортирует по алфавиту, сохраняя повторы. */
    public List<String> sortedNormalizedLabels(List<DataSample> samples) {
        Objects.requireNonNull(samples, "samples");
        return samples.stream().map(Objects::requireNonNull)
                .map(DataSample::getLabel)
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    /** Для направления ИИ группировка выполняется по источникам наблюдений. */
    public Map<String, Long> countBySource(List<DataSample> samples) {
        Objects.requireNonNull(samples, "samples");
        return samples.stream().map(Objects::requireNonNull)
                .collect(Collectors.groupingBy(DataSample::getSource, Collectors.counting()));
    }

    /** При одинаковом числе признаков сравнивает наблюдения по идентификатору. */
    public Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        Objects.requireNonNull(samples, "samples");
        return samples.stream().map(Objects::requireNonNull)
                .max(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId));
    }

    /** Возвращает новый список, отсортированный по числу признаков, затем по идентификатору. */
    public List<DataSample> sortedByFeatureCountThenId(List<DataSample> samples) {
        Objects.requireNonNull(samples, "samples");
        return samples.stream().map(Objects::requireNonNull)
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId))
                .toList();
    }
}
