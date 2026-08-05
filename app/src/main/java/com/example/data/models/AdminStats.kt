package com.example.data.models

data class AdminStats(
    val totalMembers: Int = 0,
    val activeMembers: Int = 0,
    val pendingApprovals: Int = 0,
    val todayAttendanceCount: Int = 0,
    val todayAttendancePercentage: Float = 0f,
    val openHelpRequests: Int = 0,
    val upcomingEventsCount: Int = 0,
    val activeNoticesCount: Int = 0
)
