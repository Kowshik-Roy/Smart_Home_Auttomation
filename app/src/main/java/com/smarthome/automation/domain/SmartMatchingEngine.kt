package com.smarthome.automation.domain

import com.smarthome.automation.data.AppDataRepository
import com.smarthome.automation.data.MatchScoreBreakdown
import com.smarthome.automation.data.ProviderMatchResult
import com.smarthome.automation.data.ProviderProfile
import com.smarthome.automation.data.ServiceCategory
import com.smarthome.automation.data.UrgencyLevel

object SmartMatchingEngine {

    /**
     * Ranks providers on a 100-point scale:
     * - Availability: 30%
     * - Distance:     25%
     * - Rating:       20%
     * - Expertise:    15%
     * - Price:        10%
     */
    fun rankProviders(
        providers: List<ProviderProfile>,
        category: ServiceCategory,
        date: String,
        timeSlot: String,
        urgency: UrgencyLevel
    ): List<ProviderMatchResult> {
        return providers.map { provider ->
            val isConflict = AppDataRepository.hasSlotConflict(provider.id, date, timeSlot)

            // 1. Availability (30 points)
            val availabilityScore = when {
                isConflict -> 0.0
                urgency == UrgencyLevel.EMERGENCY && provider.isAvailableNow -> 30.0
                urgency == UrgencyLevel.EMERGENCY && !provider.isAvailableNow -> 12.0
                provider.availableSlots.contains(timeSlot) -> 30.0
                else -> 10.0
            }

            // 2. Distance (25 points) - closer is better (0 km -> 25, >= 10 km -> 5)
            val normalizedDistance = (1.0 - (provider.distanceKm / 10.0)).coerceIn(0.2, 1.0)
            val distanceScore = normalizedDistance * 25.0

            // 3. Rating (20 points) - 5.0 stars -> 20
            val ratingScore = (provider.rating / 5.0).coerceIn(0.0, 1.0) * 20.0

            // 4. Expertise (15 points) - category match + experience
            val categoryMatch = if (provider.categories.contains(category)) 10.0 else 3.0
            val expBonus = (provider.experienceYears.coerceAtMost(10) / 10.0) * 5.0
            val expertiseScore = categoryMatch + expBonus

            // 5. Price (10 points) - lower hourly rate relative to $60 ceiling scores higher
            val priceFactor = (1.0 - (provider.hourlyRate / 70.0)).coerceIn(0.2, 1.0)
            val priceScore = priceFactor * 10.0

            val breakdown = MatchScoreBreakdown(
                availabilityScore = availabilityScore,
                distanceScore = distanceScore,
                ratingScore = ratingScore,
                expertiseScore = expertiseScore,
                priceScore = priceScore,
                isSlotConflict = isConflict
            )

            ProviderMatchResult(provider = provider, breakdown = breakdown)
        }.sortedWith(
            compareBy<ProviderMatchResult> { it.breakdown.isSlotConflict }
                .thenByDescending { it.breakdown.totalScore }
        )
    }
}
