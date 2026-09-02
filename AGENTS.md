# AGENTS.md — RDC État Civil

## 1. Project Overview

**RDC État Civil** is a Kotlin Multiplatform application for the digital management of civil
registration in the Democratic Republic of Congo (DRC).

The application is designed for civil registry offices and field agents, including environments with
unreliable or intermittent internet connectivity.

The system manages the lifecycle of civil-status information, including:

* Persons and identities
* Parent-child relationships and filiation
* Birth certificates
* Marriage-related records and reports
* Death-related records and reports
* Administrative territorial hierarchy
* Statistical dashboards and reporting
* Local offline data
* Synchronization with a central server

The application currently targets:

* Android
* Desktop JVM

The project must remain compatible with Kotlin Multiplatform and Compose Multiplatform.

---

# 2. Core Engineering Principles

When working on this repository, always prioritize:

1. Correctness of civil-status data
2. Data integrity
3. Offline-first behavior
4. Reliable synchronization
5. Clear separation of concerns
6. Kotlin Multiplatform compatibility
7. Minimal and incremental changes
8. Existing project conventions
9. Maintainability over clever abstractions
10. Backward compatibility with persisted data whenever applicable

Do not perform large architectural refactors unless explicitly requested.

Prefer the smallest change that correctly solves the requested problem.

---

# 3. Technology Stack

The main technologies are:

* Kotlin Multiplatform
* Compose Multiplatform
* Kotlin Coroutines
* Flow / StateFlow
* Room KMP
* Ktor Client
* Koin
* Kotlinx Serialization
* Paging 3
* DataStore
* JWT authentication

Do not introduce alternative frameworks or libraries when the existing stack already provides the
required functionality.

Examples:

Do not introduce Retrofit instead of Ktor.

Do not introduce another dependency injection framework instead of Koin.

Do not introduce another database abstraction instead of Room.

Do not introduce another serialization framework instead of Kotlinx Serialization.

Any new dependency must have a clear technical justification.

---

# 4. Architecture

The project follows:

**Clean Architecture + MVVM**

The primary shared implementation lives in `commonMain`.

Conceptually, dependencies must flow toward the domain layer.

```text
UI
 ↓
Use Cases
 ↓
Repository contracts
 ↑
Repository implementations
 ↑
Local / Remote data sources
```

The domain layer must not depend on UI, Room, Ktor, or platform-specific implementations.

---

# 5. Project Structure

Follow the existing repository structure before creating new packages.

The conceptual structure is:

```text
commonMain/
├── domain/
│   ├── model/
│   ├── repository/
│   └── use_case/
│
├── data/
│   ├── local/
│   ├── remote/
│   └── repositoryImp/
│
└── ui/
    ├── ...
    └── viewmodel/
```

Do not reorganize existing packages simply to make them match this document.

The repository itself is the source of truth for exact package names and structure.

---

# 6. Domain Layer

The domain layer contains business rules.

Typical domain objects include concepts such as:

* Personne
* CertificatNaissance
* Civil-status records
* Administrative territories
* Parent relationships
* Reports

Domain models must remain independent from:

* Room
* Ktor
* Compose
* Android APIs
* Desktop/JVM APIs
* serialization implementation details where avoidable

Repository interfaces belong in the domain layer.

Use cases should represent meaningful business operations.

Examples:

```text
LoginUseCase
CreatePersonUseCase
CreateBirthCertificateUseCase
GetPersonsUseCase
GenerateGlobalReportUseCase
SyncCivilStatusDataUseCase
```

Do not create a use case merely to wrap a trivial getter unless the existing architecture already
follows that convention.

Business rules should not be implemented directly inside Composables.

---

# 7. Data Layer

The data layer implements domain repository contracts.

It is responsible for:

* Room persistence
* Ktor API communication
* DTO mapping
* Entity mapping
* synchronization
* local/remote coordination

Repository implementations should coordinate data sources without leaking infrastructure models into
the domain or UI layers.

Keep mapping explicit when it improves correctness.

Typical mappings may include:

```text
Room Entity
    ↓
Domain Model
    ↑
Remote DTO
```

Avoid passing Room entities or network DTOs directly to UI code.

---

# 8. Offline-First Is a Hard Requirement

The application is designed for regions where internet connectivity may be unreliable.

Offline support is therefore not an optional optimization.

For operations that are intended to work offline, the local Room database is the operational source
available to the UI.

The normal flow should generally be:

```text
User action
    ↓
Validation
    ↓
Local Room transaction
    ↓
UI observes local state
    ↓
Synchronization when connectivity/server availability permits
    ↓
Central server
```

