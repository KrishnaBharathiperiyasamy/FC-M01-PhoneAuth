package com.fcm01.phoneauth.utils;

import org.junit.Test;
import static org.junit.Assert.*;

public class ValidationUtilsTest {

    @Test
    public void validCountryCode_returnsTrue() {
        assertTrue(ValidationUtils.isValidCountryCode("+91"));
        assertTrue(ValidationUtils.isValidCountryCode("+1"));
        assertFalse(ValidationUtils.isValidCountryCode("91"));
        assertFalse(ValidationUtils.isValidCountryCode(""));
    }

    @Test
    public void validPhoneNumber_returnsTrue() {
        assertTrue(ValidationUtils.isValidPhoneNumber("9876543210"));
        assertFalse(ValidationUtils.isValidPhoneNumber("12345"));
        assertFalse(ValidationUtils.isValidPhoneNumber(""));
    }

    @Test
    public void validOtp_returnsTrue() {
        assertTrue(ValidationUtils.isValidOtp("123456"));
        assertFalse(ValidationUtils.isValidOtp("12345"));
        assertFalse(ValidationUtils.isValidOtp("abcdef"));
    }

    @Test
    public void validFullName_returnsExpected() {
        assertTrue(ValidationUtils.isValidFullName("Aarav Sharma"));
        assertTrue(ValidationUtils.isValidFullName("O'Connor"));
        assertFalse(ValidationUtils.isValidFullName("A"));
        assertFalse(ValidationUtils.isValidFullName(""));
        assertFalse(ValidationUtils.isValidFullName(null));
        assertFalse(ValidationUtils.isValidFullName("User123"));
    }

    @Test
    public void validEmail_returnsExpected() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"));
        assertTrue(ValidationUtils.isValidEmail("first.last+tag@domain.co.in"));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail("user@"));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void validDateOfBirth_returnsExpected() {
        assertTrue(ValidationUtils.isValidDateOfBirth("1998-05-14"));
        assertFalse(ValidationUtils.isValidDateOfBirth("1998-13-01"));
        assertFalse(ValidationUtils.isValidDateOfBirth("2099-01-01"));
        assertFalse(ValidationUtils.isValidDateOfBirth("14-05-1998"));
        assertFalse(ValidationUtils.isValidDateOfBirth(""));
        assertFalse(ValidationUtils.isValidDateOfBirth(null));
    }
}
