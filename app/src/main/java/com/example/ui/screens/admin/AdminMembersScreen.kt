package com.example.ui.screens.admin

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
import com.example.data.models.MemberProfile
import com.example.data.models.MemberStatus
import com.example.data.models.UserRole
import com.example.ui.components.MemberStatusBadge
import com.example.ui.components.SearchAndFilterRow
import com.example.ui.viewmodels.AdminViewModel

@Composable
fun AdminMembersScreen(
    viewModel: AdminViewModel
) {
    val membersList by viewModel.membersList.collectAsState()
    val searchQuery by viewModel.memberQuery.collectAsState()
    val statusFilter by viewModel.memberStatusFilter.collectAsState()

    var memberToEdit by remember { mutableStateOf<MemberProfile?>(null) }
    var memberToDelete by remember { mutableStateOf<MemberProfile?>(null) }

    val filterOptions = listOf("All", "Active", "Pending", "Suspended")

    val filteredMembers = membersList.filter { member ->
        val matchesSearch = member.fullName.contains(searchQuery, ignoreCase = true) ||
                member.email.contains(searchQuery, ignoreCase = true) ||
                member.membershipId.contains(searchQuery, ignoreCase = true) ||
                member.department.contains(searchQuery, ignoreCase = true)
        val matchesStatus = if (statusFilter.equals("All", ignoreCase = true)) true
        else member.status.name.equals(statusFilter, ignoreCase = true)
        matchesSearch && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SearchAndFilterRow(
            searchQuery = searchQuery,
            onQueryChange = { viewModel.updateMemberQuery(it) },
            placeholder = "Search members by name, email, ID, department...",
            categories = filterOptions,
            selectedCategory = statusFilter,
            onCategorySelected = { viewModel.updateMemberStatusFilter(it) }
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredMembers) { member ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_member_card_${member.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = member.fullName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    if (member.role == UserRole.ADMIN) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "ADMIN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${member.email} • ID: ${member.membershipId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Dept: ${member.department} • Joined: ${member.joinedDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            MemberStatusBadge(status = member.status)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Admin Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (member.status == MemberStatus.PENDING) {
                                Button(
                                    onClick = { viewModel.approveMember(member.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Approve")
                                }
                            }

                            OutlinedButton(
                                onClick = { memberToEdit = member },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Role/Status")
                            }

                            IconButton(onClick = { memberToDelete = member }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete member", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Member Role & Status Modal Dialog
    memberToEdit?.let { member ->
        var selectedRole by remember { mutableStateOf(member.role) }
        var selectedStatus by remember { mutableStateOf(member.status) }

        AlertDialog(
            onDismissRequest = { memberToEdit = null },
            title = { Text("Edit Member Permissions", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Member: ${member.fullName} (${member.email})", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("User Role:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserRole.entries.forEach { r ->
                            FilterChip(
                                selected = selectedRole == r,
                                onClick = { selectedRole = r },
                                label = { Text(r.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Account Status:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MemberStatus.entries.forEach { s ->
                            FilterChip(
                                selected = selectedStatus == s,
                                onClick = { selectedStatus = s },
                                label = { Text(s.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateMemberRole(member.id, selectedRole)
                    viewModel.updateMemberStatus(member.id, selectedStatus)
                    memberToEdit = null
                }) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToEdit = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Member Confirmation
    memberToDelete?.let { member ->
        AlertDialog(
            onDismissRequest = { memberToDelete = null },
            title = { Text("Delete Member") },
            text = { Text("Are you sure you want to remove ${member.fullName} (${member.email}) from the directory?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteMember(member.id)
                        memberToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { memberToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
