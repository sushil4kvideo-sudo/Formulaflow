package com.example

import com.example.data.FormulaRepository
import com.example.data.seed.ChemistrySeed
import com.example.data.seed.ChemistryVisualData
import com.example.data.seed.FormulaTricks
import com.example.data.seed.MathSeed
import com.example.data.seed.PhysicsSeed
import com.example.domain.FormulaCalculators
import com.example.domain.SmartFeedSelector
import com.example.domain.SpacedRepetitionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaFlowCoreTest {

    @Test
    fun seedDataset_hasExact534BilingualCardsAndUniqueIds() {
        val all = FormulaRepository.buildCompleteBilingualSyllabus()
        val uniqueIds = all.map { it.id }.toSet()
        assertEquals("Every card must have a unique stable ID", all.size, uniqueIds.size)
        assertEquals("Total JEE Main syllabus cards should be 534", 534, all.size)
        assertEquals("Physics cards should be 213", 213, all.count { it.subject == "Physics" })
        assertEquals("Chemistry cards should be 180", 180, all.count { it.subject == "Chemistry" })
        assertEquals("Mathematics cards should be 141", 141, all.count { it.subject == "Mathematics" })

        val missingHindi = all.filter { it.titleHi.isBlank() || it.unitHi.isBlank() || it.chapterHi.isBlank() }
        assertTrue(
            "All 534 cards must have Hindi title, unit, and chapter. Missing: ${missingHindi.take(10).map { it.id }}",
            missingHindi.isEmpty()
        )
    }

    @Test
    fun sm2Scheduler_adaptsIntervalAndTracksPreviousAttempts() {
        val now = 1_700_000_000_000L
        val firstFail = SpacedRepetitionEngine.recordAttempt("phy_kin_01", null, remembered = false, nowMs = now)
        assertEquals(1, firstFail.forgetCount)
        assertEquals(0, firstFail.consecutiveRecalls)
        assertEquals(false, firstFail.lastAttemptRemembered)
        assertTrue(SpacedRepetitionEngine.isWeak(firstFail))

        val recovery = SpacedRepetitionEngine.recordAttempt("phy_kin_01", firstFail, remembered = true, nowMs = now + 1000)
        assertEquals(false, recovery.previousAttemptRemembered)
        assertEquals(true, recovery.lastAttemptRemembered)
        assertEquals(1, recovery.consecutiveRecalls)
        assertTrue(recovery.intervalHours >= 6f)

        val secondRecall = SpacedRepetitionEngine.recordAttempt("phy_kin_01", recovery, remembered = true, nowMs = now + 2000)
        assertTrue(secondRecall.intervalHours > recovery.intervalHours)
    }

    @Test
    fun smartFeedSelector_neverDuplicatesCardsInSinglePass() {
        val all = PhysicsSeed.cards + ChemistrySeed.cards + MathSeed.cards
        val feed = SmartFeedSelector.buildSmartFeed(all, emptyMap(), maxItems = 40, seed = 42L)
        assertEquals(40, feed.size)
        assertEquals(40, feed.map { it.id }.toSet().size)
    }

    @Test
    fun formulaCalculator_evaluatesProjectileAndRejectsInvalidInput() {
        val spec = FormulaCalculators.byKey("projectile_range")
        assertNotNull(spec)
        val ok = spec!!.evaluate(mapOf("u" to 20.0, "theta" to 45.0, "g" to 10.0))
        assertNull(ok.error)
        assertTrue(ok.resultText.contains("40"))

        val bad = spec.evaluate(mapOf("u" to 20.0, "theta" to 120.0, "g" to 10.0))
        assertNotNull(bad.error)
    }

    @Test
    fun formulaTricks_provideBilingualTricksForFlagshipCards() {
        val all = FormulaRepository.buildCompleteBilingualSyllabus()
        val flagshipIds = listOf("phy_rot_01", "chm_elc_01", "mth_cal_04", "phy_opt_01", "phy_thm_01")
        flagshipIds.forEach { id ->
            val card = all.firstOrNull { it.id == id }
            assertNotNull("Flagship card $id must exist", card)
            val trick = FormulaTricks.forCard(card!!)
            assertNotNull("Flagship card $id must have a trick", trick)
            assertTrue("Trick EN must be non-blank for $id", trick!!.trickEn.isNotBlank())
            assertTrue("Trick HI must be non-blank for $id", trick.trickHi.isNotBlank())
        }
    }

    @Test
    fun chemistryVisualData_hasValidGraphEdgesAndBilingualCatalog() {
        assertTrue("Flowcharts must be non-empty", ChemistryVisualData.flowcharts.isNotEmpty())
        ChemistryVisualData.flowcharts.forEach { chart ->
            val nodeIds = chart.nodes.map { it.id }.toSet()
            assertEquals("Duplicate node IDs in ${chart.id}", chart.nodes.size, nodeIds.size)
            chart.edges.forEach { edge ->
                assertTrue("Edge fromId ${edge.fromId} missing in ${chart.id}", edge.fromId in nodeIds)
                assertTrue("Edge toId ${edge.toId} missing in ${chart.id}", edge.toId in nodeIds)
                assertTrue(edge.mistakeEn.isNotBlank() && edge.mistakeHi.isNotBlank())
            }
        }
        assertTrue("Named reactions must have >= 10 entries", ChemistryVisualData.namedReactions.size >= 10)
        ChemistryVisualData.namedReactions.forEach { nr ->
            assertTrue(nr.nameEn.isNotBlank() && nr.nameHi.isNotBlank())
            assertTrue(nr.trickEn.isNotBlank() && nr.trickHi.isNotBlank())
        }
        assertTrue("Reagents must have >= 12 entries", ChemistryVisualData.reagents.size >= 12)
        assertTrue("Inorganic modules must be non-empty", ChemistryVisualData.inorganicModules.isNotEmpty())
        assertTrue("Physical modules must be non-empty", ChemistryVisualData.physicalModules.isNotEmpty())
    }
}
