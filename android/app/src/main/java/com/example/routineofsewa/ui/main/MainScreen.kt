package com.example.routineofsewa.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.routineofsewa.data.SewaAppContainer
import com.example.routineofsewa.theme.PrimaryIndigo
import com.example.routineofsewa.theme.SecondaryTeal
import com.example.routineofsewa.ui.screens.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableStateOf(0) } // 0: Home, 1: Track, 2: Report, 3: Volunteer, 4: Profile, 5: Donate
    val repository = SewaAppContainer.repository

    Scaffold(
        topBar = {
            if (selectedTab == 5) {
                // Donate Screen Custom App Bar
                TopAppBar(
                    title = { Text("Support Sewa Causes", fontSize = 18.sp) },
                    navigationIcon = {
                        IconButton(onClick = { selectedTab = 0 }) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            } else {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Routine of Sewa",
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = (-0.5).sp,
                            color = PrimaryIndigo
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },
        bottomBar = {
            if (selectedTab != 5) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(imageVector = Icons.Default.Campaign, contentDescription = "Track") },
                        label = { Text("Track", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Report") },
                        label = { Text("Report", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(imageVector = Icons.Default.Handshake, contentDescription = "Volunteer") },
                        label = { Text("Volunteer", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.12f)
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile") },
                        label = { Text("Profile", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryIndigo,
                            indicatorColor = PrimaryIndigo.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    repository = repository,
                    onNavigateToTab = { selectedTab = it }
                )
                1 -> TrackIssuesScreen(
                    repository = repository
                )
                2 -> ReportIssueScreen(
                    repository = repository,
                    onNavigateToTab = { selectedTab = it }
                )
                3 -> VolunteerScreen(
                    repository = repository
                )
                4 -> ProfileScreen(
                    repository = repository
                )
                5 -> DonateScreen(
                    repository = repository
                )
            }
        }
    }
}
