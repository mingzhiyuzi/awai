package com.mingzhiyuzi.awai.widget

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup

class FlowTagLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private val horizontalSpacing =
        8f * resources.displayMetrics.density

    private val verticalSpacing =
        8f * resources.displayMetrics.density

    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int
    ) {

    }

    /**
     * 为什么不能等到 onLayout() 才第一次测 child：
     * onMeasure
     * → 父布局需要先知道 FlowTagLayout 多大
     * → FlowTagLayout 要先知道每个标签多大，才能计算自己需要几行、多高
     * → 所以必须先 measure child
     *
     * onLayout
     * → 父布局已经确定了 FlowTagLayout 的最终宽高
     * → 此时只根据已测得的 child 尺寸摆放位置
     */
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {

        var maxChildWidth = 0
        var totalChildHeight = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            measureChild(child, widthMeasureSpec, heightMeasureSpec)

            // 记录最大宽度
            maxChildWidth = maxOf(maxChildWidth, child.measuredWidth)

            // 记录总高度
            totalChildHeight += child.measuredHeight

        }

        setMeasuredDimension(
            resolveSize(
                maxChildWidth + paddingLeft + paddingRight,
                widthMeasureSpec
            ),
            resolveSize(
                totalChildHeight + paddingTop + paddingBottom,
                heightMeasureSpec
            )
        )

    }
}