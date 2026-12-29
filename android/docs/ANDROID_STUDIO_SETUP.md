# TIJAR — Android Studio Setup & Run Instructions

> **Environment Status:** This source project was generated in a web-only container without Java, Gradle, Kotlin compiler, or the Android SDK. **Compilation, Gradle sync, unit tests, and runtime execution have NOT been performed yet.**

---

## 1. Prerequisites (on your local machine)

- **Android Studio** (Ladybug / 2024.2 or newer recommended)
- **JDK 17** (bundled with Android Studio)
- **Android SDK Platform 35** (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- **Gradle Wrapper** (see Step 3 below — binary `gradle-wrapper.jar` cannot be generated in the cloud web container)

---

## 2. Configure Supabase Client Keys (Safe Placeholders Only)

1. Copy `local.properties.example` to `local.properties` inside the `android/` directory.
2. Fill in:
   ```properties
   sdk.dir=/absolute/path/to/your/Android/Sdk
   SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
   SUPABASE_PUBLISHABLE_KEY=YOUR_PUBLIC_PUBLISHABLE_KEY
   ```
3. **CRITICAL SECURITY RULES:**
   - **NEVER** put `service_role`, a database password, or any private secret in `local.properties` or Kotlin code.
   - `local.properties` is already listed in `.gitignore`.
   - `SupabaseConfig` rejects non-HTTPS URLs and any key containing `service_role`.

4. In **Supabase Dashboard → Authentication → URL Configuration**, add this redirect URL if testing email confirmation / password recovery:
   ```
   com.tijar.app://auth-callback
   ```

---

## 3. Open & Sync in Android Studio

1. Open Android Studio → **Open** → select the **`android/`** folder (the folder containing `settings.gradle.kts`).
2. Wait for Android Studio to detect the Gradle project and sync dependencies.
3. If Android Studio asks to create a Gradle wrapper, accept — or run locally in the `android/` folder:
   ```bash
   gradle wrapper --gradle-version 8.10.2
   ```
4. Once synced, run a debug build check:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
   *(If any dependency patch version needs adjustment in your local Maven mirror, update only `gradle/libs.versions.toml`.)*

---

## 4. Safe Testing Rules

- Create a **separate test user account** and a **separate test business**.
- **NEVER** log in with or run tests against the real **AL3AME STORE** account.
- Do **NOT** generate a signed release APK or AAB until:
  1. Exact SQL schema export, RLS policies, and RPC signatures/bodies are audited (Function Grants are already confirmed for the 18 client RPCs).
  2. All modules are wired to real RPCs and tables.
  3. All 20 verification tests pass on a real device/emulator.
  4. Release signing keystore is configured outside version control.
