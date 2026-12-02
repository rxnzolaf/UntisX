package com.rxnzolaf.untis.ui.common.holiday

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rxnzolaf.untis.domain.HolidayMotif
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HolidayIllustration(
	motif: HolidayMotif,
	accentColor: Color,
	primaryColor: Color,
	modifier: Modifier = Modifier,
	size: Dp = 120.dp,
) {
	val context = LocalContext.current
	val animationsEnabled = remember(context) {
		try {
			Settings.Global.getFloat(
				context.contentResolver,
				Settings.Global.ANIMATOR_DURATION_SCALE,
				1f
			) != 0f
		} catch (_: Exception) {
			true
		}
	}

	val infiniteTransition = rememberInfiniteTransition(label = "HolidayAnimation")
	val rotation by if (animationsEnabled) {
		infiniteTransition.animateFloat(
			initialValue = 0f,
			targetValue = 360f,
			animationSpec = infiniteRepeatable(
				animation = tween(20000, easing = LinearEasing),
				repeatMode = RepeatMode.Restart
			),
			label = "Rotation"
		)
	} else {
		remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
	}

	val floatOffset by if (animationsEnabled) {
		infiniteTransition.animateFloat(
			initialValue = -6f,
			targetValue = 6f,
			animationSpec = infiniteRepeatable(
				animation = tween(2500, easing = LinearEasing),
				repeatMode = RepeatMode.Reverse
			),
			label = "FloatOffset"
		)
	} else {
		remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
	}

	Canvas(
		modifier = modifier
			.size(size)
			.aspectRatio(1f)
	) {
		val width = this.size.width
		val height = this.size.height
		val center = Offset(width / 2f, height / 2f + floatOffset)

		when (motif) {
			HolidayMotif.SUMMER -> drawSummerMotif(center, width, rotation, accentColor, primaryColor)
			HolidayMotif.WINTER -> drawWinterMotif(center, width, rotation, accentColor, primaryColor)
			HolidayMotif.SPRING -> drawSpringMotif(center, width, rotation, accentColor, primaryColor)
			HolidayMotif.FALL -> drawFallMotif(center, width, rotation, accentColor, primaryColor)
			HolidayMotif.NEUTRAL -> drawNeutralMotif(center, width, rotation, accentColor, primaryColor)
		}
	}
}

private fun DrawScope.drawSummerMotif(
	center: Offset,
	size: Float,
	rotation: Float,
	accentColor: Color,
	primaryColor: Color,
) {
	val radius = size * 0.22f

	// Sun rays
	rotate(rotation, center) {
		val numRays = 8
		for (i in 0 until numRays) {
			val angle = (i * 360f / numRays) * (Math.PI / 180f)
			val start = Offset(
				center.x + (radius + 8f) * cos(angle).toFloat(),
				center.y + (radius + 8f) * sin(angle).toFloat()
			)
			val end = Offset(
				center.x + (radius + 20f) * cos(angle).toFloat(),
				center.y + (radius + 20f) * sin(angle).toFloat()
			)
			drawLine(
				color = accentColor,
				start = start,
				end = end,
				strokeWidth = 4f
			)
		}
	}

	// Sun core
	drawCircle(
		color = accentColor,
		radius = radius,
		center = center
	)

	// Palm silhouette / waves at bottom
	val path = Path().apply {
		moveTo(center.x - radius * 1.5f, center.y + radius * 0.8f)
		quadraticTo(
			center.x - radius * 0.5f, center.y + radius * 1.4f,
			center.x + radius * 0.5f, center.y + radius * 0.8f
		)
		quadraticTo(
			center.x + radius * 1.2f, center.y + radius * 0.4f,
			center.x + radius * 1.8f, center.y + radius * 1.0f
		)
	}
	drawPath(
		path = path,
		color = primaryColor,
		style = Stroke(width = 6f)
	)
}

private fun DrawScope.drawWinterMotif(
	center: Offset,
	size: Float,
	rotation: Float,
	accentColor: Color,
	primaryColor: Color,
) {
	// Central Snowflake
	rotate(rotation, center) {
		val branches = 6
		val branchLen = size * 0.35f
		for (i in 0 until branches) {
			val angle = (i * 360f / branches) * (Math.PI / 180f)
			val end = Offset(
				center.x + branchLen * cos(angle).toFloat(),
				center.y + branchLen * sin(angle).toFloat()
			)
			drawLine(
				color = accentColor,
				start = center,
				end = end,
				strokeWidth = 5f
			)

			// Sub-branches
			val mid = Offset(
				center.x + (branchLen * 0.6f) * cos(angle).toFloat(),
				center.y + (branchLen * 0.6f) * sin(angle).toFloat()
			)
			val sideAngle1 = angle + Math.PI / 4
			val sideAngle2 = angle - Math.PI / 4
			val sideLen = branchLen * 0.25f

			drawLine(
				color = accentColor,
				start = mid,
				end = Offset(
					mid.x + sideLen * cos(sideAngle1).toFloat(),
					mid.y + sideLen * sin(sideAngle1).toFloat()
				),
				strokeWidth = 4f
			)
			drawLine(
				color = accentColor,
				start = mid,
				end = Offset(
					mid.x + sideLen * cos(sideAngle2).toFloat(),
					mid.y + sideLen * sin(sideAngle2).toFloat()
				),
				strokeWidth = 4f
			)
		}
	}
}

