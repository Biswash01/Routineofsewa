package com.example.routineofsewa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.routineofsewa.data.SewaRepository
import com.example.routineofsewa.data.VolunteerActivity
import com.example.routineofsewa.theme.HeroGradient
import com.example.routineofsewa.theme.PrimaryIndigo
import com.example.routineofsewa.theme.SecondaryTeal
import com.example.routineofsewa.ui.components.GlassCard
import com.example.routineofsewa.ui.components.SewaButton
import com.example.routineofsewa.ui.components.SewaTextField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VolunteerScreen(
    repository: SewaRepository,
    modifier: Modifier = Modifier
) {
    val activities by repository.activities.collectAsState()
    val user by repository.currentUser.collectAsState()

    var showApplicationForm by remember { mutableStateOf(false) }
    var applicationSubmitted by remember { mutableStateOf(false) }

    // Form inputs
    var name by remember { mutableStateOf(user.name) }
    var email by remember { mutableStateOf(user.email) }
    var phone by remember { mutableStateOf(user.phone) }
    var area by remember { mutableStateOf(user.area) }
    var motivation by remember { mutableStateOf("") }
    val selectedSkills = remember { mutableStateListOf<String>() }

    val skillOptions = listOf(
        "General Cleanup & Labor",
        "Tree Plantation & Ecology",
        "Stray Animal Care & Treatment",
        "Emergency Relief Material Setup",
        "Digital Communication & Writing",
        "First Aid & Medical Support"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Volunteer drives",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        if (user.role != "volunteer" && user.role != "admin") {
                            SewaButton(
                                text = "Register Hero",
                                onClick = { showApplicationForm = true },
                                variant = "glass",
                                modifier = Modifier.wrapContentSize(),
                                icon = Icons.Default.Handshake
                            )
                        }
                    }
                    Text(
                        text = "Join environmental cleanup activities, monsoon relief preparations, and care campaigns led by our local volunteer hubs.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // --- ACTIVITIES LIST ---
        items(activities) { act ->
            ActivityItem(
                activity = act,
                onJoinToggle = { repository.joinActivity(act.id) },
                userRegistered = user.role == "volunteer" || user.role == "admin",
                onTriggerRegister = { showApplicationForm = true },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }

    // --- VOLUNTEER REGISTRATION DIALOG FORM ---
    if (showApplicationForm) {
        Dialog(onDismissRequest = { showApplicationForm = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(vertical = 16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Become a Sewa Hero",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Become part of our regional volunteer hubs and orchestrate real civic solutions.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SewaTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Full Name *",
                                placeholder = "e.g. Maya Shrestha"
                            )
                        }

                        item {
                            SewaTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email Address *",
                                placeholder = "e.g. maya@gmail.com"
                            )
                        }

                        item {
                            SewaTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = "Phone Number *",
                                placeholder = "e.g. +977-98XXXXXXXX"
                            )
                        }

                        item {
                            SewaTextField(
                                value = area,
                                onValueChange = { area = it },
                                label = "Preferred Neighborhood Hub *",
                                placeholder = "e.g. Patan, Lalitpur"
                            )
                        }

                        item {
                            Text(
                                text = "Your Volunteer Skillsets (Select all that apply) *",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            skillOptions.forEach { skill ->
                                val isSelected = selectedSkills.contains(skill)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (isSelected) selectedSkills.remove(skill) else selectedSkills.add(skill)
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = skill,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        item {
                            SewaTextField(
                                value = motivation,
                                onValueChange = { motivation = it },
                                label = "Why do you want to join? *",
                                placeholder = "Tell us about yourself, past experiences, or how you want to contribute...",
                                singleLine = false,
                                minLines = 3
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showApplicationForm = false }) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && area.isNotBlank() && motivation.isNotBlank()) {
                                    // Submit & convert role locally
                                    repository.updateProfile(name, email, phone, area)
                                    repository.loginDemoUser("volunteer")
                                    showApplicationForm = false
                                    applicationSubmitted = true
                                }
                            },
                            enabled = name.isNotBlank() && email.isNotBlank() && phone.isNotBlank() && area.isNotBlank() && motivation.isNotBlank() && selectedSkills.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal)
                        ) {
                            Text("🤝 Apply to Volunteer")
                        }
                    }
                }
            }
        }
    }

    // --- REGISTRATION SUCCESS DIALOG ---
    if (applicationSubmitted) {
        Dialog(onDismissRequest = { applicationSubmitted = false }) {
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
                    Icon(
                        imageVector = Icons.Default.Handshake,
                        contentDescription = null,
                        tint = SecondaryTeal,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Welcome to Sewa Heroes!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = "Your regional volunteer application has been approved locally. You are now authorized to RSVP for active drives and write update logs for problems! Thank you!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Button(
                        onClick = { applicationSubmitted = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Let's go!")
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityItem(
    activity: VolunteerActivity,
    onJoinToggle: () -> Unit,
    userRegistered: Boolean,
    onTriggerRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = remember(activity.volunteersJoined, activity.volunteersNeeded) {
        ((activity.volunteersJoined.toFloat() / activity.volunteersNeeded.toFloat()) * 100).toInt().coerceIn(0, 100)
    }

    val categoryColor = when (activity.category.lowercase()) {
        "cleanup" -> SecondaryTeal
        "plantation" -> Color(0xFF10B981)
        "animal welfare" -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }

    GlassCard(modifier = modifier) {
        // Mock cover image as gradient box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(categoryColor, categoryColor.copy(alpha = 0.4f))
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activity.category.uppercase(),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (activity.status == "Active") Color(0xFF10B981) else if (activity.status == "Planning") Color(0xFF3B82F6) else Color.Gray,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activity.status.uppercase(),
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Date: ${activity.date}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = activity.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = activity.desc,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            lineHeight = 18.sp
        )

        // Progress bar for recruits
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Volunteers Recruited",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
                Text(
                    text = "${activity.volunteersJoined} / ${activity.volunteersNeeded} ($pct%)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = activity.volunteersJoined.toFloat() / activity.volunteersNeeded.toFloat(),
                color = categoryColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ID: ${activity.id}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )

            if (activity.status == "Completed") {
                Button(
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                        contentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("✓ Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                val isJoined = activity.isUserJoined
                Button(
                    onClick = {
                        if (userRegistered) {
                            onJoinToggle()
                        } else {
                            onTriggerRegister()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isJoined) PrimaryIndigo else categoryColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (isJoined) "Joined (Leave)" else "Apply to Join",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
