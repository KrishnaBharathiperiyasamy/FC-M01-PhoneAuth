package com.fcm01.phoneauth.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.data.UserRepository;
import com.fcm01.phoneauth.databinding.ActivitySplashBinding;
import com.fcm01.phoneauth.model.UserProfile;
import com.fcm01.phoneauth.ui.profile.DashboardActivity;
import com.fcm01.phoneauth.ui.profile.RegisterActivity;
import com.fcm01.phoneauth.utils.BiometricHelper;
import com.fcm01.phoneauth.utils.BiometricPreferences;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Entry-point splash screen that checks the persisted Firebase Auth session
 * and enforces optional biometric unlock before routing to Dashboard or Login.
 */
public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private FirebaseAuth firebaseAuth;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();

        binding.btnUnlock.setOnClickListener(v -> promptBiometricUnlock());
        binding.btnSignOut.setOnClickListener(v -> performSecureLogout());
        binding.btnRetry.setOnClickListener(v -> {
            FirebaseUser user = firebaseAuth.getCurrentUser();
            if (user != null) {
                routeAuthenticatedUser(user.getUid());
            } else {
                navigateToLogin();
            }
        });

        checkAuthState();
    }

    private void checkAuthState() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        if (BiometricPreferences.isBiometricEnabled(this, currentUser.getUid())
                && BiometricHelper.canAuthenticate(this)) {
            promptBiometricUnlock();
        } else {
            routeAuthenticatedUser(currentUser.getUid());
        }
    }

    private void promptBiometricUnlock() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.layoutBiometricActions.setVisibility(View.GONE);
        binding.tvStatus.setText(R.string.biometric_prompt_unlock_subtitle);

        BiometricHelper.authenticate(
                this,
                getString(R.string.biometric_prompt_title),
                getString(R.string.biometric_prompt_unlock_subtitle),
                new BiometricHelper.BiometricCallback() {
                    @Override
                    public void onSuccess() {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            routeAuthenticatedUser(user.getUid());
                        } else {
                            navigateToLogin();
                        }
                    }

                    @Override
                    public void onFailed() {
                        binding.tvStatus.setText(R.string.biometric_failed_try_again);
                    }

                    @Override
                    public void onError(int errorCode, @NonNull String errorMessage) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.layoutBiometricActions.setVisibility(View.VISIBLE);
                        binding.tvStatus.setText(errorMessage);
                    }
                }
        );
    }

    private void routeAuthenticatedUser(@NonNull String uid) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.layoutBiometricActions.setVisibility(View.GONE);
        binding.btnRetry.setVisibility(View.GONE);
        binding.tvStatus.setText(R.string.splash_checking_session);

        userRepository.getUserProfile(uid, new UserRepository.ProfileCallback() {
            @Override
            public void onExists(@NonNull UserProfile profile) {
                navigateToDashboard();
            }

            @Override
            public void onNotExists() {
                navigateToRegister();
            }

            @Override
            public void onError(@NonNull Exception e) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnRetry.setVisibility(View.VISIBLE);
                String message = !TextUtils.isEmpty(e.getLocalizedMessage())
                        ? e.getLocalizedMessage()
                        : getString(R.string.error_network_or_database);
                binding.tvStatus.setText(message);
            }
        });
    }

    private void performSecureLogout() {
        BiometricPreferences.clear(this);
        firebaseAuth.signOut();
        navigateToLogin();
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
