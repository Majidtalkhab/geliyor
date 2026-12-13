package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FortuneRecord
import com.example.data.model.GeneratedReading
import com.google.firebase.Timestamp
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.UUID

private val Context.geliYorDataStore: DataStore<Preferences> by preferencesDataStore(name = "geliyor_prefs")

data class LocalAppPreferences(
    val onboardingCompleted: Boolean = false,
    val dailyReminderEnabled: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val fcmToken: String = "",
    val lastDailyDateKey: String = "",
    val lastDailyCardId: String = "",
    val completedFlashcardQuizzes: Set<String> = emptySet(),
)

data class GuestFortuneDto(
    val id: String = "",
    val categoryId: String = "",
    val categoryTitle: String = "",
    val mode: String = "interactive",
    val question: String = "",
    val selectedCards: List<String> = emptyList(),
    val summary: String = "",
    val individualReadings: String = "",
    val favorite: Boolean = false,
    val createdAtMillis: Long = 0L,
) {
    fun toFortuneRecord(): FortuneRecord {
        val ts = if (createdAtMillis > 0L) Timestamp(Date(createdAtMillis)) else null
        return FortuneRecord(
            id = id,
            userId = "guest",
            categoryId = categoryId,
            categoryTitle = categoryTitle,
            mode = mode,
            question = question,
            selectedCards = selectedCards,
            summary = summary,
            individualReadings = individualReadings,
            favorite = favorite,
            createdAt = ts,
            updatedAt = ts,
        )
    }
}

class OnboardingPreferences(context: Context) {
    private val dataStore = context.applicationContext.geliYorDataStore

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, GuestFortuneDto::class.java)
    private val guestFortunesAdapter = moshi.adapter<List<GuestFortuneDto>>(listType)

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val LAST_DAILY_DATE_KEY = stringPreferencesKey("last_daily_date_key")
        val LAST_DAILY_CARD_ID = stringPreferencesKey("last_daily_card_id")
        val GUEST_FORTUNES_JSON = stringPreferencesKey("guest_fortunes_json")
        val COMPLETED_FLASHCARD_QUIZZES = stringSetPreferencesKey("completed_flashcard_quizzes")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = dataStore.data.map { prefs ->
        LocalAppPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 9,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            fcmToken = prefs[Keys.FCM_TOKEN] ?: "",
            lastDailyDateKey = prefs[Keys.LAST_DAILY_DATE_KEY] ?: "",
            lastDailyCardId = prefs[Keys.LAST_DAILY_CARD_ID] ?: "",
            completedFlashcardQuizzes = prefs[Keys.COMPLETED_FLASHCARD_QUIZZES] ?: emptySet(),
        )
    }

    val guestFortunesFlow: Flow<List<FortuneRecord>> = dataStore.data.map { prefs ->
        val raw = prefs[Keys.GUEST_FORTUNES_JSON].orEmpty()
        decodeGuestFortunes(raw).map { it.toFortuneRecord() }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        dataStore.edit {
            it[Keys.DAILY_REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setFcmToken(token: String) {
        dataStore.edit { it[Keys.FCM_TOKEN] = token }
    }

    suspend fun saveDailyCardSelection(dateKey: String, cardId: String) {
        dataStore.edit {
            it[Keys.LAST_DAILY_DATE_KEY] = dateKey
            it[Keys.LAST_DAILY_CARD_ID] = cardId
        }
    }

    suspend fun markFlashcardQuizCompleted(quizSetKey: String) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_FLASHCARD_QUIZZES] ?: emptySet()
            prefs[Keys.COMPLETED_FLASHCARD_QUIZZES] = current + quizSetKey
        }
    }

    suspend fun addGuestFortune(reading: GeneratedReading, favorite: Boolean = false) {
        val newItem = GuestFortuneDto(
            id = "local_${UUID.randomUUID()}",
            categoryId = reading.category.id.take(40),
            categoryTitle = reading.category.titleFa.take(60),
            mode = reading.mode.key,
            question = reading.question.take(300),
            selectedCards = reading.items.map { "${it.symbolEmoji} ${it.titleFa}".take(100) }.take(10)
                .ifEmpty { listOf("نشان منتخب") },
            summary = reading.combinedSummaryText.ifBlank { "پیام گلیور" }.take(2000),
            individualReadings = reading.individualReadingsText.take(4000),
            favorite = favorite,
            createdAtMillis = System.currentTimeMillis(),
        )
        dataStore.edit { prefs ->
            val current = decodeGuestFortunes(prefs[Keys.GUEST_FORTUNES_JSON].orEmpty())
            val updated = (listOf(newItem) + current).take(50)
            prefs[Keys.GUEST_FORTUNES_JSON] = guestFortunesAdapter.toJson(updated)
        }
    }

    suspend fun toggleGuestFavorite(fortuneId: String) {
        dataStore.edit { prefs ->
            val current = decodeGuestFortunes(prefs[Keys.GUEST_FORTUNES_JSON].orEmpty())
            val updated = current.map {
                if (it.id == fortuneId) it.copy(favorite = !it.favorite) else it
            }
            prefs[Keys.GUEST_FORTUNES_JSON] = guestFortunesAdapter.toJson(updated)
        }
    }

    suspend fun deleteGuestFortune(fortuneId: String) {
        dataStore.edit { prefs ->
            val current = decodeGuestFortunes(prefs[Keys.GUEST_FORTUNES_JSON].orEmpty())
            val updated = current.filterNot { it.id == fortuneId }
            prefs[Keys.GUEST_FORTUNES_JSON] = guestFortunesAdapter.toJson(updated)
        }
    }

    suspend fun getGuestFortunesOnce(): List<GuestFortuneDto> {
        val raw = dataStore.data.first()[Keys.GUEST_FORTUNES_JSON].orEmpty()
        return decodeGuestFortunes(raw)
    }

    suspend fun clearGuestFortunes() {
        dataStore.edit { it.remove(Keys.GUEST_FORTUNES_JSON) }
    }

    private fun decodeGuestFortunes(raw: String): List<GuestFortuneDto> {
        if (raw.isBlank()) return emptyList()
        return runCatching { guestFortunesAdapter.fromJson(raw) }.getOrNull().orEmpty()
    }
}
