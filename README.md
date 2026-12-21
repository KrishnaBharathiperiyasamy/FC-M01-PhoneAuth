# FC-M01 – Phone Authentication and User Management System

An Android application developed using **Java, XML, Firebase Authentication and Cloud Firestore** as part of the Futurecolor Techno LLP internship assessment.

The application provides secure mobile number authentication, user registration, biometric login, profile management and a personalized dashboard.

## 📱 Project Overview

| Detail | Description |
|---|---|
| Project Name | FC-M01 – Phone Authentication and User Management System |
| Application Type | Native Android Application |
| Programming Language | Java |
| UI Design | XML |
| Authentication | Firebase Phone Authentication |
| Database | Cloud Firestore |
| IDE | Android Studio |
| Build System | Gradle |
| Minimum Android Version | As configured in the project |

## ✨ Features

- **Phone Number Authentication:** Firebase-based mobile number authentication.
- **Six-Digit OTP Verification:** OTP verification interface.
- **Resend OTP:** Countdown timer and OTP resend functionality.
- **New and Existing User Detection:** Identifies users based on their Firebase UID and Firestore profile.
- **User Registration:** Collects full name, email and date of birth.
- **Biometric Login:** Supports fingerprint or device credential authentication.
- **Cloud Firestore Integration:** Stores and manages user profile information.
- **Personalized Dashboard:** Displays user-specific information.
- **Profile Management:** View and update user details.
- **Persistent Login:** Maintains Firebase authentication sessions across app restarts.
- **Secure Logout:** Signs out the authenticated user.
- **Input Validation:** Validates user inputs and handles errors.
- **Firestore Security Rules:** Restricts access to authenticated users' own profile documents.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| Firebase Authentication | Phone number authentication |
| Cloud Firestore | User profile storage |
| AndroidX Biometric | Biometric authentication |
| Android Studio | Development environment |
| Gradle | Build automation |

## 🏗️ Application Architecture

The application follows a structured Android architecture with separate activities, data access and model classes.

```text
FC-M01-PhoneAuth/
│
├── app/
│   ├── src/main/
│   │   ├── java/com/fcm01/phoneauth/
│   │   │   ├── activities/
│   │   │   ├── data/
│   │   │   │   └── UserRepository.java
│   │   │   ├── model/
│   │   │   │   └── UserProfile.java
│   │   │   └── utils/
│   │   │       └── ValidationUtils.java
│   │   │
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   │
│   │   └── AndroidManifest.xml
│   │
│   └── google-services.json
│
├── screenshots/
├── demo/
├── release/
├── firestore.rules
├── README.md
└── .gitignore
```

*Note: The directory structure above is a simplified overview. Refer to the actual source code for the complete package structure.*

## 🔥 Firebase Configuration

This application uses Firebase Authentication and Cloud Firestore.

### 1. Firebase Authentication

- Enable Phone Authentication in Firebase Console.
- Configure the Android application using its package name.
- Add the required SHA-1 and SHA-256 fingerprints.
- Configure test phone numbers for development and testing.

### 2. Cloud Firestore

Create a Cloud Firestore database and use the following collection structure.

```text
users (Collection)
    |
    ├── {Firebase_UID_1} (Document)
    │      ├── uid
    │      ├── phoneNumber
    │      ├── fullName
    │      ├── email
    │      ├── dateOfBirth
    │      ├── createdAt
    │      └── updatedAt
    │
    └── {Firebase_UID_2} (Document)
           ├── uid
           ├── phoneNumber
           ├── fullName
           ├── email
           ├── dateOfBirth
           ├── createdAt
           └── updatedAt
```

Each user's Firebase UID is used as the document ID.

### 3. Security Rules

Firestore security rules enforce authenticated, owner-only profile access.

The rules are available in:

`firestore.rules`

## 📸 Application Screenshots

The following screenshots demonstrate the application's user interface and functionality.

| Screen | Screenshot |
|---|---|
| Phone Login | `screenshots/01-login.png` |
| OTP Verification | `screenshots/02-otp.png` |
| User Registration | `screenshots/03-registration.png` |
| Dashboard | `screenshots/04-dashboard.png` |
| User Profile | `screenshots/05-profile.png` |
| Edit Profile | `screenshots/06-edit-profile.png` |

Update these filenames to match your actual screenshot files.

## 📦 APK Download

The installable Android APK is available here:

[`release/FC-M01-PhoneAuth.apk`](release/FC-M01-PhoneAuth.apk)

Download the APK and install it on a compatible Android device.

## 🎥 Application Demonstration

The application demonstration video is available here:

[`demo/FC-M01-Demo.mp4`](demo/FC-M01-Demo.mp4)

The demonstration covers authentication, registration, dashboard, profile management, biometric login and logout.

## 🚀 Installation and Execution

### Prerequisites

- Android Studio
- JDK 17
- Android SDK
- Firebase account
- Android device or emulator

### Setup Instructions

1. Clone the repository:

```bash
git clone https://github.com/KrishnaBharathiperiyasamy/FC-M01-PhoneAuth.git
```

2. Open the project in Android Studio.

3. Configure your own Firebase project.

4. Download `google-services.json` and place it inside the `app/` directory.

5. Enable Phone Authentication and configure Cloud Firestore.

6. Review and publish the Firestore security rules.

7. Sync the Gradle project.

8. Build and run the application.

## 🧪 Testing

The following functionalities have been tested:

- Phone number authentication using Firebase test phone numbers.
- Six-digit OTP verification.
- OTP countdown and resend functionality.
- New user registration.
- Existing user identification.
- Firestore profile creation and updates.
- Biometric authentication.
- Persistent login session.
- Secure logout.
- Profile viewing and editing.

**OTP Testing Note:** Firebase configured test phone numbers and fixed verification codes were used during development and testing. These do not send actual SMS messages.

## 🔐 Security Considerations

- Firebase Authentication manages user authentication.
- Firebase UID is used to identify individual user documents.
- Firestore security rules enforce owner-only access.
- User profile fields are validated.
- Server timestamps are used for profile creation and updates.
- Private credentials and signing keys should not be committed to the repository.

## 👨‍💻 Internship Assessment

**Organization:** Futurecolor Techno LLP  
**Module:** FC-M01 – Phone Authentication and User Management System  
**Assessment:** Round 2 – Android Application Development

Developed independently as part of the internship selection assessment.

## 📄 License

This project was developed for educational and internship assessment purposes.
