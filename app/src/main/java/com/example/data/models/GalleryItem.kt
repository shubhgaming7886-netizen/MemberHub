package com.example.data.models

enum class MediaType {
    IMAGE,
    VIDEO
}

data class GalleryItem(
    val id: String,
    val title: String,
    val mediaType: MediaType = MediaType.IMAGE,
    val mediaUrl: String,
    val thumbnailUrl: String = "",
    val caption: String = "",
    val category: String = "Events",
    val createdAt: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)