Do not design ordinary field operations so that they require an immediate successful HTTP request
unless the business rule explicitly requires online validation.

Network failure must not automatically imply loss of locally entered civil-status information.

---

# 9. Synchronization

Synchronization is a critical subsystem.

Any modification affecting synchronized entities must be reviewed for:

* local identifiers
* remote identifiers
* creation offline
* updates offline
* deletion strategy
* synchronization state
* retries
* duplicate prevention
* ordering
* conflicts
* idempotency
* server rejection
* partial synchronization failures

Never assume that local and remote data are always synchronized.

Never assume network availability.

Never silently overwrite important civil-status data during conflict resolution.

When modifying synchronization logic, first inspect the existing synchronization implementation and
preserve its conventions unless the requested task requires changing them.

Synchronization operations should be idempotent whenever possible.

---

# 10. Data Integrity

Civil-status information is sensitive administrative data.

Correctness is more important than implementation convenience.

Before changing models such as `Personne` or civil-status certificates, inspect their relationships
and usages.

For example, a person may participate in relationships involving:

```text
Personne
 ├── pereId
 ├── mereId
 ├── birth records
 ├── marriage records
 └── death information
```

Do not casually delete, regenerate, or replace identifiers used by relationships.

Changes to identity or filiation logic must consider existing historical records.

Avoid destructive database operations unless explicitly requested and technically justified.

---

# 11. Administrative Geography

The application models the administrative hierarchy used by the project.

Current conceptual hierarchy:

```text
Province
   ↓
Entité
   ↓
Commune
   ↓
Quartier / Village
```

Preserve referential integrity between geographic levels.

Do not flatten this hierarchy for UI convenience.

Filtering and statistics should use stable identifiers rather than display names whenever possible.

Do not hardcode territorial names into business logic unless explicitly required.

---

# 12. Room KMP

Room is the local database technology.

When modifying database entities:

1. Inspect the current database version.
2. Inspect existing migrations.
3. Determine whether the schema actually changes.
4. Add the appropriate migration when required.
5. Preserve existing user data.
6. Update mappings and DAO queries affected by the change.
7. Verify synchronization implications.

Never use destructive migration as a shortcut unless explicitly requested.

Never change an existing persisted column's meaning without evaluating migration consequences.

Prefer Room transactions when multiple writes must succeed atomically.

---

# 13. Ktor Networking

Ktor is the only standard HTTP client for this project.

Remote calls should:

* use typed DTOs
* use Kotlinx Serialization
* expose meaningful errors
* avoid leaking raw HTTP concerns into the UI
* integrate correctly with repository and synchronization logic

Do not call Ktor directly from Composables.

Do not call Ktor directly from domain models.

Authentication headers and JWT handling should remain centralized according to the existing
networking implementation.

---

# 14. Authentication and Security

Authentication uses JWT.

Local preferences/authentication state use DataStore according to the existing implementation.

Never:

* hardcode credentials
* hardcode JWT tokens
* log authentication tokens
* commit secrets
* expose sensitive authentication data to UI unnecessarily

Do not store secrets in plain source files.

Be careful when adding logs around HTTP requests.

Sensitive identity and civil-status data should not be dumped into logs.

---

# 15. Dependency Injection

Use Koin for dependency injection.

Prefer constructor injection.

Dependencies should normally follow:

```text
DataSource
    ↓
Repository Implementation
    ↓
Use Case
    ↓
ViewModel
```

Do not manually construct repositories, databases, API clients, or use cases inside Composables.

Before adding a new Koin module, inspect whether the dependency logically belongs in an existing
module.

---

# 16. MVVM and State Management

ViewModels manage screen state and user actions.

Prefer:

* immutable UI state
* StateFlow
* Flow
* coroutines
* explicit UI events/actions

Typical direction:

```text
Composable
    ↓ event
ViewModel
    ↓
Use Case
    ↓
Repository

Repository
    ↓ Flow/result
ViewModel
    ↓ StateFlow
Composable
```

Composables should primarily:

* render state
* emit user actions
* handle presentation concerns

They should not contain database, synchronization, or networking business logic.

---

# 17. Compose Multiplatform

UI code should remain multiplatform whenever practical.

Shared screens belong in shared code when they do not require platform-specific APIs.

Avoid using Android-only APIs inside `commonMain`.

When platform-specific behavior is genuinely required, use the project's existing multiplatform
mechanism rather than polluting shared code with platform assumptions.

The application must remain usable on:

* Android
* Desktop JVM

---

# 18. Android and Desktop UX

Do not assume that Android and Desktop require identical layouts.

