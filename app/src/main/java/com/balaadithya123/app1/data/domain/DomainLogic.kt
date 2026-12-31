package com.balaadithya123.app1.data.domain

import com.balaadithya123.app1.data.model.*
import com.balaadithya123.app1.data.seed.*
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

data class RateGuideGroup(
    val unit: RateUnit,
    val source: String,
    val sampleSize: Int,
    val low: Int?,
    val typical: Int?,
    val high: Int?
)

object PassbookLogic {
    const val MIN_JOBS_FOR_GUIDE = 5
    const val MIN_LISTED_FOR_GUIDE = 3
    const val MAX_RATE = 1_000_000

    fun percentile(values: List<Double>, p: Double): Double {
        if (values.isEmpty()) return Double.NaN
        val sorted = values.sorted()
        if (sorted.size == 1) return sorted.first()
        val clamped = p.coerceIn(0.0, 1.0)
        val pos = (sorted.size - 1) * clamped
        val lo = floor(pos).toInt()
        val hi = ceil(pos).toInt()
        return sorted[lo] + (sorted[hi] - sorted[lo]) * (pos - lo)
    }

    private fun roundTo5(n: Double): Int = ((n / 5.0).roundToInt() * 5)

    fun summarizeRates(
        unit: RateUnit,
        jobRates: List<Int>,
        listedMidpoints: List<Int>
    ): RateGuideGroup {
        val jobs = jobRates.filter { it > 0 }.map { it.toDouble() }
        val listed = listedMidpoints.filter { it > 0 }.map { it.toDouble() }

        val (source, sample) = when {
            jobs.size >= MIN_JOBS_FOR_GUIDE -> "jobs" to jobs
            listed.size >= MIN_LISTED_FOR_GUIDE -> "listed" to listed
            else -> "none" to emptyList()
        }

        if (source == "none") {
            return RateGuideGroup(
                unit = unit,
                source = source,
                sampleSize = maxOf(jobs.size, listed.size),
                low = null,
                typical = null,
                high = null
            )
        }

        return RateGuideGroup(
            unit = unit,
            source = source,
            sampleSize = sample.size,
            low = roundTo5(percentile(sample, 0.25)),
            typical = roundTo5(percentile(sample, 0.5)),
            high = roundTo5(percentile(sample, 0.75))
        )
    }

    fun validateJobSlip(
        serviceLabel: String,
        description: String,
        jobDateStr: String,
        agreedRate: Int,
        advance: Int,
        today: LocalDate = LocalDate.now()
    ): String? {
        val trimmed = serviceLabel.trim()
        if (trimmed.length < 2 || trimmed.length > 60) {
            return "Describe the job in 2 to 60 characters."
        }
        if (description.length > 300) {
            return "Keep the details under 300 characters."
        }
        val parsed = runCatching { LocalDate.parse(jobDateStr.trim()) }.getOrNull()
            ?: return "Pick a valid YYYY-MM-DD job date."
        val diffDays = ChronoUnit.DAYS.between(today, parsed)
        if (diffDays > 60) return "The job date can be at most 60 days from now."
        if (diffDays < -60) return "The job date can be at most 60 days in the past."
        if (agreedRate <= 0 || agreedRate > MAX_RATE) {
            return "Enter the agreed rate in rupees."
        }
        if (advance < 0 || advance > agreedRate * 100) {
            return "Enter a valid advance amount."
        }
        return null
    }

    fun validateWorkerRate(
        serviceLabel: String,
        rateMin: Int,
        rateMax: Int
    ): String? {
        val trimmed = serviceLabel.trim()
        if (trimmed.length < 2 || trimmed.length > 60) {
            return "Name each service in 2 to 60 characters."
        }
        if (rateMin <= 0 || rateMax <= 0) return "Enter rates in rupees."
        if (rateMin > rateMax) return "The lowest rate cannot be above the highest."
        if (rateMax > MAX_RATE) return "That rate looks too high."
        return null
    }

    fun formatRupees(amount: Int): String {
        val fmt = NumberFormat.getInstance(Locale("en", "IN"))
        return "₹${fmt.format(amount)}"
    }

    /** Format rate display without rupee symbol - for demo/reel compliance: shows only "per job/day/hour" format */
    fun formatRateUnit(rateUnit: RateUnit): String {
        return rateUnit.label  // e.g. "per job", "per day", "per hour"
    }

    fun buildSlipShareMessage(slip: JobSlip): String {
        val lines = mutableListOf(
            "Hi, this is ${slip.workerName}. Here is the job we agreed on:",
            "- Job: ${slip.serviceLabel}",
            "- Date: ${slip.jobDate}",
            "- Rate: ${formatRupees(slip.agreedRate)} ${slip.rateUnit.label}"
        )
        if (slip.advance > 0) {
            lines.add("- Advance: ${formatRupees(slip.advance)}")
        }
        lines.add("Confirmation Token: ${slip.claimToken}")
        return lines.joinToString("\n")
    }
}

