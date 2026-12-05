
package com.charumathi.app;

public class Main {
    public static void main(String[] args) {

        DiscountCalculator calculator = new DiscountCalculator();

        double originalPrice = 2500.00;
        double discountPercent = 10.0;

        double finalPrice = calculator.calculateFinalPrice(
            originalPrice, discountPercent
        );

        System.out.printf("Original Price: Rs. %.2f%n", originalPrice);
        System.out.printf("Discount: %.0f%%%n", discountPercent);
        System.out.printf("Final Price: Rs. %.2f%n", finalPrice);
    }
}
