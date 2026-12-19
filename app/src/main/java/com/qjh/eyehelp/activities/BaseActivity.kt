package com.qjh.eyehelp.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.qjh.eyehelp.collector.ActivityCollector

/**
 * 所有创建的Activity需继承的基类
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
open class BaseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ActivityCollector.addActivity(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        ActivityCollector.removeActivity(this)
    }

    fun getSimpleName(): String = javaClass.simpleName

    fun finishAllActivities() {
        ActivityCollector.finishAll()
        android.os.Process.killProcess(android.os.Process.myPid())
    }
}