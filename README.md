# DivideAí — Android

**Share moments, split expenses.**

DivideAí is a native Android application for organizing shared expenses, tracking group balances and calculating suggested transfers between participants. Built as a full-stack portfolio project, it connects a Kotlin and Jetpack Compose client to a Java/Spring Boot REST API backed by PostgreSQL.

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-047857)
![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84)
![Release](https://img.shields.io/badge/Release-v1.0.0-047857)

[![Download APK](https://img.shields.io/badge/Download-APK-047857?style=for-the-badge&logo=android&logoColor=white)](https://github.com/GabrielBenini/DivideAiApp/releases/download/v1.0.0/DivideAi-v1.0.0.apk)

**Version:** v1.0.0 · **Size:** 10.5 MB · **Requires:** Android 8.0+

[View release notes](https://github.com/GabrielBenini/DivideAiApp/releases/tag/v1.0.0) · [Backend repository](https://github.com/GabrielBenini/DivideAi) · [Developer portfolio](https://gabrielbenini-portfolio.vercel.app/en)

## Screenshots

### Light mode

| Home | Group details | Expenses |
| :---: | :---: | :---: |
| <img src="docs/screenshots/light/Screenshot_20261201_172542.png" width="240" alt="Home"> | <img src="docs/screenshots/light/Screenshot_20261201_172518.png" width="240" alt="Group details"> | <img src="docs/screenshots/light/Screenshot_20261201_172607.png" width="240" alt="Expenses"> |

| Add expense | Suggested transfers | Participant summary |
| :---: | :---: | :---: |
| <img src="docs/screenshots/light/Screenshot_20261201_172641.png" width="240" alt="Add expense"> | <img src="docs/screenshots/light/Screenshot_20261201_172701.png" width="240" alt="Suggested transfers"> | <img src="docs/screenshots/light/Screenshot_20261201_172710.png" width="240" alt="Participant summary"> |

### Dark mode

| Welcome | Home | Suggested transfers |
| :---: | :---: | :---: |
| <img src="docs/screenshots/dark/Screenshot_20261201_173158.png" width="240" alt="Welcome"> | <img src="docs/screenshots/dark/Screenshot_20261201_173011.png" width="240" alt="Home"> | <img src="docs/screenshots/dark/Screenshot_20261201_173041.png" width="240" alt="Suggested transfers"> |

<details>
<summary>Additional screenshots (6)</summary>

#### Light mode

| Participants | Edit expense | Create group |
| :---: | :---: | :---: |
| <img src="docs/screenshots/light/Screenshot_20261201_172556.png" width="240" alt="Participants"> | <img src="docs/screenshots/light/Screenshot_20261201_172950.png" width="240" alt="Edit expense"> | <img src="docs/screenshots/light/Screenshot_20261201_172928.png" width="240" alt="Create group"> |

| Profile |
| :---: |
| <img src="docs/screenshots/light/Screenshot_20261201_172725.png" width="240" alt="Profile"> |

#### Dark mode

| Group details | Expenses |
| :---: | :---: |
| <img src="docs/screenshots/dark/Screenshot_20261201_173019.png" width="240" alt="Group details"> | <img src="docs/screenshots/dark/Screenshot_20261201_173030.png" width="240" alt="Expenses"> |

</details>

## Features

- Local profile session and profile editing.
- Create, edit and manage expense-sharing groups.
- Add and remove group participants.
- Register, edit and delete expenses.
- Equal expense splitting and individual balance calculation.
- Dashboard with amounts to pay and receive across groups.
- Suggested settlement transfers and individual participant summaries.
- Copy transfer instructions.
- Light and dark themes, reusable Material 3 components and Portuguese/English localization.

## Technology stack

| Area | Technologies |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM, unidirectional data flow |
| Dependency injection | Hilt |
| Networking | Retrofit, OkHttp, Gson |
| State management | ViewModel, StateFlow, Coroutines |
| Navigation | Navigation Compose, Kotlin Serialization |
| Local persistence | Preferences DataStore |
| Build | Gradle Kotlin DSL, Version Catalog, KSP |
| Testing | Unit tests and Compose UI tests |
| Backend | Java 21, Spring Boot, Spring Data JPA, PostgreSQL |
| Cloud | Render, Neon, Docker |

## Architecture

The Android client follows a feature-first organization with separate presentation, domain and data layers. Presentation uses MVVM with immutable UI state, events and one-off effects. Use cases encapsulate domain operations, while repository interfaces decouple the domain from networking and persistence implementations.

```mermaid
flowchart TD
    UI[Compose UI] --> VM[ViewModel]
    VM --> UC[Use cases]
    UC --> RI[Repository interfaces]
    RI -. implemented by .-> RE[Repository implementations]
    RE --> API[Retrofit REST API]
    RE --> DS[DataStore - local session]
    API --> BE[Spring Boot backend]
    BE --> DB[(PostgreSQL)]
    VM -. UI state and effects .-> UI
```

### Package organization

```text
com.gabriel.benini.divideaiapp/
├── core/
│   ├── datastore/
│   ├── di/
│   ├── navigation/
│   ├── network/
│   ├── session/
│   └── ui/
│       ├── components/
│       └── theme/
└── feature/
    ├── user/
    ├── home/
    ├── group/
    ├── expense/
    └── settlement/
```

Feature packages are organized into data, domain and presentation layers where applicable. Shared UI components and theme tokens provide a consistent visual identity.

## Expense splitting

Monetary amounts are represented as integer cents. The backend calculates each participant's share, subtracts it from the amount already paid and returns suggested transfers to settle outstanding balances.

For example, a group of three with R$ 1,800.00 in expenses has an individual share of R$ 600.00:

| Participant | Paid | Balance |
| --- | ---: | ---: |
| Angela | R$ 450.00 | −R$ 150.00 |
| Gabriel | R$ 1,170.00 | +R$ 570.00 |
| Matheus | R$ 180.00 | −R$ 420.00 |

The suggested transfers are Angela → Gabriel (R$ 150.00) and Matheus → Gabriel (R$ 420.00).

## Backend integration

The Android client integrates with 21 REST endpoints covering users, groups, membership, expenses, balances and settlements.

- [Backend repository](https://github.com/GabrielBenini/DivideAi)
- API base URL: `https://divideai-api-9vpj.onrender.com/`

The hosted demo uses a free cloud service and may experience a cold-start delay after inactivity.

## Getting started

### Requirements

- Android Studio with the SDK required by the project.
- Android device or emulator running API 26 or later.
- Internet access for the hosted API.

```bash
git clone https://github.com/GabrielBenini/DivideAiApp.git
cd DivideAiApp
```

Open the project in Android Studio, synchronize Gradle and run the `app` configuration. To use a local backend, update the base URL in `NetworkConstants.kt`. For the standard Android emulator, use `http://10.0.2.2:8080/` when the backend runs locally on port 8080.

### Download and install the APK

A signed APK is available through GitHub Releases. Android Studio is not required to install or use the application.

[![Download APK](https://img.shields.io/badge/Download-v1.0.0-047857?style=for-the-badge&logo=android&logoColor=white)](https://github.com/GabrielBenini/DivideAiApp/releases/download/v1.0.0/DivideAi-v1.0.0.apk)

| Information | Details |
| --- | --- |
| Version | v1.0.0 |
| Release type | MVP / Pre-release |
| File | DivideAi-v1.0.0.apk |
| File size | 10.5 MB |
| Minimum Android version | Android 8.0 (API 26) |
| Internet connection | Required |
| Languages | English and Portuguese |

#### Installation

1. Download the APK using the button above.
2. Open the downloaded file on your Android device.
3. Allow installation from the selected source if required and supported by your device.
4. Install and launch DivideAí.
5. Create a demonstration profile and start exploring the application.

The application is connected to the hosted backend, so no local server configuration is required.

> **Note:** The backend is hosted on free cloud infrastructure. The first request after a period of inactivity may take longer than usual.

> **Security:** This is a demonstration MVP without real authentication or authorization. Use fictional data only.

For release notes and future versions, visit the [GitHub Releases page](https://github.com/GabrielBenini/DivideAiApp/releases).

## Testing

The project includes unit and Compose UI tests. Run them using Android Studio or Gradle:

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Instrumented tests require a connected Android device or emulator. The app has also been manually validated on an Android device against the hosted backend.

## MVP scope and future improvements

DivideAí is an educational portfolio MVP, not a production financial service. It calculates suggested transfers but does not process payments. The current profile session is local and is not a real authentication or authorization mechanism. Use fictional demonstration data only.

Potential improvements include secure authentication and authorization, group invitations, custom expense splits, settlement tracking, improved offline support and Google Play distribution.

## Author

**Gabriel Benini Avalca** — Android and Java Developer

- [GitHub](https://github.com/GabrielBenini)
- [Portfolio](https://gabrielbenini-portfolio.vercel.app/en)

---

**Share moments, split expenses.**
