# Torrent Player

[![Android CI & Signed Release](https://github.com/VikasTiwari199915/TorrentPlayer/actions/workflows/release.yml/badge.svg)](https://github.com/VikasTiwari199915/TorrentPlayer/actions/workflows/release.yml)
[![Latest release](https://img.shields.io/github/v/release/VikasTiwari199915/TorrentPlayer)](https://github.com/VikasTiwari199915/TorrentPlayer/releases/latest)

A mobile Android app for discovering movies and shows, managing torrent and TorBox downloads, and playing local or partially downloaded video.

**Requires Android 12 (API 31) or newer.** Development and releases now focus on mobile devices. Legacy TV source remains in the repository but is excluded from the active Gradle build and release workflow.

[Download the latest APK](https://github.com/VikasTiwari199915/TorrentPlayer/releases/latest) | [Report an issue](https://github.com/VikasTiwari199915/TorrentPlayer/issues)

## Features

### Discovery and Favorites

- Search TorrentClaw with content type, genre, audio language, season, and episode filters.
- Browse trending, popular, recently added, and platform-specific movie and show lists.
- Explore TMDB trending titles, popular movies and shows, now-playing and upcoming movies, and on-the-air shows from the idle Search screen.
- Browse TMDB seasons and episodes, with season/episode labels on torrent results.
- Inspect available quality, codec, language, audio, subtitle, size, and peer metadata.
- View backdrops and available YouTube trailers in the detail header, with configurable muted autoplay.
- Save movies and shows in a dedicated Favorites tab.
- Check ongoing favorite shows for episode changes through a daily background task. Checks require a TMDB credential and show ID, depend on Android's network/battery scheduling, and never automatically download episodes.

### Torrent Downloads

- Start downloads or playback from results, or open magnet links in compatible external apps.
- Keep torrents started for playback in the Downloads tab too.
- Pause, resume, restart, and verify downloaded pieces.
- Follow progress, downloaded size, speed, and seeders, with foreground notifications for active transfers.
- Inspect Info, Files, Pieces, Trackers, and Peers tabs, including a scrollable piece map and peer activity.
- Browse a file tree with full filenames, individual progress, file/folder checkboxes, and partial-selection indicators.
- Prioritize an episode with **Download first**, with natural episode ordering for multi-file torrents.
- Use **Prioritize beginning (sequential)** to reapply beginning-piece priority without deleting downloaded data.
- View **Uploaded (current session)** when native upload statistics are available.
- Choose whether to keep or delete local files when removing a download.

### TorBox

- Browse a dedicated TorBox library tab using your account's API key.
- Choose a video for playback or download an entire torrent using the results' icon actions.
- Group full-torrent downloads into one local entry while preserving their file hierarchy.
- View download details and per-file progress without unrelated P2P statistics.
- Use readable folder names for new downloads, with persisted folder mappings and existing paths preserved.
- Retain associated posters and title metadata when available; older library entries may not have artwork.

### Playback and Settings

- Built-in Media3/ExoPlayer playback with audio and subtitle track selection when supported by the media.
- Play in-progress files when required pieces and container metadata are available, or open files in compatible external players.
- Configure credentials, preferred quality, verified-only filtering, trailer autoplay, and automatic resume.
- Clear cached data without resetting saved API keys and settings.
- Check GitHub Releases for updates and download the APK in-app. Installation uses Android's system installer and requires user approval.

## Project Structure

```text
.
├── app/      # Mobile UI, navigation, player, and favorites scheduling
├── core/     # API clients, torrent engine, persistence, services, utilities
├── tv/       # Legacy TV source; excluded from the active build
└── .github/  # Release workflow
```

## Requirements

- Android Studio or command-line Android SDK.
- JDK 17.
- Android Gradle Plugin and Gradle wrapper from this repository.
- TorrentClaw API key.
- Optional TMDB API credential for discovery, seasons/episodes, trailers, and favorite episode checks.
- Optional TorBox API key.

The mobile app's minimum SDK is Android 12 / API 31. Install the SDK components specified in `app/build.gradle.kts` and configure `local.properties` or your SDK environment.

## Configuration

Install `torrentplayer-app-<version>.apk` from GitHub Releases, then open Settings:

- `TorrentClaw API key`: required for search and discover endpoints.
- `TMDB API credential`: optional v4 read token or v3 API key for metadata and discovery.
- `TorBox API key`: optional cloud download/streaming integration.
- Download storage location and resume behavior.

Enter your own credentials. Never include API keys, authorization headers, or private download links in source control or issue reports. Provider results and functionality depend on your account and service availability.

## Build

Debug builds:

```bash
./gradlew :app:assembleDebug
```

Release builds:

```bash
./gradlew :app:assembleRelease -PversionName=1.4.6
```

If `keystore.jks` exists in the repository root, release builds use it automatically. The following environment variables are expected:

```bash
KEYSTORE_PASSWORD=...
KEY_ALIAS=...
KEY_PASSWORD=...
```

Without `keystore.jks`, local release builds are unsigned. Never commit the keystore or its passwords. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Releases

Versions are **not bumped automatically**. Update the fallback version in `app/build.gradle.kts`, commit and push the changes, then create and push a matching new `vMAJOR.MINOR.PATCH` tag. The included workflow builds a signed mobile APK when a tag matching `v*` is pushed.

The workflow:

- Decodes `KEYSTORE_BASE64` into `keystore.jks`.
- Builds `:app:assembleRelease`.
- Passes the tag version into Gradle as `-PversionName`.
- Derives `versionCode` as `major * 10000 + minor * 100 + patch`.
- Publishes `torrentplayer-app-<version>.apk` with generated release notes.

Keep minor and patch components below 100 to avoid version-code collisions, and increase the version code for each release. The updater selects the mobile APK from GitHub Releases; it does not silently install updates. Keep the same application ID and signing key so an APK can update an existing installation.

Required repository secrets:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## Storage Notes

Downloads use the configured app media location, typically `Android/media/com.vikas.torrentplayer/TorrentPlayer/`, so compatible gallery and player apps can discover completed media. Downloads are not currently migrated to `Download/TorrentPlayer`; existing locations are retained.

Download records, file selections, and favorites are stored locally with Room. Automatic resume is configurable and defaults to off. Missing completed files are reported rather than intentionally treated as new downloads.

Room persistence is separate from libtorrent resume data: the current native resume-data serializer is disabled. Some restored torrents may require a piece recheck, and uploaded-byte totals are not reliably retained across restarts. Upload statistics are therefore labeled **current session**, not lifetime totals.

Cache clearing is separate from deleting downloaded media. Use the download removal dialog's explicit keep/delete choice to manage files. Back up important media before uninstalling the app or clearing application data.

## Torrent Playback Notes

Playback while downloading depends on container layout and codec support:

- Overall percentage does not indicate whether a video's beginning is available. Playback requires verified pieces, not merely an allocated file of the expected size.
- Sequential priority influences requests; it cannot guarantee peers will provide pieces in order.
- Container metadata, missing pieces, and device codec support affect partial-file playback. Some files need more data or a full download before they can play.
- The Pieces tab can verify and recheck incomplete pieces.
- If missing pieces are unavailable from peers, verification can identify the issue but cannot complete the torrent until peers provide those pieces.
- Subtitle metadata does not necessarily provide downloadable subtitle files; embedded tracks and available files depend on the selected media.
- Trailers depend on YouTube embedding availability and network access. Discovery listings do not guarantee downloadable media.

## Responsible Use

Torrent Player is a client application. It does not host or distribute media. Use it only with content you have the right to access, download, or share. Respect copyright law and the terms of any services you connect to.

## Development

Useful commands:

```bash
./gradlew :app:assembleDebug :core:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

The active modules are `:app` and `:core`. Use a designated emulator or test device for instrumented tests, not a device containing important downloads. The app uses Java/XML views, Material components, libtorrent4j, Media3, Room, Retrofit/OkHttp, Glide, and WorkManager.

## Reporting Issues

Include the app version, Android version, device model, reproduction steps, and relevant redacted logs. For playback problems, include the container/codec and whether the file is fully downloaded. Build success alone does not establish device playback compatibility.

## License

No project license file is currently included. A public repository alone does not grant an open-source license; third-party dependencies retain their respective licenses.
