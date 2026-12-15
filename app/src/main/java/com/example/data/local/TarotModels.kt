package com.example.data.local

import com.example.data.model.DivinationItem
import com.example.data.model.FortuneCategory
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import kotlin.random.Random

enum class TarotArcanaGroup(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val elementFa: String,
    val badgeEmoji: String,
    val expectedCount: Int,
) {
    MAJOR("major", "آرکانای کبیر", "Major Arcana", "اتر و سرنوشت", "🔮", 22),
    WANDS("wands", "چوبدستی‌ها (آتش)", "Wands", "آتش • انگیزه و اقدام", "🔥", 14),
    CUPS("cups", "جام‌ها (آب)", "Cups", "آب • احساس و عشق", "🏆", 14),
    SWORDS("swords", "شمشیرها (باد)", "Swords", "باد • اندیشه و تصمیم", "⚔️", 14),
    PENTACLES("pentacles", "سکه‌ها (خاک)", "Pentacles", "خاک • مال و نتیجه", "🪙", 14),
}

enum class TarotSpreadType(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val cardCount: Int,
    val positionsFa: List<String>,
) {
    SINGLE_DAILY(
        id = "single",
        titleFa = "تک‌کارتی / روزانه",
        subtitleFa = "پیام روشن امروز",
        cardCount = 1,
        positionsFa = listOf("پیام محوری امروز"),
    ),
    YES_NO(
        id = "yes_no",
        titleFa = "بله یا خیر",
        subtitleFa = "پاسخ صریح به یک پرسش",
        cardCount = 1,
        positionsFa = listOf("پاسخ مستقیم کارت"),
    ),
    THREE_CARD(
        id = "three_card",
        titleFa = "سه‌کارتی زمانی",
        subtitleFa = "گذشته، حال و آینده",
        cardCount = 3,
        positionsFa = listOf("ریشه و گذشته", "وضعیت کنونی", "چشم‌انداز آینده"),
    ),
    LOVE_TRIAD(
        id = "love",
        titleFa = "چیدمان عشق و رابطه",
        subtitleFa = "احساس تو، طرف مقابل و پیوند",
        cardCount = 3,
        positionsFa = listOf("احساس و انرژی تو", "نگاه و حس طرف مقابل", "آینده و پیوند رابطه"),
    ),
    FIVE_CARD_STAR(
        id = "five_star",
        titleFa = "ستاره ۵ کارتی مسیر",
        subtitleFa = "چیدمان پیشرفته تحلیل موقعیت",
        cardCount = 5,
        positionsFa = listOf(
            "وضعیت اصلی",
            "چالش یا مانع",
            "تکیه‌گاه پنهان",
            "توصیه عملی",
            "نتیجه محتمل",
        ),
    ),
    CELTIC_CROSS(
        id = "celtic_cross",
        titleFa = "چیدمان پیشرفته ۱۰ کارتی سلتیک",
        subtitleFa = "تحلیل جامع ۱۰ لایه سرنوشت و تصمیم",
        cardCount = 10,
        positionsFa = listOf(
            "قلب مسئله",
            "عامل متقاطع یا چالش",
            "ریشه ناخودآگاه",
            "گذشته نزدیک",
            "هدف و آرمان",
            "آینده نزدیک",
            "نگرش درونی شما",
            "تأثیر محیط و اطرافیان",
            "امیدها و بیم‌ها",
            "فرجام و نتیجه نهایی",
        ),
    );

    companion object {
        fun fromMode(mode: FortuneMode): TarotSpreadType = when (mode) {
            FortuneMode.DAILY -> SINGLE_DAILY
            FortuneMode.YES_NO -> YES_NO
            FortuneMode.LOVE -> LOVE_TRIAD
            FortuneMode.THREE_CARD -> THREE_CARD
            else -> THREE_CARD
        }
    }
}

