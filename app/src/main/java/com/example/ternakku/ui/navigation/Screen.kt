package com.example.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object KatalogList : Screen("katalog")
    data object KatalogCreate : Screen("katalog/form")

    data object KatalogDetail : Screen("katalog/detail/{hewanId}") {
        fun createRoute(hewanId: Int): String = "katalog/detail/$hewanId"
    }

    data object KatalogEdit : Screen("katalog/form/{hewanId}") {
        fun createRoute(hewanId: Int): String = "katalog/form/$hewanId"
    }
}
