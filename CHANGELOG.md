# Changelog: androidytbdownload

All notable changes to this project will be documented in this file.

## [2.0.0] - 2026-10-13

### Added
- **Direct USB Root Storage:** Saved tracks are written directly to the USB drive root directory instead of creating a `/Muzik` subfolder.
- **Automatic USB Background Transfer:** Completed downloads are automatically synced to the connected USB drive without requiring manual button clicks.
- **Dynamic Real-Time USB Detection:** Registered hardware `BroadcastReceiver` and Android 11+ `StorageManager.StorageVolumeCallback` alongside `ON_RESUME` lifecycle triggers for immediate UI response upon USB insertion.
- **Download Speed Optimization:** Configured yt-dlp with `--extractor-args "youtube:player_client=android,web"` to eliminate YouTube throttling, plus `--concurrent-fragments 4` for high-speed multi-threaded downloads.
- **Compact High-DPI UI:** Streamlined USB status bar and header into a sleek, minimal single-row component, removing intrusive FAT32 text blocks.
- **Fail-Safe & Edge-Case Protection:**
  - `Mutex` synchronization preventing concurrent write race conditions between background service and UI.
  - Interrupted/incomplete file validation on USB (detects and cleans up incomplete or 0-byte files before writing).
  - SAF `renameTo` OEM fallback: seamlessly falls back to direct creation for Android skins where document rename is unsupported on external OTG.
  - Multi-stage mount lag compensation: staggered delayed re-checks (800ms & 2000ms) after physical USB connection.
  - Multi-client yt-dlp fallbacks (`android,ios,web`) with 5x automatic fragment/network retries and SSL fallback.

## [1.0.0] - 2026-10-12

### Added
- **Native Android Share Sheet Pipeline:** Instant queueing via YouTube "Share -> Music Downloader".
- **Car Audio Tag Sanitization:** Automated ASCII character normalization and ID3v2.3 ISO-8859-1 tagging.
- **Embedded Cover Art:** Square 300x300 album cover cropping and embedding via native FFmpeg.
- **USB OTG Synchronization:** Auto-detection of USB thumb drives with FAT32 validation, batch and single track sync.
- **Bilingual Support:** Dual English and Turkish localization based on system device language.
- **Media3 ExoPlayer:** Built-in in-app mini playback bar with seek functionality.
- **Universal Device Compatibility:** ProGuard/R8 `-keep` rules for `org.apache.commons.**` enabling flawless Python initialization on clean Android 10-16 devices.
- **Documentation:** Full English (`README.md`) and Turkish (`README.tr.md`) documentation files with developer credits.

## Session Summary
- Cleaned root workspace, removing temporary screenshots and build clutter.
- Created standard `.gitignore`, `PROJECT_NOTES.md`, and `CHANGELOG.md`.
- Renamed project to `androidytbdownload`.
- Initialized local Git repository, created initial bootstrap commit, linked to self-hosted Gitea remote, and published branch `main`.
