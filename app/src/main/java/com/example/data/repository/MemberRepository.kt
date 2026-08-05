package com.example.data.repository

import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MemberRepository {

    private val todayDateStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val currentTimeStr: String
        get() = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    // 1. ATTENDANCE RECORDS (Seed initial records)
    private val _attendanceList = MutableStateFlow<List<AttendanceRecord>>(
        listOf(
            AttendanceRecord("att_001", "mem_001", "Alex Mercer", "2026-08-01", "09:05 AM", AttendanceStatus.PRESENT, "Main Office", "On time"),
            AttendanceRecord("att_002", "mem_001", "Alex Mercer", "2026-08-02", "09:18 AM", AttendanceStatus.LATE, "Main Office", "Traffic delay"),
            AttendanceRecord("att_003", "mem_001", "Alex Mercer", "2026-08-03", "09:00 AM", AttendanceStatus.PRESENT, "Remote", "WFH approval"),
            AttendanceRecord("att_004", "mem_002", "John Doe", todayDateStr, "08:55 AM", AttendanceStatus.PRESENT, "Main Office", "")
        )
    )
    val attendanceList: StateFlow<List<AttendanceRecord>> = _attendanceList.asStateFlow()

    // 2. NOTICES
    private val _noticesList = MutableStateFlow<List<Notice>>(
        listOf(
            Notice(
                id = "not_001",
                title = "Quarterly All-Hands General Assembly",
                content = "Join us this Friday at 3:00 PM in Main Auditorium for our Q3 strategy review and award recognition.",
                category = "General",
                priority = PriorityLevel.HIGH,
                targetDepartment = "All",
                createdBy = "Admin",
                createdAt = "2026-08-01 10:00 AM"
            ),
            Notice(
                id = "not_002",
                title = "Annual Membership Renewal & Dues Notice",
                content = "Please verify your profile details and ensure membership dues are cleared prior to August 20th.",
                category = "Finance",
                priority = PriorityLevel.MEDIUM,
                targetDepartment = "All",
                createdBy = "Finance Dept",
                createdAt = "2026-08-02 02:30 PM"
            ),
            Notice(
                id = "not_003",
                title = "Scheduled IT System Maintenance",
                content = "The MemberHub online portal will undergo routine database maintenance on Sunday midnight (01:00 AM - 03:00 AM).",
                category = "Maintenance",
                priority = PriorityLevel.NORMAL,
                targetDepartment = "IT",
                createdBy = "IT Support",
                createdAt = "2026-08-03 09:15 AM"
            )
        )
    )
    val noticesList: StateFlow<List<Notice>> = _noticesList.asStateFlow()

    // 3. EVENTS
    private val _eventsList = MutableStateFlow<List<EventItem>>(
        listOf(
            EventItem(
                id = "evt_001",
                title = "Annual Tech & Leadership Summit 2026",
                description = "A two-day conference featuring industry keynote speakers, panel discussions, and networking breakout sessions.",
                venue = "Grand Horizon Convention Center & Virtual Stream",
                date = "2026-08-25",
                time = "09:00 AM - 05:00 PM",
                category = "Conference",
                maxCapacity = 250,
                registeredCount = 184,
                posterUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=600",
                userRsvp = RsvpStatus.GOING
            ),
            EventItem(
                id = "evt_002",
                title = "Community Outreach & Food Drive",
                description = "Volunteer day for members to pack and deliver care packages to community shelters.",
                venue = "Community Center Hall B",
                date = "2026-09-05",
                time = "10:00 AM - 02:00 PM",
                category = "Volunteering",
                maxCapacity = 50,
                registeredCount = 32,
                posterUrl = "https://images.unsplash.com/photo-1559027615-cd4628902d4a?w=600",
                userRsvp = RsvpStatus.INTERESTED
            ),
            EventItem(
                id = "evt_003",
                title = "Professional Networking Mixer & Dinner",
                description = "Informal evening social with dinner, mocktails, and speed-networking games.",
                venue = "Blue Sapphire Lounge, 5th Floor",
                date = "2026-09-15",
                time = "06:30 PM - 09:30 PM",
                category = "Social",
                maxCapacity = 100,
                registeredCount = 65,
                posterUrl = "https://images.unsplash.com/photo-1511578314322-379afb476865?w=600",
                userRsvp = RsvpStatus.NONE
            )
        )
    )
    val eventsList: StateFlow<List<EventItem>> = _eventsList.asStateFlow()

    // 4. GALLERY
    private val _galleryList = MutableStateFlow<List<GalleryItem>>(
        listOf(
            GalleryItem(
                id = "gal_001",
                title = "Annual Leadership Gala Keynote",
                mediaType = MediaType.IMAGE,
                mediaUrl = "https://images.unsplash.com/photo-1511578314322-379afb476865?w=800",
                caption = "Opening ceremony at the Grand Hall.",
                category = "Events",
                createdAt = "2026-07-28",
                likesCount = 42,
                isLiked = true
            ),
            GalleryItem(
                id = "gal_002",
                title = "Team Workshop Highlights",
                mediaType = MediaType.IMAGE,
                mediaUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=800",
                caption = "Interactive group workshop session.",
                category = "Workshops",
                createdAt = "2026-07-20",
                likesCount = 28,
                isLiked = false
            ),
            GalleryItem(
                id = "gal_003",
                title = "Community Innovation Expo Video Recaps",
                mediaType = MediaType.VIDEO,
                mediaUrl = "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=800",
                thumbnailUrl = "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=800",
                caption = "Highlight reel of member project showcases.",
                category = "Community",
                createdAt = "2026-07-15",
                likesCount = 65,
                isLiked = true
            ),
            GalleryItem(
                id = "gal_004",
                title = "Member Recognition Awards Ceremony",
                mediaType = MediaType.IMAGE,
                mediaUrl = "https://images.unsplash.com/photo-1531058020387-3be344556be6?w=800",
                caption = "Celebrating top contributors of the quarter.",
                category = "Events",
                createdAt = "2026-07-10",
                likesCount = 39,
                isLiked = false
            )
        )
    )
    val galleryList: StateFlow<List<GalleryItem>> = _galleryList.asStateFlow()

    // 5. HELP REQUESTS
    private val _helpRequestsList = MutableStateFlow<List<HelpRequest>>(
        listOf(
            HelpRequest(
                id = "hlp_001",
                memberId = "mem_001",
                memberName = "Alex Mercer",
                memberEmail = "alex.member@memberhub.org",
                subject = "Membership Badge ID Replacement",
                category = "Membership",
                priority = PriorityLevel.MEDIUM,
                status = TicketStatus.IN_PROGRESS,
                description = "My physical smart card badge was damaged. Requesting a digital QR refresh or physical card replacement.",
                adminResponse = "Hello Alex, your digital ID QR code in the Member Profile tab is active. Physical replacement card is dispatched.",
                createdAt = "2026-08-02 11:30 AM",
                updatedAt = "2026-08-03 04:15 PM"
            ),
            HelpRequest(
                id = "hlp_002",
                memberId = "mem_001",
                memberName = "Alex Mercer",
                memberEmail = "alex.member@memberhub.org",
                subject = "Wi-Fi & Portal Login Credentials",
                category = "IT Support",
                priority = PriorityLevel.HIGH,
                status = TicketStatus.RESOLVED,
                description = "Unable to connect to Member-5G Wi-Fi network in conference room B.",
                adminResponse = "Network passkey updated. Credentials synced with your account.",
                createdAt = "2026-07-25 09:00 AM",
                updatedAt = "2026-07-25 10:20 AM"
            )
        )
    )
    val helpRequestsList: StateFlow<List<HelpRequest>> = _helpRequestsList.asStateFlow()

    // ------------------- ATTENDANCE LOGIC -------------------

    /**
     * Checks if the member has already checked in today (Strict Once-Per-Day rule)
     */
    fun hasCheckedInToday(memberId: String): Boolean {
        return _attendanceList.value.any { it.memberId == memberId && it.date == todayDateStr }
    }

    fun getTodayRecord(memberId: String): AttendanceRecord? {
        return _attendanceList.value.find { it.memberId == memberId && it.date == todayDateStr }
    }

    fun markAttendanceToday(
        memberId: String,
        memberName: String,
        locationMode: String = "Main Office",
        notes: String = ""
    ): Pair<Boolean, String> {
        if (hasCheckedInToday(memberId)) {
            return Pair(false, "You have already recorded your attendance for today ($todayDateStr).")
        }

        val newRecord = AttendanceRecord(
            id = "att_" + System.currentTimeMillis().toString().takeLast(6),
            memberId = memberId,
            memberName = memberName,
            date = todayDateStr,
            checkInTime = currentTimeStr,
            status = AttendanceStatus.PRESENT,
            locationMode = locationMode,
            notes = notes
        )

        _attendanceList.value = listOf(newRecord) + _attendanceList.value
        return Pair(true, "Attendance successfully recorded at $currentTimeStr!")
    }

    // ------------------- EVENT RSVP LOGIC -------------------

    fun updateEventRsvp(eventId: String, newRsvp: RsvpStatus) {
        _eventsList.value = _eventsList.value.map { event ->
            if (event.id == eventId) {
                val oldRsvp = event.userRsvp
                val newCount = when {
                    oldRsvp != RsvpStatus.GOING && newRsvp == RsvpStatus.GOING -> event.registeredCount + 1
                    oldRsvp == RsvpStatus.GOING && newRsvp != RsvpStatus.GOING -> (event.registeredCount - 1).coerceAtLeast(0)
                    else -> event.registeredCount
                }
                event.copy(userRsvp = newRsvp, registeredCount = newCount)
            } else event
        }
    }

    // ------------------- GALLERY LIKES LOGIC -------------------

    fun toggleGalleryLike(galleryId: String) {
        _galleryList.value = _galleryList.value.map { item ->
            if (item.id == galleryId) {
                val newLiked = !item.isLiked
                val newCount = if (newLiked) item.likesCount + 1 else (item.likesCount - 1).coerceAtLeast(0)
                item.copy(isLiked = newLiked, likesCount = newCount)
            } else item
        }
    }

    // ------------------- HELP REQUEST CREATION -------------------

    fun createHelpRequest(
        memberId: String,
        memberName: String,
        memberEmail: String,
        subject: String,
        category: String,
        priority: PriorityLevel,
        description: String
    ): Boolean {
        val dateNow = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
        val newTicket = HelpRequest(
            id = "hlp_" + System.currentTimeMillis().toString().takeLast(6),
            memberId = memberId,
            memberName = memberName,
            memberEmail = memberEmail,
            subject = subject,
            category = category,
            priority = priority,
            status = TicketStatus.OPEN,
            description = description,
            createdAt = dateNow,
            updatedAt = dateNow
        )
        _helpRequestsList.value = listOf(newTicket) + _helpRequestsList.value
        return true
    }
}
