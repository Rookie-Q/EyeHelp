package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.SkyDeep
import com.qjh.eyehelp.ui.theme.SoftPurple
import com.qjh.eyehelp.ui.theme.White

/** 视光档案的三类档案入口，跳转由 Fragment 决定 */
enum class VisionRecordEntry {
    VISION_HEALTH,             // 视力健康档案
    REFRACTIVE_INTERVENTION,   // 眼屈光干预档案
    EYE_HEALTH_DEVELOPMENT,    // 眼健康发育档案
}

private data class RecordCard(
    val entry: VisionRecordEntry,
    val icon: Int,
    val title: Int,
    val color: Color,
)

private val recordCards = listOf(
    RecordCard(
        VisionRecordEntry.VISION_HEALTH,
        R.drawable.bg_vision_health_records,
        R.string.txt_visionHealthRecords,
        SoftPurple,
    ),
    RecordCard(
        VisionRecordEntry.REFRACTIVE_INTERVENTION,
        R.drawable.bg_refractive_intervention_records,
        R.string.txt_refractiveInterventionRecords,
        Amber500,
    ),
    RecordCard(
        VisionRecordEntry.EYE_HEALTH_DEVELOPMENT,
        R.drawable.bg_eye_health_development_records,
        R.string.txt_eyeHealthDevelopmentRecords,
        SkyDeep,
    ),
)

/**
 * 视光档案：品牌标题栏 + 三张彩色档案卡。
 * 只负责渲染，跳转交给 [com.qjh.eyehelp.fragment.main.VisionRecordsFragment]。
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
                vertical = EyeHelpSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.xxl),
        ) {
            recordCards.forEach { card ->
                RecordEntryCard(card = card, onClick = { onEntryClick(card.entry) })
            }
        }
    }
}

/** 档案卡：纯色底 + 图标 + 标题 + 白色箭头 */
@Composable
private fun RecordEntryCard(card: RecordCard, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.large,
        color = card.color,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = EyeHelpSpacing.xxl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(card.icon),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.lg))
            Text(
                text = stringResource(card.title),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Image(
                painter = painterResource(R.drawable.bg_more),
                contentDescription = null,
                colorFilter = ColorFilter.tint(White),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
