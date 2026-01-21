package com.autojob.ui.screens.payment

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autojob.ui.viewmodels.PaymentViewModel

@Composable
fun SubscriptionScreen(viewModel: PaymentViewModel = viewModel()) {
    var showCheckout by remember { mutableStateOf(false) }
    var selectedPlan by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(Unit) {
        viewModel.loadPlans()
        viewModel.loadSubscription()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "Subscription Plans") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choose Your Plan",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            if (viewModel.isLoading) {
                CircularProgressIndicator()
            } else if (viewModel.plans.isEmpty()) {
                Text(text = "No plans available")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(viewModel.plans) { plan ->
                        PlanCard(
                            plan = plan,
                            isSelected = selectedPlan == plan.name,
                            isActive = viewModel.subscription?.plan == plan.name,
                            onSelect = { 
                                selectedPlan = plan.name
                            },
                            onSubscribe = {
                                selectedPlan = plan.name
                                showCheckout = true
                            }
                        )
                    }
                }
            }
            
            viewModel.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            viewModel.subscription?.let { subscription ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Your Current Plan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        Text(
                            text = subscription.plan.capitalize(),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        if (subscription.isActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Expires on: ${subscription.endDate}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your subscription has expired",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
    
    if (showCheckout && selectedPlan != null) {
        CheckoutDialog(
            plan = selectedPlan!!,
            onConfirm = {
                viewModel.createCheckoutSession(selectedPlan!!) { success ->
                    showCheckout = false
                    if (success) {
                        // Redirect to payment
                    }
                }
            },
            onCancel = { showCheckout = false }
        )
    }
}

@Composable
fun PlanCard(
    plan: com.autojob.data.model.SubscriptionPlan,
    isSelected: Boolean,
    isActive: Boolean,
    onSelect: () -> Unit,
    onSubscribe: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        elevation = if (isSelected) 8.dp else 4.dp,
        colors = if (isActive) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.name.capitalize(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                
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
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "$${plan.price}/month",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            plan.features.forEach { feature ->
                Row(
                    modifier = Modifier.padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "• ")
                    Text(text = feature)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (!isActive) {
                Button(
                    onClick = onSubscribe,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Subscribe Now")
                }
            }
        }
    }
}

@Composable
fun CheckoutDialog(
    plan: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(text = "Confirm Subscription") },
        text = { 
            Column {
                Text(text = "You are about to subscribe to the ${plan.capitalize()} plan.")
                Text(text = "Please confirm your payment details.")
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(text = "Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancel")
            }
        }
    )
}