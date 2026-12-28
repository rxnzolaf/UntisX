package com.rxnzolaf.untis.ui.pages.settings

import com.rxnzolaf.untis.ui.theme.Spacing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sapuseven.compose.protostore.ui.preferences.ListPreference
import com.rxnzolaf.untis.data.settings.model.AppTheme
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.rxnzolaf.untis.R
import com.rxnzolaf.untis.ui.navigation.AppRoutes
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryAbout
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryAboutContributors
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryAboutLibraries
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryCustomNames
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryGeneral
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryNotifications
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryStyling
import com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryTimetable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rxnzolaf.untis.data.repository.UserRepository
import soup.compose.material.motion.animation.materialSharedAxisXIn
import soup.compose.material.motion.animation.materialSharedAxisXOut

fun NavGraphBuilder.settingsNav(
	navController: NavHostController
) {
	composable<AppRoutes.Settings.Categories>(
		enterTransition = { slideInHorizontally { it / 2 } + fadeIn() },
		exitTransition = { materialSharedAxisXOut(true, 30) },
		popEnterTransition = { materialSharedAxisXIn(false, 30) },
		popExitTransition = { slideOutHorizontally { it / 2 } + fadeOut() },
	) {
		SettingsScreen(navController = navController, title = null) { viewModel ->
			val userState by viewModel.userRepository.userState.collectAsStateWithLifecycle()
			val currentUser = (userState as? UserRepository.UserState.User)?.user
			val isCustomUser = currentUser?.let { it.apiHost == "custom" || it.isCustom } == true

			Spacer(modifier = Modifier.height(Spacing.s))

			SettingsCategory(
				key = AppRoutes.Settings.General,
				title = { Text(stringResource(id = R.string.preferences_general)) },
				summary = { Text(stringResource(id = R.string.preferences_general_summary)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.settings_general),
						contentDescription = null
					)
				},
				navController = navController,
				isFirst = true
			)

			SettingsCategory(
				key = AppRoutes.Settings.Styling,
				title = { Text(stringResource(id = R.string.preferences_styling)) },
				summary = { Text(stringResource(id = R.string.preferences_styling_summary)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.settings_styling),
						contentDescription = null
					)
				},
				navController = navController
			)

			SettingsCategory(
				key = AppRoutes.Settings.Timetable(),
				title = { Text(stringResource(id = R.string.preferences_timetable)) },
				summary = { Text(stringResource(id = R.string.preferences_timetable_summary)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.settings_timetable),
						contentDescription = null
					)
				},
				navController = navController
			)

			SettingsCategory(
				key = AppRoutes.Settings.CustomNames,
				title = { Text(stringResource(id = R.string.custom_names_title)) },
				summary = { Text(stringResource(id = R.string.custom_names_desc)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.all_prefs_personal),
						contentDescription = null
					)
				},
				navController = navController
			)

			if (isCustomUser) {
				SettingsCategory(
					key = AppRoutes.Settings.CustomHolidays,
					title = { Text(stringResource(id = R.string.custom_holidays_title)) },
					summary = { Text(stringResource(id = R.string.custom_holidays_desc)) },
					icon = {
						Icon(
							painter = painterResource(id = R.drawable.all_calendar),
							contentDescription = null
						)
					},
					navController = navController
				)
			}

			SettingsCategory(
				key = AppRoutes.Settings.Notifications,
				title = { Text(stringResource(id = R.string.preferences_notifications)) },
				summary = { Text(stringResource(id = R.string.preferences_notifications_summary)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.settings_notifications),
						contentDescription = null
					)
				},
				navController = navController
			)

			SettingsCategory(
				key = AppRoutes.Settings.About,
				title = { Text(stringResource(id = R.string.preferences_info)) },
				summary = { Text(stringResource(id = R.string.preferences_info_summary)) },
				icon = {
					Icon(
						painter = painterResource(id = R.drawable.settings_info),
						contentDescription = null
					)
				},
				navController = navController,
				isLast = true
			)
		}
	}

	composable<AppRoutes.Settings.General> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.preferences_general)
		) { viewModel ->
			SettingsCategoryGeneral(viewModel)
		}
	}

	composable<AppRoutes.Settings.Styling> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.preferences_styling)
		) { viewModel ->
			SettingsCategoryStyling(viewModel)
		}
	}
	composable<AppRoutes.Settings.Timetable> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.preferences_timetable)
		) { viewModel ->
			SettingsCategoryTimetable(viewModel)
		}
	}
	composable<AppRoutes.Settings.CustomNames> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.custom_names_title)
		) {
			SettingsCategoryCustomNames()
		}
	}
	composable<AppRoutes.Settings.CustomHolidays> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.custom_holidays_title)
		) { viewModel ->
			val userState by viewModel.userRepository.userState.collectAsStateWithLifecycle()
			val currentUser = (userState as? UserRepository.UserState.User)?.user
			val isCustomUser = currentUser?.let { it.apiHost == "custom" || it.isCustom } == true

			androidx.compose.runtime.LaunchedEffect(isCustomUser) {
				if (!isCustomUser) {
					navController.popBackStack()
				}
			}

			if (isCustomUser) {
				com.rxnzolaf.untis.ui.pages.settings.fragments.SettingsCategoryCustomHolidays()
			}
		}
	}
	composable<AppRoutes.Settings.Notifications> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.preferences_notifications)
		) { viewModel ->
			SettingsCategoryNotifications(viewModel)
		}
	}

	composable<AppRoutes.Settings.About> {
		SettingsScreen(
			navController = navController,
			title = stringResource(id = R.string.preferences_info)
		) {
			SettingsCategoryAbout(navController)
		}
	}

	composable<AppRoutes.Settings.About.Contributors> {
		SettingsCategoryAboutContributors(navController)
	}

	composable<AppRoutes.Settings.About.Libraries> {
		SettingsCategoryAboutLibraries(navController)
	}
}
