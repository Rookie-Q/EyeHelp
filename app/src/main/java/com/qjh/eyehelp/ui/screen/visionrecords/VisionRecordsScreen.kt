package com.qjh.eyehelp.ui.screen.visionrecords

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.SkyDeep
import com.qjh.eyehelp.ui.theme.SoftPurple
import com.qjh.eyehelp.ui.theme.White

/** 视光档案的三类档案入口，跳转由主页容器决定 */
enum class VisionRecordEntry {
    VISION_HEALTH,             // 视力健康档案
    REFRACTIVE_INTERVENTION,   // 眼屈光干预档案
    EYE_HEALTH_DEVELOPMENT,    // 眼健康发育档案
}

private data class RecordCard(
    val entry: VisionRecordEntry,
    val icon: Int,
    val title: Int,
    val description: Int,
    val color: Color,
)

private val recordCards = listOf(
    RecordCard(
        VisionRecordEntry.VISION_HEALTH,
        R.drawable.bg_vision_health_records,
        R.string.txt_visionHealthRecords,
        R.string.visionRecords_health_desc,
        SoftPurple,
    ),
    RecordCard(
        VisionRecordEntry.REFRACTIVE_INTERVENTION,
        R.drawable.bg_refractive_intervention_records,
        R.string.txt_refractiveInterventionRecords,
        R.string.visionRecords_refractive_desc,
        Amber500,
    ),
    RecordCard(
        VisionRecordEntry.EYE_HEALTH_DEVELOPMENT,
        R.drawable.bg_eye_health_development_records,
        R.string.txt_eyeHealthDevelopmentRecords,
        R.string.visionRecords_development_desc,
        SkyDeep,
    ),
)

/**
 * 视光档案：档案说明 + 三类档案的紧凑列表。
 * 旧版是三个通栏大色块，信息量低且留白多，这里改为带说明的单行入口。
 */
@Composable
fun VisionRecordsScreen(
    onMessageClick: () -> Unit,
    onEntryClick: (VisionRecordEntry) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpTopBar(
            title = stringResource(R.string.txt_visionRecords),
            onMessageClick = onMessageClick,
        )
        Column(
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.lg,
            ),
        ) {
            IntroCard()
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = EyeHelpShapes.large,
                color = White,
                shadowElevation = 2.dp,
            ) {
                Column {
                    recordCards.forEachIndexed { index, card ->
                        RecordEntryRow(card = card, onClick = { onEntryClick(card.entry) })
                        if (index != recordCards.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 68.dp),
                                thickness = 1.dp,
                                color = Neutral100,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 档案说明卡：解释数据来源与空档案的含义，替代旧版整屏留白 */
@Composable
private fun IntroCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.cardPadding)) {
            Text(
                text = stringResource(R.string.visionRecords_intro_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = stringResource(R.string.visionRecords_intro_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
            )
        }
    }
}

/** 单个档案入口：彩色圆形图标 + 标题 + 一句话说明 + 箭头 */
@Composable
private fun RecordEntryRow(card: RecordCard, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = EyeHelpSpacing.cardPadding,
                vertical = EyeHelpSpacing.listItemVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(card.color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(card.icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(card.title),
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxs))
            Text(
                text = stringResource(card.description),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
            )
        }
        Image(
            painter = painterResource(R.drawable.bg_more),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
}
