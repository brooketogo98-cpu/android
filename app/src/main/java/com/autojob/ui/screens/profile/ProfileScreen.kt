package com.autojob.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autojob.data.repository.AuthRepository
import com.autojob.ui.viewmodels.AuthViewModel

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    authRepository: AuthRepository,
    viewModel: AuthViewModel = viewModel()
) {
    val user = authRepository.getCurrentUser()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "My Profile") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onLogout) {
                Text(text = "Logout")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                if (user != null) {
                    ProfileSection(title = "Personal Information") {
                        ProfileItem(label = "Name", value = user.name)
                        ProfileItem(label = "Email", value = user.email)
                        user.phone?.let { ProfileItem(label = "Phone", value = it) }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ProfileSection(title = "Skills") {
                        if (user.skills.isNotEmpty()) {
                            user.skills.forEach { skill ->
                                ProfileItem(label = "", value = skill)
                            }
                        } else {
                            Text(text = "No skills extracted yet")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ProfileSection(title = "Subscription") {
                        ProfileItem(
                            label = "Plan",
                            value = user.subscription.capitalize()
                        )
                        
                        user.subscriptionEndDate?.let {
                            ProfileItem(
                                label = "Expires",
                                value = it
                            )
                        }
                        
                        ProfileItem(
                            label = "Verified",
                            value = if (user.isVerified) "Yes" else "No"
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    ProfileSection(title = "Activity") {
                        ProfileItem(
                            label = "Resumes Uploaded",
                            value = user.uploadedResumes.size.toString()
                        )
                    }
                } else {
                    Text(text = "User profile not available")
                }
            }
        }
    }
}

@Composable
fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            content()
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = "$label:",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.outline
            )
        }
        
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}