Reuse business logic and components where practical while adapting interaction patterns to the
target platform.

Android should prioritize:

* touch interaction
* smaller screens
* mobile navigation
* responsive layouts

Desktop should prioritize:

* mouse/keyboard interaction
* larger information density
* larger windows
* appropriate dialogs/forms
* desktop-friendly navigation

Avoid duplicating entire features solely because the layout differs.

---

# 19. Paging

Paging 3 is used for potentially large datasets such as:

* Persons
* Birth certificates
* Civil-status records

Do not replace paginated data flows with loading entire tables into memory.

Filtering/search behavior should remain compatible with pagination whenever possible.

Database queries should be designed with large datasets in mind.

---

# 20. Error Handling

Errors must be handled explicitly.

Distinguish when useful between:

* validation errors
* local database errors
* authentication errors
* network errors
* server errors
* synchronization errors
* conflict errors

Do not swallow exceptions silently.

Do not expose raw technical exceptions directly to end users.

User-facing error messages should be understandable and written in French unless the existing screen
uses another localization mechanism.

---

# 21. User Interface Language

The application's user-facing interface is primarily **French**.

New user-visible strings should therefore be written in correct French unless localization resources
or project requirements indicate otherwise.

Technical code identifiers should follow the conventions already used by the repository.

Do not translate existing domain class names merely for stylistic consistency.

---

# 22. Reporting and Statistics

Reports and dashboards may aggregate civil-status information by administrative geography.

When modifying statistics:

* verify the filtering scope
* verify administrative hierarchy
* avoid double counting
* respect deleted/inactive records according to existing business rules
* distinguish local-only data from centrally synchronized data when relevant

Never invent missing statistics.

Aggregation logic belongs outside Composables.

---

# 23. Coroutines and Flow

Use structured concurrency.

Prefer:

* suspend functions for one-shot asynchronous operations
* Flow for observable streams
* StateFlow for ViewModel UI state

Avoid:

* GlobalScope
* unmanaged CoroutineScopes
* blocking calls in shared/UI code
* unnecessary nested coroutine launches

Use appropriate dispatchers according to existing project conventions.

---

# 24. Naming and Code Style

Follow existing Kotlin conventions and repository naming.

Prefer:

* clear names
* small focused functions
* immutable data
* explicit business intent

Avoid unnecessary abstractions.

Do not create interfaces, managers, wrappers, helpers, or use cases solely because they might
theoretically be useful later.

Do not rename existing public classes or packages unless required by the task.

---

# 25. Minimal-Refactor Policy

This repository follows an incremental development strategy.

When implementing a feature or fixing a bug:

1. Understand the existing implementation.
2. Identify the root cause or required extension.
3. Modify the smallest reasonable surface.
4. Preserve unrelated behavior.
5. Avoid opportunistic refactoring.
6. Validate affected flows.

A feature request is not permission to redesign the project.

If architectural debt is discovered, mention it separately rather than silently refactoring
unrelated code.

---

# 26. Before Coding

For non-trivial tasks, inspect the relevant implementation before editing.

At minimum, inspect as applicable:

* domain model
* repository interface
* repository implementation
* Room entity
* DAO
* DTO/API service
* mapper
* use case
* ViewModel
* UI
* Koin configuration
* synchronization code
* database migrations

Do not infer architecture solely from filenames.

Search for usages before modifying shared models or APIs.

---

# 27. Planning Requests

When the user explicitly asks to:

* analyze
* audit
* investigate
* verify
* propose a plan
* explain how to implement

do **not** start coding unless explicitly requested.

Instead:

1. Inspect the repository.
2. Explain the current behavior.
3. Identify affected files/components.
4. Identify risks.
5. Propose an implementation plan.
6. Mention migration/synchronization implications.
7. Wait for implementation approval when the request is explicitly plan-only.

---

# 28. Implementation Requests

When explicitly asked to implement a feature:

1. Read this `AGENTS.md`.
2. Inspect existing related code.
3. Identify the smallest coherent implementation.
4. Implement through the correct architecture layers.
5. Update DI if necessary.
6. Update Room schema/migrations if necessary.
7. Update synchronization if necessary.
8. Add or update tests where meaningful.
9. Run relevant checks.
10. Report what changed.

Do not stop after modifying only the UI if the feature requires domain/data changes.

---

# 29. Validation

After code changes, run the most relevant checks available in the repository.

At minimum, prefer appropriate combinations of:

```text
compile
tests
lint/static checks
database schema validation
```

Use the actual Gradle tasks available in the project rather than assuming task names.

