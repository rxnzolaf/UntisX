package com.rxnzolaf.untis.ui.dialogs

import com.rxnzolaf.untis.ui.theme.Spacing
import androidx.compose.ui.res.stringResource
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.ui.common.LabeledCheckbox
import com.rxnzolaf.untis.ui.functional.bottomInsets
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackDialog(
	visible: Boolean,
	onDismiss: () -> Unit
) {
	val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	val scope = rememberCoroutineScope()
	val context = LocalContext.current

	var feedbackText by rememberSaveable { mutableStateOf("") }
	var screenshotState by rememberSaveable { mutableStateOf(false) }

	fun sendFeedback() = scope.launch {
		val body = "### Feedback\n$feedbackText"
		val uri = Uri.Builder()
			.scheme("https")
			.authority("github.com")
			.path("/rxnzolaf/UntisX/issues/new")
			.appendQueryParameter("labels", "feedback")
			.appendQueryParameter("title", "[Feedback]")
			.appendQueryParameter("body", body)
			.build()

		val intent = Intent(Intent.ACTION_VIEW, uri)
		context.startActivity(intent)

		feedbackText = ""
		screenshotState = false
		onDismiss()
	}

	LaunchedEffect(visible) {
		if (visible) {
			sheetState.show()
		} else {
			sheetState.hide()
		}
	}

	if (visible)
		ModalBottomSheet(
			onDismissRequest = onDismiss,
			sheetState = sheetState
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.verticalScroll(rememberScrollState())
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.SpaceBetween,
					modifier = Modifier
						.fillMaxWidth()
						.padding(start = Spacing.l, end = Spacing.l, bottom = Spacing.s)
				) {
					Text(
						text = stringResource(R.string.feedback_title),
						style = MaterialTheme.typography.headlineLarge
					)

					Icon(
						painter = painterResource(id = R.drawable.all_feedback),
						modifier = Modifier
							.size(72.dp)
							.padding(start = Spacing.l, end = Spacing.s),
						contentDescription = null
					)
				}

				Text(
					text = stringResource(R.string.feedback_description),
					modifier = Modifier
						.padding(horizontal = Spacing.l)
				)

				OutlinedTextField(
					value = feedbackText,
					onValueChange = { feedbackText = it },
					label = { Text(stringResource(R.string.feedback_field)) },
					minLines = 4,
					maxLines = 12,
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = Spacing.l, vertical = Spacing.l)
				)

				LabeledCheckbox(
					label = { Text(text = stringResource(R.string.feedback_screenshot)) },
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = Spacing.l),
					checked = screenshotState,
					onCheckedChange = { screenshotState = it }
				)

				Row(
					horizontalArrangement = Arrangement.End,
					modifier = Modifier
						.fillMaxWidth()
						.padding(Spacing.l)
						.bottomInsets()

				) {
					Button(
						enabled = feedbackText.isNotBlank(),
						onClick = { sendFeedback() }
					) {
						Text(text = stringResource(R.string.feedback_send))
					}
				}
			}
		}
}
