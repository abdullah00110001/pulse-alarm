package com.pulsealarm.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.ui.alarm.NewAlarmScreen
import com.pulsealarm.app.ui.exercise.ExerciseScreen
import com.pulsealarm.app.ui.getready.GetReadyScreen
import com.pulsealarm.app.ui.home.HomeScreen
import com.pulsealarm.app.ui.onboarding.OnboardingScreen
import com.pulsealarm.app.ui.progress.ProgressScreen
import com.pulsealarm.app.ui.ringing.RingingScreen
import com.pulsealarm.app.ui.settings.SettingsScreen
import com.pulsealarm.app.ui.success.SuccessScreen

@Composable
fun AppNavHost(
    launchFromAlarm: Boolean = false,
    startChallenge: Boolean = false,
    alarmId: Long = 0L,
    alarmExercise: String = "PUSHUP",
    alarmReps: Int = 20,
    alarmName: String = "Alarm",
    nonce: Long = 0L
) {
    val nav = rememberNavController()

    NavHost(nav, startDestination = Routes.ONBOARDING) {
        LaunchedEffect(nonce) {
            if (launchFromAlarm) {
                val target = if (startChallenge) Routes.getReady(alarmExercise, alarmReps, alarmName)
                             else Routes.ringing(alarmExercise, alarmReps, alarmName)
                nav.navigate(target) { launchSingleTop = true }
            }
        }
        composable(Routes.ONBOARDING) { OnboardingScreen(onDone = { nav.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } } }) }
        composable(Routes.HOME) {
            HomeScreen(
                onNewAlarm = { nav.navigate(Routes.NEW_ALARM) },
                onOpenProgress = { nav.navigate(Routes.PROGRESS) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onTestChallenge = { ex, reps, name -> nav.navigate(Routes.ringing(ex, reps, name)) }
            )
        }
        composable(Routes.NEW_ALARM) {
            NewAlarmScreen(
                onSaved = { nav.popBackStack() },
                onTestNow = { ex, reps, name -> nav.navigate(Routes.ringing(ex, reps, name)) } // ✅
            )
        }
        composable(Routes.PROGRESS) { ProgressScreen() }
        composable(Routes.SETTINGS) { SettingsScreen() }
        composable(Routes.RINGING, arguments = listOf(
            navArgument("exercise") { type = NavType.StringType },
            navArgument("reps") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType }
        )) { e ->
            val ex = e.arguments?.getString("exercise") ?: "PUSHUP"
            val reps = e.arguments?.getInt("reps") ?: 20
            val name = e.arguments?.getString("name") ?: "Alarm"
            RingingScreen(alarmName = name, exercise = ex, requiredReps = reps,
                onStart = { nav.navigate(Routes.getReady(ex, reps, name)) },
                onEmergencyUnlock = { nav.navigate(Routes.HOME) { popUpTo(Routes.RINGING) { inclusive = true } } })
        }
        composable(Routes.GET_READY, arguments = listOf(
            navArgument("exercise") { type = NavType.StringType },
            navArgument("reps") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType }
        )) { e ->
            val ex = e.arguments?.getString("exercise") ?: "PUSHUP"
            val reps = e.arguments?.getInt("reps") ?: 20
            val name = e.arguments?.getString("name") ?: "Alarm"
            GetReadyScreen(
                exercise = if (ex == "SQUAT") ExerciseType.SQUAT else ExerciseType.PUSHUP,
                requiredReps = reps,
                onCountdownDone = { nav.navigate(Routes.exercise(ex, reps, name)) { popUpTo(Routes.GET_READY) { inclusive = true } } }
            )
        }
        composable(Routes.EXERCISE, arguments = listOf(
            navArgument("exercise") { type = NavType.StringType },
            navArgument("reps") { type = NavType.IntType },
            navArgument("name") { type = NavType.StringType }
        )) { e ->
            val ex = e.arguments?.getString("exercise") ?: "PUSHUP"
            val reps = e.arguments?.getInt("reps") ?: 20
            val startMs = androidx.compose.runtime.remember { System.currentTimeMillis() }
            ExerciseScreen(
                exercise = if (ex == "SQUAT") ExerciseType.SQUAT else ExerciseType.PUSHUP,
                requiredReps = reps, alarmId = alarmId,
                onComplete = { doneReps, score ->
                    val sec = ((System.currentTimeMillis() - startMs) / 1000).toInt()
                    nav.navigate(Routes.success(doneReps, sec, score, alarmId)) { popUpTo(Routes.EXERCISE) { inclusive = true } }
                }
            )
        }
        composable(Routes.SUCCESS, arguments = listOf(
            navArgument("reps") { type = NavType.IntType },
            navArgument("sec") { type = NavType.IntType },
            navArgument("score") { type = NavType.IntType },
            navArgument("alarmId") { type = NavType.LongType }
        )) { e ->
            val reps = e.arguments?.getInt("reps") ?: 0
            val sec = e.arguments?.getInt("sec") ?: 0
            val score = e.arguments?.getInt("score") ?: 100
            SuccessScreen(reps, sec, score, onDone = { nav.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } })
        }
    }
}
