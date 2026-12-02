package com.rxnzolaf.untis.domain

import android.content.Context
import com.rxnzolaf.untis.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

enum class HolidayMotif {
	WINTER,
	SPRING,
	SUMMER,
	FALL,
	NEUTRAL
}

data class HolidayPeriod(
	val name: String,
	val longName: String = "",
	val startDate: LocalDate,
	val endDate: LocalDate,
)

data class HolidayInfo(
	val name: String,
	val startDate: LocalDate,
	val endDate: LocalDate,
	val daysTotal: Int,
	val daysPassedToday: Int,
	val daysUntilSchoolStarts: Int,
	val daysUntilHolidayStarts: Int,
	val firstSchoolDay: LocalDate,
	val firstLessonTime: LocalTime? = null,
	val motif: HolidayMotif,
	val isTodayInHoliday: Boolean,
	val isTodayBeforeHoliday: Boolean,
	val isCurrentWeekDisplayed: Boolean = true,
)

object HolidayDetector {

	private val GENERIC_FERIEN_REGEX = Regex("""^ferien\d*$""", RegexOption.IGNORE_CASE)
	private val DATE_OR_NUMBER_REGEX = Regex("""^(\d+(\.\d+)?\.?|\d{1,2}\.\d{1,2}\.?)$""")

	fun isGenericOrDateName(name: String): Boolean {
		val clean = name.trim()
		if (clean.isBlank()) return true
		if (GENERIC_FERIEN_REGEX.matches(clean)) return true
		if (DATE_OR_NUMBER_REGEX.matches(clean)) return true
		if (clean.all { it.isDigit() || it == '.' || it == ' ' }) return true
		return false
	}

	fun isValidHolidayEntry(period: HolidayPeriod): Boolean {
		val length = ChronoUnit.DAYS.between(period.startDate, period.endDate) + 1
		if (length <= 0 || length > 120) return false
		if (period.endDate.isBefore(period.startDate)) return false
		return true
	}

	/**
	 * Merges entries that directly follow each other or where the only gap is Saturday and Sunday.
	 * Never merges across a weekday not covered by a holiday.
	 */
	fun mergeHolidayPeriods(rawPeriods: List<HolidayPeriod>): List<HolidayPeriod> {
		val validSorted = rawPeriods
			.filter { isValidHolidayEntry(it) }
			.sortedBy { it.startDate }

		if (validSorted.isEmpty()) return emptyList()

		val merged = mutableListOf<HolidayPeriod>()

		for (period in validSorted) {
			if (merged.isEmpty()) {
				merged.add(period)
			} else {
				val last = merged.last()
				val gapStart = last.endDate.plusDays(1)
				val gapEnd = period.startDate.minusDays(1)

				val isAdjacentOrOverlapping = !gapStart.isAfter(period.startDate)
				val isGapOnlyWeekend = if (!gapStart.isAfter(gapEnd)) {
					var current = gapStart
					var onlyWeekend = true
					while (!current.isAfter(gapEnd)) {
						if (current.dayOfWeek != DayOfWeek.SATURDAY && current.dayOfWeek != DayOfWeek.SUNDAY) {
							onlyWeekend = false
							break
						}
						current = current.plusDays(1)
					}
					onlyWeekend
				} else {
					true
				}

				if (isAdjacentOrOverlapping || isGapOnlyWeekend) {
					val newEndDate = if (period.endDate.isAfter(last.endDate)) period.endDate else last.endDate
					val primaryName = selectPrimaryName(last, period)
					merged[merged.lastIndex] = HolidayPeriod(
						name = primaryName.name,
						longName = primaryName.longName,
						startDate = last.startDate,
						endDate = newEndDate
					)
				} else {
					merged.add(period)
				}
			}
		}

		return merged
	}

	private fun selectPrimaryName(p1: HolidayPeriod, p2: HolidayPeriod): HolidayPeriod {
		val p1Generic = isGenericOrDateName(p1.longName.ifBlank { p1.name })
		val p2Generic = isGenericOrDateName(p2.longName.ifBlank { p2.name })

		return when {
			!p1Generic -> p1
			!p2Generic -> p2
			else -> if (p1.longName.isNotBlank() || p1.name.isNotBlank()) p1 else p2
		}
	}

	fun resolveHolidayName(period: HolidayPeriod, context: Context? = null): String {
		val raw = period.longName.ifBlank { period.name }
		if (!isGenericOrDateName(raw)) return raw.trim()

		val month = period.startDate.monthValue
		return when (month) {
			12, 1, 2 -> context?.getString(R.string.holiday_name_winter) ?: "Winterferien"
			3, 4, 5 -> context?.getString(R.string.holiday_name_spring) ?: "Osterferien"
			6, 7, 8 -> context?.getString(R.string.holiday_name_summer) ?: "Sommerferien"
			9, 10, 11 -> context?.getString(R.string.holiday_name_fall) ?: "Herbstferien"
			else -> context?.getString(R.string.holiday_name_default) ?: "Ferien"
		}
	}

