package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.learningDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "geliyor_learning_prefs"
)

data class TopicStat(
    val topicId: String = "",
    val topicTitleFa: String = "",
    val correctCount: Int = 0,
    val totalAttempts: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (totalAttempts <= 0) 0 else ((correctCount * 100f) / totalAttempts).toInt().coerceIn(0, 100)
}

data class QuizAttemptRecord(
    val id: String = UUID.randomUUID().toString(),
    val trackId: String = "",
    val titleFa: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val percentage: Int = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
)

data class LearningProgressState(
    val completedLessonIds: Set<String> = emptySet(),
    val lastVisitedTrackId: String = "tarot",
    val lastVisitedLessonId: String = "tarot_b_1",
    val totalXp: Int = 0,
    val topicStats: List<TopicStat> = emptyList(),
    val quizHistory: List<QuizAttemptRecord> = emptyList(),
) {
    val weakTopics: List<TopicStat>
        get() = topicStats.filter { it.totalAttempts >= 2 && it.accuracyPercent < 70 }
            .sortedBy { it.accuracyPercent }

    val strongTopics: List<TopicStat>
        get() = topicStats.filter { it.totalAttempts >= 2 && it.accuracyPercent >= 75 }
            .sortedByDescending { it.accuracyPercent }
}

class LearningProgressPreferences(context: Context) {
    private val dataStore = context.applicationContext.learningDataStore
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val topicListType = Types.newParameterizedType(List::class.java, TopicStat::class.java)
    private val quizListType = Types.newParameterizedType(List::class.java, QuizAttemptRecord::class.java)
    private val topicAdapter = moshi.adapter<List<TopicStat>>(topicListType)
    private val quizAdapter = moshi.adapter<List<QuizAttemptRecord>>(quizListType)

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lesson_ids")
        val LAST_TRACK_ID = stringPreferencesKey("last_visited_track_id")
        val LAST_LESSON_ID = stringPreferencesKey("last_visited_lesson_id")
        val TOTAL_XP = intPreferencesKey("learning_total_xp")
        val TOPIC_STATS_JSON = stringPreferencesKey("topic_stats_json")
        val QUIZ_HISTORY_JSON = stringPreferencesKey("quiz_history_json")
    }

    val progressFlow: Flow<LearningProgressState> = dataStore.data.map { prefs ->
        LearningProgressState(
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            lastVisitedTrackId = prefs[Keys.LAST_TRACK_ID] ?: "tarot",
            lastVisitedLessonId = prefs[Keys.LAST_LESSON_ID] ?: "tarot_b_1",
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            topicStats = decodeTopics(prefs[Keys.TOPIC_STATS_JSON].orEmpty()),
            quizHistory = decodeQuizzes(prefs[Keys.QUIZ_HISTORY_JSON].orEmpty()),
        )
    }

    suspend fun setLastVisitedLesson(trackId: String, lessonId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_TRACK_ID] = trackId
            prefs[Keys.LAST_LESSON_ID] = lessonId
        }
    }

    suspend fun markLessonCompleted(trackId: String, lessonId: String, xpReward: Int = 30) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            val addedNew = lessonId !in current
            prefs[Keys.COMPLETED_LESSONS] = current + lessonId
            prefs[Keys.LAST_TRACK_ID] = trackId
            prefs[Keys.LAST_LESSON_ID] = lessonId
            if (addedNew) {
                prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + xpReward
            }
        }
    }

    suspend fun recordPracticeAnswer(
        topicId: String,
        topicTitleFa: String,
        isCorrect: Boolean,
        xpOnCorrect: Int = 10,
    ) {
        dataStore.edit { prefs ->
            val current = decodeTopics(prefs[Keys.TOPIC_STATS_JSON].orEmpty()).toMutableList()
            val idx = current.indexOfFirst { it.topicId == topicId }
            val existing = if (idx >= 0) current[idx] else TopicStat(topicId, topicTitleFa, 0, 0)
            val updated = existing.copy(
                topicTitleFa = topicTitleFa,
                correctCount = existing.correctCount + if (isCorrect) 1 else 0,
                totalAttempts = existing.totalAttempts + 1,
            )
            if (idx >= 0) current[idx] = updated else current.add(updated)
            prefs[Keys.TOPIC_STATS_JSON] = topicAdapter.toJson(current)
            if (isCorrect) {
                prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + xpOnCorrect
            }
        }
    }

    suspend fun recordQuizAttempt(
        trackId: String,
        titleFa: String,
        topicId: String,
        topicTitleFa: String,
        score: Int,
        totalQuestions: Int,
    ) {
        val pct = if (totalQuestions <= 0) 0 else ((score * 100f) / totalQuestions).toInt().coerceIn(0, 100)
        val record = QuizAttemptRecord(
            trackId = trackId,
            titleFa = titleFa,
            score = score,
            totalQuestions = totalQuestions,
            percentage = pct,
            timestampMillis = System.currentTimeMillis(),
        )
        dataStore.edit { prefs ->
            val history = decodeQuizzes(prefs[Keys.QUIZ_HISTORY_JSON].orEmpty())
            val updatedHistory = (listOf(record) + history).take(40)
            prefs[Keys.QUIZ_HISTORY_JSON] = quizAdapter.toJson(updatedHistory)

            val stats = decodeTopics(prefs[Keys.TOPIC_STATS_JSON].orEmpty()).toMutableList()
            val idx = stats.indexOfFirst { it.topicId == topicId }
            val existing = if (idx >= 0) stats[idx] else TopicStat(topicId, topicTitleFa, 0, 0)
            val updatedStat = existing.copy(
                topicTitleFa = topicTitleFa,
                correctCount = existing.correctCount + score,
                totalAttempts = existing.totalAttempts + totalQuestions,
            )
            if (idx >= 0) stats[idx] = updatedStat else stats.add(updatedStat)
            prefs[Keys.TOPIC_STATS_JSON] = topicAdapter.toJson(stats)

            val xpGain = score * 10 + if (pct >= 70) 25 else 5
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + xpGain
        }
    }

    private fun decodeTopics(raw: String): List<TopicStat> {
        if (raw.isBlank()) return emptyList()
        return runCatching { topicAdapter.fromJson(raw) }.getOrNull().orEmpty()
    }

    private fun decodeQuizzes(raw: String): List<QuizAttemptRecord> {
        if (raw.isBlank()) return emptyList()
        return runCatching { quizAdapter.fromJson(raw) }.getOrNull().orEmpty()
    }
}
