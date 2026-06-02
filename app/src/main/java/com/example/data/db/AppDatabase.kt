package com.example.data.db

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "prayer_times_cache")
data class PrayerTimesCache(
    @PrimaryKey val date: String, // format: YYYY-MM-DD
    val region: String,
    val weekday: String,
    val tongSaharlik: String,
    val quyosh: String,
    val peshin: String,
    val asr: String,
    val shomIftor: String,
    val hufton: String,
    val syncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_history")
data class TasbihHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val count: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface PrayerTimesDao {
    @Query("SELECT * FROM prayer_times_cache WHERE date = :date AND region = :region LIMIT 1")
    suspend fun getPrayerTimes(date: String, region: String): PrayerTimesCache?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTimes(times: PrayerTimesCache)

    @Query("DELETE FROM prayer_times_cache")
    suspend fun clearCache()
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC")
    fun getAllHistoryFlow(): Flow<List<TasbihHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: TasbihHistory)

    @Query("DELETE FROM tasbih_history WHERE id = :id")
    suspend fun deleteHistory(id: Int)

    @Query("DELETE FROM tasbih_history")
    suspend fun clearHistory()
}

@Database(entities = [PrayerTimesCache::class, TasbihHistory::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerTimesDao(): PrayerTimesDao
    abstract fun tasbihDao(): TasbihDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nomoz_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
