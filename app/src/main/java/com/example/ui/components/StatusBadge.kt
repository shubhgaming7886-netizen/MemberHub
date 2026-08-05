package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*

@Composable
fun AttendanceStatusBadge(status: AttendanceStatus) {
    val (bgColor, textColor, text) = when (status) {
        AttendanceStatus.PRESENT -> Triple(Color(0xFFE6F4EA), Color(0xFF137333), "Present")
        AttendanceStatus.LATE -> Triple(Color(0xFFFEF7E0), Color(0xFFB06000), "Late")
        AttendanceStatus.EXCUSED -> Triple(Color(0xFFE8F0FE), Color(0xFF1A73E8), "Excused")
        AttendanceStatus.ABSENT -> Triple(Color(0xFFFCE8E6), Color(0xFFC5221F), "Absent")
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        ),
        color = textColor,
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
fun MemberStatusBadge(status: MemberStatus) {
    val (bgColor, textColor, text) = when (status) {
        MemberStatus.ACTIVE -> Triple(Color(0xFFE6F4EA), Color(0xFF137333), "Active")
        MemberStatus.PENDING -> Triple(Color(0xFFFEF7E0), Color(0xFFB06000), "Pending")
        MemberStatus.SUSPENDED -> Triple(Color(0xFFFCE8E6), Color(0xFFC5221F), "Suspended")
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        ),
        color = textColor,
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
fun PriorityBadge(priority: PriorityLevel) {
    val (bgColor, textColor, text) = when (priority) {
        PriorityLevel.HIGH -> Triple(Color(0xFFFCE8E6), Color(0xFFC5221F), "HIGH")
        PriorityLevel.MEDIUM -> Triple(Color(0xFFFEF7E0), Color(0xFFB06000), "MEDIUM")
        PriorityLevel.NORMAL -> Triple(Color(0xFFE8F0FE), Color(0xFF1A73E8), "NORMAL")
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        ),
        color = textColor,
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
fun TicketStatusBadge(status: TicketStatus) {
    val (bgColor, textColor, text) = when (status) {
        TicketStatus.OPEN -> Triple(Color(0xFFFEF7E0), Color(0xFFB06000), "Open")
        TicketStatus.IN_PROGRESS -> Triple(Color(0xFFE8F0FE), Color(0xFF1A73E8), "In Progress")
        TicketStatus.RESOLVED -> Triple(Color(0xFFE6F4EA), Color(0xFF137333), "Resolved")
        TicketStatus.CLOSED -> Triple(Color(0xFFF1F3F4), Color(0xFF5F6368), "Closed")
    }

    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        ),
        color = textColor,
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
