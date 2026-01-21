package com.autojob.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.autojob.ui.screens.auth.LoginScreen
import com.autojob.ui.screens.auth.RegisterScreen
import com.autojob.ui.screens.jobs.JobDetailScreen
import com.autojob.ui.screens.jobs.JobListScreen
import com.autojob.ui.screens.payment.SubscriptionScreen
import com.autojob.ui.screens.profile.ProfileScreen
import com.autojob.ui.screens.resume.ResumeScreen
import com.autojob.ui.viewmodels.AuthViewModel
import com.autojob.ui.viewmodels.JobViewModel
import com.autojob.ui.viewmodels.ResumeViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val isAuthenticated by authViewModel.isAuthenticated.observeAsState(authViewModel.isAuthenticated())
    
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = if (isAuthenticated) Screen.Home.route else Screen.Login.route
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { navController.navigate(Screen.Home.route) },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }
            
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { navController.navigate(Screen.Home.route) },
                    onNavigateToLogin = { navController.navigateUp() }
                )
            }
            
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToJobs = { navController.navigate(Screen.JobList.route) },
                    onNavigateToResumes = { navController.navigate(Screen.Resume.route) },
                    onNavigateToSubscription = { navController.navigate(Screen.Subscription.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }
            
            composable(Screen.JobList.route) {
                JobListScreen(
                    onJobClick = { jobId ->
                        navController.navigate(Screen.JobDetail.createRoute(jobId))
                    }
                )
            }
            
            composable(
                route = Screen.JobDetail.route,
                arguments = Screen.JobDetail.arguments
            ) { backStackEntry ->
                val jobId = backStackEntry.arguments?.getString("jobId")
                if (jobId != null) {
                    JobDetailScreen(jobId = jobId)
                }
            }
            
            composable(Screen.Resume.route) {
                ResumeScreen()
            }
            
            composable(Screen.Subscription.route) {
                SubscriptionScreen()
            }
            
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLogout = { 
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0)
                        }
                    },
                    authRepository = com.autojob.data.repository.AuthRepository()
                )
            }
        }
    }
}