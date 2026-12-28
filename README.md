# FrostSoulX TV

Smart TV / Android TV edition of **FrostSoulX**, adapted for 10-foot living-room screens, D-pad remote navigation, and hardware media key playback.

> Based on FrostSoulX / ArchiveTune (GPL-3.0). Retains all original GPL-3.0 notices.

## Smart TV Features

- **Leanback TV App**: Dedicated `tv` product flavor (`applicationIdSuffix = ".tv"`) with `LEANBACK_LAUNCHER`, landscape lock, TV banner, and optional non-TV hardware features (`touchscreen`, `microphone`, `camera`, `telephony`).
- **10-Foot D-Pad Navigation Rail**: `Home`, `Search`, `Library`, `Settings`, plus a quick **`Playing`** shortcut whenever a track is loaded, with high-contrast `2dp` focus rings and `1.06x` focus scaling.
- **Dedicated Landscape Now Playing (`TvNowPlayingScreen`)**:
  - Large album artwork & readable metadata on the left.
  - Switchable **auto-scrolling synced lyrics** or **D-pad navigable queue** on the right.
  - Remote-friendly seekbar (`D-pad Left/Right` jumps ±10s).
  - Big focus-ring transport row: `Shuffle`, `Previous`, `Play/Pause` (auto-focused on open), `Next`, `Repeat`, `Like`, `Lyrics/Queue`, and `Infinity Mode`.
- **Hardware Remote & Media Key Playback**:
  - `Play / Pause`, `Play`, `Pause`, `Next`, `Previous`, `Fast Forward` (+10s), `Rewind` (-10s), and `Stop` work anywhere in the app.
- **Infinity Mode & Separated `Up next`**: Inherits FrostSoulX's 62% non-listened discovery mix, 4-hour Infinity Mode batch cap, and priority user-added `Up next` queue.

## Building

```bash
# Universal Android TV release APK (works on arm64, armeabi-v7a, x86, x86_64 TVs/boxes)
./gradlew assembleGmsTvUniversalRelease --no-daemon

# arm64-only Android TV release APK
./gradlew assembleGmsTvArm64Release --no-daemon
```

## Sideloading to Android TV / Google TV / Fire TV

```bash
adb connect <TV_IP>:5555
adb install -r app/build/outputs/apk/gmsTvUniversal/release/*.apk
```
