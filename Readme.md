# Study Tracker — Project Documentation

A native Android application for scheduling, tracking, and analyzing personal study sessions. Built with Jetpack Compose, Room, and modern Android architecture components.

---

## Table of Contents

1. [Versions & Tech Stack](#versions--tech-stack)
2. [Running Locally](#running-locally)
3. [Entity Diagrams](#entity-diagrams)
4. [Data Flow](#data-flow)
5. [Page Navigation Flow](#page-navigation-flow)
6. [Topics Covered](#topics-covered)

---

## Versions & Tech Stack

### SDK & Build

| Property            | Value                        |
|---------------------|------------------------------|
| Min SDK             | 26 (Android 8.0 Oreo)        |
| Target SDK          | 34 (Android 14)              |
| Compile SDK         | 34                           |
| Gradle              | 8.13                         |
| AGP (Android Gradle Plugin) | 8.13.2              |
| Java Compatibility  | Java 17                      |
| JVM Target          | 17                           |

### Language & Core

| Library                         | Version     |
|---------------------------------|-------------|
| Kotlin                          | 1.9.10      |
| KSP (Kotlin Symbol Processing)  | 1.9.10-1.0.13 |
| Kotlin Coroutines (Android)     | 1.7.3       |

### Jetpack Compose

| Library                              | Version / BOM        |
|--------------------------------------|----------------------|
| Compose BOM                          | 2023.10.01           |
| compose.ui, ui-graphics, foundation  | (BOM-managed)        |
| Material3                            | (BOM-managed)        |
| material-icons-extended              | (BOM-managed)        |
| Activity Compose                     | 1.8.2                |
| Navigation Compose                   | 2.7.6                |

### Architecture & Persistence

| Library                              | Version     |
|--------------------------------------|-------------|
| Room Runtime + KTX                   | 2.6.1       |
| DataStore Preferences                | 1.0.0       |
| Lifecycle Runtime KTX                | 2.7.0       |
| Lifecycle Runtime Compose            | 2.7.0       |
| Lifecycle ViewModel Compose          | 2.7.0       |
| AndroidX Core KTX                    | 1.12.0      |

### UI Extras

| Library                              | Version     |
|--------------------------------------|-------------|
| Accompanist Pager                    | 0.32.0      |
| Accompanist Pager Indicators         | 0.32.0      |

---

## Running Locally

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK 17** (bundled with Android Studio or standalone)
- **Android device or emulator** running API 26+
- **USB debugging** enabled on physical device (if applicable)

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/your-org/study-tracker.git
cd study-tracker
```

**2. Open in Android Studio**

`File → Open → select the project root folder`

Android Studio will automatically detect the Gradle wrapper and sync dependencies. This may take a few minutes on first open.

**3. Sync Gradle**

If sync does not trigger automatically:

`File → Sync Project with Gradle Files`

Or via terminal:
```bash
./gradlew build
```

**4. Run the app**

- Select a run configuration (`app`)
- Choose a connected device or emulator (API 26+)
- Click **Run ▶** or press `Shift + F10`

Via terminal:
```bash
./gradlew installDebug
adb shell am start -n com.studytracker/.MainActivity
```

### Permissions Required at Runtime

| Permission                    | When Prompted                         |
|-------------------------------|---------------------------------------|
| `POST_NOTIFICATIONS`          | On first launch (Android 13+)         |
| `SCHEDULE_EXACT_ALARM`        | Declared; system-granted on API 26–30 |

> On Android 12+ (API 31+), exact alarm permission may require the user to manually enable it via **Settings → Apps → Special app access → Alarms & reminders**.

### Build Variants

| Variant  | Description                                   |
|----------|-----------------------------------------------|
| `debug`  | Default dev build, no minification            |
| `release`| Minification disabled; ProGuard rules applied |

---

## Entity Diagrams

### Session

```
┌─────────────────────────────────┐
│           sessions              │
├──────────────────┬──────────────┤
│ id               │ INTEGER PK   │  auto-generated
│ name             │ TEXT         │  e.g. "Mathematics"
│ repeatDays       │ TEXT         │  e.g. "MON,WED,FRI"
│ notificationTime │ TEXT         │  format: "HH:mm"
│ defaultDuration  │ INTEGER      │  minutes (e.g. 25)
│ isActive         │ BOOLEAN      │  default true
└──────────────────┴──────────────┘
```

### StudyRecord

```
┌─────────────────────────────────┐
│          study_records          │
├──────────────────┬──────────────┤
│ id               │ INTEGER PK   │  auto-generated
│ sessionId        │ INTEGER FK   │  → sessions.id
│ sessionName      │ TEXT         │  denormalised copy
│ startTime        │ INTEGER      │  Unix millis
│ endTime          │ INTEGER      │  Unix millis
│ duration         │ INTEGER      │  millis
│ status           │ TEXT (enum)  │  ATTENDED | MISSED | PARTIAL
└──────────────────┴──────────────┘
```

### Relationships

```
sessions                study_records
┌──────────┐            ┌─────────────────┐
│ id  ─────┼────────1───┤ sessionId        │
│ name     │     ╲  *   │ sessionName      │
│ ...      │            │ startTime        │
└──────────┘            │ endTime          │
                        │ duration         │
                        │ status           │
                        └─────────────────┘

Cardinality: one Session → many StudyRecords
```

### UserPreferences (DataStore — not a DB table)

```
┌────────────────────────────────┐
│     user_preferences           │
│        (DataStore)             │
├─────────────────┬──────────────┤
│ notifications_enabled │ Boolean│  default: true
│ default_duration      │ Int    │  default: 25
│ last_session_id       │ Int    │  last used
│ theme_mode            │ String │  reserved
└───────────────────────────────┘
```

---

## Data Flow

### Session Creation

```
CreateSessionScreen
        │
        │  User fills form & taps "Create Session"
        ▼
  MainViewModel.createSession(session)
        │
        ├──► StudyRepository.insertSession(session)
        │           │
        │           ▼
        │       SessionDao.insertSession()
        │           │
        │           ▼
        │       Room DB → sessions table
        │
        └──► AlarmScheduler.scheduleSession(context, session)
                    │
                    ▼
             AlarmManager.setExactAndAllowWhileIdle()
             (one alarm per repeat day)
```

### Notification → Pomodoro Launch

```
AlarmManager fires at scheduled time
        │
        ▼
AlarmReceiver.onReceive()
        │
        ▼
NotificationHelper.showSessionNotification()
        │
        ▼
User taps notification
        │
        ▼
MainActivity.onNewIntent() / onCreate()
        │  reads EXTRA_SESSION_ID + EXTRA_SESSION_NAME
        ▼
NavHost navigates to PomodoroScreen(sessionId, sessionName)
```

### Pomodoro Session → Record Saved

```
PomodoroScreen
        │
        │  Timer completes or user saves partial
        ▼
onSessionComplete(id, name, startTime, duration, status)
        │
        ▼
MainViewModel.saveStudyRecord()
        │
        ├──► StudyRepository.insertRecord(StudyRecord)
        │           │
        │           ▼
        │       StudyRecordDao.insertRecord()
        │           │
        │           ▼
        │       Room DB → study_records table
        │
        └──► loadStats()  ← refreshes StatsData StateFlow
```

### Stats Aggregation

```
Room DB (study_records)
        │
        ├──► getTotalAttended()   COUNT WHERE status = 'ATTENDED'
        ├──► getTotalMissed()     COUNT WHERE status = 'MISSED'
        ├──► getTotalDuration()   SUM(duration) WHERE status != 'MISSED'
        └──► getAvgDuration()     AVG(duration) WHERE status != 'MISSED'
                    │
                    ▼
            StatsData (data class)
                    │
                    ▼
        _stats: MutableStateFlow<StatsData>
                    │
                    ▼
            StatsScreen (Compose UI)
```

### State Management Summary

```
Room DB ──► Flow<List<Session>> ──► StateFlow ──► sessions (UI state)
                                        ▲
                                 stateIn(viewModelScope)

MainViewModel ──► _stats: MutableStateFlow<StatsData>
               ──► _toastMessage: MutableStateFlow<String?>

DataStore ──► Flow<Boolean> (notificationsEnabled)
          ──► Flow<Int>     (defaultDuration)
```

---

## Page Navigation Flow

### Route Map

```
                    ┌─────────────┐
                    │   Splash    │  (start destination)
                    └──────┬──────┘
                           │ 2s delay → onSplashComplete()
                           │
            ┌──────────────┴──────────────┐
            │  launchSessionId != -1?      │
           YES                            NO
            │                              │
            ▼                              ▼
    ┌───────────────┐              ┌───────────────┐
    │   Pomodoro    │              │   Dashboard   │◄──────────────┐
    │ (from notif.) │              └───────┬───────┘               │
    └───────────────┘                      │                       │
                                           │                       │
                         ┌─────────────────┼─────────────────┐    │
                         │                 │                  │    │
                         ▼                 ▼                  ▼    │
                  ┌────────────┐  ┌──────────────┐  ┌──────────┐  │
                  │   Create   │  │    Edit      │  │  Stats   │  │
                  │  Session   │  │   Sessions   │  │  Screen  │  │
                  └─────┬──────┘  └──────┬───────┘  └────┬─────┘  │
                        │                │                │        │
                        └────────────────┴────────────────┘        │
                                    popBackStack() ────────────────►┘

                  ┌──────────────────────────────────┐
                  │  Session card tap (Dashboard)     │
                  └──────────────┬───────────────────┘
                                 ▼
                        ┌─────────────────┐
                        │    Pomodoro     │
                        │  (session-bound)│
                        └────────┬────────┘
                                 │ onBack / save
                                 ▼
                           popBackStack()
```

### Screen Inventory

| Screen              | Route                                                  | Entry Points                              |
|---------------------|--------------------------------------------------------|-------------------------------------------|
| `SplashScreen`      | `splash`                                               | App cold start                            |
| `DashboardScreen`   | `dashboard`                                            | Splash → auto, Drawer                    |
| `CreateSessionScreen` | `create_session`                                     | Dashboard FAB, Drawer                    |
| `EditSessionsScreen`| `edit_sessions`                                        | Dashboard top-bar icon, Drawer           |
| `PomodoroScreen`    | `pomodoro?sessionId={id}&sessionName={name}`           | Session card tap, Notification, Drawer   |
| `StatsScreen`       | `stats`                                                | Dashboard tab, Drawer                    |

### Navigation Component Details

- **NavController**: single instance hoisted in `StudyTrackerApp`
- **Back stack**: standard `popBackStack()` used on all child screens; falls back to `Dashboard` if stack is empty (notification cold-start case)
- **Arguments**: `sessionId: Int` (default `-1` = free session), `sessionName: String`
- **Deep link target**: `PomodoroScreen` via `Intent` extras read in `MainActivity`

---

## Topics Covered

### 1. Jetpack Compose UI

- **Composable functions** — all screens are stateless or state-hoisted composables
- **Scaffold, TopAppBar, TabRow** — standard Material3 layout scaffolding
- **LazyColumn / LazyVerticalGrid** — efficient list and grid rendering
- **Custom composables** — `StudyTextField`, `StudyButton`, `SectionLabel`, `StatCard`, `AttendanceRatingBar` (reusable UI components with custom styling)
- **State** — `remember`, `mutableStateOf`, `mutableIntStateOf` for local UI state
- **Animations** — `animateFloatAsState`, `animateColorAsState` with `tween` specs for timer progress and color transitions

### 2. Navigation

- **Navigation Compose** — type-safe route strings, `NavHost`, `composable()` builder
- **Arguments via route** — query params (`?sessionId={id}`) with `navArgument` defaults
- **Deep linking from notifications** — `Intent` extras → `NavController.navigate()`
- **Drawer navigation** — `ModalNavigationDrawer` / `ModalDrawerSheet` as secondary nav surface

### 3. ViewModel & State Management

- **AndroidViewModel** — lifecycle-aware, holds `Application` context for repositories
- **StateFlow / MutableStateFlow** — reactive state holders for sessions, stats, toast messages
- **stateIn()** — converts cold `Flow` from Room into hot `StateFlow` with `WhileSubscribed` policy
- **collectAsStateWithLifecycle()** — lifecycle-safe collection in composables

### 4. Room Database

- **`@Entity`** — `Session` and `StudyRecord` mapped to SQLite tables
- **`@Dao`** — typed query interfaces with `@Query`, `@Insert`, `@Delete`, `@Update`
- **`Flow<List<T>>`** — reactive queries that emit on data change
- **`OnConflictStrategy.REPLACE`** — upsert behaviour on insert
- **Enum in Room** — `SessionStatus` stored as TEXT column
- **Singleton database** — double-checked locking pattern via `companion object`
- **KSP** — Kotlin Symbol Processing used instead of KAPT for code generation

### 5. DataStore

- **Preferences DataStore** — key-value async storage replacing SharedPreferences
- **`preferencesDataStore` delegate** — extension on `Context` for scoped store
- **Typed keys** — `booleanPreferencesKey`, `intPreferencesKey`, `stringPreferencesKey`
- **Coroutine-safe writes** — `dataStore.edit {}` in `suspend` functions

### 6. Notifications & AlarmManager

- **NotificationChannel** — created on app start (required for API 26+)
- **NotificationCompat.Builder** — high-priority notifications with vibration and tap action
- **PendingIntent** — `FLAG_IMMUTABLE` + `FLAG_UPDATE_CURRENT` for notification tap target
- **AlarmManager** — `setExactAndAllowWhileIdle()` for API 31+, `setAndAllowWhileIdle()` fallback
- **BroadcastReceiver** (`AlarmReceiver`) — receives alarm and posts notification
- **`BOOT_COMPLETED`** — receiver registered for alarm re-scheduling after reboot
- **Runtime permissions** — `POST_NOTIFICATIONS` requested at runtime on Android 13+ (API 33+)

### 7. Coroutines

- **`viewModelScope.launch`** — structured concurrency scoped to ViewModel lifecycle
- **`suspend` functions** — all DB writes and reads are non-blocking
- **`LaunchedEffect`** — side effects scoped to composable lifecycle (timer loop, splash delay, permission request)
- **`DisposableEffect`** — cleanup-aware side effects (screen wake lock)
- **`delay()`** — non-blocking timer tick in the Pomodoro countdown loop

### 8. Android Lifecycle & System Integration

- **`ComponentActivity`** — base activity with Compose integration
- **`WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON`** — prevents screen sleep during active timer
- **`isTaskRoot`** — used to determine cold start vs. resumed activity for splash logic
- **`onNewIntent()`** — handles notification taps when activity is already running (`FLAG_ACTIVITY_SINGLE_TOP`)
- **Adaptive icons** — `ic_launcher` with foreground/background drawables across all mipmap densities

### 9. Dependency Injection (Manual)

- **Repository pattern** — `StudyRepository` abstracts data sources from the ViewModel
- **Manual DI** — repositories instantiated directly in ViewModel using `Application` context (no Hilt/Dagger)

### 10. Build & Tooling

- **Gradle Kotlin DSL / Groovy** — module and project-level build scripts
- **ProGuard** — rules to keep data model classes during release builds
- **`gradle.properties` optimisations** — parallel builds, build caching, configuration on demand, incremental Kotlin compilation
- **Vector drawables** — `useSupportLibrary = true` for backward-compatible SVG assets
