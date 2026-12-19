package com.example.doaharianmuslimin.data

import kotlin.math.max
import kotlin.math.min

/**
 * Status keterbacaan tiap item dzikir pada sistem Scroll-to-Complete.
 */
enum class DzikirItemReadStatus {
    BELUM_DIBACA,
    SEDANG_DIBACA,
    SELESAI
}

/**
 * Representasi posisi item dzikir di dalam area pembacaan (viewport).
 */
data class DzikirViewportItem(
    val id: String,
    val index: Int,
    val topPx: Int,
    val heightPx: Int
) {
    val bottomPx: Int get() = topPx + heightPx
}

/**
 * Hasil evaluasi posisi scroll pada satu frame/snapshot.
 */
data class DzikirScrollEvaluationResult(
    val newlyCompletedItemId: String?,
    val activeReadingItemId: String?
)

/**
 * Mesin deteksi scroll untuk sistem Scroll-to-Complete Dzikir Pagi & Petang.
 *
 * Aturan utama:
 * 1. Tidak menandai selesai saat halaman baru dibuka.
 * 2. Hanya mengevaluasi penyelesaian saat pengguna menggulir ke bawah.
 * 3. Item ditandai selesai saat bagian bawah item melewati batas atas area pembacaan,
 *    setelah tampil minimal [minReadDwellMs] agar guliran cepat/sekilas tidak memicu penyelesaian massal.
 * 4. Maksimal satu item ditandai selesai per evaluasi dengan jeda [minCompletionCooldownMs].
 * 5. Setiap item hanya memicu feedback getaran satu kali sepanjang sesi.
 * 6. Menggulir ke atas tidak menghapus status selesai maupun mengulang getaran.
 */
