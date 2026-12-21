package com.qjh.eyehelp.ui.screen.appointment

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.theme.Amber100
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.White

/**
 * 新建预约与预约详情共用的两块内容：预约须知提示条、卡片区标题。
 * 两个页面的这两处视觉完全一致，抽成内部组件避免重复实现。
 */

/** 预约须知：黄色提示条 + 两条说明 */
@Composable
internal fun AppointmentTips() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Amber100)
                .padding(
                    horizontal = EyeHelpSpacing.screenHorizontal,
                    vertical = EyeHelpSpacing.xs,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.bg_warning),
                contentDescription = stringResource(R.string.cd_warning),
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
            Text(
                text = stringResource(R.string.txt_tips),
                style = MaterialTheme.typography.bodyLarge,
                color = Amber500,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(White)
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Text(
                text = stringResource(R.string.txt_tips_1),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900,
                modifier = Modifier.padding(top = EyeHelpSpacing.sm),
            )
            Text(
                text = stringResource(R.string.txt_tips_2),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral900,
                modifier = Modifier.padding(top = EyeHelpSpacing.xs),
            )
        }
    }
}

/** 卡片区标题：左侧竖色条 + 加粗标题，替代旧的 CardTitleView */
@Composable
internal fun AppointmentSectionTitle(@StringRes textRes: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(
                horizontal = EyeHelpSpacing.cardPadding,
                vertical = EyeHelpSpacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .background(Teal500, EyeHelpShapes.extraSmall),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Neutral900,
        )
    }
}