data class TarotCard(
    val id: String,
    val deckOrder: Int,
    val arcana: TarotArcanaGroup,
    val numberLabel: String,
    val titleFa: String,
    val titleEn: String,
    val symbolEmoji: String,
    val symbolismFa: String,
    val uprightMeaningFa: String,
    val reversedMeaningFa: String,
    val loveMeaningFa: String,
    val adviceFa: String,
    val yesNoFa: String,
    val keywordsFa: List<String>,
) {
    val assetFileName: String
        get() = when (arcana) {
            TarotArcanaGroup.MAJOR -> {
                val clean = titleEn.split(" ").joinToString("") { word ->
                    word.replaceFirstChar { it.uppercaseChar() }
                }
                "%02d-%s.webp".format(deckOrder, clean)
            }
            TarotArcanaGroup.WANDS -> {
                val n = id.substringAfterLast("_").toIntOrNull() ?: 1
                "Wands%02d.webp".format(n)
            }
            TarotArcanaGroup.CUPS -> {
                val n = id.substringAfterLast("_").toIntOrNull() ?: 1
                "Cups%02d.webp".format(n)
            }
            TarotArcanaGroup.SWORDS -> {
                val n = id.substringAfterLast("_").toIntOrNull() ?: 1
                "Swords%02d.webp".format(n)
            }
            TarotArcanaGroup.PENTACLES -> {
                val n = id.substringAfterLast("_").toIntOrNull() ?: 1
                "Pentacles%02d.webp".format(n)
            }
        }

    val assetUri: String
        get() = "file:///android_asset/tarot/$assetFileName"

    fun toDivinationItem(isReversed: Boolean = false): DivinationItem {
        val label = if (isReversed) "$titleFa (معکوس)" else titleFa
        val meaning = if (isReversed) reversedMeaningFa else uprightMeaningFa
        return DivinationItem(
            id = id,
            titleFa = label,
            subtitleEn = titleEn,
            symbolEmoji = symbolEmoji,
            keywordsFa = keywordsFa,
            uprightMeaningFa = meaning,
            loveMeaningFa = loveMeaningFa,
            dailyAdviceFa = adviceFa,
            yesNoAnswerFa = if (isReversed) "با احتیاط — $reversedMeaningFa" else yesNoFa,
            deckCategory = "tarot",
            imageUri = assetUri,
        )
    }
}

data class DrawnTarotPosition(
    val positionLabel: String,
    val card: TarotCard,
    val isReversed: Boolean,
)

object TarotDeckDataset {

    val allCards: List<TarotCard> by lazy {
        TarotMajorData.cards +
            TarotMinorWandsCupsData.wands +
            TarotMinorWandsCupsData.cups +
            TarotMinorSwordsPentaclesData.swords +
            TarotMinorSwordsPentaclesData.pentacles
    }

    fun cardsForGroup(group: TarotArcanaGroup?): List<TarotCard> {
        return if (group == null) allCards else allCards.filter { it.arcana == group }
    }

    fun search(query: String, group: TarotArcanaGroup?): List<TarotCard> {
        val base = cardsForGroup(group)
        val q = query.trim()
        if (q.isEmpty()) return base
        return base.filter { card ->
            card.titleFa.contains(q, ignoreCase = true) ||
                card.titleEn.contains(q, ignoreCase = true) ||
                card.keywordsFa.any { it.contains(q, ignoreCase = true) }
        }
    }

    fun drawSpread(
        spread: TarotSpreadType,
        allowReversed: Boolean,
        random: Random = Random(System.currentTimeMillis()),
    ): List<DrawnTarotPosition> {
        val picked = allCards.shuffled(random).take(spread.cardCount)
        return picked.mapIndexed { idx, card ->
            DrawnTarotPosition(
                positionLabel = spread.positionsFa.getOrElse(idx) { "کارت ${idx + 1}" },
                card = card,
                isReversed = allowReversed && random.nextInt(100) < 30,
            )
        }
    }

    fun buildSavableReading(
        category: FortuneCategory,
        spread: TarotSpreadType,
        question: String,
        drawn: List<DrawnTarotPosition>,
    ): GeneratedReading {
        val mapped = drawn.map { it.card.toDivinationItem(it.isReversed) }
        val individual = drawn.joinToString("\n\n") { d ->
            val orientation = if (d.isReversed) "معکوس" else "مستقیم"
            val text = if (d.isReversed) d.card.reversedMeaningFa else d.card.uprightMeaningFa
            "• ${d.positionLabel} — ${d.card.symbolEmoji} ${d.card.titleFa} ($orientation):\n$text"
        }
        val keywords = drawn.flatMap { it.card.keywordsFa }.distinct().take(5).joinToString("، ")
        val summary = buildString {
            if (question.isNotBlank()) append("برای پرسش «${question.trim()}»، ")
            if (spread == TarotSpreadType.YES_NO && drawn.isNotEmpty()) {
                val first = drawn.first()
                append(
                    if (first.isReversed) "در حالت معکوس: ${first.card.reversedMeaningFa}"
                    else first.card.yesNoFa
                )
            } else {
                append("چیدمان ${spread.titleFa} از مجموعه ۷۸ کارت تاروت با کلیدواژه‌های ($keywords) نشان می‌دهد که با توجه دقیق به توصیه هر جایگاه و توازن مستقیم/معکوس کارت‌ها، بهترین مسیر برای گشایش پیش روی شما ترسیم شده است.")
            }
        }
        val mode = when (spread) {
            TarotSpreadType.SINGLE_DAILY -> FortuneMode.DAILY
            TarotSpreadType.YES_NO -> FortuneMode.YES_NO
            TarotSpreadType.LOVE_TRIAD -> FortuneMode.LOVE
            else -> FortuneMode.THREE_CARD
        }
        return GeneratedReading(
            category = category,
            mode = mode,
            question = question.trim(),
            items = mapped,
            positionLabels = drawn.map { it.positionLabel },
            individualReadingsText = individual,
            combinedSummaryText = summary,
        )
    }
}
