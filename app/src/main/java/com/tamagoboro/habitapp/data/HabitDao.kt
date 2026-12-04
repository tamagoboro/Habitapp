package com.tamagoboro.habitapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class HabitDao {
    @Query("SELECT * FROM habits ORDER BY sortOrder, id")
    abstract fun habits(): Flow<List<Habit>>

    @Query("SELECT * FROM habits ORDER BY sortOrder, id")
    abstract suspend fun habitsNow(): List<Habit>

    @Query("SELECT * FROM checks")
    abstract fun checks(): Flow<List<Check>>

    @Query("SELECT * FROM checks")
    abstract suspend fun checksNow(): List<Check>

    @Query("SELECT COUNT(*) FROM habits")
    abstract suspend fun count(): Int

    @Query("SELECT MAX(sortOrder) FROM habits")
    abstract suspend fun maxOrder(): Int?

    @Insert
    abstract suspend fun insert(habit: Habit): Long

    @Update
    abstract suspend fun update(habits: List<Habit>)

    @Delete
    abstract suspend fun delete(habit: Habit)

    @Query("SELECT EXISTS(SELECT 1 FROM checks WHERE habitId = :habitId AND day = :day)")
    abstract suspend fun isChecked(habitId: Long, day: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCheck(check: Check)

    @Query("DELETE FROM checks WHERE habitId = :habitId AND day = :day")
    abstract suspend fun deleteCheck(habitId: Long, day: Long)

    /** チェックを反転して、反転後の状態（true = やった）を返す */
    @Transaction
    open suspend fun toggle(habitId: Long, day: Long): Boolean {
        return if (isChecked(habitId, day)) {
            deleteCheck(habitId, day)
            false
        } else {
            insertCheck(Check(habitId, day))
            true
        }
    }
}
