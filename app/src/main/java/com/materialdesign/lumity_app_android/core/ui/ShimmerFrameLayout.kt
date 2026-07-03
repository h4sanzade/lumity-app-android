package com.materialdesign.lumity_app_android.core.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.core.graphics.ColorUtils
import com.materialdesign.lumity_app_android.R

/**
 * Draws an animated diagonal highlight sweep over its skeleton-placeholder children.
 *
 * The maintained third-party shimmer libraries (Facebook's `shimmer-android` is archived,
 * Supercharge's `ShimmerLayout` is explicitly marked deprecated) aren't a safe long-term
 * dependency, so this reimplements the effect directly - it's ~60 lines and has no
 * dependency risk.
 */
class ShimmerFrameLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : FrameLayout(context, attrs) {

    private val paint = Paint().apply { isAntiAlias = true }
    private val shaderMatrix = Matrix()
    private var translateAnimator: ValueAnimator? = null
    private var bandWidth = 0f

    init {
        setWillNotDraw(false)
        addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if ((right - left) != (oldRight - oldLeft) && width > 0) {
                rebuildShader()
            }
        }
    }

    private fun rebuildShader() {
        bandWidth = width * BAND_WIDTH_MULTIPLIER
        val highlight = ColorUtils.setAlphaComponent(
            androidx.core.content.ContextCompat.getColor(context, R.color.text_primary),
            SHIMMER_HIGHLIGHT_ALPHA,
        )
        paint.shader = LinearGradient(
            0f,
            0f,
            bandWidth,
            0f,
            intArrayOf(TRANSPARENT, highlight, TRANSPARENT),
            floatArrayOf(0f, GRADIENT_MIDPOINT, 1f),
            Shader.TileMode.CLAMP,
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        translateAnimator = ValueAnimator.ofFloat(-1f, 1f).apply {
            duration = SHIMMER_DURATION_MS
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val shader = paint.shader ?: return@addUpdateListener
                val progress = it.animatedValue as Float
                shaderMatrix.setTranslate(progress * (width + bandWidth), 0f)
                shader.setLocalMatrix(shaderMatrix)
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        translateAnimator?.cancel()
        translateAnimator = null
        super.onDetachedFromWindow()
    }

    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        if (paint.shader == null) return
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }

    private companion object {
        const val TRANSPARENT = 0x00FFFFFF
        const val SHIMMER_HIGHLIGHT_ALPHA = 40
        const val SHIMMER_DURATION_MS = 1400L
        const val BAND_WIDTH_MULTIPLIER = 0.6f
        const val GRADIENT_MIDPOINT = 0.5f
    }
}
