# SportMate

**Sport together. Connect locally.**

<p align="center">
  <a href="#english">🇬🇧 English</a> · <a href="#español">🇪🇸 Español</a>
</p>

![Version](https://img.shields.io/badge/version-1.0.0-315800?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Clean%20Architecture-MVVM-101820?style=for-the-badge)
![Backend](https://img.shields.io/badge/API-Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Tests](https://img.shields.io/badge/Android%20unit%20tests-181%20passed-15803D?style=for-the-badge)

## English

SportMate is an independent sports participation platform designed to connect citizens and municipalities through sports events, shared interests and accessible local activities. This repository contains the **native Android citizen client**, developed in Kotlin with Jetpack Compose and connected to a dedicated Java/Spring Boot backend.

The platform aims to encourage physical activity, reduce social isolation and help people discover sports opportunities both in their own municipality and when travelling elsewhere in Spain.

<details>
<summary><b>Contents</b></summary>

- [Product ecosystem](#product-ecosystem)
- [Core features](#core-features)
- [Architecture and technical decisions](#architecture-and-technical-decisions)
- [Project structure](#project-structure)
- [Security and data integrity](#security-and-data-integrity)
- [Technology stack](#technology-stack)
- [Testing and quality](#testing-and-quality)
- [Installation and execution](#installation-and-execution)
- [Project status and roadmap](#project-status-and-roadmap)
- [Engineering learnings](#engineering-learnings)
- [Author](#author)

</details>

### Product ecosystem

| Component | Technology | Status |
|---|---|---|
| Android citizen client | Kotlin, Jetpack Compose, Material 3 | v1.0.0 — MVP implemented and validated |
| Central backend | Java, Spring Boot, PostgreSQL, REST, OpenAPI | Implemented and deployed |
| Municipal desktop client | Kotlin, Compose Multiplatform | Planned |

```mermaid
flowchart LR
    A[Android citizen client] -->|HTTPS / REST / JWT| B[Spring Boot API]
    C[Municipal desktop client - planned] -.->|HTTPS / REST| B
    B --> D[(PostgreSQL)]
```

The backend centralizes authorization, capacity management, registrations and business rules. The mobile app does not connect directly to PostgreSQL. Municipal administration is intentionally separated from the citizen client. Facility reservations, payments and commercial transactions are outside the current MVP.

### Core features

| Area | Capabilities |
|---|---|
| Authentication | Email/password registration and login, geographic residence selection, session restoration and token renewal. |
| Home and discovery | Upcoming events, municipal and private events, paginated results, search and filters by sport, organizer, geography, date and available places. |
| Event details | Description, organizer, location, Google Maps link, date, capacity and registration status. |
| Participation | Join events, cancel registrations and reconfirm attendance after relevant changes. |
| Event creation | Publish private sports events with a sport, location, schedule, capacity and description. |
| Activity | Review personal events, registrations and history; edit or cancel eligible own events. |
| Notifications | In-app inbox, unread badge, pagination, individual and bulk read actions, related event navigation. |
| Account | Edit personal information and residence, change password, delete account and log out. |
| Appearance | Light/dark themes, persisted with Preferences DataStore. |

The closed sports catalogue contains 69 sports across 13 categories. Location selection is based on the backend's Spanish geographic catalogue. Event changes and cancellations are handled by the server, including attendee notifications and reconfirmation when applicable.

### Architecture and technical decisions

The app follows **Clean Architecture and MVVM**, using a single Gradle application module organized by layers and features rather than premature physical modularization.

```mermaid
flowchart TD
    UI[Compose screens and components] --> VM[ViewModels / UiState]
    VM --> UC[Domain use cases]
    UC --> RI[Repository interfaces]
    RI -. implemented by .-> R[Data repositories]
    R --> API[Retrofit / OkHttp]
    R --> DS[DataStore / secure session storage]
    API --> SERVER[Spring Boot REST API]
```

- **Presentation:** state hoisting, reusable composables, lifecycle-aware collection and screen-level UI state.
- **Domain:** business models, repository contracts and use cases independent of Android UI and network DTOs.
- **Data:** Retrofit services, Kotlin Serialization DTOs, mappers, repository implementations and local storage.
- **Dependency injection:** Hilt and KSP with shared session infrastructure and explicit repository bindings.
- **Navigation:** typed Navigation 3 destinations, authenticated and unauthenticated flows, entry-scoped ViewModels.
- **Reactive state:** StateFlow, Flow, `combine`, `stateIn` and cancellation-aware search pipelines. Typed states distinguish loading, content and errors.
- **Concurrency:** parallel ordinary authenticated reads, coordinated token renewal and serialized sensitive writes. Mutations are not automatically replayed after ambiguous outcomes.
- **Data consistency:** the backend remains authoritative for events, capacity and notifications; DataStore is the source of truth for local preferences. Pagination consolidates duplicate records and screens refresh relevant data on return.
- **Time handling:** event location time zones are used for editing; creation resolves the zone from the Spanish catalogue, accounting for mainland/Canary Islands and rejecting ambiguous or nonexistent daylight-saving times.
- **Design system:** Material 3, custom light/dark palettes, Manrope and Inter typography, centralized string and dimension resources, reusable components and previews.

### Project structure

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

app/src/main/res/       # Android resources
app/src/test/           # JVM unit tests
app/src/androidTest/    # Device/emulator tests
gradle/libs.versions.toml  # Dependency version catalogue
```

### Security and data integrity

- HTTPS-only API access; no database credentials or private signing keys are required in the Android source.
- Access tokens signed by the backend with JWT RS256; refresh token rotation and revocation managed server-side.
- Local session tokens encrypted using AES-GCM with Android Keystore and stored using AtomicFile outside Android backup.
- Session identity checks prevent responses from an earlier account from being delivered to a new session.
- Citizen-only mobile access; authorization and municipal isolation are enforced by the backend, not merely by UI restrictions.
- Password changes and account deletion require current-password verification; sensitive operations are not automatically repeated.
- Server-side capacity and registration consistency; event revision checks for changes and reconfirmation.
- Centralized network error mapping, form validation and retry handling.
- Local configuration, signing material and credentials must remain outside version control.

### Technology stack

| Area | Technologies |
|---|---|
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose BOM 2026.02.01, Material 3 |
| Navigation | Navigation 3 1.2.2 |
| State and concurrency | ViewModel, Lifecycle, Kotlin Coroutines 1.11.0, Flow, StateFlow |
| DI | Hilt 2.60.1, KSP |
| Networking | Retrofit 3.0.0, OkHttp 4.12.0, Kotlin Serialization 1.9.0 |
| Local preferences | Preferences DataStore 1.2.1 |
| Secure storage | Android Keystore, AES-GCM, AtomicFile |
| Build | Gradle Wrapper, Kotlin DSL, Android Gradle Plugin, version catalog |
| Testing | JUnit 4, kotlinx-coroutines-test, test doubles, AndroidX Test, Compose UI Test |
| Backend integration | Java, Spring Boot, Spring Security, PostgreSQL, Flyway, OpenAPI |
| Backend infrastructure | Docker, Google Cloud Run, Neon PostgreSQL |

Versions are taken from the project configuration rather than a claim about the latest available releases.

### Testing and quality

Validation recorded for the Android `v1.0.0` release on 21 December 2026:

| Check | Result |
|---|---|
| Android JVM unit tests | 181 passed; 0 failures, errors or skipped |
| Android instrumented tests | `connectedDebugAndroidTest` completed successfully on API 35 |
| Debug assembly | Successful |
| Android lint | Successful |
| Manual end-to-end integration | Successful for the two-account event lifecycle and notifications |
| Backend automated tests (separate project) | 279 passed at its validation milestone |

Unit tests exercise network contracts, repositories, authentication, token renewal, session isolation, form validation, event operations, preferences, notification state, pagination and time handling. Device tests include secure session storage and notification UI behavior.

A manually verified integration scenario uses two citizen accounts: one publishes an event, the other registers, the organizer cancels the event, and the attendee receives an in-app notification and marks it as read. This complements isolated tests with a real deployed-backend workflow.

An architectural review before v1.0.0 strengthened dependency inversion, concurrent reads, session boundaries, write cancellation handling, shared event forms, time zones and regression testing. The 460 combined JVM/backend tests are not a statement of exhaustive coverage or a security certification.

### Installation and execution

**Requirements:** Android Studio compatible with the project's toolchain, JDK 25 as used in development, Android SDK 37 and an emulator or device with API 24 or later. Java compilation targets 17. Gradle dependencies are resolved using the included wrapper.

```bash
git clone https://github.com/NilsonDevCode/SportMate.git
cd SportMate
```

Open the project in Android Studio, configure the local SDK path, sync Gradle and run the `app` configuration. Internet access and a compatible running SportMate backend are required. The API base URL is configured in `app/src/main/res/values/network_config.xml`; no Firebase project or `google-services.json` is needed.

From the project root on Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

With a device or emulator connected:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Use dedicated test accounts and avoid destructive operations against shared real data. The debug APK is generated under `app/build/outputs/apk/debug/` and is not committed to Git.

### Project status and roadmap

The Android MVP is implemented, validated and tagged `v1.0.0`. The backend is deployed; municipal desktop development is the next major component. Screenshots and demonstration media will be added from this version, rather than from an earlier implementation.

Current boundaries and possible extensions:

- Notifications are in-app; optional push delivery is a future product decision.
- Bulk marking as read uses individual server requests and is not atomic.
- Protection against ambiguous event publication is process-scoped; persistent server-side idempotency would strengthen recovery after process death.
- Geographic time-zone resolution currently targets Spain.
- Expand UI regression tests, accessibility checks and performance measurement.
- Prepare signed distribution and release delivery separately from debug validation.

### Engineering learnings

The project demonstrates end-to-end JVM development, API contract integration, reactive Android state management, secure session design, transactional business rules, cloud deployment, automated regression testing and incremental Git-based delivery. Its central design choice is to preserve maintainability and consistent responsibilities rather than minimize code or dependencies at the expense of correctness.

### Author

**Nilson Ochoa** — Independent personal software development project.

GitHub: [NilsonDevCode](https://github.com/NilsonDevCode)

---

## Español

SportMate es una plataforma deportiva independiente diseñada para conectar a ciudadanos y ayuntamientos mediante eventos deportivos, intereses compartidos y actividades de proximidad. Este repositorio contiene el **cliente Android nativo para ciudadanos**, desarrollado en Kotlin con Jetpack Compose y conectado a un backend propio en Java/Spring Boot.

Su objetivo es fomentar la actividad física, combatir el aislamiento social y facilitar el descubrimiento de oportunidades deportivas tanto en el municipio habitual como durante desplazamientos por España.

<details>
<summary><b>Contenido</b></summary>

- [Ecosistema del producto](#ecosistema-del-producto)
- [Funcionalidades principales](#funcionalidades-principales)
- [Arquitectura y decisiones técnicas](#arquitectura-y-decisiones-técnicas)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Seguridad e integridad de datos](#seguridad-e-integridad-de-datos)
- [Stack tecnológico](#stack-tecnológico)
- [Testing y calidad](#testing-y-calidad)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Estado del proyecto y evolución](#estado-del-proyecto-y-evolución)
- [Aprendizajes de ingeniería](#aprendizajes-de-ingeniería)
- [Autor](#autor)

</details>

### Ecosistema del producto

| Componente | Tecnología | Estado |
|---|---|---|
| Cliente Android ciudadano | Kotlin, Jetpack Compose, Material 3 | v1.0.0 — MVP implementado y validado |
| Backend centralizado | Java, Spring Boot, PostgreSQL, REST, OpenAPI | Implementado y desplegado |
| Cliente Desktop municipal | Kotlin, Compose Multiplatform | Planificado |

```mermaid
flowchart LR
    A[Android ciudadano] -->|HTTPS / REST / JWT| B[API Spring Boot]
    C[Desktop municipal - previsto] -.->|HTTPS / REST| B
    B --> D[(PostgreSQL)]
```

El backend centraliza la autorización, el control de plazas, las inscripciones y las reglas de negocio. Android no se conecta directamente a PostgreSQL. La administración municipal se separa deliberadamente del cliente ciudadano. Las reservas de instalaciones, los pagos y las transacciones comerciales quedan fuera del MVP actual.

### Funcionalidades principales

| Área | Funcionalidades |
|---|---|
| Autenticación | Registro e inicio de sesión con correo y contraseña, selección de residencia, restauración de sesión y renovación de tokens. |
| Inicio y exploración | Próximos eventos, actividades municipales y particulares, paginación, búsqueda y filtros por deporte, organizador, ubicación, fecha y disponibilidad. |
| Detalle | Descripción, organizador, ubicación, enlace a Google Maps, fecha, plazas y estado de inscripción. |
| Participación | Inscripción, cancelación de inscripción y reconfirmación de asistencia tras cambios relevantes. |
| Creación | Publicación de eventos particulares con deporte, ubicación, horario, capacidad y descripción. |
| Actividad | Eventos propios, inscripciones e historial; edición y cancelación de eventos propios cuando proceda. |
| Notificaciones | Bandeja interna, contador de pendientes, paginación, marcado individual y global como leído y acceso al evento relacionado. |
| Cuenta | Edición de datos personales y residencia, cambio de contraseña, eliminación de cuenta y cierre de sesión. |
| Apariencia | Temas claro y oscuro persistidos mediante Preferences DataStore. |

El catálogo cerrado incluye 69 deportes distribuidos en 13 categorías. Las ubicaciones se seleccionan desde el catálogo geográfico español del backend. Los cambios y cancelaciones de eventos se gestionan en el servidor, incluidas las notificaciones a inscritos y la reconfirmación cuando corresponda.

### Arquitectura y decisiones técnicas

La aplicación sigue **Clean Architecture y MVVM**, con un único módulo Gradle de aplicación organizado por capas y funcionalidades, sin introducir una modularización física prematura.

```mermaid
flowchart TD
    UI[Pantallas y componentes Compose] --> VM[ViewModels / UiState]
    VM --> UC[Casos de uso]
    UC --> RI[Interfaces de repositorio]
    RI -. implementadas por .-> R[Repositorios de datos]
    R --> API[Retrofit / OkHttp]
    R --> DS[DataStore / almacenamiento seguro]
    API --> SERVER[API REST Spring Boot]
```

- **Presentación:** state hoisting, composables reutilizables, observación del estado consciente del ciclo de vida y UiState por pantalla.
- **Dominio:** modelos de negocio, contratos de repositorio y casos de uso independientes de la UI Android y los DTO de red.
- **Datos:** servicios Retrofit, DTO con Kotlin Serialization, mappers, implementaciones de repositorio y almacenamiento local.
- **Inyección de dependencias:** Hilt y KSP, infraestructura de sesión compartida y contratos explícitos de repositorio.
- **Navegación:** Navigation 3 tipada, flujos autenticados y no autenticados, ViewModels asociados a las entradas de navegación.
- **Reactividad:** StateFlow, Flow, `combine`, `stateIn` y búsquedas que respetan la cancelación. Estados tipados de carga, contenido y error.
- **Concurrencia:** lecturas autenticadas ordinarias concurrentes, renovación coordinada de tokens y serialización de escrituras sensibles. No se repiten automáticamente mutaciones con resultados inciertos.
- **Consistencia:** backend como fuente de verdad de eventos, plazas y notificaciones; DataStore como fuente de verdad de preferencias locales. Paginación con consolidación de duplicados y actualización de pantallas al regresar.
- **Zonas horarias:** edición en la zona del evento y creación según el catálogo español, contemplando Península y Canarias y rechazando horas ambiguas o inexistentes durante cambios estacionales.
- **Sistema de diseño:** Material 3, paletas propias clara y oscura, tipografías Manrope e Inter, recursos centralizados, componentes reutilizables y previews.

### Estructura del proyecto

La estructura de paquetes es la misma que se detalla en la [sección inglesa](#project-structure). Separa `core`, `data`, `domain`, `di` y `ui`, con funcionalidades independientes dentro de la presentación y formularios de eventos compartidos. Las pruebas se mantienen en `app/src/test` y `app/src/androidTest`.

### Seguridad e integridad de datos

- Comunicación exclusivamente mediante HTTPS, sin acceso directo a la base de datos ni claves privadas en el cliente.
- JWT RS256 emitidos por el backend, con rotación y revocación de refresh tokens.
- Tokens locales cifrados con AES-GCM y Android Keystore, persistidos mediante AtomicFile fuera de las copias de seguridad de Android.
- Comprobación de identidad y generación de sesión para evitar entregar respuestas de una cuenta anterior a una nueva sesión.
- Acceso móvil limitado a ciudadanos; autorización y aislamiento municipal aplicados en el servidor.
- Verificación de contraseña actual para cambio de contraseña y baja de cuenta; operaciones sensibles sin repetición automática.
- Control de capacidad e inscripciones en el backend, con revisión de eventos para cambios y reconfirmaciones.
- Tratamiento centralizado de errores de red, validaciones de formulario y gestión de reintentos.
- Configuración local, material de firma y credenciales excluidos del control de versiones.

### Stack tecnológico

| Área | Tecnologías |
|---|---|
| Lenguaje | Kotlin 2.4.21 |
| Interfaz | Jetpack Compose BOM 2026.02.01, Material 3 |
| Navegación | Navigation 3 1.2.2 |
| Estado y concurrencia | ViewModel, Lifecycle, Kotlin Coroutines 1.11.0, Flow, StateFlow |
| Inyección | Hilt 2.60.1, KSP |
| Red | Retrofit 3.0.0, OkHttp 4.12.0, Kotlin Serialization 1.9.0 |
| Preferencias | Preferences DataStore 1.2.1 |
| Almacenamiento seguro | Android Keystore, AES-GCM, AtomicFile |
| Construcción | Gradle Wrapper, Kotlin DSL, Android Gradle Plugin, catálogo de versiones |
| Testing | JUnit 4, kotlinx-coroutines-test, dobles de prueba, AndroidX Test, Compose UI Test |
| Integración backend | Java, Spring Boot, Spring Security, PostgreSQL, Flyway, OpenAPI |
| Infraestructura backend | Docker, Google Cloud Run, Neon PostgreSQL |

Las versiones corresponden a la configuración del proyecto, no necesariamente a las últimas publicadas.

### Testing y calidad

Validación registrada el 21 de diciembre de 2026 para Android `v1.0.0`:

| Comprobación | Resultado |
|---|---|
| Pruebas unitarias JVM Android | 181 superadas; 0 fallos, errores u omitidas |
| Pruebas instrumentadas | `connectedDebugAndroidTest` ejecutado correctamente en API 35 |
| Compilación debug | Correcta |
| Android lint | Correcto |
| Integración funcional end-to-end | Correcta en flujo de eventos y notificaciones con dos cuentas |
| Pruebas automatizadas backend (proyecto independiente) | 279 superadas en su hito de validación |

Las pruebas unitarias cubren escenarios de contratos de red, repositorios, autenticación, renovación de tokens, aislamiento de sesiones, formularios, operaciones sobre eventos, preferencias, notificaciones, paginación y zonas horarias. Las instrumentadas incluyen almacenamiento seguro de sesión y comportamiento de la interfaz de notificaciones.

Se ha comprobado manualmente un flujo real con dos cuentas ciudadanas: un usuario publica un evento, otro se inscribe, el organizador cancela el evento y el inscrito recibe una notificación interna que puede marcar como leída. Esta comprobación complementa las pruebas aisladas con la integración contra el backend desplegado.

La auditoría arquitectónica previa a v1.0.0 reforzó la inversión de dependencias, concurrencia de lecturas, aislamiento de sesión, tratamiento de cancelación de escrituras, reutilización de formularios, zonas horarias y pruebas de regresión. Las 460 pruebas acumuladas de Android y backend no representan una garantía de cobertura exhaustiva ni una certificación de seguridad.

### Instalación y ejecución

**Requisitos:** Android Studio compatible con la configuración del proyecto, JDK 25 utilizado durante el desarrollo, Android SDK 37 y dispositivo o emulador con API 24 o superior. La compilación Java tiene como objetivo la versión 17. Se utiliza el Gradle Wrapper incluido.

```bash
git clone https://github.com/NilsonDevCode/SportMate.git
cd SportMate
```

Abre el proyecto en Android Studio, configura la ruta local del SDK, sincroniza Gradle y ejecuta `app`. Es necesaria una conexión a Internet y un backend SportMate compatible en funcionamiento. La URL base de la API se configura en `app/src/main/res/values/network_config.xml`. No se necesita Firebase ni `google-services.json`.

Desde la raíz del proyecto en Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

Con un emulador o dispositivo conectado:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Utiliza cuentas de prueba y evita operaciones destructivas sobre datos compartidos reales. El APK debug se genera en `app/build/outputs/apk/debug/` y no se incluye en Git.

### Estado del proyecto y evolución

El MVP Android está implementado, validado y etiquetado como `v1.0.0`. El backend está desplegado y el siguiente componente principal es el cliente Desktop municipal. Las capturas y demostraciones se incorporarán a partir de esta versión, sin reutilizar imágenes de implementaciones anteriores.

Límites actuales y posibles ampliaciones:

- Notificaciones internas; los avisos push opcionales quedan como evolución futura.
- El marcado global como leído utiliza peticiones individuales y no es atómico.
- La protección frente a publicaciones de resultado incierto dura durante la vida del proceso; la idempotencia persistente en el servidor reforzaría la recuperación tras el cierre del proceso.
- Resolución de zonas horarias limitada actualmente al catálogo español.
- Ampliación de pruebas de interfaz, accesibilidad y medición de rendimiento.
- Preparación de distribución firmada y publicación de versiones, separadas de la validación debug.

### Aprendizajes de ingeniería

El proyecto refleja desarrollo end-to-end en el ecosistema JVM, integración mediante contratos API, gestión reactiva del estado Android, seguridad de sesiones, reglas de negocio transaccionales, despliegue cloud, pruebas automatizadas de regresión y entrega incremental con Git. La prioridad es la coherencia arquitectónica y la mantenibilidad, sin reducir código o dependencias a costa de la fiabilidad.

### Autor

**Nilson Ochoa** — Proyecto personal e independiente de desarrollo de software.

GitHub: [NilsonDevCode](https://github.com/NilsonDevCode)
