package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CoffeeDataset
import com.example.data.local.CoffeeTopic
import com.example.data.local.FortuneDataset
import com.example.data.local.HafezDataset
import com.example.data.local.HafezIntentionFocus
import com.example.data.local.LearningCurriculumRepository
import com.example.data.local.LearningProgressState
import com.example.data.local.LearningTrackId
import com.example.data.local.LenormandDeckDataset
import com.example.data.local.LenormandReadingEngine
import com.example.data.local.LenormandSpreadType
import com.example.data.local.OracleDeckDataset
import com.example.data.local.OracleReadingEngine
import com.example.data.local.OracleSpreadType
import com.example.data.local.TarotArcanaGroup
import com.example.data.local.TarotDeckDataset
import com.example.data.local.TarotSpreadType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DivinationDecksAndLearningTest {

    @Test
    fun `tarot deck has exact 78 unique cards with all asset files bundled`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cards = TarotDeckDataset.allCards
        assertEquals(78, cards.size)

        // Zero duplicate ids, titles, or asset files
        assertEquals(78, cards.map { it.id }.distinct().size)
        assertEquals(78, cards.map { it.titleEn }.distinct().size)
        assertEquals(78, cards.map { it.titleFa }.distinct().size)
        assertEquals(78, cards.map { it.assetFileName }.distinct().size)

        // Suit counts match classic 22 + 14*4
        assertEquals(22, TarotDeckDataset.cardsForGroup(TarotArcanaGroup.MAJOR).size)
        assertEquals(14, TarotDeckDataset.cardsForGroup(TarotArcanaGroup.WANDS).size)
        assertEquals(14, TarotDeckDataset.cardsForGroup(TarotArcanaGroup.CUPS).size)
        assertEquals(14, TarotDeckDataset.cardsForGroup(TarotArcanaGroup.SWORDS).size)
        assertEquals(14, TarotDeckDataset.cardsForGroup(TarotArcanaGroup.PENTACLES).size)

        // Every single 1909 Rider-Waite image asset physically opens from assets/tarot/
        val assetFiles = context.assets.list("tarot")?.toSet().orEmpty()
        assertEquals(78, assetFiles.size)
        cards.forEach { card ->
            assertTrue(
                "Missing Tarot asset: ${card.assetFileName}",
                card.assetFileName in assetFiles,
            )
            context.assets.open("tarot/${card.assetFileName}").use { stream ->
                assertTrue(stream.available() > 0)
            }
        }

        // Verify Celtic Cross (10-card) spread draws 10 unique cards
        val celtic = TarotDeckDataset.drawSpread(TarotSpreadType.CELTIC_CROSS, allowReversed = true, random = Random(42))
        assertEquals(10, celtic.size)
        assertEquals(10, celtic.map { it.card.id }.distinct().size)
    }

    @Test
    fun `lenormand deck has exact 44 unique cards and synthesis works`() {
        val cards = LenormandDeckDataset.allCards
        assertEquals(44, cards.size)
        assertEquals((1..44).toList(), cards.map { it.number })
        assertEquals(44, cards.map { it.id }.distinct().size)
        assertEquals(44, cards.map { it.titleEn }.distinct().size)
        assertEquals(44, cards.map { it.titleFa }.distinct().size)

        val drawn = LenormandReadingEngine.drawSpread(cards, LenormandSpreadType.MINI_TABLEAU_NINE, Random(7))
        assertEquals(9, drawn.size)
        assertEquals(9, drawn.map { it.id }.distinct().size)

        val report = LenormandReadingEngine.buildSavableReading(LenormandSpreadType.LINE_THREE, "قرارداد", drawn.take(3))
        assertEquals("lenormand", report.category.id)
        assertTrue(report.combinedSummaryText.isNotBlank())
    }

    @Test
    fun `oracle deck has exact 44 unique cards independent of tarot and lenormand`() {
        val oracle = OracleDeckDataset.allCards
        assertEquals(44, oracle.size)
        assertEquals((1..44).toList(), oracle.map { it.number })
        assertEquals(44, oracle.map { it.id }.distinct().size)
        assertEquals(44, oracle.map { it.titleEn }.distinct().size)
        assertEquals(44, oracle.map { it.titleFa }.distinct().size)

        // Ensure zero overlap with Tarot or Lenormand card titles
        val tarotTitles = TarotDeckDataset.allCards.map { it.titleEn.lowercase() }.toSet()
        val lenTitles = LenormandDeckDataset.allCards.map { it.titleEn.lowercase() }.toSet()
        oracle.forEach { card ->
            val en = card.titleEn.lowercase()
            assertFalse("Overlap with Tarot: $en", en in tarotTitles)
            assertFalse("Overlap with Lenormand: $en", en in lenTitles)
            assertTrue(card.affirmationFa.isNotBlank())
        }

        val spread = OracleReadingEngine.drawSpread(oracle, OracleSpreadType.FOUR_DIRECTIONS, Random(9))
        assertEquals(4, spread.size)
    }

    @Test
    fun `coffee and hafez are independent from tarot cards`() {
        assertTrue(CoffeeDataset.symbols.size >= 20)
        assertEquals(CoffeeDataset.symbols.size, CoffeeDataset.symbols.map { it.id }.distinct().size)
        val coffeeReport = CoffeeDataset.generateReading(CoffeeTopic.CAREER, "ارتقای شغلی", Random(11))
        assertEquals(3, coffeeReport.findings.size)
        assertTrue(coffeeReport.overallSummaryFa.contains("شغل") || coffeeReport.overallSummaryFa.isNotBlank())

        assertTrue(HafezDataset.ghazals.size >= 15)
        assertEquals(HafezDataset.ghazals.size, HafezDataset.ghazals.map { it.id }.distinct().size)
        HafezDataset.ghazals.forEach { g ->
            assertTrue(g.couplets.isNotEmpty())
            assertTrue(g.fluentMeaningFa.isNotBlank())
            assertTrue(g.interpretationFor(HafezIntentionFocus.LOVE, "عشق").isNotBlank())
        }

        // Ensure FortuneDataset no longer injects Tarot items inside coffee/hafez/lenormand/oracle
        assertTrue(FortuneDataset.itemsForCategory("coffee").all { it.deckCategory == "coffee" })
        assertTrue(FortuneDataset.itemsForCategory("hafez").all { it.deckCategory == "hafez" })
        assertTrue(FortuneDataset.itemsForCategory("lenormand").all { it.deckCategory == "lenormand" })
        assertTrue(FortuneDataset.itemsForCategory("oracle").all { it.deckCategory == "oracle" })
        assertEquals(78, FortuneDataset.itemsForCategory("tarot").size)
    }

    @Test
    fun `learning curriculum enforces sequential locks, drills, and analytics`() {
        val tarotLessons = LearningCurriculumRepository.lessonsForTrack(LearningTrackId.TAROT)
        val lenLessons = LearningCurriculumRepository.lessonsForTrack(LearningTrackId.LENORMAND)
        val oraLessons = LearningCurriculumRepository.lessonsForTrack(LearningTrackId.ORACLE)
        assertTrue(tarotLessons.size >= 4)
        assertTrue(lenLessons.size >= 3)
        assertTrue(oraLessons.size >= 2)

        // Lesson 1 unlocked initially, Lesson 2 locked until Lesson 1 completed
        assertTrue(LearningCurriculumRepository.isLessonUnlocked(tarotLessons[0], emptySet()))
        assertFalse(LearningCurriculumRepository.isLessonUnlocked(tarotLessons[1], emptySet()))
        assertTrue(LearningCurriculumRepository.isLessonUnlocked(tarotLessons[1], setOf(tarotLessons[0].id)))

        // Upright vs reversed drill builds 5 visual questions with valid answer indices
        val revDrill = LearningCurriculumRepository.generatePracticalDrill(
            LearningTrackId.TAROT,
            "upright_reversed",
            Random(13),
        )
        assertEquals(5, revDrill.size)
        revDrill.forEach { q ->
            assertTrue(q.correctIndex in q.optionsFa.indices)
            assertTrue(q.tarotAssetUri?.startsWith("file:///android_asset/tarot/") == true)
        }

        // Analytics weak/strong calculation
        val stats = listOf(
            com.example.data.local.TopicStat("t1", "موضوع ضعیف", 1, 4),
            com.example.data.local.TopicStat("t2", "موضوع قوی", 5, 5),
        )
        val state = LearningProgressState(
            completedLessonIds = setOf(tarotLessons[0].id),
            totalXp = 120,
            topicStats = stats,
        )
        assertEquals(1, state.weakTopics.size)
        assertEquals("t1", state.weakTopics.first().topicId)
        assertEquals(1, state.strongTopics.size)
        assertEquals("t2", state.strongTopics.first().topicId)
    }
}
