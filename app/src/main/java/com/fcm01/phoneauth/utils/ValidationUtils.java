package com.fcm01.phoneauth.utils;

/**
 * Reusable input validation helpers for authentication and profile forms.
 */
public final class ValidationUtils {

    private ValidationUtils() {
        // Utility class
    }

    public static boolean isValidCountryCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        return code.trim().matches("^\\+\\d{1,4}$");
    }

    public static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        String digits = phone.trim().replaceAll("\\s+", "");
        return digits.matches("^\\d{7,15}$");
    }

    public static String formatE164(String countryCode, String phone) {
        return countryCode.trim() + phone.trim().replaceAll("\\s+", "");
    }

    public static boolean isValidOtp(String otp) {
        if (otp == null || otp.trim().isEmpty()) {
            return false;
        }
        return otp.trim().matches("^\\d{6}$");
    }

    public static boolean isValidFullName(String fullName) {
        if (fullName == null) {
            return false;
        }
        String trimmed = fullName.trim();
        return trimmed.length() >= 2
                && trimmed.length() <= 100
                && trimmed.matches("^[\\p{L} .'-]+$");
    }

    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        return trimmed.length() <= 254
                && trimmed.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidDateOfBirth(String dob) {
        if (dob == null) {
            return false;
        }
        String trimmed = dob.trim();
        if (!trimmed.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return false;
        }
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            sdf.setLenient(false);
            java.util.Date parsed = sdf.parse(trimmed);
            if (parsed == null) {
                return false;
            }
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(parsed);
            int year = cal.get(java.util.Calendar.YEAR);
            return year >= 1900 && !parsed.after(new java.util.Date());
        } catch (java.text.ParseException e) {
            return false;
        }
    }
}
