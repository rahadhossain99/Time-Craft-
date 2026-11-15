package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour24: Int,
    val minute: Int,
    val label: String,
    val daysCsv: String, // e.g., "0,1,2,3,4,5" for শনি - বৃহঃ
    val isEnabled: Boolean = true,
    val soundType: String = "DEFAULT_BELL", // "DEFAULT_BELL", "BAUHAUS_PULSE", "MORNING_FLUTE", "STUDIO_ALERT", "DIGITAL_CHRONO", or "CUSTOM"
    val customSoundUri: String = "",
    val customSoundName: String = "",
    val ringDurationMinutes: Int = 1, // Default 1 minute; user can select 1, 2, 3, or 5 minutes
    val customSnoozeEnabled: Boolean = false, // Optional inner setting for custom snooze minutes
    val customSnoozeMinutes: Int = 10 // When customSnoozeEnabled is true, e.g. 5, 10, 15, or any custom minutes
) {
    fun getDaysSet(): Set<Int> {
        if (daysCsv.isBlank()) return emptySet()
        return daysCsv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..6 }
            .toSet()
    }
}

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour24 ASC, minute ASC")
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT COUNT(*) FROM alarms")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmEntity): Long

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun deleteAlarmById(id: Int)
}

@Database(entities = [AlarmEntity::class], version = 4, exportSchema = false)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao

    companion object {
        @Volatile
        private var INSTANCE: AlarmDatabase? = null

        fun getInstance(context: Context): AlarmDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlarmDatabase::class.java,
                    "timecraft_bauhaus.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class AlarmRepository(private val alarmDao: AlarmDao) {
    val allAlarms: Flow<List<AlarmEntity>> = alarmDao.getAllAlarms()

    suspend fun ensureDefaultAlarmsSeeded() {
        if (alarmDao.getCount() == 0) {
            alarmDao.insertAlarm(
                AlarmEntity(
                    hour24 = 6,
                    minute = 30,
                    label = "ভোরের শুরু",
                    daysCsv = "0,1,2,3,4,5", // শনি - বৃহঃ
                    isEnabled = true,
                    soundType = "DEFAULT_BELL",
                    ringDurationMinutes = 1,
                    customSnoozeEnabled = true,
                    customSnoozeMinutes = 10
                )
            )
            alarmDao.insertAlarm(
                AlarmEntity(
                    hour24 = 9,
                    minute = 0,
                    label = "অফিস ও স্টুডিও",
                    daysCsv = "1,2,3,4,5", // রবি - বৃহঃ
                    isEnabled = true,
                    soundType = "BAUHAUS_PULSE",
                    ringDurationMinutes = 1,
                    customSnoozeEnabled = false,
                    customSnoozeMinutes = 5
                )
            )
            alarmDao.insertAlarm(
                AlarmEntity(
                    hour24 = 22,
                    minute = 15,
                    label = "রাতের পাঠচক্র",
                    daysCsv = "0,1,2,3,4,5,6", // প্রতিদিন
                    isEnabled = false,
                    soundType = "MORNING_FLUTE",
                    ringDurationMinutes = 1,
                    customSnoozeEnabled = false,
                    customSnoozeMinutes = 15
                )
            )
        }
    }

    suspend fun saveAlarm(alarm: AlarmEntity) {
        alarmDao.insertAlarm(alarm)
    }

    suspend fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        alarmDao.updateAlarm(alarm.copy(isEnabled = enabled))
    }

    suspend fun deleteAlarm(id: Int) {
        alarmDao.deleteAlarmById(id)
    }
}
