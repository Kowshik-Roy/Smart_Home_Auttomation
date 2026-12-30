package com.smarthome.automation.domain

import com.smarthome.automation.data.AppDataRepository
import com.smarthome.automation.data.MatchScoreBreakdown
import com.smarthome.automation.data.ProviderMatchResult
import com.smarthome.automation.data.ProviderProfile
import com.smarthome.automation.data.ServiceCategory
import com.smarthome.automation.data.UrgencyLevel
import kotlin.math.max
import kotlin.math.min

object SmartMatchingEngine {

    /**
     * Ranks providers on a 100-point scale:
     * 1. Filter: category match, distance <= 15.0 km
     * 2. Score:
     *    - Availability (30): Free = 30; Busy & Normal = 15; Emergency & Busy = 0
     *    - Distance (25): max(0, 25 - (distanceKm * 2.5))
     *    - Rating (20): (rating / 5.0) * 20
     *    - Expertise (15): min(15, (experienceYears / 10.0) * 15)
     *    - Price (10): (6000 / priceBdt).coerceIn(2.0, 10.0)
     */
    fun rankProviders(
        providers: List<ProviderProfile>,
        category: ServiceCategory,
        date: String,
        timeSlot: String,
        urgency: UrgencyLevel
    ): List<ProviderMatchResult> {
        return providers
            .filter { it.categories.contains(category) && it.distanceKm <= 15.0 }
            .map { provider ->
                val isConflict = AppDataRepository.hasSlotConflict(provider.id, date, timeSlot)

                // 1. Availability (30 points)
                val isFree = !isConflict && (provider.isAvailableNow || provider.availableSlots.contains(timeSlot))
                val availabilityScore = when {
                    isConflict -> 0.0
                    isFree -> 30.0
                    urgency == UrgencyLevel.NORMAL -> 15.0
                    else -> 0.0
                }

                // 2. Distance (25 points)
                val distanceScore = max(0.0, 25.0 - (provider.distanceKm * 2.5))

                // 3. Rating (20 points)
                val ratingScore = (provider.rating / 5.0).coerceIn(0.0, 1.0) * 20.0

                // 4. Expertise (15 points) + Workload Balancing bonus for fewer completed jobs
                val baseExpertise = min(15.0, (provider.experienceYears / 10.0) * 15.0)
                val workloadBonus = if (provider.completedJobs < 150) 2.0 else 0.0
                val expertiseScore = min(15.0, baseExpertise + workloadBonus)

                // 5. Price (10 points) - BDT equivalent (hourlyRate * 25)
                val priceBdt = (provider.hourlyRate * 25.0).coerceAtLeast(1.0)
                val priceScore = (6000.0 / priceBdt).coerceIn(2.0, 10.0)

                val breakdown = MatchScoreBreakdown(
                    availabilityScore = availabilityScore,
                    distanceScore = distanceScore,
                    ratingScore = ratingScore,
                    expertiseScore = expertiseScore,
                    priceScore = priceScore,
                    isSlotConflict = isConflict
                )

                ProviderMatchResult(provider = provider, breakdown = breakdown)
            }
            .sortedWith(
                compareBy<ProviderMatchResult> { it.breakdown.isSlotConflict }
                    .thenByDescending { it.breakdown.totalScore }
            )
    }
}
