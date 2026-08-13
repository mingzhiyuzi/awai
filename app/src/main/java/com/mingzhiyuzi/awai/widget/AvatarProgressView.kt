package com.mingzhiyuzi.awai.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Parcelable
import android.util.AttributeSet
import android.view.View
import com.mingzhiyuzi.awai.R

class AvatarProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var avatarProgress = 0f
    private var progressColor = Color.MAGENTA
    // 抗锯齿（Anti-Alias）
    private var progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val trackColor = Color.GREEN
    private val strokeWidth = 8f * resources.displayMetrics.density

    private val defaultSizePx = 96f * resources.displayMetrics.density

    private var avatarContentDescription: String? = null

    // 画头像占位圆
    private val avatarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        style = Paint.Style.FILL
    }

    init {
        context.obtainStyledAttributes(
            attrs,
            R.styleable.AvatarProgressView,
            defStyleAttr,
            0
        ).apply {
            try {
                avatarProgress = getFloat(R.styleable.AvatarProgressView_avatarProgress, 0f)
                progressColor = getColor(R.styleable.AvatarProgressView_progressColor, progressColor)
                avatarContentDescription = getString(R.styleable.AvatarProgressView_avatarContentDescription)
                contentDescription = avatarContentDescription
            } finally {
                /**
                 * 归还 TypedArray 的临时对象给 Android 内部对象池复用。
                 * obtainStyledAttributes()
                 * → Android 分配/借出 TypedArray，供你读取 XML 属性
                 * → getFloat / getColor
                 * → recycle()
                 * → 归还给系统，下次别的 View 可以复用
                 */
                recycle()
            }
        }
    }

    // region InstanceState
    override fun onSaveInstanceState(): Parcelable {
        return Bundle().apply {
            putParcelable("super_state", super.onSaveInstanceState())
            putFloat("avatarProgress", avatarProgress)
        }
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if(state !is Bundle) {
            super.onRestoreInstanceState(state)
            return
        }

        avatarProgress = state.getFloat(
            "avatarProgress",
            avatarProgress
        )

        super.onRestoreInstanceState(
            state.getParcelable("super_state")
        )

    }
    // endregion

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {

        val defaultSize = defaultSizePx.toInt()

        /**
         * 在“控件希望 96dp”与“父布局的限制”之间决定最终可用尺寸
         */
        val measureWidth = resolveSize(defaultSize, widthMeasureSpec)
        val measureHeight = resolveSize(defaultSize, heightMeasureSpec)

        // 强制控件最终保持正方形，圆不会被拉成椭圆
        val finalSize = minOf(measureWidth, measureHeight)

        // 把测量结果正式告诉父布局
        setMeasuredDimension(finalSize, finalSize)

    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        // 因为线宽的一半会向圆外侧延伸；减去 strokeWidth / 2f 后，圆环不会被 View 边缘裁切。
        val radius = (minOf(width, height) - strokeWidth) / 2f

        progressPaint.style = Paint.Style.STROKE
        progressPaint.strokeWidth = strokeWidth
        // 让线条的端点变成圆形
        progressPaint.strokeCap = Paint.Cap.ROUND
        progressPaint.color = trackColor

        val avatarRadius = radius - strokeWidth

        // 头像占位圆
        canvas.drawCircle(centerX, centerY, avatarRadius, avatarPaint)

        // 底环
        canvas.drawCircle(centerX, centerY, radius, progressPaint)

        progressPaint.color = progressColor

        // 彩色进度弧
        canvas.drawArc(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius,
            -90f,
            /**
             * sweepAngle（扫过角度）
             * 将进度值（0~1）限制在有效范围内，然后乘以 360°，得到对应的圆弧角度。
             */
            avatarProgress.coerceIn(0f, 1f) * 360f,
            false,
            progressPaint
        )

    }

     fun setAvatarProgress(progress: Float) {
         val newProgress = progress.coerceIn(0f, 1f)

         if (avatarProgress == newProgress) {
             return
         }

         avatarProgress = newProgress
         invalidate()
    }

    fun setProgressColor(color: Int) {
        if (progressColor == color) {
            return
        }
        progressColor = color
        invalidate()
    }

    fun getAvatarProgress(): Float {
        return avatarProgress
    }

}