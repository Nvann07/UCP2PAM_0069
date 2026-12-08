package com.example.ucp2pam.view.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.view.screen.HewanDetailScreen
import com.example.ucp2pam.view.screen.HewanFormScreen
import com.example.ucp2pam.view.screen.HewanListScreen
import com.example.ucp2pam.view.screen.LoginScreen
import com.example.ucp2pam.view.screen.RegisterScreen
import com.example.ucp2pam.view.viewmodel.AuthViewModel
import com.example.ucp2pam.view.viewmodel.HewanViewModel
import com.example.ucp2pam.view.viewmodel.ViewModelFactory

@Composable
fun NavGraph(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = factory)
    val hewanVm: HewanViewModel = viewModel(factory = factory)

    // Auto-login: kalau token tersimpan, langsung ke daftar hewan
    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        startDestination = if (authVm.isLoggedIn()) Routes.LIST else Routes.LOGIN
    }

    val start = startDestination
    if (start == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val goToLogin = {
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onLoginSuccess = {
                    navController.navigate(Routes.LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = authVm,
                onRegisterSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LIST) {
            HewanListScreen(
                vm = hewanVm,
                authVm = authVm,
                onAdd = { navController.navigate(Routes.FORM_ADD) },
                onDetail = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = {
                    authVm.logout()
                    hewanVm.clearQuery()
                    goToLogin()
                },
                onUnauthorized = {
                    // Token kedaluwarsa / tidak valid (401/403)
                    authVm.logout()
                    goToLogin()
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            HewanDetailScreen(
                vm = hewanVm,
                id = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.formEdit(id)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(Routes.FORM_ADD) {
            HewanFormScreen(
                vm = hewanVm,
                id = null,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            HewanFormScreen(
                vm = hewanVm,
                id = id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
