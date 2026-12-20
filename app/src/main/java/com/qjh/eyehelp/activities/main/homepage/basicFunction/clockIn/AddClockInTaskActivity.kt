package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.ClockInTaskAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.ClockInTask
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.data.remote.ClockInTaskCreateBody
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 添加打卡任务Activity（任务写入服务端）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class AddClockInTaskActivity : BaseActivity() {

    private lateinit var adapter: ClockInTaskAdapter
    // Views
    private lateinit var mTbv: TitleBackView
    private lateinit var mCtv: CardTitleView
    private lateinit var mRv: RecyclerView
    private lateinit var mBtnAddTask: Button
    private lateinit var mTvNoTask: TextView
    private val clockInRepository = ClockInRepository()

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
        mRv = findViewById(R.id.rv_recommendedClockInTask)
        mTvNoTask = findViewById(R.id.tv_noClockInTask)
        mRv.layoutManager = LinearLayoutManager(this)
        adapter = ClockInTaskAdapter(this, emptyList(), selectable = true)
        mRv.adapter = adapter

        // mBtnAddTask
        mBtnAddTask = findViewById(R.id.btn_addClockInTask_add)
        mBtnAddTask.setOnClickListener {
            addSelectedTasks()
        }

        loadAvailableTasks()
    }

    /**
     * 过滤掉已经创建过的推荐任务。
     */
    private fun loadAvailableTasks() {
        lifecycleScope.launch {
            try {
                val existingTitles = clockInRepository.tasks().map { it.title }.toSet()
                val available = presetTasks().filter { it.name !in existingTitles }
                adapter.submit(available)
                mRv.visibility = if (available.isEmpty()) View.GONE else View.VISIBLE
                mTvNoTask.visibility = if (available.isEmpty()) View.VISIBLE else View.GONE
                mBtnAddTask.visibility = if (available.isEmpty()) View.GONE else View.VISIBLE
                mCtv.visibility = if (available.isEmpty()) View.GONE else View.VISIBLE
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@AddClockInTaskActivity,
                    e.message ?: getString(R.string.txt_addClockInTask)
                )
            }
        }
    }

    private fun addSelectedTasks() {
        val selected = adapter.selectedTasks()
        if (selected.isEmpty()) {
            ToastUtils.showShortCenter(this, getString(R.string.txt_add_empty))
            return
        }
        mBtnAddTask.isEnabled = false
        lifecycleScope.launch {
            try {
                selected.forEach { task ->
                    clockInRepository.createTask(
                        ClockInTaskCreateBody(
                            title = task.name,
                            description = task.abstract,
                            targetMinutes = task.targetMinutes,
                        ),
                    )
                }
                ToastUtils.showShortCenter(
                    this@AddClockInTaskActivity,
                    getString(R.string.txt_add_successfully)
                )
                setResult(Activity.RESULT_OK)
                finish()
            } catch (e: ApiException) {
                mBtnAddTask.isEnabled = true
                ToastUtils.showShortCenter(
                    this@AddClockInTaskActivity,
                    e.message ?: getString(R.string.txt_add_empty)
                )
            }
        }
    }

    /**
     * 推荐任务与旧版本保持一致，目标时长写入服务端。
     */
    private fun presetTasks(): List<ClockInTask> =
        listOf(
            preset(R.string.clockInTask_name1, R.string.clockInTask_abstract1, 10),
            preset(R.string.clockInTask_name2, R.string.clockInTask_abstract2, 10),
            preset(R.string.clockInTask_name3, R.string.clockInTask_abstract3, 10),
            preset(R.string.clockInTask_name4, R.string.clockInTask_abstract4, 10),
            preset(R.string.clockInTask_name5, R.string.clockInTask_abstract5, 5),
        )

    private fun preset(nameRes: Int, abstractRes: Int, targetMinutes: Int): ClockInTask =
        ClockInTask(
            name = getString(nameRes),
            abstract = getString(abstractRes),
            state = MyApplication.CLOCK_IN_STATE_NULL,
            remoteId = 0L,
            targetMinutes = targetMinutes,
        )
}
