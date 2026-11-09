# AndroidYoutubeMp3Downloader

<p align="center">
  <img src="docs/icon.svg" width="96" height="96" alt="AndroidYoutubeMp3Downloader Logo" />
</p>

<p align="center">
  <b>High-Speed YouTube-to-MP3 Downloader & Automotive USB OTG Synchronizer for Android</b><br>
  <i>Built natively with Jetpack Compose, Material 3, embedded yt-dlp, and 64-bit native FFmpeg.</i>
</p>

<p align="center">
  <a href="README.tr.md">🇹🇷 Türkçe</a> &nbsp;|&nbsp;
  <a href="README.md">🇬🇧 English</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Version-v2.0.0-E50914?style=flat-square" alt="Version" />
  <img src="https://img.shields.io/badge/Platform-Android_10+-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform" />
  <img src="https://img.shields.io/badge/Language-Kotlin_2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose_Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Engine-yt--dlp_+_FFmpeg-FF0000?style=flat-square&logo=youtube&logoColor=white" alt="Engine" />
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="License" />
</p>

---

## 📸 Screenshots

<table align="center">
  <tr>
    <td align="center" width="25%">
      <b>Library & Download Queue</b><br><br>
      <img src="docs/screenshots/01_playlist_view.png" width="220" alt="Track List" />
    </td>
    <td align="center" width="25%">
      <b>Embedded Media Player</b><br><br>
      <img src="docs/screenshots/02_mini_player.png" width="220" alt="ExoPlayer" />
    </td>
    <td align="center" width="25%">
      <b>Advanced / Secret Settings</b><br><br>
      <img src="docs/screenshots/03_settings.png" width="220" alt="Settings Dialog" />
    </td>
    <td align="center" width="25%">
      <b>Minimalist Empty State</b><br><br>
      <img src="docs/screenshots/04_empty_state.png" width="220" alt="Empty State" />
    </td>
  </tr>
</table>

---

## 📖 Overview

**AndroidYoutubeMp3Downloader** is an Android application engineered for zero-friction audio extraction and vehicle audio playback. Designed with accessibility, speed, and automotive hardware compatibility in mind, it transforms the YouTube sharing experience into an automated, background pipeline: from high-speed 320 kbps MP3 extraction to car-compatible ID3 tag sanitization and **autonomous USB OTG synchronization**.

No complex configurations required: simply tap **Share ➔ Music Downloader** inside the official YouTube app. The track downloads in the background, metadata is sanitized for vehicle media compatibility, and it is automatically written to the root directory of any connected USB drive.

---

## 🚀 Key Features

### ⚡ Zero-Friction High-Speed Downloading
* **Native Share Sheet Integration:** Share any video or playlist link directly from the YouTube app to initiate queueing instantly.
* **YouTube Throttling Bypass:** Overcomes bandwidth limits imposed on web players by leveraging a multi-client fallback pipeline (`android, ios, web`) and 4-channel parallel fragment downloading (`--concurrent-fragments 4`). Downloads complete in seconds.
* **Full Playlist Support:** Detects playlist links and queues entire albums or collections with a single confirmation.
* **Foreground Service Architecture:** Downloads proceed uninterrupted even when the device is locked or when switching between apps.

### 🚗 100% Car Audio & Head-Unit Compatibility
* **Automated ASCII Character Normalization:** Legacy vehicular stereos, marine receivers, and embedded infotainment screens often garble non-ASCII characters. Non-English and Turkish characters (`Ş ➔ S`, `ı ➔ i`, `ğ ➔ g`, `ü ➔ u`, `ö ➔ o`, `ç ➔ c`) are cleanly normalized to prevent `?` or corrupted display artifacts.
* **Strict ID3v2.3 ISO-8859-1 Tagging:** Writes tags adhering strictly to the universal automotive standard, eliminating encoding crashes on legacy car dashboards.
* **Embedded 300x300 Album Art:** Video thumbnails are cropped to square and embedded directly into the MP3 metadata via native FFmpeg.

### 💾 Smart USB OTG Flash Drive Management
* **Direct Root Directory Sync:** Saves tracks directly to the USB drive root (`/`), avoiding deep nested folders that confuse older car stereos.
* **Automatic Background Sync:** If a USB drive is attached, newly finished downloads are written automatically to the flash drive in the background without needing manual user intervention.
* **Real-Time Hardware Detection:** Hardware `BroadcastReceiver` and modern `StorageVolumeCallback` provide instantaneous UI status updates whenever a drive is plugged or unplugged.
* **Duplicate & Corrupt File Guard:** Skips already copied tracks and detects/repairs incomplete files caused by early drive removals.
* **Concurrency Lock (`Mutex`):** Protects the filesystem from concurrent write conflicts between background download services and manual UI actions.

### 🎨 Modern, Compact & Accessible UI
* **Jetpack Compose & Material 3:** Dark theme with high contrast, optimized for visibility and one-handed operation.
* **Built-in ExoPlayer Mini-Player:** Immediate in-app audio preview with seek bar, play/pause, and track skip controls.
* **Bilingual Localization:** Automatically adapts to English or Turkish based on device system settings.
* **Compact Status Bar:** Tailored for high-DPI screens without consuming excessive vertical space.

---

## 🛠️ Tech Stack & Architecture

| Layer | Technology | Details |
|---|---|---|
| **UI** | Jetpack Compose + Material 3 | Declarative, reactive UI components |
| **Image Loading** | Coil Compose 2.7.0 | Memory caching and asynchronous rendering |
| **Extraction Engine** | `youtubedl-android` 0.18.1 | Embedded Python 3.8 + yt-dlp runtime |
| **Transcoding** | Native FFmpeg (`arm64-v8a`) | 64-bit compiled audio extraction & ID3 embedding |
| **Database** | Room 2.6.1 + KSP | SQLite track history & persistent volume storage |
| **Preferences** | DataStore Preferences 1.1.1 | Type-safe user settings |
| **Playback** | AndroidX Media3 ExoPlayer 1.5.0 | Low-latency native audio playback |
| **Background Tasks** | WorkManager 2.10.0 | Daily silent yt-dlp binary updates |
| **Concurrency** | Kotlin Coroutines + StateFlow | Reactive streams and background thread pools |
| **Optimization** | ProGuard / R8 Shrinkage | Shrunk from 118 MB down to ~58 MB with reflection protections |

---

## 📲 Installation

### Pre-built APK (Recommended)
1. Grab the latest release APK from the [Releases](../../releases) tab:
   - **`MuzikIndirici-v2.0.0-release.apk`**
2. Install via ADB or by opening the file directly on your device:
   ```bash
   adb install -r MuzikIndirici-v2.0.0-release.apk
   ```
3. Grant notification permissions on first launch and set battery optimization to *Unrestricted* to allow smooth background downloads.

---

## 💻 Building from Source

### Prerequisites
* Android Studio Ladybug (2024.2+) or later
* JDK 17
* Android SDK Platform 35
* `arm64-v8a` target device or emulator

```bash
# Clone the repository
git clone https://github.com/sinezty/androidytbdownload.git
cd androidytbdownload

# Debug build:
./gradlew assembleDebug

# Optimized signed release build:
./gradlew assembleRelease
```

The resulting binary will be located at `app/build/outputs/apk/release/app-release.apk`.

---

## 👨‍💻 Developer

**BarışY**
* GitHub: [@sinezty](https://github.com/sinezty)
* Project Repository: [androidytbdownload](https://github.com/sinezty/androidytbdownload)

Contributions, feature suggestions, and bug reports are welcome via [Issues](../../issues)!

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.
