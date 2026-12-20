package com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.adapter.ClockInTaskAdapter
import com.qjh.eyehelp.bean.ClockInTask
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.data.remote.ClockInTaskDto
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * 护眼打卡Activity（对接服务端 /clock-in 接口）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class ClockInActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mCtv: CardTitleView
    private lateinit var mRvMyTask: RecyclerView
    private lateinit var mBtnAddTask: Button
    private lateinit var mAdapter: ClockInTaskAdapter
    private val clockInRepository = ClockInRepository()
    private val healthAssessmentRepository = HealthAssessmentRepository()

    private val addTaskLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                loadTasks()
            }
        }

    private val showTaskLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                loadTasks()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clock_in)

        // mTbv
        mTbv = findViewById(R.id.tbv_clockIn)
        mTbv.setTitle(getString(R.string.txt_eyeHelpClockIn)) // 设置标题为“护眼打卡”

        // mCtv
        mCtv = findViewById(R.id.ctv_clockIn)
        mCtv.setTitle(getString(R.string.txt_myClockInTask))

        // mRvMyTask
        mRvMyTask = findViewById(R.id.rv_myClockInTask)
        mRvMyTask.layoutManager = LinearLayoutManager(this)
        mAdapter = ClockInTaskAdapter(
            this,
            emptyList(),
            selectable = false,
            onItemClick = { task -> startClockInTaskDetailsActivity(task) }
        )
        mRvMyTask.adapter = mAdapter

        // mBtnAddTask
        mBtnAddTask = findViewById(R.id.btn_addClockInTask)
        mBtnAddTask.setOnClickListener {
            val intent = Intent(this, AddClockInTaskActivity::class.java)
            addTaskLauncher.launch(intent)
        }

        showSelfAssessmentStatus()
        loadTasks()
    }

    /**
     * 任务与当天打卡状态都来自服务端。
     */
    private fun loadTasks() {
        lifecycleScope.launch {
            val tasks = try {
                val todayRecords = clockInRepository.records(
                    from = todayStart(),
                    to = tomorrowStart(),
                )
                val completedTaskIds = todayRecords.map { it.taskId }.toSet()
                clockInRepository.tasks()
                    .filter { it.enabled }
                    .map { it.toLocal(completedTaskIds) }
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@ClockInActivity,
                    e.message ?: getString(R.string.txt_myClockInTask)
                )
                emptyList()
            }
            mAdapter.submit(tasks)
        }
    }

    private fun ClockInTaskDto.toLocal(completedTaskIds: Set<Long>): ClockInTask =
        ClockInTask(
            name = title,
            abstract = description.orEmpty(),
            state = getString(
                if (id in completedTaskIds) {
                    R.string.clockInTask_state_clockedIn
                } else {
                    R.string.clockInTask_state_notClockedIn
                }
            ),
            remoteId = id,
            targetMinutes = targetMinutes,
        )

    private fun startClockInTaskDetailsActivity(task: ClockInTask) {
        if (task.remoteId <= 0L) {
            return
        }
        val intent = Intent(this, ClockInTaskDetailsActivity::class.java)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_ID, task.remoteId)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_TITLE, task.name)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_DESCRIPTION, task.abstract)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TARGET_MINUTES, task.targetMinutes)
        intent.putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_STATE, task.state)
        showTaskLauncher.launch(intent)
    }

    private fun todayStart(): String {
        val zone = ZoneId.systemDefault()
        return LocalDate.now(zone).atStartOfDay(zone).toInstant().toString()
    }

    private fun tomorrowStart(): String {
        val zone = ZoneId.systemDefault()
        return LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toString()
    }

    /**
     * 自评等级以服务端最近一次结果为准。
     */
    private fun showSelfAssessmentStatus() {
        lifecycleScope.launch {
            val status = try {
                healthAssessmentRepository.latest()
            } catch (_: ApiException) {
                null
            }
            if (status?.assessed == true) {
                showAssessedDialog(status.level.orEmpty())
            } else {
                showNotAssessedDialog()
            }
        }
    }

    private fun showAssessedDialog(level: String) {
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.txt_tips))
            setMessage("您当前的视力影响因素等级为：$level，是否更改？")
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
    }

    private fun showNotAssessedDialog() {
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
