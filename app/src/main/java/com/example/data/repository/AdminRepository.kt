package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminRepository(
    private val memberRepo: MemberRepository
) {

    // 1. ALL MEMBERS LIST
    private val _membersList = MutableStateFlow<List<MemberProfile>>(
        listOf(
            MemberProfile("mem_001", "alex.member@memberhub.org", "Alex Mercer", "+1 (555) 234-5678", "Engineering", "MH-88201", UserRole.MEMBER, MemberStatus.ACTIVE, "2024-01-15", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300", "Senior Software Engineer"),
            MemberProfile("mem_002", "john.doe@memberhub.org", "John Doe", "+1 (555) 345-6789", "Marketing", "MH-44012", UserRole.MEMBER, MemberStatus.ACTIVE, "2024-03-10", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300", "Marketing Lead"),
            MemberProfile("mem_003", "clara.oswald@memberhub.org", "Clara Oswald", "+1 (555) 456-7890", "Human Resources", "MH-77123", UserRole.MEMBER, MemberStatus.PENDING, "2026-08-02", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=300", "HR Officer - Approval Pending"),
            MemberProfile("mem_004", "robert.lang@memberhub.org", "Robert Lang", "+1 (555) 567-8901", "Finance", "MH-33890", UserRole.MEMBER, MemberStatus.ACTIVE, "2023-11-20", "", "Financial Analyst"),
            MemberProfile("admin_001", "admin@memberhub.org", "Sarah Jenkins (Admin)", "+1 (555) 987-6543", "Executive Board", "MH-ADM01", UserRole.ADMIN, MemberStatus.ACTIVE, "2023-05-10", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=300", "Managing Director")
        )
    )
    val membersList: StateFlow<List<MemberProfile>> = _membersList.asStateFlow()

    // ---------------- MEMBER MANAGEMENT ----------------

    fun approveMember(memberId: String) {
        _membersList.value = _membersList.value.map { m ->
            if (m.id == memberId) m.copy(status = MemberStatus.ACTIVE) else m
        }
    }

    fun updateMemberRole(memberId: String, newRole: UserRole) {
        _membersList.value = _membersList.value.map { m ->
            if (m.id == memberId) m.copy(role = newRole) else m
        }
    }

    fun updateMemberStatus(memberId: String, newStatus: MemberStatus) {
        _membersList.value = _membersList.value.map { m ->
            if (m.id == memberId) m.copy(status = newStatus) else m
        }
    }

    fun deleteMember(memberId: String) {
        _membersList.value = _membersList.value.filter { it.id != memberId }
    }

    fun addMember(member: MemberProfile) {
        _membersList.value = listOf(member) + _membersList.value
    }

    // ---------------- ATTENDANCE MANAGEMENT ----------------

    fun markManualAttendance(
        memberId: String,
        memberName: String,
        date: String,
        time: String,
        status: AttendanceStatus,
        notes: String
    ) {
        val newRecord = AttendanceRecord(
            id = "att_" + System.currentTimeMillis().toString().takeLast(6),
            memberId = memberId,
            memberName = memberName,
            date = date,
            checkInTime = time,
            status = status,
            locationMode = "Admin Entry",
            notes = notes
        )
        // Delegate to member repo state
        memberRepo.markAttendanceToday(memberId, memberName, "Admin Entry", notes)
    }

    // ---------------- NOTICE MANAGEMENT ----------------

    fun createNotice(
        title: String,
        content: String,
        category: String,
        priority: PriorityLevel,
        targetDept: String
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
        val newNotice = Notice(
            id = "not_" + System.currentTimeMillis().toString().takeLast(6),
            title = title,
            content = content,
            category = category,
            priority = priority,
            targetDepartment = targetDept,
            createdBy = "Admin Console",
            createdAt = dateStr
        )
        val currentList = memberRepo.noticesList.value
        // Update notice list in member repository
        val field = memberRepo::class.java.getDeclaredField("_noticesList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<Notice>>
        flow.value = listOf(newNotice) + currentList
    }

    fun deleteNotice(noticeId: String) {
        val field = memberRepo::class.java.getDeclaredField("_noticesList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<Notice>>
        flow.value = flow.value.filter { it.id != noticeId }
    }

    // ---------------- EVENT MANAGEMENT ----------------

    fun createEvent(
        title: String,
        description: String,
        venue: String,
        date: String,
        time: String,
        category: String,
        capacity: Int,
        posterUrl: String
    ) {
        val newEvent = EventItem(
            id = "evt_" + System.currentTimeMillis().toString().takeLast(6),
            title = title,
            description = description,
            venue = venue,
            date = date,
            time = time,
            category = category,
            maxCapacity = capacity,
            registeredCount = 0,
            posterUrl = posterUrl.ifBlank { "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=600" }
        )
        val field = memberRepo::class.java.getDeclaredField("_eventsList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<EventItem>>
        flow.value = listOf(newEvent) + flow.value
    }

    fun deleteEvent(eventId: String) {
        val field = memberRepo::class.java.getDeclaredField("_eventsList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<EventItem>>
        flow.value = flow.value.filter { it.id != eventId }
    }

    // ---------------- GALLERY MANAGEMENT ----------------

    fun addGalleryItem(
        title: String,
        type: MediaType,
        mediaUrl: String,
        category: String,
        caption: String
    ) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val newItem = GalleryItem(
            id = "gal_" + System.currentTimeMillis().toString().takeLast(6),
            title = title,
            mediaType = type,
            mediaUrl = mediaUrl,
            thumbnailUrl = mediaUrl,
            caption = caption,
            category = category,
            createdAt = dateStr,
            likesCount = 0
        )
        val field = memberRepo::class.java.getDeclaredField("_galleryList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<GalleryItem>>
        flow.value = listOf(newItem) + flow.value
    }

    fun deleteGalleryItem(galleryId: String) {
        val field = memberRepo::class.java.getDeclaredField("_galleryList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<GalleryItem>>
        flow.value = flow.value.filter { it.id != galleryId }
    }

    // ---------------- HELP REQUEST MANAGEMENT ----------------

    fun updateHelpRequestStatus(
        ticketId: String,
        newStatus: TicketStatus,
        adminResponseNote: String
    ) {
        val dateNow = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
        val field = memberRepo::class.java.getDeclaredField("_helpRequestsList")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val flow = field.get(memberRepo) as MutableStateFlow<List<HelpRequest>>
        flow.value = flow.value.map { ticket ->
            if (ticket.id == ticketId) {
                ticket.copy(
                    status = newStatus,
                    adminResponse = if (adminResponseNote.isNotBlank()) adminResponseNote else ticket.adminResponse,
                    updatedAt = dateNow
                )
            } else ticket
        }
    }

    // ---------------- METRICS COMPUTATION ----------------

    fun getAdminMetrics(): AdminStats {
        val allM = _membersList.value
        val activeM = allM.count { it.status == MemberStatus.ACTIVE }
        val pendingM = allM.count { it.status == MemberStatus.PENDING }
        
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val todayAttendance = memberRepo.attendanceList.value.count { it.date == todayStr }
        val attendancePct = if (activeM > 0) (todayAttendance.toFloat() / activeM.toFloat()) * 100f else 0f

        val openHelp = memberRepo.helpRequestsList.value.count { it.status == TicketStatus.OPEN || it.status == TicketStatus.IN_PROGRESS }
        val upcomingEvts = memberRepo.eventsList.value.size
        val activeNotices = memberRepo.noticesList.value.size

        return AdminStats(
            totalMembers = allM.size,
            activeMembers = activeM,
            pendingApprovals = pendingM,
            todayAttendanceCount = todayAttendance,
            todayAttendancePercentage = attendancePct,
            openHelpRequests = openHelp,
            upcomingEventsCount = upcomingEvts,
            activeNoticesCount = activeNotices
        )
    }
}
