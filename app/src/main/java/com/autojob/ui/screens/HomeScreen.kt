package com.autojob.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autojob.ui.screens.resume.ResumeScreen

@Composable
fun HomeScreen(
    onNavigateToJobs: () -> Unit,
    onNavigateToResumes: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "AutoJob - Autonomous Job Application") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = onNavigateToJobs,
                    icon = { /* Job icon */ },
                    label = { Text(text = "Jobs") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToResumes,
                    icon = { /* Resume icon */ },
                    label = { Text(text = "Resumes") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToSubscription,
                    icon = { /* Subscription icon */ },
                    label = { Text(text = "Subscription") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToProfile,
                    icon = { /* Profile icon */ },
                    label = { Text(text = "Profile") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                WelcomeSection()
            }
            
            item {
                QuickActionsSection(
                    onNavigateToJobs = onNavigateToJobs,
                    onNavigateToResumes = onNavigateToResumes
                )
            }
            
            item {
                FeaturesSection()
            }
            
            item {
                HowItWorksSection()
            }
        }
    }
}

@Composable
fun WelcomeSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Welcome to AutoJob",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Your autonomous job search companion",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    onNavigateToJobs: () -> Unit,
    onNavigateToResumes: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Quick Actions",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateToJobs,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Find Jobs")
                }
                
                Button(
                    onClick = onNavigateToResumes,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "Manage Resumes")
                }
            }
        }
    }
}

@Composable
fun FeaturesSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Key Features",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            val features = listOf(
                "AI-powered resume parsing and skill extraction",
                "Automated job search across multiple platforms",
                "Smart job matching based on your skills",
                "Auto-apply to matching jobs",
                "Resume optimization recommendations",
                "Real-time application tracking"
            )
            
            features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "✓ ")
                    Text(text = feature)
                }
            }
        }
    }
}

@Composable
fun HowItWorksSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "How It Works",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            val steps = listOf(
                "Upload and parse your resume",
                "Get personalized job matches",
                "Review and adjust preferences",
                "Let AutoJob apply automatically",
                "Track your applications"
            )
            
            steps.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}. ",
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = step)
                }
            }
        }
    }
}