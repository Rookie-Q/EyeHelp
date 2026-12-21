package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.screen.vision.VisionRecordsViewModel
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 服务端测量时间的展示格式，与旧列表保持一致 */
private val MEASURED_AT_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())

/**
 * 视力健康档案：标题栏 + 温馨提示 + 视力记录列表（空数据时展示空态）。
 * 数据与加载状态来自 [VisionRecordsViewModel]，界面只负责渲染。
 */
@Composable
fun VisionHealthRecordsScreen(
    state: VisionRecordsViewModel.UiState,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_visionHealthRecords),
            onBack = onBack,
        )
        VisionRecordTips(descriptionLines = VisionRecordDescriptions.HEALTH)
        if (state.loaded && state.records.isEmpty()) {
            EmptyState(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    horizontal = EyeHelpSpacing.lg,
                    vertical = EyeHelpSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
            ) {
                items(state.records, key = { it.id }) { record ->
                    RecordCard(record = record)
                }
            }
        }
    }
}

/** 单条视力记录：测量时间 + 视力/矫正视力/眼轴/眼压 + 备注 */
@Composable
private fun RecordCard(record: VisionRecordDto) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Text(
                text = formatMeasuredAt(record.measuredAt),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            RecordLine(
                labelRes = R.string.txt_recordAcuity,
                value = pairText(record.visualAcuityLeft, record.visualAcuityRight),
            )
            RecordLine(
                labelRes = R.string.txt_recordCorrected,
                value = pairText(record.correctedVisionLeft, record.correctedVisionRight),
            )
            RecordLine(
                labelRes = R.string.txt_recordAxial,
                value = pairText(record.axialLengthLeft, record.axialLengthRight),
            )
            RecordLine(
                labelRes = R.string.txt_recordIop,
                value = pairText(record.intraocularPressureLeft, record.intraocularPressureRight),
            )
            if (!record.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                Text(
                    text = record.note.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                )
            }
        }
    }
}

/** 记录中的一行指标，标签与取值共用同一个格式化字符串 */
@Composable
private fun RecordLine(@StringRes labelRes: Int, value: String) {
    Text(
        text = stringResource(labelRes, value),
        style = MaterialTheme.typography.bodyMedium,
        color = Neutral700,
        modifier = Modifier.padding(top = EyeHelpSpacing.xxs),
    )
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.txt_visionRecordsEmpty),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral400,
        )
    }
}

/** 左右眼取值统一成 "L xx   R xx"，null 用破折号占位 */
private fun pairText(left: Double?, right: Double?): String =
    "L ${valueText(left)}   R ${valueText(right)}"

private fun valueText(value: Double?): String {
    if (value == null) {
        return "—"
    }
    return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
}

/** 服务端返回 ISO 时间，解析失败时原样展示 */
private fun formatMeasuredAt(raw: String): String =
    runCatching { MEASURED_AT_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)
