package com.autojob.ui.screens.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autojob.ui.viewmodels.JobViewModel

@Composable
fun JobListScreen(
    onJobClick: (String) -> Unit,
    viewModel: JobViewModel = viewModel()
) {
    var keyword by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    
    val focusManager = LocalFocusManager.current
    
    LaunchedEffect(Unit) {
        viewModel.searchJobs(null, null)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "Job Search") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { 
                viewModel.searchJobs(keyword.ifEmpty { null }, location.ifEmpty { null })
            }) {
                Text(text = "Search")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = keyword,
                onValueChange = { keyword = it },
                label = { Text(text = "Keyword") },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(text = "Location") },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { showFilters = !showFilters }) {
                    Text(text = if (showFilters) "Hide Filters" else "Show Filters")
                }
                
                if (viewModel.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
            
            if (showFilters) {
                FiltersSection()
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (viewModel.isLoading && viewModel.jobs.isEmpty()) {
                CircularProgressIndicator()
            } else if (viewModel.jobs.isEmpty()) {
                Text(text = "No jobs found")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.jobs) { job ->
                        JobItem(job = job, onClick = { onJobClick(job.id) })
                    }
                }
            }
            
            viewModel.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun JobItem(job: com.autojob.data.model.Job, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = job.title,
                fontSize = 18.sp,
                fontWeight = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = job.company,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = job.location,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.outline
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = job.employmentType,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                if (job.remote) {
                    Text(
                        text = "Remote",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            
            if (job.salary != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.salary,
                    fontSize = 16.sp,
                    fontWeight = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun FiltersSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Filters",
                fontSize = 16.sp,
                fontWeight = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Employment Type:")
                Text(text = "All")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Experience Level:")
                Text(text = "All")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Remote Only:")
                Text(text = "No")
            }
        }
    }
}