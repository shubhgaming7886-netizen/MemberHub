package com.example.ui.screens.member

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.MemberProfile
import com.example.ui.components.AttendanceStatusBadge
import com.example.ui.components.StatCard
import com.example.ui.viewmodels.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberAttendanceScreen(
    member: MemberProfile,
    viewModel: MemberViewModel
) {
    val attendanceList by viewModel.attendanceList.collectAsState()
    val filter by viewModel.attendanceStatusFilter.collectAsState()

    var locationMode by remember { mutableStateOf("Main Office") }
    var notes by remember { mutableStateOf("") }
    var expandedMode by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val checkedInToday = viewModel.hasCheckedInToday(member.id)
    val todayRecord = viewModel.getTodayRecord(member.id)

    val memberRecords = attendanceList.filter { it.memberId == member.id }
    val filteredRecords = memberRecords.filter { record ->
        if (filter.equals("All", ignoreCase = true)) true
        else record.status.name.equals(filter, ignoreCase = true)
    }

    val totalDays = memberRecords.size.coerceAtLeast(1)
    val presentCount = memberRecords.count { it.status.name == "PRESENT" }
    val attendancePercentage = ((presentCount.toFloat() / totalDays.toFloat()) * 100).toInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Attendance Rate Stat Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Monthly Attendance Rate",
                    value = "$attendancePercentage%",
                    icon = Icons.Default.PieChart,
                    color = MaterialTheme.colorScheme.primary,
                    subValue = "$presentCount of $totalDays days present",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Check-ins",
                    value = "${memberRecords.size}",
                    icon = Icons.Default.EventAvailable,
                    color = MaterialTheme.colorScheme.tertiary,
                    subValue = "Logged records",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Check-In Form / Today's Attendance Lock Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("attendance_checkin_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (checkedInToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (checkedInToday) Icons.Default.LockClock else Icons.Default.HowToReg,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Today's Attendance",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        if (checkedInToday && todayRecord != null) {
                            AttendanceStatusBadge(status = todayRecord.status)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (checkedInToday && todayRecord != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "✅ Check-in Recorded For Today",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Time: ${todayRecord.checkInTime}  •  Location: ${todayRecord.locationMode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Attendance rule: Each member can check in strictly ONCE per day.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    } else {
                        // Unrecorded -> Show Location Dropdown & Notes & Submit Button
                        ExposedDropdownMenuBox(
                            expanded = expandedMode,
                            onExpandedChange = { expandedMode = !expandedMode },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = locationMode,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Location / Working Mode") },
                                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMode) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expandedMode,
                                onDismissRequest = { expandedMode = false }
                            ) {
                                listOf("Main Office", "Branch Campus", "Field Work", "Remote / WFH").forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode) },
                                        onClick = {
                                            locationMode = mode
                                            expandedMode = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Check-in Notes (Optional)") },
                            placeholder = { Text("e.g. Traffic delay, client site") },
                            leadingIcon = { Icon(Icons.Default.Notes, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val (success, msg) = viewModel.markAttendanceToday(
                                    member.id,
                                    member.fullName,
                                    locationMode,
                                    notes
                                )
                                snackbarMessage = msg
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("attendance_submit_checkin_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RECORD ATTENDANCE TODAY", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (snackbarMessage != null) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = snackbarMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { snackbarMessage = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }
            }
        }

        // Attendance History Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Attendance History",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                // Filter chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Present", "Late", "Excused").forEach { statusName ->
                        FilterChip(
                            selected = filter.equals(statusName, ignoreCase = true),
                            onClick = { viewModel.updateAttendanceFilter(statusName) },
                            label = { Text(statusName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        if (filteredRecords.isEmpty()) {
            item {
                Text(
                    text = "No attendance records found for filter '$filter'.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            items(filteredRecords) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = record.date,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Checked in at ${record.checkInTime} • ${record.locationMode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (record.notes.isNotBlank()) {
                                Text(
                                    text = "Note: ${record.notes}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        AttendanceStatusBadge(status = record.status)
                    }
                }
            }
        }
    }
}
