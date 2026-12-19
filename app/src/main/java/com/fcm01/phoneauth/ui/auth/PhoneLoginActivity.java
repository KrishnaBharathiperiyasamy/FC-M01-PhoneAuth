package com.fcm01.phoneauth.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.databinding.ActivityPhoneLoginBinding;
import com.fcm01.phoneauth.ui.profile.DashboardActivity;
import com.fcm01.phoneauth.utils.BiometricHelper;
import com.fcm01.phoneauth.utils.BiometricPreferences;
import com.fcm01.phoneauth.utils.UiUtils;
import com.fcm01.phoneauth.utils.ValidationUtils;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

/**
 * Entry point for phone number login using Firebase Phone Authentication.
 */
public class PhoneLoginActivity extends AppCompatActivity {

    private ActivityPhoneLoginBinding binding;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPhoneLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();

        binding.btnSendOtp.setOnClickListener(v -> attemptSendOtp());
        setupBiometricLoginOption();
    }

    private void setupBiometricLoginOption() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null
                && BiometricPreferences.isBiometricEnabled(this, currentUser.getUid())
                && BiometricHelper.canAuthenticate(this)) {
            binding.btnBiometricLogin.setVisibility(View.VISIBLE);
            binding.btnBiometricLogin.setOnClickListener(v -> BiometricHelper.authenticate(
                    this,
                    getString(R.string.biometric_prompt_title),
                    getString(R.string.biometric_prompt_unlock_subtitle),
                    new BiometricHelper.BiometricCallback() {
                        @Override
                        public void onSuccess() {
                            Intent intent = new Intent(PhoneLoginActivity.this, DashboardActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }

                        @Override
                        public void onFailed() {
                            UiUtils.showToast(PhoneLoginActivity.this,
                                    getString(R.string.biometric_failed_try_again));
                        }

                        @Override
                        public void onError(int errorCode, @NonNull String errorMessage) {
                            UiUtils.showToast(PhoneLoginActivity.this, errorMessage);
                        }
                    }
            ));
        } else {
            binding.btnBiometricLogin.setVisibility(View.GONE);
        }
    }

    private void attemptSendOtp() {
        String countryCode = binding.etCountryCode.getText() != null
                ? binding.etCountryCode.getText().toString().trim() : "";
        String phone = binding.etPhoneNumber.getText() != null
                ? binding.etPhoneNumber.getText().toString().trim() : "";

        binding.tilCountryCode.setError(null);
        binding.tilPhoneNumber.setError(null);

        if (!ValidationUtils.isValidCountryCode(countryCode)) {
            binding.tilCountryCode.setError(getString(R.string.error_invalid_country_code));
            return;
        }
        if (!ValidationUtils.isValidPhoneNumber(phone)) {
            binding.tilPhoneNumber.setError(getString(R.string.error_invalid_phone));
            return;
        }

        String fullPhoneNumber = ValidationUtils.formatE164(countryCode, phone);
        sendVerificationCode(fullPhoneNumber);
    }

    private void sendVerificationCode(String fullPhoneNumber) {
        UiUtils.setLoading(binding.progressBar, true,
                binding.btnSendOtp, binding.etCountryCode, binding.etPhoneNumber);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(fullPhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        UiUtils.setLoading(binding.progressBar, false,
                                binding.btnSendOtp, binding.etCountryCode, binding.etPhoneNumber);
                        UiUtils.showToast(PhoneLoginActivity.this,
                                e.getLocalizedMessage() != null
                                        ? e.getLocalizedMessage()
                                        : "Verification failed");
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        UiUtils.setLoading(binding.progressBar, false,
                                binding.btnSendOtp, binding.etCountryCode, binding.etPhoneNumber);
                        Intent intent = new Intent(PhoneLoginActivity.this, OtpVerificationActivity.class);
                        intent.putExtra(OtpVerificationActivity.EXTRA_VERIFICATION_ID, verificationId);
                        intent.putExtra(OtpVerificationActivity.EXTRA_RESEND_TOKEN, token);
                        intent.putExtra(OtpVerificationActivity.EXTRA_PHONE_NUMBER, fullPhoneNumber);
                        startActivity(intent);
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    UiUtils.setLoading(binding.progressBar, false,
                            binding.btnSendOtp, binding.etCountryCode, binding.etPhoneNumber);
                    if (task.isSuccessful()) {
                        boolean isNewUser = task.getResult() != null
                                && task.getResult().getAdditionalUserInfo() != null
                                && task.getResult().getAdditionalUserInfo().isNewUser();
                        UiUtils.showToast(this, getString(
                                isNewUser ? R.string.auth_success_new : R.string.auth_success_existing));
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Authentication failed";
                        UiUtils.showToast(this, msg);
                    }
                });
    }
}
