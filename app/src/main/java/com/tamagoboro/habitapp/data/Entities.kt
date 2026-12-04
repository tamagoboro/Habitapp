package com.tamagoboro.habitapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val MAX_HABITS = 24

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String,
    /** [com.tamagoboro.habitapp.ui.HabitColors] の番号 */
    val color: Int,
    val sortOrder: Int,
    /** 作った日（epochDay） */
    val createdDay: Long,
)

/** 「その日にやった」記録。day は LocalDate.toEpochDay() */
@Entity(
    tableName = "checks",
    primaryKeys = ["habitId", "day"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("habitId")],
)
data class Check(
    val habitId: Long,
    val day: Long,
)
