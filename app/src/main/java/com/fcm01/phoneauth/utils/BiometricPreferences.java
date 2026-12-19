package com.fcm01.phoneauth.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

/**
 * Stores local opt-in preferences for biometric authentication.
 * Never stores biometric data, passwords, or OTPs.
 */
public final class BiometricPreferences {

    private static final String PREFS_NAME = "fcm01_biometric_prefs";
    private static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    private static final String KEY_BIOMETRIC_UID = "biometric_uid";

    private BiometricPreferences() {
        // Utility class
    }

    public static void setBiometricEnabled(@NonNull Context context, @NonNull String uid, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (enabled) {
            prefs.edit()
                    .putBoolean(KEY_BIOMETRIC_ENABLED, true)
                    .putString(KEY_BIOMETRIC_UID, uid)
                    .apply();
        } else {
            clear(context);
        }
    }

    public static boolean isBiometricEnabled(@NonNull Context context, @NonNull String uid) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean enabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
        String storedUid = prefs.getString(KEY_BIOMETRIC_UID, null);
        return enabled && uid.equals(storedUid);
    }

    public static void clear(@NonNull Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
