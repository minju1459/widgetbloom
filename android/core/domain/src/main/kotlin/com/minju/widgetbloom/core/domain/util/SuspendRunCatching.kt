package com.minju.widgetbloom.core.domain.util

import kotlin.coroutines.cancellation.CancellationException

/** runCatching과 같지만 코루틴 취소는 삼키지 않고 다시 던진다. */
inline fun <T> suspendRunCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
