package com.example.data.models

enum class TicketStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}

data class HelpRequest(
    val id: String,
    val memberId: String,
    val memberName: String,
    val memberEmail: String,
    val subject: String,
    val category: String, // IT Support, Membership, Facility, Finance, General
    val priority: PriorityLevel = PriorityLevel.NORMAL,
    val status: TicketStatus = TicketStatus.OPEN,
    val description: String,
    val adminResponse: String = "",
    val createdAt: String,
    val updatedAt: String
)
