package com.mingzhiyuzi.awai.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone
import kotlin.math.max

class FlowTagLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    private val horizontalSpacing =
        8f * resources.displayMetrics.density

    private val verticalSpacing =
        8f * resources.displayMetrics.density

    /**
     * onMeasure() 与 onLayout() 必须使用同一套“放不下就换行”的规则，否则测得的高度和实际摆放会不一致
     * 教的是先写OnMeasure()，再写OnLayout()
     */
    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int
    ) {
        val availableWidth = width - paddingLeft - paddingRight

        var currentLeft = paddingLeft
        var currentTop = paddingTop
        var currentLineHeight = 0
        var hasChildInLine = false

        for (index in 0 until childCount) {
            val child = getChildAt(index)

            if (child.isGone) {
                continue
            }

            val layoutParams = child.layoutParams as MarginLayoutParams

            val occupiedWidth =
                layoutParams.leftMargin +
                        child.measuredWidth +
                        layoutParams.rightMargin

            val occupiedHeight =
                layoutParams.topMargin +
                        child.measuredHeight +
                        layoutParams.bottomMargin

            val widthNeeded = if (hasChildInLine) {
                currentLeft - paddingLeft +
                        horizontalSpacing.toInt() +
                        occupiedWidth
            } else {
                occupiedWidth
            }

            if (hasChildInLine && widthNeeded > availableWidth) {
                currentLeft = paddingLeft
                currentTop += currentLineHeight + verticalSpacing.toInt()
                currentLineHeight = 0
                hasChildInLine = false
            }

            if (hasChildInLine) {
                currentLeft += horizontalSpacing.toInt()
            }

            val childLeft = currentLeft + layoutParams.leftMargin
            val childTop = currentTop + layoutParams.topMargin

            child.layout(
                childLeft,
                childTop,
                childLeft + child.measuredWidth,
                childTop + child.measuredHeight
            )

            currentLeft += occupiedWidth
            currentLineHeight = max(currentLineHeight, occupiedHeight)
            hasChildInLine = true
        }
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

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val availableWidth = when (widthMode) {
            MeasureSpec.UNSPECIFIED -> Int.MAX_VALUE
            else -> widthSize - paddingLeft - paddingRight
        }

        var currentLineWidth = 0
        var currentLineHeight = 0
        var maxLineWidth = 0
        var totalHeight = paddingTop + paddingBottom
        var hasChildInLine = false

        for (index in 0 until childCount) {

            val child = getChildAt(index)

            if(child.isGone) {
                continue
            }

            /**
             * measureChildWithMargins(child, widthSpec, 0, heightSpec, 0)
             * 和 measureChild(child, widthSpec, heightSpec) 的"传入参数"看起来一样，
             * 但前者内部会扣除子 View 的 margin，后者不会。传 0 只是表示"没有预占空间"，
             * 并不是说和 measureChild 等价
             */
            measureChildWithMargins(
                child,
                widthMeasureSpec,
                0,
                heightMeasureSpec,
                0
            )

            val layoutParams = child.layoutParams as MarginLayoutParams

            val childWidth =
                child.measuredWidth + layoutParams.leftMargin + layoutParams.rightMargin

            val childHeight =
                child.measuredHeight + layoutParams.topMargin + layoutParams.bottomMargin

            val widthNeeded = if (hasChildInLine) {
                currentLineWidth + horizontalSpacing.toInt() + childWidth
            } else {
                childWidth
            }

            if (hasChildInLine && widthNeeded > availableWidth) {
                maxLineWidth = max(maxLineWidth, currentLineWidth)
                totalHeight += currentLineHeight + verticalSpacing.toInt()

                currentLineWidth = childWidth
                currentLineHeight = childHeight
            } else {
                currentLineWidth = widthNeeded
                currentLineHeight = max(currentLineHeight, childHeight)
            }

            hasChildInLine = true

        }

        if (hasChildInLine) {
            maxLineWidth = max(maxLineWidth, currentLineWidth)
            totalHeight += currentLineHeight
        }

        val desiredWidth = maxLineWidth + paddingLeft + paddingRight

        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(totalHeight, heightMeasureSpec)
        )

    }

    override fun generateDefaultLayoutParams(): MarginLayoutParams {
        return MarginLayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT
        )
    }

    override fun generateLayoutParams(attrs: AttributeSet): LayoutParams {
        return MarginLayoutParams(context, attrs)
    }

    override fun generateLayoutParams(p: LayoutParams): LayoutParams {
        return MarginLayoutParams(p)
    }

    override fun checkLayoutParams(p: LayoutParams): Boolean {
        return p is MarginLayoutParams
    }

}