package com.example

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.util.todayDateKey
import com.example.data.local.CatalogDiskCache
import com.example.data.local.FortuneDataset
import com.example.data.local.LocalAppPreferences
import com.example.data.local.OnboardingPreferences
import com.example.data.model.CourseItem
import com.example.data.model.DivinationItem
import com.example.data.model.FortuneRecord
import com.example.data.model.GeneratedReading
import com.example.data.model.StoreProduct
import com.example.data.model.UserProfile
import com.example.data.repository.CatalogRepository
import com.example.data.repository.UserFortuneRepository
import com.example.notifications.DailyFortuneReminderWorker
import com.example.notifications.GeliYorMessagingService
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CatalogUiState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = true,
    val isLiveFromApi: Boolean = false,
)

class MainViewModel(
    private val repository: UserFortuneRepository?,
    private val catalogRepository: CatalogRepository,
    private val onboardingPreferences: OnboardingPreferences,
    private val currentUserId: String?,
    private val initialDisplayName: String,
    private val initialEmail: String?,
) : ViewModel() {

    val localPrefs: StateFlow<LocalAppPreferences> = onboardingPreferences.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LocalAppPreferences(),
        )

    // Only observe Firestore when signed in (currentUserId != null & repository != null).
    val userProfileState: StateFlow<UiState<UserProfile?>> =
        if (!currentUserId.isNullOrBlank() && repository != null) {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing profile", rootError)
                    emit(UiState.Error(rootError.message ?: "خطا در دریافت اطلاعات حساب"))
                }
        } else {
            flowOf(UiState.Success(null))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = if (currentUserId != null) UiState.Loading else UiState.Success(null),
        )

    // Signed-in users observe Firestore; guest users observe local DataStore fortunes.
    val fortunesState: StateFlow<UiState<List<FortuneRecord>>> =
        if (!currentUserId.isNullOrBlank() && repository != null) {
            repository.observeFortunes(currentUserId)
                .map<List<FortuneRecord>, UiState<List<FortuneRecord>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing fortunes", rootError)
                    emit(UiState.Error(rootError.message ?: "خطا در دریافت تاریخچه فال‌ها"))
                }
        } else {
            onboardingPreferences.guestFortunesFlow
                .map<List<FortuneRecord>, UiState<List<FortuneRecord>>> { UiState.Success(it) }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(UiState.Error(error.message ?: "خطا در خواندن تاریخچه محلی"))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    private val _coursesState = MutableStateFlow(
        CatalogUiState(
            items = CatalogRepository.curatedCoursesFallback,
            isLoading = true,
            isLiveFromApi = false,
        )
    )
    val coursesState: StateFlow<CatalogUiState<CourseItem>> = _coursesState.asStateFlow()

    private val _productsState = MutableStateFlow(
        CatalogUiState(
            items = CatalogRepository.curatedProductsFallback,
            isLoading = true,
            isLiveFromApi = false,
        )
    )
    val productsState: StateFlow<CatalogUiState<StoreProduct>> = _productsState.asStateFlow()

    private val _dailyRevealed = MutableStateFlow(false)
    val dailyRevealed: StateFlow<Boolean> = _dailyRevealed.asStateFlow()

    private val _dailyCard = MutableStateFlow(
        FortuneDataset.dailyCardForDate(todayDateKey(), "")
    )
    val dailyCard: StateFlow<DivinationItem> = _dailyCard.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        initializeUserAndCatalog()
    }

    private fun initializeUserAndCatalog() {
        // Instantly hydrate from device disk cache before network runs
        catalogRepository.loadCachedCoursesImmediate()?.let { cached ->
            _coursesState.value = CatalogUiState(
                items = cached.items,
                isLoading = false,
                isLiveFromApi = cached.isLiveFromApi,
            )
        }
        catalogRepository.loadCachedProductsImmediate()?.let { cached ->
            _productsState.value = CatalogUiState(
                items = cached.items,
                isLoading = false,
                isLiveFromApi = cached.isLiveFromApi,
            )
        }

        viewModelScope.launch {
            val prefs = onboardingPreferences.preferencesFlow.first()
            val today = todayDateKey()
            val resolvedCard = FortuneDataset.dailyCardForDate(
                dateKey = today,
                savedCardId = if (prefs.lastDailyDateKey == today) prefs.lastDailyCardId else "",
            )
            _dailyCard.value = resolvedCard
            _dailyRevealed.value = prefs.lastDailyDateKey == today && prefs.lastDailyCardId.isNotBlank()

            if (!currentUserId.isNullOrBlank() && repository != null) {
                repository.ensureUserProfile(
                    displayName = initialDisplayName,
                    email = initialEmail,
                    fcmToken = prefs.fcmToken,
                    reminderEnabled = prefs.dailyReminderEnabled,
                    reminderHour = prefs.reminderHour,
                    reminderMinute = prefs.reminderMinute,
                )
                val localGuestFortunes = onboardingPreferences.getGuestFortunesOnce()
                if (localGuestFortunes.isNotEmpty()) {
                    var allSucceeded = true
                    localGuestFortunes.forEach { dto ->
                        if (repository.importGuestFortune(dto).isFailure) {
                            allSucceeded = false
                        }
                    }
                    if (allSucceeded) {
                        onboardingPreferences.clearGuestFortunes()
                    }
                }
            }
        }
        refreshCourses(force = false)
        refreshProducts(force = false)
        viewModelScope.launch(Dispatchers.IO) {
            catalogRepository.prefetchKeySitePages()
        }
    }

    fun revealDailyCard() {
        viewModelScope.launch {
            val today = todayDateKey()
            val card = _dailyCard.value
            _dailyRevealed.value = true
            onboardingPreferences.saveDailyCardSelection(today, card.id)
        }
    }

    fun refreshCourses(force: Boolean = true) {
        viewModelScope.launch {
            _coursesState.value = _coursesState.value.copy(isLoading = true)
            val result = catalogRepository.fetchCourses(forceRefresh = force)
            _coursesState.value = CatalogUiState(
                items = result.items,
                isLoading = false,
                isLiveFromApi = result.isLiveFromApi,
            )
        }
    }

    fun refreshProducts(force: Boolean = true) {
        viewModelScope.launch {
            _productsState.value = _productsState.value.copy(isLoading = true)
            val result = catalogRepository.fetchProducts(forceRefresh = force)
            _productsState.value = CatalogUiState(
                items = result.items,
                isLoading = false,
                isLiveFromApi = result.isLiveFromApi,
            )
        }
    }

    fun saveFortune(reading: GeneratedReading, favorite: Boolean = false) {
        viewModelScope.launch {
            if (!currentUserId.isNullOrBlank() && repository != null) {
                val res = repository.saveFortune(reading, favorite)
                _statusMessage.value = if (res.isSuccess) {
                    "فال شما با موفقیت در تاریخچه ابری ذخیره شد ✨"
                } else {
                    "ذخیره ابری ناموفق بود. لطفاً اتصال اینترنت را بررسی کنید."
                }
            } else {
                onboardingPreferences.addGuestFortune(reading, favorite)
                _statusMessage.value = "فال شما در دستگاه ذخیره شد ✨"
            }
        }
    }

    fun toggleFavorite(fortuneId: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            if (!currentUserId.isNullOrBlank() && repository != null) {
                val res = repository.toggleFavorite(fortuneId, currentFavorite)
                if (res.isFailure) {
                    _statusMessage.value = "به‌روزرسانی علاقه‌مندی انجام نشد."
                }
            } else {
                onboardingPreferences.toggleGuestFavorite(fortuneId)
            }
        }
    }

    fun deleteFortune(fortuneId: String) {
        viewModelScope.launch {
            if (!currentUserId.isNullOrBlank() && repository != null) {
                val res = repository.deleteFortune(fortuneId)
                _statusMessage.value = if (res.isSuccess) {
                    "فال از تاریخچه حذف شد."
                } else {
                    "حذف فال با خطا مواجه شد."
                }
            } else {
                onboardingPreferences.deleteGuestFortune(fortuneId)
                _statusMessage.value = "فال از تاریخچه حذف شد."
            }
        }
    }

    fun updateReminderAndNotificationSettings(
        context: Context,
        displayName: String,
        enabled: Boolean,
        hour: Int,
        minute: Int,
    ) {
        viewModelScope.launch {
            val appContext = context.applicationContext
            onboardingPreferences.setReminderSettings(enabled, hour, minute)
            DailyFortuneReminderWorker.schedule(appContext, enabled, hour, minute)
            val token = GeliYorMessagingService.syncSubscriptionsAndToken(appContext, enabled)

            if (!currentUserId.isNullOrBlank() && repository != null) {
                val res = repository.updateProfilePreferences(
                    displayName = displayName,
                    reminderEnabled = enabled,
                    reminderHour = hour,
                    reminderMinute = minute,
                    fcmToken = token,
                )
                _statusMessage.value = if (res.isSuccess) {
                    if (enabled) "یادآور روزانه و اعلان‌های گلیور فعال شد 🔔"
                    else "یادآور روزانه غیرفعال شد"
                } else {
                    "تنظیمات محلی ذخیره شد، اما همگام‌سازی ابری با خطا مواجه شد."
                }
            } else {
                _statusMessage.value = if (enabled) {
                    "یادآور روزانه و اعلان‌های فارسی فعال شد 🔔"
                } else {
                    "یادآور روزانه غیرفعال شد"
                }
            }
        }
    }

    fun markFlashcardQuizCompleted(quizSetKey: String) {
        viewModelScope.launch {
            onboardingPreferences.markFlashcardQuizCompleted(quizSetKey)
            _statusMessage.value = "آفرین! آزمون چالشی ۶ کارت با موفقیت ثبت شد 🏆"
        }
    }

    fun clearCacheAndReload(context: Context) {
        viewModelScope.launch {
            catalogRepository.invalidateMemoryCache()
            CatalogDiskCache.clearAllAppCaches(context)
            _statusMessage.value = "حافظه کش پاکسازی شد و اطلاعات تازه دریافت می‌شوند ✨"
            refreshCourses(force = true)
            refreshProducts(force = true)
        }
    }

    fun showInfoMessage(message: String) {
        _statusMessage.value = message
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
