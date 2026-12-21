package com.qjh.eyehelp.ui.screen.clockin

import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.data.remote.ClockInTaskDto
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.data.remote.HealthAssessmentStatusDto
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.ZoneId

/**
 * 护眼打卡：任务列表、当日打卡状态与最近一次自评等级统一从这里取。
 */
class ClockInViewModel(
    private val clockInRepository: ClockInRepository = AppRepositories.clockIn,
    private val healthAssessmentRepository: HealthAssessmentRepository = AppRepositories.healthAssessment,
) : BaseViewModel() {

    data class UiState(
        val tasks: List<ClockInTaskDto> = emptyList(),
        val completedTaskIds: Set<Long> = emptySet(),
        val assessment: HealthAssessmentStatusDto? = null,
        val loaded: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest {
            // 自评等级读取失败不阻断打卡任务展示
            val assessment = try {
                healthAssessmentRepository.latest()
            } catch (e: ApiException) {
                null
            }
            val tasks = loadTasks()
            _state.update { it.copy(assessment = assessment, tasks = tasks, loaded = true) }
        }
    }

    /** 新增任务或打卡返回后只刷新任务与当日状态。 */
    fun refreshTasks() {
        launchRequest(showLoading = false) {
            val tasks = loadTasks()
            _state.update { it.copy(tasks = tasks) }
        }
    }

    private suspend fun loadTasks(): List<ClockInTaskDto> {
        val todayRecords = clockInRepository.records(
            from = todayStart(),
            to = tomorrowStart(),
        )
        _state.update { it.copy(completedTaskIds = todayRecords.map { record -> record.taskId }.toSet()) }
        return clockInRepository.tasks().filter { it.enabled }
    }

    private fun todayStart(): String {
        val zone = ZoneId.systemDefault()
        return LocalDate.now(zone).atStartOfDay(zone).toInstant().toString()
    }

    private fun tomorrowStart(): String {
        val zone = ZoneId.systemDefault()
        return LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toString()
    }
}
