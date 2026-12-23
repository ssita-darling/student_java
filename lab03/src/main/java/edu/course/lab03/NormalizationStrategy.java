package edu.course.lab03;

/**
 * Способ нормализации вектора признаков.
 * Реализация возвращает новый массив и не изменяет входной.
 */
public interface NormalizationStrategy {
    double[] normalize(double[] values);
}
