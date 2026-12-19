package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.ClockInTaskAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.ClockInTask
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView

/**
 * 添加打卡任务Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class AddClockInTaskActivity : BaseActivity() {

    private val taskIdList = ArrayList<Int>()
    private val recommendedClockInTaskList = ArrayList<ClockInTask>()
    private lateinit var adapter: ClockInTaskAdapter
    // Views
    private lateinit var mTbv: TitleBackView
    private lateinit var mCtv: CardTitleView
    private lateinit var mRv: RecyclerView
    private lateinit var mBtnAddTask: Button
    private lateinit var mTvNoTask: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_clock_in_task)

        // mTbv
        mTbv = findViewById(R.id.tbv_addClockInTask)
        mTbv.setTitle(getString(R.string.txt_addClockInTask)) // 设置标题为“添加打卡任务”

        // mCtv
        mCtv = findViewById(R.id.ctv_addClockInTask)
        mCtv.setTitle(getString(R.string.txt_otherClockInTask))

        // mRv, mTvNoTask
        initRecommendedClockInTask() // 初始化打卡任务数据
        mRv = findViewById(R.id.rv_recommendedClockInTask)
        val layoutManager = LinearLayoutManager(this)
        mRv.layoutManager = layoutManager
        adapter = ClockInTaskAdapter(this, taskIdList, recommendedClockInTaskList)
        mRv.adapter = adapter
        mTvNoTask = findViewById(R.id.tv_noClockInTask)
        if (recommendedClockInTaskList.isEmpty()) {
            mRv.visibility = View.GONE
            mTvNoTask.visibility = View.VISIBLE
        }

        // region mBtnAddTask
        val myApplication = applicationContext as MyApplication
        val addedList = myApplication.getClockInTask()
        mBtnAddTask = findViewById(R.id.btn_addClockInTask_add)
        mBtnAddTask.setOnClickListener {
            // 添加打卡任务
            val indexList = adapter.getSelectedTaskIndex()
            if (indexList.isNotEmpty()) {
                val taskList = ArrayList<Int>()
                if (indexList.contains(4) && indexList.contains(5)) {
                    taskList.add(4)
                    taskList.add(5)
                    adapter.removeData(0)
                    adapter.removeData(0)
                    addedList.add(4)
                    addedList.add(5)
                } else {
                    for (i in indexList) {
                        if (i == 4) {
                            taskList.add(4)
                            if (!addedList.contains(4)) {
                                adapter.removeData(taskList.indexOf(i))
                                addedList.add(4)
                            }
                        }

                        if (i == 5) {
                            taskList.add(5)
                            if (!addedList.contains(5)) {
                                adapter.removeData(taskList.indexOf(i))
                                addedList.add(5)
                            }
                        }
                    }
                }

                val intent = intent
                intent.putExtra(MyApplication.NEW_TASK_LIST, taskList)
                setResult(Activity.RESULT_OK, intent)
                ToastUtils.showShortCenter(this, getString(R.string.txt_add_successfully))
                finish()
            }
            else {
                ToastUtils.showShortCenter(this, getString(R.string.txt_add_empty))
            }
        }
        // endregion
    }

    fun startClockInTaskDetailsActivity() {
        val intent = Intent(this, ClockInTaskDetailsActivity::class.java)
        intent.putExtra(MyApplication.TASK_OPTION, MyApplication.ADD_TASK)
        this.startActivity(intent)
    }

    private fun initRecommendedClockInTask() {
        val myApplication = this.application as MyApplication
        val addedList = myApplication.getClockInTask()
        val firstLoad = myApplication.getFirstLoad()
        if (firstLoad) {
            addTask(4)
            addTask(5)
        } else {
            if (addedList.isNotEmpty()) {
                if (!addedList.contains(4)) {
                    addTask(4)
                }
                if (!addedList.contains(5)) {
                    addTask(5)
                }
                if (addedList.contains(4) && addedList.contains(5)) {
                    mTvNoTask.visibility = View.VISIBLE
                    mBtnAddTask.visibility = View.GONE
                    mCtv.visibility = View.GONE
                }
            }
        }
    }

    private fun addTask(taskId: Int) {
        taskIdList.add(taskId)
        recommendedClockInTaskList.add(
            when (taskId) {
                4 -> {
                    ClockInTask(
                        getString(R.string.clockInTask_name4),
                        getString(R.string.clockInTask_abstract4),
                        MyApplication.CLOCK_IN_STATE_NULL
                    )
                }
                else -> { // 5
                    ClockInTask(
                        getString(R.string.clockInTask_name5),
                        getString(R.string.clockInTask_abstract5),
                        MyApplication.CLOCK_IN_STATE_NULL
                    )
                }
            }
        )
    }
}