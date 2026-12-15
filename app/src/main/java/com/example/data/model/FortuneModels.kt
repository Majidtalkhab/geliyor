package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FortuneMode(
    val key: String,
    val titleFa: String,
    val subtitleFa: String,
    val cardCount: Int,
) {
    INTERACTIVE(
        key = "interactive",
        titleFa = "انتخاب تعاملی کارت",
        subtitleFa = "کارت‌ها را با تمرکز خودت از دسته انتخاب کن",
        cardCount = 3,
    ),
    AUTOMATIC(
        key = "automatic",
        titleFa = "فال خودکار و سریع",
        subtitleFa = "انتخاب تصادفی و الهام‌بخش با یک لمس",
        cardCount = 3,
    ),
    DAILY(
        key = "daily",
        titleFa = "فال روزانه",
        subtitleFa = "پیام امروز کائنات برای مسیر روزت",
        cardCount = 1,
    ),
    LOVE(
        key = "love",
        titleFa = "فال عشق و روابط",
        subtitleFa = "نگاهی به احساسات، پیوندها و مسیر عاطفی",
        cardCount = 3,
    ),
    THREE_CARD(
        key = "three_card",
        titleFa = "چیدمان سه‌کارتی",
        subtitleFa = "گذشته، حال و چشم‌انداز آینده",
        cardCount = 3,
    ),
    YES_NO(
        key = "yes_no",
        titleFa = "فال بله یا خیر",
        subtitleFa = "پاسخ روشن برای یک تصمیم مشخص",
        cardCount = 1,
    );

    companion object {
        fun fromKey(raw: String): FortuneMode =
            entries.firstOrNull { it.key == raw } ?: INTERACTIVE
    }
}

data class FortuneCategory(
    val id: String,
    val titleFa: String,
    val shortDescFa: String,
    val defaultMode: FortuneMode,
    val accentTag: String,
)

data class DivinationItem(
    val id: String,
    val titleFa: String,
    val subtitleEn: String,
    val symbolEmoji: String,
    val keywordsFa: List<String>,
    val uprightMeaningFa: String,
    val loveMeaningFa: String,
    val dailyAdviceFa: String,
    val yesNoAnswerFa: String,
    val deckCategory: String,
    val imageUri: String? = null,
)

data class GeneratedReading(
    val category: FortuneCategory,
    val mode: FortuneMode,
    val question: String,
    val items: List<DivinationItem>,
    val positionLabels: List<String>,
    val individualReadingsText: String,
    val combinedSummaryText: String,
)

@Keep
@IgnoreExtraProperties
data class FortuneRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val categoryId: String = "",
    val categoryTitle: String = "",
    val mode: String = FortuneMode.INTERACTIVE.key,
    val question: String = "",
    val selectedCards: List<String> = emptyList(),
    val summary: String = "",
    val individualReadings: String = "",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val dailyReminderEnabled: Boolean = true,
    val reminderHour: Long = 9L,
    val reminderMinute: Long = 0L,
    val fcmToken: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class CourseItem(
    val id: String,
    val title: String,
    val description: String,
    val instructor: String,
    val duration: String,
    val level: String,
    val priceToman: Long,
    val imageUrl: String?,
    val webUrl: String,
)

data class StoreProduct(
    val id: String,
    val title: String,
    val description: String,
    val categoryName: String,
    val priceToman: Long,
    val inStock: Boolean,
    val imageUrl: String?,
    val checkoutUrl: String,
)
