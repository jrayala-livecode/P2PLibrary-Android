package io.github.jrayala_livecode.p2plibrary.playback

import androidx.media3.common.C
import androidx.media3.exoplayer.source.ShuffleOrder
import kotlin.random.Random

/**
 * A shuffle order where "play next" really plays next. Playlist positions mean nothing while
 * shuffled, so inserting at [PLAY_NEXT] means "after the song that is playing" and anything
 * else goes last.
 */
class PlayOrder(private val order: IntArray, private val current: () -> Int) : ShuffleOrder {
    private val position = IntArray(order.size).also { positions ->
        order.forEachIndexed { at, index -> positions[index] = at }
    }

    override fun getLength() = order.size
    override fun getNextIndex(index: Int) = order.getOrElse(position[index] + 1) { C.INDEX_UNSET }
    override fun getPreviousIndex(index: Int) = order.getOrElse(position[index] - 1) { C.INDEX_UNSET }
    override fun getLastIndex() = order.lastOrNull() ?: C.INDEX_UNSET
    override fun getFirstIndex() = order.firstOrNull() ?: C.INDEX_UNSET

    override fun cloneAndInsert(insertionIndex: Int, insertionCount: Int): ShuffleOrder {
        val playing = current()
        val at = if (insertionIndex == PLAY_NEXT && playing in order.indices) position[playing] + 1 else order.size
        val shifted = order.map { if (it >= insertionIndex) it + insertionCount else it }.toMutableList()
        shifted.addAll(at, (insertionIndex until insertionIndex + insertionCount).toList())
        return PlayOrder(shifted.toIntArray(), current)
    }

    override fun cloneAndRemove(indexFrom: Int, indexToExclusive: Int): ShuffleOrder {
        val count = indexToExclusive - indexFrom
        val kept = order.filter { it !in indexFrom until indexToExclusive }
            .map { if (it >= indexToExclusive) it - count else it }
        return PlayOrder(kept.toIntArray(), current)
    }

    override fun cloneAndClear(): ShuffleOrder = PlayOrder(IntArray(0), current)

    companion object {
        const val PLAY_NEXT = 0

        /** The playing song stays first and the rest follows in random order. */
        fun startingAt(current: () -> Int, size: Int, random: Random = Random.Default): PlayOrder {
            val first = current()
            val rest = (0 until size).filter { it != first }.shuffled(random)
            return PlayOrder((listOf(first).filter { it < size } + rest).toIntArray(), current)
        }
    }
}
