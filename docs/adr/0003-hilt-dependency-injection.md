# ADR 0003: Hilt for Dependency Injection

**Date:** 2025-12-21
**Status:** Accepted

## Context

FitLife's MVVM architecture requires a dependency injection (DI) framework to:
- Provide dependencies to ViewModels (repositories, use cases)
- Manage singleton instances (Firebase services)
- Enable constructor injection for testability
- Reduce boilerplate for object creation
- Support scoped dependencies (Activity, Fragment, ViewModel)

We need a DI solution that integrates well with Android lifecycle components and Jetpack Compose.

## Decision

We will use **Hilt** as our dependency injection framework.

### Hilt Configuration

**Application Setup:**
```kotlin
@HiltAndroidApp
class FitLifeApplication : Application()
```

**Activity Setup:**
```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity()
```

**ViewModel Injection:**
```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase
) : ViewModel()
```

**Module Structure:**

**1. FirebaseModule** (Singleton components)
- Provides `FirebaseAuth`
- Provides `FirebaseFirestore` (with offline persistence)
- Provides `FirebaseStorage`

**2. RepositoryModule** (Singleton bindings)
- Binds `AuthRepository` to `AuthRepositoryImpl`
- Binds `RoutineRepository` to `RoutineRepositoryImpl`
- Binds `ExerciseRepository` to `ExerciseRepositoryImpl`

**3. UseCaseModule** (if needed for complex dependencies)

### Dependency Graph

```
Application
  ├── FirebaseAuth (Singleton)
  ├── FirebaseFirestore (Singleton)
  └── Repositories (Singleton)
        └── Use Cases (Per-request)
              └── ViewModels (@HiltViewModel)
```

## Consequences

### Positive

- **Google Recommended:** Official DI solution for Android
- **ViewModel Integration:** `@HiltViewModel` annotation automatically injects dependencies
- **Compile-Time Safety:** Errors caught at compile time, not runtime
- **Jetpack Integration:** Works seamlessly with Navigation, Compose, WorkManager
- **Reduced Boilerplate:** Hilt generates code automatically
- **Testing Support:** Easy to swap implementations for testing
- **Scoping:** Automatic lifecycle management (Singleton, ActivityScoped, etc.)
- **Built on Dagger:** Inherits Dagger's performance and reliability

### Negative

- **Build Time:** KSP/KAPT processing adds to build time
- **Learning Curve:** Requires understanding annotations and Dagger concepts
- **Generated Code:** Can be hard to debug generated code
- **Annotation Overhead:** Many annotations required (`@Inject`, `@Provides`, `@Binds`)

### Mitigation Strategies

- Use KSP instead of KAPT for faster builds (Kotlin 2.0+)
- Create template modules early (FirebaseModule) to reduce confusion
- Document common patterns in ARCHITECTURE.md
- Use incremental builds to minimize recompilation

## Alternatives Considered

### 1. Koin
- **Pros:** Kotlin-first, simpler syntax, no code generation, lightweight
- **Cons:** Runtime errors (not compile-time safe), slower than Hilt, less type-safe
- **Why Not:** Hilt's compile-time safety and Google support outweigh Koin's simplicity

### 2. Manual Dependency Injection
- **Pros:** No framework, full control, zero dependencies, simple to understand
- **Cons:** Massive boilerplate, error-prone, hard to maintain at scale
- **Why Not:** Not scalable for production apps with many dependencies

### 3. Dagger 2 (without Hilt)
- **Pros:** Compile-time safety, high performance, battle-tested
- **Cons:** Extremely verbose, steep learning curve, complex setup
- **Why Not:** Hilt provides same benefits with much less boilerplate

### 4. Kodein
- **Pros:** Kotlin-friendly, multiplatform support
- **Cons:** Smaller community, less Android-specific, runtime errors
- **Why Not:** Not as widely adopted as Hilt or Koin in Android ecosystem

## Implementation Guide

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

### Repository Binding

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository
}
```

### ViewModel Usage in Compose

```kotlin
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel()
) {
    // ViewModel automatically injected with dependencies
}
```

## Testing Strategy

**Unit Tests:**
```kotlin
@HiltAndroidTest
class LoginViewModelTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var repository: AuthRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }
}
```

**Test Modules:**
Replace production modules with test implementations using `@TestInstallIn`.

## References

- [Hilt Documentation](https://dagger.dev/hilt/)
- [Dependency Injection with Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
- [Hilt and Jetpack Compose](https://developer.android.com/jetpack/compose/libraries#hilt)
- [Testing with Hilt](https://developer.android.com/training/dependency-injection/hilt-testing)
