package com.autojob.ui.screens.resume

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autojob.ui.viewmodels.ResumeViewModel

@Composable
fun ResumeScreen(viewModel: ResumeViewModel = viewModel()) {
    var showFilePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        viewModel.loadResumes()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "Resume Management") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showFilePicker = true }) {
                Text(text = "+")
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
            if (viewModel.isLoading) {
                CircularProgressIndicator()
            } else if (viewModel.resumes.isEmpty()) {
                Text(
                    text = "No resumes uploaded",
                    fontSize = 18.sp
                )
                Text(
                    text = "Upload your first resume to get started",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.resumes) { resume ->
                        ResumeItem(
                            resume = resume,
                            isActive = resume == viewModel.activeResume,
                            onActivate = { viewModel.activateResume(resume.id) { } },
                            onDelete = { viewModel.deleteResume(resume.id) { } }
                        )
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
    
    if (showFilePicker) {
        FilePickerDialog(
            onFileSelected = { filePath ->
                viewModel.uploadResume(filePath) { success ->
                    showFilePicker = false
                    if (success) {
                        // File uploaded successfully
                    }
                }
            },
            onCancel = { showFilePicker = false }
        )
    }
}

@Composable
fun ResumeItem(
    resume: com.autojob.data.model.Resume,
    isActive: Boolean,
    onActivate: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = resume.fileName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${resume.fileSize / 1024} KB",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = resume.uploadDate,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                
                if (isActive) {
                    Chip(
                        onClick = {},
                        colors = ChipDefaults.chipColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(text = "Active")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onActivate,
                    enabled = !isActive
                ) {
                    Text(text = "Activate")
                }
                
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = "Delete")
                }
            }
        }
    }
}

@Composable
fun FilePickerDialog(
    onFileSelected: (String) -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(text = "Select Resume File") },
        text = { Text(text = "Choose a PDF, DOCX, or TXT file") },
        confirmButton = {
            Button(onClick = {
                onFileSelected("/path/to/resume.pdf")
            }) {
                Text(text = "Select File")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancel")
            }
        }
    )
}