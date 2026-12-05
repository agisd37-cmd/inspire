package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MateriRepository
import com.example.data.local.SessionManager
import com.example.data.model.DashRow
import com.example.data.model.HomeData
import com.example.data.model.MateriData
import com.example.data.model.MateriModule
import com.example.data.model.PdfConfig
import com.example.data.model.TestQuestion
import com.example.data.model.TestResult
import com.example.data.model.TotalRow
import com.example.data.model.TotalsData
import com.example.data.remote.ApiException
import com.example.data.remote.ByteMindApiClient
import com.example.data.remote.SessionExpiredException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class BottomTab(val label: String) {
    BERANDA("Beranda"),
    MATERI("Materi"),
    REKAPAN("Rekapan"),
    TOTAL("Total"),
    DASHBOARD("Dashboard")
}

sealed interface AppScreen {
    data object Splash : AppScreen
    data object Login : AppScreen
    data class ForceChangePin(val isMandatory: Boolean) : AppScreen
    data class MainTabs(val tab: BottomTab = BottomTab.BERANDA) : AppScreen
    data class ModuleDetail(val module: MateriModule) : AppScreen
    data class TestRunner(val kind: String) : AppScreen // "pre" or "post"
    data class TestReview(val kind: String, val result: TestResult) : AppScreen
    data class DailyAssessment(val row: TotalRow, val date: String) : AppScreen
}

data class ByteMindUiState(
    val screen: AppScreen = AppScreen.Splash,
    val token: String? = null,
    val savedNik: String = "",
    val home: HomeData? = null,
    val photoDataUri: String? = null,
    val photoCache: Map<String, String?> = emptyMap(),
    val materi: MateriData? = null,
    val pdfConfig: PdfConfig = PdfConfig(),
    val isLoading: Boolean = false,
    val isRefreshingHome: Boolean = false,
    val togglingModuleId: Int? = null,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,

    // Test state
    val testQuestions: List<TestQuestion> = emptyList(),
    val testAnswers: Map<String, Int> = emptyMap(),
    val isLoadingTest: Boolean = false,
    val isSubmittingTest: Boolean = false,
    val testError: String? = null,

    // Totals & Assessment state
    val selectedDate: String = todayDateString(),
    val totalsData: TotalsData? = null,
    val isLoadingTotals: Boolean = false,
    val totalsError: String? = null,
    val isSavingAssessment: Boolean = false,
    val isResettingPinNik: String? = null,

    // Dashboard Admin state
    val dashRows: List<DashRow>? = null,
    val isLoadingDash: Boolean = false,
    val dashError: String? = null,

    // Change PIN state
    val isChangingPin: Boolean = false,
    val changePinError: String? = null
)

fun todayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

