package com.mingzhiyuzi.awai.widget.debug

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import androidx.core.widget.NestedScrollView

class TouchLoggingNestedScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : NestedScrollView(context, attrs, defStyleAttr) {

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        Log.d(TAG, "外层 dispatch: ${actionName(event)}")
        return super.dispatchTouchEvent(event)
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        val intercepted = super.onInterceptTouchEvent(event)

        Log.d(
            TAG,
            "外层 intercept: ${actionName(event)}, result=$intercepted"
        )

        return intercepted
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = super.onTouchEvent(event)

        Log.d(
            TAG,
            "外层 onTouch: ${actionName(event)}, result=$handled"
        )

        return handled
    }

    private fun actionName(event: MotionEvent): String =
        when(event.actionMasked) {
            MotionEvent.ACTION_DOWN -> "DOWN"
            MotionEvent.ACTION_MOVE -> "MOVE"
            MotionEvent.ACTION_UP -> "UP"
            MotionEvent.ACTION_CANCEL -> "CANCEL"
            else -> event.actionMasked.toString()
        }

    private companion object {
        private const val TAG = "TouchDispatch"
    }

}