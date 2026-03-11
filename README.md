# FocusFlow - Context-Aware Focus Mode App

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white) 
![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpack-compose&logoColor=white)
![Clean Architecture](https://img.shields.io/badge/Clean_Architecture-8A2BE2?style=for-the-badge&logo=architecture&logoColor=white)

This is an MVP application that detects distraction signals using the device's microphone (noise level) and accelerometer (movement) to help users maintain deep focus sessions.

---

## 🏗 Architecture Explanation

My app follows **Clean Architecture** combined with the **MVVM (Model-View-ViewModel)** design pattern. This approach separates the concerns of the application into three primary layers, ensuring decoupling from Android framework classes, long-term maintainability, and testability.

-   **Domain Layer**: Core business logic. Contains pure Kotlin Models (`FocusSession`, `DistractionEvent`, `SessionSummary`), abstract interface definitions (`FocusSessionRepository`, `AudioLevelTracker`, `MovementDetector`), and business rules defined in Use Cases (like `MonitorDistractionsUseCase` which determines what crosses a distraction threshold based on user-selected sensitivity). This layer has *zero dependencies* on the Android SDK.
-   **Data Layer**: Responsible for system inputs and network outputs. It relies on `FocusSessionRepositoryImpl` storing local copies in Room (`FocusFlowDatabase`) to survive drops, and uploads finished sessions to `focus-flow.free.beeceptor.com` via Retrofit. The hardware distractors expose Kotlin Coroutine `Flows` over native Android Sensor APIs.
-   **Presentation Layer**: Built completely in Jetpack Compose, consisting of stateless reusable UI components and stateful Screens (`DashboardScreen`, `ActiveSessionScreen`, `SessionHistoryScreen`). UI State is managed through Unidirectional Data Flow (UDF) via Hilt-injected ViewModels (`FocusSessionViewModel`, `HistoryViewModel`).

---

## ⚖️ Trade-offs Made

1.  **Background Processing (Foreground Service vs. ViewModel Scope)**: Due to the MVP constraints, the timer and sensor collection run locally in `ViewModelScope`. This guarantees stable memory execution while the user has the app open (as intended for deep continuous work), but placing the app in the background halts the sensor polling in modern Android versions. A robust implementation would extract `AudioLevelTracker` and timers to a bound `ForegroundService`.
2.  **Network Synchronization**: Rather than a full robust two-way sync loop (e.g., merging DB conflicts via WorkManager), I treated local Room as source-of-truth during an active session, then perform a "fire-and-forget" network sync using Coroutines immediately when the session ends.
3.  **Sensor Calibration**: I used hardcoded magnitude thresholds for Movement and Audio instead of calculating device-specific baseline calibrations upon first launch, accepting a small margin of error across hardware variations.

---

## ⛔ What I intentionally deprioritized

-   **Data/UI Layer before Domain**: I intentionally prioritized building the Domain Layer (abstractions and core business rules) first. The Data layer sources (Local DB, REST API, Android Sensors for sound/movement) are generally predictable, making the *processing* of that logic (how I determine a distraction) the true core to validate before figuring out how to display it in the UI.
-   **Complex Backend Infrastructure**: I completely deprioritized building a custom backend (Node.js/Spring) or setting up a database server. Instead, I used Beeceptor to create a fully functional mock REST API with necessary endpoints (`/sessions`) in just 5 minutes, allowing me to focus entirely on the Android client logic and HTTP integration (Retrofit).
-   **Complex Sensor Algorithms**: The distraction detection uses simple magnitude threshold calculations rather than complex digital signal processing (DSP) arrays to identify semantic differences like "voices vs ambient sound".
-   **Local Device Persistence completeness**: Rather than building a full Room bidirectional offline-first sync logic allowing cross-device synchronization, my app persists its historic logs to the cloud backend purely to demonstrate REST architectures cleanly within typical time constraints.
-   **Animations over Functionality**: I skipped heavy Lottie or motion-layout animations to prioritize a clean compilation of Jetpack Compose components and real-time sensor updates over `Flow`.

---

## 🚀 What I would improve with more time

1.  **Foreground Service integration**: Implement a robust `ForegroundService` tied to an ongoing Sticky Notification to keep distraction tracking alive reliably when the user locks their screen or switches apps.
2.  **Adaptive Calibration**: Add a custom UI calibration step during onboarding so the user can define what "too noisy" or "too much movement" means specifically for their device's sensors and current acoustic environment.
3.  **Advanced Analytics**: Provide weekly/monthly charts of focus trends inside a new Dashboard tab instead of just a flat historical list, parsing the duration and distraction counts for visual insights.
4.  **Offline-first Sync Mechanism**: Implement `WorkManager` for guaranteed asynchronous uploading of completed sessions to the backend even if the app drops network connectivity entirely.

---

## 📱 Hardware & Native Resource Handling

-   **Accelerometer (Movement)**: Extracted via `SensorManager.SENSOR_DELAY_UI` to map acceleration vectors in a cleanly debounced `CallbackFlow`. I use simple euclidean distance computation to disregard gravity drops and detect physical orientation shifts. The flow is safely un-registered upon closure.
-   **Microphone (Audio)**: Uses `MediaRecorder` rather than pure byte inspection (`AudioRecord`) due to the ease of extracting max amplitude values and mapping them to a rough decibel progress value over Coroutines. Native resources (`MediaRecorder.release()`) are strictly cleaned up when the user hits "Stop".
-   **Permissions & Notifications**: The application gracefully handles `RECORD_AUDIO` and `POST_NOTIFICATIONS` at runtime using modern Accompanist/Compose APIs. My custom `NotificationNotifier` utilizes `NotificationCompat` over a High-Importance channel to buzz the user precisely when their focus slips. Importantly, I included a 5-second `THROTTLE_DELAY_MS` rate limiter integrated smoothly in the ViewModel to prevent Notification spam from overwhelming the user when dropping items.

---

## 🧪 Testability

The usage of **Clean Architecture** allows me to test the distraction business rules completely decoupled from the OS and hardware environments.

1. **Domain Isolation**: By injecting mocked `AudioLevelTracker` and `MovementDetector` interface instances into the Use Cases (like `MonitorDistractionsUseCase`), I can emit simulated static or chaotic noise and movement arrays to ensure threshold crossings function properly using standard JUnit and Coroutines Test utilities (without requiring an emulator, real device, or Robolectric).
2. **ViewModel Testing**: ViewModels consume pure flows from UseCases. I can easily verify that `FocusSessionViewModel` correctly updates the `ActiveSessionState` or triggers side-effects (like Throttled Notifications) when distinct events occur.
3. **UI Testing**: All Jetpack Compose screens natively isolate their visual components into stateless Content wrappers (`DashboardContent`, `ActiveSessionContent`). This forces properties to be passed explicitly, enabling 100% `@Preview` coverage by injecting mock data classes, and ensures seamless integrations with Compose UI Test rules.

---

## 📈 Scaling for Production

1.  **Modularization**: Transitioning from a monolithic `app` module to Feature Modules (`:feature:focus`, `:feature:dashboard`, `:feature:history`) and Core Modules (`:core:network`, `:core:database`, `:core:design`). This heavily improves compile times and enables isolated team unit development.
2.  **Machine Learning / DSP On-Device**: Upgrade from raw amplitude/acceleration generic thresholds to ML-Kit or TensorFlow Lite models running on-device to semantically classify actual *conversations*, *footsteps*, or *picking up the phone*, discarding irrelevant background noise like AC units or fans automatically.
3.  **Real-time Collaboration**: Scale the backend database to support Websockets/SSE, allowing "Team Focus Rooms" where remote colleagues can see who is currently deep in a focus cycle.
4.  **Accessibility (A11y)**: My compose atoms (`PrimaryButton`, `ActiveTrackerCard`) have been built with TalkBack Semantic properties (`Role.Button`, `Role.RadioButton`, `mergeDescendants`). At scale, I must maintain these UI automated tests to ensure the inclusive design is rigorously preserved in regressions, allowing full access via screen readers.
