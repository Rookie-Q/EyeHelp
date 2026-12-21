package com.qjh.eyehelp.ui.screen.standard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionStandardTableDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.Blue500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral25
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/**
 * 学龄前婴幼儿视力发育标准：两张表格（视力发育标准、生理屈光度发育标准）。
 * 只负责渲染，表格数据由 VisionStandard1ViewModel 提供。
 */
@Composable
fun VisionStandard1Screen(
    visionDevelopmentTable: VisionStandardTableDto?,
    physiologicalDiopterTable: VisionStandardTableDto?,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_visionStandard),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.md),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            StandardSectionTitle(
                number = 1,
                title = stringResource(R.string.txt_visionStandard_1),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            StandardTable(table = visionDevelopmentTable)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
            StandardSectionTitle(
                number = 2,
                title = stringResource(R.string.txt_visionStandard_2),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            StandardTable(table = physiologicalDiopterTable)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}

/** 表格标题：编号圆标 + 标题，视力标准两个页面共用 */
@Composable
internal fun StandardSectionTitle(number: Int, title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(EyeHelpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Teal500, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = White,
                )
            }
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Neutral700,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** 标准表格：表头 + 数据行，奇数行浅底，视力标准两个页面共用 */
@Composable
internal fun StandardTable(table: VisionStandardTableDto?) {
    if (table == null || table.headers.isEmpty()) {
        return
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.medium,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column {
            TableRowCells(values = table.headers, header = true)
            table.rows.forEachIndexed { index, row ->
                TableRowCells(values = row, striped = index % 2 == 0)
            }
        }
    }
}

/** 单元格行：按列数平分宽度，表头深蓝底白字 */
@Composable
private fun TableRowCells(
    values: List<String>,
    header: Boolean = false,
    striped: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    header -> Blue500
                    striped -> Neutral25
                    else -> White
                },
            ),
    ) {
        values.forEach { value ->
            Text(
                text = value,
                style = if (header) {
                    MaterialTheme.typography.labelMedium
                } else {
                    MaterialTheme.typography.bodySmall
                },
                color = if (header) White else Neutral900,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = EyeHelpSpacing.xs, vertical = EyeHelpSpacing.md),
            )
        }
    }
}
