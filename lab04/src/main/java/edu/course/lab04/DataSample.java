package edu.course.lab04;

/**
 * Минимальная версия наблюдения для этой лабораторной.
 */
public final class DataSample {

    private final String label;

    public DataSample(String label) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be empty");
        }
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