private fun DrawScope.drawSpringMotif(
	center: Offset,
	size: Float,
	rotation: Float,
	accentColor: Color,
	primaryColor: Color,
) {
	val petalRadius = size * 0.16f
	val numPetals = 5

	rotate(rotation * 0.5f, center) {
		for (i in 0 until numPetals) {
			val angle = (i * 360f / numPetals) * (Math.PI / 180f)
			val petalCenter = Offset(
				center.x + (petalRadius * 1.1f) * cos(angle).toFloat(),
				center.y + (petalRadius * 1.1f) * sin(angle).toFloat()
			)
			drawCircle(
				color = accentColor.copy(alpha = 0.85f),
				radius = petalRadius,
				center = petalCenter
			)
		}
	}

	// Flower center
	drawCircle(
		color = primaryColor,
		radius = petalRadius * 0.8f,
		center = center
	)
}

private fun DrawScope.drawFallMotif(
	center: Offset,
	size: Float,
	rotation: Float,
	accentColor: Color,
	primaryColor: Color,
) {
	// Autumn leaf shape
	val leafPath = Path().apply {
		moveTo(center.x, center.y - size * 0.35f)
		cubicTo(
			center.x + size * 0.3f, center.y - size * 0.1f,
			center.x + size * 0.35f, center.y + size * 0.2f,
			center.x, center.y + size * 0.35f
		)
		cubicTo(
			center.x - size * 0.35f, center.y + size * 0.2f,
			center.x - size * 0.3f, center.y - size * 0.1f,
			center.x, center.y - size * 0.35f
		)
	}

	rotate(sin(rotation * (Math.PI / 180f)).toFloat() * 12f, center) {
		drawPath(
			path = leafPath,
			color = accentColor
		)

		// Leaf vein
		drawLine(
			color = primaryColor,
			start = Offset(center.x, center.y - size * 0.3f),
			end = Offset(center.x, center.y + size * 0.3f),
			strokeWidth = 4f
		)
	}
}

private fun DrawScope.drawNeutralMotif(
	center: Offset,
	size: Float,
	rotation: Float,
	accentColor: Color,
	primaryColor: Color,
) {
	// Sun + Cloud
	val sunCenter = Offset(center.x - size * 0.15f, center.y - size * 0.1f)
	val sunRadius = size * 0.22f

	rotate(rotation, sunCenter) {
		for (i in 0 until 6) {
			val angle = (i * 360f / 6) * (Math.PI / 180f)
			drawLine(
				color = accentColor,
				start = Offset(
					sunCenter.x + (sunRadius + 6f) * cos(angle).toFloat(),
					sunCenter.y + (sunRadius + 6f) * sin(angle).toFloat()
				),
				end = Offset(
					sunCenter.x + (sunRadius + 16f) * cos(angle).toFloat(),
					sunCenter.y + (sunRadius + 16f) * sin(angle).toFloat()
				),
				strokeWidth = 4f
			)
		}
	}

	drawCircle(
		color = accentColor,
		radius = sunRadius,
		center = sunCenter
	)

	// Cloud
	val cloudCenter = Offset(center.x + size * 0.1f, center.y + size * 0.15f)
	val cloudRadius = size * 0.16f

	drawCircle(
		color = primaryColor.copy(alpha = 0.9f),
		radius = cloudRadius,
		center = cloudCenter
	)
	drawCircle(
		color = primaryColor.copy(alpha = 0.9f),
		radius = cloudRadius * 0.8f,
		center = Offset(cloudCenter.x - cloudRadius * 0.9f, cloudCenter.y + cloudRadius * 0.2f)
	)
	drawCircle(
		color = primaryColor.copy(alpha = 0.9f),
		radius = cloudRadius * 0.7f,
		center = Offset(cloudCenter.x + cloudRadius * 0.9f, cloudCenter.y + cloudRadius * 0.2f)
	)
}
