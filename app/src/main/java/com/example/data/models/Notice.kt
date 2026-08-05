package com.example.data.models

enum class PriorityLevel {
    HIGH,
    MEDIUM,
    NORMAL
}

data class Notice(
    val id: String,
    val title: String,
    val content: String,
    val category: String, // General, Urgent, Event, Maintenance, Finance
    val priority: PriorityLevel = PriorityLevel.NORMAL,
    val targetDepartment: String = "All",
    val createdBy: String = "Admin",
    val createdAt: String,
    val isRead: Boolean = false
)
