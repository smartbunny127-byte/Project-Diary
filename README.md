# Project Diary

**Project Diary** is an Android business development stages and finance control tracker built with Kotlin, Jetpack Compose, Material Design 3, and Firebase. Designed with a refined Cream & Charcoal Black stationery aesthetic (`Exo 2` & `Lato` typography, sharp `0dp–2dp` geometry, and slim outlined icons), it helps founders track licences, registrations, daily activities, dated to-do lists, monthly schedules, and INR business setting-up costs with cloud sync.

- **Application ID:** `com.aistudio.projectdiary.mkrvtp`
- **Minimum SDK:** Android 7.0 (API 24)
- **Target / Compile SDK:** API 36

---

## Prebuilt Debug APK

- **Debug Outputs Folder:** [`app/build/outputs/apk/debug/`](./app/build/outputs/apk/debug/)
- **Installable Debug APK:** [`app-debug.apk`](./app/build/outputs/apk/debug/app-debug.apk)

---

## Key Features

- **Google Sign-In & Cloud Sync:** First-launch authentication via Jetpack Credential Manager (`GetSignInWithGoogleOption` / `GetGoogleIdOption`) paired with Firebase Authentication and Cloud Firestore.
- **Licences & Business Stages:** Track registrations and milestones (`NOT_STARTED`, `IN_PROGRESS`, `APPROVED`), authorities, target dates, estimated INR costs, and notes.
- **Daily Activities & To-Dos:** Plan tasks for Today, Tomorrow, or any selected date with completion checklists and a timestamped daily activity log.
- **Monthly Planner:** Interactive calendar grid displaying scheduled tasks, stage deadlines, and activity indicators by day.
- **INR Business Setup Cost Ledger:** Record startup expenses in Indian Rupee (`₹` lakh/crore) formatting across setup buckets (`LICENCES`, `LEGAL_CA`, `OFFICE_SETUP`, `BRANDING`, `TRAVEL_OPS`, `OTHER`), payment modes, optional photo receipts via the Android Photo Picker, and shareable summaries.
- **Zero-Trust Security Rules:** Strict per-user Firestore rules (`firestore.rules`) with schema validation and emulator tests (`firestore.test.js`).

---

## Technology Stack

- **Language:** Kotlin (JVM 11)
- **UI Framework:** Jetpack Compose & Material 3 (Edge-to-Edge)
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, and Kotlin Coroutines
- **Backend & Auth:** Firebase Authentication, Cloud Firestore, Jetpack Credential Manager, Google Identity Services
- **Image Loading:** Coil Compose
- **Typography:** Bundled local `Exo 2` and `Lato` fonts (`app/src/main/res/font/`)

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts          # Module Gradle configuration
│   ├── google-services.json      # Firebase Android app configuration
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/
│       │   ├── data/             # Models, Firestore repository, Google Auth helper
│       │   ├── ui/               # Theme, components, screens, ViewModel
│       │   └── util/             # INR & date formatters, share utilities
│       └── res/                  # Fonts, drawables, adaptive launcher icons, strings
├── build.gradle.kts              # Root Gradle configuration
├── gradle/libs.versions.toml     # Centralized Version Catalog
├── settings.gradle.kts           # Project settings
├── firestore.rules               # Cloud Firestore security rules
├── firestore.test.js             # Firestore rules unit tests
└── firebase-blueprint.json       # Firestore schema blueprint
```

---

## Clone & Build Instructions

### Prerequisites

- **Android Studio** (Ladybug / Meerkat or newer) with **JDK 17+** (Gradle compiles Kotlin/Java with target JVM 11)
- Android SDK Platform 36 and Build-Tools installed
- A valid `app/google-services.json` linked to your Firebase project (for Google Sign-In and Firestore)

### 1. Clone the Repository

```bash
git clone https://github.com/<your-username>/Project-Diary.git
cd Project-Diary
```

### 2. Open in Android Studio

1. Launch Android Studio and choose **Open**.
2. Select the cloned `Project-Diary` folder and wait for Gradle Sync to finish.

### 3. Build the Debug APK

From the project root in a terminal:

```bash
./gradlew :app:assembleDebug
```

*(On Windows PowerShell / CMD, run `gradlew.bat :app:assembleDebug`.)*

Or in Android Studio: **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.

The installable Debug APK will be generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 4. Build a Signed Release APK

Configure your release signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) or provide `my-upload-key.jks` in the project root, then run:

```bash
./gradlew :app:assembleRelease
```

The Release APK output path is:

```text
app/build/outputs/apk/release/app-release.apk
```

---

## Notes on Environment & Secrets

- Never commit `.env`, `local.properties`, or `.jks` / `.keystore` files (all excluded via `.gitignore`).
- If you connect a different Firebase project, register the SHA-1 / SHA-256 fingerprints of your signing keystore in Firebase Console so Google Sign-In succeeds on device.
