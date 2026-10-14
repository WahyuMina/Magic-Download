# MagicDownload✨

<div align="center">
  <img src="art/Logo.png" alt="Logo MagicDownload" widht="10%"/>
</div>

MagicDownload is an Android-based media extraction application developed using Kotlin. It utilizes the `yt-dlp` engine to extract and download media from various supported web platforms.

## Support the Developer 🍵
This app is 100% free and ad-free. However, if *MagicDownload* has been helpful to you and you'd like to buy me a coffee to keep the project updated, you can show your support here:

https://saweria.co/WahyuMina

## Key Features
* **Multi-Platform Downloads:** Supports direct video and music downloads from various popular websites and social media platforms.
* **Flexible Quality Options:** Choose from various video resolutions (ranging from data-saving sizes to 1080p) and clear audio quality (MP3).
* **Automatic Merging:** Video and audio are automatically merged at the highest quality, ready for playback without extra apps.
* **Background Downloads:** Downloads continue smoothly while you use other apps, with progress monitoring via phone notifications.
* **Direct Saving:** Downloads are automatically saved to your phone's `Downloads` folder—no need to deal with confusing storage permission settings.

## Technical Stack
* **Language:** Kotlin
* **Architecture:** MVVM (Model-View-ViewModel)
* **Concurrency:** Kotlin Coroutines, LiveData
* **UI Implementation:** ViewBinding
* **Key Dependency:** [youtubedl-android](https://github.com/junkfood02/youtubedl-android)

## Build Instructions
1. Clone this repository to your local machine.
2. Open the project in **Android Studio** (AGP 8.0+ recommended). 3. Ensure `buildConfig = true` is enabled within the `buildFeatures` block of your module-level `build.gradle.kts` file.
4. Perform a Gradle Sync and run the app on an emulator or physical device (API Level 26+).

## Installation
1. Download the `MagicDownload-v1.4.0.apk` file from the **[Releases](https://github.com/WahyuMina/Magic-Download/releases/tag/V1.4.0)** section.
2. Open the downloaded APK file.
3. If an *"Install from Unknown Sources"* warning appears, grant the necessary permission to your browser or file manager.
4. Tap **Install** and wait for the process to complete. MagicDownload is ready to use!

## What's New?
* Added English language support.
* Fixed an issue where the floating mode could not be swiped while the download button was pressed.

## License & Disclaimer
This project is licensed under the MIT License.
