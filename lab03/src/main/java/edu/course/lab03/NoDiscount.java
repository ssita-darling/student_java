package edu.course.lab03;

/**
 * Скидки нет: цена остается прежней.
 */
public final class NoDiscount implements DiscountPolicy {

    @Override
    public double apply(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
        return price;
    }
}
