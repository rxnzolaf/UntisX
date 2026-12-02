package com.rxnzolaf.untis.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "custom_holidays")
data class CustomHolidayEntity(
	@PrimaryKey(autoGenerate = true) val id: Long = 0,
	val userId: Long,
	val name: String,
	val startDate: LocalDate,
	val endDate: LocalDate
)