class ByteMindViewModel(application: Application) : AndroidViewModel(application) {
    private val api = ByteMindApiClient()
    private val sessionManager = SessionManager(application.applicationContext)
    private val materiRepository = MateriRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(ByteMindUiState())
    val uiState: StateFlow<ByteMindUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedNik = sessionManager.getSavedNik()
            val materi = runCatching { materiRepository.getMateri() }.getOrNull()
            val existingToken = sessionManager.getToken()
            _uiState.update { it.copy(savedNik = savedNik, materi = materi) }
            if (existingToken.isNullOrBlank()) {
                _uiState.update { it.copy(screen = AppScreen.Login) }
            } else {
                _uiState.update { it.copy(token = existingToken, isLoading = true) }
                loadInitialSession(existingToken)
            }
        }
    }

    fun onSplashFinished() {
        if (_uiState.value.screen == AppScreen.Splash) {
            viewModelScope.launch {
                val existingToken = sessionManager.getToken()
                if (existingToken.isNullOrBlank()) {
                    _uiState.update { it.copy(screen = AppScreen.Login) }
                } else {
                    loadInitialSession(existingToken)
                }
            }
        }
    }

    private suspend fun loadInitialSession(token: String) {
        try {
            val materi = _uiState.value.materi ?: materiRepository.getMateri()
            val home = api.getHome(token)
            _uiState.update {
                it.copy(
                    token = token,
                    home = home,
                    materi = materi,
                    isLoading = false,
                    errorMessage = null,
                    screen = if (home.must) AppScreen.ForceChangePin(isMandatory = true)
                    else AppScreen.MainTabs(BottomTab.BERANDA)
                )
            }
            if (!home.must) {
                fetchExtrasAfterHome(token, home)
            }
        } catch (e: SessionExpiredException) {
            handleSessionExpired(e.message)
        } catch (e: Exception) {
            // If stored token fails on startup, allow login cleanly
            sessionManager.clearSession()
            _uiState.update {
                it.copy(
                    token = null,
                    isLoading = false,
                    errorMessage = e.message,
                    screen = AppScreen.Login
                )
            }
        }
    }

    fun login(nik: String, pin: String) {
        val cleanNik = nik.trim()
        val cleanPin = pin.trim()
        if (cleanNik.isEmpty() || cleanPin.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "NIK dan PIN wajib diisi.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val token = api.login(cleanNik, cleanPin)
                sessionManager.saveSession(token, cleanNik)
                val materi = _uiState.value.materi ?: materiRepository.getMateri()
                val home = api.getHome(token)
                _uiState.update {
                    it.copy(
                        token = token,
                        savedNik = cleanNik,
                        home = home,
                        materi = materi,
                        isLoading = false,
                        errorMessage = null,
                        screen = if (home.must) AppScreen.ForceChangePin(isMandatory = true)
                        else AppScreen.MainTabs(BottomTab.BERANDA)
                    )
                }
                if (!home.must) {
                    fetchExtrasAfterHome(token, home)
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: ApiException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal masuk. Silakan coba lagi."
                    )
                }
            }
        }
    }

    private fun fetchExtrasAfterHome(token: String, home: HomeData) {
        viewModelScope.launch {
            runCatching { api.photo(token, home.nik) }
                .onSuccess { uri ->
                    _uiState.update { state ->
                        state.copy(
                            photoDataUri = uri,
                            photoCache = state.photoCache + (home.nik to uri)
                        )
                    }
                }
                .onFailure { if (it is SessionExpiredException) handleSessionExpired(it.message) }
        }
        viewModelScope.launch {
            runCatching { api.getConfig(token) }
                .onSuccess { cfg -> _uiState.update { it.copy(pdfConfig = cfg) } }
                .onFailure { if (it is SessionExpiredException) handleSessionExpired(it.message) }
        }
        if (home.isAdmin || home.isSV) {
            loadTotals(_uiState.value.selectedDate)
        }
    }

    fun refreshHome() {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingHome = true) }
            try {
                val home = api.getHome(token)
                _uiState.update { it.copy(home = home, isRefreshingHome = false) }
                if (home.isAdmin || home.isSV) {
                    loadTotals(_uiState.value.selectedDate)
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshingHome = false,
                        snackbarMessage = e.message ?: "Gagal memuat ulang data."
                    )
                }
            }
        }
    }

    fun changePin(newPin: String, confirmPin: String) {
        val token = _uiState.value.token ?: return
        val home = _uiState.value.home
        val cleanPin = newPin.trim()
        val cleanConfirm = confirmPin.trim()

        val validationError = when {
            cleanPin.length !in 4..8 -> "PIN baru harus terdiri dari 4 hingga 8 angka."
            !cleanPin.all { it.isDigit() } -> "PIN baru hanya boleh berisi angka."
            home != null && cleanPin.equals(home.nik.trim(), ignoreCase = true) ->
                "PIN baru tidak boleh sama dengan NIK."
            cleanPin != cleanConfirm -> "Konfirmasi PIN tidak cocok."
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(changePinError = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isChangingPin = true, changePinError = null) }
            try {
                api.changePin(token, cleanPin)
                val updatedHome = api.getHome(token)
                _uiState.update {
                    it.copy(
                        home = updatedHome,
                        isChangingPin = false,
                        changePinError = null,
                        snackbarMessage = "PIN baru berhasil disimpan.",
                        screen = AppScreen.MainTabs(BottomTab.BERANDA)
                    )
                }
                fetchExtrasAfterHome(token, updatedHome)
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isChangingPin = false,
                        changePinError = e.message ?: "Gagal mengubah PIN."
                    )
                }
            }
        }
    }

    fun openChangePinScreen() {
        _uiState.update {
            it.copy(
                changePinError = null,
                screen = AppScreen.ForceChangePin(isMandatory = false)
            )
        }
    }

    fun selectTab(tab: BottomTab) {
        val home = _uiState.value.home
        if (tab == BottomTab.REKAPAN && home?.isAdmin == true) return
        if (tab == BottomTab.TOTAL && home?.isAdmin != true && home?.isSV != true) return
        if (tab == BottomTab.DASHBOARD && home?.isAdmin != true) return

        _uiState.update { it.copy(screen = AppScreen.MainTabs(tab)) }
        if (tab == BottomTab.TOTAL && _uiState.value.totalsData == null) {
            loadTotals(_uiState.value.selectedDate)
        }
        if (tab == BottomTab.DASHBOARD) {
            loadDashboard()
        }
    }

    fun loadDashboard() {
        val token = _uiState.value.token ?: return
        if (_uiState.value.isLoadingDash) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDash = true, dashError = null) }
            try {
                val rows = api.dashboard(token)
                _uiState.update { it.copy(dashRows = rows, isLoadingDash = false, dashError = null) }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingDash = false,
                        dashError = e.message ?: "Gagal memuat dashboard."
                    )
                }
            }
        }
    }

    fun openModuleDetail(module: MateriModule) {
        _uiState.update { it.copy(screen = AppScreen.ModuleDetail(module)) }
    }

    fun toggleModule(moduleId: Int, on: Boolean) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(togglingModuleId = moduleId) }
            try {
                val updatedDone = api.toggleModule(token, moduleId, on)
                _uiState.update { state ->
                    val updatedHome = state.home?.copy(done = updatedDone)
                    state.copy(
                        home = updatedHome,
                        togglingModuleId = null,
                        snackbarMessage = if (on) "Modul ditandai selesai." else "Tanda selesai dibatalkan."
                    )
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        togglingModuleId = null,
                        snackbarMessage = e.message ?: "Gagal memperbarui status modul."
                    )
                }
            }
        }
    }

    fun startTest(kind: String) {
        val token = _uiState.value.token ?: return
        _uiState.update {
            it.copy(
                screen = AppScreen.TestRunner(kind),
                testQuestions = emptyList(),
                testAnswers = emptyMap(),
                isLoadingTest = true,
                testError = null
            )
        }
        viewModelScope.launch {
            try {
                val questions = api.getTest(token, kind)
                _uiState.update {
                    it.copy(
                        testQuestions = questions,
                        isLoadingTest = false,
                        testError = null
                    )
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingTest = false,
                        testError = e.message ?: "Gagal memuat soal tes."
                    )
                }
            }
        }
    }

    fun selectTestOption(questionId: String, optionIndex: Int) {
        _uiState.update { state ->
            state.copy(testAnswers = state.testAnswers + (questionId to optionIndex))
        }
    }

    fun submitCurrentTest(kind: String) {
        val token = _uiState.value.token ?: return
        val questions = _uiState.value.testQuestions
        val answers = _uiState.value.testAnswers
        if (questions.isEmpty()) return
        if (answers.size < questions.size) {
            _uiState.update {
                it.copy(snackbarMessage = "Jawab semua ${questions.size} pertanyaan terlebih dahulu.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingTest = true, testError = null) }
            try {
                val result = api.submitTest(token, kind, answers)
                val updatedHome = runCatching { api.getHome(token) }.getOrNull()
                _uiState.update { state ->
                    state.copy(
                        home = updatedHome ?: state.home,
                        isSubmittingTest = false,
                        screen = AppScreen.TestReview(kind, result)
                    )
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmittingTest = false,
                        snackbarMessage = e.message ?: "Gagal mengirim jawaban tes."
                    )
                }
            }
        }
    }

    fun loadTotals(date: String = _uiState.value.selectedDate) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(selectedDate = date, isLoadingTotals = true, totalsError = null)
            }
            try {
                val data = api.totals(token, date)
                _uiState.update {
                    it.copy(
                        totalsData = data,
                        isLoadingTotals = false,
                        totalsError = null
                    )
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingTotals = false,
                        totalsError = e.message ?: "Gagal memuat data total."
                    )
                }
            }
        }
    }

    fun openAssessment(row: TotalRow) {
        val token = _uiState.value.token
        val date = _uiState.value.selectedDate
        _uiState.update { it.copy(screen = AppScreen.DailyAssessment(row, date)) }

        if (token != null && !_uiState.value.photoCache.containsKey(row.nik)) {
            viewModelScope.launch {
                runCatching { api.photo(token, row.nik) }
                    .onSuccess { uri ->
                        _uiState.update { state ->
                            state.copy(photoCache = state.photoCache + (row.nik to uri))
                        }
                    }
                    .onFailure { if (it is SessionExpiredException) handleSessionExpired(it.message) }
            }
        }
    }

    fun saveDailyAssessment(
        nik: String,
        date: String,
        answers: Map<String, String>,
        catatan: String
    ) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingAssessment = true) }
            try {
                val skor = api.saveAssessment(token, nik, date, answers, catatan)
                val refreshedTotals = runCatching { api.totals(token, date) }.getOrNull()
                _uiState.update { state ->
                    state.copy(
                        isSavingAssessment = false,
                        totalsData = refreshedTotals ?: state.totalsData,
                        snackbarMessage = "Penilaian tersimpan (Skor: ${skor.toInt()}%).",
                        screen = AppScreen.MainTabs(BottomTab.TOTAL)
                    )
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingAssessment = false,
                        snackbarMessage = e.message ?: "Gagal menyimpan penilaian."
                    )
                }
            }
        }
    }

    fun resetEmployeePin(nik: String) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isResettingPinNik = nik) }
            try {
                val info = api.resetPin(token, nik)
                val msg = if (!info.isNullOrBlank()) {
                    "PIN untuk NIK $nik direset ($info)."
                } else {
                    "PIN untuk NIK $nik berhasil direset."
                }
                _uiState.update {
                    it.copy(isResettingPinNik = null, snackbarMessage = msg)
                }
            } catch (e: SessionExpiredException) {
                handleSessionExpired(e.message)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isResettingPinNik = null,
                        snackbarMessage = e.message ?: "Gagal mereset PIN."
                    )
                }
            }
        }
    }

    fun navigateBackToTab(tab: BottomTab = BottomTab.BERANDA) {
        _uiState.update { it.copy(screen = AppScreen.MainTabs(tab)) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearSession()
            _uiState.update { state ->
                ByteMindUiState(
                    screen = AppScreen.Login,
                    savedNik = state.savedNik,
                    materi = state.materi,
                    snackbarMessage = "Anda telah keluar dari akun."
                )
            }
        }
    }

    private suspend fun handleSessionExpired(message: String?) {
        sessionManager.clearSession()
        _uiState.update { state ->
            ByteMindUiState(
                screen = AppScreen.Login,
                savedNik = state.savedNik,
                materi = state.materi,
                errorMessage = message ?: "Sesi berakhir. Silakan masuk kembali."
            )
        }
    }
}
