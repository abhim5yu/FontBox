# FontBox

Android font manager — import TTF/OTF/WOFF/WOFF2 files (individually or from a zip), move them into a folder you choose, auto-import new downloads (fonts and zips), preview them live as colorful specimen cards, pair fonts in a Playground sandbox, organize them into Collections, check for and install updates from GitHub Releases, and clean up duplicates. A native Kotlin/Compose port of a "Font Keeper" web app.

> **Read `CLAUDE.md` first** — it's the locked tech-stack/workflow contract for this repo. This README is the state-of-the-project handover doc.

## Stack

| Layer | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Navigation | Jetpack Navigation Compose — type-safe `@Serializable` routes, persistent bottom nav (Library / Playground / Collections / Settings) |
| Async / state | Coroutines + StateFlow |
| Local data | Room (font + collection metadata, v3 schema) + DataStore (folder, auto-import, theme mode, default specimen text) + app-internal cache (font binaries for rendering) + user-picked SAF folder (canonical copies) |
| Background work | WorkManager: daily orphan-file cleanup, ~15 min Downloads watcher (auto-import, fonts and zips) |
| Updates | In-app "Check for updates" against this repo's GitHub Releases (public API, no token) — see `ui/update/` |
| DI | Hilt |
| Build | Gradle Kotlin DSL |
| Tests | JUnit4, MockK, Compose UI tests |

## Module layout

```
app/src/main/java/com/abhim5yu/fontbox/
  data/local/        Room entities (Font, Collection) + DAOs + database (v3)
  data/repository/    FontRepository, CollectionRepository, SettingsRepository, UpdateRepository
  di/                 Hilt modules
  worker/             FontMaintenanceWorker (orphan cleanup), DownloadsWatcherWorker (auto-import: fonts + zips)
  ui/theme/           Material 3 tokens, rotating pastel card-hue palette, ThemeViewModel (light/dark/system)
  ui/components/      Shared BentoCard
  ui/navigation/      NavHost with persistent bottom bar + type-safe routes
  ui/fontlist/        Library tab: specimen-card grid, specimen text/size controls, +Add (files or zip), search, sort/favorites dropdown
  ui/detail/          Full glyph-sheet preview for one font
  ui/playground/      Font-pairing sandbox: heading/body font pickers, line-height/letter-spacing/variable-weight sliders
  ui/collections/     Collections list + detail (add/remove fonts via checklist dialog)
  ui/update/           Check-for-updates card: fetches latest GitHub Release, downloads with progress, verifies package name, guides the user through "install unknown apps" and a confirmed install — never installs silently
  ui/settings/        App updates, theme mode, default specimen text, storage total, folder picker, zip import, auto-import toggle, duplicate scan/remove
```

### How the in-app updater stays accurate

The GitHub Release tag (e.g. `v1.4.42`) and the app's hand-bumped `versionName` (e.g. `1.4.0`) don't share a format, so they can't be compared as semver. Instead `release.yml` computes the release tag *before* building, passes it to Gradle as `-PreleaseTag=<tag>`, and `app/build.gradle.kts` bakes it into `BuildConfig.RELEASE_TAG`. The exact same tag is then used to publish the GitHub Release. So "installed" (`BuildConfig.RELEASE_TAG`) vs "latest" (`GET /repos/.../releases/latest` → `tag_name`) is a simple string comparison with no parsing involved. A local/manual build (no `-PreleaseTag` passed) falls back to `RELEASE_TAG = "dev"`, which will always show as "update available" — expected, since a dev build has no corresponding release tag.

Fonts are picked with `ACTION_OPEN_DOCUMENT` (no storage permission needed on API 26+), hashed (SHA-256) for duplicate detection, cached in app-private storage for rendering via `androidx.compose.ui.text.font.Font(File)`, and — if a folder has been chosen in Settings — also written there as the canonical, user-browsable copy. Collections store font IDs denormalized as a comma-joined string on the collection row (v1 tradeoff for simplicity).

**Known scoped-storage limit:** the Downloads auto-import worker sees other apps' downloads on Android 12L and below via `READ_EXTERNAL_STORAGE`, and on Android 11+ only once the user grants "All files access" (`MANAGE_EXTERNAL_STORAGE`) in Settings — a sensitive permission, fine for GitHub Releases distribution but a Play Store blocker without a qualifying use case. Same section also notes: auto-import never happens faster than ~15 minutes (WorkManager's hard minimum).

## Build & test locally

```
gradle assembleDebug
gradle testDebugUnitTest
gradle connectedAndroidTest   # needs a device/emulator
```

(No Gradle wrapper jar is committed — CI provisions Gradle directly via `gradle/actions/setup-gradle`. A local `gradle assembleDebug` with no `-PreleaseTag` builds with `BuildConfig.RELEASE_TAG = "dev"`.)

## CI/CD

- **`.github/workflows/build.yml`** — unit tests + debug APK on every push/PR to `main`.
- **`.github/workflows/release.yml`** — on every push to `main`: computes the release tag first, builds debug + release APKs with that tag baked in via `-PreleaseTag` (release is signed if `KEYSTORE_BASE64`/`KEYSTORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` secrets are set, unsigned otherwise — never hard-fails the run over missing secrets), and publishes both to a new GitHub Release under that same tag.

## Status

v1.4.0 — added the in-app updater (CLAUDE.md §7): a "Check for updates" card in Settings that hits this repo's public GitHub Releases API, shows installed-vs-latest by exact tag match (see above for why), downloads the chosen APK asset with a progress bar, verifies the downloaded file's package name matches this app before offering to install it, and guides the user to grant "Install unknown apps" if needed — the install itself always requires explicit user confirmation, never silent. Also fixed from the previous round: Settings screen now scrolls (Auto-import and Duplicates cards were previously clipped/unreachable), shows the picked folder's actual name, equal-width theme buttons, and the Downloads watcher now also picks up `.zip` files, not just bare font files.

Everything from v1.0–1.3 (Library redesign, Playground, Collections, folder/zip import, duplicate detection, type-safe nav, CI/release workflows) still in place.

**Not yet built**: Backup & Restore (SAF export/import of the whole library) — CLAUDE.md §6. Nothing verified on a physical device yet. **Compile-error track record so far, for whoever picks this up next:** an XML comment with a literal `--`, a broken `Modifier` chain calling `Box()` with no content, a stale test constructor after a dependency was added, an orphaned unrelated file left in the repo, and twice now a missing `androidx.compose.ui.unit.dp` import in a new file. None of these were caught before pushing — **always re-check new/edited files for exactly these patterns** before pushing, don't rely solely on the next CI run to catch them.

## AI handover notes

If you're an AI picking this project back up: **read `CLAUDE.md` first**, then this README. Check the most recent Actions run before assuming the project compiles. When you ship a change, bump `versionCode`/`versionName` in `app/build.gradle.kts`, update the **Status** section above, and keep this file in sync with what's actually in the repo.
