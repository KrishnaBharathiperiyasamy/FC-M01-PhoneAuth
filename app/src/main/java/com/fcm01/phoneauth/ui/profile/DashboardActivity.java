package com.fcm01.phoneauth.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.data.UserRepository;
import com.fcm01.phoneauth.databinding.ActivityDashboardBinding;
import com.fcm01.phoneauth.model.UserProfile;
import com.fcm01.phoneauth.ui.auth.PhoneLoginActivity;
import com.fcm01.phoneauth.utils.BiometricPreferences;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Personalised dashboard displaying the authenticated user's profile from Cloud Firestore.
 */
public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private FirebaseAuth firebaseAuth;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        binding.btnRetry.setOnClickListener(v -> loadUserProfile(currentUser.getUid()));
        binding.btnViewProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        binding.btnSignOut.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    private void showLogoutConfirmationDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setPositiveButton(R.string.sign_out, (dialog, which) -> {
                    BiometricPreferences.clear(this);
                    firebaseAuth.signOut();
                    navigateToLogin();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            loadUserProfile(currentUser.getUid());
        }
    }

    private void loadUserProfile(@NonNull String uid) {
        showLoadingState();

        userRepository.getUserProfile(uid, new UserRepository.ProfileCallback() {
            @Override
            public void onExists(@NonNull UserProfile profile) {
                showProfileState(profile);
            }

            @Override
            public void onNotExists() {
                navigateToRegister();
            }

            @Override
            public void onError(@NonNull Exception e) {
                String message = !TextUtils.isEmpty(e.getLocalizedMessage())
                        ? e.getLocalizedMessage()
                        : getString(R.string.error_network_or_database);
                showErrorState(message);
            }
        });
    }

    private void showLoadingState() {
        binding.layoutLoading.setVisibility(View.VISIBLE);
        binding.cardProfile.setVisibility(View.GONE);
        binding.cardSecurityStatus.setVisibility(View.GONE);
        binding.layoutError.setVisibility(View.GONE);
    }

    private void showProfileState(@NonNull UserProfile profile) {
        binding.layoutLoading.setVisibility(View.GONE);
        binding.layoutError.setVisibility(View.GONE);
        binding.cardProfile.setVisibility(View.VISIBLE);
        binding.cardSecurityStatus.setVisibility(View.VISIBLE);

        binding.tvWelcome.setText(getString(R.string.dashboard_welcome, profile.getFullName()));
        binding.tvPhoneNumber.setText(profile.getPhoneNumber());
        binding.tvEmail.setText(profile.getEmail());
        binding.tvDob.setText(profile.getDateOfBirth());

        boolean biometricEnabled = BiometricPreferences.isBiometricEnabled(this, profile.getUid());
        binding.tvBiometricStatus.setText(biometricEnabled
                ? R.string.biometric_status_enabled
                : R.string.biometric_status_disabled);
    }

    private void showErrorState(@NonNull String message) {
        binding.layoutLoading.setVisibility(View.GONE);
        binding.cardProfile.setVisibility(View.GONE);
        binding.cardSecurityStatus.setVisibility(View.GONE);
        binding.layoutError.setVisibility(View.VISIBLE);
        binding.tvError.setText(message);
    }

    private void navigateToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, PhoneLoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
