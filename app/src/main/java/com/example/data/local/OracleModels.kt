package com.example.data.local

import com.example.data.model.DivinationItem
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import kotlin.random.Random

enum class OracleThemeGroup(
    val id: String,
    val titleFa: String,
    val badgeEmoji: String,
) {
    LOVE_SOUL("love_soul", "عشق و پیوند روحی", "💞"),
    CELESTIAL_INTUITION("celestial", "شهود و الهام کیهانی", "✨"),
    HEALING_PEACE("healing", "شفا و آرامش درون", "🕊️"),
    ABUNDANCE_PURPOSE("abundance", "برکت و رسالت مسیر", "🌸"),
}

enum class OracleSpreadType(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val cardCount: Int,
    val positionsFa: List<String>,
) {
    SINGLE_LIGHT(
        id = "ora_single",
        titleFa = "پیام نورانی تک‌کارتی",
        subtitleFa = "یک الهام فوری و جمله تأکیدی امروز",
        cardCount = 1,
        positionsFa = listOf("پیام اوراکل برای تو"),
    ),
    MIND_HEART_SPIRIT(
        id = "ora_triad",
        titleFa = "سه‌گانه ذهن، قلب و روح",
        subtitleFa = "توازن اندیشه، احساس و الهام",
        cardCount = 3,
        positionsFa = listOf("ندای ذهن", "حقیقت قلب", "پیام روح"),
    ),
    ROMANCE_WHISPER(
        id = "ora_love",
        titleFa = "اوراکل عشق و رابطه",
        subtitleFa = "نیاز قلبی، انرژی رابطه و گام مهربانانه",
        cardCount = 3,
        positionsFa = listOf("حال دل تو", "انرژی پیوند", "هدایت عشق"),
    ),
    FOUR_DIRECTIONS(
        id = "ora_four",
        titleFa = "چیدمان ۴ عنصر شفا و برکت",
        subtitleFa = "تحلیل عمیق رهایی، دریافت، اقدام و ثمر",
        cardCount = 4,
        positionsFa = listOf("آنچه باید رها شود", "هدیه پنهان", "گام عملی امروز", "نور مقصد"),
    );

    companion object {
        fun fromMode(mode: FortuneMode): OracleSpreadType = when (mode) {
            FortuneMode.DAILY, FortuneMode.YES_NO -> SINGLE_LIGHT
            FortuneMode.LOVE -> ROMANCE_WHISPER
            else -> MIND_HEART_SPIRIT
        }
    }
}

data class OracleCard(
    val id: String,
    val number: Int,
    val theme: OracleThemeGroup,
    val titleFa: String,
    val titleEn: String,
    val symbolEmoji: String,
    val affirmationFa: String,
    val messageFa: String,
    val symbolismFa: String,
    val practicalAdviceFa: String,
    val keywordsFa: List<String>,
) {
    fun toDivinationItem(): DivinationItem = DivinationItem(
        id = id,
        titleFa = titleFa,
        subtitleEn = titleEn,
        symbolEmoji = symbolEmoji,
        keywordsFa = keywordsFa,
        uprightMeaningFa = messageFa,
        loveMeaningFa = "$messageFa\nتاکید قلبی: $affirmationFa",
        dailyAdviceFa = practicalAdviceFa,
        yesNoAnswerFa = "$affirmationFa — $practicalAdviceFa",
        deckCategory = "oracle",
    )
}

object OracleReadingEngine {

    fun search(
        allCards: List<OracleCard>,
        query: String,
        themeFilter: OracleThemeGroup?,
    ): List<OracleCard> {
        val base = if (themeFilter == null) allCards else allCards.filter { it.theme == themeFilter }
        val q = query.trim()
        if (q.isEmpty()) return base
        return base.filter { card ->
            card.titleFa.contains(q, ignoreCase = true) ||
                card.titleEn.contains(q, ignoreCase = true) ||
                card.affirmationFa.contains(q, ignoreCase = true) ||
                card.keywordsFa.any { it.contains(q, ignoreCase = true) }
        }
    }

    fun drawSpread(
        allCards: List<OracleCard>,
        spread: OracleSpreadType,
        random: Random = Random(System.currentTimeMillis()),
    ): List<OracleCard> = allCards.shuffled(random).take(spread.cardCount)

    fun buildSavableReading(
        spread: OracleSpreadType,
        question: String,
        drawn: List<OracleCard>,
    ): GeneratedReading {
        val items = drawn.map { it.toDivinationItem() }
        val individual = drawn.mapIndexed { idx, card ->
            val pos = spread.positionsFa.getOrElse(idx) { "پیام ${idx + 1}" }
            "• $pos — ${card.symbolEmoji} ${card.titleFa}:\n${card.messageFa}\nجمله تأکیدی: «${card.affirmationFa}»"
        }.joinToString("\n\n")
        val combinedAffirmation = drawn.firstOrNull()?.affirmationFa.orEmpty()
        val keywords = drawn.flatMap { it.keywordsFa }.distinct().take(4).joinToString("، ")
        val summary = buildString {
            if (question.isNotBlank()) append("در پاسخ به نیت «${question.trim()}»، ")
            append("چیدمان ${spread.titleFa} با محوریت ($keywords) قلب شما را به پذیرش آرامش و اعتماد به زمان‌بندی الهی دعوت می‌کند.\n")
            if (combinedAffirmation.isNotBlank()) append("ذکر تأکیدی همراه شما: «$combinedAffirmation»")
        }
        val mode = when (spread) {
            OracleSpreadType.SINGLE_LIGHT -> FortuneMode.DAILY
            OracleSpreadType.ROMANCE_WHISPER -> FortuneMode.LOVE
            else -> FortuneMode.THREE_CARD
        }
        return GeneratedReading(
            category = FortuneDataset.getCategory("oracle"),
            mode = mode,
            question = question.trim(),
            items = items,
            positionLabels = spread.positionsFa.take(drawn.size),
            individualReadingsText = individual,
            combinedSummaryText = summary,
        )
    }
}
