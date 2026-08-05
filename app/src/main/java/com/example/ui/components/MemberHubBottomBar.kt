package com.example.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.UserRole

sealed class NavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val tag: String
) {
    // Member routes
    object MemberHome : NavItem("member_home", "Home", Icons.Default.Home, "nav_member_home")
    object MemberAttendance : NavItem("member_attendance", "Attendance", Icons.Default.CheckCircle, "nav_member_attendance")
    object MemberNotices : NavItem("member_notices", "Notices", Icons.Default.Notifications, "nav_member_notices")
    object MemberEvents : NavItem("member_events", "Events", Icons.Default.Event, "nav_member_events")
    object MemberGallery : NavItem("member_gallery", "Gallery", Icons.Default.Collections, "nav_member_gallery")
    object MemberHelp : NavItem("member_help", "Help", Icons.Default.HelpCenter, "nav_member_help")
    object MemberProfile : NavItem("member_profile", "Profile", Icons.Default.Person, "nav_member_profile")

    // Admin routes
    object AdminHome : NavItem("admin_home", "Dashboard", Icons.Default.Dashboard, "nav_admin_home")
    object AdminMembers : NavItem("admin_members", "Members", Icons.Default.People, "nav_admin_members")
    object AdminAttendance : NavItem("admin_attendance", "Attendance", Icons.Default.FactCheck, "nav_admin_attendance")
    object AdminNotices : NavItem("admin_notices", "Notices", Icons.Default.Campaign, "nav_admin_notices")
    object AdminEvents : NavItem("admin_events", "Events", Icons.Default.EventNote, "nav_admin_events")
    object AdminGallery : NavItem("admin_gallery", "Gallery", Icons.Default.PermMedia, "nav_admin_gallery")
    object AdminHelp : NavItem("admin_help", "Tickets", Icons.Default.ConfirmationNumber, "nav_admin_help")
    object AdminSchema : NavItem("admin_schema", "SQL DB", Icons.Default.Storage, "nav_admin_schema")
}

@Composable
fun MemberHubBottomBar(
    currentRoute: String,
    userRole: UserRole,
    onNavigate: (String) -> Unit
) {
    val items = if (userRole == UserRole.ADMIN) {
        listOf(
            NavItem.AdminHome,
            NavItem.AdminMembers,
            NavItem.AdminAttendance,
            NavItem.AdminNotices,
            NavItem.AdminEvents,
            NavItem.AdminGallery,
            NavItem.AdminHelp,
            NavItem.AdminSchema
        )
    } else {
        listOf(
            NavItem.MemberHome,
            NavItem.MemberAttendance,
            NavItem.MemberNotices,
            NavItem.MemberEvents,
            NavItem.MemberGallery,
            NavItem.MemberHelp,
            NavItem.MemberProfile
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val scrollState = rememberScrollState()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                
                Surface(
                    onClick = { onNavigate(item.route) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .testTag(item.tag)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.size(22.dp),
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
