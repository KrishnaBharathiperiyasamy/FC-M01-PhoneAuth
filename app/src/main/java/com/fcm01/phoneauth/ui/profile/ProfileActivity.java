package com.fcm01.phoneauth.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.data.UserRepository;
import com.fcm01.phoneauth.databinding.ActivityProfileBinding;
import com.fcm01.phoneauth.model.UserProfile;
import com.fcm01.phoneauth.ui.auth.PhoneLoginActivity;
import com.fcm01.phoneauth.utils.BiometricHelper;
import com.fcm01.phoneauth.utils.BiometricPreferences;
import com.fcm01.phoneauth.utils.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Displays the authenticated user's Firestore profile and manages biometric login opt-in.
 */
public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private FirebaseAuth firebaseAuth;
    private UserRepository userRepository;
    private boolean suppressSwitchListener = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        setupBiometricSwitch(currentUser.getUid());
        binding.btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class)));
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
            loadProfile(currentUser.getUid());
        }
    }

    private void setupBiometricSwitch(@NonNull String uid) {
        suppressSwitchListener = true;
        binding.switchBiometric.setChecked(BiometricPreferences.isBiometricEnabled(this, uid));
        suppressSwitchListener = false;

        binding.switchBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (suppressSwitchListener) {
                return;
            }
            if (isChecked) {
                if (!BiometricHelper.canAuthenticate(this)) {
                    UiUtils.showToast(this, getString(R.string.biometric_not_available));
                    setSwitchCheckedSilently(false);
                    return;
                }
                BiometricHelper.authenticate(
                        this,
                        getString(R.string.biometric_prompt_title),
                        getString(R.string.biometric_prompt_enable_subtitle),
                        new BiometricHelper.BiometricCallback() {
                            @Override
                            public void onSuccess() {
                                BiometricPreferences.setBiometricEnabled(ProfileActivity.this, uid, true);
                                UiUtils.showToast(ProfileActivity.this, getString(R.string.biometric_enabled));
                            }

                            @Override
                            public void onFailed() {
                                UiUtils.showToast(ProfileActivity.this, getString(R.string.biometric_failed_try_again));
                            }

                            @Override
                            public void onError(int errorCode, @NonNull String errorMessage) {
                                setSwitchCheckedSilently(false);
                                UiUtils.showToast(ProfileActivity.this, errorMessage);
                            }
                        }
                );
            } else {
                BiometricPreferences.setBiometricEnabled(this, uid, false);
                UiUtils.showToast(this, getString(R.string.biometric_disabled));
            }
        });
    }

    private void setSwitchCheckedSilently(boolean checked) {
        suppressSwitchListener = true;
        binding.switchBiometric.setChecked(checked);
        suppressSwitchListener = false;
    }

    private void loadProfile(@NonNull String uid) {
        UiUtils.setLoading(binding.progressBar, true, binding.btnEditProfile, binding.switchBiometric);

        userRepository.getUserProfile(uid, new UserRepository.ProfileCallback() {
            @Override
            public void onExists(@NonNull UserProfile profile) {
                UiUtils.setLoading(binding.progressBar, false, binding.btnEditProfile, binding.switchBiometric);
                binding.cardProfile.setVisibility(View.VISIBLE);
                binding.tvAvatarInitials.setText(extractInitials(profile.getFullName()));
                binding.tvFullName.setText(profile.getFullName());
                binding.tvPhoneNumber.setText(profile.getPhoneNumber());
                binding.tvEmail.setText(profile.getEmail());
                binding.tvDob.setText(profile.getDateOfBirth());
            }

            @Override
            public void onNotExists() {
                UiUtils.setLoading(binding.progressBar, false, binding.btnEditProfile, binding.switchBiometric);
                Intent intent = new Intent(ProfileActivity.this, RegisterActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(@NonNull Exception e) {
                UiUtils.setLoading(binding.progressBar, false, binding.btnEditProfile, binding.switchBiometric);
                String message = !TextUtils.isEmpty(e.getLocalizedMessage())
                        ? e.getLocalizedMessage()
                        : getString(R.string.error_network_or_database);
                UiUtils.showToast(ProfileActivity.this, message);
            }
        });
    }

    private String extractInitials(String fullName) {
        if (TextUtils.isEmpty(fullName)) {
            return "U";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(java.util.Locale.US);
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(java.util.Locale.US);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, PhoneLoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
