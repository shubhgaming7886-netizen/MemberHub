package com.example.data.models

enum class UserRole {
    MEMBER,
    ADMIN
}

enum class MemberStatus {
    ACTIVE,
    PENDING,
    SUSPENDED
}

data class MemberProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val department: String,
    val membershipId: String,
    val role: UserRole = UserRole.MEMBER,
    val status: MemberStatus = MemberStatus.ACTIVE,
    val joinedDate: String,
    val avatarUrl: String = "",
    val bio: String = ""
)
