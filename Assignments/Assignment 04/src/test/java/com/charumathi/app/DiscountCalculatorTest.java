
package com.charumathi.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();

    @Test
    void calculatesTenPercentDiscount() {
        assertEquals(2250.00,
                calculator.calculateFinalPrice(2500.00, 10.0), 0.001);
    }

    @Test
    void zeroDiscountKeepsOriginalPrice() {
        assertEquals(1000.00,
                calculator.calculateFinalPrice(1000.00, 0.0), 0.001);
    }

    @Test
    void hundredPercentDiscountProducesZero() {
        assertEquals(0.00,
                calculator.calculateFinalPrice(750.00, 100.0), 0.001);
    }

    @Test
    void rejectsNegativeOriginalPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateFinalPrice(-100.0, 10.0));
    }

    @Test
    void rejectsDiscountAboveOneHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateFinalPrice(100.0, 120.0));
    }
}
