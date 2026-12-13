AI Pose Estimation Fitness Trainer
An Android fitness-training application built with Java and Android SDK. The project provides guided workout plans, a workout discovery library, workout history, body metrics, nutrition information, music preferences, reminders, and private camera-recording features.
Storage note: The current Android source code persists application preferences, workout history, body metrics, music references, and camera-recording metadata with Android SharedPreferences. It does not currently use SQLite, Room, or a remote SQL database. The database/schema.sql file in this repository is a proposed SQLite schema for a future database-backed version; it is not connected to the current app code.

Features found in the project
- Four-week guided training plan and workout progress.
- Discover workout library with step-by-step exercise sessions.
- Workout completion history (the current implementation keeps up to 100 records).
- Body metrics: height, current weight, goal weight, BMI calculation, and weight history.
- Nutrition and food/wellness information screens.
- Workout music playback and locally imported music references.
- Daily workout reminders and notification receiver.
- Camera preview and silent workout video recording saved in app-private storage (up to 60 seconds, as described by the app UI).
- Local backup and restore for supported app preferences and progress.
- Spoken exercise guidance using Android text-to-speech when available.
Technology
- Language: Java
- Android application plugin / Gradle Kotlin DSL
- AndroidX AppCompat and Activity KTX
- Material Components
- ConstraintLayout
- CameraX (camera-camera2, camera-lifecycle, camera-view)
- JUnit and Espresso for tests
Project structure
AIPoseEstimationFitnessTrainer2/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/sun/aiposeestimationfitnesstrainer/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── database/
│   └── schema.sql
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
Requirements
- Android Studio with a compatible Android SDK.
- JDK 11 or a JDK supported by the installed Android Gradle Plugin.
- Android device or emulator.
- Camera permission is optional for camera-enabled features. Guided workout steps can still be used without camera permission.
The app module currently declares minSdk = 28 and targetSdk = 37 in app/build.gradle.kts.
Run the application
1. Extract or clone this repository.
2. Open the project root folder (AIPoseEstimationFitnessTrainer2) in Android Studio.
3. Allow Android Studio to sync the Gradle project and install any required SDK components.
4. Connect an Android device or start an emulator.
5. Select the app run configuration and press Run.
From a terminal in the project root, you can also build a debug APK with:
./gradlew assembleDebug
On Windows:
gradlew.bat assembleDebug
The debug APK is normally generated under:
app/build/outputs/apk/debug/app-debug.apk
Permissions
The manifest declares these permissions:
- CAMERA — used by camera-enabled features.
- RECORD_AUDIO — declared for camera/media functionality.
- POST_NOTIFICATIONS — used for workout reminder notifications.
- RECEIVE_BOOT_COMPLETED — allows the reminder receiver to respond after device restart.
Android may ask the user to grant permissions at runtime. Camera access is not required for the guided workout content.
Current local data storage
The app currently uses Android SharedPreferences for local data, including:
- Optional profile email and local session-related values.
- Workout settings and selected workout.
- Workout plan and Discover completion progress.
- Workout completion history.
- Height, weight, goal weight, and weight history.
- Imported music references and music settings.
- Camera-recording metadata.
Camera video files are stored separately in the app's private files directory. The app's UI states that recordings are not uploaded. Imported music remains at its original device location and is represented by locally saved references.
SQLite database schema (proposed)
The file [schema.sql](database/schema.sql) defines a normalized SQLite design for storing profile, workout, workout history, body metrics, camera recording metadata, music references, and preferences.

Important: Running the SQL file in SQLite creates the tables, but does not migrate existing SharedPreferences data or make the Android application use SQLite. To connect it to the app, implement a database layer (for example, Android SQLiteOpenHelper or AndroidX Room) and update the repositories to read/write through that layer.
Open the SQL file
You can open database/schema.sql in Android Studio or execute it with an SQLite tool. It uses SQLite syntax.
Tests
The project contains local unit tests and Android instrumented tests under:
- app/src/test/
- app/src/androidTest/
Run local unit tests with:
./gradlew test
Privacy and data handling
The current implementation is designed around on-device storage for the local profile, preferences, metrics, workout history, and camera recordings. Review the Android manifest and source code before publishing, and provide an appropriate privacy policy for the final distribution.
Repository
GitHub: https://github.com/fevenabebe408-bit/AIPoseEstimationFitnessTrainer2
Author
Feven Abebe
