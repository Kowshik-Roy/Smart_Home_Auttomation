package com.smarthome.automation.data

enum class UserRole(val displayName: String) {
    CUSTOMER("Customer"),
    PROVIDER("Provider"),
    ADMIN("Admin")
}

data class DemoUser(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val providerId: String? = null
)

enum class ServiceCategory(
    val displayName: String,
    val basePrice: Double,
    val description: String
) {
    AC_REPAIR("AC Repair", 45.0, "Cooling, gas refill, compressor & duct service"),
    PLUMBING("Plumbing", 35.0, "Pipe leaks, drainage, faucet & water heater"),
    ELECTRICAL("Electrical", 40.0, "Wiring, breaker panel, lighting & outlets"),
    CLEANING("Cleaning", 30.0, "Deep home cleaning, sanitization & sofa care"),
    MOVING("Moving", 65.0, "Packing, furniture shifting & safe transport"),
    CAR_CARE("Car Care", 50.0, "Mobile wash, battery jump, oil & tire check")
}

enum class UrgencyLevel(val displayName: String, val surchargeMultiplier: Double) {
    NORMAL("Normal", 0.0),
    EMERGENCY("Emergency", 0.35)
}

enum class RequestStatus(val displayName: String, val stepIndex: Int) {
    REQUESTED("Requested", 0),
    ACCEPTED("Accepted", 1),
    ON_THE_WAY("On the Way", 2),
    IN_PROGRESS("In Progress", 3),
    COMPLETED("Completed", 4),
    REJECTED("Rejected", -1)
}

data class ProviderProfile(
    val id: String,
    val name: String,
    val categories: List<ServiceCategory>,
    val rating: Double,
    val completedJobs: Int,
    val hourlyRate: Double,
    val distanceKm: Double,
    val availableSlots: List<String>,
    val isAvailableNow: Boolean,
    val experienceYears: Int,
    val decentWorkBadge: String = "SDG 8 Certified"
)

data class MatchScoreBreakdown(
    val availabilityScore: Double, // max 30
    val distanceScore: Double,     // max 25
    val ratingScore: Double,       // max 20
    val expertiseScore: Double,    // max 15
    val priceScore: Double,        // max 10
    val isSlotConflict: Boolean
) {
    val totalScore: Double
        get() = (availabilityScore + distanceScore + ratingScore + expertiseScore + priceScore)
            .coerceIn(0.0, 100.0)
}

data class ProviderMatchResult(
    val provider: ProviderProfile,
    val breakdown: MatchScoreBreakdown
)

data class Invoice(
    val invoiceNumber: String,
    val baseFee: Double,
    val emergencySurcharge: Double,
    val platformFee: Double,
    val totalAmount: Double,
    val generatedAt: String
)

data class Review(
    val rating: Int,
    val comment: String,
    val timestamp: String
)

data class ServiceRequest(
    val id: String,
    val customerId: String,
    val customerName: String,
    val category: ServiceCategory,
    val location: String,
    val date: String,
    val timeSlot: String,
    val urgency: UrgencyLevel,
    val description: String,
    val status: RequestStatus,
    val assignedProviderId: String? = null,
    val assignedProviderName: String? = null,
    val matchScore: Double = 0.0,
    val createdAt: String,
    val invoice: Invoice? = null,
    val review: Review? = null
)

data class ChatMessage(
    val id: String,
    val requestId: String,
    val senderName: String,
    val senderRole: UserRole,
    val text: String,
    val timestamp: String
)
