package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.repository.AdminRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.MemberRepository
import com.example.navigation.AppNavigation
import com.example.ui.theme.MemberHubTheme
import com.example.ui.viewmodels.AdminViewModel
import com.example.ui.viewmodels.AuthViewModel
import com.example.ui.viewmodels.MemberViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authRepo = AuthRepository()
        val memberRepo = MemberRepository()
        val adminRepo = AdminRepository(memberRepo)

        val authViewModel = AuthViewModel(authRepo)
        val memberViewModel = MemberViewModel(memberRepo)
        val adminViewModel = AdminViewModel(adminRepo)

        setContent {
            MemberHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        authViewModel = authViewModel,
                        memberViewModel = memberViewModel,
                        adminViewModel = adminViewModel
                    )
                }
            }
        }
    }
}

