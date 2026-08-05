package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.models.AttendanceStatus
import com.example.ui.components.AttendanceStatusBadge
import com.example.ui.components.SearchAndFilterRow
import com.example.ui.viewmodels.AdminViewModel
import com.example.ui.viewmodels.MemberViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAttendanceScreen(
    adminViewModel: AdminViewModel,
    memberViewModel: MemberViewModel
) {
    val allAttendance by memberViewModel.attendanceList.collectAsState()
    val membersList by adminViewModel.membersList.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var showManualDialog by remember { mutableStateOf(false) }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val filteredRecords = allAttendance.filter { att ->
        val matchesSearch = att.memberName.contains(searchQuery, ignoreCase = true) ||
                att.date.contains(searchQuery, ignoreCase = true)
        val matchesFilter = if (selectedFilter.equals("All", ignoreCase = true)) true
        else att.status.name.equals(selectedFilter, ignoreCase = true)
        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Attendance Records (${allAttendance.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Button(
                onClick = { showManualDialog = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("admin_manual_attendance_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Manual Entry")
            }
        }

        SearchAndFilterRow(
            searchQuery = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search attendance by member name or date...",
            categories = listOf("All", "Present", "Late", "Excused"),
            selectedCategory = selectedFilter,
            onCategorySelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredRecords) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                text = record.memberName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Date: ${record.date} • Time: ${record.checkInTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Location/Mode: ${record.locationMode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        AttendanceStatusBadge(status = record.status)
                    }
                }
            }
        }
    }

    // Manual Attendance Dialog
    if (showManualDialog) {
        var selectedMemberId by remember { mutableStateOf(membersList.firstOrNull()?.id ?: "") }
        var selectedMemberName by remember { mutableStateOf(membersList.firstOrNull()?.fullName ?: "") }
        var status by remember { mutableStateOf(AttendanceStatus.PRESENT) }
        var notes by remember { mutableStateOf("Admin Manual Record") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Record Manual Attendance", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Select Member:", style = MaterialTheme.typography.labelMedium)
                    membersList.take(5).forEach { m ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = selectedMemberId == m.id,
                                onClick = {
                                    selectedMemberId = m.id
                                    selectedMemberName = m.fullName
                                }
                            )
                            Text(text = "${m.fullName} (${m.department})", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Status:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AttendanceStatus.entries.forEach { st ->
                            FilterChip(
                                selected = status == st,
                                onClick = { status = st },
                                label = { Text(st.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    adminViewModel.markManualAttendance(selectedMemberId, selectedMemberName, todayStr, timeNow, status, notes)
                    showManualDialog = false
                }) {
                    Text("Save Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
