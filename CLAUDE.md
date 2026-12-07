# CLAUDE.md — Native Android Development Instructions

> Build reliable, polished native Android apps with minimal rework and token waste. Follow existing project conventions; do not invent unrequested features or requirements.

## 1. Project Context (Fill Per App)
- **App name:** FontBox
- **App purpose:** Import, organize, and live-preview custom font files (TTF/OTF/WOFF/WOFF2) on-device.
- **Target users:** Designers/developers who sideload custom fonts and want a quick way to browse, favorite, rename, and preview them.
- **Package / Application ID:** `com.abhim5yu.fontbox`
- **SDKs:** `compileSdk 35` | `targetSdk 35` | `minSdk 26`
- **Build & verify commands:** `gradle :app:compileDebugKotlin` (fast check, no wrapper committed) | `gradle :app:assembleRelease` (release)
- **Constraints / Known issues:** No Gradle wrapper jar committed — CI provisions Gradle via `gradle/actions/setup-gradle`; locally run `gradle wrapper --gradle-version 8.9` once if you want `./gradlew`. Nothing yet verified on a physical device.

## 2. Locked Tech Stack & Architecture
- **Stack:** Kotlin 2.0+, Jetpack Compose + Material 3, MVVM (Unidirectional Data Flow), Navigation Compose (type-safe `@Serializable` routes, pass IDs only), Coroutines + `StateFlow` (`collectAsStateWithLifecycle`), Room (relational data), DataStore (preferences), WorkManager (deferrable tasks), AlarmManager (exact timing only when required), Hilt + KSP, Gradle Kotlin DSL (`gradle/libs.versions.toml`).
- **Prohibited:** XML UI layouts, Java, WebView/HTML/CSS/JS interfaces, LiveData, KAPT, RxJava, `GlobalScope`, Accompanist, or unrequested libraries.
- **Structure (adapt to existing):**
  - `data/` (entities, DAOs, DataStore, repositories) | `di/` (Hilt modules) | `domain/` (models/use cases) | `navigation/` (NavHost & routes) | `ui/components/` | `ui/screens/` (screens, ViewModels, UiState) | `ui/theme/` (colors, type, shapes, motion).
  - FontBox's current layout uses `ui/fontlist/` and `ui/detail/` instead of a flat `ui/screens/` — keep that naming, don't rename without asking.

## 3. Workflow, Git & Token-Saving Rules
- **Confirm understanding & exact location first (CRITICAL):** Before creating, editing, or deleting any file, **STOP** and write a brief 2–4 line summary stating:
  1. **What you understood** the user wants.
  2. **Where exactly** it goes in the app and code (e.g., *"In Home screen (`HomeScreen.kt`), inside the top summary card..."* or *"In Settings (`SettingsScreen.kt`), under the About section..."*).
  3. **Any unclear detail or question**—if anything is ambiguous, ask before touching code.
  Wait for the user's confirmation (`go`, `yes`, `do it`) before writing or modifying files, unless the user explicitly added `NO CONFIRM` / `DO IT NOW` in their prompt.
- **Name before repo:** Always establish a distinct, purposeful app name (and matching package/repo name) before creating or naming a repository—never use generic placeholder names like "Food Tracking App" or "Todo App".
- **Inspect first:** Read target files, `libs.versions.toml`, and existing utilities before editing.
- **One file at a time:** Deliver complete, compile-ready files sequentially (keep files under ~250 lines by splitting sub-composables)—never dump the whole app in one response or leave `// TODO` stubs/truncated code.
- **Surgical edits:** Patch only affected functions/components; never rewrite working files or modify `libs.versions.toml`, `AndroidManifest.xml`, package IDs, or signing configs without explicit permission.
- **Git safety:** Work directly on the default branch (`main`). Never force-push, reset, rewrite history, or push broken/unverified builds.
- **Concise output & Updated Files list:** Keep explanations brief and avoid unsolicited unit tests. End every code response with a concise **Updated Files** bullet list showing each created or modified file path and what changed in it.
- **Proactive suggestions:** At the end of a response, proactively offer 1–3 brief, practical suggestions, UX refinements, or alternative approaches ("why not do X instead?" or "we could also add Y") relevant to the current feature—grounded in the app's purpose, without bloating scope or asking generic "what features do you want?" questions.
- **Long-chat & credit-saving alert:** When the current conversation grows long (e.g., after ~8–10 turns, multiple completed files, or heavy code exchanges), proactively warn that context is getting long and suggest starting a **new chat** for better credit usage—along with a compact 3–5 bullet **Handoff Summary** (completed files, current state, and exact next step) ready to paste into the fresh chat.

