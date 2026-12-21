package com.qjh.eyehelp.ui.screen.standard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionStandardTableDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral50

/**
 * 儿童眼轴发育标准均值表：单张表格。
 * 只负责渲染，表格数据由 VisionStandard2ViewModel 提供。
 */
@Composable
fun VisionStandard2Screen(
    ocularAxisTable: VisionStandardTableDto?,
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
                title = stringResource(R.string.txt_visionStandard_3),
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            StandardTable(table = ocularAxisTable)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xl))
        }
    }
}
