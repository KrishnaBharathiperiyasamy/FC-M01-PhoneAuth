package com.fcm01.phoneauth.data;

import androidx.annotation.NonNull;

import com.fcm01.phoneauth.model.UserProfile;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles Cloud Firestore operations for user profiles in the {@code users} collection.
 */
public class UserRepository {

    public static final String COLLECTION_USERS = "users";

    public interface ProfileCallback {
        void onExists(@NonNull UserProfile profile);
        void onNotExists();
        void onError(@NonNull Exception e);
    }

    public interface CreateProfileCallback {
        void onSuccess();
        void onAlreadyExists();
        void onError(@NonNull Exception e);
    }

    public interface UpdateProfileCallback {
        void onSuccess();
        void onError(@NonNull Exception e);
    }

    private final FirebaseFirestore firestore;

    public UserRepository() {
        this(FirebaseFirestore.getInstance());
    }

    public UserRepository(@NonNull FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    /**
     * Checks whether a user profile document exists for the given Firebase UID.
     */
    public void getUserProfile(@NonNull String uid, @NonNull ProfileCallback callback) {
        firestore.collection(COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        UserProfile profile = snapshot.toObject(UserProfile.class);
                        if (profile != null) {
                            callback.onExists(profile);
                        } else {
                            callback.onError(new IllegalStateException("Failed to parse user profile."));
                        }
                    } else {
                        callback.onNotExists();
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    /**
     * Atomically creates a user profile document using the Firebase UID as the document ID.
     * Prevents duplicate profile creation if the document already exists.
     */
    public void createUserProfile(
            @NonNull String uid,
            @NonNull String phoneNumber,
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String dateOfBirth,
            @NonNull CreateProfileCallback callback
    ) {
        DocumentReference userDocRef = firestore.collection(COLLECTION_USERS).document(uid);

        firestore.runTransaction(transaction -> {
            DocumentSnapshot snapshot = transaction.get(userDocRef);
            if (snapshot.exists()) {
                throw new ProfileAlreadyExistsException();
            }

            Map<String, Object> userData = new HashMap<>();
            userData.put("uid", uid);
            userData.put("phoneNumber", phoneNumber);
            userData.put("fullName", fullName.trim());
            userData.put("email", email.trim());
            userData.put("dateOfBirth", dateOfBirth.trim());
            userData.put("createdAt", FieldValue.serverTimestamp());
            userData.put("updatedAt", FieldValue.serverTimestamp());

            transaction.set(userDocRef, userData);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess())
          .addOnFailureListener(e -> {
              if (e instanceof ProfileAlreadyExistsException) {
                  callback.onAlreadyExists();
              } else if (e instanceof FirebaseFirestoreException
                      && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ALREADY_EXISTS) {
                  callback.onAlreadyExists();
              } else {
                  callback.onError(e);
              }
          });
    }

    /**
     * Updates mutable profile fields in Cloud Firestore while preserving uid, phoneNumber, and createdAt.
     */
    public void updateUserProfile(
            @NonNull String uid,
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String dateOfBirth,
            @NonNull UpdateProfileCallback callback
    ) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName.trim());
        updates.put("email", email.trim());
        updates.put("dateOfBirth", dateOfBirth.trim());
        updates.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }

    private static final class ProfileAlreadyExistsException extends RuntimeException {
        ProfileAlreadyExistsException() {
            super("User profile already exists.");
        }
    }
}
