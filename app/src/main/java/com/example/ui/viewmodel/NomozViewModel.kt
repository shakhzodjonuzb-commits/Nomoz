package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.PrayerTimesResponse
import com.example.data.api.Times
import com.example.data.db.AppDatabase
import com.example.data.db.TasbihHistory
import com.example.data.gemini.GeminiApiClient
import com.example.data.repository.NomozRepository
import com.example.data.repository.PrayerTimesState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppLanguage { LATIN, CYRILLIC }
enum class AppGender { MALE, FEMALE }
enum class AppTab { CLOCK, LEARN, TASBIH, QURAN, AI_SCHOLAR }

@Suppress("DEPRECATION")
class NomozViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = NomozRepository(db)

    // --- State Observables ---
    private val _selectedLanguage = MutableStateFlow(AppLanguage.LATIN)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _selectedGender = MutableStateFlow(AppGender.MALE)
    val selectedGender: StateFlow<AppGender> = _selectedGender.asStateFlow()

    private val _selectedRegion = MutableStateFlow("Toshkent")
    val selectedRegion: StateFlow<String> = _selectedRegion.asStateFlow()

    private val _currentTab = MutableStateFlow(AppTab.CLOCK)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _prayerState = MutableStateFlow<PrayerTimesState>(PrayerTimesState.Loading)
    val prayerState: StateFlow<PrayerTimesState> = _prayerState.asStateFlow()

    // Tasbih State
    private val _tasbihCount = MutableStateFlow(0)
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihGoal = MutableStateFlow(33)
    val tasbihGoal: StateFlow<Int> = _tasbihGoal.asStateFlow()

    private val _tasbihHistory = MutableStateFlow<List<TasbihHistory>>(emptyList())
    val tasbihHistory: StateFlow<List<TasbihHistory>> = _tasbihHistory.asStateFlow()

    // Gemini Scholar State
    private val _aiScholarResponse = MutableStateFlow("")
    val aiScholarResponse: StateFlow<String> = _aiScholarResponse.asStateFlow()

    private val _aiScholarLoading = MutableStateFlow(false)
    val aiScholarLoading: StateFlow<Boolean> = _aiScholarLoading.asStateFlow()

    // Clock Countdown States for TV
    private val _currentTimeText = MutableStateFlow("")
    val currentTimeText: StateFlow<String> = _currentTimeText.asStateFlow()

    private val _hijriDateText = MutableStateFlow("")
    val hijriDateText: StateFlow<String> = _hijriDateText.asStateFlow()

    private val _nextPrayerName = MutableStateFlow("")
    val nextPrayerName: StateFlow<String> = _nextPrayerName.asStateFlow()

    private val _nextPrayerTime = MutableStateFlow("")
    val nextPrayerTime: StateFlow<String> = _nextPrayerTime.asStateFlow()

    private val _countdownRemainder = MutableStateFlow("")
    val countdownRemainder: StateFlow<String> = _countdownRemainder.asStateFlow()

    private val _gregorianDateText = MutableStateFlow("")
    val gregorianDateText: StateFlow<String> = _gregorianDateText.asStateFlow()

    private var clockJob: Job? = null
    private var dataFetchJob: Job? = null

    // Regional data translation map
    val regionsMap = mapOf(
        "Toshkent" to "Тошкент",
        "Andijon" to "Андижон",
        "Buxoro" to "Бухоро",
        "Farg'ona" to "Фарғона",
        "Jizzax" to "Жиззах",
        "Namangan" to "Наманган",
        "Navoiy" to "Навоий",
        "Qarshi" to "Қарши",
        "Samarqand" to "Самарқанд",
        "Guliston" to "Гулистон",
        "Termiz" to "Термиз",
        "Urganch" to "Урганч",
        "Nukus" to "Нукус"
    )

    init {
        // Start live ticker
        startClockTicker()

        // Fetch initial prayer times data
        loadPrayerTimes()

        // Sync Tasbih database Flow
        viewModelScope.launch {
            repository.getTasbihHistory().collectLatest {
                _tasbihHistory.value = it
            }
        }
    }

    fun toggleLanguage() {
        _selectedLanguage.value = if (_selectedLanguage.value == AppLanguage.LATIN) {
            AppLanguage.CYRILLIC
        } else {
            AppLanguage.LATIN
        }
    }

    fun setGender(gender: AppGender) {
        _selectedGender.value = gender
    }

    fun setRegion(region: String) {
        _selectedRegion.value = region
        loadPrayerTimes()
    }

    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun loadPrayerTimes() {
        dataFetchJob?.cancel()
        val currentSelectedRegion = _selectedRegion.value
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        dataFetchJob = viewModelScope.launch {
            repository.getDailyPrayerTimes(currentSelectedRegion, todayStr).collectLatest { state ->
                _prayerState.value = state
                if (state is PrayerTimesState.Success) {
                    recalculateNextPrayer(state.info.times)
                }
            }
        }
    }

    // --- Tasbih actions ---
    fun incrementTasbih() {
        _tasbihCount.value++
        val count = _tasbihCount.value
        val goal = _tasbihGoal.value
        if (count == goal) {
            // Trigger target reached, automatically save log to SQLite DB
            saveCurrentTasbihLog()
            _tasbihCount.value = 0
        }
    }

    fun saveCurrentTasbihLog() {
        val countToSave = _tasbihCount.value
        if (countToSave == 0) return

        val isL = _selectedLanguage.value == AppLanguage.LATIN
        val titleText = if (isL) {
            "Zikr (${_tasbihGoal.value} talik)"
        } else {
            "Зикр (${_tasbihGoal.value} талик)"
        }

        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTasbihLog(titleText, countToSave)
        }
    }

    fun setTasbihGoal(goal: Int) {
        saveCurrentTasbihLog() // save previous logging
        _tasbihGoal.value = goal
        _tasbihCount.value = 0
    }

    fun resetTasbih() {
        saveCurrentTasbihLog()
        _tasbihCount.value = 0
    }

    fun deleteTasbih(id: Int) {
        viewModelScope.launch {
            repository.deleteTasbihLog(id)
        }
    }

    fun clearAllTasbih() {
        viewModelScope.launch {
            repository.clearAllTasbihLogs()
        }
    }

    // --- Gemini AI Assistant actions ---
    fun askGemini(customQuery: String) {
        val query = customQuery.trim()
        if (query.isEmpty()) return

        _aiScholarLoading.value = true
        _aiScholarResponse.value = ""

        viewModelScope.launch {
            val isLat = _selectedLanguage.value == AppLanguage.LATIN
            val reply = GeminiApiClient.askScholar(query, isLat)
            _aiScholarResponse.value = reply
            _aiScholarLoading.value = false
        }
    }

    private fun startClockTicker() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                val now = Date()
                _currentTimeText.value = SimpleDateFormat("HH:mm:ss", Locale.US).format(now)
                
                val isL = _selectedLanguage.value == AppLanguage.LATIN
                val pref = if (isL) "Shavvol / Zulqa'da" else "Шаввол / Зулқаъда"
                val dayOfH = (now.date + 12) % 30 + 1 // Simple approx Hijri date for aesthetic representation
                _hijriDateText.value = "$dayOfH $pref, 1447 H."

                _gregorianDateText.value = SimpleDateFormat("EEEE, d MMMM YYYY", 
                    if (isL) Locale("uz", "UZ") else Locale("ru", "RU")
                ).format(now)

                // trigger recalculation based on parsed local times
                val state = _prayerState.value
                if (state is PrayerTimesState.Success) {
                    recalculateNextPrayer(state.info.times)
                }

                delay(1000)
            }
        }
    }

    private fun recalculateNextPrayer(times: Times) {
        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMin = now.get(Calendar.MINUTE)
        val currentSec = now.get(Calendar.SECOND)
        val currentTotalSeconds = currentHour * 3600 + currentMin * 60 + currentSec

        val prayerTimeMap = LinkedHashMap<String, String>()
        prayerTimeMap["Tong / Saharlik"] = times.tongSaharlik
        prayerTimeMap["Quyosh"] = times.quyosh
        prayerTimeMap["Peshin"] = times.peshin
        prayerTimeMap["Asr"] = times.asr
        prayerTimeMap["Shom / Iftor"] = times.shomIftor
        prayerTimeMap["Hufton"] = times.hufton

        var nextName = ""
        var nextTimeStr = ""
        var nextSeconds = -1

        for ((pName, pTime) in prayerTimeMap) {
            val parts = pTime.split(":")
            if (parts.size == 2) {
                val h = parts[0].toIntOrNull() ?: 0
                val m = parts[1].toIntOrNull() ?: 0
                val totalSec = h * 3600 + m * 60
                if (totalSec > currentTotalSeconds) {
                    nextName = pName
                    nextTimeStr = pTime
                    nextSeconds = totalSec
                    break
                }
            }
        }

        // If no prayer found after Hufton, next prayer is tomorrow's Tong/Saharlik
        if (nextSeconds == -1) {
            nextName = "Tong / Saharlik"
            nextTimeStr = times.tongSaharlik
            val parts = times.tongSaharlik.split(":")
            if (parts.size == 2) {
                val h = parts[0].toIntOrNull() ?: 0
                val m = parts[1].toIntOrNull() ?: 0
                nextSeconds = (h + 24) * 3600 + m * 60 // tomorrow
            }
        }

        val isL = _selectedLanguage.value == AppLanguage.LATIN
        val localizedName = translatePrayerName(nextName, isL)

        _nextPrayerName.value = localizedName
        _nextPrayerTime.value = nextTimeStr

        val diffSeconds = nextSeconds - currentTotalSeconds
        if (diffSeconds > 0) {
            val hoursOnly = diffSeconds / 3600
            val minutesOnly = (diffSeconds % 3600) / 60
            val secondsOnly = diffSeconds % 60
            _countdownRemainder.value = String.format("%02d:%02d:%02d", hoursOnly, minutesOnly, secondsOnly)
        } else {
            _countdownRemainder.value = "00:00:00"
        }
    }

    private fun translatePrayerName(name: String, isL: Boolean): String {
        return when (name) {
            "Tong / Saharlik" -> if (isL) "Tong (Saharlik)" else "Тонг (Саҳарлик)"
            "Quyosh" -> if (isL) "Quyosh" else "Қуёш"
            "Peshin" -> if (isL) "Peshin" else "Пешин"
            "Asr" -> if (isL) "Asr" else "Аср"
            "Shom / Iftor" -> if (isL) "Shom (Iftor)" else "Шом (Ифтор)"
            "Hufton" -> if (isL) "Hufton" else "Ҳуфтон"
            else -> name
        }
    }

    override fun onCleared() {
        clockJob?.cancel()
        dataFetchJob?.cancel()
        super.onCleared()
    }
}
