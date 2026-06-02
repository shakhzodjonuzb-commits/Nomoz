package com.example.data.repository

import com.example.data.api.IslomApiClient
import com.example.data.api.PrayerTimesResponse
import com.example.data.db.AppDatabase
import com.example.data.db.PrayerTimesCache
import com.example.data.db.TasbihHistory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

sealed class PrayerTimesState {
    object Loading : PrayerTimesState()
    data class Success(val info: PrayerTimesResponse, val isFromOfflineCache: Boolean) : PrayerTimesState()
    data class Error(val message: String, val cachedInfo: PrayerTimesResponse? = null) : PrayerTimesState()
}

class NomozRepository(private val database: AppDatabase) {

    private val prayerTimesDao = database.prayerTimesDao()
    private val tasbihDao = database.tasbihDao()

    fun getDailyPrayerTimes(region: String, date: String): Flow<PrayerTimesState> {
        return flow {
            emit(PrayerTimesState.Loading)

            // 1. Check offline SQLite cache first
            val cached = prayerTimesDao.getPrayerTimes(date, region)
            if (cached != null) {
                val mappedResponse = PrayerTimesResponse(
                    region = cached.region,
                    date = cached.date,
                    weekday = cached.weekday,
                    times = com.example.data.api.Times(
                        tongSaharlik = cached.tongSaharlik,
                        quyosh = cached.quyosh,
                        peshin = cached.peshin,
                        asr = cached.asr,
                        shomIftor = cached.shomIftor,
                        hufton = cached.hufton
                    )
                )
                emit(PrayerTimesState.Success(mappedResponse, isFromOfflineCache = true))
            }

            // 2. Try fetching from network to get exact updated timings
            try {
                val netResponse = IslomApiClient.service.getDailyPrayerTimes(region)
                
                // Cache it into Room database for future offline launches
                val entity = PrayerTimesCache(
                    date = netResponse.date,
                    region = netResponse.region,
                    weekday = netResponse.weekday,
                    tongSaharlik = netResponse.times.tongSaharlik,
                    quyosh = netResponse.times.quyosh,
                    peshin = netResponse.times.peshin,
                    asr = netResponse.times.asr,
                    shomIftor = netResponse.times.shomIftor,
                    hufton = netResponse.times.hufton
                )
                prayerTimesDao.insertPrayerTimes(entity)

                emit(PrayerTimesState.Success(netResponse, isFromOfflineCache = false))
            } catch (e: Exception) {
                val errorMessage = e.localizedMessage ?: "No Internet & No cached data"
                if (cached != null) {
                    // Already emitted cached, do nothing or just log
                } else {
                    emit(PrayerTimesState.Error(errorMessage))
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    // --- Tasbih DAO triggers ---
    fun getTasbihHistory(): Flow<List<TasbihHistory>> {
        return tasbihDao.getAllHistoryFlow().flowOn(Dispatchers.IO)
    }

    suspend fun saveTasbihLog(title: String, count: Int) {
        if (count > 0) {
            tasbihDao.insertHistory(TasbihHistory(title = title, count = count))
        }
    }

    suspend fun deleteTasbihLog(id: Int) {
        tasbihDao.deleteHistory(id)
    }

    suspend fun clearAllTasbihLogs() {
        tasbihDao.clearHistory()
    }
}
