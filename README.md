# O's glance notes

A fast, offline-first, **100% ad-free and unlocked** Android note-taking & lock-screen wallpaper app built with Jetpack Compose and Material 3. Write checklists once, style them your way, and apply them directly to your lock screen, home screen, or both in one tap.

## Features

- **Zero Ads & Zero Paywalls** — No ads, no tracking, no internet permission, and no "Plus" subscription locks.
- **Multi-Wall Notebooks** — Organize notes into unlimited walls (starts with `Home`, `Work`, and `Shopping`), switch via tabs or the 2-column wall gallery, and rename or duplicate anytime.
- **Tactile Checklist Editor** — Tap to edit inline, drag the grip handle to reorder, tap to check off with strikethrough, and swipe left to delete (with Undo).
- **Rich Lock-Screen Customization**
  - **Backgrounds**: Use your own photo (Gallery/Files & Photo Picker with EXIF orientation support and adjustable dim overlay), **16 gradients**, or **16 solid colors** (including pure black AMOLED).
  - **Typography**: **10 font styles** (`Clean Sans`, `Editorial`, `Serif Bold`, `Bold Caps`, `Condensed`, `Airy Light`, `Mono`, `Mono Bold`, `Italic`, `Soft`).
  - **Highlight Boxes**: **9 box styles** (`Dark Pill`, `Light Pill`, `Plain`, `Glass`, `Terracotta`, `Left Bar`, `Cream`, `Sage Pill`, `Obsidian Rim`) + 4 ink modes (`Auto`, `White`, `Ink`, `Warm Cream`).
  - **Layout**: Alignment (`Left`, `Center`, `Right`), text size (`Compact`, `Medium`, `Large`), vertical position (`Upper`, `Center`, `Lower`), and toggles for completed notes & wall title.
- **One-Tap Apply & Fallbacks** — Renders a crisp device-resolution bitmap via `WallpaperManager` (`FLAG_LOCK` / `FLAG_SYSTEM`), plus **Save PNG** to `Pictures/GlanceNotes` and OEM lock-screen troubleshooting tips.
- **Home Screen Widget** — Displays your active wall's checklist directly on the home screen (`GlanceWidgetProvider`).
- **Offline JSON Backup & Restore** — Export and restore all walls locally without cloud accounts.

## Tech Stack

- **Language**: Kotlin (`2.2.10`)
- **UI**: Jetpack Compose (BOM `2026.02.01`) + Material 3
- **Architecture**: MVVM (`AndroidViewModel` + `StateFlow`), custom `Canvas` vector icons, `ImageDecoder` / `StaticLayout` bitmap renderer
- **Storage**: Local JSON persistence (`filesDir`) & internal photo cache
- **SDK**: `minSdk 26` (Android 8.0+) · `targetSdk 37` · `compileSdk 37`
- **Build**: Gradle (AGP `9.4.1`), Java 11

## Building & Running

1. Open the project in Android Studio (or run via Gradle CLI).
2. Build the debug APK and run unit tests:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
3. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
