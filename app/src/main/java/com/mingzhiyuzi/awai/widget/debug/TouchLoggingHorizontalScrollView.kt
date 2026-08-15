package com.mingzhiyuzi.awai.widget.debug

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.HorizontalScrollView
import kotlin.math.abs

class TouchLoggingHorizontalScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : HorizontalScrollView(context, attrs, defStyleAttr) {

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var downX = 0f
    private var downY = 0f

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        handleParentInterception(event)
        Log.d(TAG, "横向 dispatch: ${actionName(event)}")
        return super.dispatchTouchEvent(event)
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        val intercepted = super.onInterceptTouchEvent(event)

        Log.d(
            TAG,
            "横向 intercept: ${actionName(event)}, result=$intercepted"
        )

        return intercepted
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = super.onTouchEvent(event)

        Log.d(
            TAG,
            "横向 onTouch: ${actionName(event)}, result=$handled"
        )

        return handled
    }

    private fun handleParentInterception(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y

                // 先不让外层抢走，保证横向容器能拿到后续 MOVE 来判断方向。
                parent?.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_MOVE -> {
                val deltaX = abs(event.x - downX)
                val deltaY = abs(event.y - downY)

                if (maxOf(deltaX, deltaY) > touchSlop) {
                    val isHorizontalScroll = deltaX > deltaY

                    parent?.requestDisallowInterceptTouchEvent(
                        isHorizontalScroll
                    )
                }
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
    }

    private fun actionName(event: MotionEvent): String =
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> "DOWN"
            MotionEvent.ACTION_MOVE -> "MOVE"
            MotionEvent.ACTION_UP -> "UP"
            MotionEvent.ACTION_CANCEL -> "CANCEL"
            else -> event.actionMasked.toString()
        }

    private companion object {
        const val TAG = "TouchDispatch"
    }
}