## 4. Compose UI, Layout & Motion
- **Function-driven design:** Tailor layout hierarchy, density, and components specifically to the app's core function. Follow Material 3 × Soft Bento Grid × Minimal Neo-brutalism × Swiss Minimalism; avoid generic SaaS templates, purple/blue gradients, heavy drop shadows, and decorative clutter.
- **Curved edges only:** Never draw sharp or square-edged boxes—always apply rounded corners (`RoundedCornerShape` / theme shape tokens) to every container, card, button, surface, input field, badge, dialog, and sheet.
- **Color & Type:** 60% neutral background / 30% surface / 10% accent via `MaterialTheme.colorScheme` (never hardcode `Color(0xFF...)`). Max 2 font families; `~16sp` body text respecting system font scaling; `4dp`/`8dp` spacing grid.
- **Adaptive & Accessible:** Use Compose `Row`, `Column`, `Box`, `Lazy*`, `weight`, and `WindowSizeClass`—never fixed screen dimensions. Handle edge-to-edge system bar, cutout, and `imePadding()` insets. Minimum `48dp` touch targets, `contentDescription` on informative icons, and full light/dark theme support.
- **Native Motion:** Centralize durations/easing in `ui/theme/`. Animate GPU-friendly properties (`alpha`, `scale`, `translation`). Press feedback: `~120ms` subtle scale (`0.96f`); list item entrance: `~12dp` vertical offset + fade (`~300ms`, `40ms` stagger); screen/modal transitions: `~250ms`. Respect system reduced-motion settings.

## 5. Compose Performance, State & Lifecycle
- **Stateless & Hoisted:** Reusable composables take `modifier: Modifier = Modifier` first, receive state/callbacks, and avoid internal business state.
- **Side Effects & Cleanup:** No direct side effects or state writes during composition. Use `LaunchedEffect` for one-off events and `DisposableEffect` to release listeners/sensors/players.
- **Lists & Heavy Work:** Provide stable `key` and `contentType` on `LazyColumn`/`LazyRow`. Keep sorting, filtering, and I/O out of composables; use `derivedStateOf` only when beneficial.
- **State Survival:** Model `Loading`, `Success`, `Error`, and `Empty` explicitly in `UiState`. Never pass `Context` into a `ViewModel`. Use `SavedStateHandle` and `rememberSaveable` for state surviving rotation and process death.
- **Previews:** Include light and dark `@Preview(showBackground = true)` functions with sample data in new UI files.

## 6. Data, Security & Permissions
- **Safe Persistence:** Never clear, reset, or overwrite user data during Room migrations; always write backward-compatible migrations. Validate all user and imported inputs.
- **Mandatory Backup & Restore (SAF):** Every app must include **Backup & Restore** in Settings using Android's system file picker (`CreateDocument` / `OpenDocument` SAF). Export lightweight text-only apps as a versioned `.json` file; export apps with images or large datasets as a streamed `.zip` archive containing `manifest.json`, `data.json` (or a WAL-checkpointed Room `.db`), and an `images/` folder. Store media as compressed files in `filesDir/images/` referenced by relative path in Room—never store Base64 or raw image blobs inside JSON or SQLite. Validate archive schema/integrity and confirm with the user before restoring.
- **Threading & Errors:** Run blocking I/O on `Dispatchers.IO` inside managed scopes (`viewModelScope`). Wrap repository/network calls in `Result<T>` or sealed error states—never let uncaught exceptions crash the UI.
- **Zero Hardcoded Secrets:** Never commit API keys, tokens, keystores, or signing passwords. Use local untracked config or GitHub Actions Secrets; never log sensitive values.
- **Permissions:** Request least-privilege runtime permissions before invoking protected APIs; handle denial and permanent denial gracefully.

## 7. In-App Settings & GitHub Update Flow
- **Settings Screen:** Every app must include an accessible Settings screen with **Backup & Restore** and a user-triggered **Check for updates** action pointing only to the configured GitHub repository releases.
- **Update States & Install:** Display installed vs. available version and clear states (checking, up-to-date, available, download progress, error/retry). Verify APK download completion and package/signature match before launching Android's `PackageInstaller` / system installer.
- **Platform Rules:** Guide users cleanly to system settings if "Install unknown apps" permission is needed; never embed private GitHub tokens in the APK or attempt silent background installs.

## 8. Release Signing, CI/CD & Verification
- **Persistent Signing Key:** Generate the release keystore once per app; reuse the exact same signing identity across all updates so APKs install over existing versions. Store keystores/credentials in GitHub Actions Secrets only.
- **GitHub Actions:** Maintain build and release workflows that fail immediately on compile, test, or signing errors; attach signed APKs (and AABs when applicable) to versioned GitHub Releases. Add R8/ProGuard keep rules for `@Serializable`/reflection models.
- **Honest Verification:** Run `./gradlew :app:compileDebugKotlin` (and full build/tests before release). Report exact verified checks vs. skipped checks—never claim unverified builds, previews, or device tests succeeded.

## FontBox-specific deltas from this baseline (as of v1.0.1)
- Routes were just migrated to type-safe `@Serializable` (section 2) — see `ui/navigation/`.
- Settings screen, Backup & Restore (SAF), and in-app GitHub update flow (sections 6–7) are **not built yet** — next task.
- Existing unit/UI tests predate this file's "avoid unsolicited tests" rule and were left in place; no new tests will be added unless requested.
- No `libs.versions.toml` yet — dependencies are declared inline in `app/build.gradle.kts`. Not migrated without explicit permission per section 3.
