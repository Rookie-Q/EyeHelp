package com.qjh.eyehelp.ui.screen.login

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White

/** 协议类型：用户协议与隐私政策共用同一套弹窗结构 */
enum class AgreementKind {
    USER,
    PRIVACY,
}

/**
 * 协议全文弹窗：条款逐条编号展示，内容超出时在弹窗内部滚动，不跳转新页面。
 */
@Composable
fun AgreementDialog(kind: AgreementKind, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(titleRes(kind)),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
            ) {
                stringArrayResource(itemsRes(kind)).forEachIndexed { index, item ->
                    Text(
                        text = "${index + 1}. $item",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Neutral900,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.txt_ok))
            }
        },
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}

/**
 * 未勾选协议时的底部提示：说明为什么必须同意，并给出同意与暂不同意两个出口。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgreementPromptSheet(onAgree: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = EyeHelpSpacing.xxl,
                    end = EyeHelpSpacing.xxl,
                    bottom = EyeHelpSpacing.lg,
                ),
        ) {
            Text(
                text = stringResource(R.string.agreement_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = stringResource(R.string.agreement_sheet_message),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            EyeHelpPrimaryButton(
                text = stringResource(R.string.agreement_sheet_agree),
                onClick = onAgree,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.agreement_sheet_disagree),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

/** 协议标题资源 */
@StringRes
internal fun titleRes(kind: AgreementKind): Int = when (kind) {
    AgreementKind.USER -> R.string.login_agreement_user
    AgreementKind.PRIVACY -> R.string.login_agreement_privacy
}

/** 协议条款数组资源 */
@ArrayRes
internal fun itemsRes(kind: AgreementKind): Int = when (kind) {
    AgreementKind.USER -> R.array.agreement_user_items
    AgreementKind.PRIVACY -> R.array.agreement_privacy_items
}
