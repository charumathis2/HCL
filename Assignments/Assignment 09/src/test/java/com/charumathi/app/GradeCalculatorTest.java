
package com.charumathi.app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
            "0, F",
            "49, F",
            "50, B",
            "74, B",
            "75, A",
            "100, A"
    })
    void shouldCalculateGradeForBoundaryMarks(int marks, String expected) {
        assertEquals(expected, calculator.calculateGrade(marks));
    }

    @Test
    void shouldRejectNegativeMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateGrade(-1));
    }

    @Test
    void shouldRejectMarksAbove100() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateGrade(101));
    }
}