class DzikirScrollSessionTracker(
    initialCompletedIds: Set<String> = emptySet(),
    private val minReadDwellMs: Long = DEFAULT_MIN_READ_DWELL_MS,
    private val minCompletionCooldownMs: Long = DEFAULT_MIN_COMPLETION_COOLDOWN_MS,
    private val topExitTolerancePx: Int = DEFAULT_TOP_EXIT_TOLERANCE_PX
) {
    private var hasInitialized = false
    private var prevFirstVisibleIndex = 0
    private var prevFirstVisibleOffset = 0
    private var lastCompletionAtMs = 0L

    private val firstSeenReadableAtMs = mutableMapOf<String, Long>()
    private val vibratedItemIds = initialCompletedIds.toMutableSet()

    /**
     * Memperbarui daftar ID yang sudah pernah diselesaikan/divibrasi (misalnya saat sinkronisasi storage).
     */
    fun syncPersistedCompleted(completedIds: Set<String>) {
        vibratedItemIds.addAll(completedIds)
    }

    /**
     * Memastikan getaran hanya dipicu maksimal satu kali per item dalam satu sesi.
     */
    fun markHapticConsumed(itemId: String): Boolean {
        return vibratedItemIds.add(itemId)
    }

    /**
     * Mengevaluasi posisi item dzikir terhadap batas atas area pembacaan.
     */
    fun evaluate(
        orderedIds: List<String>,
        completedIds: Set<String>,
        visibleItems: List<DzikirViewportItem>,
        firstVisibleItemIndex: Int,
        firstVisibleItemScrollOffset: Int,
        viewportStartOffset: Int,
        viewportEndOffset: Int,
        nowMs: Long
    ): DzikirScrollEvaluationResult {
        vibratedItemIds.addAll(completedIds)

        recordReadableVisibility(
            completedIds = completedIds,
            visibleItems = visibleItems,
            viewportStartOffset = viewportStartOffset,
            viewportEndOffset = viewportEndOffset,
            nowMs = nowMs
        )

        if (!hasInitialized) {
            hasInitialized = true
            prevFirstVisibleIndex = firstVisibleItemIndex
            prevFirstVisibleOffset = firstVisibleItemScrollOffset
            return DzikirScrollEvaluationResult(
                newlyCompletedItemId = null,
                activeReadingItemId = resolveActiveReadingId(orderedIds, completedIds, visibleItems)
            )
        }

        val scrolledDown = firstVisibleItemIndex > prevFirstVisibleIndex ||
            (firstVisibleItemIndex == prevFirstVisibleIndex && firstVisibleItemScrollOffset > prevFirstVisibleOffset)
        val previousIndexSnapshot = prevFirstVisibleIndex

        prevFirstVisibleIndex = firstVisibleItemIndex
        prevFirstVisibleOffset = firstVisibleItemScrollOffset

        var newlyCompletedId: String? = null
        val cooldownElapsed = lastCompletionAtMs == 0L || (nowMs - lastCompletionAtMs) >= minCompletionCooldownMs

        // Proteksi anti-fast-scroll: hanya saat scroll ke bawah, tidak dalam masa jeda,
        // dan tidak melewati >1 item belum selesai sekaligus dalam satu kali lompatan scroll.
        if (scrolledDown && cooldownElapsed && orderedIds.isNotEmpty()) {
            val visibleById = visibleItems.associateBy { it.id }
            val topCutoff = viewportStartOffset + topExitTolerancePx

            val uncompletedJustCrossed = orderedIds.indices.filter { idx ->
                val id = orderedIds[idx]
                if (completedIds.contains(id)) return@filter false
                val visible = visibleById[id]
                if (visible != null) {
                    visible.bottomPx <= topCutoff
                } else {
                    idx in previousIndexSnapshot until firstVisibleItemIndex
                }
            }

            if (uncompletedJustCrossed.size == 1) {
                val targetId = orderedIds[uncompletedJustCrossed.first()]
                val seenAt = firstSeenReadableAtMs[targetId]
                val dweltLongEnough = seenAt != null && (nowMs - seenAt) >= minReadDwellMs
                if (dweltLongEnough) {
                    newlyCompletedId = targetId
                    lastCompletionAtMs = nowMs
                }
            }
        }

        val effectiveCompleted = if (newlyCompletedId != null) {
            completedIds + newlyCompletedId
        } else {
            completedIds
        }

        return DzikirScrollEvaluationResult(
            newlyCompletedItemId = newlyCompletedId,
            activeReadingItemId = resolveActiveReadingId(orderedIds, effectiveCompleted, visibleItems)
        )
    }

    private fun recordReadableVisibility(
        completedIds: Set<String>,
        visibleItems: List<DzikirViewportItem>,
        viewportStartOffset: Int,
        viewportEndOffset: Int,
        nowMs: Long
    ) {
        val viewportHeight = (viewportEndOffset - viewportStartOffset).coerceAtLeast(1)
        for (item in visibleItems) {
            if (completedIds.contains(item.id)) continue
            if (firstSeenReadableAtMs.containsKey(item.id)) continue

            val visibleTop = max(item.topPx, viewportStartOffset)
            val visibleBottom = min(item.bottomPx, viewportEndOffset)
            val visibleHeight = (visibleBottom - visibleTop).coerceAtLeast(0)
            val requiredHeight = min(
                (item.heightPx * 0.30f).toInt().coerceAtLeast(1),
                (viewportHeight * 0.30f).toInt().coerceAtLeast(1)
            )
            if (visibleHeight >= requiredHeight) {
                firstSeenReadableAtMs[item.id] = nowMs
            }
        }
    }

    private fun resolveActiveReadingId(
        orderedIds: List<String>,
        completedIds: Set<String>,
        visibleItems: List<DzikirViewportItem>
    ): String? {
        val visibleFirstUnread = visibleItems
            .asSequence()
            .filter { it.id in orderedIds && it.id !in completedIds }
            .minByOrNull { it.index }
            ?.id
        return visibleFirstUnread ?: orderedIds.firstOrNull { it !in completedIds }
    }

    companion object {
        const val DEFAULT_MIN_READ_DWELL_MS = 600L
        const val DEFAULT_MIN_COMPLETION_COOLDOWN_MS = 450L
        const val DEFAULT_TOP_EXIT_TOLERANCE_PX = 16
    }
}
