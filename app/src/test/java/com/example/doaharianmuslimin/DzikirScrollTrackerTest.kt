package com.example.doaharianmuslimin

import com.example.doaharianmuslimin.data.DzikirPagiPetangRepository
import com.example.doaharianmuslimin.data.DzikirScrollSessionTracker
import com.example.doaharianmuslimin.data.DzikirViewportItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DzikirScrollTrackerTest {

    private val pagiIds = DzikirPagiPetangRepository.pagiItems.map { it.id }

    @Test
    fun openingPageDoesNotMarkItemCompletedAndSetsFirstActive() {
        val tracker = DzikirScrollSessionTracker()
        val result = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = emptySet(),
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = 0, heightPx = 800),
                DzikirViewportItem(pagiIds[1], 1, topPx = 824, heightPx = 700)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
            viewportStartOffset = 0,
            viewportEndOffset = 1400,
            nowMs = 1000L
        )

        assertNull(result.newlyCompletedItemId)
        assertEquals(pagiIds[0], result.activeReadingItemId)
    }

    @Test
    fun briefGlanceAndFastFlingDoNotBulkCompleteMultipleItems() {
        val tracker = DzikirScrollSessionTracker(
            minReadDwellMs = 600L,
            minCompletionCooldownMs = 450L
        )

        // Frame 0: Buka halaman
        tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = emptySet(),
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = 0, heightPx = 700),
                DzikirViewportItem(pagiIds[1], 1, topPx = 724, heightPx = 700)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
            viewportStartOffset = 0,
            viewportEndOffset = 1400,
            nowMs = 1000L
        )

        // Frame 1 (150ms kemudian): scroll terlalu cepat sebelum dwell terpenuhi
        val quickPeek = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = emptySet(),
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = -705, heightPx = 700),
                DzikirViewportItem(pagiIds[1], 1, topPx = 19, heightPx = 700)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 705,
            viewportStartOffset = 0,
            viewportEndOffset = 1400,
            nowMs = 1150L
        )
        assertNull(quickPeek.newlyCompletedItemId)

        // Frame 2 (200ms kemudian): lompat langsung beberapa indeks (fast fling ke item index 3)
        val fastJump = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = emptySet(),
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[3], 3, topPx = 0, heightPx = 700)
            ),
            firstVisibleItemIndex = 3,
            firstVisibleItemScrollOffset = 0,
            viewportStartOffset = 0,
            viewportEndOffset = 1400,
            nowMs = 1350L
        )
        assertNull(fastJump.newlyCompletedItemId)
    }

    @Test
    fun normalReadingScrollCompletesItemsSequentiallyAndVibratesOncePerItem() {
        val tracker = DzikirScrollSessionTracker(
            minReadDwellMs = 600L,
            minCompletionCooldownMs = 450L
        )
        val completed = mutableSetOf<String>()

        // Buka halaman pada item 0
        tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = completed,
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = 0, heightPx = 800),
                DzikirViewportItem(pagiIds[1], 1, topPx = 824, heightPx = 800)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
            viewportStartOffset = 0,
            viewportEndOffset = 1300,
            nowMs = 1000L
        )

        // Pengguna membaca item 0 selama 1 detik, lalu menggulir melewati batas atas item 0
        val step1 = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = completed,
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = -795, heightPx = 800),
                DzikirViewportItem(pagiIds[1], 1, topPx = 29, heightPx = 800)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 795,
            viewportStartOffset = 0,
            viewportEndOffset = 1300,
            nowMs = 2000L
        )
        assertEquals(pagiIds[0], step1.newlyCompletedItemId)
        assertEquals(pagiIds[1], step1.activeReadingItemId)
        completed.add(step1.newlyCompletedItemId!!)
        assertTrue(tracker.markHapticConsumed(pagiIds[0]))
        // Haptic tidak boleh berulang pada item yang sama
        assertFalse(tracker.markHapticConsumed(pagiIds[0]))

        // Pengguna menggulir naik kembali ke atas: status selesai tidak berkurang & tidak memicu getar lagi
        val scrollUp = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = completed,
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[0], 0, topPx = -100, heightPx = 800),
                DzikirViewportItem(pagiIds[1], 1, topPx = 724, heightPx = 800)
            ),
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 100,
            viewportStartOffset = 0,
            viewportEndOffset = 1300,
            nowMs = 2600L
        )
        assertNull(scrollUp.newlyCompletedItemId)
        assertTrue(completed.contains(pagiIds[0]))

        // Lanjut membaca item 1 sampai melewati batas atas
        val step2 = tracker.evaluate(
            orderedIds = pagiIds,
            completedIds = completed,
            visibleItems = listOf(
                DzikirViewportItem(pagiIds[2], 2, topPx = 0, heightPx = 800)
            ),
            firstVisibleItemIndex = 2,
            firstVisibleItemScrollOffset = 0,
            viewportStartOffset = 0,
            viewportEndOffset = 1300,
            nowMs = 4000L
        )
        assertEquals(pagiIds[1], step2.newlyCompletedItemId)
        completed.add(step2.newlyCompletedItemId!!)
        assertTrue(tracker.markHapticConsumed(pagiIds[1]))
    }

    @Test
    fun reenteringSessionWithPersistedCompletedIdsDoesNotReTriggerHaptic() {
        val persisted = setOf(pagiIds[0], pagiIds[1])
        val tracker = DzikirScrollSessionTracker(initialCompletedIds = persisted)
        assertFalse(tracker.markHapticConsumed(pagiIds[0]))
        assertFalse(tracker.markHapticConsumed(pagiIds[1]))
        assertTrue(tracker.markHapticConsumed(pagiIds[2]))
    }

    @Test
    fun pagiAndPetangRepositoriesHaveDistinctIdsAndIntactContent() {
        val pagi = DzikirPagiPetangRepository.pagiItems
        val petang = DzikirPagiPetangRepository.petangItems
        assertTrue(pagi.isNotEmpty())
        assertTrue(petang.isNotEmpty())
        assertTrue(pagi.map { it.id }.intersect(petang.map { it.id }.toSet()).isEmpty())
        assertTrue(pagi.all { it.arabic.isNotBlank() && it.translation.isNotBlank() && it.source.isNotBlank() })
        assertTrue(petang.all { it.arabic.isNotBlank() && it.translation.isNotBlank() && it.source.isNotBlank() })
    }
}
