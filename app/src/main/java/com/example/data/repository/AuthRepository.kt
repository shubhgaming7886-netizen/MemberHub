package com.example.data.repository

import com.example.data.models.MemberProfile
import com.example.data.models.MemberStatus
import com.example.data.models.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val member: MemberProfile) : AuthState()
    data class VerificationRequired(val email: String, val memberId: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthRepository {

    private val _currentUser = MutableStateFlow<MemberProfile?>(
        // Default seed demo member
        MemberProfile(
            id = "mem_001",
            email = "alex.member@memberhub.org",
            fullName = "Alex Mercer",
            phone = "+1 (555) 234-5678",
            department = "Engineering",
            membershipId = "MH-88201",
            role = UserRole.MEMBER,
            status = MemberStatus.ACTIVE,
            joinedDate = "2024-01-15",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300",
            bio = "Senior Software Engineer & Tech Community Lead."
        )
    )
    val currentUser: StateFlow<MemberProfile?> = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(
        AuthState.Authenticated(_currentUser.value!!)
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Default admin account
    val defaultAdmin = MemberProfile(
        id = "admin_001",
        email = "admin@memberhub.org",
        fullName = "Sarah Jenkins (Admin)",
        phone = "+1 (555) 987-6543",
        department = "Executive Board",
        membershipId = "MH-ADM01",
        role = UserRole.ADMIN,
        status = MemberStatus.ACTIVE,
        joinedDate = "2023-05-10",
        avatarUrl = "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=300",
        bio = "System Administrator & Managing Director."
    )

    fun login(email: String, pass: String, isAdminLogin: Boolean = false): Boolean {
        if (email.isBlank() || pass.isBlank()) return false
        
        if (isAdminLogin || email.lowercase().contains("admin")) {
            _currentUser.value = defaultAdmin
            _authState.value = AuthState.Authenticated(defaultAdmin)
            return true
        }

        val existing = _currentUser.value
        val member = if (existing != null && existing.email.equals(email, ignoreCase = true)) {
            existing
        } else {
            MemberProfile(
                id = "mem_" + System.currentTimeMillis().toString().takeLast(6),
                email = email,
                fullName = email.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() },
                phone = "+1 (555) 123-4567",
                department = "Operations",
                membershipId = "MH-" + (10000..99999).random(),
                role = UserRole.MEMBER,
                status = MemberStatus.ACTIVE,
                joinedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                bio = "Active Member of MemberHub."
            )
        }
        
        _currentUser.value = member
        _authState.value = AuthState.Authenticated(member)
        return true
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        department: String,
        membershipId: String,
        pass: String
    ): AuthState {
        if (fullName.isBlank() || email.isBlank() || pass.isBlank()) {
            return AuthState.Error("Please fill in all required fields.")
        }
        
        val newMember = MemberProfile(
            id = "mem_" + System.currentTimeMillis(),
            email = email,
            fullName = fullName,
            phone = phone.ifBlank { "+1 (555) 000-0000" },
            department = department.ifBlank { "General" },
            membershipId = membershipId.ifBlank { "MH-" + (10000..99999).random() },
            role = UserRole.MEMBER,
            status = MemberStatus.PENDING,
            joinedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            bio = "Newly registered member."
        )

        _currentUser.value = newMember
        _authState.value = AuthState.VerificationRequired(email, newMember.id)
        return _authState.value
    }

    fun verifyEmail(email: String, code: String): Boolean {
        if (code.length >= 4) {
            val user = _currentUser.value?.copy(status = MemberStatus.ACTIVE)
            if (user != null) {
                _currentUser.value = user
                _authState.value = AuthState.Authenticated(user)
                return true
            }
        }
        return false
    }

    fun requestForgotPassword(email: String): String {
        return "Password reset link sent to $email. Please check your inbox."
    }

    fun updateProfile(updated: MemberProfile) {
        _currentUser.value = updated
        _authState.value = AuthState.Authenticated(updated)
    }

    fun logout() {
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }
}
