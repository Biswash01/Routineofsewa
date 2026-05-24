package com.example.routineofsewa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.routineofsewa.data.SewaRepository
import com.example.routineofsewa.theme.PrimaryIndigo
import com.example.routineofsewa.theme.SecondaryTeal
import com.example.routineofsewa.ui.components.GlassCard
import com.example.routineofsewa.ui.components.SewaButton
import com.example.routineofsewa.ui.components.SewaTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportIssueScreen(
    repository: SewaRepository,
    onNavigateToTab: (Int) -> Unit, // Redirect to Track tab on success
    modifier: Modifier = Modifier
) {
    val user by repository.currentUser.collectAsState()

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Water Supply") }
    var description by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var successfullyReported by remember { mutableStateOf(false) }
    var createdTicketId by remember { mutableStateOf("") }

    val categories = listOf(
        "Water Supply",
        "Road Infrastructure",
        "Waste Management",
        "Electricity & Lights",
        "Health & Sanitation"
    )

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
                    text = "Report local problem",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lodge an urban/civic problem. Other neighbors can upvote your report to raise urgency and grab quick municipal focus.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 18.sp
                )
            }
        }

        if (successfullyReported) {
            // --- SUCCESS BANNER ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SecondaryTeal,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Lodge successfully recorded!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Your ticket has been catalogued under ID $createdTicketId in our local civic tracker. Thank you for raising your voice!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        SewaButton(
                            text = "Track Live Status",
                            onClick = {
                                successfullyReported = false
                                onNavigateToTab(1) // Tab 1: Track Issues
                            },
                            variant = "primary",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            // --- ENTRY FORM ---
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SewaTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title of the problem *",
                    placeholder = "e.g. Underground main pipe burst"
                )

                // Category selector drop-down mockup
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Category *",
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
                                text = selectedCategory,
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
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    showCategoryDropdown = false
                                }
                            )
                        }
                    }
                }

                // Location Picker mockup
                Column(modifier = Modifier.fillMaxWidth()) {
                    SewaTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = "Problem Location *",
                        placeholder = "e.g. Lagankhel Road, Lalitpur"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimaryIndigo.copy(alpha = 0.12f))
                            .clickable {
                                location = "Baneshwor Main Junction, Kathmandu (Auto-tagged)"
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Map,
                                contentDescription = null,
                                tint = PrimaryIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Auto Tag Location Simulation",
                                color = PrimaryIndigo,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                SewaTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Problem Description *",
                    placeholder = "Describe the severity of the issue, length of time since discovery, and any local impact details...",
                    singleLine = false,
                    minLines = 4
                )

                // Image Upload simulation
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Attach Problem Photo (Mockup)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
                            .clickable { }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Click to attach photo",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit Button
                SewaButton(
                    text = "Submit Complaint Ticket",
                    onClick = {
                        if (title.isNotBlank() && location.isNotBlank() && description.isNotBlank()) {
                            isSubmitting = true
                            // Simulate small background thread delay
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                isSubmitting = false
                                val reporter = if (user.name.isNotBlank()) user.name else "Anonymous Sewa Friend"
                                val newRep = repository.addReport(
                                    title = title,
                                    description = description,
                                    category = selectedCategory,
                                    location = location,
                                    reporter = reporter
                                )
                                createdTicketId = newRep.id
                                successfullyReported = true
                                // Reset form inputs
                                title = ""
                                location = ""
                                description = ""
                            }, 1000)
                        }
                    },
                    variant = "primary",
                    isLoading = isSubmitting,
                    enabled = title.isNotBlank() && location.isNotBlank() && description.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
