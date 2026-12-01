# DivideAí — Android

![Kotlin](https://img.shields.io/badge/Kotlin-Android-047857) ![Compose](https://img.shields.io/badge/Jetpack_Compose-UI-047857) ![Architecture](https://img.shields.io/badge/MVVM-Clean_Architecture-047857) ![Android](https://img.shields.io/badge/Android-API_26%2B-047857)

DivideAí is a native Android application for organizing group expenses, calculating shared balances and helping participants settle what they owe. It integrates with a Java/Spring Boot REST API backed by PostgreSQL.

[Backend repository](https://github.com/GabrielBenini/DivideAi) · [Portfolio](https://gabrielbenini-portfolio.vercel.app/en)

## Features

- Local profile session and personalized dashboard
- Group creation and participant management
- Expense registration, editing and history
- Individual balances and settlement suggestions
- Reusable Material 3 design system
- Light and dark themes
- Portuguese and English localization
- Cloud API integration

## Preview

<!-- Add actual screenshots to docs/screenshots/en/ and docs/screenshots/pt/.
Suggested filenames: home.png, group-details.png, expenses.png, add-expense.png, settlement.png, profile.png.
Add a demo video link after recording. -->

Screenshots and demonstration video will be added with the portfolio release.

## Technology stack

| Technology | Role |
| --- | --- |
| Kotlin | Native Android development |
| Jetpack Compose / Material 3 | Declarative UI |
| ViewModel / StateFlow / Coroutines | State and asynchronous operations |
| Hilt | Dependency injection |
| Retrofit / OkHttp / Gson | REST API integration |
| DataStore | Local session persistence |
| Navigation Compose | Screen navigation |
| Gradle Kotlin DSL / Version Catalog | Build and dependency management |

## Architecture

Feature-first organization with Clean Architecture principles, MVVM and unidirectional data flow. Presentation contracts define UI state, events and effects. Use cases encapsulate domain operations; repositories abstract data access.

```mermaid
flowchart TD
 UI[Compose screens] --> VM[ViewModels / Contracts]
 VM --> UC[Domain use cases]
 UC --> R[Repository interfaces]
 RI[Repository implementations] -. implements .-> R
 RI --> N[Retrofit / API]
 RI --> DS[DataStore / session]
 N --> B[Spring Boot backend]
 B --> DB[(PostgreSQL)]
```

```text
com.gabriel.benini.divideaiapp/
├── core/
│   ├── datastore/
│   ├── di/
│   ├── navigation/
│   ├── network/
│   ├── session/
│   └── ui/
└── feature/
    ├── user/
    ├── home/
    ├── group/
    ├── expense/
    └── settlement/
```

Features use presentation, domain and data layers where applicable. The UI design system centralizes reusable components, spacing, colors and typography.

## Application flow

Splash → Welcome / existing session → Home → Group details → Members / Expenses / Settlement. Profile management is available from the main flow.

## Getting started

Requirements: Android Studio, compatible Android SDK and an emulator or physical device running Android API 26 or later.

```bash
git clone https://github.com/GabrielBenini/DivideAiApp.git
cd DivideAiApp
./gradlew assembleDebug
```

Open the repository in Android Studio, sync Gradle and run the app. For a local backend on an emulator, use `http://10.0.2.2:8080/` in the network configuration instead of the cloud URL. See the backend repository for server setup.

The cloud demo uses Render and Neon; the initial request may be slow after inactivity.

## Testing

Unit and Compose UI tests are included in the project. Run using:

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The signed release APK has been manually validated on a physical Android device.

## Download

A signed release APK has been generated. The public download will be linked here after publication and distribution requirements are reviewed.

## MVP limitations

This is a portfolio demonstration. Local profile selection is not authentication, and the backend does not enforce user authorization. Use fictional information only. Settlement suggestions do not execute actual payments. Future work includes authentication, private group invitations and production security hardening.

## Author

Gabriel Benini Avalca — [GitHub](https://github.com/GabrielBenini) · [Portfolio](https://gabrielbenini-portfolio.vercel.app/en)
