package edu.course.lab04;

import java.util.Objects;

/**
 * Неизменяемый ключ наблюдения: имя набора данных + номер наблюдения.
 */
public final class SampleId {

    private final String datasetName;
    private final int sampleNumber;

    public SampleId(String datasetName, int sampleNumber) {
        if (datasetName == null || datasetName.isBlank()) {
            throw new IllegalArgumentException("dataset name must not be empty");
        }
        if (sampleNumber < 0) {
            throw new IllegalArgumentException("sample number must not be negative");
        }
        this.datasetName = datasetName;
        this.sampleNumber = sampleNumber;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public int getSampleNumber() {
        return sampleNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SampleId)) {
            return false;
        }
        SampleId that = (SampleId) other;
        return sampleNumber == that.sampleNumber && datasetName.equals(that.datasetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(datasetName, sampleNumber);
    }

    @Override
    public String toString() {
        return datasetName + "#" + sampleNumber;
    }
}
