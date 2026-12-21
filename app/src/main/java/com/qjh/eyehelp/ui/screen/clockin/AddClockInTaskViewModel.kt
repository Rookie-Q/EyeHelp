package com.qjh.eyehelp.ui.screen.clockin

import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.ClockInRepository
import com.qjh.eyehelp.data.remote.ClockInTaskCreateBody
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 推荐任务草稿：名称与简介由界面按当前语言取字符串后传入，
 * ViewModel 只负责过滤已创建的任务并写入服务端。
 */
data class ClockInTaskDraft(
    val name: String,
    val description: String,
    val targetMinutes: Int,
)

/**
 * 添加打卡任务：过滤已创建的推荐任务并批量写入服务端，文案由界面提供。
 */
class AddClockInTaskViewModel(
    private val repository: ClockInRepository = AppRepositories.clockIn,
) : BaseViewModel() {

    data class UiState(
        val availableNames: List<String> = emptyList(),
        val loaded: Boolean = false,
        val submitting: Boolean = false,
        val added: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** [presetNames] 为界面上的推荐任务名称，用于排除已经创建过的任务。 */
    fun loadAvailable(presetNames: List<String>) {
        launchRequest(showLoading = false) {
            val existingTitles = repository.tasks().map { it.title }.toSet()
            val available = presetNames.filter { it !in existingTitles }
            _state.update { it.copy(availableNames = available, loaded = true) }
        }
    }

    fun addSelected(tasks: List<ClockInTaskDraft>) {
        if (_state.value.submitting) {
            return
        }
        if (tasks.isEmpty()) {
            setErrorRes(R.string.txt_add_empty)
            return
        }
        _state.update { it.copy(submitting = true) }
        launchRequest(showLoading = false) {
            try {
                tasks.forEach { task ->
                    repository.createTask(
                        ClockInTaskCreateBody(
                            title = task.name,
                            description = task.description,
                            targetMinutes = task.targetMinutes,
                        ),
                    )
                }
                _state.update { it.copy(added = true) }
            } finally {
                _state.update { it.copy(submitting = false) }
            }
        }
    }
}
