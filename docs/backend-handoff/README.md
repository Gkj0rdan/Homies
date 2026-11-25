# Homies — Complete Backend Requirements & API Handoff

## 1. Executive Overview

**Homies** is a men's mental health, peer-support, and expert-chat community application. It was originally built in React Native (`/Users/gokulkrishnan/Documents/homies_app-main`) and has been migrated to a native Android application in Kotlin and Jetpack Compose (`/Users/gokulkrishnan/AndroidStudioProjects/Homies`).

Because the original backend (`https://api.homies.support/api/` and Socket.IO at `https://api.homies.support`) is unavailable, the Android app currently ships with an offline demo layer (`OfflineAwareApiService` / `FakeHomiesApiService` / `DemoModeConfig`). **This handoff package reverse-engineers every REST contract, Socket.IO event, data entity, authentication rule, and business flow required to build a production backend from scratch that works with the existing Android client.**

## 2. Scope & Evidence Hierarchy

- **Scope**: Documentation and contract extraction only. No backend code is implemented and no Android code is modified.
- **Evidence Hierarchy**:
  1. Native Android network contracts, DTOs, ViewModels, and UI consumers (`HomiesApiService.kt`, `*Models.kt`, `SocketManager.kt`, `AuthInterceptor.kt`, `TokenManager.kt`, `*Screens.kt`).
  2. Original React Native services, Redux actions, and screens (`src/services/*.ts`, `src/redux/actions/authActions.ts`, `src/screens/**/*.tsx`).
  3. Offline demo implementation (`FakeHomiesApiService.kt`, `HomiesParityUnitTest.kt`) — treated strictly as demonstration behavior (`DEMO-ONLY`), **not** proof of original server internals.
- **Classification Tags Used Throughout This Package**:
  - `CONFIRMED-IN-CODE`: Directly observed in the native Android or React Native source.
  - `INFERRED-FROM-REFERENCE`: Derived from React Native behavior or client-side fallbacks.
  - `DEMO-ONLY`: Exists only in `FakeHomiesApiService` / `SocketManager` offline simulation.
  - `PROPOSED`: Recommended backend design decision not established by client code.
  - `UNRESOLVED`: Cannot be determined reliably from client code; requires project-owner decision.

## 3. Deliverable Index

| Document | Purpose |
|---|---|
| [README.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/README.md) | Executive overview, evidence rules, and reading guide |
| [BACKEND_REQUIREMENTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/BACKEND_REQUIREMENTS.md) | Feature-by-feature backend responsibilities, business rules, and classification (A/B/C/D) |
| [API_CONTRACTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/API_CONTRACTS.md) | Exhaustive specification of all 19 REST endpoints, envelopes, parameters, errors, and RN discrepancies |
| [DATA_DICTIONARY.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/DATA_DICTIONARY.md) | Persistence & ownership matrix, entity fields, proposed logical ER model, and media storage |
| [AUTH_AND_VERIFICATION.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/AUTH_AND_VERIFICATION.md) | Google Sign-In, JWT bearer auth, `evaluateAuthRoute`, onboarding, and face verification pipeline |
| [SOCKET_EVENTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/SOCKET_EVENTS.md) | Complete Socket.IO event contract (`join_chat`, `leave_room`, `send_message`, `receive_message`, `message:new`, `chat:update`, `status_change`) & sequence diagrams |
| [FEATURE_API_TRACEABILITY.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/FEATURE_API_TRACEABILITY.md) | Bidirectional Screen ↔ Backend traceability and user-input persistence trace |
| [BACKEND_IMPLEMENTATION_CHECKLIST.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/BACKEND_IMPLEMENTATION_CHECKLIST.md) | Implementation order, acceptance criteria, and verification test matrix |
| [OPEN_QUESTIONS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/OPEN_QUESTIONS.md) | Unresolved contracts, Android vs. RN mismatches, and security/product decisions |
| [openapi.yaml](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/openapi.yaml) | OpenAPI 3.0.3 specification for all 19 REST endpoints |
| `examples/` | Representative JSON fixtures for REST requests/responses and Socket.IO payloads |

## 4. Key Configuration & Integration Points

- **REST Base URL** (`CONFIRMED-IN-CODE`, `NetworkModule.kt:23`, `src/services/api.ts:5`): `https://api.homies.support/api/`
- **Socket.IO URL** (`CONFIRMED-IN-CODE`, `SocketManager.kt:32`, `src/services/socketService.ts:4`): `https://api.homies.support` (WebSocket transport, `auth: { token }`)
- **HTTP Timeouts** (`CONFIRMED-IN-CODE`, `NetworkModule.kt:38-40`): Connect `60s`, Read `120s`, Write `120s` (specifically accommodating `/verification/image` and `/upload/multiple`).
- **Google OAuth Client Configuration** (`CONFIRMED-IN-CODE`, `GoogleAuthHelper.kt:12-13`): Uses `<GOOGLE_WEB_CLIENT_ID>` via Android Credential Manager (`GetGoogleIdOption`).
- **Offline Demo Toggle** (`DEMO-ONLY`, `FakeHomiesApiService.kt`): `DemoModeConfig.isOfflineDemoEnabled` defaults to `BuildConfig.DEBUG`. Release builds (`BuildConfig.DEBUG == false`) hit `https://api.homies.support/api/` directly.

## 5. How the Backend Developer Should Use This Handoff

1. Start with **[BACKEND_REQUIREMENTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/BACKEND_REQUIREMENTS.md)** and **[OPEN_QUESTIONS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/OPEN_QUESTIONS.md)** to align on unresolved contract discrepancies before writing controllers.
2. Implement **[AUTH_AND_VERIFICATION.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/AUTH_AND_VERIFICATION.md)** first so Android can authenticate and pass `evaluateAuthRoute`.
3. Build REST modules strictly to **[API_CONTRACTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/API_CONTRACTS.md)** and **[openapi.yaml](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/openapi.yaml)**, paying close attention to exact JSON field names and pagination keys expected by Android's Gson models.
4. Implement the Socket.IO gateway per **[SOCKET_EVENTS.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/SOCKET_EVENTS.md)** with exact event names and payload shapes.
5. Validate every endpoint and event against **[BACKEND_IMPLEMENTATION_CHECKLIST.md](file:///Users/gokulkrishnan/AndroidStudioProjects/Homies/docs/backend-handoff/BACKEND_IMPLEMENTATION_CHECKLIST.md)** and the JSON fixtures in `examples/`.
