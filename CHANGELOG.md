# Changelog: androidytbdownload

All notable changes to this project will be documented in this file.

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
