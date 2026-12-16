# Android App Agent Guidelines (`OnlineGasDelivery`)

These rules apply to all changes inside `android frontend/`.

## 1. Tech Stack & Industry Standard
- **Platform:** Android & JVM (Industry Standard) — Kotlin, Jetpack Compose, Material 3, Coroutines/Flow, Kotlinx Serialization, OkHttp.
- **Architecture:** Clean Architecture (`data` / `domain` / `presentation`) organized by feature under `app/src/main/java/com/gasdelivery/app/feature/<feature>/`, backed by shared DRY infrastructure in `core/`.
- **State Management:** Unidirectional Data Flow (UDF) extending `BaseViewModel<UiState, UiEvent, UiEffect>`.
- **Dependency Injection:** Constructor injection wired through `di/AppContainer.kt` and `viewModelFactory { ... }`.

## 2. Always Use Shared Components & DRY Utilities
- **Design System (`core/designsystem/`):** Always check and reuse existing shared components (`AppButton`, `AppTextField`, `AppTopBar`, `AppCard`, `StateContent`) and design tokens (`AppSpacing`, `AppRadius`, `GasDeliveryTheme`) before creating new UI primitives.
- **Promote Repeated UI:** If a UI pattern is used across two or more features, extract it into `core/designsystem/components/` instead of duplicating composables.
- **Core Helpers (`core/common/`):** Reuse `BaseViewModel`, `AppResult`/`AppError`, `Validators`, `Formatters`, `DispatcherProvider`, and `viewModelFactory`—never duplicate `try/catch` networking, validation regexes, or `ViewModelProvider.Factory` boilerplate inside features.

## 3. Card Component Rule (No Inline Cards)
- **Make every card a dedicated `@Composable` component — even if the card is only used once.**
- Never inline `Card` or `AppCard` blocks directly inside a `*Screen` composable.
- Every card component must wrap `AppCard` (from `core/designsystem/components/AppCard.kt`) to preserve consistent borders, elevation, shape, and padding:
  - **Single-feature card:** Place in `feature/<name>/presentation/components/<CardName>Card.kt` (e.g., `HomeStatusCard.kt`, `CylinderItemCard.kt`, `OrderSummaryCard.kt`).
  - **Cross-feature card:** Place in `core/designsystem/components/`.

## 4. Single Clean API Endpoint Interface
- **Define all backend API endpoints in one clean interface** (`core/network/GasDeliveryApi.kt`) following Android & JVM industry standards, with endpoint path constants centralized in `core/network/ApiConfig.Endpoints`.
- Feature repositories (`feature/*/data/repository/*`) must depend on `GasDeliveryApi` (never hardcode URL paths or build raw HTTP requests inside feature code).
- All responses and errors use the unified Laravel-compatible contracts (`ApiResponse<T>`, `LaravelErrorResponse`, `AppResult<T>`, and `SafeApiCall`).

## 5. Verification
Before concluding any Android task, run from `android frontend/`:
```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```
