package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.adapter.ClockInTaskAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.ClockInTask
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView

/**
 * 护眼打卡Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ClockInActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mCtv: CardTitleView
    private lateinit var mRvMyTask: RecyclerView
    private lateinit var mBtnAddTask: Button
    private val clockInTaskList = ArrayList<ClockInTask>()
    private lateinit var mAdapter: ClockInTaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clock_in)

        // mTbv
        mTbv = findViewById(R.id.tbv_clockIn)
        mTbv.setTitle(getString(R.string.txt_eyeHelpClockIn)) // 设置标题为“护眼打卡”

        // mCtv
        mCtv = findViewById(R.id.ctv_clockIn)
        mCtv.setTitle(getString(R.string.txt_myClockInTask))
//        mCtv.setBackgroundColor(getColor(R.color.colorLightGreen))
//        mCtv.setVerticalBarColor(getColor(R.color.colorPrimaryGreen))
//        mCtv.setTextColor(getColor(android.R.color.white))
//        mCtv.setUnderlineColor(getColor(android.R.color.transparent))

        // mRvMyTask
        initClockInTask() // 初始化打卡任务数据
        val layoutManager = LinearLayoutManager(this)
        mRvMyTask = findViewById(R.id.rv_myClockInTask)
        mRvMyTask.layoutManager = layoutManager
        val adapter = ClockInTaskAdapter(this, null, clockInTaskList)
        mAdapter = adapter
        mRvMyTask.adapter = adapter

        // mBtnAddTask
        var count = 0
        val myApplication = applicationContext as MyApplication
        mBtnAddTask = findViewById(R.id.btn_addClockInTask)
        mBtnAddTask.setOnClickListener {
            // 添加打卡任务
            if (count == 0) {
                myApplication.setFirstLoad(true)
                count = 1
            } else {
                myApplication.setFirstLoad(false)
            }
            val intent = Intent(this, AddClockInTaskActivity::class.java)
            startActivityForResult(intent, MyApplication.ADD_TASK)
        }


        if (myApplication.getTestState(this)) {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_tips))
                setMessage("您当前的视力影响因素等级为：${myApplication.getTestLevel(this@ClockInActivity)}，是否更改？")
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_yes)) { _, _ ->
                    val intent = Intent(
                        this@ClockInActivity,
                        HealthSelfAssessmentActivity::class.java
                    )
                    startActivity(intent)
                    finish()
                }
                setNegativeButton(getString(R.string.txt_no)) { _, _ -> }
                show()
            }
        } else {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_tips))
                setMessage("请先完成健康自评")
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                    val intent = Intent(
                        this@ClockInActivity,
                        HealthSelfAssessmentActivity::class.java
                    )
                    startActivity(intent)
                    finish() // 退出当前页面
                }
                setNegativeButton(getString(R.string.txt_close)) { _, _ ->
                    finish() // 退出当前页面
                }
                show()
            }
        }
    }

    private fun initClockInTask() {
        clockInTaskList.add(
            ClockInTask(
                getString(R.string.clockInTask_name1),
                getString(R.string.clockInTask_abstract1),
                getString(R.string.clockInTask_state_notClockedIn)
            )
        )
        clockInTaskList.add(
            ClockInTask(
                getString(R.string.clockInTask_name2),
                getString(R.string.clockInTask_abstract2),
                getString(R.string.clockInTask_state_notClockedIn)
            )
        )
        clockInTaskList.add(
            ClockInTask(
                getString(R.string.clockInTask_name3),
                getString(R.string.clockInTask_abstract3),
                getString(R.string.clockInTask_state_clockedIn)
            )
        )
    }

    fun startClockInTaskDetailsActivity() {
        val intent = Intent(this, ClockInTaskDetailsActivity::class.java)
        intent.putExtra(MyApplication.TASK_OPTION, MyApplication.SHOW_TASK)
        this.startActivityForResult(intent, MyApplication.SHOW_TASK)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            MyApplication.ADD_TASK -> if (resultCode == Activity.RESULT_OK) {
                val newClockInTaskList = data?.getIntegerArrayListExtra(MyApplication.NEW_TASK_LIST)
                for (i in newClockInTaskList!!.indices) {
                    if (newClockInTaskList[i] == 4) {
                        val newTask = ClockInTask(
                            getString(R.string.clockInTask_name4),
                            getString(R.string.clockInTask_abstract4),
                            getString(R.string.clockInTask_state_notClockedIn)
                        )
                        mAdapter.addDataEnd(newTask)
                    }
                    if (newClockInTaskList[i] == 5) {
                        val newTask = ClockInTask(
                            getString(R.string.clockInTask_name5),
                            getString(R.string.clockInTask_abstract5),
                            getString(R.string.clockInTask_state_notClockedIn)
                        )
                        mAdapter.addDataEnd(newTask)
                    }
                }
            }
            MyApplication.SHOW_TASK -> if (resultCode == Activity.RESULT_OK) {
                val clockInState = data?.getStringExtra(MyApplication.CLOCK_IN_STATE)
                if (clockInState == MyApplication.OK) {
                    if (mAdapter.itemCount > 0) {
                        val holder = mRvMyTask.findViewHolderForAdapterPosition(0)
                        if (holder != null) {
                            val tvClockInTaskState =
                                holder.itemView.findViewById<TextView>(R.id.tv_clockInTaskState)
                            tvClockInTaskState.text =
                                getString(R.string.clockInTask_state_clockedIn)
                            // 设置“已打卡”字体为蓝色
                            tvClockInTaskState.setTextColor(Color.parseColor("#3B9BDB"))
                        }
                    }
                }
            }
        }
    }
}