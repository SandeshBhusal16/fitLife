# FitLife - Android Fitness Tracker

A production-ready Android fitness tracking application built with modern Android development practices.

## Features

- **User Authentication** - Email/password sign-in and registration via Firebase Auth
- **Workout Routines** - Create, edit, and manage workout routines
- **Exercise Management** - Add exercises to routines with instructions and equipment lists
- **Equipment Checklist** - Auto-generated checklist of all equipment needed across routines
- **Gesture Controls** - Swipe to delete or mark exercises as done
- **Offline Support** - Firestore offline persistence for seamless offline experience
- **Share** - Share equipment checklists via SMS or other apps

## Tech Stack

| Category      | Technology                          |
| ------------- | ----------------------------------- |
| Language      | Kotlin                              |
| UI            | Jetpack Compose (Material 3)        |
| Architecture  | MVVM + Clean Architecture           |
| DI            | Hilt                                |
| Backend       | Firebase (Auth, Firestore, Storage) |
| Async         | Kotlin Coroutines + Flow            |
| Navigation    | Jetpack Navigation Compose          |
| Image Loading | Coil                                |
| Testing       | JUnit, MockK, Turbine               |

## Requirements

- Android Studio Hedgehog or newer
- JDK 17
- Android SDK 34+ (Android 14)
- Firebase project with Auth and Firestore enabled

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/yourusername/fitlife.git
cd fitlife
```

### 2. Firebase Setup

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com)
2. Enable **Email/Password Authentication**
3. Create a **Cloud Firestore** database
4. Download `google-services.json` and place it in `app/` directory
5. Deploy security rules:
   ```bash
   firebase deploy --only firestore:rules,storage:rules
   ```

### 3. Create Firestore Indexes

The app requires composite indexes. Either:

- Run the app and click the link in the error message, OR
- Deploy indexes via CLI:
  ```bash
  firebase deploy --only firestore:indexes
  ```

### 4. Build and Run

```bash
./gradlew assembleDebug
```

Or open in Android Studio and run on device/emulator.

## Project Structure

```
app/src/main/java/com/aayushKumarDev/fitlife/
├── data/
│   ├── model/          # Data classes (User, Routine, Exercise)
│   └── repository/     # Repository implementations
├── di/                 # Hilt modules
├── domain/
│   ├── model/          # Domain models (Result)
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Use cases (auth, routine, exercise, checklist)
├── ui/
│   ├── auth/           # Login & Register screens
│   ├── checklist/      # Equipment checklist screen
│   ├── exercise/       # Exercise list, detail, add/edit screens
│   ├── navigation/     # Navigation graph & routes
│   ├── routine/        # Routine list, detail, add/edit screens
│   ├── state/          # UI state classes (UiState, UiEvent)
│   └── theme/          # Material 3 theming
└── util/               # Constants, helpers
```

## Architecture

The app follows **Clean Architecture** with **MVVM** pattern:

```
UI Layer (Compose) → ViewModel → Use Cases → Repository → Data Source (Firebase)
```

- **UI Layer**: Composable screens with state hoisting
- **ViewModel**: Manages UI state with StateFlow/SharedFlow
- **Use Cases**: Single-responsibility business logic
- **Repository**: Data abstraction layer
- **Data Source**: Firebase services

## Firebase Data Structure

```
/users/{uid}
  - uid: string
  - email: string
  - displayName: string
  - createdAt: timestamp

/routines/{routineId}
  - id: string
  - name: string
  - description: string
  - createdBy: string (uid)
  - createdAt: timestamp
  - updatedAt: timestamp

/routines/{routineId}/exercises/{exerciseId}
  - id: string
  - routineId: string
  - name: string
  - instructions: string
  - equipment: string[]
  - done: boolean
  - createdAt: timestamp
  - updatedAt: timestamp
```

## Security

- **Firestore Rules**: Users can only access their own data
- **Storage Rules**: Users can only upload to their own paths
- **Network Security**: HTTPS enforced, cleartext traffic disabled
- **ProGuard**: Enabled for release builds with optimized rules

## Testing

Run unit tests:

```bash
./gradlew test
```

Run instrumented tests:

```bash
./gradlew connectedAndroidTest
```

## Building for Release

1. Create a keystore:

   ```bash
   keytool -genkey -v -keystore release.keystore -alias fitlife -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Configure signing in `app/build.gradle.kts`

3. Build release APK:
   ```bash
   ./gradlew assembleRelease
   ```

## License

This project is for educational purposes.

## Author

Built with Claude Code
