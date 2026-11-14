# Services in Android — App Usage Tracker

An Android app that tracks which apps you use and for how long, using an
AccessibilityService that watches foreground-app changes. Built with Jetpack
Compose and MVVM.

## Features

- Tracks the currently used app via an AccessibilityService
  (`TYPE_WINDOW_STATE_CHANGED` events)
- Records per-app usage time through a repository layer
- Compose screen showing tracked usage (AppTrackerScreen)
- Checks and prompts for the two permissions the app needs: usage-stats
  access and the accessibility service itself

## Tech stack

- Kotlin, Jetpack Compose (Material 3)
- AccessibilityService + UsageStats (AppOpsManager) permissions
- AndroidX Lifecycle — ViewModel, LiveData
- Firebase Auth + Realtime Database, Google ID / Credential Manager
- Coroutines
- Min SDK 29, target SDK 36

## Project structure

```
app/src/main/java/com/example/serviceapplication/
├── MainActivity.kt        # Permission checks, hosts AppTrackerScreen
├── data/
│   ├── model/
│   └── repository/
│       └── AppUsageRepository.kt
├── services/
│   └── AppTrackerServices.kt   # AccessibilityService tracking foreground app
└── ui/
    ├── navigation/
    ├── screen/
    │   └── AppTrackerScreen.kt
    ├── theme/
    └── viewmodel/
        └── AppUsageViewModel.kt
```

## How to build and run

1. Open the project in Android Studio.
2. Let Gradle sync, then run the `app` configuration on an emulator or a
   physical device (Android 10 / API 29 or higher).
3. On first launch, grant usage-stats access and enable the app's
   accessibility service ("Digital Wellbeing") in Settings — tracking does
   not work without both.

## Notes

- A learning project built to practise Android services (AccessibilityService),
  usage-stats permissions, and MVVM in a Compose app.
