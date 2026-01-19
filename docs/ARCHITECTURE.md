# FitLife Architecture Documentation

**Version:** 1.0
**Last Updated:** 2025-12-21
**Architecture Pattern:** MVVM + Clean Architecture

---

## Table of Contents

1. [Overview](#overview)
2. [Architecture Layers](#architecture-layers)
3. [Package Structure](#package-structure)
4. [Data Flow](#data-flow)
5. [Key Components](#key-components)
6. [Design Patterns](#design-patterns)
7. [Dependency Injection](#dependency-injection)
8. [Testing Strategy](#testing-strategy)
9. [Coding Standards](#coding-standards)

---

## Overview

FitLife follows **MVVM (Model-View-ViewModel) architecture** with **Clean Architecture principles**. This architecture provides:

- Clear separation of concerns
- High testability
- Scalability for future features
- Reactive UI with StateFlow
- Dependency injection with Hilt

### Architecture Principles

1. **Unidirectional Data Flow:** UI → ViewModel → Use Case → Repository → Data Source
2. **Single Responsibility:** Each class has one clear purpose
3. **Dependency Inversion:** High-level modules don't depend on low-level modules
4. **Abstraction:** Interfaces define contracts, implementations provide details
5. **Immutability:** State objects are immutable; new instances created for updates

---

## Architecture Layers

```
┌─────────────────────────────────────────────────────────────┐
│                       UI LAYER (Compose)                    │
│  - Composables (Screens, Components)                        │
│  - UI State (Loading, Success, Error)                       │
│  - Navigation (Routes, NavGraph)                            │
└─────────────────┬───────────────────────────────────────────┘
                  │ observes StateFlow
                  ↓
┌─────────────────────────────────────────────────────────────┐
│                    VIEWMODEL LAYER                          │
│  - Holds UI State (StateFlow)                               │
│  - Emits UI Events (SharedFlow)                             │
│  - Orchestrates Use Cases                                   │
│  - Transforms Domain → UI Models                            │
└─────────────────┬───────────────────────────────────────────┘
                  │ calls
                  ↓
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                            │
│  - Use Cases (Business Logic)                               │
│  - Domain Models (Pure Kotlin)                              │
│  - Repository Interfaces (Contracts)                        │
└─────────────────┬───────────────────────────────────────────┘
                  │ implements
                  ↓
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                             │
│  - Repository Implementations                               │
│  - Data Sources (Firebase, Local Cache)                     │
│  - Data Models (Firebase Annotations)                       │
└─────────────────────────────────────────────────────────────┘
```

---

## Package Structure

```
com.aayushKumarDev.fitlife/
│
├── FitLifeApplication.kt                # @HiltAndroidApp
├── MainActivity.kt                      # @AndroidEntryPoint
│
├── di/                                  # Dependency Injection
│   ├── AppModule.kt                     # App-level dependencies
│   ├── FirebaseModule.kt                # Firebase instances (@Singleton)
│   └── RepositoryModule.kt              # Repository bindings (@Binds)
│
├── data/                                # Data Layer
│   ├── model/                           # Data Models (Firebase DTOs)
│   │   ├── User.kt                      # User data model
│   │   ├── Routine.kt                   # Routine data model
│   │   ├── Exercise.kt                  # Exercise data model
│   │   └── ChecklistItem.kt             # Checklist item model
│   │
│   ├── repository/                      # Repository Implementations
│   │   ├── AuthRepository.kt            # Interface
│   │   ├── AuthRepositoryImpl.kt        # Firebase Auth implementation
│   │   ├── RoutineRepository.kt         # Interface
│   │   ├── RoutineRepositoryImpl.kt     # Firestore implementation
│   │   ├── ExerciseRepository.kt        # Interface
│   │   └── ExerciseRepositoryImpl.kt    # Firestore implementation
│   │
│   └── remote/                          # Remote Data Sources
│       ├── FirebaseAuthDataSource.kt    # Auth operations
│       └── FirestoreDataSource.kt       # Firestore operations (if needed)
│
├── domain/                              # Domain Layer (Business Logic)
│   ├── model/                           # Domain Models (Pure Kotlin)
│   │   └── Result.kt                    # Sealed class: Success, Error, Loading
│   │
│   └── usecase/                         # Use Cases (Single Responsibility)
│       ├── auth/
│       │   ├── SignInUseCase.kt         # Sign in business logic
│       │   ├── SignUpUseCase.kt         # Sign up business logic
│       │   └── SignOutUseCase.kt        # Sign out business logic
│       │
│       ├── routine/
│       │   ├── GetRoutinesUseCase.kt    # Fetch user routines
│       │   ├── CreateRoutineUseCase.kt  # Create routine
│       │   ├── UpdateRoutineUseCase.kt  # Update routine
│       │   └── DeleteRoutineUseCase.kt  # Delete routine
│       │
│       ├── exercise/
│       │   ├── GetExercisesUseCase.kt   # Fetch routine exercises
│       │   ├── CreateExerciseUseCase.kt # Create exercise
│       │   ├── MarkExerciseDoneUseCase.kt # Toggle done status
│       │   └── DeleteExerciseUseCase.kt # Delete exercise
│       │
│       └── checklist/
│           ├── GenerateChecklistUseCase.kt # Aggregate equipment
│           └── ShareChecklistSmsUseCase.kt # Share via SMS
│
├── ui/                                  # UI Layer (Presentation)
│   ├── navigation/
│   │   ├── Route.kt                     # Sealed class: all routes
│   │   ├── NavGraph.kt                  # NavHost setup
│   │   └── NavigationExtensions.kt      # Helper extensions
│   │
│   ├── theme/                           # Material3 Theming
│   │   ├── Color.kt                     # Color palette
│   │   ├── Theme.kt                     # Light/Dark themes
│   │   ├── Type.kt                      # Typography
│   │   └── Shape.kt                     # Shapes
│   │
│   ├── components/                      # Reusable Composables
│   │   ├── FitLifeButton.kt             # Custom button
│   │   ├── FitLifeTextField.kt          # Custom text field
│   │   ├── FitLifeTopBar.kt             # Top app bar
│   │   ├── LoadingScreen.kt             # Loading indicator
│   │   ├── ErrorScreen.kt               # Error display
│   │   └── SwipeableCard.kt             # Swipe gesture component
│   │
│   ├── screens/                         # Screen Composables
│   │   ├── auth/
│   │   │   ├── LoginScreen.kt           # Login UI
│   │   │   ├── LoginViewModel.kt        # @HiltViewModel
│   │   │   ├── RegisterScreen.kt        # Register UI
│   │   │   └── RegisterViewModel.kt     # @HiltViewModel
│   │   │
│   │   ├── routines/
│   │   │   ├── RoutineListScreen.kt     # List of routines
│   │   │   ├── RoutineListViewModel.kt  # @HiltViewModel
│   │   │   ├── RoutineDetailScreen.kt   # Routine details
│   │   │   ├── RoutineDetailViewModel.kt
│   │   │   ├── AddRoutineScreen.kt      # Create routine
│   │   │   └── EditRoutineScreen.kt     # Edit routine
│   │   │
│   │   ├── exercises/
│   │   │   ├── ExerciseListScreen.kt    # List of exercises
│   │   │   ├── ExerciseListViewModel.kt
│   │   │   ├── AddExerciseScreen.kt     # Create exercise
│   │   │   └── ExerciseDetailScreen.kt  # Exercise details
│   │   │
│   │   └── checklist/
│   │       ├── ChecklistScreen.kt       # Equipment checklist
│   │       └── ChecklistViewModel.kt
│   │
│   └── state/                           # UI State Classes
│       ├── UiState.kt                   # Sealed: Idle, Loading, Success, Error
│       └── UiEvent.kt                   # Sealed: ShowSnackbar, Navigate, etc.
│
└── util/                                # Utilities
    ├── Constants.kt                     # App constants (Firestore collections, etc.)
    ├── DateFormatter.kt                 # Date/time formatting
    └── PermissionHandler.kt             # Permission utilities
```

---

## Data Flow

### User Action Flow

```
1. User clicks "Login" button
   ↓
2. LoginScreen calls viewModel.signIn(email, password)
   ↓
3. LoginViewModel updates state to Loading
   ↓
4. LoginViewModel calls SignInUseCase
   ↓
5. SignInUseCase validates input
   ↓
6. SignInUseCase calls AuthRepository.signIn()
   ↓
7. AuthRepositoryImpl calls Firebase Authentication
   ↓
8. Firebase returns success/error
   ↓
9. Repository maps to Result<FirebaseUser>
   ↓
10. Use case returns Result to ViewModel
   ↓
11. ViewModel updates UiState (Success or Error)
   ↓
12. LoginScreen observes StateFlow and recomposes
   ↓
13. UI shows success (navigate) or error message
```

### Real-Time Data Flow (Firestore Listeners)

```
1. RoutineListViewModel initialized
   ↓
2. ViewModel calls GetRoutinesUseCase
   ↓
3. Use case calls RoutineRepository.getRoutines(userId)
   ↓
4. Repository sets up Firestore snapshot listener
   ↓
5. Firestore emits Flow<List<Routine>>
   ↓
6. ViewModel collects Flow and updates UiState
   ↓
7. RoutineListScreen observes StateFlow
   ↓
8. LazyColumn recomposes with new routines
   ↓
9. (Firebase change detected)
   ↓
10. Firestore emits updated list automatically
   ↓
11. UI updates in real-time
```

---

## Key Components

### 1. Result Sealed Class

Represents the outcome of asynchronous operations.

```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
```

**Usage:**

```kotlin
suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
    return try {
        val user = auth.signInWithEmailAndPassword(email, password).await()
        Result.Success(user.user!!)
    } catch (e: Exception) {
        Result.Error(e)
    }
}
```

### 2. UiState Sealed Class

Represents UI state for screens.

```kotlin
sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```

**Usage:**

```kotlin
private val _uiState = MutableStateFlow<UiState<List<Routine>>>(UiState.Idle)
val uiState: StateFlow<UiState<List<Routine>>> = _uiState.asStateFlow()
```

### 3. UiEvent Sealed Class

Represents one-time events (navigation, toasts).

```kotlin
sealed class UiEvent {
    data class ShowSnackbar(val message: String) : UiEvent()
    data class Navigate(val route: String) : UiEvent()
    object NavigateBack : UiEvent()
}
```

**Usage:**

```kotlin
private val _uiEvent = MutableSharedFlow<UiEvent>()
val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

// Emit event
_uiEvent.emit(UiEvent.Navigate(Route.Home.route))
```

### 4. Repository Pattern

**Interface (Domain Layer):**

```kotlin
interface AuthRepository {
    val currentUser: Flow<FirebaseUser?>
    suspend fun signIn(email: String, password: String): Result<FirebaseUser>
    suspend fun signUp(email: String, password: String, name: String): Result<FirebaseUser>
    suspend fun signOut(): Result<Unit>
}
```

**Implementation (Data Layer):**

```kotlin
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        // Implementation with Firebase
    }
}
```

### 5. Use Case Pattern

Each use case has a single responsibility.

```kotlin
class SignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        // Input validation
        if (email.isBlank() || password.isBlank()) {
            return Result.Error(Exception("Email and password cannot be empty"))
        }

        // Delegate to repository
        return when (val result = repository.signIn(email, password)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> result
            is Result.Loading -> Result.Loading
        }
    }
}
```

### 6. ViewModel Pattern

```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val uiState: StateFlow<UiState<Unit>> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            when (val result = signInUseCase(email, password)) {
                is Result.Success -> {
                    _uiState.value = UiState.Success(Unit)
                    _uiEvent.emit(UiEvent.Navigate(Route.Home.route))
                }
                is Result.Error -> {
                    _uiState.value = UiState.Error(result.exception.message ?: "Sign in failed")
                }
                is Result.Loading -> {}
            }
        }
    }
}
```

### 7. Composable Screen Pattern

```kotlin
@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.Navigate -> onNavigateToHome()
                else -> {}
            }
        }
    }

    when (val state = uiState) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Success -> { /* Handled by navigation */ }
        is UiState.Error -> ErrorMessage(state.message)
        is UiState.Idle -> LoginForm(
            onSignIn = { email, password -> viewModel.signIn(email, password) },
            onNavigateToRegister = onNavigateToRegister
        )
    }
}
```

---

## Design Patterns

### 1. Repository Pattern

- Abstracts data sources (Firebase, local cache)
- Provides clean API for ViewModels/Use Cases
- Enables testing with mock implementations

### 2. Observer Pattern

- StateFlow for reactive UI state
- SharedFlow for one-time events
- Firestore snapshot listeners for real-time updates

### 3. Dependency Injection (Hilt)

- Constructor injection for all dependencies
- Singleton scope for repositories and Firebase instances
- ViewModel scope for ViewModels

### 4. Single Responsibility Principle

- Each use case handles one business operation
- Each ViewModel manages one screen's state
- Each repository handles one data domain

### 5. Strategy Pattern

- Result sealed class for handling async operations
- UiState sealed class for UI state management

---

## Dependency Injection

### Hilt Scopes

**@Singleton** (Application-wide)

- Firebase instances
- Repositories
- Data sources

**@ViewModelScoped** (ViewModel lifecycle)

- Use cases (injected into ViewModels)

**@ActivityScoped** (Activity lifecycle)

- Currently not used (single-activity architecture)

### Module Example

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance().apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
        }
    }
}
```

---

## Testing Strategy

### Layer-by-Layer Testing

**UI Layer (Instrumented Tests):**

- Test Composables with `createComposeRule()`
- Verify navigation flows
- Test user interactions

**ViewModel Layer (Unit Tests):**

- Mock use cases with MockK
- Test state transitions
- Use Turbine for Flow testing

**Domain Layer (Unit Tests):**

- Test use case logic
- Verify validation rules
- No mocking (pure Kotlin)

**Data Layer (Unit Tests):**

- Mock Firebase services
- Test repository implementations
- Verify error handling

### Testing Tools

- **JUnit 4:** Test framework
- **MockK:** Mocking library for Kotlin
- **Turbine:** Flow testing library
- **Hilt Testing:** Dependency injection in tests
- **Compose Testing:** UI testing for Composables

---

## Coding Standards

### Naming Conventions

**Files:**

- Screens: `LoginScreen.kt`
- ViewModels: `LoginViewModel.kt`
- Repositories: `AuthRepository.kt`, `AuthRepositoryImpl.kt`
- Use Cases: `SignInUseCase.kt`

**Classes:**

- PascalCase: `LoginViewModel`, `AuthRepository`
- Interfaces: No `I` prefix (just `AuthRepository`)

**Functions:**

- camelCase: `signIn()`, `createRoutine()`
- Use case invoke: `operator fun invoke()`

**Variables:**

- camelCase: `userId`, `routineName`
- Private StateFlow: `_uiState`
- Public StateFlow: `uiState`

### Code Organization

**Imports:**

- Android framework imports first
- Third-party library imports
- Project imports last
- Alphabetically sorted within groups

**Class Structure:**

1. Companion object (if any)
2. Properties (public first, then private)
3. Init blocks
4. Public functions
5. Private functions
6. Inner classes

### Documentation

**KDoc Required For:**

- Public APIs
- Complex business logic
- Non-obvious code

**Example:**

```kotlin
/**
 * Signs in a user with email and password.
 *
 * @param email User's email address
 * @param password User's password
 * @return Result containing FirebaseUser on success or Exception on error
 */
suspend fun signIn(email: String, password: String): Result<FirebaseUser>
```

---

## Performance Considerations

1. **StateFlow vs LiveData:** StateFlow for better Compose integration
2. **LazyColumn Keys:** Always provide stable keys for list items
3. **Immutable Data:** Use `@Stable`/`@Immutable` for Composable parameters
4. **Avoid Recomposition:** Use `remember` and `derivedStateOf` appropriately
5. **Firebase Listeners:** Clean up listeners in ViewModel `onCleared()`

---

## Security Considerations

1. **Never hardcode secrets:** Use BuildConfig or environment variables
2. **Validate all inputs:** In use cases before calling repositories
3. **Firestore Security Rules:** Enforce authorization at database level
4. **ProGuard:** Obfuscate code in release builds
5. **HTTPS Only:** All Firebase communication over HTTPS

---

## Further Reading

- [Android App Architecture Guide](https://developer.android.com/topic/architecture)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Hilt Documentation](https://dagger.dev/hilt/)
- [Firebase Documentation](https://firebase.google.com/docs)

---

**Maintained By:** FitLife Development Team
**Next Review:** After Phase 3 completion
