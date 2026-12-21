package com.qjh.eyehelp.ui.screen.visionrecords

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.theme.Amber100
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White

/**
 * 三类视力档案页共用的说明文案。
 * 旧布局把这几句直接写在 XML 里，strings.xml 中没有对应 key，迁移时先原样保留。
 */
internal object VisionRecordDescriptions {

    val HEALTH = listOf(
        "1、视力健康档案为医院检查结果，所有数据均来源于训练检查所在医院。",
        "2、若未进行过某档案视力检查或训练，该档案数据为空，仅显示模板。",
    )

    val REFRACTIVE = listOf(
        "1、眼屈光干预档案为医院检查结果，所有数据均来源于训练检查所在医院。",
        "2、若未进行过某档案视力检查或训练，该档案数据为空，仅显示模板。",
    )

    val DEVELOPMENT = listOf(
        "1、眼健康发育档案为医院检查结果，所有数据均来源于训练检查所在医院。",
        "2、若未进行过某档案视力检查或训练，该档案数据为空，仅显示模板。",
    )
}

/**
 * 视力档案页共用的温馨提示：黄色提示条 + 白色说明文案区。
 * 提示条与说明区在三个档案页视觉一致，抽成内部组件避免各页重复。
 */
@Composable
internal fun VisionRecordTips(descriptionLines: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Amber100)
                .padding(
                    start = EyeHelpSpacing.screenHorizontal,
                    end = EyeHelpSpacing.screenHorizontal,
                    top = EyeHelpSpacing.xs,
                    bottom = EyeHelpSpacing.xs,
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
                .padding(
                    start = EyeHelpSpacing.screenHorizontal,
                    end = EyeHelpSpacing.screenHorizontal,
                    top = EyeHelpSpacing.sm,
                    bottom = EyeHelpSpacing.sm,
                ),
        ) {
            descriptionLines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Neutral900,
                    modifier = Modifier.padding(vertical = EyeHelpSpacing.xxs),
                )
            }
        }
    }
}
