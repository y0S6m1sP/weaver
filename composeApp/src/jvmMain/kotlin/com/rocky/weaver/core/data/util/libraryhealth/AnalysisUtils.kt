package com.rocky.weaver.core.data.util.libraryhealth

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Suppress("DeferredResultUnused")
suspend fun <K, V> cachedAsync(
    mutex: Mutex,
    pending: MutableMap<K, Deferred<V>>,
    cache: MutableMap<K, V>,
    key: K,
    loader: suspend () -> V
): V = coroutineScope {
    val scope = this
    var hitCache = false
    val deferred = mutex.withLock {
        if (key in cache) { hitCache = true; null }
        else pending.getOrPut(key) { scope.async { loader() } }
    }
    if (hitCache) return@coroutineScope cache.getValue(key)
    val value = deferred!!.await()
    mutex.withLock {
        if (key !in cache) cache[key] = value
        pending.remove(key)
        Unit
    }
    value
}

@Suppress("DeferredResultUnused")
suspend fun <K, V> cachedNullableAsync(
    mutex: Mutex,
    pending: MutableMap<K, Deferred<V?>>,
    cache: MutableMap<K, V?>,
    key: K,
    loader: suspend () -> V?
): V? = coroutineScope {
    val scope = this
    var hitCache = false
    val deferred = mutex.withLock {
        if (cache.containsKey(key)) { hitCache = true; null }
        else pending.getOrPut(key) { scope.async { loader() } }
    }
    if (hitCache) return@coroutineScope cache[key]
    val value = deferred!!.await()
    mutex.withLock {
        if (!cache.containsKey(key)) cache[key] = value
        pending.remove(key)
        Unit
    }
    value
}

