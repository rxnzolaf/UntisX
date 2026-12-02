package com.rxnzolaf.untis.ui.common.holiday

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.domain.HolidayInfo
import com.rxnzolaf.untis.domain.HolidayMotif
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HolidayCard(
	holidayInfo: HolidayInfo,
	modifier: Modifier = Modifier,
	isCompact: Boolean = false,
	onShowGridAnyway: (() -> Unit)? = null
) {
	val isDark = isSystemInDarkTheme()

	// Theme color customization (Standard / Gaming / Legacy)
	val isGamingTheme = MaterialTheme.colorScheme.primary == Color(0xFF7C4DFF) || MaterialTheme.colorScheme.surface == Color(0xFF120B22)
	val isLegacyTheme = MaterialTheme.colorScheme.primary == Color(0xFF1976D2)

	val cardBgColor = when {
		isGamingTheme -> Color(0xFF1E1035)
		isLegacyTheme -> if (isDark) Color(0xFF263238) else Color(0xFFF5F5F5)
		else -> MaterialTheme.colorScheme.surfaceContainerHigh
	}

	val accentColor = when {
		isGamingTheme -> Color(0xFF00E5FF)
		isLegacyTheme -> Color(0xFFFF9800)
		else -> MaterialTheme.colorScheme.primary
	}

	val secondaryAccent = when {
		isGamingTheme -> Color(0xFFFF007F)
		isLegacyTheme -> Color(0xFF4CAF50)
		else -> MaterialTheme.colorScheme.tertiary
	}

	val textColor = when {
		isGamingTheme -> Color.White
		else -> MaterialTheme.colorScheme.onSurface
	}

	val subtextColor = when {
		isGamingTheme -> Color(0xFFB388FF)
		else -> MaterialTheme.colorScheme.onSurfaceVariant
	}

	val motifEmoji = when (holidayInfo.motif) {
		HolidayMotif.WINTER -> "❄️"
		HolidayMotif.SPRING -> "🌸"
		HolidayMotif.SUMMER -> "☀️"
		HolidayMotif.FALL -> "🍂"
		HolidayMotif.NEUTRAL -> "✨"
	}

	val quoteRes = when (holidayInfo.motif) {
		HolidayMotif.WINTER -> R.string.holiday_quote_winter
		HolidayMotif.SPRING -> R.string.holiday_quote_spring
		HolidayMotif.SUMMER -> R.string.holiday_quote_summer
		HolidayMotif.FALL -> R.string.holiday_quote_fall
		HolidayMotif.NEUTRAL -> R.string.holiday_quote_neutral
	}

	val subtitleText = when {
		!holidayInfo.isCurrentWeekDisplayed -> {
			val startFmt = holidayInfo.startDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
			val endFmt = holidayInfo.endDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
			"$startFmt – $endFmt"
		}
		holidayInfo.isTodayInHoliday -> {
			pluralStringResource(
				R.plurals.holiday_days_until_school,
				holidayInfo.daysUntilSchoolStarts,
				holidayInfo.daysUntilSchoolStarts
			)
		}
		holidayInfo.isTodayBeforeHoliday -> {
			pluralStringResource(
				R.plurals.holiday_starts_in_days,
				holidayInfo.daysUntilHolidayStarts,
				holidayInfo.daysUntilHolidayStarts
			)
		}
		else -> {
			val startFmt = holidayInfo.startDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
			val endFmt = holidayInfo.endDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
			"$startFmt – $endFmt"
		}
	}

	val dateFormatted = holidayInfo.firstSchoolDay.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
	val timeFormatted = holidayInfo.firstLessonTime?.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)) ?: ""

	val firstSchoolDayText = stringResource(R.string.holiday_first_school_day, dateFormatted, timeFormatted)

	val progress = if (holidayInfo.isTodayInHoliday && holidayInfo.daysTotal > 0) {
		(holidayInfo.daysPassedToday.toFloat() / holidayInfo.daysTotal.toFloat()).coerceIn(0f, 1f)
	} else {
		null
	}

	Card(
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(containerColor = cardBgColor),
		modifier = modifier
			.fillMaxWidth()
			.padding(12.dp)
			.semantics { contentDescription = "${holidayInfo.name}, $subtitleText" }
	) {
		if (isCompact) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(12.dp)
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier.fillMaxWidth()
				) {
					HolidayIllustration(
						motif = holidayInfo.motif,
						accentColor = accentColor,
						primaryColor = secondaryAccent,
						size = 44.dp
					)
					Spacer(modifier = Modifier.width(12.dp))
					Column(modifier = Modifier.weight(1f)) {
						Text(
							text = "${holidayInfo.name} $motifEmoji",
							style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
							color = textColor
						)
						Text(
							text = subtitleText,
							style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
							color = accentColor
						)
						Text(
							text = firstSchoolDayText,
							style = MaterialTheme.typography.labelSmall,
							color = subtextColor
						)
					}
					onShowGridAnyway?.let { onClick ->
						OutlinedButton(
							onClick = onClick,
							modifier = Modifier.padding(start = 8.dp)
						) {
							Text(text = stringResource(R.string.holiday_show_grid_anyway), fontSize = 11.sp)
						}
					}
				}

				progress?.let { p ->
					Spacer(modifier = Modifier.height(8.dp))
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Text(
							text = stringResource(R.string.holiday_day_x_of_y, holidayInfo.daysPassedToday, holidayInfo.daysTotal),
							style = MaterialTheme.typography.labelSmall,
							color = subtextColor
						)
						Text(
							text = "${(p * 100).toInt()}%",
							style = MaterialTheme.typography.labelSmall,
							color = subtextColor
						)
					}
					Spacer(modifier = Modifier.height(4.dp))
					LinearProgressIndicator(
						progress = { p },
						color = accentColor,
						trackColor = subtextColor.copy(alpha = 0.2f),
						modifier = Modifier
							.fillMaxWidth()
							.height(6.dp)
							.clip(RoundedCornerShape(3.dp))
					)
				}
			}
		} else {
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.fillMaxWidth()
					.padding(24.dp)
			) {
				HolidayIllustration(
					motif = holidayInfo.motif,
					accentColor = accentColor,
					primaryColor = secondaryAccent,
					size = 120.dp
				)

				Spacer(modifier = Modifier.height(16.dp))

				Text(
					text = "${holidayInfo.name} $motifEmoji",
					style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
					color = textColor,
					textAlign = TextAlign.Center
				)

				Spacer(modifier = Modifier.height(8.dp))

				Text(
					text = subtitleText,
					style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
					color = accentColor,
					textAlign = TextAlign.Center
				)

				Spacer(modifier = Modifier.height(4.dp))

				Text(
					text = firstSchoolDayText,
					style = MaterialTheme.typography.bodyMedium,
					color = subtextColor,
					textAlign = TextAlign.Center
				)

				progress?.let { p ->
					Spacer(modifier = Modifier.height(16.dp))

					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Text(
							text = stringResource(R.string.holiday_day_x_of_y, holidayInfo.daysPassedToday, holidayInfo.daysTotal),
							style = MaterialTheme.typography.labelMedium,
							color = subtextColor
						)
						Text(
							text = "${(p * 100).toInt()}%",
							style = MaterialTheme.typography.labelMedium,
							color = subtextColor
						)
					}
					Spacer(modifier = Modifier.height(4.dp))
					LinearProgressIndicator(
						progress = { p },
						color = accentColor,
						trackColor = subtextColor.copy(alpha = 0.2f),
						modifier = Modifier
							.fillMaxWidth()
							.height(8.dp)
							.clip(RoundedCornerShape(4.dp))
					)
				}

				Spacer(modifier = Modifier.height(12.dp))

				Text(
					text = stringResource(quoteRes),
					style = MaterialTheme.typography.bodySmall,
					color = subtextColor,
					textAlign = TextAlign.Center
				)

				onShowGridAnyway?.let { onClick ->
					Spacer(modifier = Modifier.height(16.dp))
					Button(
						onClick = onClick,
						colors = ButtonDefaults.buttonColors(
							containerColor = accentColor,
							contentColor = if (isGamingTheme) Color.Black else MaterialTheme.colorScheme.onPrimary
						)
					) {
						Text(text = stringResource(R.string.holiday_show_grid_anyway))
					}
				}
			}
		}
	}
}
