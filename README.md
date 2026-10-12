# androidytbdownload

<p align="center">
  <img src="app/src/main/res/drawable/ic_launcher_music.xml" width="96" height="96" alt="androidytbdownload Logo" />
</p>

<p align="center">
  <b>High-Performance YouTube-to-MP3 Downloader & Car USB OTG Synchronizer for Android</b><br>
  <i>Built natively with Jetpack Compose, Material 3, yt-dlp, and FFmpeg.</i>
</p>

<p align="center">
  <a href="README.tr.md">🇹🇷 Türkçe Dokümantasyon</a> &nbsp;|&nbsp;
  <a href="README.md">🇬🇧 English Documentation</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android_10+-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Language-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Engine-yt--dlp_+_FFmpeg-FF0000?style=flat-square&logo=youtube&logoColor=white" alt="Engine" />
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="License" />
</p>

---

## Overview

**AndroidYoutubeMp3Downloader** is an Android application engineered for zero-friction audio extraction and vehicle audio playback. Designed with accessibility and automotive compatibility in mind, it transforms the YouTube sharing experience into an automated, background pipeline: from high-quality audio extraction to ID3 tag sanitization and one-click USB OTG transfer.

---

## Core Capabilities

### ⚡ Zero-Friction Download Pipeline
* **Native Share Sheet Integration:** Share any video or playlist link directly from the YouTube app to download without opening extra prompts.
* **Autonomous Background Processing:** Foreground service execution ensures downloads and metadata extraction continue uninterrupted even when the device is locked.
* **Full Playlist Support:** Detects playlist links and provides bulk extraction with pre-parsed metadata hints.

### 🚗 Vehicle & Car Audio Compatibility
* **Automated ASCII Character Normalization:** Strips non-standard characters from file names and metadata to ensure legacy car stereos, marine audio, and embedded vehicle displays render titles without distortion or encoding artifacts.
* **Strict ID3v2.3 Tagging:** Writes metadata compliant with ISO-8859-1 standards, eliminating compatibility issues on infotainment systems that do not support modern UTF-16 tags.
* **Optimized Cover Art:** Embedded square album art processed via native FFmpeg for crystal-clear artwork displays on head units.

### 💾 USB OTG Flash Drive Management
* **Storage Access Framework (SAF) Integration:** Automatically recognizes connected USB OTG drives.
* **Filesystem Detection:** Identifies FAT32 and alternative formats, warning users when a drive format might not be supported by vehicular media units.
* **Selective & Batch Synchronization:** Transfer your entire library or individual tracks directly to USB with duplicate protection.

### 🎨 Modern Declarative Interface
* **Jetpack Compose & Material 3:** Clean dark theme optimized for readability and touch targets.
* **Embedded Media Player:** Powered by AndroidX Media3 ExoPlayer for immediate audio playback with seek support.
* **Bilingual Localization:** Seamless auto-detection for English and Turkish locales.

---

## Tech Stack & Architecture

* **UI Layer:** Jetpack Compose, Material 3, Coil Compose
* **Audio Extraction:** [youtubedl-android](https://github.com/junkfood02/youtubedl-android) (Embedded Python 3.8 + yt-dlp)
* **Media Transcoding:** Native FFmpeg 64-bit (`arm64-v8a`)
* **Persistence:** Android Room Database & DataStore Preferences
* **Playback:** AndroidX Media3 ExoPlayer
* **Concurrency:** Kotlin Coroutines & Flow

---

## Getting Started

### Prerequisites
* Android 10 (API level 29) or higher
* Android device with `arm64-v8a` architecture

### Pre-built Installation
1. Download the latest optimized production APK from the releases section or project root:
   - `MuzikIndirici-v1.0.0-release.apk`
2. Install via ADB:
   ```bash
   adb install -r MuzikIndirici-v1.0.0-release.apk
   ```
3. Grant notification permissions and set battery optimization to *Unrestricted* for seamless background queuing.

---

## Building from Source

### Setup
Clone the repository:
```bash
git clone https://github.com/sinezty/androidytbdownload.git
cd androidytbdownload
```

### Build Commands
* **Debug Build:**
  ```bash
  ./gradlew assembleDebug
  ```
* **Release Build (Optimized with R8 & Shrinkage):**
  ```bash
  ./gradlew assembleRelease
  ```

---

## Developer

Developed and maintained by **BarışY**:
* GitHub: [@sinezty](https://github.com/sinezty)
* Repository: [androidytbdownload](https://github.com/sinezty/androidytbdownload)

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
