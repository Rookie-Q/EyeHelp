package com.qjh.eyehelp.activities

import com.qjh.eyehelp.R
import com.stephentuso.welcome.*

/**
 * 欢迎界面
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MyWelcomeActivity : WelcomeActivity() {

    override fun configuration(): WelcomeConfiguration {
        return WelcomeConfiguration.Builder(this)
            .defaultBackgroundColor(R.color.colorPrimaryGreen)
            .page(
                TitlePage(
                    R.mipmap.ic_eyehelp_logo,
                    getString(R.string.app_name_translatable)
                )
            )
            .page(
                BasicPage(
                    R.drawable.bg_eyehelp_management,
                    getString(R.string.title_basicPage_eyehelpManagement),
                    getString(R.string.description_basicPage_eyehelpManagement)
                )
                    .background(R.color.colorDarkRed)
            )
            .page(
                BasicPage(
                    R.drawable.bg_vision_prevention_and_control,
                    getString(R.string.title_basicPage_visionPreventionAndControl),
                    getString(R.string.description_basicPage_visionPreventionAndControl)
                )
                    .background(R.color.colorDarkerBlue)
            )
            .swipeToDismiss(true)
            .build()
    }
}