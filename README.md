# 🏥 AfyaLaini - Healthcare & Smart Queue Management System

**AfyaLaini** ("Smooth Health") is a modern native Android application designed to streamline healthcare access, eliminate long hospital waiting times, and provide real-time queue tracking for patients and hospital staff.

---

## 🚀 Key Features

### 👤 Patient Module
- **Authentication & Security:** Secure email/password registration with Terms & Conditions consent, input sanitization, and session validation.
- **Doctor & Service Discovery:** Search doctors by name or filter dynamically by specialty (*General Practice, Dentistry, Pediatrics, Cardiology, Dermatology*).
- **Smart Appointment Booking:** Select date and available time slots with atomic queue number generation.
- **Live Queue Tracking:** Real-time queue view displaying:
  - Currently served queue number.
  - Number of patients ahead in line.
  - Estimated wait time (~5 minutes per person).
  - Prominent **"It's your turn!"** alert notification.
- **My Appointments Management:** Separate tabs for **Upcoming** and **Past / Cancelled** appointments with status tags and 1-tap queue access.
- **User Profile & Settings:** Profile dashboard showing account information, role badges, and secure sign-out.

### 🩺 Staff Dashboard Module
- **Real-Time Reception Dashboard:** High-level KPI metrics (**SERVING**, **WAITING**) and live queue status.
- **Doctor / Service Selector:** Custom styled selector to switch between active doctors and departments.
- **Instant Queue Advancement:** 1-tap **"Call Next Patient"** action that updates all patient screens instantly via Firestore real-time listeners.
- **Patient Queue Inspection:** Tap any patient in the queue list to view their record and mark appointments completed.
- **Service Management:** Staff interface to register new doctors and configure custom time slots.

---

## 🛡️ Security Architecture (CIA Triad Enforcement)

- **Confidentiality (RBAC):** Strict Role-Based Access Control isolating patient records (`patientId == currentUid`). Staff members access administrative dashboards via verified user role records.
- **Integrity:** `SecurityUtils` module providing input sanitization (escaping HTML, script tags, and injection characters), strict email regex validation, and atomic server-side transactions (`runTransaction`) for queue number issuance.
- **Availability & Packaging:** Universal APK configuration with V1 and V2 signature schemes enabled (`isV1SigningEnabled = true`, `isV2SigningEnabled = true`), ensuring the APK can be shared via chat/Bluetooth and sideloaded directly on any Android device.

---

## 🛠️ Tech Stack & Architecture

- **Language:** 100% Idiomatic Kotlin
- **Architecture:** Android Jetpack, Material Design 3, CoordinatorLayout, ViewPager2, RecyclerView, CardView
- **Backend & Real-time Sync:** Firebase Authentication, Cloud Firestore (Snapshot Listeners & Transactions)
- **Image Loading:** Glide
- **Build Tool:** Gradle with Kotlin DSL (`build.gradle.kts`)
- **Compatibility:** Min SDK 26 (Android 8.0 Oreo) | Target SDK 34 (Android 14)

---

## 📂 Project Structure

```
AfyaLaini/
├── app/
│   ├── src/main/
│   │   ├── java/com/jnolly/AfyaLaini/
│   │   │   ├── adapter/        # RecyclerView Adapters (DoctorAdapter, AppointmentAdapter, QueueRowAdapter)
│   │   │   ├── model/          # Data Models (User, Doctor, Appointment, QueueStatus)
│   │   │   ├── utils/          # Security & Sanitization Utilities (SecurityUtils)
│   │   │   ├── SplashActivity.kt
│   │   │   ├── LoginActivity.kt
│   │   │   ├── RegisterActivity.kt
│   │   │   ├── HomeActivity.kt
│   │   │   ├── DoctorDetailActivity.kt
│   │   │   ├── MyAppointmentsActivity.kt
│   │   │   ├── QueueStatusActivity.kt
│   │   │   ├── StaffHomeActivity.kt
│   │   │   ├── AddDoctorActivity.kt
│   │   │   └── ProfileActivity.kt
│   │   ├── res/                # Layouts, Drawables, Values, Colors, XML
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── README.md
```

---

## ⚙️ How to Build & Run

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/username/AfyaLaini.git
   cd AfyaLaini
   ```
2. **Open in Android Studio:** Open the root directory in Android Studio (Hedgehog / Iguana / Ladybug or newer).
3. **Firebase Setup:**
   - Ensure [`google-services.json`](file:///home/jnolly/AndroidStudioProjects/AfyaLaini/app/google-services.json) is located in the `app/` directory.
   - Enable **Email/Password** Authentication in Firebase Console.
   - Enable **Cloud Firestore** in Firebase Console.
4. **Build Universal APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   The generated universal APK will be located at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 📄 License
Designed & Developed by **Jnolly Digital Solutions**. All rights reserved.
