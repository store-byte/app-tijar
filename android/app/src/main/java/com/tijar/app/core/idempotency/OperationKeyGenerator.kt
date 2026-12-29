package com.tijar.app.core.idempotency

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks in-flight client operation keys to prevent duplicate financial submissions
 * when a user double-taps or retries after a slow network response.
 *
 * Note: Server-side idempotency columns/constraints will be verified once the
 * actual Supabase schema export is audited.
 */
class OperationKeyGenerator {
    private val inFlightKeys = ConcurrentHashMap.newKeySet<String>()

    fun newKey(operationPrefix: String): String = "${operationPrefix}_${UUID.randomUUID()}"

    fun tryAcquire(key: String): Boolean = inFlightKeys.add(key)

    fun release(key: String) {
        inFlightKeys.remove(key)
    }
}
