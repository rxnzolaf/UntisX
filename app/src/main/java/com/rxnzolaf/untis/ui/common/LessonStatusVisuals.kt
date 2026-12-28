package com.rxnzolaf.untis.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.ui.theme.LocalUntisTheme
import com.rxnzolaf.untis.ui.theme.Sizes
import com.rxnzolaf.untis.ui.theme.Spacing
import com.rxnzolaf.untis.ui.weekview.LessonStatus

val LessonStatus.iconRes: Int
	get() = when (this) {
		LessonStatus.CANCELLED -> R.drawable.all_cross
		LessonStatus.EXAM -> R.drawable.infocenter_exam
		LessonStatus.IRREGULAR -> R.drawable.all_swap
	}

val LessonStatus.labelRes: Int
	get() = when (this) {
		LessonStatus.CANCELLED -> R.string.all_status_cancelled
		LessonStatus.EXAM -> R.string.all_exam
		LessonStatus.IRREGULAR -> R.string.all_status_irregular
	}

@Composable
fun LessonStatus.color(): Color = LocalUntisTheme.current.status.let {
	when (this) {
		LessonStatus.CANCELLED -> it.cancelled
		LessonStatus.EXAM -> it.exam
		LessonStatus.IRREGULAR -> it.irregular
	}
}

/** Icon and text in the status color, outlined, for places with enough room. */
@Composable
fun LessonStatusLabel(status: LessonStatus, modifier: Modifier = Modifier) {
	val color = status.color()
	Surface(
		shape = MaterialTheme.shapes.small,
		color = Color.Transparent,
		contentColor = color,
		border = BorderStroke(Sizes.statusBorder, color),
		modifier = modifier
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(Spacing.s),
			modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.xs)
		) {
			Icon(painterResource(status.iconRes), contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
			Text(stringResource(status.labelRes), style = MaterialTheme.typography.labelLarge)
		}
	}
}
