package com.rxnzolaf.untis.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidayDetectorTest {

	@Test
	fun testIgnoreHugeOrInvalidEntries() {
		val hugeEntry = HolidayPeriod(
			name = "26.5.",
			startDate = LocalDate.of(2021, 11, 1),
			endDate = LocalDate.of(2027, 5, 28) // 2035 days, should be filtered out
		)
		val normalEntry = HolidayPeriod(
			name = "Winterferien",
			startDate = LocalDate.of(2026, 12, 22),
			endDate = LocalDate.of(2027, 1, 6)
		)

		val merged = HolidayDetector.mergeHolidayPeriods(listOf(hugeEntry, normalEntry))
		assertEquals(1, merged.size)
		assertEquals("Winterferien", merged.first().name)
	}

	@Test
	fun testMergeSplitHolidaysAcrossWeekend() {
		val part1 = HolidayPeriod(
			name = "Ferien3",
			startDate = LocalDate.of(2026, 12, 22), // Tuesday
			endDate = LocalDate.of(2026, 12, 26)    // Saturday
		)
		val part2 = HolidayPeriod(
			name = "Ferien4",
			startDate = LocalDate.of(2026, 12, 29), // Tuesday (Dec 27-28 is weekend)
			endDate = LocalDate.of(2027, 1, 6)       // Wednesday
		)

		val merged = HolidayDetector.mergeHolidayPeriods(listOf(part1, part2))
		assertEquals(1, merged.size)
		assertEquals(LocalDate.of(2026, 12, 22), merged.first().startDate)
		assertEquals(LocalDate.of(2027, 1, 6), merged.first().endDate)
		// Generic name "Ferien3"/"Ferien4" in Dec should resolve to Winterferien
		assertEquals("Winterferien", HolidayDetector.resolveHolidayName(merged.first()))
	}

	@Test
	fun testGenericNameResolutionDateLike() {
		assertEquals("Sommerferien", HolidayDetector.resolveHolidayName(HolidayPeriod(name = "26.5.", startDate = LocalDate.of(2026, 7, 10), endDate = LocalDate.of(2026, 7, 15))))
		assertEquals("Winterferien", HolidayDetector.resolveHolidayName(HolidayPeriod(name = "Ferien4", startDate = LocalDate.of(2026, 12, 25), endDate = LocalDate.of(2027, 1, 2))))
	}

	@Test
	fun testTodayBeforeInsideAfterBlock() {
		val holiday = HolidayPeriod(
			name = "Ferien",
			startDate = LocalDate.of(2026, 12, 22),
			endDate = LocalDate.of(2027, 1, 6)
		)

		// Before
		val infoBefore = HolidayDetector.getHolidayInfo(
			displayedDate = LocalDate.of(2026, 12, 22),
			holidays = listOf(holiday),
			today = LocalDate.of(2026, 12, 15)
		)
		assertNotNull(infoBefore)
		assertTrue(infoBefore!!.isTodayBeforeHoliday)
		assertFalse(infoBefore.isTodayInHoliday)
		assertEquals(7, infoBefore.daysUntilHolidayStarts)

		// Inside (Middle day Dec 30)
		val infoInside = HolidayDetector.getHolidayInfo(
			displayedDate = LocalDate.of(2026, 12, 30),
			holidays = listOf(holiday),
			today = LocalDate.of(2026, 12, 30)
		)
		assertNotNull(infoInside)
		assertFalse(infoInside!!.isTodayBeforeHoliday)
		assertTrue(infoInside.isTodayInHoliday)
		assertEquals(9, infoInside.daysPassedToday)
		assertEquals(16, infoInside.daysTotal)

		// After (Jan 7)
		val infoAfter = HolidayDetector.getHolidayInfo(
			displayedDate = LocalDate.of(2027, 1, 8),
			holidays = listOf(holiday),
			today = LocalDate.of(2027, 1, 7)
		)
		assertNull(infoAfter)
	}

	@Test
	fun testDisplayedWeekDifferentFromCurrentWeek() {
		val holiday = HolidayPeriod(
			name = "Winterferien",
			startDate = LocalDate.of(2026, 12, 22),
			endDate = LocalDate.of(2027, 1, 6)
		)

		// Today is Dec 15 (current week of Dec 14), but viewing week of Jan 4, 2027
		val info = HolidayDetector.getHolidayInfo(
			displayedDate = LocalDate.of(2027, 1, 4),
			holidays = listOf(holiday),
			today = LocalDate.of(2026, 12, 15)
		)
		assertNotNull(info)
		assertFalse(info!!.isCurrentWeekDisplayed)
	}

	@Test
	fun testEmptyAndFerien3Names() {
		val emptyNamePeriod = HolidayPeriod(name = "", startDate = LocalDate.of(2026, 10, 20), endDate = LocalDate.of(2026, 10, 31))
		assertEquals("Herbstferien", HolidayDetector.resolveHolidayName(emptyNamePeriod))

		val ferien3Period = HolidayPeriod(name = "Ferien3", startDate = LocalDate.of(2026, 12, 22), endDate = LocalDate.of(2027, 1, 6))
		assertEquals("Winterferien", HolidayDetector.resolveHolidayName(ferien3Period))
	}

	@Test
	fun testFridayToMondayTouchingEntries() {
		val p1 = HolidayPeriod(name = "Day1", startDate = LocalDate.of(2027, 1, 22), endDate = LocalDate.of(2027, 1, 22)) // Friday
		val p2 = HolidayPeriod(name = "Day2", startDate = LocalDate.of(2027, 1, 25), endDate = LocalDate.of(2027, 1, 25)) // Monday (Jan 23-24 weekend)
		val merged = HolidayDetector.mergeHolidayPeriods(listOf(p1, p2))
		assertEquals(1, merged.size)
		assertEquals(LocalDate.of(2027, 1, 22), merged.first().startDate)
		assertEquals(LocalDate.of(2027, 1, 25), merged.first().endDate)
	}

	@Test
	fun testNormalSchoolWeekInJanuary_NoHoliday() {
		val januaryWeekDate = LocalDate.of(2027, 1, 27) // Normal school week in late January
		val info = HolidayDetector.getHolidayInfo(januaryWeekDate, emptyList(), today = LocalDate.of(2027, 1, 27))
		assertNull(info)
	}
}
