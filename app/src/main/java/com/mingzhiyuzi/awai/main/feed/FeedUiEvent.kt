package com.mingzhiyuzi.awai.main.feed

/**
 * FeedUiEvent 表示发生了什么；ConsumableEvent 保证事件只消费一次
 */
enum class FeedUiEvent {
    REFRESH_FAILED,
    LOAD_MORE_FAILED,
    SHOWING_CACHED_DATA
}

// out表示允许向上协变
class ConsumableEvent<out T>(
    private val value: T
) {
    private var hasBeenHandled = false

    fun getValueIfNotHandled(): T? {
        if (hasBeenHandled) {
            return null
        }

        hasBeenHandled = true
        return value
    }
}