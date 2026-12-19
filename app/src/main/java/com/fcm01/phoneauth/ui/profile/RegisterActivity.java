package com.fcm01.phoneauth.ui.profile;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fcm01.phoneauth.R;
import com.fcm01.phoneauth.data.UserRepository;
import com.fcm01.phoneauth.databinding.ActivityRegisterBinding;
import com.fcm01.phoneauth.model.UserProfile;
import com.fcm01.phoneauth.ui.auth.PhoneLoginActivity;
import com.fcm01.phoneauth.utils.UiUtils;
import com.fcm01.phoneauth.utils.ValidationUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;
import java.util.Locale;

/**
 * Collects profile details for newly authenticated users and persists them in Cloud Firestore.
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth firebaseAuth;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        String phone = currentUser.getPhoneNumber();
        if (!TextUtils.isEmpty(phone)) {
            binding.tvVerifiedPhone.setText(getString(R.string.verified_phone_label, phone));
        }

        binding.etDob.setOnClickListener(v -> showDatePicker());
        binding.btnRegister.setOnClickListener(v -> attemptRegistration());

        // Guard against duplicate registration if profile already exists
        checkExistingProfile(currentUser.getUid());
    }

    private void checkExistingProfile(@NonNull String uid) {
        UiUtils.setLoading(binding.progressBar, true,
                binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);

        userRepository.getUserProfile(uid, new UserRepository.ProfileCallback() {
            @Override
            public void onExists(@NonNull UserProfile profile) {
                UiUtils.setLoading(binding.progressBar, false,
                        binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
                navigateToDashboard();
            }

            @Override
            public void onNotExists() {
                UiUtils.setLoading(binding.progressBar, false,
                        binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
            }

            @Override
            public void onError(@NonNull Exception e) {
                UiUtils.setLoading(binding.progressBar, false,
                        binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
                UiUtils.showToast(RegisterActivity.this, getString(R.string.error_network_or_database));
            }
        });
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -18);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    binding.etDob.setText(formatted);
                    binding.tilDob.setError(null);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void attemptRegistration() {
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            UiUtils.showToast(this, getString(R.string.error_not_authenticated));
            navigateToLogin();
            return;
        }

        String fullName = binding.etFullName.getText() != null
                ? binding.etFullName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null
                ? binding.etEmail.getText().toString().trim() : "";
        String dob = binding.etDob.getText() != null
                ? binding.etDob.getText().toString().trim() : "";

        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilDob.setError(null);

        boolean valid = true;
        if (!ValidationUtils.isValidFullName(fullName)) {
            binding.tilFullName.setError(getString(R.string.error_invalid_full_name));
            valid = false;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (!ValidationUtils.isValidDateOfBirth(dob)) {
            binding.tilDob.setError(getString(R.string.error_invalid_dob));
            valid = false;
        }
        if (!valid) {
            return;
        }

        String phone = currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "";

        UiUtils.setLoading(binding.progressBar, true,
                binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);

        userRepository.createUserProfile(
                currentUser.getUid(),
                phone,
                fullName,
                email,
                dob,
                new UserRepository.CreateProfileCallback() {
                    @Override
                    public void onSuccess() {
                        UiUtils.setLoading(binding.progressBar, false,
                                binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
                        navigateToDashboard();
                    }

                    @Override
                    public void onAlreadyExists() {
                        UiUtils.setLoading(binding.progressBar, false,
                                binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
                        UiUtils.showToast(RegisterActivity.this, getString(R.string.error_profile_exists));
                        navigateToDashboard();
                    }

                    @Override
                    public void onError(@NonNull Exception e) {
                        UiUtils.setLoading(binding.progressBar, false,
                                binding.btnRegister, binding.etFullName, binding.etEmail, binding.etDob);
                        String message = !TextUtils.isEmpty(e.getLocalizedMessage())
                                ? e.getLocalizedMessage()
                                : getString(R.string.error_network_or_database);
                        UiUtils.showToast(RegisterActivity.this, message);
                    }
                }
        );
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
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
