package com.qjh.eyehelp.utils

import android.annotation.SuppressLint
import android.content.Context
import android.os.CountDownTimer
import android.widget.Button
import com.qjh.eyehelp.R

/**
 * 倒计时工具类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class CountDownTimerUtils(
    private val mContext: Context,
    private val mBtn: Button,
    millisInFuture: Long,
    countDownInterval: Long
) : CountDownTimer(millisInFuture, countDownInterval) {

    private var isFirstTime = true // 是否第一次点击按钮

    @SuppressLint("SetTextI18n")
    override fun onTick(millisUntilFinished: Long) {
        if (isFirstTime) {
            isFirstTime = false
            mBtn.isClickable = false // 设置为不可点击
            mBtn.setTextColor(mContext.getColor(R.color.colorPrimaryGreen))
            mBtn.setBackgroundResource(R.drawable.btn_background_unclickable) // 设置按钮为灰色，这时是不能点击的
        }
        mBtn.text =
            (millisUntilFinished / 1000).toString() + mContext.getString(R.string.txt_second) // 设置倒计时时间
    }

    override fun onFinish() {
        isFirstTime = true
        mBtn.isClickable = true // 设置为可点击
        mBtn.setTextColor(mContext.getColor(android.R.color.white))
        mBtn.setBackgroundResource(R.drawable.btn_background) // 还原背景色
        mBtn.text = mContext.getString(R.string.txt_resend)
    }
}