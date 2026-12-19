package com.fcm01.phoneauth.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

/**
 * Helper for checking device biometric/credential availability and showing AndroidX BiometricPrompt.
 */
public final class BiometricHelper {

    public interface BiometricCallback {
        void onSuccess();
        void onFailed();
        void onError(int errorCode, @NonNull String errorMessage);
    }

    private static final int ALLOWED_AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.DEVICE_CREDENTIAL;

    private BiometricHelper() {
        // Utility class
    }

    public static boolean canAuthenticate(@NonNull Context context) {
        BiometricManager biometricManager = BiometricManager.from(context);
        return biometricManager.canAuthenticate(ALLOWED_AUTHENTICATORS)
                == BiometricManager.BIOMETRIC_SUCCESS;
    }

    public static int getAvailabilityCode(@NonNull Context context) {
        return BiometricManager.from(context).canAuthenticate(ALLOWED_AUTHENTICATORS);
    }

    public static void authenticate(
            @NonNull FragmentActivity activity,
            @NonNull String title,
            @NonNull String subtitle,
            @NonNull BiometricCallback callback
    ) {
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
                .build();

        BiometricPrompt biometricPrompt = new BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        callback.onFailed();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        callback.onError(errorCode, errString.toString());
                    }
                }
        );

        biometricPrompt.authenticate(promptInfo);
    }
}
