package eu.tutorials.vyapaars.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login_screen")
    object Main : Screen("main_screen") // Naya route
    object ResetPassword : Screen("reset_password_screen")
    object RegisterAccount : Screen("register_account_screen")
    object ProfileAndPassword : Screen("profile_password_screen")
    object Verification : Screen("verification_screen/{phone}/{origin}") {
        fun createRoute(phone: String, origin: String) = "verification_screen/$phone/$origin"
    }
    object UpdatePassword : Screen("update_password_screen")
}

