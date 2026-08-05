package com.example.data.models

enum class AttendanceStatus {
    PRESENT,
    LATE,
    EXCUSED,
    ABSENT
}

data class AttendanceRecord(
    val id: String,
    val memberId: String,
    val memberName: String,
    val date: String, // YYYY-MM-DD
    val checkInTime: String, // HH:mm AM/PM
    val status: AttendanceStatus = AttendanceStatus.PRESENT,
    val locationMode: String = "Main Office",
    val notes: String = ""
)
