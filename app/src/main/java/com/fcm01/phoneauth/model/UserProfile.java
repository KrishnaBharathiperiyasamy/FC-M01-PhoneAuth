package com.fcm01.phoneauth.model;

import com.google.firebase.Timestamp;

/**
 * Represents a user profile stored in the Cloud Firestore {@code users} collection.
 */
public class UserProfile {

    private String uid;
    private String phoneNumber;
    private String fullName;
    private String email;
    private String dateOfBirth;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public UserProfile() {
        // Required empty constructor for Firestore deserialization
    }

    public UserProfile(
            String uid,
            String phoneNumber,
            String fullName,
            String email,
            String dateOfBirth,
            Timestamp createdAt,
            Timestamp updatedAt
    ) {
        this.uid = uid;
        this.phoneNumber = phoneNumber;
        this.fullName = fullName;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
