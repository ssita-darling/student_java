package edu.course.lab03;

/**
 * Min-max нормализация: переводит значения в диапазон от 0 до 1
 * по формуле (x - min) / (max - min).
 */
public final class MinMaxNormalization implements NormalizationStrategy {

    @Override
    public double[] normalize(double[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("values must not be empty");
        }
        double min = values[0];
        double max = values[0];
        for (double value : values) {
            if (value < min) {
                min = value;
            }
            if (value > max) {
                max = value;
            }
        }
        double[] result = new double[values.length];
        double range = max - min;
        if (range == 0) {
            // Все значения одинаковые: делить на ноль нельзя, возвращаем нули.
            return result;
        }
        for (int i = 0; i < values.length; i++) {
            result[i] = (values[i] - min) / range;
        }
        return result;
    }
}
