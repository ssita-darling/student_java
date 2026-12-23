package edu.course.lab03;

/**
 * Правило расчета скидки.
 */
public interface DiscountPolicy {
    double apply(double price);
}
