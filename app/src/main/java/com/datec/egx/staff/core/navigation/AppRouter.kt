package com.datec.egx.staff.core.navigation

import androidx.navigation.NavHostController

class AppRouter(val navController: NavHostController) {
    fun push(route: Any) = navController.navigate(route)
    fun pop() { navController.popBackStack() }
    fun popToRoot() { navController.popBackStack(route = Route.Events, inclusive = false) }
}
