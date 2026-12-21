package com.qjh.eyehelp.ui.screen.appointment

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.theme.Amber100
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Green100
import com.qjh.eyehelp.ui.theme.Green500
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 预约详情的数据载体，字段与旧版 Intent extra 一一对应。
 */
data class AppointmentDetailsUi(
    val submitTime: String = "",
    val state: String = "",
    val location: String = "",
    val hospital: String = "",
    val physician: String = "",
    val type: String = "",
    val contactNumber: String = "",
    val familyMember: String = "",
    val date: String = "",
    val time: String = "",
    val note: String = "",
)

/**
 * 预约详情：提交时间与状态 + 预约须知 + 预约信息明细 + 取消 / 修改操作。
 * 取消确认弹窗由界面维护，取消请求与最新状态交给 [AppointmentDetailsViewModel]。
 */
@Composable
fun AppointmentDetailsScreen(
    details: AppointmentDetailsUi,
    state: AppointmentDetailsViewModel.UiState,
    canCancel: Boolean,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onChange: () -> Unit,
    onHint: (Int) -> Unit,
) {
    var showCancelDialog by rememberSaveable { mutableStateOf(false) }
    // 取消成功后以服务端返回的状态为准
    val status = state.status ?: details.state

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_appointmentDetails),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            SubmitStatusBar(submitTime = details.submitTime, status = status)
            AppointmentTips()
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            AppointmentSectionTitle(textRes = R.string.txt_appointmentInfo)
            Surface(color = White) {
                Column {
                    DetailRow(labelRes = R.string.txt_location, value = details.location)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_store_hospital, value = details.hospital)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_physician, value = details.physician)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_type, value = details.type)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_contactNumber, value = details.contactNumber)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_familyMember, value = details.familyMember)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_date, value = details.date)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_time, value = details.time)
                    DetailDivider()
                    DetailRow(labelRes = R.string.txt_note, value = details.note)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(White)
                .padding(
                    horizontal = EyeHelpSpacing.screenHorizontal,
                    vertical = EyeHelpSpacing.md,
                ),
        ) {
            Button(
                onClick = {
                    if (canCancel) {
                        showCancelDialog = true
                    } else {
                        // 本地预约没有服务端 id，无法取消
                        onHint(R.string.msg_localAppointmentCannotCancel)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !state.cancelling,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red500,
                    contentColor = White,
                ),
            ) {
                Text(
                    text = stringResource(R.string.txt_delete),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            EyeHelpPrimaryButton(
                text = stringResource(R.string.txt_change),
                onClick = onChange,
            )
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(text = stringResource(R.string.txt_cancelAppointment)) },
            text = { Text(text = stringResource(R.string.msg_cancelAppointment)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancel()
                    },
                ) {
                    Text(text = stringResource(R.string.txt_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(text = stringResource(R.string.txt_cancel))
                }
            },
            shape = EyeHelpShapes.large,
            containerColor = White,
        )
    }
}

/** 顶部提交时间与状态条 */
@Composable
private fun SubmitStatusBar(submitTime: String, status: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(
                horizontal = EyeHelpSpacing.screenHorizontal,
                vertical = EyeHelpSpacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.txt_submitTime),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = submitTime,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        DetailsStatusChip(state = status)
    }
}

/** 状态标签：已确认用成功色，已取消 / 已完成用中性色，其余为受理中 */
@Composable
private fun DetailsStatusChip(state: String) {
    val background: Color
    val foreground: Color
    when (state) {
        "confirmed", "CONFIRMED" -> {
            background = Green100
            foreground = Green500
        }
        "cancelled", "CANCELLED" -> {
            background = Neutral100
            foreground = Neutral500
        }
        "completed", "COMPLETED" -> {
            background = Neutral100
            foreground = Neutral700
        }
        else -> {
            background = Amber100
            foreground = Amber500
        }
    }
    Surface(shape = CircleShape, color = background) {
        Text(
            text = stringResource(statusTextRes(state)),
            style = MaterialTheme.typography.labelMedium,
            color = foreground,
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.sm,
                vertical = EyeHelpSpacing.xxs,
            ),
        )
    }
}

/** 同时兼容本地状态（processing/confirmed/cancelled）与服务端状态枚举 */
private fun statusTextRes(state: String?): Int = when (state) {
    "confirmed", "CONFIRMED" -> R.string.txt_statusConfirmed
    "cancelled", "CANCELLED" -> R.string.txt_statusCancelled
    "completed", "COMPLETED" -> R.string.txt_statusCompleted
    else -> R.string.txt_statusProcessing
}

/** 明细行：项名 + 取值，取值为空时占位显示 */
@Composable
private fun DetailRow(@StringRes labelRes: Int, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = EyeHelpSpacing.cardPadding,
                vertical = EyeHelpSpacing.listItemVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xl))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = Teal600,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = EyeHelpSpacing.cardPadding),
        thickness = 1.dp,
        color = Neutral100,
    )
}
