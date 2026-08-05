package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.data.models.*
import com.example.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminViewModel(
    val adminRepo: AdminRepository
) : ViewModel() {

    val membersList: StateFlow<List<MemberProfile>> = adminRepo.membersList

    // Filters for member search
    private val _memberQuery = MutableStateFlow("")
    val memberQuery = _memberQuery.asStateFlow()

    private val _memberStatusFilter = MutableStateFlow("All")
    val memberStatusFilter = _memberStatusFilter.asStateFlow()

    fun updateMemberQuery(q: String) { _memberQuery.value = q }
    fun updateMemberStatusFilter(f: String) { _memberStatusFilter.value = f }

    fun approveMember(memberId: String) { adminRepo.approveMember(memberId) }
    fun updateMemberRole(memberId: String, newRole: UserRole) { adminRepo.updateMemberRole(memberId, newRole) }
    fun updateMemberStatus(memberId: String, newStatus: MemberStatus) { adminRepo.updateMemberStatus(memberId, newStatus) }
    fun deleteMember(memberId: String) { adminRepo.deleteMember(memberId) }

    fun markManualAttendance(
        memberId: String,
        memberName: String,
        date: String,
        time: String,
        status: AttendanceStatus,
        notes: String
    ) {
        adminRepo.markManualAttendance(memberId, memberName, date, time, status, notes)
    }

    fun createNotice(title: String, content: String, category: String, priority: PriorityLevel, targetDept: String) {
        adminRepo.createNotice(title, content, category, priority, targetDept)
    }

    fun deleteNotice(noticeId: String) {
        adminRepo.deleteNotice(noticeId)
    }

    fun createEvent(title: String, description: String, venue: String, date: String, time: String, category: String, capacity: Int, posterUrl: String) {
        adminRepo.createEvent(title, description, venue, date, time, category, capacity, posterUrl)
    }

    fun deleteEvent(eventId: String) {
        adminRepo.deleteEvent(eventId)
    }

    fun addGalleryItem(title: String, type: MediaType, mediaUrl: String, category: String, caption: String) {
        adminRepo.addGalleryItem(title, type, mediaUrl, category, caption)
    }

    fun deleteGalleryItem(galleryId: String) {
        adminRepo.deleteGalleryItem(galleryId)
    }

    fun updateHelpRequestStatus(ticketId: String, newStatus: TicketStatus, responseNote: String) {
        adminRepo.updateHelpRequestStatus(ticketId, newStatus, responseNote)
    }

    fun getAdminMetrics(): AdminStats = adminRepo.getAdminMetrics()
}
