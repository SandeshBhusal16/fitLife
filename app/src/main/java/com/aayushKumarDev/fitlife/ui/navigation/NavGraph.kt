package com.aayushKumarDev.fitlife.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.aayushKumarDev.fitlife.ui.auth.LoginScreen
import com.aayushKumarDev.fitlife.ui.auth.RegisterScreen
import com.aayushKumarDev.fitlife.ui.checklist.ChecklistScreen
import com.aayushKumarDev.fitlife.ui.exercise.AddEditExerciseScreen
import com.aayushKumarDev.fitlife.ui.exercise.ExerciseDetailScreen
import com.aayushKumarDev.fitlife.ui.exercise.ExerciseListScreen
import com.aayushKumarDev.fitlife.ui.routine.AddEditRoutineScreen
import com.aayushKumarDev.fitlife.ui.routine.RoutineDetailScreen
import com.aayushKumarDev.fitlife.ui.routine.RoutineListScreen
import com.aayushKumarDev.fitlife.ui.settings.SettingsScreen
import com.aayushKumarDev.fitlife.util.Constants
import com.aayushKumarDev.fitlife.util.SmsHelper

/**
 * Main navigation graph for the FitLife application.
 *
 * This composable sets up all the navigation routes and their corresponding screens.
 * It uses Jetpack Compose Navigation to handle screen transitions.
 *
 * @param navController The navigation controller that manages app navigation
 * @param modifier Modifier to be applied to the NavHost
 * @param startDestination The initial route to display (defaults to Login)
 */
@Composable
fun FitLifeNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Route.Login.route
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // ==================== Authentication Routes ====================

        composable(Route.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Route.Register.route)
                },
                onNavigateToRoutines = {
                    navController.navigate(Route.RoutineList.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Register.route) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToRoutines = {
                    navController.navigate(Route.RoutineList.route) {
                        popUpTo(Route.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ==================== Routine Routes ====================

        composable(Route.RoutineList.route) {
            RoutineListScreen(
                onNavigateToRoutineDetail = { routineId ->
                    navController.navigate(Route.RoutineDetail.createRoute(routineId))
                },
                onNavigateToAddRoutine = {
                    navController.navigate(Route.AddRoutine.route)
                },
                onNavigateToChecklist = {
                    navController.navigate(Route.Checklist.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Route.Settings.route)
                }
            )
        }

        composable(
            route = Route.RoutineDetail.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID) ?: ""
            RoutineDetailScreen(
                routineId = routineId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Route.EditRoutine.createRoute(id))
                },
                onNavigateToExercises = { id ->
                    navController.navigate(Route.ExerciseList.createRoute(id))
                }
            )
        }

        composable(Route.AddRoutine.route) {
            AddEditRoutineScreen(
                routineId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Route.EditRoutine.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID)
            AddEditRoutineScreen(
                routineId = routineId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // ==================== Exercise Routes ====================

        composable(
            route = Route.ExerciseList.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID) ?: ""
            ExerciseListScreen(
                routineId = routineId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToExerciseDetail = { rId, exerciseId ->
                    navController.navigate(Route.ExerciseDetail.createRoute(rId, exerciseId))
                },
                onNavigateToAddExercise = { rId ->
                    navController.navigate(Route.AddExercise.createRoute(rId))
                }
            )
        }

        composable(
            route = Route.AddExercise.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID) ?: ""
            AddEditExerciseScreen(
                routineId = routineId,
                exerciseId = null,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Route.EditExercise.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType },
                navArgument(Constants.NAV_ARG_EXERCISE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID) ?: ""
            val exerciseId = backStackEntry.arguments?.getString(Constants.NAV_ARG_EXERCISE_ID) ?: ""
            AddEditExerciseScreen(
                routineId = routineId,
                exerciseId = exerciseId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Route.ExerciseDetail.route,
            arguments = listOf(
                navArgument(Constants.NAV_ARG_ROUTINE_ID) { type = NavType.StringType },
                navArgument(Constants.NAV_ARG_EXERCISE_ID) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString(Constants.NAV_ARG_ROUTINE_ID) ?: ""
            val exerciseId = backStackEntry.arguments?.getString(Constants.NAV_ARG_EXERCISE_ID) ?: ""
            ExerciseDetailScreen(
                routineId = routineId,
                exerciseId = exerciseId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { rId, eId ->
                    navController.navigate(Route.EditExercise.createRoute(rId, eId))
                }
            )
        }

        // ==================== Other Routes ====================

        composable(Route.Checklist.route) {
            ChecklistScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onShareChecklist = { checklistText ->
                    SmsHelper.shareText(context, checklistText, "Share Equipment Checklist")
                }
            )
        }

        composable(Route.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.navigate(Route.Login.route) {
                        popUpTo(Route.RoutineList.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
