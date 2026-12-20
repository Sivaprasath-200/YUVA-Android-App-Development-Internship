# PocketSpend — Offline Daily Expense Tracker (Android Studio / Java)

**Week 3 Deliverable — Build the App (YuvaIntern Android App Development Internship)**  
Developer: **Sivaprasath K**

## Implemented v1 Features
1. **Add an Expense** (`AddExpenseActivity`) — numeric INR amount validation (`> 0`), 6 selectable category chips (`Food`, `Travel`, `Study`, `Bills`, `Shopping`, `Other`), `DatePickerDialog` defaulting to today, and optional note.
2. **View Saved Expenses List** (`ExpensesListActivity`) — newest-first `RecyclerView` with category badges, running total header, category filter chips, empty-state text, `+` FAB shortcut, and `AlertDialog`-guarded delete.
3. **Offline Local Persistence** (`ExpenseStorage`) — serializes all expenses as a JSON array in Android `SharedPreferences` (`pocketspend_prefs` / key `expenses_list`) using built-in `org.json` so entries stay after closing the app.

Also included: **Home Dashboard** (`MainActivity`), **Settings** (`SettingsActivity`, with an optional **Load Sample Data (5 Entries)** button totaling `₹2,485.00` for quick testing and `Clear All` confirmation), and **About** (`AboutActivity`).

## Tech Stack
- **Language:** Java 17
- **UI:** XML Material Layouts (`Theme.Material3.Light.NoActionBar`, `ConstraintLayout`, `RecyclerView`, `BottomNavigationView`)
- **Storage:** `SharedPreferences` + built-in `org.json` (zero network/backend required)
- **Target API:** `compileSdk 36`, `targetSdk 36`, `minSdk 23`

## How to Build & Run in Android Studio
**Recommended (avoids local Gradle wrapper mismatches):**
1. Open Android Studio → **New Project** → **Empty Views Activity** → Language: **Java**, Package name: `com.sivaprasath.pocketspend`, Minimum SDK: **API 23**.
2. Copy the contents of `app/src/main/` from this repo into your project's `app/src/main/` folder (replace existing `MainActivity.java` and `res/` files).
3. Ensure these dependencies are in `app/build.gradle`:
   - `androidx.appcompat:appcompat:1.8.0`
   - `com.google.android.material:material:1.14.0`
   - `androidx.constraintlayout:constraintlayout:2.2.2`
   - `androidx.recyclerview:recyclerview:1.4.0`
4. Click **Sync Now**, then run on an emulator or Android phone (**Run ▶**).
5. To generate the APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)** (output usually under `app/build/outputs/apk/debug/app-debug.apk`).

## Testing Persistence
1. Open **Settings** → tap **Load Sample Data (5 Entries)** (or add an expense manually from Home).
2. Confirm **Home** shows `₹2,485.00` and **Expenses** lists all 5 items newest-first.
3. Force-close the app from Recents and reopen it — all entries remain saved offline.
