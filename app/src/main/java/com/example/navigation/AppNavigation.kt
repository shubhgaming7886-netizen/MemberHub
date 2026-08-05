package com.example.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.models.UserRole
import com.example.ui.components.MemberHubBottomBar
import com.example.ui.components.MemberHubTopBar
import com.example.ui.components.NavItem
import com.example.ui.screens.admin.*
import com.example.ui.screens.auth.*
import com.example.ui.screens.member.*
import com.example.ui.viewmodels.AdminViewModel
import com.example.ui.viewmodels.AuthViewModel
import com.example.ui.viewmodels.MemberViewModel

sealed class ScreenRoute {
    object Login : ScreenRoute()
    object Register : ScreenRoute()
    data class EmailVerify(val email: String) : ScreenRoute()
    object ForgotPassword : ScreenRoute()
    object MemberMain : ScreenRoute()
    object AdminMain : ScreenRoute()
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    memberViewModel: MemberViewModel,
    adminViewModel: AdminViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    var currentScreen by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Login) }

    // Selected tabs for shells
    var selectedMemberTab by remember { mutableStateOf<NavItem>(NavItem.MemberHome) }
    var selectedAdminTab by remember { mutableStateOf<NavItem>(NavItem.AdminHome) }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            is ScreenRoute.Login -> {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { currentScreen = ScreenRoute.Register },
                    onNavigateToForgotPass = { currentScreen = ScreenRoute.ForgotPassword },
                    onLoginSuccess = { role ->
                        if (role == UserRole.ADMIN) {
                            currentScreen = ScreenRoute.AdminMain
                        } else {
                            currentScreen = ScreenRoute.MemberMain
                        }
                    }
                )
            }

            is ScreenRoute.Register -> {
                EmailRegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { currentScreen = ScreenRoute.Login },
                    onNavigateToVerification = { email ->
                        currentScreen = ScreenRoute.EmailVerify(email)
                    }
                )
            }

            is ScreenRoute.EmailVerify -> {
                EmailVerifyScreen(
                    email = screen.email,
                    viewModel = authViewModel,
                    onVerificationSuccess = {
                        currentScreen = ScreenRoute.MemberMain
                    }
                )
            }

            is ScreenRoute.ForgotPassword -> {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onBackToLogin = { currentScreen = ScreenRoute.Login }
                )
            }

            is ScreenRoute.MemberMain -> {
                val member = currentUser
                if (member == null) {
                    currentScreen = ScreenRoute.Login
                } else {
                    Scaffold(
                        topBar = {
                            MemberHubTopBar(
                                title = selectedMemberTab.title,
                                subtitle = "Member Portal • ${member.department}",
                                userRole = UserRole.MEMBER,
                                onProfileClick = { selectedMemberTab = NavItem.MemberProfile }
                            )
                        },
                        bottomBar = {
                            MemberHubBottomBar(
                                currentRoute = selectedMemberTab.route,
                                userRole = UserRole.MEMBER,
                                onNavigate = { route ->
                                    when (route) {
                                        NavItem.MemberHome.route -> selectedMemberTab = NavItem.MemberHome
                                        NavItem.MemberAttendance.route -> selectedMemberTab = NavItem.MemberAttendance
                                        NavItem.MemberNotices.route -> selectedMemberTab = NavItem.MemberNotices
                                        NavItem.MemberEvents.route -> selectedMemberTab = NavItem.MemberEvents
                                        NavItem.MemberGallery.route -> selectedMemberTab = NavItem.MemberGallery
                                        NavItem.MemberHelp.route -> selectedMemberTab = NavItem.MemberHelp
                                        NavItem.MemberProfile.route -> selectedMemberTab = NavItem.MemberProfile
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (selectedMemberTab) {
                                is NavItem.MemberHome -> MemberHomeScreen(
                                    member = member,
                                    viewModel = memberViewModel,
                                    onNavigateToAttendance = { selectedMemberTab = NavItem.MemberAttendance },
                                    onNavigateToNotices = { selectedMemberTab = NavItem.MemberNotices },
                                    onNavigateToEvents = { selectedMemberTab = NavItem.MemberEvents },
                                    onNavigateToGallery = { selectedMemberTab = NavItem.MemberGallery },
                                    onNavigateToHelp = { selectedMemberTab = NavItem.MemberHelp }
                                )
                                is NavItem.MemberAttendance -> MemberAttendanceScreen(
                                    member = member,
                                    viewModel = memberViewModel
                                )
                                is NavItem.MemberNotices -> MemberNoticesScreen(
                                    viewModel = memberViewModel
                                )
                                is NavItem.MemberEvents -> MemberEventsScreen(
                                    viewModel = memberViewModel
                                )
                                is NavItem.MemberGallery -> MemberGalleryScreen(
                                    viewModel = memberViewModel
                                )
                                is NavItem.MemberHelp -> MemberHelpScreen(
                                    member = member,
                                    viewModel = memberViewModel
                                )
                                is NavItem.MemberProfile -> MemberProfileScreen(
                                    member = member,
                                    authViewModel = authViewModel,
                                    onNavigateToSettings = { selectedMemberTab = NavItem.MemberProfile }
                                )
                                is NavItem.AdminHome -> MemberHomeScreen(
                                    member = member,
                                    viewModel = memberViewModel,
                                    onNavigateToAttendance = { selectedMemberTab = NavItem.MemberAttendance },
                                    onNavigateToNotices = { selectedMemberTab = NavItem.MemberNotices },
                                    onNavigateToEvents = { selectedMemberTab = NavItem.MemberEvents },
                                    onNavigateToGallery = { selectedMemberTab = NavItem.MemberGallery },
                                    onNavigateToHelp = { selectedMemberTab = NavItem.MemberHelp }
                                )
                                else -> MemberHomeScreen(
                                    member = member,
                                    viewModel = memberViewModel,
                                    onNavigateToAttendance = { selectedMemberTab = NavItem.MemberAttendance },
                                    onNavigateToNotices = { selectedMemberTab = NavItem.MemberNotices },
                                    onNavigateToEvents = { selectedMemberTab = NavItem.MemberEvents },
                                    onNavigateToGallery = { selectedMemberTab = NavItem.MemberGallery },
                                    onNavigateToHelp = { selectedMemberTab = NavItem.MemberHelp }
                                )
                            }
                        }
                    }
                }
            }

            is ScreenRoute.AdminMain -> {
                Scaffold(
                    topBar = {
                        MemberHubTopBar(
                            title = selectedAdminTab.title,
                            subtitle = "Admin Console • Elevated Access",
                            userRole = UserRole.ADMIN,
                            onProfileClick = { selectedAdminTab = NavItem.AdminHome }
                        )
                    },
                    bottomBar = {
                        MemberHubBottomBar(
                            currentRoute = selectedAdminTab.route,
                            userRole = UserRole.ADMIN,
                            onNavigate = { route ->
                                when (route) {
                                    NavItem.AdminHome.route -> selectedAdminTab = NavItem.AdminHome
                                    NavItem.AdminMembers.route -> selectedAdminTab = NavItem.AdminMembers
                                    NavItem.AdminAttendance.route -> selectedAdminTab = NavItem.AdminAttendance
                                    NavItem.AdminNotices.route -> selectedAdminTab = NavItem.AdminNotices
                                    NavItem.AdminEvents.route -> selectedAdminTab = NavItem.AdminEvents
                                    NavItem.AdminGallery.route -> selectedAdminTab = NavItem.AdminGallery
                                    NavItem.AdminHelp.route -> selectedAdminTab = NavItem.AdminHelp
                                    NavItem.AdminSchema.route -> selectedAdminTab = NavItem.AdminSchema
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (selectedAdminTab) {
                            is NavItem.AdminHome -> AdminHomeScreen(
                                viewModel = adminViewModel,
                                onNavigateToMembers = { selectedAdminTab = NavItem.AdminMembers },
                                onNavigateToAttendance = { selectedAdminTab = NavItem.AdminAttendance },
                                onNavigateToHelp = { selectedAdminTab = NavItem.AdminHelp },
                                onNavigateToNotices = { selectedAdminTab = NavItem.AdminNotices }
                            )
                            is NavItem.AdminMembers -> AdminMembersScreen(
                                viewModel = adminViewModel
                            )
                            is NavItem.AdminAttendance -> AdminAttendanceScreen(
                                adminViewModel = adminViewModel,
                                memberViewModel = memberViewModel
                            )
                            is NavItem.AdminNotices -> AdminNoticesScreen(
                                adminViewModel = adminViewModel,
                                memberViewModel = memberViewModel
                            )
                            is NavItem.AdminEvents -> AdminEventsScreen(
                                adminViewModel = adminViewModel,
                                memberViewModel = memberViewModel
                            )
                            is NavItem.AdminGallery -> AdminGalleryScreen(
                                adminViewModel = adminViewModel,
                                memberViewModel = memberViewModel
                            )
                            is NavItem.AdminHelp -> AdminHelpScreen(
                                adminViewModel = adminViewModel,
                                memberViewModel = memberViewModel
                            )
                            is NavItem.AdminSchema -> AdminSqlMigrationScreen()
                            else -> AdminHomeScreen(
                                viewModel = adminViewModel,
                                onNavigateToMembers = { selectedAdminTab = NavItem.AdminMembers },
                                onNavigateToAttendance = { selectedAdminTab = NavItem.AdminAttendance },
                                onNavigateToHelp = { selectedAdminTab = NavItem.AdminHelp },
                                onNavigateToNotices = { selectedAdminTab = NavItem.AdminNotices }
                            )
                        }
                    }
                }
            }
        }
    }
}
