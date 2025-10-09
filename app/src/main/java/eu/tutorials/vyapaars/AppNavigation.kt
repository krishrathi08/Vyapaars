package eu.tutorials.vyapaars.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import eu.tutorials.vyapaars.ui.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(route = Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        // MainScreen ke liye naya composable
        composable(route = Screen.Main.route) {
            MainScreen(navController = navController)
        }
        composable(route = Screen.ResetPassword.route) {
            ResetPasswordScreen(navController = navController)
        }
        // ... baaki saare composables
        composable(route = Screen.RegisterAccount.route) {
            RegisterAccountScreen(navController = navController)
        }
        composable(route = Screen.ProfileAndPassword.route) {
            ProfileAndPasswordScreen(navController = navController)
        }
        composable(
            route = Screen.Verification.route,
            arguments = listOf(
                navArgument("phone") { type = NavType.StringType },
                navArgument("origin") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phone") ?: ""
            val origin = backStackEntry.arguments?.getString("origin") ?: ""
            VerificationScreen(navController = navController, phoneNumber = phoneNumber, origin = origin)
        }
        composable(route = Screen.UpdatePassword.route) {
            UpdatePasswordScreen(navController = navController)
        }
    }
}