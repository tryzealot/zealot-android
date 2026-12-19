package im.ews.zealot.internal

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import android.view.animation.LinearInterpolator

/** An open arc stays distinguishable even when the system disables motion. */
@SuppressLint("ViewConstructor") // Built by BannerContent with the resolved prompt color.
internal class UpdateSpinner(context: Context, color: Int) : View(context) {
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = resources.displayMetrics.density * 2.5f
    }
    private var spin: ObjectAnimator? = null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onDraw(canvas: Canvas) {
        val inset = stroke.strokeWidth / 2f
        canvas.drawArc(inset, inset, width - inset, height - inset, -90f, 260f, false, stroke)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateMotion()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        updateMotion()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        updateMotion(visibility)
    }

    override fun onDetachedFromWindow() {
        stopMotion()
        super.onDetachedFromWindow()
    }

    private fun updateMotion(windowState: Int = windowVisibility) {
        if (!isAttachedToWindow || !isShown || windowState != VISIBLE || !motionEnabled()) {
            stopMotion()
        } else if (spin == null) {
            spin = ObjectAnimator.ofFloat(this, ROTATION, 0f, 360f).apply {
                duration = 900L
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                start()
            }
        }
    }

    private fun stopMotion() {
        spin?.cancel()
        spin = null
    }
}
