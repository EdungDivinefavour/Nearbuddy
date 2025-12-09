# Nearbuddy

Nearbuddy is an Android app that helps people connect with others nearby. The idea is simple: open the map, see who’s around, and start a chat if you’re in the mood to talk, study, or just meet someone new.

## Features

### Location-Based Discovery
- Shows nearby users on a Google Maps view with custom markers
- Updates your location in real time so others can see you
- Find people based on proximity

### User Profiles
- Set a display name (username or full name), upload a photo, pick a country, and set a short status
- Status options like “Open to Chat”, “Looking for Study Buddy”, etc.
- Online/offline presence indicators

### Chatting
- One-to-one chat rooms with message history
- Chat list shows last message and timestamp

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

## Requirements
- Android Studio Hedgehog or newer
- JDK 11+
- Android API 24+ (targeting 34)
- Google Maps API key
- Firebase project


## Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Nearbuddy
   ```

2. **Configure Firebase**
   - Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
   - Download `google-services.json` and place it in the `app/` directory
   - Enable Authentication (Email/Password) and Firestore in Firebase Console

3. **Configure Google Maps**
   - Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
   - Create a `secrets.properties` file in the root directory:
     ```properties
     MAPS_API_KEY=your_maps_api_key_here
     ```

4. **Build and Run**
   - Open the project in Android Studio
   - Sync Gradle files
   - Run the app on an emulator or physical device

## Permissions

The app requires the following permissions:
- **Location**: To find and display nearby users
- **Camera**: To take profile photos
- **Storage**: To upload profile images
- **Internet**: For Firebase and Maps connectivity

## Testing

The project includes some unit tests and instrumented tests:
- Unit tests using JUnit, MockK, and Turbine
- Android instrumented tests using Espresso
- Hilt testing support for dependency injection testing

Run tests with:
```bash
./gradlew test                  # Unit tests
./gradlew connectedAndroidTest  # Instrumented tests
```

## Building for Release

1. Configure your signing keys in `app/build.gradle`
2. Build the release APK:
   ```bash
   ./gradlew assembleRelease
   ```
3. The APK will be generated in `app/release/`


## License

This project is private and free to use.


