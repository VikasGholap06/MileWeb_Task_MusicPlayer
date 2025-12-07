# MileWeb Music Player 🎵

A modern, feature-rich Android music streaming application built with Kotlin and Jetpack Compose, featuring a beautiful Spotify-inspired UI with purple-blue gradient themes.

![Android](https://img.shields.io/badge/Platform-Android-green.svg)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)
![Min SDK](https://img.shields.io/badge/Min%20SDK-25-orange.svg)

## ✨ Features

### 🎨 User Interface
- **Beautiful Onboarding Experience** - 3 animated screens introducing app features
- **Modern Material Design 3** - Vibrant purple-blue gradient theme
- **Edge-to-Edge Display** - Transparent status bar with immersive experience
- **Dark Theme** - Optimized for OLED displays with deep blacks
- **Smooth Animations** - Pulsing play indicators and transitions
- **Bottom Navigation** - Easy access to Home, Search, and Profile screens

### 🎵 Music Features
- **Stream Music Online** - Access thousands of free tracks from Jamendo
- **Real-time Search** - Search by track name, artist, or album
- **Smart Sorting** - Sort by name (A-Z, Z-A) or duration (shortest/longest)
- **Recently Played** - Quick access to your recent tracks
- **Now Playing Screen** - Full-screen player with album art and controls
- **Mini Player** - Persistent player at bottom for quick control

### 🎚️ Playback Controls
- **Full Media Controls** - Play, pause, next, previous, shuffle, repeat
- **Seekbar** - Scrub through tracks with real-time position updates
- **Background Playback** - Continue listening with screen off or in other apps
- **Lock Screen Controls** - Control playback from notification
- **Auto-play Next** - Automatically plays next track when current finishes

### 🔔 Advanced Features
- **Rich Notifications** - Media-style notification with album art and controls
- **Swipeable Notifications** - Dismiss to stop playback
- **Tap to Open** - Click notification to open Now Playing screen
- **Offline Caching** - Room database for offline access
- **Playing Indicator** - Visual feedback showing currently playing track

## 🏗️ Architecture

### MVVM Pattern
```
├── UI Layer (Compose)
│   ├── Screens (Home, Search, Profile, NowPlaying, Onboarding)
│   ├── Components (TrackItem, MiniPlayer, SharedComponents)
│   └── Theme (Colors, Typography)
├── ViewModel Layer
│   └── MusicViewModel (State management with StateFlow)
├── Repository Layer
│   └── MusicRepository (Data abstraction)
├── Data Layer
│   ├── Remote (Ktor HTTP client)
│   ├── Local (Room database)
│   └── Models (Track, Response)
└── Service Layer
    └── MusicPlaybackService (Foreground service for playback)
```

### Tech Stack

#### Core Technologies
- **Kotlin 2.0.21** - Modern programming language
- **Jetpack Compose** - Declarative UI toolkit
- **Material Design 3** - Latest design system
- **Coroutines & Flow** - Asynchronous programming

#### Networking
- **Ktor 2.3.12** - HTTP client for API calls
  - Content negotiation
  - JSON serialization
  - Logging interceptor

#### Database
- **Room 2.6.1** - Local persistence
  - KSP (Kotlin Symbol Processing)
  - Coroutines support

#### Navigation
- **Navigation Compose 2.8.4** - In-app navigation
- **Accompanist Pager 0.32.0** - Onboarding carousel

#### Image Loading
- **Coil 2.7.0** - Async image loading with caching

#### Media Playback
- **MediaPlayer** - Native Android audio player
- **Foreground Service** - Background playback support

## 🎯 API Choice: Jamendo Music API

### Why Jamendo?

1. **Free & Legal** - 100% free music with Creative Commons licenses
2. **No Authentication Required** - Quick setup without OAuth complexity
3. **Rich Content** - 600K+ tracks from independent artists worldwide
4. **High-Quality Metadata** - Complete track info with album art
5. **Reliable CDN** - Fast streaming from global servers
6. **RESTful API** - Simple JSON responses, easy integration
7. **No Rate Limits** - Suitable for development and testing
8. **Commercial-Ready** - Can be used in production apps

### API Endpoint Used
```
https://api.jamendo.com/v3.0/tracks/
```

### Parameters
- `client_id`: API key for authentication
- `format`: JSON response format
- `limit`: Number of tracks per request (50)
- `imagesize`: Album artwork size (600x600)
- `include`: Additional data (musicinfo)

### Response Structure
```json
{
  "results": [
    {
      "id": "track_id",
      "name": "Track Name",
      "artist_name": "Artist Name",
      "album_name": "Album Name",
      "duration": 180,
      "image": "https://...",
      "audio": "https://..."
    }
  ]
}
```

## 📋 Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: 17 or higher
- **Gradle**: 8.0+
- **Minimum SDK**: 25 (Android 7.1)
- **Target SDK**: 34 (Android 14)
- **Internet Connection**: Required for streaming

## 🚀 How to Run the App

### Method 1: Using Android Studio (Recommended)

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd MileWebMusicPlayer
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the project folder and open it

3. **Sync Gradle**
   - Wait for automatic Gradle sync
   - Or click "Sync Now" if prompted

4. **Run on Device/Emulator**
   - Connect an Android device via USB (with USB debugging enabled)
   - Or start an Android Virtual Device (AVD)
   - Click the "Run" button (▶️) or press `Shift + F10`
   - Select your target device

### Method 2: Using Command Line

1. **Build APK**
   ```bash
   ./gradlew assembleDebug
   ```

2. **Install on Device**
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Run App**
   ```bash
   adb shell am start -n com.example.milewebmusicplayer/.MainActivity
   ```

### Method 3: Generate Release APK

1. **Build Release APK**
   ```bash
   ./gradlew assembleRelease
   ```
   
2. **APK Location**
   ```
   app/build/outputs/apk/release/app-release-unsigned.apk
   ```

## 🔧 Configuration

### API Key Setup (Optional)
The app uses a public Jamendo API key. To use your own:

1. Get free API key from [Jamendo Developer](https://developer.jamendo.com/)
2. Update in `MusicRepository.kt`:
   ```kotlin
   private val clientId = "YOUR_API_KEY_HERE"
   ```

## 🎨 Design Decisions & Assumptions

### UI/UX Assumptions
- **Dark Theme First** - Music apps are primarily used in low-light environments
- **Gesture-Based** - Swipe to dismiss notifications, pull to refresh (planned)
- **Minimalist Controls** - Focus on essential playback functions
- **Visual Feedback** - Animated indicators for playing state

### Technical Assumptions
- **Internet Connectivity** - App requires active internet for streaming
- **Storage Permissions** - Not required (no downloads, streaming only)
- **Audio Focus** - Automatic pause when phone calls arrive
- **Battery Optimization** - Foreground service ensures playback continuity

### Feature Scope
- **No User Authentication** - Public music library, no user accounts
- **No Downloads** - Streaming-only to reduce storage requirements
- **No Playlists** - MVP focuses on browsing and playback
- **Single Language** - English UI (internationalization planned)

## 📁 Project Structure

```
MileWebMusicPlayer/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/milewebmusicplayer/
│   │   │   │   ├── data/
│   │   │   │   │   ├── local/         # Room database
│   │   │   │   │   ├── model/         # Data models
│   │   │   │   │   └── repository/    # Data repository
│   │   │   │   ├── player/           # AudioPlayer wrapper
│   │   │   │   ├── service/          # Background service
│   │   │   │   └── ui/
│   │   │   │       ├── navigation/   # Navigation setup
│   │   │   │       ├── screens/      # Composable screens
│   │   │   │       ├── theme/        # Colors & typography
│   │   │   │       └── viewmodel/    # ViewModels
│   │   │   ├── res/                  # Resources
│   │   │   └── AndroidManifest.xml
│   │   └── androidTest/              # Instrumented tests
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml            # Dependency versions
└── README.md
```

## 🎯 Key Features Implemented

### 1. Onboarding Experience
- Three beautiful pages with animations
- Purple, blue, and pink gradient themes
- Pager with indicators
- "Get Started" flow

### 2. Music Browsing
- Grid/List view of tracks
- Search functionality
- Sort options (name, duration)
- Recently played section

### 3. Playback System
- MediaPlayer integration
- Foreground service for background play
- Position updates (100ms interval)
- Auto-play next track

### 4. Notification System
- Media-style notification
- Previous/Play-Pause/Next buttons
- Swipe to dismiss
- Tap to open Now Playing

### 5. State Management
- Reactive UI with StateFlow
- Persistent playback state
- Offline caching with Room
- SharedPreferences for onboarding

## 🐛 Known Limitations

1. **No Offline Mode** - Requires internet connection
2. **No Favorites** - Cannot save favorite tracks yet
3. **No Equalizer** - Basic playback without audio effects
4. **No Sleep Timer** - Cannot auto-stop playback
5. **Limited Search** - Client-side filtering only

## 🔜 Future Enhancements

- [ ] User playlists and favorites
- [ ] Download for offline playback
- [ ] Lyrics integration
- [ ] Audio equalizer
- [ ] Sleep timer
- [ ] Chromecast support
- [ ] Share tracks on social media
- [ ] Music visualization
- [ ] Widget support
- [ ] Android Auto integration

## 📊 Performance Optimizations

- **Lazy Loading** - LazyColumn for efficient scrolling
- **Image Caching** - Coil handles image caching automatically
- **Coroutines** - Non-blocking async operations
- **State Hoisting** - Minimized recompositions
- **Wake Lock** - Only during active playback

## 🔒 Permissions Required

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## 📝 License

This project is for educational and demonstration purposes.

Music content is provided by Jamendo under Creative Commons licenses.

## 🙏 Acknowledgments

- **Jamendo** - For providing free music API
- **Material Design** - For comprehensive design guidelines
- **Jetpack Compose** - For modern Android UI development
- **Ktor** - For elegant HTTP client
- **Accompanist** - For additional Compose utilities

## 📧 Contact & Support

For issues, questions, or suggestions:
- Create an issue in the repository
- Check existing issues and discussions

---

**Built with ❤️ using Kotlin & Jetpack Compose**

*Last Updated: December 7, 2025*

**API Endpoint**: `https://api.jamendo.com/v3.0/tracks/`

## 💡 Assumptions Made

1. **Internet Connection**: App requires internet for initial load, but works offline with cached data
2. **Audio Format**: Streams MP3 format audio (mp32 parameter)
3. **Track Limit**: Fetches 50 tracks by default (can be adjusted)
4. **Android Version**: Targets Android 7.1+ (API 25+)
5. **Storage**: Uses Room database for offline caching (no limit on cache size)
6. **Playback**: Auto-plays next track when current track finishes

## 🎨 UI/UX Features

- **Material 3** design language
- **Dynamic color** theming (Android 12+)
**Built with ❤️ using Kotlin & Jetpack Compose**

*Last Updated: December 7, 2025*
