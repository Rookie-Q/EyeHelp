package com.qjh.eyehelp.ui.screen.launcher

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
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
import com.qjh.eyehelp.ui.theme.LeafGreen
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 启动页：白底居中的品牌 Logo 与应用名，判断登录态期间显示加载圈。
 * 只负责渲染，跳转逻辑仍在 LauncherActivity。
 */
@Composable
fun LauncherScreen(loading: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = Teal600,
                strokeWidth = 2.5.dp,
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.bg_eyehelp_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(96.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = LeafGreen,
                )
            }
        }
    }
}
