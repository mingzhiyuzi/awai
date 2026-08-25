package com.mingzhiyuzi.awai.widget

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.widget.AppCompatImageView
import com.bumptech.glide.Glide
import com.mingzhiyuzi.awai.R

/**
 * 九宫格 ViewGroup
 * 2张：2列
 * 3张：3列
 * 4张：2列
 * 5~9张：3列
 */
class NineGridLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    companion object {
        private const val MAX_IMAGE_COUNT = 9
    }

    // spacingPx：图片之间的 4dp 间距
    private val spacingPx: Int = (4 * resources.displayMetrics.density).toInt()
    // 单张图片的最大边长
    private var cellSizePx: Int = 0
    // 当前布局的列数
    private var columnCount: Int = 0

    private var onImageClickListener: ((Int) -> Unit)? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val displayCount = childCount.coerceIn(0, MAX_IMAGE_COUNT)

        columnCount = calculateColumnCount(displayCount)

        // 获取总宽度
        val measuredWidth =
            MeasureSpec.getSize(widthMeasureSpec)
        // 获取可利用宽度
        val availableWidth = measuredWidth - paddingLeft - paddingRight
        // 获取总间距
        val horizontalSpacing = (columnCount - 1) * spacingPx
        // 剩下所有View内容占得总共宽度availableCellsWidth = availableWidth - horizontalSpacing
        val availableCellsWidth =
            (availableWidth - horizontalSpacing).coerceAtLeast(0)
        // 所以 每一个图片的宽度 = availableCellsWidth/columnCount
        cellSizePx = if(displayCount == 0) {
            0
        }else {
            availableCellsWidth/columnCount
        }

        // 父布局告诉子布局，每个图片的宽度高度为 cellSizePx，EXACTLY指“你必须这么大！”
        val childMeasureSpec = MeasureSpec.makeMeasureSpec(cellSizePx, MeasureSpec.EXACTLY)

        for (index in 0 until displayCount) {
            val child = getChildAt(index)

            child.measure(
                childMeasureSpec,
                childMeasureSpec
            )
        }

        // NineGridLayout 根据图片行数，最终应该有多高。
        val rowCount = if (displayCount == 0) {
            0
        } else {
            (displayCount + columnCount - 1) / columnCount
        }

        val verticalSpacing =
            (rowCount - 1).coerceAtLeast(0) * spacingPx

        // 计算最终高度
        // 图片高度 + 垂直间距 + 上下内边距
        val desiredHeight = cellSizePx * rowCount + verticalSpacing + paddingTop + paddingBottom

        /**
         * 拿着你的“心愿”（desiredHeight）去问父布局“我能长这么高吗？”，
         * 然后父布局根据规则（heightMeasureSpec）给你一个最终“批准”的高度。
         */
        val measuredHeight = resolveSize(
            desiredHeight,
            heightMeasureSpec
        )

        /**
         * setMeasuredDimension(measuredWidth, measuredHeight) 负责保存最终的测量结果。
         * 调用它之后，系统才知道这个视图应该占多大地方，
         * 后续的布局（onLayout）和绘制（onDraw）阶段都会基于这个结果进行。
         */
        setMeasuredDimension(measuredWidth, measuredHeight)

    }

    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int
    ) {
        // 下一步实现子 View 位置
        val displayCount = childCount.coerceAtMost(MAX_IMAGE_COUNT)
        for (index in 0 until displayCount) {
            val child = getChildAt(index)

            val column = index % columnCount
            val row = index / columnCount

            val childLeft = paddingLeft + (cellSizePx + spacingPx) * column
            val childTop = paddingTop + (cellSizePx + spacingPx) * row
            val childRight = childLeft + cellSizePx
            val childBottom = childTop + cellSizePx

            child.layout(
                childLeft,
                childTop,
                childRight,
                childBottom
            )

        }
    }

    override fun generateDefaultLayoutParams(): LayoutParams {
        return LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        )
    }

    /**
     * 这里创建的是普通子 View，不设置具体宽高，因为 onMeasure() 会将它测量成cellSizePx × cellSizePx
     */
    private fun createImageView(): AppCompatImageView {
        return AppCompatImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP

            setOnClickListener { view ->
                val imageIndex = this@NineGridLayout.indexOfChild(view)

                if (imageIndex != -1) {
                    onImageClickListener?.invoke(imageIndex)
                }
            }
        }
    }

    /**
     * 原来显示 4 张，现在显示 9 张
     * → 再创建 5 个 ImageView
     *
     * 原来显示 9 张，现在显示 4 张
     * → 清理并删除后 5 个 ImageView
     *
     * 如果不删除多余子 View，9 图 Item 被复用给 4 图 Item 时，会残留 5 张旧图片。
     *
     * 至于为什么会调用 Glide.with(imageView).clear(imageView)
     * 不 clear：
     * 不一定形成永久泄漏，
     * 但可能造成无效请求、资源延迟释放和长生命周期内存堆积。
     *
     * 主动 clear：
     * 立即取消无效请求，
     * 更快释放图片资源，
     * 避免图片错位和潜在内存问题。
     */
    private fun updateChildCount(targetCount: Int): Boolean {
        var childCountChanged = false

        while (childCount < targetCount) {
            addView(createImageView())
            childCountChanged = true
        }

        while (childCount > targetCount) {
            val lastIndex = childCount - 1
            val imageView = getChildAt(lastIndex)

            Glide.with(imageView).clear(imageView)
            removeViewAt(lastIndex)
            childCountChanged = true
        }

        return childCountChanged
    }

    // 对外提供设置图片方法
    fun setImageUrls(
        imageUrls: List<String>
    ) {
        val displayUrls = imageUrls.take(MAX_IMAGE_COUNT)

        // 先保证view数量和图片数量一致
        val childCountChanged = updateChildCount(displayUrls.size)

        // 再设置图片
        for (index in 0 until displayUrls.size) {
            val imageView = getChildAt(index) as AppCompatImageView
            Glide.with(imageView)
                .load(displayUrls[index])
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .centerCrop()
                .into(imageView)

            imageView.contentDescription =
                context.getString(
                    R.string.post_image_position,
                    index + 1
                )

        }


        // 子 View 数量变化可能影响尺寸与位置，需要重新测量和布局
        if (childCountChanged) {
            requestLayout()
        }

    }

    fun setOnImageClickListener(
        listener: ((Int) -> Unit)?
    ) {
        onImageClickListener = listener
    }

    /**
     * 虽然九宫格 Item 通常不会收到 0 或 1 张图片，但自定义 View 自己仍应该避免除零崩溃
     */
    private fun calculateColumnCount(imageCount: Int): Int {

        return when (imageCount) {
            in 0..1 ->  1
            2 ->  2
            3 -> 3
            4 -> 2
            else -> 3
        }

    }
}