	fun getHolidayInfo(
		displayedDate: LocalDate,
		holidays: List<HolidayPeriod>,
		firstLessonTime: LocalTime? = LocalTime.of(8, 0),
		today: LocalDate = LocalDate.now(),
		context: Context? = null,
	): HolidayInfo? {
		if (holidays.isEmpty()) return null

		val mergedHolidays = mergeHolidayPeriods(holidays)

		val matchingHoliday = mergedHolidays.firstOrNull { (_, _, start, end) ->
			!displayedDate.isBefore(start) && !displayedDate.isAfter(end)
		} ?: mergedHolidays.firstOrNull { (_, _, start, end) ->
			!today.isBefore(start) && !today.isAfter(end)
		} ?: return null

		val isTodayInHoliday = !today.isBefore(matchingHoliday.startDate) && !today.isAfter(matchingHoliday.endDate)
		val isTodayBeforeHoliday = today.isBefore(matchingHoliday.startDate)

		val daysTotal = (ChronoUnit.DAYS.between(matchingHoliday.startDate, matchingHoliday.endDate) + 1).toInt().coerceAtLeast(1)
		val daysPassedToday = (ChronoUnit.DAYS.between(matchingHoliday.startDate, today) + 1).toInt().coerceIn(0, daysTotal)

		var nextSchoolDay = matchingHoliday.endDate.plusDays(1)
		while (isWeekend(nextSchoolDay) || isInAnyHoliday(nextSchoolDay, mergedHolidays)) {
			nextSchoolDay = nextSchoolDay.plusDays(1)
		}

		val daysUntilSchoolStarts = ChronoUnit.DAYS.between(today, nextSchoolDay).toInt().coerceAtLeast(0)
		val daysUntilHolidayStarts = ChronoUnit.DAYS.between(today, matchingHoliday.startDate).toInt().coerceAtLeast(0)

		val isCurrentWeekDisplayed = isSameWeek(displayedDate, today)

		val resolvedName = resolveHolidayName(matchingHoliday, context)
		val motif = determineMotif(resolvedName, matchingHoliday.startDate)

		return HolidayInfo(
			name = resolvedName,
			startDate = matchingHoliday.startDate,
			endDate = matchingHoliday.endDate,
			daysTotal = daysTotal,
			daysPassedToday = daysPassedToday,
			daysUntilSchoolStarts = daysUntilSchoolStarts,
			daysUntilHolidayStarts = daysUntilHolidayStarts,
			firstSchoolDay = nextSchoolDay,
			firstLessonTime = firstLessonTime,
			motif = motif,
			isTodayInHoliday = isTodayInHoliday,
			isTodayBeforeHoliday = isTodayBeforeHoliday,
			isCurrentWeekDisplayed = isCurrentWeekDisplayed
		)
	}

	fun isWeekend(date: LocalDate): Boolean {
		return (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY)
	}

	private fun isInAnyHoliday(date: LocalDate, holidays: List<HolidayPeriod>): Boolean {
		return holidays.any { !date.isBefore(it.startDate) && !date.isAfter(it.endDate) }
	}

	private fun isSameWeek(date1: LocalDate, date2: LocalDate): Boolean {
		val start1 = date1.minusDays((date1.dayOfWeek.value - 1).toLong())
		val start2 = date2.minusDays((date2.dayOfWeek.value - 1).toLong())
		return start1.isEqual(start2)
	}

	fun determineMotif(name: String, startDate: LocalDate): HolidayMotif {
		val lowerName = name.lowercase()
		return when {
			lowerName.contains("winter") || lowerName.contains("weihnacht") || lowerName.contains("silvester") || lowerName.contains("neujahr") -> HolidayMotif.WINTER
			lowerName.contains("oster") || lowerName.contains("ostern") || lowerName.contains("frühling") || lowerName.contains("spring") -> HolidayMotif.SPRING
			lowerName.contains("sommer") || lowerName.contains("summer") || lowerName.contains("pfingst") || lowerName.contains("hitzefrei") -> HolidayMotif.SUMMER
			lowerName.contains("herbst") || lowerName.contains("autumn") || lowerName.contains("fall") -> HolidayMotif.FALL
			else -> when (startDate.monthValue) {
				12, 1, 2 -> HolidayMotif.WINTER
				3, 4, 5 -> HolidayMotif.SPRING
				6, 7, 8 -> HolidayMotif.SUMMER
				9, 10, 11 -> HolidayMotif.FALL
				else -> HolidayMotif.NEUTRAL
			}
		}
	}

	fun formatQuickAnswerString(context: Context, holidayInfo: HolidayInfo): String {
		val dateStr = holidayInfo.firstSchoolDay.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL))
		val timeStr = holidayInfo.firstLessonTime?.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)) ?: ""
		val days = holidayInfo.daysUntilSchoolStarts

		val daysText = context.resources.getQuantityString(R.plurals.holiday_days_until_school, days, days)
		return context.getString(
			R.string.holiday_quick_answer,
			holidayInfo.name,
			daysText,
			dateStr,
			timeStr
		)
	}
}
