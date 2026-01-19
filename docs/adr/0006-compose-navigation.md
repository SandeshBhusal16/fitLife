# ADR 0006: Jetpack Compose Navigation

**Date:** 2025-12-21
**Status:** Accepted

## Context

FitLife requires a navigation solution to handle multiple screens:
- Authentication flow (Login, Register)
- Main app flow (Routine List, Routine Detail, Exercise List, Checklist)
- Deep linking support (optional future feature)
- Type-safe navigation with arguments

The navigation system must:
- Integrate seamlessly with Jetpack Compose
- Support back stack management
- Enable passing data between screens
- Work with Hilt for ViewModel injection
- Support nested navigation if needed

## Decision

We will use **Jetpack Compose Navigation** (androidx.navigation.compose) with a sealed class route structure.

### Architecture

**Route Definition:**
```kotlin
sealed class Route(val route: String) {
    object Login : Route("login")
    object Register : Route("register")
    object RoutineList : Route("routines")
    object RoutineDetail : Route("routine/{routineId}") {
        fun createRoute(routineId: String) = "routine/$routineId"
    }
    // ... more routes
}
```

**NavGraph Setup:**
```kotlin
@Composable
fun FitLifeNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Route.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Route.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Route.Register.route) },
                onNavigateToHome = {
                    navController.navigate(Route.RoutineList.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                    }
                }
            )
        }
        // ... more composables
    }
}
```

**MainActivity Integration:**
```kotlin
@Composable
fun FitLifeApp() {
    val navController = rememberNavController()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        FitLifeNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
```

## Consequences

### Positive

- **Native Compose Integration:** Built specifically for Compose, no Fragment overhead
- **Type-Safe Arguments:** Using sealed classes reduces string errors
- **Back Stack Management:** Automatic back button handling
- **Lifecycle Aware:** ViewModels scoped to navigation graph
- **Hilt Support:** `hiltViewModel()` works seamlessly with navigation
- **Testable:** Easy to test navigation flows
- **Deep Linking:** Built-in support for future needs
- **Animation Support:** Custom transitions between screens
- **State Hoisting:** Navigation state separate from screen state

### Negative

- **String-Based Routes:** Still uses string matching internally (until type-safe navigation stabilizes)
- **Argument Passing Limitations:** Complex objects require serialization
- **Learning Curve:** Navigation API has specific patterns to follow
- **Backstack Complexity:** Managing multiple back stacks can be tricky

### Mitigation Strategies

- Use sealed classes to centralize all routes and reduce string errors
- Document navigation patterns in ARCHITECTURE.md
- Create helper extension functions for common navigation operations
- Use simple data types for arguments (IDs instead of full objects)

## Alternatives Considered

### 1. Jetpack Navigation (Fragment-based)
- **Pros:** Mature, well-documented, widely used
- **Cons:** Requires Fragments (not native to Compose), more boilerplate
- **Why Not:** Not optimized for Compose-first apps

### 2. Decompose
- **Pros:** Multiplatform support, type-safe navigation
- **Cons:** Third-party library, smaller community, less Android-specific
- **Why Not:** Jetpack Navigation is Google's official recommendation

### 3. Voyager
- **Pros:** Kotlin Multiplatform, simpler API, screen-based navigation
- **Cons:** Third-party, less mature, limited Android ecosystem integration
- **Why Not:** Not officially supported by Google

### 4. Manual Navigation (Composable swapping)
- **Pros:** Full control, zero dependencies
- **Cons:** No back stack, no deep linking, must implement everything manually
- **Why Not:** Reinventing the wheel; not production-ready

## Navigation Structure

### Screen Hierarchy

```
Login Screen
  └─> Register Screen (can go back to Login)
  └─> Routine List Screen (replaces Login, cannot go back)
        ├─> Routine Detail Screen
        │     └─> Exercise List Screen
        │           ├─> Add Exercise Screen
        │           └─> Exercise Detail Screen
        ├─> Add Routine Screen
        └─> Checklist Screen
```

### Navigation Patterns

**1. Navigate Forward:**
```kotlin
navController.navigate(Route.RoutineDetail.createRoute(routineId))
```

**2. Navigate and Clear Back Stack:**
```kotlin
navController.navigate(Route.RoutineList.route) {
    popUpTo(Route.Login.route) { inclusive = true }
}
```

**3. Navigate Back:**
```kotlin
navController.popBackStack()
```

**4. Navigate with Arguments:**
```kotlin
// Define route with parameter
object RoutineDetail : Route("routine/{routineId}") {
    fun createRoute(routineId: String) = "routine/$routineId"
}

// Navigate
navController.navigate(Route.RoutineDetail.createRoute("abc123"))

// Retrieve argument
composable(
    route = Route.RoutineDetail.route,
    arguments = listOf(navArgument("routineId") { type = NavType.StringType })
) { backStackEntry ->
    val routineId = backStackEntry.arguments?.getString("routineId")
    RoutineDetailScreen(routineId = routineId)
}
```

## Testing Strategy

**Navigation Testing:**
```kotlin
@Test
fun testNavigationToRoutineDetail() {
    val navController = TestNavHostController(ApplicationProvider.getApplicationContext())

    composeTestRule.setContent {
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        NavHost(navController = navController, startDestination = "routines") {
            composable("routines") { RoutineListScreen() }
            composable("routine/{id}") { RoutineDetailScreen() }
        }
    }

    navController.navigate("routine/123")
    assertEquals("routine/{id}", navController.currentBackStackEntry?.destination?.route)
}
```

## Performance Considerations

- **ViewModel Scoping:** ViewModels scoped to navigation graph survive navigation
- **Recomposition:** Navigation changes trigger recomposition only of affected screens
- **Memory:** Old screens removed from back stack free up memory
- **Animations:** Use custom transitions sparingly to avoid jank

## Future Enhancements

### Type-Safe Navigation (Experimental)
When stable, migrate to:
```kotlin
@Serializable
data class RoutineDetailRoute(val routineId: String)

composable<RoutineDetailRoute> { backStackEntry ->
    val route: RoutineDetailRoute = backStackEntry.toRoute()
    RoutineDetailScreen(routineId = route.routineId)
}
```

### Nested Navigation
If app grows complex:
```kotlin
navigation(
    startDestination = "routine_list",
    route = "routines_graph"
) {
    composable("routine_list") { RoutineListScreen() }
    composable("routine_detail") { RoutineDetailScreen() }
}
```

## References

- [Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
- [Navigate with Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Type-Safe Navigation](https://developer.android.com/guide/navigation/design/type-safety)
- [Hilt Navigation Compose](https://developer.android.com/jetpack/compose/libraries#hilt)
