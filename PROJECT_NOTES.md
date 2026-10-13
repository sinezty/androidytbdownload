# Project Notes: androidytbdownload

## Architecture & Technical Decisions

### Core Objective
A native, senior-friendly Android music downloader that receives YouTube links via the system Share Sheet, extracts audio to 320 kbps MP3, sanitizes Turkish characters to ASCII for car audio head-unit compatibility, embeds 300x300 square cover art, and transfers music to USB OTG drives via Storage Access Framework (SAF).

### Key Architectural Choices
1. **Engine:** `youtubedl-android` (embedded Python 3.8 + yt-dlp) with native FFmpeg 64-bit binaries.
2. **YouTube Player Bypass:** Configured with extractor args `youtube:player_client=android,web` to bypass recent 403 HTTP restrictions on mobile.
3. **Car Audio Compatibility:** 
   - Non-ASCII Turkish characters normalized (`Ş -> S`, `ı -> i`, `ç -> c`, etc.).
   - MP3 ID3 tags written strictly in ID3v2.3 ISO-8859-1 format for legacy vehicular media compatibility.
4. **USB OTG Sync:** Storage Access Framework (SAF) tree URI persistence, direct root directory synchronization (no subfolder), background automatic transfer upon download completion or device insertion. Real-time detection powered by BroadcastReceiver, StorageManager.StorageVolumeCallback (API 30+), and lifecycle ON_RESUME hooks.
5. **UI & UX:** Jetpack Compose Material 3 dark theme, ultra-compact single-row USB status bar tailored for high-DPI displays, high contrast, synchronized marquee title scrolling (`velocity = 35.dp`), custom vertical scrollbar, total track badge counter, embedded Media3 ExoPlayer mini player.
6. **Localization:** Bilingual architecture with automatic runtime resolution:
   - `values/strings.xml` (Default / English)
   - `values-tr/strings.xml` (Turkish)
7. **ProGuard / R8 Optimization & Stability:**
   - Package size shrunk from 118 MB down to ~55 MB.
   - `-keep class org.apache.commons.** { *; }` added to prevent reflection breaks in `ExtraFieldUtils` when unpacking Python runtime on clean device installs.
