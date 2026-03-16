# FutureFund - Build Instructions

## Overview
FutureFund is a lightweight Android application for retirement and financial scenario planning. All calculations are performed locally on the device with no backend server or external APIs required.

## Prerequisites

### Required Software
1. **Android Studio** (latest stable version recommended)
   - Download from: https://developer.android.com/studio
   - Minimum version: Android Studio Hedgehog (2023.1.1)

2. **Java Development Kit (JDK)**
   - Version: JDK 17 or higher
   - Android Studio typically includes a bundled JDK

3. **Android SDK**
   - Minimum SDK: API 26 (Android 8.0)
   - Target SDK: API 34 (Android 14)
   - Compile SDK: API 34

### System Requirements
- **Operating System**: Windows 10/11, macOS 10.14+, or Linux
- **RAM**: 8GB minimum, 16GB recommended
- **Storage**: 4GB free space for Android Studio + project
- **Internet**: Required for initial dependency download

## Project Structure
```
FutureFund/
├── app/
│   ├── src/main/java/com/futurefund/
│   │   ├── data/
│   │   │   ├── dao/          # Room DAOs
│   │   │   ├── database/     # Room Database
│   │   │   └── model/        # Data entities
│   │   ├── repository/       # Repository layer
│   │   ├── ui/
│   │   │   ├── components/   # Reusable UI components
│   │   │   ├── screens/      # Screen composables
│   │   │   └── theme/        # App theme
│   │   ├── utils/            # Financial calculators
│   │   ├── viewmodel/        # MVVM ViewModels
│   │   ├── FutureFundApplication.kt
│   │   └── MainActivity.kt
│   ├── src/main/res/         # Android resources
│   └── build.gradle.kts      # App-level build config
├── build.gradle.kts          # Project-level build config
├── settings.gradle.kts
├── gradle.properties
└── gradle/wrapper/           # Gradle wrapper
```

## Build Instructions

### Option 1: Build with Android Studio (Recommended)

1. **Open the Project**
   ```
   File → Open → Select the FutureFund folder
   ```

2. **Sync Project**
   - Android Studio will automatically sync the project
   - Wait for the sync to complete (may take a few minutes on first run)
   - If prompted, install any missing SDK components

3. **Build the Project**
   ```
   Build → Make Project (Ctrl+F9 / Cmd+F9)
   ```

4. **Run on Device/Emulator**
   ```
   Run → Run 'app' (Shift+F10 / Ctrl+R)
   ```
   - Connect an Android device via USB (with USB debugging enabled)
   - Or create a virtual device via AVD Manager

### Option 2: Build from Command Line

1. **Navigate to Project Directory**
   ```bash
   cd /path/to/FutureFund
   ```

2. **Make gradlew Executable** (Linux/Mac)
   ```bash
   chmod +x gradlew
   ```

3. **Build Debug APK**
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows:
   ```cmd
   gradlew.bat assembleDebug
   ```

4. **Build Release APK**
   ```bash
   ./gradlew assembleRelease
   ```

5. **Find the APK**
   - Debug: `app/build/outputs/apk/debug/app-debug.apk`
   - Release: `app/build/outputs/apk/release/app-release-unsigned.apk`

### Option 3: Build Signed Release APK

1. **Create a Keystore** (if you don't have one)
   ```bash
   keytool -genkey -v -keystore futurefund.keystore -alias futurefund -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **Configure Signing** in `app/build.gradle.kts`:
   ```kotlin
   android {
       signingConfigs {
           create("release") {
               storeFile = file("futurefund.keystore")
               storePassword = "your_password"
               keyAlias = "futurefund"
               keyPassword = "your_password"
           }
       }
       buildTypes {
           release {
               signingConfig = signingConfigs.getByName("release")
               isMinifyEnabled = true
               proguardFiles(
                   getDefaultProguardFile("proguard-android-optimize.txt"),
                   "proguard-rules.pro"
               )
           }
       }
   }
   ```

3. **Build Signed APK**
   ```bash
   ./gradlew assembleRelease
   ```

## Troubleshooting

### Common Issues

1. **Gradle Sync Failed**
   - Check internet connection
   - Try: `File → Invalidate Caches / Restart`
   - Update Android Studio to latest version

2. **Out of Memory Error**
   - Increase heap size in `gradle.properties`:
     ```
     org.gradle.jvmargs=-Xmx4096m
     ```

3. **Missing SDK Components**
   - Open SDK Manager: `Tools → SDK Manager`
   - Install:
     - Android SDK Platform 34
     - Android SDK Build-Tools 34
     - Android SDK Command-line Tools

4. **KSP (Kotlin Symbol Processing) Errors**
   - Ensure KSP plugin version matches Kotlin version
   - Check: `build.gradle.kts` for version compatibility

5. **Room Database Errors**
   - Clean build: `./gradlew clean`
   - Rebuild: `./gradlew build`

### Cleaning the Project
```bash
./gradlew clean
./gradlew cleanBuildCache
```

### Updating Dependencies
```bash
./gradlew dependencies --refresh-dependencies
```

## App Features

### Implemented Features
1. **Dashboard** - Overview of retirement age, savings, and projection chart
2. **Retirement Calculator** - Input financial data and calculate retirement timeline
3. **Scenario Planner** - Create and compare different life scenarios
4. **Investment Impact** - See how additional investments affect retirement
5. **Debt Planner** - Track debts and their impact on retirement
6. **House Calculator** - Calculate mortgage impact on retirement timeline
7. **Settings** - Reset data and view app information

### Technical Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Local Storage**: Room Database
- **Charts**: Custom Compose Canvas implementation
- **Minimum Android**: API 26 (Android 8.0+)

## Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Distribution

### Generate AAB (Android App Bundle) for Play Store
```bash
./gradlew bundleRelease
```
Output: `app/build/outputs/bundle/release/app-release.aab`

### Generate APK for Direct Distribution
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Security Notes

- All financial data is stored locally using Room Database
- No network permissions required
- No user accounts or authentication needed
- Data persists across app restarts
- Use Android's built-in backup for data preservation

## Support

For issues or questions:
1. Check the Troubleshooting section above
2. Review Android Studio logs: `View → Tool Windows → Logcat`
3. Verify all prerequisites are installed correctly

## License

This project is provided as-is for educational and personal use.