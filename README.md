RuangKu

RuangKu is an Android application designed to simplify campus study room management and booking. It provides separate features for Students and Librarians, allowing students to reserve study rooms and librarians to manage room availability and booking requests.

Features

Student

* User registration and login.
* Browse available study rooms.
* View room capacity, floor, and equipment.
* Book study rooms for individual or group study.
* Select booking dates and time slots.
* View upcoming bookings and booking history.
* Cancel pending or approved bookings.
* Customize application settings, including dark mode.

Librarian

* Manage study rooms.
* Add, edit, activate, and delete rooms.
* View booking requests.
* Approve or reject booking requests.

Technologies Used

* Java
* Android Studio
* XML
* Firebase Authentication
* Cloud Firestore
* AndroidX
* RecyclerView
* Gradle Kotlin DSL

Requirements

* Android Studio
* Android SDK 37
* Minimum Android version: Android 7.0 (API 24)
* Firebase project

Firebase Configuration

1. Create a Firebase project.
2. Register an Android application with package name com.mobappdev.ruangku.
3. Download google-services.json.
4. Place the file inside the app/ directory.
5. Enable Email/Password authentication in Firebase Authentication.
6. Create a Cloud Firestore database.
7. Configure appropriate Firestore security rules.

The application uses the following Firestore collections:

* Users — Stores user profiles and roles.
* Rooms — Stores study room information.
* Bookings — Stores room booking requests and statuses.

Installation

1. Clone the repository:
    git clone https://github.com/tkristantorusli/RuangKu.git
2. Open the project in Android Studio.
3. Configure Firebase using your own google-services.json.
4. Sync the Gradle project.
5. Run the application on an Android device or emulator.

Building the APK

To generate a debug APK, run:

./gradlew assembleDebug

The generated APK can be found at:

app/build/outputs/apk/debug/app-debug.apk

For distribution, generate a signed APK using Android Studio.

Repository

https://github.com/tkristantorusli/RuangKu