package com.example.data.local

import com.example.data.model.DivinationItem
import com.example.data.model.FortuneMode
import com.example.data.model.GeneratedReading
import kotlin.random.Random

enum class LenormandEdition(
    val id: String,
    val titleFa: String,
) {
    CLASSIC("classic", "کلاسیک (۱ تا ۳۶)"),
    GILDED_EXTRA("gilded", "توسعه‌یافته گیلد (۳۷ تا ۴۴)"),
}

enum class LenormandPolarity(val titleFa: String) {
    POSITIVE("مثبت و فرخنده"),
    NEUTRAL("خنثی / وابسته به کناری‌ها"),
    CAUTION("هشدار و چالشی"),
}

enum class LenormandSpreadType(
    val id: String,
    val titleFa: String,
    val subtitleFa: String,
    val cardCount: Int,
    val positionsFa: List<String>,
) {
    SINGLE(
        id = "len_single",
        titleFa = "تک‌کارتی فوری",
        subtitleFa = "پاسخ مستقیم و سریع",
        cardCount = 1,
        positionsFa = listOf("نشان اصلی"),
    ),
    LINE_THREE(
        id = "len_three",
        titleFa = "خط سه‌کارتی پیوسته",
        subtitleFa = "جریان رویداد و ترکیب کارت‌ها",
        cardCount = 3,
        positionsFa = listOf("آغاز ماجرا", "محور اصلی", "نتیجه نزدیک"),
    ),
    DECISION_FIVE(
        id = "len_five",
        titleFa = "چیدمان ۵ کارتی تصمیم",
        subtitleFa = "تحلیل زوایای پنهان و نتیجه",
        cardCount = 5,
        positionsFa = listOf("گذشته نزدیک", "کانون مسئله", "نکته پنهان", "راهنما و اقدام", "سرانجام مسیر"),
    ),
    MINI_TABLEAU_NINE(
        id = "len_nine",
        titleFa = "تابلوی ۹ کارتی لنورماند",
        subtitleFa = "شبکه ۳×۳ جامع پیشرفته",
        cardCount = 9,
        positionsFa = listOf(
            "ریشه گذشته", "فکر و ذهن", "افق آینده",
            "تکیه‌گاه", "کارت مرکزی مسئله", "تأثیر محیطی",
            "احساس ناخودآگاه", "اقدام پیش‌رو", "فرجام نهایی",
        ),
    );

    companion object {
        fun fromMode(mode: FortuneMode): LenormandSpreadType = when (mode) {
            FortuneMode.DAILY, FortuneMode.YES_NO -> SINGLE
            else -> LINE_THREE
        }
    }
}

data class LenormandCard(
    val id: String,
    val number: Int,
    val edition: LenormandEdition,
    val polarity: LenormandPolarity,
    val playingCardBadge: String,
    val titleFa: String,
    val titleEn: String,
    val symbolEmoji: String,
    val symbolismFa: String,
    val coreMeaningFa: String,
    val loveMeaningFa: String,
    val workMeaningFa: String,
    val timingFa: String,
    val combinationHintFa: String,
    val keywordsFa: List<String>,
) {
    fun toDivinationItem(): DivinationItem = DivinationItem(
        id = id,
        titleFa = "$number. $titleFa",
        subtitleEn = "$titleEn • $playingCardBadge",
        symbolEmoji = symbolEmoji,
        keywordsFa = keywordsFa,
        uprightMeaningFa = coreMeaningFa,
        loveMeaningFa = loveMeaningFa,
        dailyAdviceFa = workMeaningFa,
        yesNoAnswerFa = "${polarity.titleFa} — $coreMeaningFa",
        deckCategory = "lenormand",
    )
}

object LenormandReadingEngine {

    fun search(
        allCards: List<LenormandCard>,
        query: String,
        editionFilter: LenormandEdition?,
    ): List<LenormandCard> {
        val base = if (editionFilter == null) allCards else allCards.filter { it.edition == editionFilter }
        val q = query.trim()
        if (q.isEmpty()) return base
        return base.filter { card ->
            card.titleFa.contains(q, ignoreCase = true) ||
                card.titleEn.contains(q, ignoreCase = true) ||
                card.number.toString() == q ||
                card.keywordsFa.any { it.contains(q, ignoreCase = true) }
        }
    }

    fun drawSpread(
        allCards: List<LenormandCard>,
        spread: LenormandSpreadType,
        random: Random = Random(System.currentTimeMillis()),
    ): List<LenormandCard> = allCards.shuffled(random).take(spread.cardCount)

    fun buildPairwiseSynthesis(drawn: List<LenormandCard>): String {
        if (drawn.isEmpty()) return ""
        if (drawn.size == 1) {
            val c = drawn.first()
            return "کارت ${c.number} (${c.titleFa}) با بار ${c.polarity.titleFa} محور اصلی پیام است: ${c.coreMeaningFa} (${c.timingFa})"
        }
        val pairs = drawn.zipWithNext().joinToString(" ← ") { (a, b) ->
            "${a.titleFa} + ${b.titleFa}"
        }
        val positives = drawn.count { it.polarity == LenormandPolarity.POSITIVE }
        val cautions = drawn.count { it.polarity == LenormandPolarity.CAUTION }
        val tone = when {
            positives > cautions -> "غالب انرژی این چیدمان روشن و راهگشاست"
            cautions > positives -> "کارت‌ها دعوت به دقت، پرهیز از شتاب و مدیریت هوشمندانه می‌کنند"
            else -> "میانه چیدمان متعادل است و تصمیم شما نتیجه را تعیین می‌کند"
        }
        return "زنجیره ترکیبی لنورماند: [$pairs]\n$tone. زمان‌بندی غالب: ${drawn.last().timingFa}."
    }

    fun buildSavableReading(
        spread: LenormandSpreadType,
        question: String,
        drawn: List<LenormandCard>,
    ): GeneratedReading {
        val items = drawn.map { it.toDivinationItem() }
        val individual = drawn.mapIndexed { idx, card ->
            val pos = spread.positionsFa.getOrElse(idx) { "جایگاه ${idx + 1}" }
            "• $pos — ${card.symbolEmoji} ${card.number}. ${card.titleFa} (${card.playingCardBadge}):\n${card.coreMeaningFa}\nعاطفی: ${card.loveMeaningFa} | کاری: ${card.workMeaningFa}"
        }.joinToString("\n\n")
        val synthesis = buildString {
            if (question.isNotBlank()) append("برای نیت «${question.trim()}»:\n")
            append(buildPairwiseSynthesis(drawn))
        }
        val mode = when (spread) {
            LenormandSpreadType.SINGLE -> FortuneMode.DAILY
            else -> FortuneMode.THREE_CARD
        }
        return GeneratedReading(
            category = FortuneDataset.getCategory("lenormand"),
            mode = mode,
            question = question.trim(),
            items = items,
            positionLabels = spread.positionsFa.take(drawn.size),
            individualReadingsText = individual,
            combinedSummaryText = synthesis,
        )
    }
}
