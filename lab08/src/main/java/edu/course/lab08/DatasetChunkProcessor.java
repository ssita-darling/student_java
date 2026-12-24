package edu.course.lab08;

/** Задание для направления ИИ: вычисление суммы и среднего для числового массива. */
public final class DatasetChunkProcessor {
    private DatasetChunkProcessor() { }

    public static ChunkStatistics analyze(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("dataset chunk must not be empty");
        }
        double sum = 0;
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("chunk contains a non-finite value");
            }
            sum += value;
        }
        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException("chunk sum is not finite");
        }
        return new ChunkStatistics(sum, sum / values.length);
    }
}
