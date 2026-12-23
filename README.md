# SportMate

<p align="center">
  <strong>Sport together. Connect locally.</strong><br>
  Native Android Application · Kotlin · Jetpack Compose
</p>

<p align="center">
  <a href="#english">🇬🇧 English</a> |
  <a href="#español">🇪🇸 Español</a>
</p>

<br>

![Version](https://img.shields.io/badge/Version-1.1.0-315800)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-101820)
![Hilt](https://img.shields.io/badge/DI-Hilt-34A853)
![Navigation](https://img.shields.io/badge/Navigation-3-4285F4)
![Coroutines](https://img.shields.io/badge/Kotlin-Coroutines-7F52FF)
![StateFlow](https://img.shields.io/badge/State-StateFlow-7F52FF)
![Retrofit](https://img.shields.io/badge/Networking-Retrofit-48B983)
![DataStore](https://img.shields.io/badge/Preferences-DataStore-3DDC84)
![REST API](https://img.shields.io/badge/REST_API-blue)
![Tests](https://img.shields.io/badge/Tests-brightgreen)
![Backend](https://img.shields.io/badge/Backend-Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![Google Cloud](https://img.shields.io/badge/Google_Cloud-Run-4285F4?logo=googlecloud&logoColor=white)
![Status](https://img.shields.io/badge/MVP-Completed-success)

---

## English

### Overview

**SportMate** is a complete end-to-end sports participation platform designed to connect citizens and municipalities through sports events, shared interests and accessible local activities.

This repository contains the native Android citizen application, developed in Kotlin with Jetpack Compose and integrated with a dedicated Java/Spring Boot backend deployed on Google Cloud Run.

The application allows citizens to discover sports opportunities, organize private events, participate in municipal activities, manage registrations and interact with other participants through a centralized cloud ecosystem.

SportMate aims to encourage physical activity, reduce social isolation and promote local participation, allowing users to discover sports opportunities both in their own municipality and when travelling elsewhere in Spain.

The platform follows a multi-tenant architecture compatible with a vertical Software as a Service (SaaS) model focused on municipal sports management.

SportMate is a completed functional personal MVP developed as a professional software engineering portfolio project.

**Developer:** [Nilson Ochoa](https://github.com/NilsonDevCode)

---


### Application Demo

Discover SportMate in action, including its features and integration with the centralized cloud backend.

[![SportMate Android Demo](https://img.youtube.com/vi/AW_juLd0obA/maxresdefault.jpg)](https://youtu.be/AW_juLd0obA)

▶ **Click on the image to watch the full demonstration.**



---

<details>
<summary><strong>Table of Contents</strong></summary>

- [Overview](#overview)
- [Application Demo](#application-demo)
- [SportMate Ecosystem](#sportmate-ecosystem)
- [Technical Metrics](#technical-metrics)
- [Platform Architecture](#platform-architecture)
- [Core Features](#core-features)
  - [Authentication and Account Management](#authentication-and-account-management)
  - [Home and Event Discovery](#home-and-event-discovery)
  - [Event Details](#event-details)
  - [Event Creation and Management](#event-creation-and-management)
  - [Registrations and Participants](#registrations-and-participants)
  - [Activity and Event History](#activity-and-event-history)
  - [Notifications](#notifications)
  - [Profile and Preferences](#profile-and-preferences)
- [Application Architecture](#application-architecture)
  - [Presentation Layer](#presentation-layer)
  - [Domain Layer](#domain-layer)
  - [Data Layer](#data-layer)
  - [Dependency Injection](#dependency-injection)
- [Reactive State Management](#reactive-state-management)
- [Navigation Architecture](#navigation-architecture)
- [Authentication and Session Management](#authentication-and-session-management)
- [Concurrency and Data Consistency](#concurrency-and-data-consistency)
- [Event Lifecycle](#event-lifecycle)
- [Design System](#design-system)
- [Project Structure](#project-structure)
- [Security and Data Integrity](#security-and-data-integrity)
- [Technology Stack](#technology-stack)
- [Testing and Software Quality](#testing-and-software-quality)
- [End-to-End Integration](#end-to-end-integration)
- [Installation and Execution](#installation-and-execution)
- [Development Standards](#development-standards)
- [Project Scope and Status](#project-scope-and-status)
- [Engineering Learnings](#engineering-learnings)
- [Related Projects](#related-projects)
- [Author](#author)

</details>

---

### SportMate Ecosystem

| Component | Technology | Responsibility | Status |
|---|---|---|---|
| SportMate Android | Kotlin · Jetpack Compose | Citizen application | Completed |
| SportMate Backend | Java · Spring Boot | Central REST API and business logic | Operational |
| SportMate Desktop | Kotlin · Compose Multiplatform | Municipal administration | Completed |
| Operator CLI | Java | Privileged platform administration | Completed |
| Cloud Infrastructure | Google Cloud · Neon | Deployment and persistence | Operational |

SportMate Android is one of two independent client applications integrated with the same centralized backend.

The backend concentrates authentication, authorization, event management, registrations, participant management, notifications and territorial business rules.

The municipal application operates independently from the citizen client while consuming the same REST API.

The private operator CLI provides privileged platform administration without exposing public super-administration HTTP endpoints.

---

### Technical Metrics

#### Android Application

| Indicator | Result |
|---|---:|
| Application version | **v1.1.0** |
| Automated JVM unit tests | **185** |
| Tests passed | **185** |
| Test failures | **0** |
| Test errors | **0** |
| Skipped tests | **0** |
| Gradle application modules | **1** |
| Primary navigation destinations | **5** |
| Minimum Android API | **24** |
| Compile SDK | **37** |
| Target SDK | **37** |
| Java compilation target | **17** |

#### Shared Platform

| Indicator | Result |
|---|---:|
| Backend automated tests | **302** |
| REST API operations | **48** |
| Flyway migrations | **20** |
| Database schema version | **V20** |
| Sports | **69** |
| Sports categories | **13** |
| Spanish municipalities | **8,132** |
| Localities | **72,126** |
| Independent client applications | **2** |
| Software components | **4** |

Latest reported Android unit test validation:

```text
Tests: 185
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESSFUL
```

The Android and backend test suites represent independent validation of their respective software components.

---

### Platform Architecture

```mermaid
flowchart TB

    A["SportMate Android<br/>Citizens<br/>Kotlin · Jetpack Compose"]

    D["SportMate Desktop<br/>Municipal administrators<br/>Kotlin · Compose Multiplatform"]

    O["Private Operator CLI<br/>Platform administration<br/>Java"]

    subgraph CLOUD["SportMate Cloud Platform"]

        R["Spring Boot REST API"]

        S["Authentication and Authorization<br/>JWT · MFA · RBAC"]

        B["Business Modules<br/>Events · Registrations · Notifications"]

        P[("Neon PostgreSQL 17")]

        M["Independent Maintenance Job"]

        R --> S
        S --> B
        B --> P
        M --> P

    end

    A -->|HTTPS / REST / JWT| R

    D -->|HTTPS / REST / JWT| R

    O -->|Authorized database access| P

    classDef android fill:#315800,color:#fff,stroke:#C4F044
    classDef desktop fill:#1e40af,color:#fff,stroke:#60a5fa
    classDef backend fill:#166534,color:#fff,stroke:#4ade80
    classDef database fill:#4338ca,color:#fff,stroke:#818cf8
    classDef operator fill:#92400e,color:#fff,stroke:#fbbf24

    class A android
    class D desktop
    class R,S,B,M backend
    class P database
    class O operator
```

The Android application consumes the services provided by the centralized REST API.

It does not connect directly to PostgreSQL or contain database credentials.

Authentication, authorization, transactional integrity, event capacity and territorial isolation are enforced by the backend.

The client remains responsible for presentation, user interaction, local preferences and secure session management.

---

### Core Features

#### Authentication and Account Management

- Citizen registration.
- Email and password authentication.
- Geographical residence selection.
- Secure session persistence.
- Automatic session restoration.
- Access token renewal.
- Refresh token rotation.
- Session isolation between accounts.
- Logout.
- Account deletion.
- Current-password verification for sensitive operations.

#### Home and Event Discovery

- Upcoming sports events.
- Municipal and citizen-organized events.
- Paginated event discovery.
- Search functionality.
- Sport category filters.
- Sport-specific filters.
- Organizer filters.
- Geographical filters.
- Date filters.
- Available places filters.
- Reactive loading, content and error states.

The sports catalogue contains 69 sports distributed across 13 categories.

Geographical selection uses the Spanish territorial catalogue provided by the backend.

Citizens can discover and participate in events outside their municipality of residence.

#### Event Details

- Event description.
- Sport and category information.
- Organizer information.
- Geographical location.
- External Google Maps links.
- Event start and end dates.
- Event lifecycle state.
- Total capacity.
- Available places.
- Registration status.
- Available actions according to user permissions.
- Participant information for authorized organizers.

#### Event Creation and Management

- Creation of private sports events.
- Sport selection.
- Geographical location selection.
- Event title and description.
- Start and end date selection.
- Event capacity configuration.
- Form validation.
- Editing of eligible own events.
- Event cancellation.
- Authorized deletion according to lifecycle rules.
- Attendance reconfirmation following relevant event modifications.

The event creation and editing workflows share reusable form components and validation logic.

#### Registrations and Participants

- Registration in municipal and private events.
- Registration cancellation.
- Attendance reconfirmation.
- Consultation of registration status.
- Participant lists for authorized organizers.
- Participant name and geographical origin.
- Participant expulsion from own events.
- Updated event availability following registration changes.
- Notifications associated with relevant attendance changes.

The backend validates event capacity and permissions for every operation.

The Android application does not independently decide whether a registration can be accepted.

#### Activity and Event History

- Consultation of personally organized events.
- Consultation of registered events.
- Management of active events.
- Completed event history.
- Cancelled event history.
- Event lifecycle information.
- Editing and cancellation of eligible events.
- Authorized removal of historical events.
- Management of participants in own events.

#### Notifications

- Persistent in-app notification inbox.
- Account-scoped notification retrieval.
- Unread notification badge.
- Notification pagination.
- Read and unread filters.
- Individual marking as read.
- Bulk marking as read.
- Individual notification deletion.
- Clearing read notification history.
- Navigation to related events when available.
- Handling of notifications associated with unavailable or deleted events.
- Centralized synchronization with the backend.

Notifications are persisted by the backend rather than maintained exclusively in local Android storage.

The current MVP uses REST-based in-app notifications and does not require Firebase Cloud Messaging.

#### Profile and Preferences

- Consultation and editing of personal information.
- Municipality and locality selection.
- Residence modification.
- Password modification.
- Light theme.
- Dark theme.
- Persistent appearance preferences.
- Secure logout.
- Account deletion.

Local appearance preferences are persisted through Preferences DataStore.

---

### Application Architecture

SportMate Android follows **Clean Architecture and MVVM**, using a single Gradle application module organized by layers and independent functional features.

The architecture prioritizes separation of responsibilities, dependency inversion, maintainability, testability and predictable state management.

```mermaid
flowchart TB

    subgraph PRESENTATION["Presentation Layer"]

        UI["Compose Screens and Components"]

        VM["ViewModels"]

        STATE["UiState / StateFlow"]

        UI -->|User actions| VM

        VM --> STATE

        STATE -->|Observable state| UI

    end

    subgraph DOMAIN["Domain Layer"]

        UC["Use Cases"]

        BO["Business Models"]

        RI["Repository Interfaces"]

        UC --> BO
        UC --> RI

    end

    subgraph DATA["Data Layer"]

        REPO["Repository Implementations"]

        MAP["DTO / Domain Mappers"]

        REMOTE["Remote Data Sources"]

        LOCAL["Local Data Sources"]

        REPO --> MAP
        REPO --> REMOTE
        REPO --> LOCAL

    end

    API["Retrofit / OkHttp"]

    DS["Preferences DataStore"]

    KS["Android Keystore<br/>AES-GCM · AtomicFile"]

    SERVER["Spring Boot REST API"]

    VM --> UC

    RI -.->|Implemented by| REPO

    REMOTE --> API

    LOCAL --> DS

    LOCAL --> KS

    API -->|HTTPS| SERVER

    classDef presentation fill:#1e40af,color:#fff
    classDef domain fill:#166534,color:#fff
    classDef data fill:#4338ca,color:#fff
    classDef infrastructure fill:#92400e,color:#fff

    class UI,VM,STATE presentation
    class UC,BO,RI domain
    class REPO,MAP,REMOTE,LOCAL data
    class API,DS,KS,SERVER infrastructure
```

#### Presentation Layer

- Jetpack Compose.
- Material 3.
- MVVM.
- Screen-level UiState.
- State hoisting.
- Reusable stateless composables.
- Lifecycle-aware state collection.
- Loading, content and error states.
- Centralized form validation.
- Feature-oriented UI organization.
- Independent previews.

ViewModels coordinate presentation logic and expose observable UI state.

Composable functions render state and communicate user actions without directly implementing remote business operations.

#### Domain Layer

- Business models.
- Repository contracts.
- Use cases.
- Business-oriented data structures.
- Dependency inversion.
- Separation from network DTOs.
- Independence from Android UI components.

The domain layer defines the contracts consumed by presentation and implemented by data.

#### Data Layer

- Retrofit API services.
- OkHttp networking.
- Kotlin Serialization DTOs.
- DTO-to-domain mappers.
- Repository implementations.
- Remote data sources.
- Preferences DataStore.
- Secure session storage.
- Centralized error mapping.

Network models are separated from domain models to avoid coupling the presentation layer to external API representations.

#### Dependency Injection

Hilt and KSP provide dependency injection across the application.

Responsibilities include:

- Repository bindings.
- Network infrastructure.
- API services.
- Session infrastructure.
- Local persistence.
- Use case dependencies.
- ViewModel dependencies.

Dependencies are provided through explicit contracts rather than manually instantiated throughout the presentation layer.

---

### Reactive State Management

SportMate uses Kotlin Coroutines, Flow and StateFlow to maintain reactive and predictable application state.

```mermaid
flowchart LR

    U["User Action"]

    V["ViewModel"]

    C["Domain Use Case"]

    R["Repository"]

    D["Remote / Local Data"]

    S["UiState / StateFlow"]

    UI["Compose UI"]

    U --> V

    V --> C

    C --> R

    R --> D

    D -->|Result| R

    R -->|Domain result| C

    C -->|Result| V

    V --> S

    S -->|Lifecycle-aware collection| UI

    UI -->|User interaction| U

    classDef ui fill:#1e40af,color:#fff
    classDef logic fill:#166534,color:#fff
    classDef data fill:#4338ca,color:#fff

    class U,UI ui
    class V,C,S logic
    class R,D data
```

Reactive state management includes:

- A single observable UiState per screen or feature.
- StateFlow as the presentation state source.
- Explicit backing fields where appropriate.
- `combine` and `stateIn` when multiple reactive sources are required.
- `collectAsStateWithLifecycle` for lifecycle-aware state collection.
- State hoisting.
- Stateless reusable UI components.
- Cancellation-aware search pipelines.
- Typed loading, success and error states.
- Controlled execution of asynchronous operations.

This approach separates state production from state rendering and reduces inconsistent UI representations.

---

### Navigation Architecture

SportMate uses Navigation 3 with typed destinations and separated authentication flows.

```mermaid
flowchart TB

    S["Application Startup"]

    SESSION{"Valid Session?"}

    W["Welcome"]

    L["Login"]

    R["Registration"]

    MAIN["Authenticated Application"]

    S --> SESSION

    SESSION -->|No| W

    SESSION -->|Yes| MAIN

    W --> L

    W --> R

    L -->|Authentication completed| MAIN

    R -->|Authentication completed| MAIN

    subgraph NAV["Main Navigation"]

        H["Home"]

        E["Explore"]

        C["Create"]

        A["Activity"]

        P["Profile"]

    end

    MAIN --> H
    MAIN --> E
    MAIN --> C
    MAIN --> A
    MAIN --> P

    H --> DETAIL["Event Details"]

    E --> DETAIL

    A --> DETAIL

    A --> HISTORY["Event History"]

    MAIN --> N["Notifications"]

    N -->|Related event available| DETAIL

    P -->|Logout| W

    classDef auth fill:#92400e,color:#fff
    classDef main fill:#315800,color:#fff,stroke:#C4F044
    classDef feature fill:#1e40af,color:#fff

    class W,L,R auth
    class MAIN,H,E,C,A,P main
    class DETAIL,HISTORY,N feature
```

The diagram represents the conceptual navigation structure.

The navigation architecture includes:

- Typed Navigation 3 destinations.
- Authenticated and unauthenticated navigation flows.
- Navigation entry-scoped ViewModels.
- Controlled session transitions.
- Independent feature destinations.
- Global navigation transitions.
- Event detail navigation.
- Notification-related navigation.
- Session-aware logout handling.

The five primary navigation destinations are Home, Explore, Create, Activity and Profile.

---

### Authentication and Session Management

The application integrates with the authentication and session infrastructure provided by SportMate Backend.

```mermaid
sequenceDiagram

    actor U as Citizen

    participant A as Android Application
    participant API as Spring Boot API
    participant DB as PostgreSQL
    participant K as Secure Session Storage

    U->>A: Enter credentials

    A->>API: Authentication request

    API->>DB: Validate credentials

    DB-->>API: Authentication data

    API-->>A: Access token and refresh token

    A->>K: Encrypt and persist session

    A->>API: Authenticated REST request

    API-->>A: Protected resource

    Note over A,API: Access token requires renewal

    A->>K: Retrieve refresh token

    A->>API: Refresh session

    API->>DB: Validate and rotate session

    DB-->>API: Updated session

    API-->>A: New access and refresh tokens

    A->>K: Replace stored session

    A->>API: Authorized request

    API-->>A: Resource response
```

The backend issues signed JWT RS256 access tokens and opaque refresh tokens.

The Android application stores session tokens locally using encrypted storage based on Android Keystore and AES-GCM.

Session persistence uses AtomicFile outside Android backup.

Token renewal is coordinated to avoid unnecessary concurrent refresh operations.

Session identity checks prevent responses originating from an earlier account from being delivered to a different authenticated session.

---

### Concurrency and Data Consistency

The Android client uses structured concurrency and coordinated session management to maintain reliable interactions with the backend.

Key technical decisions include:

- Parallel ordinary authenticated read operations.
- Coordinated access token renewal.
- Serialized sensitive write operations.
- Cancellation-aware asynchronous execution.
- Session identity validation.
- Prevention of automatic mutation replay after ambiguous results.
- Pagination with duplicate consolidation.
- Refreshing relevant data when returning to screens.
- Centralized network error mapping.
- Backend-authoritative business state.

```mermaid
sequenceDiagram

    participant H as Home
    participant E as Explore
    participant S as Session Infrastructure
    participant API as Spring Boot API

    par Independent authenticated reads

        H->>S: Request events

    and

        E->>S: Request filtered events

    end

    opt Access token requires renewal

        S->>API: Coordinated refresh request

        API-->>S: Renewed session

    end

    par Authorized reads

        S->>API: Home events request

        API-->>S: Home events

        S-->>H: Home result

    and

        S->>API: Explore events request

        API-->>S: Filtered events

        S-->>E: Explore result

    end
```

The diagram illustrates coordinated authentication and concurrent read operations.

The backend remains the source of truth for events, registrations, participants, notification state and available places.

Preferences DataStore remains the source of truth for local appearance preferences.

Sensitive mutations are not automatically repeated after ambiguous network outcomes.

---

### Event Lifecycle

SportMate Android displays the event lifecycle determined by the backend.

```mermaid
stateDiagram-v2

    [*] --> PUBLISHED: Event creation

    PUBLISHED --> IN_PROGRESS: Start time reached

    IN_PROGRESS --> COMPLETED: End time reached

    PUBLISHED --> COMPLETED: End reached before synchronization

    PUBLISHED --> CANCELLED: Authorized cancellation

    IN_PROGRESS --> CANCELLED: Cancellation where permitted

    COMPLETED --> [*]: Authorized history removal

    CANCELLED --> [*]: Authorized history removal
```

The application adapts event presentation and available actions according to the event state and the authenticated user's permissions.

The backend determines which transitions and operations are permitted.

Event creation and editing use geographical time-zone information.

Time handling includes:

- Event location time zones.
- Start and end timestamps.
- Mainland Spain and Canary Islands.
- Daylight-saving time changes.
- Rejection of ambiguous or nonexistent local times.
- Server-authoritative event lifecycle states.

---

### Design System

SportMate uses a custom visual identity based on an athletic, modern and consistent Material 3 design system.

#### Visual Identity

| Element | Specification |
|---|---|
| Design concept | Athletic Premium |
| Primary dark color | Obsidian — `#101820` |
| Accent color | Lime — `#C4F044` |
| Supporting color | Deep Green — `#182E28` |
| Typography | Manrope and Inter |
| UI framework | Jetpack Compose |
| Design framework | Material 3 |
| Appearance | Light and dark themes |
| Preferences | Preferences DataStore |

#### UI Principles

- Reusable components.
- Stateless composables.
- Centralized string resources.
- Centralized dimension resources.
- Consistent typography.
- Consistent color palettes.
- Separation between screens and reusable components.
- Independent component previews.
- State-driven rendering.
- Predictable visual behavior.

The design system is shared across the application's functional screens.

Appearance preferences are persisted locally and exposed through reactive state.

---

### Project Structure

```text
app/src/main/java/com/sportmate/android/
├── core/
│   ├── components/
│   └── theme/
├── data/
│   ├── dto/
│   ├── local/
│   ├── mapper/
│   ├── remote/
│   └── repository/
├── di/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── ui/
│   ├── activity/
│   ├── create/
│   ├── eventdetail/
│   ├── eventform/
│   ├── explore/
│   ├── home/
│   ├── login/
│   ├── navigation/
│   ├── notifications/
│   ├── profile/
│   ├── register/
│   ├── session/
│   └── welcome/
├── MainActivity.kt
└── SportMateApplication.kt

app/src/main/res/          # Android resources
app/src/test/              # JVM unit tests
app/src/androidTest/       # Device/emulator tests
gradle/libs.versions.toml  # Dependency version catalogue
```

The project uses a single application module with explicit package boundaries organized by responsibilities and functional features.

Physical Gradle modularization is not introduced prematurely when package-level separation is sufficient for the current project scope.

---

### Security and Data Integrity

| Mechanism | Implementation |
|---|---|
| API communication | HTTPS |
| Authentication | JWT RS256 issued by the backend |
| Access token lifetime | 15 minutes |
| Refresh tokens | Opaque tokens |
| Refresh session lifetime | 30 days |
| Token renewal | Coordinated refresh and rotation |
| Session revocation | Backend-controlled |
| Secure local storage | Android Keystore |
| Local token encryption | AES-GCM |
| Atomic persistence | AtomicFile |
| Android backup | Session storage excluded |
| Session isolation | Session identity validation |
| Authorization | Server-side RBAC and resource ownership |
| Municipal isolation | Backend territorial authorization |
| Registration integrity | Backend transactional validation |
| Sensitive account operations | Current-password verification |
| Network errors | Centralized error mapping |

The Android application does not store database credentials or private JWT signing keys.

Mobile access is restricted to citizen accounts.

Municipal authorization and territorial isolation are enforced by the backend, independently of client-side restrictions.

Sensitive operations are not automatically replayed following uncertain network results.

Local configuration, signing material and private credentials must remain outside version control.

---

### Technology Stack

| Area | Technologies |
|---|---|
| Language | Kotlin 2.4.21 |
| UI framework | Jetpack Compose |
| Compose dependencies | Jetpack Compose BOM 2026.02.01 |
| Design framework | Material 3 |
| Architecture | Clean Architecture, MVVM |
| Navigation | Navigation 3 1.2.2 |
| State management | ViewModel, Lifecycle, Flow, StateFlow |
| Concurrency | Kotlin Coroutines 1.11.0 |
| Dependency injection | Hilt 2.60.1, KSP |
| Networking | Retrofit 3.0.0, OkHttp 4.12.0 |
| Serialization | Kotlin Serialization 1.9.0 |
| Local preferences | Preferences DataStore 1.2.1 |
| Secure storage | Android Keystore, AES-GCM, AtomicFile |
| Build system | Gradle Wrapper, Kotlin DSL |
| Build configuration | Android Gradle Plugin, version catalog |
| Unit testing | JUnit 4, kotlinx-coroutines-test |
| Test infrastructure | Test doubles, AndroidX Test |
| UI testing | Compose UI Test |
| Development environment | Android Studio |
| Backend integration | Java 25, Spring Boot 4.2.0, REST, OpenAPI |
| Backend security | Spring Security, JWT, RBAC |
| Backend persistence | PostgreSQL, Flyway |
| Cloud infrastructure | Docker, Google Cloud Run, Neon |
| Version control | Git, GitHub |

Dependency versions correspond to the project's recorded configuration rather than a claim about the latest available releases.

---

### Testing and Software Quality

The Android application has been validated through automated JVM unit tests, instrumented tests, Android lint, debug assembly and functional integration with the deployed backend.

#### Validation Results

| Check | Result |
|---|---|
| Application version | v1.1.0 |
| JVM unit tests | **185 passed** |
| Test failures | **0** |
| Test errors | **0** |
| Skipped tests | **0** |
| Debug assembly | Successful |
| Android lint | Successful |
| Instrumented tests | Successful |
| End-to-end integration | Functional |
| Backend automated tests | 302 passed — separate project |

The instrumented validation recorded for v1.0.0 was executed on an API 35 device/emulator environment.

#### Automated Test Coverage

- Network contracts.
- Repository implementations.
- Authentication.
- Token renewal.
- Session isolation.
- Secure session persistence.
- Form validation.
- Event creation and editing.
- Event operations.
- Registration management.
- Participant management.
- Notification state.
- Notification operations.
- Local preferences.
- Pagination.
- Time-zone handling.
- Regression scenarios.

Instrumented tests include secure session storage and notification UI behavior.

#### Functional Integration

A manually validated integration scenario uses two citizen accounts:

1. One citizen creates a private sports event.
2. Another citizen discovers the event.
3. The second citizen registers.
4. The organizer cancels the event.
5. The participant receives an in-app notification.
6. The participant marks the notification as read.

Subsequent development extended participant management, notification operations, event lifecycle and historical event management.

The architectural review strengthened dependency inversion, concurrent reads, session boundaries, write cancellation handling, reusable event forms, time-zone management and regression testing.

These validations do not constitute exhaustive code coverage, an independent security audit or a formal performance benchmark.

---

### End-to-End Integration

SportMate Android and SportMate Desktop consume the same centralized REST API deployed on Google Cloud Run.

```mermaid
sequenceDiagram

    actor M as Municipal Administrator
    actor U as Citizen

    participant D as SportMate Desktop
    participant API as Spring Boot API
    participant DB as Neon PostgreSQL
    participant A as SportMate Android

    M->>D: Create municipal event

    D->>API: Submit event

    API->>DB: Validate and persist event

    DB-->>API: Event created

    API-->>D: Creation confirmed

    U->>A: Discover sports events

    A->>API: Request available events

    API->>DB: Retrieve events

    DB-->>API: Event information

    API-->>A: Available events

    U->>A: Register for municipal event

    A->>API: Registration request

    API->>DB: Validate capacity and register

    DB-->>API: Registration committed

    API-->>A: Registration confirmed

    M->>D: Consult participants

    D->>API: Request participant list

    API->>DB: Retrieve registrations

    DB-->>API: Updated participant information

    API-->>D: Participant list
```

The ecosystem demonstrates end-to-end integration between independent native clients and a centralized cloud backend.

Both applications share the same authoritative business data without communicating directly with each other.

Changes become available to each client through the corresponding API retrieval and refresh mechanisms.

---

### Installation and Execution

#### Requirements

- Android Studio compatible with the project's toolchain.
- JDK 25 as used in development.
- Android SDK 37.
- Android device or emulator with API 24 or later.
- Internet access.
- Compatible running SportMate backend.
- Gradle Wrapper included in the repository.

Java compilation targets version 17.

#### Clone the Repository

```bash
git clone https://github.com/NilsonDevCode/SportMate.git
cd SportMate
```

#### Android Studio Configuration

1. Open the project in Android Studio.
2. Configure the local Android SDK path.
3. Synchronize Gradle dependencies.
4. Select an Android device or emulator.
5. Execute the `app` configuration.

The API base URL is configured in:

```text
app/src/main/res/values/network_config.xml
```

The application requires access to a compatible SportMate backend.

No Firebase project or `google-services.json` file is required.

#### Build and Validate

From the project root on Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

#### Execute Instrumented Tests

With an Android device or emulator connected:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

#### Debug APK

The debug APK is generated under:

```text
app/build/outputs/apk/debug/
```

Generated APK files are not committed to Git.

Use dedicated test accounts and avoid destructive operations against shared production data.

---

### Development Standards

The application follows SDOS Kotlin Code Style conventions and pragmatic software engineering principles.

Development principles include:

- SOLID.
- Single Responsibility Principle.
- KISS.
- Dependency Inversion.
- Separation of concerns.
- Clean Architecture.
- MVVM.
- Unidirectional data flow.
- State hoisting.
- Stateless reusable composables.
- Explicit constants.
- Descriptive naming.
- Centralized resources.
- Small functional responsibilities.
- Maintainability.
- Testability.
- Avoidance of unnecessary abstractions.

#### Development Workflow

```mermaid
flowchart LR

    R["Requirements"]

    B["Feature Branch"]

    I["Implementation"]

    U["Unit Tests"]

    V["Build / Lint"]

    F["Functional Validation"]

    C["Descriptive Commit"]

    M["Integration"]

    R --> B --> I --> U --> V --> F --> C --> M

    U -->|Validation failure| I

    V -->|Validation failure| I

    F -->|Functional issue| I
```

Development is organized into coherent functional blocks, automated validation, descriptive commits and controlled integration.

Architecture and dependencies are selected according to maintainability, reliability and functional requirements rather than minimizing code or dependencies at the expense of correctness.

---

### Project Scope and Status

SportMate Android has been completed as the citizen application of the functional end-to-end SportMate MVP.

| Component | Status |
|---|---|
| Android citizen application | Completed |
| Application version | v1.1.0 |
| Clean Architecture and MVVM | Implemented |
| Design system | Implemented |
| Authentication and session management | Implemented |
| Secure local session storage | Implemented |
| Event discovery | Implemented |
| Event creation and management | Implemented |
| Registrations | Implemented |
| Participant management | Implemented |
| Event history | Implemented |
| Notification management | Implemented |
| Account management | Implemented |
| Local preferences | Implemented |
| Cloud backend integration | Operational |
| Municipal desktop integration | Functional |
| Automated unit tests | Passed |
| Instrumented tests | Passed |
| Android lint | Passed |
| Debug assembly | Successful |

The implemented MVP deliberately excludes sports facility reservations, payments and chat.

Its responsibility is sports event discovery, organization, participation and citizen interaction with municipal sports activities.

Current boundaries and possible future improvements include:

- Optional push notification delivery.
- Additional accessibility validation.
- Extended UI regression testing.
- Performance measurement.
- Persistent server-side idempotency for stronger recovery after process death.
- Atomic bulk notification operations where required.
- Geographical expansion beyond the Spanish territorial catalogue.
- Signed release distribution and publication.

These improvements represent possible product evolution rather than incomplete core functionality.

---

### Engineering Learnings

SportMate demonstrates practical software engineering across the Java and Kotlin ecosystems.

The project brings together:

- Native Android application development.
- Declarative UI with Jetpack Compose.
- Clean Architecture and MVVM.
- Reactive state management.
- Structured concurrency.
- Secure authentication and session management.
- REST API integration.
- Dependency injection.
- Cloud-backed applications.
- Transactional business rules.
- Automated regression testing.
- End-to-end multiplatform integration.
- Incremental software development and version control.
- Product-oriented architectural decisions.

The central engineering objective is to maintain clear responsibilities, predictable behavior and controlled evolution across a complete functional software ecosystem.

---

### Related Projects

| Repository | Description |
|---|---|
| [SportMate Backend](https://github.com/NilsonDevCode/sportmate-backend#readme) | Central Java backend and private operator CLI |
| [SportMate](https://github.com/NilsonDevCode/SportMate#readme) | Native Android citizen application |
| [SportMate Desktop](https://github.com/NilsonDevCode/SportMate-Desktop#readme) | Municipal desktop administration application |

---

### Author

**Nilson Ochoa**

Independent personal software engineering project.

GitHub: [NilsonDevCode](https://github.com/NilsonDevCode)

---

## Español

### Presentación

**SportMate** es una plataforma deportiva integral end-to-end diseñada para conectar a ciudadanos y ayuntamientos mediante eventos deportivos, intereses compartidos y actividades accesibles de proximidad.

Este repositorio contiene la aplicación Android nativa destinada a ciudadanos, desarrollada en Kotlin con Jetpack Compose e integrada con un backend propio en Java/Spring Boot desplegado en Google Cloud Run.

La aplicación permite descubrir oportunidades deportivas, organizar eventos particulares, participar en actividades municipales, gestionar inscripciones e interactuar con otros participantes mediante un ecosistema cloud centralizado.

SportMate tiene como objetivo fomentar la actividad física, combatir el aislamiento social y promover la participación local, permitiendo descubrir oportunidades deportivas tanto en el municipio habitual como durante desplazamientos por España.

La plataforma utiliza una arquitectura multitenant compatible con un modelo SaaS vertical especializado en gestión deportiva municipal.

SportMate es un MVP personal completo y funcional, desarrollado como proyecto profesional de portfolio de ingeniería de software.

**Desarrollador:** [Nilson Ochoa](https://github.com/NilsonDevCode)

---

### Demostración de la Aplicación

Descubre SportMate en funcionamiento, sus funcionalidades y su integración con el backend centralizado desplegado en la nube.

[![Demostración SportMate Android](https://img.youtube.com/vi/AW_juLd0obA/maxresdefault.jpg)](https://youtu.be/AW_juLd0obA)

▶ **Pulsa sobre la imagen para visualizar la demostración completa.**

---

<details>
<summary><strong>Índice de Contenidos</strong></summary>

- [Presentación](#presentación)
- [Demostración de la Aplicación](#demostración-de-la-aplicación)
- [Ecosistema SportMate](#ecosistema-sportmate)
- [Indicadores Técnicos](#indicadores-técnicos)
- [Arquitectura de la Plataforma](#arquitectura-de-la-plataforma)
- [Funcionalidades Principales](#funcionalidades-principales)
  - [Autenticación y Gestión de Cuenta](#autenticación-y-gestión-de-cuenta)
  - [Inicio y Exploración de Eventos](#inicio-y-exploración-de-eventos)
  - [Detalle de Eventos](#detalle-de-eventos)
  - [Creación y Gestión de Eventos](#creación-y-gestión-de-eventos)
  - [Inscripciones y Participantes](#inscripciones-y-participantes)
  - [Actividad e Historial de Eventos](#actividad-e-historial-de-eventos)
  - [Notificaciones](#notificaciones)
  - [Perfil y Preferencias](#perfil-y-preferencias)
- [Arquitectura de la Aplicación](#arquitectura-de-la-aplicación)
  - [Capa de Presentación](#capa-de-presentación)
  - [Capa de Dominio](#capa-de-dominio)
  - [Capa de Datos](#capa-de-datos)
  - [Inyección de Dependencias](#inyección-de-dependencias)
- [Gestión Reactiva del Estado](#gestión-reactiva-del-estado)
- [Arquitectura de Navegación](#arquitectura-de-navegación)
- [Autenticación y Gestión de Sesiones](#autenticación-y-gestión-de-sesiones)
- [Concurrencia y Consistencia de Datos](#concurrencia-y-consistencia-de-datos)
- [Ciclo de Vida de los Eventos](#ciclo-de-vida-de-los-eventos)
- [Sistema de Diseño](#sistema-de-diseño)
- [Estructura del Proyecto](#estructura-del-proyecto)
- [Seguridad e Integridad de Datos](#seguridad-e-integridad-de-datos)
- [Stack Tecnológico](#stack-tecnológico)
- [Pruebas y Calidad del Software](#pruebas-y-calidad-del-software)
- [Integración End-to-End](#integración-end-to-end)
- [Instalación y Ejecución](#instalación-y-ejecución)
- [Estándares de Desarrollo](#estándares-de-desarrollo)
- [Alcance y Estado del Proyecto](#alcance-y-estado-del-proyecto)
- [Aprendizajes de Ingeniería](#aprendizajes-de-ingeniería)
- [Proyectos Relacionados](#proyectos-relacionados)
- [Autor](#autor)

</details>

---

### Ecosistema SportMate

| Componente | Tecnología | Responsabilidad | Estado |
|---|---|---|---|
| SportMate Android | Kotlin · Jetpack Compose | Aplicación ciudadana | Finalizado |
| SportMate Backend | Java · Spring Boot | API REST y lógica de negocio | Operativo |
| SportMate Desktop | Kotlin · Compose Multiplatform | Administración municipal | Finalizado |
| Consola privada | Java | Administración global privilegiada | Finalizado |
| Infraestructura cloud | Google Cloud · Neon | Despliegue y persistencia | Operativa |

SportMate Android es una de las dos aplicaciones cliente independientes integradas con el mismo backend centralizado.

El backend concentra la autenticación, autorización, gestión de eventos, inscripciones, participantes, notificaciones y reglas de negocio territoriales.

La aplicación municipal funciona independientemente del cliente ciudadano, consumiendo la misma API REST.

La consola privada permite realizar operaciones privilegiadas de administración sin exponer endpoints HTTP públicos de superadministración.

---

### Indicadores Técnicos

#### Aplicación Android

| Indicador | Resultado |
|---|---:|
| Versión de la aplicación | **v1.1.0** |
| Pruebas unitarias JVM automatizadas | **185** |
| Pruebas superadas | **185** |
| Fallos | **0** |
| Errores | **0** |
| Pruebas omitidas | **0** |
| Módulos Gradle de aplicación | **1** |
| Destinos principales de navegación | **5** |
| API mínima Android | **24** |
| Compile SDK | **37** |
| Target SDK | **37** |
| Objetivo de compilación Java | **17** |

#### Plataforma Compartida

| Indicador | Resultado |
|---|---:|
| Pruebas automatizadas del backend | **302** |
| Operaciones REST | **48** |
| Migraciones Flyway | **20** |
| Versión del esquema de base de datos | **V20** |
| Deportes | **69** |
| Categorías deportivas | **13** |
| Municipios españoles | **8.132** |
| Localidades | **72.126** |
| Aplicaciones cliente independientes | **2** |
| Componentes de software | **4** |

Última validación reportada de las pruebas unitarias Android:

```text
Tests: 185
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESSFUL
```

Las pruebas de Android y backend representan validaciones independientes de sus respectivos componentes de software.

---

### Arquitectura de la Plataforma

```mermaid
flowchart TB

    A["SportMate Android<br/>Ciudadanos<br/>Kotlin · Jetpack Compose"]

    D["SportMate Desktop<br/>Administradores municipales<br/>Kotlin · Compose Multiplatform"]

    O["Consola privada<br/>Administración global<br/>Java"]

    subgraph CLOUD["Plataforma Cloud SportMate"]

        R["API REST Spring Boot"]

        S["Autenticación y autorización<br/>JWT · MFA · RBAC"]

        B["Módulos de negocio<br/>Eventos · Inscripciones · Notificaciones"]

        P[("Neon PostgreSQL 17")]

        M["Proceso de mantenimiento independiente"]

        R --> S
        S --> B
        B --> P
        M --> P

    end

    A -->|HTTPS / REST / JWT| R

    D -->|HTTPS / REST / JWT| R

    O -->|Acceso autorizado a datos| P

    classDef android fill:#315800,color:#fff,stroke:#C4F044
    classDef desktop fill:#1e40af,color:#fff,stroke:#60a5fa
    classDef backend fill:#166534,color:#fff,stroke:#4ade80
    classDef database fill:#4338ca,color:#fff,stroke:#818cf8
    classDef operator fill:#92400e,color:#fff,stroke:#fbbf24

    class A android
    class D desktop
    class R,S,B,M backend
    class P database
    class O operator
```

La aplicación Android consume los servicios proporcionados por la API REST centralizada.

No se conecta directamente a PostgreSQL ni contiene credenciales de acceso a la base de datos.

La autenticación, autorización, integridad transaccional, capacidad de eventos y aislamiento territorial se validan en el backend.

El cliente es responsable de la presentación, interacción con el usuario, preferencias locales y gestión segura de sesiones.

---

### Funcionalidades Principales

#### Autenticación y Gestión de Cuenta

- Registro de ciudadanos.
- Inicio de sesión mediante correo electrónico y contraseña.
- Selección de residencia geográfica.
- Persistencia segura de sesiones.
- Restauración automática de sesión.
- Renovación de access tokens.
- Rotación de refresh tokens.
- Aislamiento de sesiones entre cuentas.
- Cierre de sesión.
- Eliminación de cuenta.
- Verificación de contraseña actual para operaciones sensibles.

#### Inicio y Exploración de Eventos

- Próximos eventos deportivos.
- Eventos municipales y particulares.
- Exploración paginada.
- Búsqueda de eventos.
- Filtros por categoría deportiva.
- Filtros por deporte.
- Filtros por organizador.
- Filtros geográficos.
- Filtros por fecha.
- Filtros por disponibilidad de plazas.
- Estados reactivos de carga, contenido y error.

El catálogo deportivo contiene 69 deportes distribuidos en 13 categorías.

La selección geográfica utiliza el catálogo territorial español proporcionado por el backend.

Los ciudadanos pueden descubrir y participar en eventos fuera de su municipio de residencia.

#### Detalle de Eventos

- Descripción del evento.
- Información deportiva y categoría.
- Información del organizador.
- Ubicación geográfica.
- Enlaces externos a Google Maps.
- Fecha de inicio y finalización.
- Estado del ciclo de vida.
- Capacidad total.
- Plazas disponibles.
- Estado de inscripción.
- Acciones disponibles según permisos.
- Información de participantes para organizadores autorizados.

#### Creación y Gestión de Eventos

- Creación de eventos deportivos particulares.
- Selección de deporte.
- Selección de ubicación geográfica.
- Título y descripción del evento.
- Selección de fecha de inicio y finalización.
- Configuración de capacidad.
- Validación de formularios.
- Edición de eventos propios cuando proceda.
- Cancelación de eventos.
- Eliminación autorizada según el ciclo de vida.
- Reconfirmación de asistencia ante modificaciones relevantes.

Los flujos de creación y edición reutilizan componentes de formulario y lógica de validación.

#### Inscripciones y Participantes

- Inscripción en eventos municipales y particulares.
- Cancelación de inscripciones.
- Reconfirmación de asistencia.
- Consulta del estado de inscripción.
- Listado de participantes para organizadores autorizados.
- Nombre y procedencia geográfica de participantes.
- Expulsión de participantes de eventos propios.
- Actualización de disponibilidad tras cambios de inscripción.
- Notificaciones asociadas a cambios relevantes de asistencia.

El backend valida la capacidad de los eventos y los permisos correspondientes a cada operación.

La aplicación Android no determina de manera independiente si una inscripción puede ser aceptada.

#### Actividad e Historial de Eventos

- Consulta de eventos propios.
- Consulta de eventos en los que se participa.
- Gestión de eventos activos.
- Historial de eventos finalizados.
- Historial de eventos cancelados.
- Información del ciclo de vida.
- Edición y cancelación de eventos cuando proceda.
- Eliminación autorizada de eventos históricos.
- Gestión de participantes de eventos propios.

#### Notificaciones

- Bandeja interna de notificaciones persistentes.
- Consulta de notificaciones asociadas a la cuenta.
- Contador de notificaciones pendientes.
- Paginación de notificaciones.
- Filtros por estado de lectura.
- Marcado individual como leído.
- Marcado global como leído.
- Eliminación individual de notificaciones.
- Limpieza del historial de notificaciones leídas.
- Navegación al evento relacionado cuando esté disponible.
- Gestión de notificaciones vinculadas a eventos eliminados o no disponibles.
- Sincronización centralizada con el backend.

Las notificaciones se almacenan en el backend en lugar de mantenerse exclusivamente en el almacenamiento local de Android.

El MVP utiliza notificaciones internas mediante REST y no requiere Firebase Cloud Messaging.

#### Perfil y Preferencias

- Consulta y edición de información personal.
- Selección de municipio y localidad.
- Modificación de residencia.
- Modificación de contraseña.
- Tema claro.
- Tema oscuro.
- Persistencia de preferencias visuales.
- Cierre seguro de sesión.
- Eliminación de cuenta.

Las preferencias visuales locales se almacenan mediante Preferences DataStore.

---

### Arquitectura de la Aplicación

SportMate Android sigue **Clean Architecture y MVVM**, utilizando un único módulo Gradle de aplicación organizado por capas y funcionalidades independientes.

La arquitectura prioriza la separación de responsabilidades, inversión de dependencias, mantenibilidad, capacidad de realizar pruebas y gestión predecible del estado.

```mermaid
flowchart TB

    subgraph PRESENTATION["Capa de Presentación"]

        UI["Pantallas y componentes Compose"]

        VM["ViewModels"]

        STATE["UiState / StateFlow"]

        UI -->|Acciones del usuario| VM

        VM --> STATE

        STATE -->|Estado observable| UI

    end

    subgraph DOMAIN["Capa de Dominio"]

        UC["Casos de uso"]

        BO["Modelos de negocio"]

        RI["Interfaces de repositorio"]

        UC --> BO
        UC --> RI

    end

    subgraph DATA["Capa de Datos"]

        REPO["Implementaciones de repositorio"]

        MAP["Mappers DTO / Dominio"]

        REMOTE["Fuentes de datos remotas"]

        LOCAL["Fuentes de datos locales"]

        REPO --> MAP
        REPO --> REMOTE
        REPO --> LOCAL

    end

    API["Retrofit / OkHttp"]

    DS["Preferences DataStore"]

    KS["Android Keystore<br/>AES-GCM · AtomicFile"]

    SERVER["API REST Spring Boot"]

    VM --> UC

    RI -.->|Implementadas por| REPO

    REMOTE --> API

    LOCAL --> DS

    LOCAL --> KS

    API -->|HTTPS| SERVER

    classDef presentation fill:#1e40af,color:#fff
    classDef domain fill:#166534,color:#fff
    classDef data fill:#4338ca,color:#fff
    classDef infrastructure fill:#92400e,color:#fff

    class UI,VM,STATE presentation
    class UC,BO,RI domain
    class REPO,MAP,REMOTE,LOCAL data
    class API,DS,KS,SERVER infrastructure
```

#### Capa de Presentación

- Jetpack Compose.
- Material 3.
- MVVM.
- UiState por pantalla.
- State hoisting.
- Composables reutilizables y stateless.
- Observación del estado consciente del ciclo de vida.
- Estados de carga, contenido y error.
- Validación centralizada de formularios.
- Organización por funcionalidades.
- Previews independientes.

Los ViewModels coordinan la lógica de presentación y exponen estados observables.

Las funciones composables representan el estado y comunican las acciones del usuario sin implementar directamente operaciones de negocio remotas.

#### Capa de Dominio

- Modelos de negocio.
- Contratos de repositorio.
- Casos de uso.
- Estructuras de datos orientadas al negocio.
- Inversión de dependencias.
- Separación respecto a los DTO de red.
- Independencia de los componentes UI de Android.

La capa de dominio define los contratos consumidos por presentación e implementados por datos.

#### Capa de Datos

- Servicios API mediante Retrofit.
- Comunicaciones mediante OkHttp.
- DTO con Kotlin Serialization.
- Mappers entre DTO y dominio.
- Implementaciones de repositorios.
- Fuentes de datos remotas.
- Preferences DataStore.
- Almacenamiento seguro de sesiones.
- Tratamiento centralizado de errores.

Los modelos de red se mantienen separados de los modelos de dominio para evitar acoplar la presentación a las representaciones externas de la API.

#### Inyección de Dependencias

Hilt y KSP proporcionan la infraestructura de inyección de dependencias.

Sus responsabilidades incluyen:

- Vinculación de repositorios.
- Infraestructura de red.
- Servicios API.
- Infraestructura de sesiones.
- Persistencia local.
- Dependencias de casos de uso.
- Dependencias de ViewModels.

Las dependencias se proporcionan mediante contratos explícitos en lugar de instanciarse manualmente a lo largo de la capa de presentación.

---

### Gestión Reactiva del Estado

SportMate utiliza Kotlin Coroutines, Flow y StateFlow para mantener un estado reactivo y predecible.

```mermaid
flowchart LR

    U["Acción del usuario"]

    V["ViewModel"]

    C["Caso de uso"]

    R["Repositorio"]

    D["Datos remotos / locales"]

    S["UiState / StateFlow"]

    UI["Interfaz Compose"]

    U --> V

    V --> C

    C --> R

    R --> D

    D -->|Resultado| R

    R -->|Resultado de dominio| C

    C -->|Resultado| V

    V --> S

    S -->|Observación según ciclo de vida| UI

    UI -->|Interacción del usuario| U

    classDef ui fill:#1e40af,color:#fff
    classDef logic fill:#166534,color:#fff
    classDef data fill:#4338ca,color:#fff

    class U,UI ui
    class V,C,S logic
    class R,D data
```

La gestión reactiva del estado incluye:

- Un único UiState observable por pantalla o funcionalidad.
- StateFlow como fuente del estado de presentación.
- Explicit backing fields cuando corresponde.
- `combine` y `stateIn` cuando se necesitan combinar fuentes reactivas.
- `collectAsStateWithLifecycle` para observar el estado según el ciclo de vida.
- State hoisting.
- Componentes reutilizables y stateless.
- Búsquedas que respetan la cancelación.
- Estados tipados de carga, éxito y error.
- Ejecución controlada de operaciones asíncronas.

Este enfoque separa la producción del estado de su representación y reduce inconsistencias en la interfaz.

---

### Arquitectura de Navegación

SportMate utiliza Navigation 3 con destinos tipados y flujos de autenticación independientes.

```mermaid
flowchart TB

    S["Inicio de la aplicación"]

    SESSION{"Sesión válida?"}

    W["Bienvenida"]

    L["Inicio de sesión"]

    R["Registro"]

    MAIN["Aplicación autenticada"]

    S --> SESSION

    SESSION -->|No| W

    SESSION -->|Sí| MAIN

    W --> L

    W --> R

    L -->|Autenticación completada| MAIN

    R -->|Autenticación completada| MAIN

    subgraph NAV["Navegación principal"]

        H["Inicio"]

        E["Explorar"]

        C["Crear"]

        A["Actividad"]

        P["Perfil"]

    end

    MAIN --> H
    MAIN --> E
    MAIN --> C
    MAIN --> A
    MAIN --> P

    H --> DETAIL["Detalle del evento"]

    E --> DETAIL

    A --> DETAIL

    A --> HISTORY["Historial de eventos"]

    MAIN --> N["Notificaciones"]

    N -->|Evento relacionado disponible| DETAIL

    P -->|Cerrar sesión| W

    classDef auth fill:#92400e,color:#fff
    classDef main fill:#315800,color:#fff,stroke:#C4F044
    classDef feature fill:#1e40af,color:#fff

    class W,L,R auth
    class MAIN,H,E,C,A,P main
    class DETAIL,HISTORY,N feature
```

El diagrama representa la estructura conceptual de navegación.

La arquitectura de navegación incluye:

- Destinos tipados mediante Navigation 3.
- Flujos autenticados y no autenticados.
- ViewModels asociados a las entradas de navegación.
- Transiciones controladas de sesión.
- Destinos funcionales independientes.
- Transiciones globales de navegación.
- Navegación al detalle de eventos.
- Navegación asociada a notificaciones.
- Gestión del cierre de sesión.

Los cinco destinos principales son Inicio, Explorar, Crear, Actividad y Perfil.

---

### Autenticación y Gestión de Sesiones

La aplicación se integra con la infraestructura de autenticación y sesiones proporcionada por SportMate Backend.

```mermaid
sequenceDiagram

    actor U as Ciudadano

    participant A as Aplicación Android
    participant API as API Spring Boot
    participant DB as PostgreSQL
    participant K as Almacenamiento seguro

    U->>A: Introducir credenciales

    A->>API: Solicitud de autenticación

    API->>DB: Validar credenciales

    DB-->>API: Datos de autenticación

    API-->>A: Access token y refresh token

    A->>K: Cifrar y persistir sesión

    A->>API: Petición REST autenticada

    API-->>A: Recurso protegido

    Note over A,API: El access token requiere renovación

    A->>K: Recuperar refresh token

    A->>API: Renovar sesión

    API->>DB: Validar y rotar sesión

    DB-->>API: Sesión actualizada

    API-->>A: Nuevos tokens

    A->>K: Sustituir sesión almacenada

    A->>API: Petición autorizada

    API-->>A: Respuesta del recurso
```

El backend emite access tokens JWT RS256 firmados y refresh tokens opacos.

La aplicación Android almacena los tokens de sesión localmente utilizando almacenamiento cifrado basado en Android Keystore y AES-GCM.

La persistencia de sesiones utiliza AtomicFile fuera de las copias de seguridad de Android.

La renovación de tokens se coordina para evitar operaciones concurrentes de renovación innecesarias.

Las comprobaciones de identidad de sesión impiden que respuestas originadas por una cuenta anterior se entreguen a una nueva sesión autenticada.

---

### Concurrencia y Consistencia de Datos

El cliente Android utiliza concurrencia estructurada y gestión coordinada de sesiones para mantener interacciones fiables con el backend.

Las principales decisiones técnicas incluyen:

- Lecturas autenticadas ordinarias concurrentes.
- Renovación coordinada de access tokens.
- Serialización de escrituras sensibles.
- Ejecución asíncrona consciente de la cancelación.
- Validación de identidad de sesión.
- Prevención de repetición automática de mutaciones con resultados inciertos.
- Paginación con consolidación de duplicados.
- Actualización de datos relevantes al regresar a las pantallas.
- Tratamiento centralizado de errores de red.
- Estado de negocio determinado por el backend.

```mermaid
sequenceDiagram

    participant H as Inicio
    participant E as Explorar
    participant S as Infraestructura de sesión
    participant API as API Spring Boot

    par Lecturas autenticadas independientes

        H->>S: Solicitar eventos

    and

        E->>S: Solicitar eventos filtrados

    end

    opt El access token requiere renovación

        S->>API: Renovación coordinada

        API-->>S: Sesión renovada

    end

    par Lecturas autorizadas

        S->>API: Solicitar eventos de Inicio

        API-->>S: Eventos de Inicio

        S-->>H: Resultado de Inicio

    and

        S->>API: Solicitar eventos de Explorar

        API-->>S: Eventos filtrados

        S-->>E: Resultado de Explorar

    end
```

El diagrama representa la autenticación coordinada y la ejecución concurrente de operaciones de lectura.

El backend constituye la fuente de verdad de eventos, inscripciones, participantes, estado de notificaciones y plazas disponibles.

Preferences DataStore constituye la fuente de verdad de las preferencias visuales locales.

Las mutaciones sensibles no se repiten automáticamente tras resultados de red inciertos.

---

### Ciclo de Vida de los Eventos

SportMate Android representa el ciclo de vida determinado por el backend.

```mermaid
stateDiagram-v2

    state "Publicado" as PUBLISHED

    state "En curso" as IN_PROGRESS

    state "Finalizado" as COMPLETED

    state "Cancelado" as CANCELLED

    [*] --> PUBLISHED: Creación

    PUBLISHED --> IN_PROGRESS: Inicio alcanzado

    IN_PROGRESS --> COMPLETED: Fin alcanzado

    PUBLISHED --> COMPLETED: Fin previo a la sincronización

    PUBLISHED --> CANCELLED: Cancelación autorizada

    IN_PROGRESS --> CANCELLED: Cancelación si está permitida

    COMPLETED --> [*]: Eliminación autorizada del historial

    CANCELLED --> [*]: Eliminación autorizada del historial
```

La aplicación adapta la presentación de los eventos y las acciones disponibles según su estado y los permisos del usuario autenticado.

El backend determina las transiciones y operaciones permitidas.

La creación y edición de eventos utiliza información geográfica de zonas horarias.

La gestión temporal incluye:

- Zonas horarias de la ubicación del evento.
- Fechas de inicio y finalización.
- España peninsular e Islas Canarias.
- Cambios estacionales de horario.
- Rechazo de horas locales ambiguas o inexistentes.
- Estados del ciclo de vida determinados por el servidor.

---

### Sistema de Diseño

SportMate utiliza una identidad visual propia basada en un sistema de diseño deportivo, moderno y consistente mediante Material 3.

#### Identidad Visual

| Elemento | Especificación |
|---|---|
| Concepto de diseño | Athletic Premium |
| Color oscuro principal | Obsidiana — `#101820` |
| Color de acento | Lima — `#C4F044` |
| Color complementario | Verde profundo — `#182E28` |
| Tipografías | Manrope e Inter |
| Framework de interfaz | Jetpack Compose |
| Framework de diseño | Material 3 |
| Apariencia | Temas claro y oscuro |
| Preferencias | Preferences DataStore |

#### Principios de Interfaz

- Componentes reutilizables.
- Composables stateless.
- Recursos de cadenas centralizados.
- Recursos de dimensiones centralizados.
- Tipografía consistente.
- Paletas de colores consistentes.
- Separación entre pantallas y componentes reutilizables.
- Previews independientes.
- Representación basada en el estado.
- Comportamiento visual predecible.

El sistema de diseño es compartido por las pantallas funcionales de la aplicación.

Las preferencias de apariencia se almacenan localmente y se exponen mediante estado reactivo.

---

### Estructura del Proyecto

```text
app/src/main/java/com/sportmate/android/
├── core/
│   ├── components/
│   └── theme/
├── data/
│   ├── dto/
│   ├── local/
│   ├── mapper/
│   ├── remote/
│   └── repository/
├── di/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── ui/
│   ├── activity/
│   ├── create/
│   ├── eventdetail/
│   ├── eventform/
│   ├── explore/
│   ├── home/
│   ├── login/
│   ├── navigation/
│   ├── notifications/
│   ├── profile/
│   ├── register/
│   ├── session/
│   └── welcome/
├── MainActivity.kt
└── SportMateApplication.kt

app/src/main/res/          # Recursos Android
app/src/test/              # Pruebas unitarias JVM
app/src/androidTest/       # Pruebas instrumentadas
gradle/libs.versions.toml  # Catálogo de versiones
```

El proyecto utiliza un único módulo de aplicación con límites explícitos entre paquetes, organizados por responsabilidades y funcionalidades independientes.

No se introduce una modularización física prematura cuando la separación mediante paquetes resulta suficiente para el alcance actual del proyecto.

---

### Seguridad e Integridad de Datos

| Mecanismo | Implementación |
|---|---|
| Comunicación API | HTTPS |
| Autenticación | JWT RS256 emitido por el backend |
| Duración de access token | 15 minutos |
| Refresh tokens | Tokens opacos |
| Duración de sesión renovable | 30 días |
| Renovación de tokens | Renovación coordinada y rotación |
| Revocación de sesiones | Controlada por el backend |
| Almacenamiento seguro local | Android Keystore |
| Cifrado local de tokens | AES-GCM |
| Persistencia atómica | AtomicFile |
| Copias de seguridad Android | Almacenamiento de sesiones excluido |
| Aislamiento de sesiones | Validación de identidad de sesión |
| Autorización | RBAC y propiedad de recursos en servidor |
| Aislamiento municipal | Autorización territorial en backend |
| Integridad de inscripciones | Validación transaccional en backend |
| Operaciones sensibles de cuenta | Verificación de contraseña actual |
| Errores de red | Tratamiento centralizado |

La aplicación Android no almacena credenciales de base de datos ni claves privadas de firma JWT.

El acceso móvil está restringido a cuentas ciudadanas.

La autorización municipal y el aislamiento territorial se aplican desde el backend, independientemente de las restricciones de la interfaz.

Las operaciones sensibles no se repiten automáticamente tras resultados de red inciertos.

La configuración local, los materiales de firma y las credenciales privadas deben permanecer fuera del control de versiones.

---

### Stack Tecnológico

| Área | Tecnologías |
|---|---|
| Lenguaje | Kotlin 2.4.21 |
| Framework de interfaz | Jetpack Compose |
| Dependencias Compose | Jetpack Compose BOM 2026.02.01 |
| Framework de diseño | Material 3 |
| Arquitectura | Clean Architecture, MVVM |
| Navegación | Navigation 3 1.2.2 |
| Gestión de estado | ViewModel, Lifecycle, Flow, StateFlow |
| Concurrencia | Kotlin Coroutines 1.11.0 |
| Inyección de dependencias | Hilt 2.60.1, KSP |
| Comunicaciones | Retrofit 3.0.0, OkHttp 4.12.0 |
| Serialización | Kotlin Serialization 1.9.0 |
| Preferencias locales | Preferences DataStore 1.2.1 |
| Almacenamiento seguro | Android Keystore, AES-GCM, AtomicFile |
| Sistema de compilación | Gradle Wrapper, Kotlin DSL |
| Configuración de compilación | Android Gradle Plugin, catálogo de versiones |
| Pruebas unitarias | JUnit 4, kotlinx-coroutines-test |
| Infraestructura de pruebas | Dobles de prueba, AndroidX Test |
| Pruebas de interfaz | Compose UI Test |
| Entorno de desarrollo | Android Studio |
| Integración backend | Java 25, Spring Boot 4.2.0, REST, OpenAPI |
| Seguridad backend | Spring Security, JWT, RBAC |
| Persistencia backend | PostgreSQL, Flyway |
| Infraestructura cloud | Docker, Google Cloud Run, Neon |
| Control de versiones | Git, GitHub |

Las versiones de dependencias corresponden a la configuración registrada del proyecto, no necesariamente a las últimas versiones disponibles.

---

### Pruebas y Calidad del Software

La aplicación Android se ha validado mediante pruebas unitarias JVM automatizadas, pruebas instrumentadas, Android lint, compilación debug e integración funcional con el backend desplegado.

#### Resultados de Validación

| Comprobación | Resultado |
|---|---|
| Versión de la aplicación | v1.1.0 |
| Pruebas unitarias JVM | **185 superadas** |
| Fallos | **0** |
| Errores | **0** |
| Pruebas omitidas | **0** |
| Compilación debug | Correcta |
| Android lint | Correcto |
| Pruebas instrumentadas | Correctas |
| Integración end-to-end | Funcional |
| Pruebas automatizadas backend | 302 superadas — proyecto independiente |

La validación instrumentada registrada para v1.0.0 se ejecutó sobre un dispositivo o emulador con API 35.

#### Áreas Cubiertas por las Pruebas

- Contratos de red.
- Implementaciones de repositorio.
- Autenticación.
- Renovación de tokens.
- Aislamiento de sesiones.
- Persistencia segura de sesiones.
- Validación de formularios.
- Creación y edición de eventos.
- Operaciones sobre eventos.
- Gestión de inscripciones.
- Gestión de participantes.
- Estado de notificaciones.
- Operaciones de notificaciones.
- Preferencias locales.
- Paginación.
- Gestión de zonas horarias.
- Prevención de regresiones.

Las pruebas instrumentadas incluyen almacenamiento seguro de sesiones y comportamiento de la interfaz de notificaciones.

#### Integración Funcional

Se ha validado manualmente un escenario de integración mediante dos cuentas ciudadanas:

1. Un ciudadano crea un evento deportivo particular.
2. Otro ciudadano descubre el evento.
3. El segundo ciudadano se inscribe.
4. El organizador cancela el evento.
5. El participante recibe una notificación interna.
6. El participante marca la notificación como leída.

El desarrollo posterior amplió la gestión de participantes, operaciones de notificaciones, ciclo de vida e historial de eventos.

La revisión arquitectónica reforzó la inversión de dependencias, concurrencia de lecturas, aislamiento de sesiones, gestión de cancelación de escrituras, reutilización de formularios, zonas horarias y pruebas de regresión.

Estas validaciones no constituyen una cobertura exhaustiva de código, una auditoría independiente de seguridad ni una medición formal de rendimiento.

---

### Integración End-to-End

SportMate Android y SportMate Desktop consumen la misma API REST centralizada desplegada en Google Cloud Run.

```mermaid
sequenceDiagram

    actor M as Administrador municipal
    actor U as Ciudadano

    participant D as SportMate Desktop
    participant API as API Spring Boot
    participant DB as Neon PostgreSQL
    participant A as SportMate Android

    M->>D: Crear evento municipal

    D->>API: Enviar evento

    API->>DB: Validar y persistir evento

    DB-->>API: Evento creado

    API-->>D: Creación confirmada

    U->>A: Descubrir eventos deportivos

    A->>API: Consultar eventos disponibles

    API->>DB: Recuperar eventos

    DB-->>API: Información de eventos

    API-->>A: Eventos disponibles

    U->>A: Inscribirse en evento municipal

    A->>API: Solicitar inscripción

    API->>DB: Validar plazas y registrar

    DB-->>API: Inscripción confirmada

    API-->>A: Confirmación de inscripción

    M->>D: Consultar participantes

    D->>API: Solicitar listado

    API->>DB: Recuperar inscripciones

    DB-->>API: Información actualizada

    API-->>D: Listado de participantes
```

El ecosistema demuestra la integración end-to-end entre aplicaciones nativas independientes y un backend cloud centralizado.

Ambas aplicaciones comparten los mismos datos de negocio sin comunicarse directamente entre sí.

Los cambios quedan disponibles para cada cliente mediante los mecanismos correspondientes de consulta y actualización de la API.

---

### Instalación y Ejecución

#### Requisitos

- Android Studio compatible con la configuración del proyecto.
- JDK 25 utilizado durante el desarrollo.
- Android SDK 37.
- Dispositivo o emulador Android con API 24 o superior.
- Conexión a Internet.
- Backend SportMate compatible en funcionamiento.
- Gradle Wrapper incluido en el repositorio.

La compilación Java tiene como objetivo la versión 17.

#### Clonar el Repositorio

```bash
git clone https://github.com/NilsonDevCode/SportMate.git
cd SportMate
```

#### Configuración de Android Studio

1. Abrir el proyecto en Android Studio.
2. Configurar la ruta local del SDK Android.
3. Sincronizar las dependencias Gradle.
4. Seleccionar un dispositivo o emulador.
5. Ejecutar la configuración `app`.

La URL base de la API se configura en:

```text
app/src/main/res/values/network_config.xml
```

La aplicación necesita acceso a un backend SportMate compatible.

No se requiere un proyecto Firebase ni un archivo `google-services.json`.

#### Compilación y Validación

Desde la raíz del proyecto en Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

#### Ejecutar Pruebas Instrumentadas

Con un dispositivo o emulador Android conectado:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

#### APK Debug

El APK debug se genera en:

```text
app/build/outputs/apk/debug/
```

Los APK generados no se incluyen en el repositorio Git.

Utiliza cuentas de prueba y evita operaciones destructivas sobre datos compartidos de producción.

---

### Estándares de Desarrollo

La aplicación sigue las convenciones SDOS Kotlin Code Style y principios pragmáticos de ingeniería de software.

Principios aplicados:

- SOLID.
- Single Responsibility Principle.
- KISS.
- Inversión de dependencias.
- Separación de responsabilidades.
- Clean Architecture.
- MVVM.
- Flujo unidireccional de datos.
- State hoisting.
- Composables reutilizables y stateless.
- Constantes explícitas.
- Nombres descriptivos.
- Recursos centralizados.
- Responsabilidades funcionales pequeñas.
- Mantenibilidad.
- Testabilidad.
- Ausencia de abstracciones innecesarias.

#### Flujo de Desarrollo

```mermaid
flowchart LR

    R["Requisitos"]

    B["Rama funcional"]

    I["Implementación"]

    U["Pruebas unitarias"]

    V["Compilación / Lint"]

    F["Validación funcional"]

    C["Commit descriptivo"]

    M["Integración"]

    R --> B --> I --> U --> V --> F --> C --> M

    U -->|Error de validación| I

    V -->|Error de validación| I

    F -->|Incidencia funcional| I
```

El desarrollo se organiza mediante bloques funcionales coherentes, validaciones automatizadas, commits descriptivos e integración controlada.

La arquitectura y las dependencias se seleccionan según criterios de mantenibilidad, fiabilidad y requisitos funcionales, en lugar de minimizar código o dependencias a costa de la corrección.

---

### Alcance y Estado del Proyecto

SportMate Android está finalizado como aplicación ciudadana del MVP funcional end-to-end de SportMate.

| Componente | Estado |
|---|---|
| Aplicación Android ciudadana | Finalizada |
| Versión de la aplicación | v1.1.0 |
| Clean Architecture y MVVM | Implementado |
| Sistema de diseño | Implementado |
| Autenticación y gestión de sesiones | Implementadas |
| Almacenamiento seguro de sesiones | Implementado |
| Exploración de eventos | Implementada |
| Creación y gestión de eventos | Implementadas |
| Inscripciones | Implementadas |
| Gestión de participantes | Implementada |
| Historial de eventos | Implementado |
| Gestión de notificaciones | Implementada |
| Gestión de cuentas | Implementada |
| Preferencias locales | Implementadas |
| Integración con backend cloud | Operativa |
| Integración con Desktop municipal | Funcional |
| Pruebas unitarias automatizadas | Superadas |
| Pruebas instrumentadas | Superadas |
| Android lint | Superado |
| Compilación debug | Correcta |

El MVP implementado excluye deliberadamente las reservas de instalaciones deportivas, los pagos y el chat.

Su responsabilidad es facilitar el descubrimiento, organización y participación en eventos deportivos, así como la interacción ciudadana con las actividades municipales.

Los límites actuales y posibles evoluciones incluyen:

- Entrega opcional de notificaciones push.
- Validaciones adicionales de accesibilidad.
- Ampliación de pruebas de regresión de interfaz.
- Medición de rendimiento.
- Idempotencia persistente en servidor para reforzar la recuperación tras el cierre del proceso.
- Operaciones atómicas globales sobre notificaciones cuando sean necesarias.
- Ampliación geográfica fuera del catálogo territorial español.
- Distribución firmada y publicación de versiones.

Estas mejoras representan posibles evoluciones del producto, no funcionalidades esenciales pendientes.

---

### Aprendizajes de Ingeniería

SportMate demuestra ingeniería de software aplicada al ecosistema Java y Kotlin.

El proyecto reúne:

- Desarrollo Android nativo.
- Interfaces declarativas mediante Jetpack Compose.
- Clean Architecture y MVVM.
- Gestión reactiva del estado.
- Concurrencia estructurada.
- Autenticación y gestión segura de sesiones.
- Integración mediante API REST.
- Inyección de dependencias.
- Aplicaciones respaldadas por infraestructura cloud.
- Reglas de negocio transaccionales.
- Pruebas automatizadas de regresión.
- Integración multiplataforma end-to-end.
- Desarrollo incremental y control de versiones.
- Decisiones arquitectónicas orientadas al producto.

El objetivo principal de ingeniería es mantener responsabilidades claras, comportamiento predecible y evolución controlada dentro de un ecosistema de software completo y funcional.

---

### Proyectos Relacionados

| Repositorio | Descripción |
|---|---|
| [SportMate Backend](https://github.com/NilsonDevCode/sportmate-backend#readme) | Backend centralizado Java y consola privada |
| [SportMate](https://github.com/NilsonDevCode/SportMate#readme) | Aplicación Android nativa para ciudadanos |
| [SportMate Desktop](https://github.com/NilsonDevCode/SportMate-Desktop#readme) | Aplicación de escritorio para administración municipal |

---

### Autor

**Nilson Ochoa**

Proyecto personal e independiente de ingeniería de software.

GitHub: [NilsonDevCode](https://github.com/NilsonDevCode)

---

<p align="center">
  <strong>SportMate — End-to-End Software Engineering Portfolio Project</strong>
</p>

<p align="center">
  Kotlin · Jetpack Compose · Clean Architecture · MVVM · Android
</p>

<p align="center">
  Reactive State · Secure Sessions · REST API · Cloud Integration
</p>

<p align="center">
  Sport together. Connect locally.
</p>

<p align="center">
  Developed by <a href="https://github.com/NilsonDevCode">Nilson Ochoa</a>
</p>