data class ReminderStatus(
    val dueDate: LocalDate,
    val dueDateStr: String,
    val diffDays: Int,
    val isDue: Boolean,
    val isOverdue: Boolean,
    val isReminderActive: Boolean,
    val statusText: String
)

data class HomeReminderWithStatus(
    val reminder: HomeReminder,
    val status: ReminderStatus
)

object HomeRemindersLogic {
    val defaultCatalog = listOf(
        MaintenanceCatalogItem("ac_servicing", "AC servicing", 4, "AC Repair"),
        MaintenanceCatalogItem("geyser_service", "Geyser/water heater service", 12, "Plumber"),
        MaintenanceCatalogItem("ro_filter", "RO/water purifier filter", 6, "Plumber"),
        MaintenanceCatalogItem("water_pump_service", "Water pump/motor service", 12, "Plumber"),
        MaintenanceCatalogItem("inverter_battery_check", "Inverter battery check", 3, "Electrician"),
        MaintenanceCatalogItem("pest_control", "Pest control", 4, "Cleaning"),
        MaintenanceCatalogItem("chimney_exhaust_clean", "Chimney/exhaust deep clean", 6, "Cleaning"),
        MaintenanceCatalogItem("washing_machine_service", "Washing machine service", 12, "Appliance Repair"),
        MaintenanceCatalogItem("overhead_tank_clean", "Overhead tank/sump cleaning", 6, "Cleaning")
    )

    fun computeDueDate(lastServicedDateStr: String, intervalMonths: Int): LocalDate {
        val base = runCatching { LocalDate.parse(lastServicedDateStr.trim()) }
            .getOrElse { LocalDate.now().minusMonths(intervalMonths.toLong()) }
        return base.plusMonths(intervalMonths.coerceAtLeast(1).toLong())
    }

    fun getReminderStatus(
        reminder: HomeReminder,
        today: LocalDate = LocalDate.now()
    ): ReminderStatus {
        val dueDate = computeDueDate(reminder.lastServicedDate, reminder.intervalMonths)
        val diffDays = ChronoUnit.DAYS.between(dueDate, today).toInt()
        val isDue = diffDays >= 0
        val isOverdue = diffDays > 0
        val isReminderActive = diffDays >= -7

        val statusText = when {
            diffDays == 1 -> "Overdue by 1 day"
            diffDays in 2..29 -> "Overdue by $diffDays days"
            diffDays >= 30 -> {
                val months = diffDays / 30
                if (months == 1) "Overdue by 1 month" else "Overdue by $months months"
            }
            diffDays == 0 -> "Due today"
            diffDays >= -7 -> {
                val absDays = kotlin.math.abs(diffDays)
                if (absDays == 1) "Due tomorrow • Reminder active"
                else "Due in $absDays days • Reminder active"
            }
            else -> {
                val absDays = kotlin.math.abs(diffDays)
                if (absDays < 30) "Due in $absDays days"
                else {
                    val months = (absDays / 30.0).roundToInt().coerceAtLeast(1)
                    if (months == 1) "Due in ~1 month" else "Due in $months months"
                }
            }
        }

        return ReminderStatus(
            dueDate = dueDate,
            dueDateStr = dueDate.toString(),
            diffDays = diffDays,
            isDue = isDue,
            isOverdue = isOverdue,
            isReminderActive = isReminderActive,
            statusText = statusText
        )
    }

    fun splitReminders(
        reminders: List<HomeReminder>,
        today: LocalDate = LocalDate.now()
    ): Pair<List<HomeReminderWithStatus>, List<HomeReminderWithStatus>> {
        val decorated = reminders.map { HomeReminderWithStatus(it, getReminderStatus(it, today)) }
        val active = decorated
            .filter { it.status.isReminderActive }
            .sortedWith(compareByDescending<HomeReminderWithStatus> { it.status.diffDays }.thenBy { it.reminder.label })
        val upcoming = decorated
            .filter { !it.status.isReminderActive }
            .sortedBy { it.status.dueDate }
        return active to upcoming
    }
}

object MaterialsLogic {
    val categories = listOf(
        "All", "Sand", "Stone & Aggregates", "Cement",
        "Bricks & Blocks", "Steel", "Tiles", "Tools & Rental", "Other"
    )
    const val STALE_AFTER_DAYS = 14L

    fun isValidPincode(value: String): Boolean = Regex("^\\d{6}$").matches(value.trim())

    fun supplierCoversPincode(supplier: Supplier, pincode: String): Boolean {
        val pin = pincode.trim()
        if (!isValidPincode(pin)) return true
        if (supplier.servicePincodes.isEmpty()) return true
        return supplier.servicePincodes.any { it == pin || it.take(3) == pin.take(3) }
    }

