package com.example.routineofsewa.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.routineofsewa.data.CauseGoal
import com.example.routineofsewa.data.SewaRepository
import com.example.routineofsewa.theme.OrangePinkGradient
import com.example.routineofsewa.theme.PrimaryIndigo
import com.example.routineofsewa.theme.SecondaryTeal
import com.example.routineofsewa.ui.components.GlassCard
import com.example.routineofsewa.ui.components.SewaButton
import com.example.routineofsewa.ui.components.SewaTextField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DonateScreen(
    repository: SewaRepository,
    modifier: Modifier = Modifier
) {
    val causes by repository.causes.collectAsState()
    val user by repository.currentUser.collectAsState()

    var selectedCauseCategory by remember { mutableStateOf("General Fund") }
    var donationAmount by remember { mutableStateOf("1000") }
    var donorName by remember { mutableStateOf(user.name) }
    var selectedGateway by remember { mutableStateOf(0) } // 0: eSewa, 1: Khalti, 2: Sewa Card
    val gateways = listOf("eSewa Digital", "Khalti Gate", "Sewa Card")

    var isProcessing by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successAmount by remember { mutableStateOf("") }
    var successCause by remember { mutableStateOf("") }

    val presets = listOf("500", "1000", "2500", "5000")
    var showCategoryDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- HEADER ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column {
                Text(
                    text = "Support Sewa Spirit",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Contributions directly sponsor environmental bags, cleanup tools, stray rabies vaccines, and riverside relief kits.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 18.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // --- CAMPAIGN CAUSES LIST ---
            causes.forEach { cause ->
                CauseItem(
                    cause = cause,
                    onSelect = {
                        selectedCauseCategory = cause.name
                    },
                    isSelected = selectedCauseCategory == cause.name
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- SECURE SECURE CHECKOUT FORM ---
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Simulated Safe Checkout",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Cause Category Selector Dropdown
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Selected Cause Target",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
                            .clickable { showCategoryDropdown = true }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCauseCategory,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "▼",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showCategoryDropdown,
                        onDismissRequest = { showCategoryDropdown = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        causes.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    selectedCauseCategory = c.name
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Preset Buttons
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Choose Predefined Amount (NPR)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { pr ->
                            val isSelected = donationAmount == pr
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                    .clickable { donationAmount = pr }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Rs. $pr",
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Custom Support Input
                SewaTextField(
                    value = donationAmount,
                    onValueChange = { donationAmount = it },
                    label = "Custom Support Amount (NPR) *",
                    placeholder = "e.g. 1500"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Donor Name
                SewaTextField(
                    value = donorName,
                    onValueChange = { donorName = it },
                    label = "Your Name (Leave blank for Anonymous)",
                    placeholder = "e.g. Sujan Pradhan"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Gateway Mock Options
                Text(
                    text = "Select Payment Provider",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gateways.forEachIndexed { gIdx, gate ->
                        val isSelected = selectedGateway == gIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) SecondaryTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .background(if (isSelected) SecondaryTeal.copy(alpha = 0.08f) else Color.Transparent)
                                .clickable { selectedGateway = gIdx }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gate,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Complete Button
                val finalAmt = donationAmount.toDoubleOrNull() ?: 0.0
                SewaButton(
                    text = "❤️ Complete Support of Rs. $donationAmount",
                    onClick = {
                        if (finalAmt > 0) {
                            isProcessing = true
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                isProcessing = false
                                repository.donateToCause(selectedCauseCategory, finalAmt)
                                successAmount = donationAmount
                                successCause = selectedCauseCategory
                                showSuccessDialog = true
                            }, 1200)
                        }
                    },
                    variant = "secondary",
                    isLoading = isProcessing,
                    enabled = donationAmount.isNotBlank() && finalAmt > 0,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // --- SUCCESS DIALOG ---
    if (showSuccessDialog) {
        Dialog(onDismissRequest = { showSuccessDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                Brush.linearGradient(colors = OrangePinkGradient),
                                RoundedCornerShape(32.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = "Heartfelt Thank You!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    val displayDonor = if (donorName.isBlank()) "Anonymous Friend" else donorName
                    val pointsEarned = ((donationAmount.toDoubleOrNull() ?: 0.0) / 10).toInt()
                    Text(
                        text = "Thank you, $displayDonor! Your donation of Rs. $successAmount for $successCause has been successfully processed.\n\nYou have earned +$pointsEarned Sewa Impact Points!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            donationAmount = "1000"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Finish Checkout")
                    }
                }
            }
        }
    }
}

@Composable
fun CauseItem(
    cause: CauseGoal,
    onSelect: () -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, SecondaryTeal) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cause.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .background(SecondaryTeal.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Goal: ${cause.target}",
                        color = SecondaryTeal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Text(
                text = cause.desc,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                lineHeight = 18.sp
            )

            // Progress Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Support: ${cause.raised}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "${cause.pct}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = cause.pct.toFloat() / 100f,
                    color = SecondaryTeal,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }
    }
}
