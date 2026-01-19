# ADR 0001: MVVM Architecture Pattern

**Date:** 2025-12-21
**Status:** Accepted

## Context

FitLife requires a scalable, maintainable architecture that separates concerns and enables testability. The app will handle user authentication, workout routines, exercises, and real-time data synchronization with Firebase. We need an architecture that:

- Clearly separates UI logic from business logic and data operations
- Supports reactive data flows for real-time updates
- Enables comprehensive unit testing
- Integrates well with Jetpack Compose and modern Android development
- Scales as features are added

## Decision

We will adopt the **MVVM (Model-View-ViewModel) pattern with Clean Architecture principles**, structured as follows:

### Layers

**1. UI Layer (View)**

- Jetpack Compose composables
- Observes ViewModel state via StateFlow/SharedFlow
- Handles user interactions and delegates to ViewModel
- Contains only UI logic (no business logic)

**2. ViewModel Layer**

- Holds UI state using StateFlow
- Emits one-time events using SharedFlow
- Orchestrates use cases
- Transforms domain data to UI-friendly format
- Survives configuration changes
- Annotated with `@HiltViewModel` for dependency injection

**3. Domain Layer (Business Logic)**

- Use cases: single-responsibility classes for business operations
- Domain models: pure Kotlin data classes
- Repository interfaces: contracts for data access
- No Android framework dependencies

**4. Data Layer**

- Repository implementations
- Data sources (Firebase Auth, Firestore)
- Data models with Firebase annotations
- Maps between domain models and data models

### Package Structure

```
com.aayushKumarDev.fitlife/
├── ui/                     # View Layer
│   ├── screens/           # Composable screens
│   ├── components/        # Reusable UI components
│   ├── navigation/        # Navigation graph
│   ├── state/            # UI state classes
│   └── theme/            # Material3 theming
├── domain/                # Domain Layer
│   ├── model/            # Domain models
│   ├── usecase/          # Business logic
│   └── repository/       # Repository interfaces
├── data/                  # Data Layer
│   ├── model/            # Data models
│   ├── repository/       # Repository implementations
│   └── remote/           # Remote data sources
└── di/                    # Dependency Injection
```

### Data Flow

```
User Interaction → Composable → ViewModel → Use Case → Repository → Data Source
                                    ↓
                                StateFlow
                                    ↓
                                Composable
```

## Consequences

### Positive

- **Testability:** Each layer can be tested independently with mocks
- **Separation of Concerns:** Clear boundaries between UI, business logic, and data
- **Reactive UI:** StateFlow automatically updates UI when data changes
- **Scalability:** Easy to add new features without affecting existing code
- **Type Safety:** Compile-time checking with Kotlin
- **Hilt Integration:** ViewModels automatically get dependencies injected
- **Configuration Change Resilience:** ViewModels survive rotations

### Negative

- **Initial Complexity:** More files and classes for simple operations
- **Learning Curve:** Team must understand Flow, coroutines, and MVVM
- **Boilerplate:** Repository + Use Case + ViewModel for each feature
- **Abstraction Overhead:** More indirection between layers

### Mitigation Strategies

- Create template files early (AuthRepositoryImpl, LoginViewModel) that others can follow
- Document patterns in ARCHITECTURE.md
- Use code generation where applicable (Hilt annotations)
- Start with one complete feature (Authentication) as a reference implementation

## Alternatives Considered

### 1. MVI (Model-View-Intent)

- **Pros:** Unidirectional data flow, immutable state
- **Cons:** More complex state management, steeper learning curve
- **Why Not:** MVVM provides sufficient structure for FitLife's complexity

### 2. MVP (Model-View-Presenter)

- **Pros:** Simpler than MVVM, good testability
- **Cons:** Doesn't integrate well with Jetpack Compose, tight coupling between View and Presenter
- **Why Not:** Deprecated pattern in modern Android development

### 3. No Architecture (Activity/Fragment-centric)

- **Pros:** Fastest initial development
- **Cons:** Unmaintainable, untestable, tight coupling
- **Why Not:** Not production-ready, fails all quality requirements

## References

- [Android App Architecture Guide](https://developer.android.com/topic/architecture)
- [Guide to app architecture - ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Jetpack Compose State Management](https://developer.android.com/jetpack/compose/state)
