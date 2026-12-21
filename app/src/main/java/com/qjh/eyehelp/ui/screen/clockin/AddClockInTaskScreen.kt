package com.qjh.eyehelp.ui.screen.clockin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/**
 * 添加打卡任务：推荐任务多选后批量添加，已创建过的推荐任务不再展示。
 * 推荐任务文案由界面（Activity）按当前语言生成后以参数传入，本页只负责渲染与选择。
 */
@Composable
fun AddClockInTaskScreen(
    state: AddClockInTaskViewModel.UiState,
    presets: List<ClockInTaskDraft>,
    onBack: () -> Unit,
    onAddSelected: (List<ClockInTaskDraft>) -> Unit,
) {
    var selectedNames by rememberSaveable { mutableStateOf(listOf<String>()) }
    val available = presets.filter { it.name in state.availableNames }
    // 全部推荐任务都添加过时，只提示“没有更多任务”，隐藏标题与按钮
    val isEmpty = state.loaded && available.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_addClockInTask),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            if (isEmpty) {
                EmptyHint()
            } else {
                Text(
                    text = stringResource(R.string.txt_otherClockInTask),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                    modifier = Modifier.padding(
                        horizontal = EyeHelpSpacing.screenHorizontal,
                        vertical = EyeHelpSpacing.md,
                    ),
                )
                Column(
                    modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
                ) {
                    available.forEach { task ->
                        SelectableTaskCard(
                            task = task,
                            selected = task.name in selectedNames,
                            onToggle = {
                                selectedNames = if (task.name in selectedNames) {
                                    selectedNames - task.name
                                } else {
                                    selectedNames + task.name
                                }
                            },
                        )
                    }
                    EyeHelpPrimaryButton(
                        text = stringResource(R.string.txt_add),
                        onClick = {
                            onAddSelected(available.filter { it.name in selectedNames })
                        },
                        loading = state.submitting,
                    )
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                }
            }
        }
    }
}

/** 可多选的推荐任务卡片：左侧单选圆点 + 任务名 + 简介 */
@Composable
private fun SelectableTaskCard(
    task: ClockInTaskDraft,
    selected: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onToggle),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = Teal500),
                )
                Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Neutral900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = EyeHelpSpacing.xxxl),
            )
        }
    }
}

/** 没有更多推荐任务时的居中提示 */
@Composable
private fun EmptyHint() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = EyeHelpSpacing.xxxl),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.txt_noClockInTask),
            style = MaterialTheme.typography.titleLarge,
            color = Neutral400,
        )
    }
}
