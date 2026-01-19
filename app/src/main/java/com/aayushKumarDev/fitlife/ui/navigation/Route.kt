package com.aayushKumarDev.fitlife.ui.navigation

/**
 * Sealed class defining all navigation routes in the FitLife application.
 *
 * Using a sealed class provides type safety and makes it easy to manage
 * all routes in one place. Each route has a string representation used
 * by the Navigation component.
 *
 * Routes with parameters include helper functions to create the full route
 * with actual values.
 */
sealed class Route(val route: String) {

    /**
     * Login screen route.
     */
    data object Login : Route("login")

    /**
     * Registration screen route.
     */
    data object Register : Route("register")

    /**
     * Routine list screen route (home screen after login).
     */
    data object RoutineList : Route("routines")

    /**
     * Routine detail screen route with routine ID parameter.
     *
     * @param createRoute Helper function to create the route with a specific routine ID
     */
    data object RoutineDetail : Route("routine/{routineId}") {
        fun createRoute(routineId: String) = "routine/$routineId"
    }

    /**
     * Add new routine screen route.
     */
    data object AddRoutine : Route("routine/add")

    /**
     * Edit routine screen route with routine ID parameter.
     *
     * @param createRoute Helper function to create the route with a specific routine ID
     */
    data object EditRoutine : Route("routine/{routineId}/edit") {
        fun createRoute(routineId: String) = "routine/$routineId/edit"
    }

    /**
     * Exercise list screen route with routine ID parameter.
     *
     * @param createRoute Helper function to create the route with a specific routine ID
     */
    data object ExerciseList : Route("routine/{routineId}/exercises") {
        fun createRoute(routineId: String) = "routine/$routineId/exercises"
    }

    /**
     * Add exercise screen route with routine ID parameter.
     *
     * @param createRoute Helper function to create the route with a specific routine ID
     */
    data object AddExercise : Route("routine/{routineId}/exercise/add") {
        fun createRoute(routineId: String) = "routine/$routineId/exercise/add"
    }

    /**
     * Edit exercise screen route with routine and exercise ID parameters.
     *
     * @param createRoute Helper function to create the route with specific IDs
     */
    data object EditExercise : Route("routine/{routineId}/exercise/{exerciseId}/edit") {
        fun createRoute(routineId: String, exerciseId: String) =
            "routine/$routineId/exercise/$exerciseId/edit"
    }

    /**
     * Exercise detail screen route with routine and exercise ID parameters.
     *
     * @param createRoute Helper function to create the route with specific IDs
     */
    data object ExerciseDetail : Route("routine/{routineId}/exercise/{exerciseId}") {
        fun createRoute(routineId: String, exerciseId: String) =
            "routine/$routineId/exercise/$exerciseId"
    }

    /**
     * Equipment checklist screen route.
     */
    data object Checklist : Route("checklist")

    /**
     * User settings screen route.
     */
    data object Settings : Route("settings")
}
