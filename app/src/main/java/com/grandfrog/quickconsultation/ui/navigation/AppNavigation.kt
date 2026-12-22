package com.grandfrog.quickconsultation.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.grandfrog.quickconsultation.domain.model.UserRole
import com.grandfrog.quickconsultation.ui.screens.AuthScreen
import com.grandfrog.quickconsultation.ui.screens.ChatScreen
import com.grandfrog.quickconsultation.ui.screens.DoctorDashboardScreen
import com.grandfrog.quickconsultation.ui.screens.DoctorsScreen
import com.grandfrog.quickconsultation.viewmodel.SessionViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel()

    val logoutAction: () -> Unit = {
        sessionViewModel.logout()
        navController.navigate("auth") {
            popUpTo("auth") { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = "auth") {
        composable("auth") {
            AuthScreen(
                onAuthenticated = { user ->
                    val targetRoute = if (user.role == UserRole.DOCTOR) {
                        "doctor_dashboard/${user.uid}/${Uri.encode(user.fullName)}"
                    } else {
                        "doctors"
                    }
                    navController.navigate(targetRoute) {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        composable("doctors") {
            DoctorsScreen(
                onOpenChat = { chatId, doctorName ->
                    navController.navigate("chat/$chatId/${Uri.encode(doctorName)}")
                },
                onLogout = logoutAction
            )
        }
        composable(
            route = "doctor_dashboard/{doctorId}/{doctorName}",
            arguments = listOf(
                navArgument("doctorId") { type = NavType.StringType },
                navArgument("doctorName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId") ?: ""
            val doctorName = backStackEntry.arguments?.getString("doctorName") ?: ""
            DoctorDashboardScreen(
                doctorId = doctorId,
                doctorName = doctorName,
                onOpenChat = { chatId, title ->
                    navController.navigate("chat/$chatId/${Uri.encode(title)}")
                },
                onLogout = logoutAction
            )
        }
        composable(
            route = "chat/{chatId}/{doctorName}",
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("doctorName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val doctorName = backStackEntry.arguments?.getString("doctorName") ?: "Врач"
            ChatScreen(
                chatId = chatId,
                doctorName = doctorName,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
