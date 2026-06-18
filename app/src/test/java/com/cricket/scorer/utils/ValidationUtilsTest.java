package com.cricket.scorer.utils;

import org.junit.Ignore;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for ValidationUtils - covers all validation methods end-to-end.
 *
 * Note: Email validation tests use android.util.Patterns which requires
 * Android framework. Those tests are marked @Ignore for unit tests and
 * should be run as instrumented tests (androidTest).
 */
public class ValidationUtilsTest {

    // ==================== Email Validation ====================
    // Note: Patterns.EMAIL_ADDRESS is an Android framework class not available in JUnit.
    // These tests must be run as instrumented tests on a device/emulator.

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withValidEmail_returnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
    }

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withValidComplexEmail_returnsTrue() {
        assertTrue(ValidationUtils.isValidEmail("user.name+tag@domain.co.in"));
    }

    @Test
    public void isValidEmail_withNull_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withEmpty_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail(""));
    }

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withNoAtSign_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("userexample.com"));
    }

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withNoDomain_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user@"));
    }

    @Ignore("Requires Android framework - android.util.Patterns not available in JUnit")
    @Test
    public void isValidEmail_withSpaces_returnsFalse() {
        assertFalse(ValidationUtils.isValidEmail("user @example.com"));
    }

    // ==================== Phone Validation ====================

    @Test
    public void isValidPhone_withValidPhone_returnsTrue() {
        assertTrue(ValidationUtils.isValidPhone("9876543210"));
    }

    @Test
    public void isValidPhone_withLongerPhone_returnsTrue() {
        assertTrue(ValidationUtils.isValidPhone("919876543210"));
    }

    @Test
    public void isValidPhone_withNull_returnsFalse() {
        assertFalse(ValidationUtils.isValidPhone(null));
    }

    @Test
    public void isValidPhone_withEmpty_returnsFalse() {
        assertFalse(ValidationUtils.isValidPhone(""));
    }

    @Test
    public void isValidPhone_withShortPhone_returnsFalse() {
        assertFalse(ValidationUtils.isValidPhone("12345"));
    }

    @Test
    public void isValidPhone_withLetters_returnsFalse() {
        assertFalse(ValidationUtils.isValidPhone("98765abcde"));
    }

    @Test
    public void isValidPhone_withSpecialChars_returnsFalse() {
        assertFalse(ValidationUtils.isValidPhone("+91-9876543210"));
    }

    // ==================== Password Validation ====================

    @Test
    public void isValidPassword_withValidPassword_returnsTrue() {
        assertTrue(ValidationUtils.isValidPassword("password123"));
    }

    @Test
    public void isValidPassword_withExactly6Chars_returnsTrue() {
        assertTrue(ValidationUtils.isValidPassword("123456"));
    }

    @Test
    public void isValidPassword_withNull_returnsFalse() {
        assertFalse(ValidationUtils.isValidPassword(null));
    }

    @Test
    public void isValidPassword_withEmpty_returnsFalse() {
        assertFalse(ValidationUtils.isValidPassword(""));
    }

    @Test
    public void isValidPassword_withShortPassword_returnsFalse() {
        assertFalse(ValidationUtils.isValidPassword("12345"));
    }

    // ==================== Name Validation ====================

    @Test
    public void isValidName_withValidName_returnsTrue() {
        assertTrue(ValidationUtils.isValidName("John Doe"));
    }

    @Test
    public void isValidName_withSingleWord_returnsTrue() {
        assertTrue(ValidationUtils.isValidName("Virat"));
    }

    @Test
    public void isValidName_withTwoChars_returnsTrue() {
        assertTrue(ValidationUtils.isValidName("AB"));
    }

    @Test
    public void isValidName_withNull_returnsFalse() {
        assertFalse(ValidationUtils.isValidName(null));
    }

    @Test
    public void isValidName_withEmpty_returnsFalse() {
        assertFalse(ValidationUtils.isValidName(""));
    }

    @Test
    public void isValidName_withSingleChar_returnsFalse() {
        assertFalse(ValidationUtils.isValidName("A"));
    }

    @Test
    public void isValidName_withNumbers_returnsFalse() {
        assertFalse(ValidationUtils.isValidName("John123"));
    }

    @Test
    public void isValidName_withSpecialChars_returnsFalse() {
        assertFalse(ValidationUtils.isValidName("John@Doe"));
    }

    // ==================== Team Name Validation ====================

    @Test
    public void isValidTeamName_withValidName_returnsTrue() {
        assertTrue(ValidationUtils.isValidTeamName("Mumbai Indians"));
    }

    @Test
    public void isValidTeamName_withTwoChars_returnsTrue() {
        assertTrue(ValidationUtils.isValidTeamName("MI"));
    }

    @Test
    public void isValidTeamName_withNull_returnsFalse() {
        assertFalse(ValidationUtils.isValidTeamName(null));
    }

    @Test
    public void isValidTeamName_withSingleChar_returnsFalse() {
        assertFalse(ValidationUtils.isValidTeamName("M"));
    }

    // ==================== Jersey Number Validation ====================

    @Test
    public void isValidJerseyNumber_withZero_returnsTrue() {
        assertTrue(ValidationUtils.isValidJerseyNumber(0));
    }

    @Test
    public void isValidJerseyNumber_with99_returnsTrue() {
        assertTrue(ValidationUtils.isValidJerseyNumber(99));
    }

    @Test
    public void isValidJerseyNumber_withMidRange_returnsTrue() {
        assertTrue(ValidationUtils.isValidJerseyNumber(18));
    }

    @Test
    public void isValidJerseyNumber_withNegative_returnsFalse() {
        assertFalse(ValidationUtils.isValidJerseyNumber(-1));
    }

    @Test
    public void isValidJerseyNumber_with100_returnsFalse() {
        assertFalse(ValidationUtils.isValidJerseyNumber(100));
    }
}

