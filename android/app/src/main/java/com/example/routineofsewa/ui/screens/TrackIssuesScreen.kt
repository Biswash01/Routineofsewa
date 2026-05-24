package com.example.routineofsewa.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.routineofsewa.data.ProblemReport
import com.example.routineofsewa.data.SewaRepository
import com.example.routineofsewa.theme.PrimaryIndigo
import com.example.routineofsewa.theme.SecondaryTeal
import com.example.routineofsewa.ui.components.GlassCard
import com.example.routineofsewa.ui.components.SewaButton
import com.example.routineofsewa.ui.components.SewaTextField
import com.example.routineofsewa.ui.components.StatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackIssuesScreen(
    repository: SewaRepository,
    modifier: Modifier = Modifier
) {
    val reports by repository.reports.collectAsState()
    val user by repository.currentUser.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: All, 1: Pending, 2: In-Progress, 3: Resolved
    val tabs = listOf("All", "Pending", "In-Progress", "Resolved")

    val filteredReports = remember(reports, selectedTab) {
        when (selectedTab) {
            1 -> reports.filter { it.status.lowercase() == "pending" }
            2 -> reports.filter { it.status.lowercase() == "in-progress" || it.status.lowercase() == "investigating" }
            3 -> reports.filter { it.status.lowercase() == "resolved" }
            else -> reports
        }
    }

    var expandedReportId by remember { mutableStateOf<String?>(null) }
    var showAdminUpdateDialog by remember { mutableStateOf<ProblemReport?>(null) }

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
                    text = "Track Civic Issues",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Monitor active neighborhood tickets, upvote to raise urgency, and track live resolutions.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 18.sp
                )
            }
        }

        // --- FILTER SEGMENTED TAB ---
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 20.dp,
            containerColor = Color.Transparent,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = PrimaryIndigo
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    },
                    selectedContentColor = PrimaryIndigo,
                    unselectedContentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- TICKETS LIST ---
        if (filteredReports.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No tickets in this section",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredReports) { report ->
                    val isExpanded = expandedReportId == report.id
                    TrackReportItem(
                        report = report,
                        userId = user.id,
                        isExpanded = isExpanded,
                        onCardClick = {
                            expandedReportId = if (isExpanded) null else report.id
                        },
                        onUpvote = { repository.toggleUpvoteReport(report.id) },
                        isAdmin = user.role == "admin" || user.role == "volunteer",
                        onAddUpdateClick = { showAdminUpdateDialog = report },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }

    // --- ADMIN ACTION UPDATE DIALOG ---
    val activeReport = showAdminUpdateDialog
    if (activeReport != null) {
        var updateMessage by remember { mutableStateOf("") }
        var nextStatus by remember { mutableStateOf(activeReport.status) }
        val statusOptions = listOf("pending", "investigating", "in-progress", "resolved", "dismissed")

        Dialog(onDismissRequest = { showAdminUpdateDialog = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Sewa Work logs update",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "Report: ${activeReport.title}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryIndigo
                    )

                    // Status Dropdown selector
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Status update",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            statusOptions.forEach { statusOpt ->
                                val isSelected = nextStatus == statusOpt
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryIndigo else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                        .clickable { nextStatus = statusOpt }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = statusOpt,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    SewaTextField(
                        value = updateMessage,
                        onValueChange = { updateMessage = it },
                        label = "Log description *",
                        placeholder = "e.g. Dispatched plumbing unit with replacement joints...",
                        singleLine = false,
                        minLines = 3
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAdminUpdateDialog = null }) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (updateMessage.isNotBlank()) {
                                    repository.addReportUpdate(
                                        reportId = activeReport.id,
                                        message = updateMessage,
                                        newStatus = nextStatus
                                    )
                                    showAdminUpdateDialog = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal)
                        ) {
                            Text("Publish Update")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackReportItem(
    report: ProblemReport,
    userId: String,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onUpvote: () -> Unit,
    isAdmin: Boolean,
    onAddUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val upvoted = report.upvotedBy.contains(userId)

    GlassCard(
        modifier = modifier.clickable { onCardClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = report.category.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            StatusBadge(status = report.status)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = report.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = report.location,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = report.description,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Reported by ${report.reporterName}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isAdmin) {
                    IconButton(
                        onClick = { onAddUpdateClick() },
                        modifier = Modifier
                            .size(30.dp)
                            .background(SecondaryTeal.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditCalendar,
                            contentDescription = null,
                            tint = SecondaryTeal,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onUpvote()
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (upvoted) PrimaryIndigo else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                        contentColor = if (upvoted) Color.White else MaterialTheme.colorScheme.onBackground
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${report.upvotes}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- EXPANDABLE TIMELINE LOGS ---
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Resolution Timeline & Updates",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (report.updates.isEmpty()) {
                    Text(
                        text = "Ticket queued. Waiting for municipal engineer assignment and local verification audit.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                } else {
                    report.updates.forEachIndexed { uIdx, update ->
                        TimelineNode(
                            date = update.date,
                            message = update.message,
                            isFirst = uIdx == 0,
                            isLast = uIdx == report.updates.lastIndex
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineNode(
    date: String,
    message: String,
    isFirst: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SecondaryTeal)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(40.dp)
                        .background(SecondaryTeal.copy(alpha = 0.3f))
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = date,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
            Text(
                text = message,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
