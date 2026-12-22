package com.macedonga.visor.kit.server

import java.text.Normalizer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal actual class KitLock actual constructor() {
    actual fun <T> locked(block: () -> T): T = synchronized(this, block)
}

internal actual fun currentTimeMillis(): Long = System.currentTimeMillis()

internal actual val blocking: CoroutineDispatcher get() = Dispatchers.IO

internal actual fun decomposed(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
