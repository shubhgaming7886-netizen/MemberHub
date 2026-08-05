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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.EventItem
import com.example.data.models.RsvpStatus
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SearchAndFilterRow
import com.example.ui.viewmodels.MemberViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberEventsScreen(
    viewModel: MemberViewModel
) {
    val eventsList by viewModel.eventsList.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedEventForDetail by remember { mutableStateOf<EventItem?>(null) }

    val categories = listOf("All", "Conference", "Volunteering", "Social")

    val filteredEvents = eventsList.filter { evt ->
        val matchesSearch = evt.title.contains(searchQuery, ignoreCase = true) ||
                evt.description.contains(searchQuery, ignoreCase = true) ||
                evt.venue.contains(searchQuery, ignoreCase = true)
        val matchesCat = if (selectedCategory.equals("All", ignoreCase = true)) true
        else evt.category.equals(selectedCategory, ignoreCase = true)
        matchesSearch && matchesCat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SearchAndFilterRow(
            searchQuery = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Search upcoming events & summits...",
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredEvents.isEmpty()) {
            EmptyStateView(
                title = "No Events Found",
                description = "There are no events matching your search criteria.",
                icon = Icons.Default.Event
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredEvents) { event ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_item_card_${event.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column {
                            // Poster image header
                            if (event.posterUrl.isNotBlank()) {
                                AsyncImage(
                                    model = event.posterUrl,
                                    contentDescription = event.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = event.category.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = "${event.registeredCount} / ${event.maxCapacity} Attending",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${event.date} • ${event.time}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = event.venue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = event.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Divider()

                                Spacer(modifier = Modifier.height(10.dp))

                                // RSVP Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Your RSVP:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = event.userRsvp == RsvpStatus.GOING,
                                            onClick = { viewModel.updateEventRsvp(event.id, RsvpStatus.GOING) },
                                            label = { Text("Going") },
                                            leadingIcon = {
                                                if (event.userRsvp == RsvpStatus.GOING) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                                }
                                            },
                                            modifier = Modifier.testTag("rsvp_going_${event.id}")
                                        )
                                        FilterChip(
                                            selected = event.userRsvp == RsvpStatus.INTERESTED,
                                            onClick = { viewModel.updateEventRsvp(event.id, RsvpStatus.INTERESTED) },
                                            label = { Text("Interested") },
                                            modifier = Modifier.testTag("rsvp_interested_${event.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
