package com.fcm01.phoneauth.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.data.UserRepository;
import com.fcm01.phoneauth.databinding.ActivityOtpVerificationBinding;
import com.fcm01.phoneauth.model.UserProfile;
import com.fcm01.phoneauth.ui.profile.DashboardActivity;
import com.fcm01.phoneauth.ui.profile.RegisterActivity;
import com.fcm01.phoneauth.utils.UiUtils;
import com.fcm01.phoneauth.utils.ValidationUtils;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

/**
 * Verifies the 6-digit OTP and supports resending with a 60-second countdown timer.
 */
public class OtpVerificationActivity extends AppCompatActivity {

    public static final String EXTRA_VERIFICATION_ID = "extra_verification_id";
    public static final String EXTRA_RESEND_TOKEN = "extra_resend_token";
    public static final String EXTRA_PHONE_NUMBER = "extra_phone_number";

    private static final long RESEND_TIMEOUT_MS = 60_000L;

    private ActivityOtpVerificationBinding binding;
    private FirebaseAuth firebaseAuth;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private String phoneNumber;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        verificationId = getIntent().getStringExtra(EXTRA_VERIFICATION_ID);
        resendToken = getIntent().getParcelableExtra(EXTRA_RESEND_TOKEN);
        phoneNumber = getIntent().getStringExtra(EXTRA_PHONE_NUMBER);

        binding.tvSubtitle.setText(getString(R.string.otp_subtitle, phoneNumber != null ? phoneNumber : ""));

        setupOtpInputs();
        binding.btnVerifyOtp.setOnClickListener(v -> attemptVerifyOtp());
        binding.btnResendOtp.setOnClickListener(v -> resendOtp());

        startResendTimer();
    }

    private EditText[] getOtpBoxes() {
        return new EditText[]{
                binding.etOtp1, binding.etOtp2, binding.etOtp3,
                binding.etOtp4, binding.etOtp5, binding.etOtp6
        };
    }

    private void setupOtpInputs() {
        EditText[] boxes = getOtpBoxes();
        for (int i = 0; i < boxes.length; i++) {
            final int index = i;
            boxes[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    binding.tvOtpError.setVisibility(View.GONE);
                }

                @Override
                public void afterTextChanged(Editable s) {
                    String text = s.toString();
                    if (text.length() > 1) {
                        String digits = text.replaceAll("\\D", "");
                        for (int j = 0; j < boxes.length; j++) {
                            boxes[j].setText(j < digits.length() ? String.valueOf(digits.charAt(j)) : "");
                        }
                        int focusIdx = Math.min(digits.length(), boxes.length - 1);
                        boxes[focusIdx].requestFocus();
                        boxes[focusIdx].setSelection(boxes[focusIdx].getText().length());
                        return;
                    }
                    if (text.length() == 1 && index < boxes.length - 1) {
                        boxes[index + 1].requestFocus();
                    }
                }
            });

            boxes[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL
                        && event.getAction() == KeyEvent.ACTION_DOWN
                        && boxes[index].getText().length() == 0
                        && index > 0) {
                    boxes[index - 1].requestFocus();
                    return true;
                }
                return false;
            });
        }
        boxes[0].requestFocus();
    }

    private String getEnteredOtp() {
        StringBuilder sb = new StringBuilder();
        for (EditText box : getOtpBoxes()) {
            sb.append(box.getText() != null ? box.getText().toString().trim() : "");
        }
        return sb.toString();
    }

    private void attemptVerifyOtp() {
        String otp = getEnteredOtp();

        binding.tvOtpError.setVisibility(View.GONE);
        if (!ValidationUtils.isValidOtp(otp)) {
            binding.tvOtpError.setText(getString(R.string.error_invalid_otp));
            binding.tvOtpError.setVisibility(View.VISIBLE);
            return;
        }

        UiUtils.setLoading(binding.progressBar, true, binding.btnVerifyOtp);
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        routeAuthenticatedUser();
                    } else {
                        UiUtils.setLoading(binding.progressBar, false, binding.btnVerifyOtp);
                        String msg = task.getException() != null
                                ? task.getException().getLocalizedMessage()
                                : "Invalid OTP";
                        binding.tvOtpError.setText(msg);
                        binding.tvOtpError.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void routeAuthenticatedUser() {
        if (firebaseAuth.getCurrentUser() == null) {
            UiUtils.setLoading(binding.progressBar, false, binding.btnVerifyOtp);
            UiUtils.showToast(this, getString(R.string.error_not_authenticated));
            return;
        }

        String uid = firebaseAuth.getCurrentUser().getUid();
        new UserRepository().getUserProfile(uid, new UserRepository.ProfileCallback() {
            @Override
            public void onExists(@androidx.annotation.NonNull UserProfile profile) {
                UiUtils.setLoading(binding.progressBar, false, binding.btnVerifyOtp);
                Intent intent = new Intent(OtpVerificationActivity.this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onNotExists() {
                UiUtils.setLoading(binding.progressBar, false, binding.btnVerifyOtp);
                Intent intent = new Intent(OtpVerificationActivity.this, RegisterActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(@androidx.annotation.NonNull Exception e) {
                UiUtils.setLoading(binding.progressBar, false, binding.btnVerifyOtp);
                UiUtils.showToast(OtpVerificationActivity.this, getString(R.string.error_network_or_database));
            }
        });
    }

    private void resendOtp() {
        if (resendToken == null || phoneNumber == null) {
            UiUtils.showToast(this, "Cannot resend OTP right now.");
            return;
        }

        UiUtils.setLoading(binding.progressBar, true, binding.btnResendOtp);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setForceResendingToken(resendToken)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        signInWithCredential(credential);
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        UiUtils.setLoading(binding.progressBar, false, binding.btnResendOtp);
                        UiUtils.showToast(OtpVerificationActivity.this,
                                e.getLocalizedMessage() != null
                                        ? e.getLocalizedMessage()
                                        : "Failed to resend OTP");
                    }

                    @Override
                    public void onCodeSent(@NonNull String newVerificationId,
                                           @NonNull PhoneAuthProvider.ForceResendingToken newToken) {
                        UiUtils.setLoading(binding.progressBar, false);
                        verificationId = newVerificationId;
                        resendToken = newToken;
                        UiUtils.showToast(OtpVerificationActivity.this, "OTP resent");
                        startResendTimer();
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void startResendTimer() {
        binding.btnResendOtp.setEnabled(false);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(RESEND_TIMEOUT_MS, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000L;
                binding.tvResendTimer.setText(getString(R.string.resend_timer, seconds));
            }

            @Override
            public void onFinish() {
                binding.tvResendTimer.setText("");
                binding.btnResendOtp.setEnabled(true);
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
