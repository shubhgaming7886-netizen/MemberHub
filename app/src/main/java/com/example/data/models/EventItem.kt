package com.example.data.models

enum class RsvpStatus {
    GOING,
    INTERESTED,
    NOT_GOING,
    NONE
}

data class EventItem(
    val id: String,
    val title: String,
    val description: String,
    val venue: String,
    val date: String,
    val time: String,
    val category: String,
    val maxCapacity: Int = 100,
    val registeredCount: Int = 0,
    val posterUrl: String = "",
    val userRsvp: RsvpStatus = RsvpStatus.NONE
)
