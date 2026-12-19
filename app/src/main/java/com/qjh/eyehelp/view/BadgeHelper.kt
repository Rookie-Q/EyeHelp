package com.qjh.eyehelp.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.IntDef
import com.qjh.eyehelp.utils.LogUtils
import kotlin.math.roundToInt

/**
 * 小红点
 * 支持“重叠目标模式”和“放目标右上角但不重叠的模式两种模式”通过setOverlap设置，默认为false=不重叠
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class BadgeHelper(context: Context) : View(context) {

    // region Attributes
    companion object {
        private const val TAG = "BadgeHelper"
    }

    private var density: Float = 0f
    private lateinit var mTextPaint: Paint
    private lateinit var mBackgroundPaint: Paint
    private var text = "0"
    private var number: Int = 0

    @Type
    private var type = Type.TYPE_POINT
    private var isOverlap: Boolean = false
    private val rect = RectF()
    private var badgeColor = -0x2ccde5 // 默认的小红点颜色
    private var textColor = -0x1
    private var textSize: Float = 0f
    private var w: Int = 0
    private var h: Int = 0
    private var isSetup: Boolean = false
    private var mIgnoreTargetPadding: Boolean = false
    private var isCenterVertical: Boolean = false
    private var leftMargin: Int = 0
    private var topMargin: Int = 0
    private var rightMargin: Int = 0
    private var bottomMargin: Int = 0

    @IntDef(
        Type.TYPE_POINT,
        Type.TYPE_TEXT
    )
    @kotlin.annotation.Retention(AnnotationRetention.SOURCE)
    annotation class Type {
        companion object {
            const val TYPE_POINT = 0
            const val TYPE_TEXT = 1
        }
    }
    // endregion

    // region Functions
    private fun init(@Type type: Int, isOverlap: Boolean) {
        this.type = type
        this.isOverlap = isOverlap
        density = resources.displayMetrics.density

        when (type) {
            Type.TYPE_POINT -> {
                mBackgroundPaint = Paint()
                mBackgroundPaint.style = Paint.Style.FILL
                mBackgroundPaint.flags = Paint.ANTI_ALIAS_FLAG
                mBackgroundPaint.color = badgeColor

                // 计算小红点无文本情况下的小红点大小, 按屏幕像素计算, 若有更合理的计算方式则修改此处
                h = (density * 7f).roundToInt()
                w = h
            }
            Type.TYPE_TEXT -> {
                mBackgroundPaint = Paint()
                mBackgroundPaint.style = Paint.Style.FILL
                mBackgroundPaint.flags = Paint.ANTI_ALIAS_FLAG
                mBackgroundPaint.color = badgeColor

                mTextPaint = Paint()
                mTextPaint.style = Paint.Style.FILL
                mTextPaint.flags = Paint.ANTI_ALIAS_FLAG
                mTextPaint.color = textColor // 文本颜色
                if (textSize == 0f) {
                    // 文本大小按屏幕像素计算, 没写死是为了适配各种屏幕, 若有更合理的计算方式则修改此处
                    mTextPaint.textSize = density * 10
                } else {
                    mTextPaint.textSize = textSize // 使用自定义大小
                }

                // 计算小红点有文本情况下的小红点大小,  按文本宽高计算, 若有更合理的计算方式则修改此处
                val textWidth = getTextWidth("99", mTextPaint)
                h = (textWidth * 1.4f).roundToInt()
                w = h // 让背景比文本大一点
            }
        }
    }

    /**
     * 设置重叠模式, 默认是false(不重叠)
     * @param isOverlap             是否把小红点重叠到目标View之上
     * @param isIgnoreTargetPadding 是否忽略目标View的padding
     */
    fun setBadgeOverlap(isOverlap: Boolean, isIgnoreTargetPadding: Boolean = false): BadgeHelper {
        this.isOverlap = isOverlap
        this.mIgnoreTargetPadding = isIgnoreTargetPadding
        if (!isOverlap && isIgnoreTargetPadding) {
            LogUtils.w(TAG, "警告: 只有重叠模式isOverlap=true时,设置mIgnoreTargetPadding才有意义")
        }
        return this
    }

    /**
     * 设置小红点类型
     * @param type
     */
    fun setBadgeType(@Type type: Int): BadgeHelper {
        this.type = type
        return this
    }

    /**
     * 是否显示
     * @param enable
     */
    fun setBadgeEnable(enable: Boolean) {
        visibility = if (enable) VISIBLE else INVISIBLE
    }

    /**
     * 绑定小红点到目标View的右上角
     * @param target
     */
    fun bindToTargetView(target: View) {
        init(type, isOverlap)

        if (parent != null) {
            (parent as ViewGroup).removeView(this)
        }

        if (target.parent is ViewGroup) {
            val parent = target.parent as ViewGroup
            val groupIndex = parent.indexOfChild(target)
            parent.removeView(target)
            if (isOverlap) {
                // [小红点与目标View重叠] 模式
                val badgeContainer = LinearLayout(context)
                val targetLayoutParams = target.layoutParams
                badgeContainer.layoutParams = targetLayoutParams

                target.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )

                parent.addView(badgeContainer, groupIndex, targetLayoutParams)
                badgeContainer.addView(target)
                badgeContainer.addView(this)

                val layoutParams = layoutParams as LinearLayout.LayoutParams
                layoutParams.gravity = if (isCenterVertical) {
                    Gravity.CENTER_VERTICAL
                } else {
                    Gravity.END or Gravity.TOP
                }
                if (mIgnoreTargetPadding) {
                    layoutParams.rightMargin = target.paddingRight - w
                    layoutParams.topMargin = target.paddingTop - h / 2
                }

                setLayoutParams(layoutParams)
            } else {
                // [小红点放右侧] 模式
                val badgeContainer = LinearLayout(context)
                badgeContainer.orientation = LinearLayout.HORIZONTAL
                val targetLayoutParams = target.layoutParams
                badgeContainer.layoutParams = targetLayoutParams

                val len = h
                target.layoutParams = ViewGroup.LayoutParams(len, len)

                parent.addView(badgeContainer, groupIndex, targetLayoutParams)
                badgeContainer.addView(target)
                badgeContainer.addView(this)

                if (isCenterVertical) {
                    badgeContainer.gravity = Gravity.CENTER_VERTICAL
                }
            }
            val hasSetMargin =
                leftMargin > 0 || topMargin > 0 || rightMargin > 0 || bottomMargin > 0
            if (hasSetMargin && layoutParams is ViewGroup.MarginLayoutParams) {
                val p = layoutParams as ViewGroup.MarginLayoutParams
                p.setMargins(leftMargin, topMargin, rightMargin, bottomMargin)
                layoutParams = p
            }
            isSetup = true
        } else checkNotNull(target.parent) { "目标View不能没有父布局!" }

        visibility = if (number == 0) INVISIBLE else VISIBLE
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (w > 0 && h > 0) {
            setMeasuredDimension(w, h)
        } else {
            throw IllegalStateException("如果你自定义了小红点的宽高,就不能设置其宽高小于0 ,否则请不要设置!")
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 画一个圆形和文字
        rect.left = 0f
        rect.top = 0f
        rect.right = width.toFloat()
        rect.bottom = height.toFloat()
        canvas.drawRoundRect(rect, (width / 2).toFloat(), (width / 2).toFloat(), mBackgroundPaint)

        if (type == Type.TYPE_TEXT) {
            val textWidth = getTextWidth(text, mTextPaint)
            val textHeight = getTextHeight(text, mTextPaint)
            canvas.drawText(
                text,
                width / 2 - textWidth / 2,
                height / 2 + textHeight / 2,
                mTextPaint
            )
        }
    }

    private fun getTextWidth(text: String, p: Paint) = p.measureText(text, 0, text.length)

    private fun getTextHeight(text: String, p: Paint): Float {
        val rect = Rect()
        p.getTextBounds(text, 0, text.length, rect)
        return rect.height().toFloat()
    }
    // endregion
}