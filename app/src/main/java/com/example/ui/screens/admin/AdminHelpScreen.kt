package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.models.HelpRequest
import com.example.data.models.TicketStatus
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SearchAndFilterRow
import com.example.ui.components.TicketStatusBadge
import com.example.ui.viewmodels.AdminViewModel
import com.example.ui.viewmodels.MemberViewModel

@Composable
fun AdminHelpScreen(
    adminViewModel: AdminViewModel,
    memberViewModel: MemberViewModel
) {
    val helpRequests by memberViewModel.helpRequestsList.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var selectedTicket by remember { mutableStateOf<HelpRequest?>(null) }

    val filterOptions = listOf("All", "Open", "In Progress", "Resolved")

    val filteredTickets = helpRequests.filter { ticket ->
        val matchesSearch = ticket.subject.contains(searchQuery, ignoreCase = true) ||
                ticket.memberName.contains(searchQuery, ignoreCase = true) ||
                ticket.description.contains(searchQuery, ignoreCase = true)
        val matchesStatus = if (statusFilter.equals("All", ignoreCase = true)) true
        else ticket.status.name.replace("_", " ").equals(statusFilter, ignoreCase = true)
        matchesSearch && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SearchAndFilterRow(
            searchQuery = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search tickets by subject, member or issue...",
            categories = filterOptions,
            selectedCategory = statusFilter,
            onCategorySelected = { statusFilter = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredTickets) { ticket ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ticket_card_${ticket.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TicketStatusBadge(status = ticket.status)
                                PriorityBadge(priority = ticket.priority)
                            }
                            Text(
                                text = ticket.createdAt,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = ticket.subject,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Text(
                            text = "From: ${ticket.memberName} (${ticket.memberEmail}) • Category: ${ticket.category}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = ticket.description,
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (ticket.adminResponse.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Response: ${ticket.adminResponse}",
                                    modifier = Modifier.padding(8.dp),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { selectedTicket = ticket },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Comment, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Respond / Update Status")
                        }
                    }
                }
            }
        }
    }

    // Response Modal
    selectedTicket?.let { ticket ->
        var responseText by remember { mutableStateOf(ticket.adminResponse) }
        var newStatus by remember { mutableStateOf(ticket.status) }

        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            title = { Text("Update Ticket #${ticket.id.take(8)}") },
            text = {
                Column {
                    Text("Issue: ${ticket.subject}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Status:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TicketStatus.entries.forEach { st ->
                            FilterChip(
                                selected = newStatus == st,
                                onClick = { newStatus = st },
                                label = { Text(st.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = responseText,
                        onValueChange = { responseText = it },
                        label = { Text("Admin Response Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    adminViewModel.updateHelpRequestStatus(ticket.id, newStatus, responseText)
                    selectedTicket = null
                }) {
                    Text("Save Response")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTicket = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
