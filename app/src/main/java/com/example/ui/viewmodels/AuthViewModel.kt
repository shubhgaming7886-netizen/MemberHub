package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.data.models.MemberProfile
import com.example.data.repository.AuthRepository
import com.example.data.repository.AuthState
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(
    val authRepo: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<MemberProfile?> = authRepo.currentUser
    val authState: StateFlow<AuthState> = authRepo.authState

    fun login(email: String, pass: String, isAdmin: Boolean = false): Boolean {
        return authRepo.login(email, pass, isAdmin)
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        department: String,
        membershipId: String,
        pass: String
    ): AuthState {
        return authRepo.register(fullName, email, phone, department, membershipId, pass)
    }

    fun verifyEmail(email: String, code: String): Boolean {
        return authRepo.verifyEmail(email, code)
    }

    fun requestForgotPassword(email: String): String {
        return authRepo.requestForgotPassword(email)
    }

    fun updateProfile(updated: MemberProfile) {
        authRepo.updateProfile(updated)
    }

    fun logout() {
        authRepo.logout()
    }
}
