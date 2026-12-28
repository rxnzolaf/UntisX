package com.rxnzolaf.untis.ui.weekview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.ui.theme.LocalUntisTheme
import com.rxnzolaf.untis.ui.theme.Sizes
import com.rxnzolaf.untis.ui.theme.readableOn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rxnzolaf.untis.ui.common.ifNotNull
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

sealed class EventStyle(
	private val colorForScheme: (ColorScheme) -> Color,
	private val textColorForScheme: (ColorScheme) -> Color,
) {
	object Transparent : EventStyle({ Color.Transparent }, { it.onSurface })
	object ThemePrimary : EventStyle({ it.primary }, { it.onPrimary })
	object ThemeSecondary : EventStyle({ it.secondary }, { it.onSecondary })
	object ThemeTertiary : EventStyle({ it.tertiary }, { it.onTertiary })
	object ThemeError : EventStyle({ it.error }, { it.onError })

	/** @param textColor preferred text color, replaced if it isn't readable on [color] */
	data class Custom(
		val color: Color,
		val textColor: Color = Color.Unspecified
	) : EventStyle({ color }, { textColor })

	@Composable
	fun color() = colorForScheme(MaterialTheme.colorScheme)

	@Composable
	fun textColor() = textColorForScheme(MaterialTheme.colorScheme)
}

enum class LessonStatus { CANCELLED, EXAM, IRREGULAR }

data class Event<T>(
	var title: CharSequence,
	var top: CharSequence = "",
	var bottom: CharSequence = "",
	var eventStyle: EventStyle,
	var start: LocalDateTime,
	var end: LocalDateTime,
	val data: T? = null,
	val status: LessonStatus? = null
) {
	var numSimultaneous: Int = 1 // relative width is determined by 1/x
	var offsetSteps: Int = 0 // x-offset in multiples of width
	var simultaneousEvents = mutableSetOf<Event<T>>()
}

data class Holiday(
	var title: CharSequence,
	var colorScheme: EventStyle,
	var start: LocalDate,
	var end: LocalDate,
)

@Composable
fun <T> WeekViewEvent(
	event: Event<T>,
	modifier: Modifier = Modifier,
	currentTime: LocalDateTime = LocalDateTime.now(),
	innerPadding: Dp = 2.dp,
	onClick: (() -> Unit)? = null,
) {
	val textMeasurer = rememberTextMeasurer()
	val eventStyle = LocalWeekViewEventStyle.current
	val theme = LocalUntisTheme.current
	val outerPadding = eventStyle.padding.dp
	val shape = RoundedCornerShape(eventStyle.cornerRadius.dp)

	val isFullDayEvent = event.data == null

	val color = event.eventStyle.color().compositeOver(MaterialTheme.colorScheme.background)
	val textColor = readableOn(event.eventStyle.textColor(), color)
	// Past lessons move away from the text color, so the contrast never gets worse
	val pastColor = lerp(color, if (textColor.luminance() > .5f) Color.Black else Color.White, .3f)

	val holidayColor = MaterialTheme.colorScheme.onSurfaceVariant
	val holidayTextStyle = MaterialTheme.typography.bodyLarge + eventStyle.lessonNameStyle

	val statusColor = when (event.status) {
		LessonStatus.CANCELLED -> theme.status.cancelled
		LessonStatus.EXAM -> theme.status.exam
		LessonStatus.IRREGULAR -> theme.status.irregular
		null -> Color.Transparent
	}

	BoxWithConstraints(
		modifier = modifier
			.fillMaxSize()
			.padding(outerPadding)
			.clip(shape)
			.drawBehind {
				if (!isFullDayEvent) {
					drawVerticalSplitRect(
						pastColor,
						color,
						size = size,
						division = ((currentTime.seconds() - event.start.seconds()).toFloat() /
								(event.end.seconds() - event.start.seconds()).toFloat()).coerceIn(0f, 1f)
					)
				}
			}
			.drawWithContent {
				drawContent()

				val stroke = Sizes.statusBorder.toPx()
				val radius = CornerRadius(eventStyle.cornerRadius.dp.toPx())
				when (event.status) {
					LessonStatus.CANCELLED, LessonStatus.EXAM -> drawRoundRect(
						color = statusColor,
						topLeft = Offset(stroke / 2, stroke / 2),
						size = Size(size.width - stroke, size.height - stroke),
						cornerRadius = radius,
						style = Stroke(
							width = stroke,
							pathEffect = if (event.status == LessonStatus.CANCELLED)
								PathEffect.dashPathEffect(floatArrayOf(stroke * 3, stroke * 2))
							else null
						)
					)

					LessonStatus.IRREGULAR -> drawRect(
						color = statusColor,
						size = Size(Sizes.statusBar.toPx(), size.height)
					)

					null -> Unit
				}

				if (isFullDayEvent) {
					val textSize = textMeasurer.measure(event.title.asAnnotatedString(), holidayTextStyle)

					rotate(90f, Offset(0f, 0f)) {
						translate((size.width - textSize.size.height) / 2, -(size.width + textSize.size.height) / 2) {
							drawText(
								textMeasurer,
								text = event.title.asAnnotatedString(),
								style = holidayTextStyle.copy(color = holidayColor),
								overflow = TextOverflow.Visible,
								softWrap = false
							)
						}
					}
				}
			}
			.ifNotNull(onClick) {
				if (event.data != null) {
					clickable(onClick = it)
				} else this
			}
			.padding(horizontal = innerPadding)
	) {
		if (!isFullDayEvent) {
			val decoration =
				if (event.status == LessonStatus.CANCELLED) TextDecoration.LineThrough else TextDecoration.None
			val infoStyle = (MaterialTheme.typography.bodySmall + eventStyle.lessonInfoStyle).copy(
				color = textColor,
				textDecoration = decoration,
				textAlign = if (eventStyle.lessonInfoCentered) TextAlign.Center else TextAlign.Start,
			)
			val titleStyle = (MaterialTheme.typography.bodyLarge + eventStyle.lessonNameStyle).copy(
				color = textColor,
				textDecoration = decoration,
				textAlign = TextAlign.Center,
				lineHeight = TextUnit.Unspecified,
			)

			// Small blocks (short lessons, large system font) drop the info lines before the subject
			val infoLine = with(LocalDensity.current) { (infoStyle.fontSize.takeIf { it.isSp } ?: 12.sp).toDp() * 1.4f }
			val showBottom = maxHeight >= infoLine * 3
			val showTop = maxHeight >= infoLine * 4
			val hasChip = event.status != null

			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier
					.fillMaxSize()
					.padding(start = if (event.status == LessonStatus.IRREGULAR) Sizes.statusBar else 0.dp)
			) {
				if (showTop)
					Text(
						text = event.top.asAnnotatedString(),
						style = infoStyle,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
						modifier = Modifier
							.fillMaxWidth()
							.padding(end = if (hasChip) Sizes.statusChip else 0.dp)
					)

				Box(
					contentAlignment = Alignment.Center,
					modifier = Modifier
						.weight(1f)
						.fillMaxWidth()
				) {
					BasicText(
						text = event.title.asAnnotatedString(),
						style = titleStyle,
						maxLines = if (showTop) 2 else 1,
						overflow = TextOverflow.Ellipsis,
						autoSize = TextAutoSize.StepBased(
							minFontSize = 9.sp,
							maxFontSize = titleStyle.fontSize.takeIf { it.isSp } ?: 16.sp,
							stepSize = 1.sp
						),
						modifier = Modifier.fillMaxWidth()
					)
				}

				if (showBottom)
					Text(
						text = event.bottom.asAnnotatedString(),
						style = infoStyle.copy(
							textAlign = if (eventStyle.lessonInfoCentered) TextAlign.Center else TextAlign.End
						),
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
						modifier = Modifier.fillMaxWidth()
					)
			}

			event.status?.let { status ->
				Icon(
					painter = painterResource(
						when (status) {
							LessonStatus.CANCELLED -> R.drawable.all_cross
							LessonStatus.EXAM -> R.drawable.infocenter_exam
							LessonStatus.IRREGULAR -> R.drawable.all_swap
						}
					),
					contentDescription = stringResource(
						when (status) {
							LessonStatus.CANCELLED -> R.string.all_status_cancelled
							LessonStatus.EXAM -> R.string.all_exam
							LessonStatus.IRREGULAR -> R.string.all_status_irregular
						}
					),
					tint = readableOn(Color.White, statusColor),
					modifier = Modifier
						.align(Alignment.TopEnd)
						.padding(top = Sizes.statusBorder)
						.size(Sizes.statusChip)
						.background(statusColor, CircleShape)
						.padding(2.dp)
				)
			}
		}
	}
}

