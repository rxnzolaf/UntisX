package com.rxnzolaf.untis.ui.pages.settings.fragments

import com.rxnzolaf.untis.ui.theme.Spacing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.data.database.UserDatabase
import com.rxnzolaf.untis.data.database.entities.CustomHolidayEntity
import com.rxnzolaf.untis.data.repository.LocalMasterDataRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SettingsCategoryCustomHolidays() {
	val context = LocalContext.current
	val scope = rememberCoroutineScope()
	val masterDataRepository = LocalMasterDataRepository.current
	val user = masterDataRepository.user
	val userId = user?.id ?: -1L

	val userDao = remember { UserDatabase.getInstance(context).userDao() }

	var customHolidays by remember { mutableStateOf<List<CustomHolidayEntity>>(emptyList()) }
	var editingHoliday by remember { mutableStateOf<CustomHolidayEntity?>(null) }
	var showAddDialog by remember { mutableStateOf(false) }

	LaunchedEffect(userId) {
		if (userId > 0L) {
			userDao.getCustomHolidaysFlow(userId).collect {
				customHolidays = it
			}
		}
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(Spacing.l)
	) {
		Text(
			text = stringResource(R.string.custom_holidays_title),
			style = MaterialTheme.typography.titleLarge
		)
		Text(
			text = stringResource(R.string.custom_holidays_desc),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)

		Spacer(modifier = Modifier.height(Spacing.m))

		OutlinedButton(
			onClick = {
				editingHoliday = CustomHolidayEntity(
					userId = userId,
					name = "",
					startDate = LocalDate.now(),
					endDate = LocalDate.now().plusDays(7)
				)
				showAddDialog = true
			},
			modifier = Modifier.fillMaxWidth()
		) {
			Icon(Icons.Outlined.Add, contentDescription = null)
			Spacer(modifier = Modifier.padding(start = Spacing.s))
			Text(stringResource(R.string.custom_holidays_add))
		}

		Spacer(modifier = Modifier.height(Spacing.l))

		if (customHolidays.isEmpty()) {
			Card(modifier = Modifier.fillMaxWidth()) {
				Column(
					horizontalAlignment = Alignment.CenterHorizontally,
					modifier = Modifier
						.fillMaxWidth()
						.padding(Spacing.xl)
				) {
					Text(
						text = stringResource(R.string.custom_holidays_empty),
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
		} else {
			Column(modifier = Modifier.fillMaxWidth()) {
				customHolidays.forEach { holiday ->
					val dateText = "${holiday.startDate.format(DateTimeFormatter.ISO_LOCAL_DATE)} - ${holiday.endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)}"
					ListItem(
						headlineContent = { Text(holiday.name) },
						supportingContent = { Text(dateText) },
						trailingContent = {
							IconButton(onClick = {
								scope.launch {
									userDao.deleteCustomHoliday(holiday)
								}
							}) {
								Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.all_delete))
							}
						},
						modifier = Modifier
							.fillMaxWidth()
							.clickable {
								editingHoliday = holiday
								showAddDialog = true
							}
					)
					HorizontalDivider()
				}
			}
		}
	}

	if (showAddDialog && editingHoliday != null) {
		var name by remember { mutableStateOf(editingHoliday!!.name) }
		var startDateStr by remember { mutableStateOf(editingHoliday!!.startDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
		var endDateStr by remember { mutableStateOf(editingHoliday!!.endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
		var errorMessage by remember { mutableStateOf<String?>(null) }

		AlertDialog(
			onDismissRequest = {
				showAddDialog = false
				editingHoliday = null
				errorMessage = null
			},
			title = { Text(stringResource(R.string.custom_holidays_add)) },
			text = {
				Column {
					OutlinedTextField(
						value = name,
						onValueChange = {
							name = it
							errorMessage = null
						},
						label = { Text(stringResource(R.string.custom_holidays_name)) },
						singleLine = true,
						modifier = Modifier.fillMaxWidth()
					)
					Spacer(modifier = Modifier.height(Spacing.s))
					OutlinedTextField(
						value = startDateStr,
						onValueChange = {
							startDateStr = it
							errorMessage = null
						},
						label = { Text(stringResource(R.string.custom_holidays_start_date)) },
						singleLine = true,
						modifier = Modifier.fillMaxWidth()
					)
					Spacer(modifier = Modifier.height(Spacing.s))
					OutlinedTextField(
						value = endDateStr,
						onValueChange = {
							endDateStr = it
							errorMessage = null
						},
						label = { Text(stringResource(R.string.custom_holidays_end_date)) },
						singleLine = true,
						modifier = Modifier.fillMaxWidth()
					)

					errorMessage?.let { error ->
						Spacer(modifier = Modifier.height(Spacing.s))
						Text(
							text = error,
							color = MaterialTheme.colorScheme.error,
							style = MaterialTheme.typography.bodySmall
						)
					}
				}
			},
			confirmButton = {
				Button(onClick = {
					if (name.trim().isEmpty()) {
						errorMessage = context.getString(R.string.custom_holidays_error_name_empty)
						return@Button
					}

					val start = runCatching { LocalDate.parse(startDateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
					val end = runCatching { LocalDate.parse(endDateStr.trim(), DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()

					if (start == null || end == null) {
						errorMessage = context.getString(R.string.custom_holidays_error_date_format)
						return@Button
					}

					if (end.isBefore(start)) {
						errorMessage = context.getString(R.string.custom_holidays_error_date_range)
						return@Button
					}

					scope.launch {
						userDao.upsertCustomHoliday(
							editingHoliday!!.copy(
								name = name.trim(),
								startDate = start,
								endDate = end
							)
						)
					}
					showAddDialog = false
					editingHoliday = null
					errorMessage = null
				}) {
					Text(stringResource(R.string.all_save))
				}
			},
			dismissButton = {
				TextButton(onClick = {
					showAddDialog = false
					editingHoliday = null
					errorMessage = null
				}) {
					Text(stringResource(R.string.all_cancel))
				}
			}
		)
	}
}
