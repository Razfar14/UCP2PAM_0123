package com.example.ternakku.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.DetailHewanScreen
import com.example.ternakku.ui.screen.FormHewanScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.KatalogScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.ui.theme.BgCream
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.ViewModelFactory

/**
 * Pengatur navigasi utama aplikasi TernakKU menggunakan Navigation Compose.
 * Mengecek sesi JWT secara otomatis untuk menentukan halaman awal (Login vs Beranda).
 */
@Composable
fun AppNavGraph() {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext) }

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val hewanViewModel: HewanViewModel = viewModel(factory = factory)

    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    // Menunggu pengecekan token awal dari DataStore selesai
    if (isLoggedIn == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgCream),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GreenPrimary)
        }
        return
    }

    val navController = rememberNavController()
    val startDestination = if (isLoggedIn == true) Screen.Home.route else Screen.Login.route

    val performLogout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                onNavigateBack = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToKatalog = {
                    navController.navigate(Screen.Katalog.route) {
                        launchSingleTop = true
                    }
                },
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.DetailHewan.createRoute(hewanId))
                },
                onNavigateToAdd = {
                    hewanViewModel.clearSelectedHewan()
                    navController.navigate(Screen.FormHewan.createRoute())
                },
                onLogout = performLogout
            )
        }

        composable(Screen.Katalog.route) {
            KatalogScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onNavigateToHome = {
                    val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                    if (!popped) {
                        navController.navigate(Screen.Home.route) {
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateToDetail = { hewanId ->
                    navController.navigate(Screen.DetailHewan.createRoute(hewanId))
                },
                onNavigateToAdd = {
                    hewanViewModel.clearSelectedHewan()
                    navController.navigate(Screen.FormHewan.createRoute())
                },
                onLogout = performLogout
            )
        }

        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            DetailHewanScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.FormHewan.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.FormHewan.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId != -1) rawId else null
            FormHewanScreen(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
