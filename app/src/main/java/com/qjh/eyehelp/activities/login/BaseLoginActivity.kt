package com.qjh.eyehelp.activities.login

import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import com.qjh.eyehelp.R

/**
 * 处理登录界面文本框状态的Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
object BaseLoginActivity {

    // region Attributes
    // 文本框输入内容类型(edtTxtType)
    const val PHONE_NUMBER = 1      // 手机号
    const val CAPTCHA = 2           // 验证码
    // endregion

    // region Functions
    /**
     * 返回代表选中状态的资源id
     */
    private fun getResIdSelected(edtTxtType: Int) = when (edtTxtType) {
        PHONE_NUMBER -> R.drawable.bg_phone_number_selected
        CAPTCHA -> R.drawable.bg_captcha_selected
        else -> R.drawable.bg_error_selected
    }

    /**
     * 返回代表未选中状态的资源id
     */
    private fun getResIdUnselected(edtTxtType: Int) = when (edtTxtType) {
        PHONE_NUMBER -> R.drawable.bg_phone_number
        CAPTCHA -> R.drawable.bg_captcha
        else -> R.drawable.bg_error
    }

    // region Layout Event
    /**
     * 自定义EditText控件事件
     * @param edtTxt            要绑定的editText
     * @param edtTxtType        editText的类型，见Attributes
     * @param iv                与editText绑定的imageView
     * @param clearBtn          与editText绑定的clearBtn
     */
    fun edtTxtEvent(
        edtTxt: EditText,
        edtTxtType: Int,
        iv: ImageView,
        clearBtn: Button
    ) {
        // region EditText Event
        edtTxt.onFocusChangeListener =
            View.OnFocusChangeListener { _, hasFocus ->
                // 设置焦点事件
                if (hasFocus) {
                    // 获得焦点
                    iv.setImageResource(getResIdSelected(edtTxtType)) // 设置图片为选中图片
                    if (edtTxt.text.isNotEmpty()) {
                        clearBtn.visibility = Button.VISIBLE // 如果获得焦点时已有文本（之前输入的），则显示“清空”按钮
                    }
                } else {
                    // 失去焦点
                    iv.setImageResource(getResIdUnselected(edtTxtType)) // 设置图片为未选中图片
                    if (clearBtn.visibility == Button.VISIBLE) {
                        clearBtn.visibility = Button.INVISIBLE // 如果“清空”按钮可见，则隐藏“清空”按钮
                    }
                }
            }

        edtTxt.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}

            override fun afterTextChanged(s: Editable) {
                // 文字改变之后，如果有输入，显示“清空”按钮btn_clear
                if (edtTxt.text.isNotEmpty() && clearBtn.visibility == Button.INVISIBLE) {
                    clearBtn.visibility = Button.VISIBLE // 显示“清空”按钮
                }
            }
        })
        // endregion

        // mBtnClear
        clearBtn.setOnClickListener {
            edtTxt.text.clear() // 清空edtTxt的内容
            clearBtn.visibility = Button.INVISIBLE // 清空后隐藏“清空”按钮
        }
    }
    // endregion
    // endregion
}