    fun isPriceStale(dateStr: String?, today: LocalDate = LocalDate.now()): Boolean {
        if (dateStr.isNullOrBlank()) return true
        val parsed = runCatching { LocalDate.parse(dateStr.trim()) }.getOrNull() ?: return true
        return ChronoUnit.DAYS.between(parsed, today) > STALE_AFTER_DAYS
    }

    fun filterSuppliers(
        suppliers: List<Supplier>,
        category: String,
        place: String,
        pincode: String
    ): List<Supplier> {
        val cleanPlace = place.trim().lowercase()
        return suppliers.filter { s ->
            val catOk = category == "All" || s.category.equals(category, ignoreCase = true)
            val placeOk = cleanPlace.isBlank() ||
                "${s.area} ${s.city}".lowercase().contains(cleanPlace)
            catOk && placeOk && supplierCoversPincode(s, pincode)
        }
    }

    fun buildQuoteMessage(
        supplier: Supplier,
        selectedItems: List<Pair<SupplierProduct, Int>>,
        pincode: String
    ): String {
        val lines = selectedItems.map { (product, qty) ->
            "- $qty ${product.unit} of ${product.name}"
        }
        return listOf(
            "Hi ${supplier.contactName}, I found ${supplier.name} on Builderco.",
            if (lines.size == 1) "I need a quote for:" else "I need a quote for these items:",
            *lines.toTypedArray(),
            if (pincode.isNotBlank()) "Delivery pincode: ${pincode.trim()}." else "Delivery location: ${supplier.area}, ${supplier.city}.",
            "Please share your best price and delivery time."
        ).joinToString("\n")
    }
}

data class RankedWorker(
    val worker: Worker,
    val score: Double,
    val reason: String
)

data class ExcludedWorker(
    val worker: Worker,
    val reason: String
)

object RankingLogic {
    fun rankWorkers(
        workers: List<Worker>,
        query: String,
        location: String,
        category: String,
        availableOnly: Boolean,
        verifiedOnly: Boolean,
        minRating45: Boolean
    ): Pair<List<RankedWorker>, List<ExcludedWorker>> {
        val ranked = mutableListOf<RankedWorker>()
        val excluded = mutableListOf<ExcludedWorker>()
        val q = query.trim().lowercase()
        val loc = location.trim().lowercase()

        for (w in workers) {
            if (w.trustFlagged) {
                excluded.add(ExcludedWorker(w, "Flagged for trust review — excluded from primary results."))
                continue
            }
            if (category.isNotBlank() && !w.category.equals(category, ignoreCase = true) && !category.equals("All", ignoreCase = true)) {
                excluded.add(ExcludedWorker(w, "Specializes in ${w.category} rather than $category."))
                continue
            }
            if (availableOnly && !w.availableToday) {
                excluded.add(ExcludedWorker(w, "Not marked Available Today."))
                continue
            }
            if (verifiedOnly && !w.verified) {
                excluded.add(ExcludedWorker(w, "Pending phone/ID verification."))
                continue
            }
            if (minRating45 && w.rating < 4.5) {
                excluded.add(ExcludedWorker(w, "Rating ${w.rating} is below 4.5+ filter."))
                continue
            }

            val queryMatch = q.isBlank() ||
                w.name.lowercase().contains(q) ||
                w.category.lowercase().contains(q) ||
                w.locality.lowercase().contains(q) ||
                w.about.lowercase().contains(q) ||
                w.services.any { it.lowercase().contains(q) }

            if (!queryMatch) {
                excluded.add(ExcludedWorker(w, "Does not match \"$query\"."))
                continue
            }

            var score = 0.0
            val reasons = mutableListOf<String>()

            if (w.verified) score += 20.0
            if (w.availableToday) {
                score += 22.0
                reasons.add("Available now")
            }
            if (w.urgentToday) score += 8.0

            val quality = w.rating * ln((w.reviewsCount + 2).toDouble())
            score += quality * 4.0
            if (w.rating >= 4.7) reasons.add("${w.rating}★ (${w.reviewsCount} reviews)")

            val areaToken = loc.split(",").firstOrNull()?.trim().orEmpty()
            if (areaToken.isNotBlank() && w.locality.lowercase().contains(areaToken)) {
                score += 25.0
                reasons.add("Near $areaToken (~${w.distanceKm} km)")
            } else {
                score += maxOf(0.0, 12.0 - w.distanceKm)
            }

            if (w.replyMinutes <= 15) {
                score += 10.0
                reasons.add("~${w.replyMinutes}m WhatsApp reply")
            }
            score += minOf(10.0, w.confirmedJobs * 0.4)

            val reasonSummary = if (reasons.isNotEmpty()) {
                reasons.take(3).joinToString(" • ")
            } else {
                "Verified ${w.category} in ${w.locality}"
            }

            ranked.add(RankedWorker(w, score, reasonSummary))
        }

        return ranked.sortedByDescending { it.score } to excluded
    }
}
