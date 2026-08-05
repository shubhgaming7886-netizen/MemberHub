package com.example.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.data.models.*
import com.example.data.repository.MemberRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MemberViewModel(
    val memberRepo: MemberRepository
) : ViewModel() {

    val attendanceList: StateFlow<List<AttendanceRecord>> = memberRepo.attendanceList
    val noticesList: StateFlow<List<Notice>> = memberRepo.noticesList
    val eventsList: StateFlow<List<EventItem>> = memberRepo.eventsList
    val galleryList: StateFlow<List<GalleryItem>> = memberRepo.galleryList
    val helpRequestsList: StateFlow<List<HelpRequest>> = memberRepo.helpRequestsList

    // UI state filters
    private val _noticeSearchQuery = MutableStateFlow("")
    val noticeSearchQuery = _noticeSearchQuery.asStateFlow()

    private val _noticeSelectedCategory = MutableStateFlow("All")
    val noticeSelectedCategory = _noticeSelectedCategory.asStateFlow()

    private val _attendanceStatusFilter = MutableStateFlow("All")
    val attendanceStatusFilter = _attendanceStatusFilter.asStateFlow()

    private val _galleryMediaTypeFilter = MutableStateFlow("All")
    val galleryMediaTypeFilter = _galleryMediaTypeFilter.asStateFlow()

    // Lightbox modal item
    private val _selectedGalleryItem = MutableStateFlow<GalleryItem?>(null)
    val selectedGalleryItem = _selectedGalleryItem.asStateFlow()

    fun updateNoticeQuery(q: String) { _noticeSearchQuery.value = q }
    fun updateNoticeCategory(c: String) { _noticeSelectedCategory.value = c }
    fun updateAttendanceFilter(f: String) { _attendanceStatusFilter.value = f }
    fun updateGalleryFilter(f: String) { _galleryMediaTypeFilter.value = f }
    fun openGalleryLightbox(item: GalleryItem?) { _selectedGalleryItem.value = item }

    fun hasCheckedInToday(memberId: String): Boolean = memberRepo.hasCheckedInToday(memberId)
    fun getTodayRecord(memberId: String): AttendanceRecord? = memberRepo.getTodayRecord(memberId)

    fun markAttendanceToday(memberId: String, memberName: String, location: String, notes: String): Pair<Boolean, String> {
        return memberRepo.markAttendanceToday(memberId, memberName, location, notes)
    }

    fun updateEventRsvp(eventId: String, newRsvp: RsvpStatus) {
        memberRepo.updateEventRsvp(eventId, newRsvp)
    }

    fun toggleGalleryLike(galleryId: String) {
        memberRepo.toggleGalleryLike(galleryId)
    }

    fun createHelpRequest(
        memberId: String,
        memberName: String,
        memberEmail: String,
        subject: String,
        category: String,
        priority: PriorityLevel,
        description: String
    ): Boolean {
        return memberRepo.createHelpRequest(memberId, memberName, memberEmail, subject, category, priority, description)
    }
}
