package com.macedonga.visor.kit.server

import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineDispatcher

// What the server needs of the platform it runs on: a lock, the clocks, a dispatcher for blocking writes, and the
// Unicode decomposition that takes accents off letters.

/** A reentrant lock, as a JVM monitor is. */
internal expect class KitLock() {
    fun <T> locked(block: () -> T): T
}

private val start = TimeSource.Monotonic.markNow()

/** A monotonic clock in nanoseconds, for intervals only, as System.nanoTime is. */
internal fun nanoTime(): Long = start.elapsedNow().inWholeNanoseconds

/** Wall-clock time in milliseconds since the epoch. */
internal expect fun currentTimeMillis(): Long

/** Where a write that may block runs. */
internal expect val blocking: CoroutineDispatcher

/** [text] in Unicode's canonical decomposition, NFD: a letter's accents follow it as marks of their own. */
internal expect fun decomposed(text: String): String

/** A map shared between threads, for what the server asks of one. What reads many entries reads a copy. */
internal class SharedMap<K, V> {
    private val lock = KitLock()
    private val map = HashMap<K, V>()

    operator fun get(key: K): V? = lock.locked { map[key] }

    operator fun set(key: K, value: V) {
        lock.locked { map[key] = value }
    }

    fun getOrPut(key: K, make: () -> V): V = lock.locked { map.getOrPut(key, make) }

    fun remove(key: K): V? = lock.locked { map.remove(key) }

    /** Removes [key] only while it still holds [value]. */
    fun remove(key: K, value: V): Boolean = lock.locked { (map[key] == value && key in map).also { if (it) map.remove(key) } }

    fun keys(): Set<K> = lock.locked { map.keys.toSet() }

    fun values(): List<V> = lock.locked { map.values.toList() }

    fun entries(): List<Pair<K, V>> = lock.locked { map.entries.map { it.key to it.value } }

    fun clear() {
        lock.locked { map.clear() }
    }
}

/** A set shared between threads. What reads many members reads a copy. */
internal class SharedSet<T> {
    private val lock = KitLock()
    private val set = HashSet<T>()

    operator fun plusAssign(item: T) {
        lock.locked { set += item }
    }

    operator fun minusAssign(item: T) {
        lock.locked { set -= item }
    }

    fun all(): List<T> = lock.locked { set.toList() }
}
