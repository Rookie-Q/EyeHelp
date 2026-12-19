package com.qjh.eyehelp.view

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.qjh.eyehelp.R

/**
 * 自定义cardView前的titleView
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class CardTitleView(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {

    // region Attributes
    private val mLy: LinearLayout   // 整个布局
    private val mVVerticalBar: View // 左竖线
    private val mTvTitle: TextView  // 标题
    private val mBtnMore: TextView  // “更多”按钮，默认看不见
    private val mVUnderline: View   // 下划线
    // endregion

    // region Functions
    init {
        LayoutInflater.from(context).inflate(R.layout.view_card_title, this)
        mLy = findViewById(R.id.ly_cardTitle)
        mVVerticalBar = findViewById(R.id.v_cardTitle_verticalBar)
        mTvTitle = findViewById(R.id.tv_cardTitle_title)
        mBtnMore = findViewById(R.id.btn_cardTitle_more)
        mVUnderline = findViewById(R.id.v_cardTitle_underline)
    }

    override fun setBackgroundColor(color: Int) {
        mLy.setBackgroundColor(color)
    }

    fun setTitle(title: String) {
        mTvTitle.text = title
    }

    fun setTextColor(color: Int) {
        mTvTitle.setTextColor(color)
    }

    fun setTextBold(isBold: Boolean) {
        mTvTitle.typeface =
            if (isBold)
                Typeface.DEFAULT_BOLD
            else
                Typeface.DEFAULT
    }

    fun showMoreBtn() {
        mBtnMore.visibility = View.VISIBLE
    }

    fun setOnClickListener2MoreBtn(l: OnClickListener?) {
        mBtnMore.setOnClickListener(l)
    }

    fun setVerticalBarColor(color: Int) {
        mVVerticalBar.setBackgroundColor(color)
    }

    fun setVerticalBarMarginStart(startMarginDp: Float) {
        val layoutParams = mVVerticalBar.layoutParams as MarginLayoutParams
        val startMarginPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            startMarginDp,
            context.resources.displayMetrics
        ).toInt()
        layoutParams.setMargins(
            startMarginPx,
            layoutParams.topMargin,
            layoutParams.marginEnd,
            layoutParams.bottomMargin
        )
        mVVerticalBar.requestLayout()
    }

    fun setUnderlineColor(color: Int) {
        mVUnderline.setBackgroundColor(color)
    }
    // endregion
}