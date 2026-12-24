package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Подготовительное задание: обработка строк без изменения исходного списка. */
public final class StringPipeline {
    private StringPipeline() { }

    public static List<String> normalizeAndSort(List<String> strings) {
        Objects.requireNonNull(strings, "strings");
        return strings.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
