package com.qjh.eyehelp.ui.screen.prediction

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White
import com.qjh.eyehelp.utils.ToastUtils

/** 用户选择的近视预测条件，用于提交服务端计算 */
data class MyopiaPredictionSelection(
    val initialAge: Int,
    val initialDegree: Int,
    val intervention: String,
    val habitLevel: String,
)

// 初始近视年龄选项：6~16 岁
private const val MIN_AGE = 6
private const val MAX_AGE = 16

// 度数区间取中值，与 prediction_degree_labels 一一对应
private val DegreeValues = listOf(25, 75, 125, 175, 225, 275, 325, 375, 425, 475, 550)
private val InterventionValues =
    listOf("VISION_TRAINING", "ORTHOKERATOLOGY", "AXIAL_CONTROL", "COMPREHENSIVE")
private val HabitValues = listOf("EXCELLENT", "GOOD", "FAIR", "POOR")

/**
 * 近视预测：四项条件（初始年龄 / 初始度数 / 干预措施 / 用眼习惯）下拉选择 + 预测提交。
 * 只负责收集条件与渲染，请求与结果由 MyopiaPredictionViewModel 完成。
 */
@Composable
fun MyopiaPredictionScreen(
    predicting: Boolean,
    onBack: () -> Unit,
    onForecast: (MyopiaPredictionSelection) -> Unit,
) {
    val context = LocalContext.current
    val ageSuffix = stringResource(R.string.txt_ageSuffix)
    val ageLabels = (MIN_AGE..MAX_AGE).map { it.toString() + ageSuffix }
    val degreeLabels = stringArrayResource(R.array.prediction_degree_labels).toList()
    val interventionLabels = stringArrayResource(R.array.prediction_intervention_labels).toList()
    val habitLabels = stringArrayResource(R.array.prediction_habit_labels).toList()
    val selectText = stringResource(R.string.txt_select)
    val selectPlease = stringResource(R.string.txt_selectPlease)
    val titles = listOf(
        stringResource(R.string.txt_initialMyopiaAge),
        stringResource(R.string.txt_initialMyopiaDegree),
        stringResource(R.string.txt_myopicInterventionMeasure),
        stringResource(R.string.txt_eyeBehaviorHabits),
    )

    var ageIndex by rememberSaveable { mutableIntStateOf(-1) }
    var degreeIndex by rememberSaveable { mutableIntStateOf(-1) }
    var interventionIndex by rememberSaveable { mutableIntStateOf(-1) }
    var habitIndex by rememberSaveable { mutableIntStateOf(-1) }
    var expandedIndex by rememberSaveable { mutableIntStateOf(-1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_myopiaPrediction),
            onBack = onBack,
        )
        SectionTitle(titleRes = R.string.txt_relevantInfo)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EyeHelpShapes.large,
                color = White,
                shadowElevation = 2.dp,
            ) {
                Column {
                    ConditionRow(
                        title = titles[0],
                        value = ageLabels.getOrNull(ageIndex) ?: selectText,
                        labels = ageLabels,
                        selectedIndex = ageIndex,
                        expanded = expandedIndex == 0,
                        onExpandedChange = { expanded -> expandedIndex = if (expanded) 0 else -1 },
                        onSelect = { ageIndex = it },
                    )
                    RowDivider()
                    ConditionRow(
                        title = titles[1],
                        value = degreeLabels.getOrNull(degreeIndex) ?: selectText,
                        labels = degreeLabels,
                        selectedIndex = degreeIndex,
                        expanded = expandedIndex == 1,
                        onExpandedChange = { expanded -> expandedIndex = if (expanded) 1 else -1 },
                        onSelect = { degreeIndex = it },
                    )
                    RowDivider()
                    ConditionRow(
                        title = titles[2],
                        value = interventionLabels.getOrNull(interventionIndex) ?: selectText,
                        labels = interventionLabels,
                        selectedIndex = interventionIndex,
                        expanded = expandedIndex == 2,
                        onExpandedChange = { expanded -> expandedIndex = if (expanded) 2 else -1 },
                        onSelect = { interventionIndex = it },
                    )
                    RowDivider()
                    ConditionRow(
                        title = titles[3],
                        value = habitLabels.getOrNull(habitIndex) ?: selectText,
                        labels = habitLabels,
                        selectedIndex = habitIndex,
                        expanded = expandedIndex == 3,
                        onExpandedChange = { expanded -> expandedIndex = if (expanded) 3 else -1 },
                        onSelect = { habitIndex = it },
                    )
                }
            }
        }
        EyeHelpPrimaryButton(
            text = stringResource(R.string.txt_forecast),
            onClick = {
                val indexes = listOf(ageIndex, degreeIndex, interventionIndex, habitIndex)
                val missing = indexes.indexOfFirst { it < 0 }
                if (missing >= 0) {
                    // 存在未选择项时提示具体缺哪一项
                    ToastUtils.showShortBottom(context, "$selectPlease ${titles[missing]}")
                } else {
                    onForecast(
                        MyopiaPredictionSelection(
                            initialAge = MIN_AGE + ageIndex,
                            initialDegree = DegreeValues[degreeIndex],
                            intervention = InterventionValues[interventionIndex],
                            habitLevel = HabitValues[habitIndex],
                        ),
                    )
                }
            },
            loading = predicting,
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.lg,
            ),
        )
    }
}

/** 区块标题：蓝色竖条 + 标题 + 下划线，沿用旧版卡片标题样式 */
@Composable
private fun SectionTitle(@StringRes titleRes: Int) {
    Column(
        modifier = Modifier.padding(
            start = EyeHelpSpacing.screenHorizontal,
            top = EyeHelpSpacing.md,
            end = EyeHelpSpacing.screenHorizontal,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(22.dp)
                    .background(Blue500, EyeHelpShapes.extraSmall),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleLarge,
                color = Neutral900,
            )
        }
        Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
        HorizontalDivider(thickness = 2.dp, color = Neutral100)
    }
}

/** 单个条件行：必填星号 + 条件名 + 当前取值 + 箭头，点击展开下拉选项 */
@Composable
private fun ConditionRow(
    title: String,
    value: String,
    labels: List<String>,
    selectedIndex: Int,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (Int) -> Unit,
) {
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onExpandedChange(true) }
                .padding(
                    horizontal = EyeHelpSpacing.lg,
                    vertical = EyeHelpSpacing.listItemVertical,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.txt_required),
                style = MaterialTheme.typography.titleMedium,
                color = Red500,
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral900,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selectedIndex < 0) Neutral400 else Teal600,
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Image(
                painter = painterResource(R.drawable.bg_more),
                contentDescription = stringResource(R.string.cd_openSubPage),
                modifier = Modifier.size(20.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            labels.forEachIndexed { index, label ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (index == selectedIndex) Teal600 else Neutral900,
                        )
                    },
                    onClick = {
                        onSelect(index)
                        onExpandedChange(false)
                    },
                )
            }
        }
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = EyeHelpSpacing.lg),
        thickness = 1.dp,
        color = Neutral100,
    )
}