For KMP changes, verify that shared code does not break the supported targets.

Do not claim that a build or test passed unless it was actually executed successfully.

If validation cannot be run, explicitly state that.

---

# 30. Database Change Checklist

Whenever a Room entity changes, verify:

```text
[ ] Does the Room schema change?
[ ] Does the database version need incrementing?
[ ] Is a migration required?
[ ] Can existing records be preserved?
[ ] Are DAO queries still valid?
[ ] Are domain/entity mappings updated?
[ ] Are remote DTO mappings affected?
[ ] Is synchronization affected?
[ ] Are indexes/foreign keys affected?
```

---

# 31. Synchronization Change Checklist

Whenever synchronized data changes, verify:

```text
[ ] Can the record be created offline?
[ ] Can it be updated offline?
[ ] What identifies the record locally?
[ ] What identifies it remotely?
[ ] Can the operation be retried safely?
[ ] Can retries create duplicates?
[ ] What happens if the server rejects it?
[ ] What happens if another device modified it?
[ ] Is deletion handled correctly?
[ ] Does synchronization preserve relationships?
```

---

# 32. Civil-Status Change Checklist

For changes involving persons, births, marriages, deaths, or filiation:

```text
[ ] Are existing relationships preserved?
[ ] Are identifiers stable?
[ ] Is historical information preserved?
[ ] Is geographic attribution correct?
[ ] Does the change work offline?
[ ] Does synchronization preserve the change?
[ ] Could this create duplicate persons/acts?
[ ] Are reports/statistics affected?
```

---

# 33. Prohibited Shortcuts

Do not:

* bypass Clean Architecture just to implement faster
* access Room directly from Composables
* call Ktor directly from Composables
* introduce Android APIs into commonMain
* replace existing technology without justification
* use destructive Room migrations as a shortcut
* hardcode tokens or credentials
* silently ignore synchronization failures
* load massive tables into memory instead of using appropriate queries/pagination
* duplicate domain logic in ViewModels and UI
* make unrelated refactors
* invent business rules
* invent API contracts
* invent database fields without checking existing models
* claim successful tests/builds that were not executed

---

# 34. Decision Priority

When multiple implementations are possible, choose in this order:

```text
1. Data correctness
2. Existing business rules
3. Offline reliability
4. Synchronization safety
5. Existing architecture consistency
6. Multiplatform compatibility
7. Simplicity
8. Performance
9. Developer convenience
```

For this project, preserving civil-status data is more important than reducing code by a few lines.

---

# 35. Codex Working Behavior

When receiving a task:

### Step 1 — Read

Read this file and any more specific `AGENTS.md` files applicable to the files being modified.

### Step 2 — Inspect

Inspect the existing implementation and related usages.

### Step 3 — Reason

Determine which layers are actually affected.

### Step 4 — Protect Data

Evaluate database, relationship, offline, and synchronization consequences.

### Step 5 — Implement

Make the smallest coherent change consistent with the architecture.

### Step 6 — Validate

Run relevant tests/build/static checks when possible.

### Step 7 — Report

Summarize:

* what was changed
* important files affected
* architectural decisions
* database/migration impact
* synchronization impact
* validation performed
* remaining risks or follow-up work

Keep the report concise and factual.

---

# 36. Final Rule

**Do not optimize for writing the most code. Optimize for making the smallest correct change that
preserves civil-status data, offline behavior, synchronization reliability, and the existing
architecture.**

When uncertain about a business rule that could affect administrative data integrity, do not guess.
Inspect the existing implementation first, and if the repository does not answer the question,
clearly surface the ambiguity before introducing irreversible behavior.

#Platform Targets and Multiplatform Rules

## Supported Platforms

This project targets **exclusively**:

* **Android**
* **Desktop JVM**

These are the only supported platforms.

Do **not**:

* add iOS support
* add Web/Wasm support
* add macOS native targets
* add Linux native targets
* introduce abstractions solely to prepare for hypothetical future platforms
* make architectural decisions based on unsupported targets

Unless explicitly requested in the future, always assume that **Android and Desktop JVM are the
complete platform scope of this project**.

The goal of Kotlin Multiplatform in this project is to maximize code sharing between Android and
Desktop JVM, not to support every Kotlin Multiplatform target.

---

# Shared Code

Business logic should live in `commonMain` whenever it can be shared between Android and Desktop.

This includes, when appropriate:

* domain models
* repository contracts
* use cases
* business rules
* validation
* ViewModels
* UI state
* synchronization logic
* DTOs
* serialization
* networking abstractions
* database abstractions
* shared Compose UI
* reporting logic