private fun CharSequence.asAnnotatedString(): AnnotatedString = let {
	it as? AnnotatedString ?: AnnotatedString(it.toString())
}

private fun LocalDateTime.seconds() = atZone(ZoneId.systemDefault()).toEpochSecond()

@Preview(showBackground = true)
@Composable
fun EventPreview() {
	WeekViewStyle {
		WeekViewEvent(
			event = Event<Nothing>(
				title = "Test",
				eventStyle = EventStyle.ThemePrimary,
				start = LocalDateTime.parse("2021-05-18T09:00:00"),
				end = LocalDateTime.parse("2021-05-18T11:00:00"),
				top = "This is a",
				bottom = "event"
			),
			modifier = Modifier.sizeIn(maxHeight = 64.dp, maxWidth = 72.dp)
		)
	}
}

@Preview(showBackground = true)
@Composable
fun EventStyledPreview() {
	WeekViewStyle(
		weekViewEventStyle = WeekViewEventStyle(
			padding = 4,
			cornerRadius = 8,
			lessonNameStyle = MaterialTheme.typography.bodyLarge,
			lessonInfoStyle = MaterialTheme.typography.bodySmall,
			lessonInfoCentered = true,
		)
	) {
		WeekViewEvent(
			event = Event<Nothing>(
				title = "Styled",
				eventStyle = EventStyle.ThemePrimary,
				start = LocalDateTime.parse("2021-05-18T09:00:00"),
				end = LocalDateTime.parse("2021-05-18T11:00:00"),
				top = "This is a",
				bottom = "event"
			),
			modifier = Modifier.sizeIn(maxHeight = 64.dp, maxWidth = 72.dp)
		)
	}
}

@Preview(showBackground = true)
@Composable
fun HolidayEventPreview() {
	WeekViewStyle {
		WeekViewEvent(
			event = Event<Nothing>(
				title = "Test Holiday",
				eventStyle = EventStyle.Transparent,
				start = LocalDateTime.parse("2021-05-18T00:00:00"),
				end = LocalDateTime.parse("2021-05-18T23:59:59"),
			),
			modifier = Modifier.sizeIn(maxHeight = 192.dp, maxWidth = 72.dp)
		)
	}
}
