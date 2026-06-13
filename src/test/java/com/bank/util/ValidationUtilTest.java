package com.bank.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ValidationUtil regex patterns.
 */
public class ValidationUtilTest {

    @Test
    public void testIsValidName() {
        assertTrue(ValidationUtil.isValidName("Aarav Sharma"));
        assertTrue(ValidationUtil.isValidName("Priya"));
        
        assertFalse(ValidationUtil.isValidName(""));
        assertFalse(ValidationUtil.isValidName("   "));
        assertFalse(ValidationUtil.isValidName("Aarav123"));
        assertFalse(ValidationUtil.isValidName("A")); // too short
    }

    @Test
    public void testIsValidEmail() {
        assertTrue(ValidationUtil.isValidEmail("aarav.sharma@example.com"));
        assertTrue(ValidationUtil.isValidEmail("priya@domain.co.in"));
        
        assertFalse(ValidationUtil.isValidEmail("aarav.sharma"));
        assertFalse(ValidationUtil.isValidEmail("priya@example"));
        assertFalse(ValidationUtil.isValidEmail("@domain.com"));
    }

    @Test
    public void testIsValidPhone() {
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertTrue(ValidationUtil.isValidPhone("+919876543210"));
        
        assertFalse(ValidationUtil.isValidPhone("1234")); // too short
        assertFalse(ValidationUtil.isValidPhone("9876543210abc")); // non-numeric characters
    }
}
