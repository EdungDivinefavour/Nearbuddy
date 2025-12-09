# Nearbuddy

An Android app for finding and chatting with people nearby. Open the map, see who's around, and start a conversation if you want to talk, study together, or just meet someone new.

## What it does

The app shows nearby users on a map with custom markers. You can tap on someone to see their profile, then start chatting if you're interested. Your location updates in real time so others can find you too.

Users can set up profiles with a display name (username or real name), profile photo, country, and status like "Open to Chat" or "Looking for Study Buddy". There's also online/offline indicators so you know who's actually around.

Chats are one-to-one with full message history. The chat list shows the last message and timestamp for each conversation.

### Authentication & Security
- Firebase Authentication (email/password)
- Email verification and password reset
- Firestore for user and chat data

## Tech Stack
- **Kotlin**
- **MVVM**
- **Hilt** (Dependency Injection)
- **Firebase** (Auth, Firestore, Storage)
- **Google Maps SDK**, **Play Services Location**
- **Glide** for images
- **Material Components**, **ViewBinding**, **ViewPager2**


## Project Structure

```
app/src/main/java/ca/edung/nearbuddy/
├── constants/          # Enums for Status, Presence, Country
├── di/                # Dependency injection modules
├── exceptions/         # Custom exception classes
├── features/           # Feature modules
│   ├── chatroom/      # Chat functionality
│   ├── forgotpassword/ # Password recovery
│   ├── home/          # Main home screen with tabs
│   │   ├── chats/     # Chat list
│   │   ├── map/       # Map view with user markers
│   │   ├── profile/   # User profile
│   │   └── users/     # User list
│   ├── landing/       # Landing screen
│   ├── login/         # Login screen
│   ├── register/      # Registration screen
│   ├── splash/        # Splash screen
│   └── userdetails/   # User details view
├── models/            # Data models (User, ChatRoom, ChatMessage)
├── repositories/      # Data repositories
├── services/          # Business logic services
└── utils/             # Utility functions
```

## Getting started

You'll need Android Studio (Hedgehog or newer), JDK 11+, and an Android device/emulator running API 24+. You also need a Google Maps API key and a Firebase project set up.

First, clone the repo and open it in Android Studio.

For Firebase:
- Create a project in the [Firebase Console](https://console.firebase.google.com/)
- Download `google-services.json` and drop it in the `app/` folder
- Enable Email/Password authentication and Firestore

For Google Maps:
- Get an API key from [Google Cloud Console](https://console.cloud.google.com/)
- Create a `secrets.properties` file in the root directory with:
  ```
  MAPS_API_KEY=your_key_here
  ```

Then sync Gradle and run it. The app will request location permissions when you first land on the home screen.

## Permissions

The app needs location, camera for profile photos, storage for uploading images, and internet for Firebase and maps.

## Testing

There are some unit tests using JUnit, MockK, and Turbine, plus instrumented tests with Espresso. Hilt testing is set up too.

Run them with:
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Building

To build a release APK, configure your signing keys in `app/build.gradle`, then run:
```bash
./gradlew assembleRelease
```

The APK ends up in `app/release/`.


## License

Private project, feel free to use it.


