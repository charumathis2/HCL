package com.hcl.booksapi.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IsbnValidatorTest {

    private final IsbnValidator validator = new IsbnValidator();

    @Test
    void returnsTrueForValidIsbn13() {
        assertTrue(validator.isValid("9780134685991", null));
    }

    @Test
    void returnsTrueForNullDelegatingToNotBlank() {
        assertTrue(validator.isValid(null, null));
    }

    @Test
    void returnsFalseForInvalidChecksum() {
        assertFalse(validator.isValid("9780134685992", null));
    }

    @Test
    void returnsFalseForWrongLengthOrNonDigits() {
        assertFalse(validator.isValid("978013468599", null));
        assertFalse(validator.isValid("978013468599X", null));
    }
}
