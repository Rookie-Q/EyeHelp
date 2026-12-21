package com.qjh.eyehelp.ui.screen.setting

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White

/**
 * 系统设置：版本信息与退出登录两项。
 * 退出登录前的确认弹窗由界面自己维护，真正的令牌撤销交给 SystemSettingViewModel。
 */
@Composable
fun SystemSettingScreen(
    version: String,
    phone: String,
    onBack: () -> Unit,
    onCheckUpdate: () -> Unit,
    onLogout: () -> Unit,
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_systemSetting),
            onBack = onBack,
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(EyeHelpSpacing.lg),
            shape = EyeHelpShapes.large,
            color = White,
            shadowElevation = 2.dp,
        ) {
            Column {
                SettingRow(
                    label = R.string.txt_versionUpdate,
                    value = version,
                    onClick = onCheckUpdate,
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = EyeHelpSpacing.lg),
                    thickness = 1.dp,
                    color = Neutral100,
                )
                SettingRow(
                    label = R.string.txt_logout,
                    value = phone,
                    onClick = { showLogoutDialog = true },
                )
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = stringResource(R.string.txt_logout)) },
            text = { Text(text = stringResource(R.string.msg_logout)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                ) {
                    Text(text = stringResource(R.string.txt_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = stringResource(R.string.txt_cancel))
                }
            },
            shape = EyeHelpShapes.large,
            containerColor = White,
        )
    }
}

/** 设置行：标题 + 右侧取值 + 箭头 */
@Composable
private fun SettingRow(@StringRes label: Int, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EyeHelpSpacing.lg, vertical = EyeHelpSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Image(
            painter = painterResource(R.drawable.bg_more),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
}
