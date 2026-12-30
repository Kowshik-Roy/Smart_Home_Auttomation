package com.smarthome.automation.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AppDataRepository {

    val demoUsers = listOf(
        DemoUser(
            id = "cust_1",
            name = "Aarav Rahman",
            email = "customer@smarthome.com",
            password = "123456",
            role = UserRole.CUSTOMER
        ),
        DemoUser(
            id = "prov_user_1",
            name = "Tariqul Islam",
            email = "provider@smarthome.com",
            password = "123456",
            role = UserRole.PROVIDER,
            providerId = "prov_1"
        ),
        DemoUser(
            id = "admin_1",
            name = "Nadia Karim (Admin)",
            email = "admin@smarthome.com",
            password = "123456",
            role = UserRole.ADMIN
        )
    )

    val timeSlots = listOf(
        "09:00 AM - 11:00 AM",
        "11:00 AM - 01:00 PM",
        "02:00 PM - 04:00 PM",
        "04:00 PM - 06:00 PM",
        "06:00 PM - 08:00 PM"
    )

    private val initialProviders = listOf(
        ProviderProfile(
            id = "prov_1",
            name = "Rahim Electronics (Tariqul)",
            categories = listOf(ServiceCategory.APPLIANCE_REPAIR, ServiceCategory.ELECTRICAL),
            rating = 4.8,
            completedJobs = 214,
            hourlyRate = 38.0,
            distanceKm = 2.3,
            availableSlots = listOf("09:00 AM - 11:00 AM", "02:00 PM - 04:00 PM", "04:00 PM - 06:00 PM"),
            isAvailableNow = true,
            experienceYears = 7
        ),
        ProviderProfile(
            id = "prov_2",
            name = "Mehedi Hasan",
            categories = listOf(ServiceCategory.PLUMBING, ServiceCategory.HOME_MAINTENANCE),
            rating = 4.7,
            completedJobs = 162,
            hourlyRate = 32.0,
            distanceKm = 2.6,
            availableSlots = listOf("11:00 AM - 01:00 PM", "02:00 PM - 04:00 PM", "04:00 PM - 06:00 PM"),
            isAvailableNow = true,
            experienceYears = 5
        ),
        ProviderProfile(
            id = "prov_3",
            name = "Sabbir Ahmed",
            categories = listOf(ServiceCategory.ELECTRICAL, ServiceCategory.APPLIANCE_REPAIR),
            rating = 4.6,
            completedJobs = 128,
            hourlyRate = 35.0,
            distanceKm = 4.1,
            availableSlots = listOf("09:00 AM - 11:00 AM", "11:00 AM - 01:00 PM", "04:00 PM - 06:00 PM"),
            isAvailableNow = false,
            experienceYears = 4
        ),
        ProviderProfile(
            id = "prov_4",
            name = "Farhana Yasmin",
            categories = listOf(ServiceCategory.CLEANING_PEST, ServiceCategory.PERSONAL_CARE),
            rating = 4.95,
            completedJobs = 290,
            hourlyRate = 29.0,
            distanceKm = 1.5,
            availableSlots = timeSlots,
            isAvailableNow = true,
            experienceYears = 6
        ),
        ProviderProfile(
            id = "prov_5",
            name = "Kamrul Hossain",
            categories = listOf(ServiceCategory.MOVING_SHIFTING, ServiceCategory.CAR_CARE),
            rating = 4.5,
            completedJobs = 98,
            hourlyRate = 48.0,
            distanceKm = 3.2,
            availableSlots = listOf("09:00 AM - 11:00 AM", "02:00 PM - 04:00 PM"),
            isAvailableNow = true,
            experienceYears = 5
        ),
        ProviderProfile(
            id = "prov_6",
            name = "Rafiqul Alam",
            categories = listOf(ServiceCategory.CAR_CARE, ServiceCategory.HOME_MAINTENANCE),
            rating = 4.8,
            completedJobs = 175,
            hourlyRate = 42.0,
            distanceKm = 2.1,
            availableSlots = listOf("11:00 AM - 01:00 PM", "04:00 PM - 06:00 PM", "06:00 PM - 08:00 PM"),
            isAvailableNow = true,
            experienceYears = 8
        )
    )

    private val initialRequests = listOf(
        ServiceRequest(
            id = "REQ-1001",
            customerId = "cust_1",
            customerName = "Aarav Rahman",
            category = ServiceCategory.APPLIANCE_REPAIR,
            location = "House 14, Road 7, Dhanmondi, Dhaka",
            date = "2026-12-30",
            timeSlot = "02:00 PM - 04:00 PM",
            urgency = UrgencyLevel.EMERGENCY,
            description = "Split AC stopped cooling and water is leaking indoors.",
            status = RequestStatus.ON_THE_WAY,
            assignedProviderId = "prov_1",
            assignedProviderName = "Rahim Electronics (Tariqul)",
            matchScore = 94.2,
            createdAt = "Today, 01:15 PM"
        ),
        ServiceRequest(
            id = "REQ-1002",
            customerId = "cust_1",
            customerName = "Aarav Rahman",
            category = ServiceCategory.CLEANING_PEST,
            location = "Apt 4B, Banani DOHS, Dhaka",
            date = "2026-12-28",
            timeSlot = "11:00 AM - 01:00 PM",
            urgency = UrgencyLevel.NORMAL,
            description = "Full kitchen and living room deep sanitization.",
            status = RequestStatus.COMPLETED,
            assignedProviderId = "prov_4",
            assignedProviderName = "Farhana Yasmin",
            matchScore = 96.5,
            createdAt = "28 Dec, 10:10 AM",
            invoice = Invoice(
                invoiceNumber = "INV-2026-1002",
                baseFee = 30.0,
                emergencySurcharge = 0.0,
                platformFee = 1.5,
                technicianShare = 28.5,
                totalAmount = 30.0,
                generatedAt = "28 Dec, 01:05 PM"
            ),
            review = Review(
                rating = 5,
                comment = "Very punctual, thorough, and polite service!",
                timestamp = "28 Dec, 01:20 PM"
            )
        )
    )

    private val initialMessages = listOf(
        ChatMessage(
            id = "msg_1",
            requestId = "REQ-1001",
            senderName = "Tariqul Islam",
            senderRole = UserRole.PROVIDER,
            text = "Hello Aarav! I have accepted your emergency AC request and am on my way.",
            timestamp = "01:22 PM"
        ),
        ChatMessage(
            id = "msg_2",
            requestId = "REQ-1001",
            senderName = "Aarav Rahman",
            senderRole = UserRole.CUSTOMER,
            text = "Thank you! Please call when you reach the main gate.",
            timestamp = "01:24 PM"
        )
    )

    private val _providers = MutableStateFlow(initialProviders)
    val providers: StateFlow<List<ProviderProfile>> = _providers.asStateFlow()

    private val _requests = MutableStateFlow(initialRequests)
    val requests: StateFlow<List<ServiceRequest>> = _requests.asStateFlow()

    private val _chatMessages = MutableStateFlow(initialMessages)
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    fun authenticate(email: String, password: String): DemoUser? {
        return demoUsers.firstOrNull {
            it.email.equals(email.trim(), ignoreCase = true) && it.password == password
        }
    }

    fun hasSlotConflict(providerId: String, date: String, timeSlot: String): Boolean {
        return _requests.value.any { req ->
            req.assignedProviderId == providerId &&
                req.date == date &&
                req.timeSlot == timeSlot &&
                req.status != RequestStatus.REJECTED &&
                req.status != RequestStatus.COMPLETED
        }
    }

    fun createServiceRequest(
        customer: DemoUser,
        category: ServiceCategory,
        location: String,
        date: String,
        timeSlot: String,
        urgency: UrgencyLevel,
        description: String,
        contactPhone: String = "+880 1711-000000",
        attachmentName: String? = null,
        provider: ProviderProfile,
        matchScore: Double
    ): ServiceRequest {
        val newId = "REQ-${1003 + _requests.value.size}"
        val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val request = ServiceRequest(
            id = newId,
            customerId = customer.id,
            customerName = customer.name,
            category = category,
            location = location,
            date = date,
            timeSlot = timeSlot,
            urgency = urgency,
            description = description,
            contactPhone = contactPhone,
            attachmentName = attachmentName,
            status = RequestStatus.REQUESTED,
            assignedProviderId = provider.id,
            assignedProviderName = provider.name,
            matchScore = matchScore,
            createdAt = "Today, $now"
        )
        _requests.update { listOf(request) + it }
        return request
    }

    fun updateRequestStatus(requestId: String, newStatus: RequestStatus) {
        val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        _requests.update { list ->
            list.map { req ->
                if (req.id != requestId) return@map req

                // Smart Auto-Reassign if rejected by current provider
                if (newStatus == RequestStatus.REJECTED) {
                    val nextBest = _providers.value.firstOrNull { p ->
                        p.id != req.assignedProviderId &&
                            p.categories.contains(req.category) &&
                            !hasSlotConflict(p.id, req.date, req.timeSlot)
                    }
                    if (nextBest != null) {
                        return@map req.copy(
                            status = RequestStatus.REQUESTED,
                            assignedProviderId = nextBest.id,
                            assignedProviderName = "${nextBest.name} (Auto-Reassigned)"
                        )
                    }
                }

                val invoice = if (newStatus == RequestStatus.COMPLETED && req.invoice == null) {
                    val base = req.category.basePrice
                    val surcharge = base * req.urgency.surchargeMultiplier
                    val total = base + surcharge
                    val platformFee = total * 0.05 // 5% platform fee
                    val technicianShare = total * 0.95 // 95% fair-pay to technician
                    Invoice(
                        invoiceNumber = "INV-2026-${req.id.removePrefix("REQ-")}",
                        baseFee = base,
                        emergencySurcharge = surcharge,
                        platformFee = platformFee,
                        technicianShare = technicianShare,
                        totalAmount = total,
                        generatedAt = "Today, $now"
                    )
                } else {
                    req.invoice
                }
                req.copy(status = newStatus, invoice = invoice)
            }
        }
    }

    fun submitReview(requestId: String, rating: Int, comment: String) {
        val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) {
                    req.copy(
                        review = Review(
                            rating = rating,
                            comment = comment,
                            timestamp = "Today, $now"
                        )
                    )
                } else {
                    req
                }
            }
        }
    }

    fun sendChatMessage(requestId: String, senderName: String, senderRole: UserRole, text: String) {
        if (text.isBlank()) return
        val now = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            requestId = requestId,
            senderName = senderName,
            senderRole = senderRole,
            text = text.trim(),
            timestamp = now
        )
        _chatMessages.update { it + msg }
    }
}
