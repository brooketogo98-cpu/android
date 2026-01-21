package com.autojob.ui.navigation

import androidx.compose.runtime.Immutable

@Immutable
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object JobList : Screen("job_list")
    data object JobDetail : Screen("job_detail/{jobId}") {
        fun createRoute(jobId: String) = "job_detail/$jobId"
    }
    data object Resume : Screen("resume")
    data object Subscription : Screen("subscription")
    data object Profile : Screen("profile")
}