package com.fcm01.phoneauth.utils;

import android.content.Context;
import android.view.View;
import android.widget.Toast;

/**
 * Reusable UI helpers for loading states and user feedback.
 */
public final class UiUtils {

    private UiUtils() {
        // Utility class
    }

    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void setLoading(View progressBar, boolean isLoading, View... viewsToToggle) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        for (View view : viewsToToggle) {
            if (view != null) {
                view.setEnabled(!isLoading);
            }
        }
    }
}