Avoid duplicating logic between Android and Desktop.

The preferred direction is:

```text
commonMain
    │
    ├── Domain
    ├── Data
    ├── ViewModels
    ├── Shared UI
    └── Platform abstraction
              │
              ├── androidMain → actual implementation
              └── desktopMain/jvmMain → actual implementation
```

---

# Platform-Specific Code — expect / actual

All behavior that genuinely differs between Android and Desktop JVM must be isolated behind Kotlin
Multiplatform platform abstractions.

Use Kotlin's:

```kotlin
expect
```

and:

```kotlin
actual
```

mechanism for platform-specific functionality when appropriate.

The shared contract belongs in `commonMain`.

Example:

```kotlin
// commonMain

expect class PlatformFileManager {
    suspend fun saveFile(
        fileName: String,
        content: ByteArray
    ): Boolean
}
```

Android provides its implementation:

```kotlin
// androidMain

actual class PlatformFileManager {
    actual suspend fun saveFile(
        fileName: String,
        content: ByteArray
    ): Boolean {
        // Android-specific implementation
    }
}
```

Desktop JVM provides its implementation:

```kotlin
// desktopMain or jvmMain

actual class PlatformFileManager {
    actual suspend fun saveFile(
        fileName: String,
        content: ByteArray
    ): Boolean {
        // Desktop JVM-specific implementation
    }
}
```

The exact source-set name must follow the existing Gradle configuration of the repository.

Do not rename or create source sets merely to match this document.

---

# When to Use expect / actual

Use platform-specific abstractions for functionality such as:

* file system access
* file picker
* PDF opening
* printing
* sharing/exporting files
* platform paths
* permissions
* Android Context-dependent operations
* desktop window operations
* operating-system integration
* platform-specific notifications
* platform-specific secure storage when necessary
* device information
* platform-specific connectivity behavior
* platform-specific database initialization when required

This list is illustrative, not exhaustive.

The rule is:

> If common code needs a capability whose implementation fundamentally depends on Android or Desktop
> JVM, expose a shared abstraction and provide the platform implementation through `expect/actual` or
> the project's existing equivalent abstraction.

---

# Do Not Leak Platform APIs Into commonMain

`commonMain` must not directly depend on:

* `android.content.Context`
* Android Activity APIs
* Android Intent APIs
* Android permission APIs
* Java Swing APIs
* AWT APIs
* Desktop-only file APIs
* other platform-specific APIs

For example, this is prohibited in shared business/UI logic:

```kotlin
fun export(context: android.content.Context) {
    // ...
}
```

Instead, expose the required capability through a shared abstraction.

---

# Platform Dependencies

A library that is needed only by Android must remain in the Android source set.

A library that is needed only by Desktop JVM must remain in the Desktop/JVM source set.

Do not add platform-specific dependencies to `commonMain`.

Before introducing a dependency into `commonMain`, verify that it actually supports the project's
shared KMP targets.

---

# Android UI

Android UI should follow **Material Design / Material 3** conventions where appropriate.

Prioritize:

* touch interaction
* mobile navigation
* smaller screens
* Android conventions
* responsive layouts

Android-specific UI behavior should remain in Android-specific code when it cannot be cleanly
shared.

---

# Desktop JVM UI

Desktop UI should be optimized for desktop usage rather than behaving like an enlarged Android
application.

Prioritize:

* mouse interaction
* keyboard interaction
* larger screens
* larger information density
* desktop navigation
* appropriate dialogs
* window resizing
* keyboard shortcuts where useful
* tables and data-heavy layouts where appropriate

Shared Compose components may still be reused.

Do not duplicate business logic simply because Android and Desktop use different presentation
patterns.

---

# Platform Decision Rule

Before writing platform-specific code, Codex must ask internally:

```text
Can this implementation be shared safely between Android and Desktop?
```

If yes:

```text
→ commonMain
```

If no:

```text
→ define the shared capability in commonMain
→ implement Android behavior in androidMain
→ implement Desktop JVM behavior in the project's JVM/Desktop source set
```

Do not use platform checks scattered throughout shared business logic when a proper platform
abstraction can solve the problem.

---

# Scope Protection

Codex must not over-engineer the project for theoretical multiplatform portability.

This application is a Kotlin Multiplatform application specifically because it shares code between:

```text
Android ↔ commonMain ↔ Desktop JVM
```

Supporting Android and Desktop well is more important than maintaining compatibility with
unsupported platforms.

Therefore:

**Do not sacrifice Android/Desktop simplicity or functionality to prepare for iOS, Web, or other
hypothetical targets.**
