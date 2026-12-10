package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.components.LoadingStateView
import com.example.ternakku.ui.screens.KatalogDetailScreen
import com.example.ternakku.ui.screens.KatalogFormScreen
import com.example.ternakku.ui.screens.KatalogListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.viewmodel.AppViewModelFactory
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.KatalogViewModel
import com.example.ternakku.ui.viewmodel.SessionState

@Composable
fun TernakKuNavGraph() {
    val context = LocalContext.current
    val factory = remember(context) { AppViewModelFactory.getInstance(context) }

    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val katalogViewModel: KatalogViewModel = viewModel(factory = factory)

    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (sessionState is SessionState.Checking) {
        LoadingStateView(message = "Memeriksa sesi login...")
        return
    }

    val navController = rememberNavController()
    val initialDestination = remember {
        if (sessionState is SessionState.Authenticated) {
            Screen.KatalogList.route
        } else {
            Screen.Login.route
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Redirect back to Login whenever JWT is cleared on logout or 401/403 expiry.
    LaunchedEffect(sessionState, currentRoute) {
        if (sessionState is SessionState.Unauthenticated &&
            currentRoute != null &&
            currentRoute != Screen.Login.route &&
            currentRoute != Screen.Register.route
        ) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authUiState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password) {
                        authViewModel.clearRegisterSuccess()
                        navController.navigate(Screen.KatalogList.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                },
                onNavigateToRegister = {
                    authViewModel.clearError()
                    authViewModel.clearRegisterSuccess()
                    navController.navigate(Screen.Register.route)
                },
                onClearError = authViewModel::clearError
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authUiState,
                onRegisterClick = { username, email, password ->
                    authViewModel.register(username, email, password) {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                },
                onClearError = authViewModel::clearError
            )
        }

        composable(Screen.KatalogList.route) {
            val listState by katalogViewModel.listState.collectAsStateWithLifecycle()
            val searchQuery by katalogViewModel.searchQuery.collectAsStateWithLifecycle()
            val statusFilter by katalogViewModel.statusFilter.collectAsStateWithLifecycle()
            val actionMessage by katalogViewModel.actionMessage.collectAsStateWithLifecycle()
            val username = (sessionState as? SessionState.Authenticated)?.username

            KatalogListScreen(
                username = username,
                listState = listState,
                searchQuery = searchQuery,
                statusFilter = statusFilter,
                actionMessage = actionMessage,
                onSearchQueryChange = katalogViewModel::onSearchQueryChange,
                onStatusFilterChange = katalogViewModel::onStatusFilterChange,
                onResetFilters = katalogViewModel::resetFilters,
                onRefresh = { katalogViewModel.loadHewan() },
                onHewanClick = { id ->
                    navController.navigate(Screen.KatalogDetail.createRoute(id))
                },
                onAddClick = {
                    navController.navigate(Screen.KatalogCreate.route)
                },
                onLogoutConfirm = authViewModel::logout,
                onClearActionMessage = katalogViewModel::clearActionMessage
            )
        }

        composable(
            route = Screen.KatalogDetail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val detailState by katalogViewModel.detailState.collectAsStateWithLifecycle()
            val isSubmitting by katalogViewModel.isSubmitting.collectAsStateWithLifecycle()

            KatalogDetailScreen(
                hewanId = hewanId,
                detailState = detailState,
                isSubmitting = isSubmitting,
                onLoadDetail = katalogViewModel::loadHewanDetail,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(Screen.KatalogEdit.createRoute(id))
                },
                onDeleteConfirm = { id ->
                    katalogViewModel.deleteHewan(id) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Screen.KatalogCreate.route) {
            val detailState by katalogViewModel.detailState.collectAsStateWithLifecycle()
            val isSubmitting by katalogViewModel.isSubmitting.collectAsStateWithLifecycle()
            val formError by katalogViewModel.formError.collectAsStateWithLifecycle()

            KatalogFormScreen(
                hewanId = null,
                detailState = detailState,
                isSubmitting = isSubmitting,
                formError = formError,
                onLoadDetail = katalogViewModel::loadHewanDetail,
                onSubmit = { nama, jenis, tanggalLahir, hargaText, status ->
                    katalogViewModel.createHewan(nama, jenis, tanggalLahir, hargaText, status) {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                onClearError = katalogViewModel::clearFormError
            )
        }

        composable(
            route = Screen.KatalogEdit.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val detailState by katalogViewModel.detailState.collectAsStateWithLifecycle()
            val isSubmitting by katalogViewModel.isSubmitting.collectAsStateWithLifecycle()
            val formError by katalogViewModel.formError.collectAsStateWithLifecycle()

            KatalogFormScreen(
                hewanId = hewanId,
                detailState = detailState,
                isSubmitting = isSubmitting,
                formError = formError,
                onLoadDetail = katalogViewModel::loadHewanDetail,
                onSubmit = { nama, jenis, tanggalLahir, hargaText, status ->
                    katalogViewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, hargaText, status) {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                onClearError = katalogViewModel::clearFormError
            )
        }
    }
}
