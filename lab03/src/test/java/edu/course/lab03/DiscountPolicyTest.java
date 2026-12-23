package edu.course.lab03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscountPolicyTest {

    @Test
    void noDiscountReturnsSamePrice() {
        DiscountPolicy policy = new NoDiscount();

        assertEquals(100.0, policy.apply(100.0), 1e-9);
    }

    @Test
    void percentDiscountOf20GivesEighty() {
        DiscountPolicy policy = new PercentDiscount(20);

        assertEquals(80.0, policy.apply(100.0), 1e-9);
    }

    @Test
    void percentOutOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PercentDiscount(150));
    }

    @Test
    void negativePriceIsRejected() {
        DiscountPolicy policy = new NoDiscount();

        assertThrows(IllegalArgumentException.class, () -> policy.apply(-1.0));
    }

    @Test
    void calculatorWorksWithAnyPolicy() {
        PriceCalculator withoutDiscount = new PriceCalculator(new NoDiscount());
        PriceCalculator withDiscount = new PriceCalculator(new PercentDiscount(50));

        assertEquals(200.0, withoutDiscount.finalPrice(200.0), 1e-9);
        assertEquals(100.0, withDiscount.finalPrice(200.0), 1e-9);
    }
}
