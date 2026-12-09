package com.example.ternakku.ui.navigation

/**
 * Daftar rute layar untuk Navigation Compose.
 */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Katalog : Screen("katalog")

    data object DetailHewan : Screen("detail/{hewanId}") {
        fun createRoute(hewanId: Int): String = "detail/$hewanId"
    }

    data object FormHewan : Screen("form?hewanId={hewanId}") {
        fun createRoute(hewanId: Int? = null): String {
            return if (hewanId != null) "form?hewanId=$hewanId" else "form"
        }
    }
}
