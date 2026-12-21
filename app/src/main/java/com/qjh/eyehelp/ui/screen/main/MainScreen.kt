package com.qjh.eyehelp.ui.screen.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/** 底部导航的四个主标签，图标区分选中态 */
enum class MainTab(
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int,
    @DrawableRes val selectedIconRes: Int,
) {
    HOME(R.string.txt_homepage, R.drawable.ic_menu_home, R.drawable.ic_menu_home_selected),
    VISION_RECORDS(
        R.string.txt_visionRecords,
        R.drawable.ic_menu_vision_records,
        R.drawable.ic_menu_vision_records_selected,
    ),
    APPOINTMENT(
        R.string.txt_appointment,
        R.drawable.ic_menu_appointment,
        R.drawable.ic_menu_appointment_selected,
    ),
    PERSONAL(R.string.txt_personal, R.drawable.ic_menu_personal, R.drawable.ic_menu_personal_selected),
}

/**
 * 主界面骨架：上方为当前标签页内容，下方为四个标签的底部导航。
 * 页面内容与数据仍由 BaseHomeActivity 提供，这里只负责选中态与渲染。
 */
@Composable
fun MainScreen(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    content: @Composable (MainTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            content(selectedTab)
        }
        HorizontalDivider(thickness = 1.dp, color = Neutral100)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(White),
        ) {
            MainTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    modifier = Modifier.weight(1f),
                    onClick = { onTabSelected(tab) },
                )
            }
        }
    }
}

/** 单个底部标签：图标 + 文案，选中态用品牌青绿 */
@Composable
private fun TabItem(
    tab: MainTab,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(if (selected) tab.selectedIconRes else tab.iconRes),
            contentDescription = stringResource(tab.titleRes),
            colorFilter = ColorFilter.tint(if (selected) Teal600 else Neutral400),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(tab.titleRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = if (selected) Teal600 else Neutral400,
        )
    }
}
