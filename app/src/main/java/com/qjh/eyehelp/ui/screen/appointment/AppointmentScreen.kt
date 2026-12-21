package com.qjh.eyehelp.ui.screen.appointment

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.Appointment
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.Amber100
import com.qjh.eyehelp.ui.theme.Amber500
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Green100
import com.qjh.eyehelp.ui.theme.Green500
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/** 预约状态标签页 */
private enum class AppointmentFilter(
    @StringRes val titleRes: Int,
    val state: String?,
) {
    ALL(R.string.tab_title_all, null),
    PROCESSING(R.string.tab_title_processing, AppointmentViewModel.STATE_PROCESSING),
    CONFIRMED(R.string.tab_title_confirmed, AppointmentViewModel.STATE_CONFIRMED),
    CANCELLED(R.string.tab_title_cancelled, AppointmentViewModel.STATE_CANCELLED),
}

/**
 * 预约问诊：标题栏 + 预约类型切换/新建入口 + 状态标签页 + 预约卡片列表。
 * 只负责渲染与过滤，数据来自 AppointmentViewModel，跳转由 Fragment 处理。
 */
@Composable
fun AppointmentScreen(
    type: String,
    appointments: List<Appointment>,
    loaded: Boolean,
    onMessageClick: () -> Unit,
    onTypeChange: (String) -> Unit,
    onNewAppointment: () -> Unit,
    onOpenDetails: (Appointment) -> Unit,
) {
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) }
    val filter = AppointmentFilter.entries[selectedFilter]
    val visible = appointments.filter { appointment ->
        appointment.type == type && (filter.state == null || appointment.state == filter.state)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpTopBar(
            title = stringResource(R.string.txt_appointment),
            onMessageClick = onMessageClick,
        )
        TypeBar(
            type = type,
            onTypeChange = onTypeChange,
            onNewAppointment = onNewAppointment,
        )
        PrimaryTabRow(
            selectedTabIndex = selectedFilter,
            containerColor = White,
            contentColor = Teal600,
            divider = { HorizontalDivider(thickness = 1.dp, color = Neutral100) },
        ) {
            AppointmentFilter.entries.forEachIndexed { index, item ->
                Tab(
                    selected = index == selectedFilter,
                    onClick = { selectedFilter = index },
                    selectedContentColor = Teal600,
                    unselectedContentColor = Neutral500,
                    text = {
                        Text(
                            text = stringResource(item.titleRes),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }
        if (loaded && visible.isEmpty()) {
            EmptyState(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    horizontal = EyeHelpSpacing.lg,
                    vertical = EyeHelpSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md),
            ) {
                items(visible, key = { it.remoteId }) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onClick = { onOpenDetails(appointment) },
                    )
                }
            }
        }
    }
}

/** 预约类型切换与新建预约入口 */
@Composable
private fun TypeBar(
    type: String,
    onTypeChange: (String) -> Unit,
    onNewAppointment: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TypeTab(
            label = stringResource(R.string.txt_appointmentType_check),
            selected = type == AppointmentViewModel.TYPE_CHECK,
            onClick = { onTypeChange(AppointmentViewModel.TYPE_CHECK) },
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xl))
        TypeTab(
            label = stringResource(R.string.txt_appointmentType_train),
            selected = type == AppointmentViewModel.TYPE_TRAIN,
            onClick = { onTypeChange(AppointmentViewModel.TYPE_TRAIN) },
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onNewAppointment,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = EyeHelpSpacing.md, vertical = EyeHelpSpacing.xs),
            modifier = Modifier.height(36.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.bg_new_appointment),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
            Text(
                text = stringResource(R.string.txt_newAppointment),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

/** 单个类型标签：选中时加粗并带下划线指示条 */
@Composable
private fun TypeTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Neutral900 else Neutral400,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
        Box(
            modifier = Modifier
                .width(if (selected) 24.dp else 0.dp)
                .height(3.dp)
                .background(Teal500, CircleShape),
        )
    }
}

/** 预约卡片：状态标签 + 提交时间 + 门店/医师/时间 + 查看详情 */
@Composable
private fun AppointmentCard(appointment: Appointment, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(state = appointment.state)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = appointment.submitTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral400,
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            InfoLine(label = R.string.txt_store_hospital_colon, value = appointment.hospital)
            InfoLine(label = R.string.txt_physician_colon, value = appointment.physician)
            InfoLine(label = R.string.txt_time_colon, value = appointment.time)
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            Text(
                text = stringResource(R.string.txt_checkDetails),
                style = MaterialTheme.typography.labelMedium,
                color = Teal600,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun InfoLine(@StringRes label: Int, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral500,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral900,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 状态标签：受理中用警示色，已确认用成功色，其余用中性色 */
@Composable
private fun StatusChip(state: String) {
    val textRes: Int
    val background: Color
    val foreground: Color
    when (state) {
        AppointmentViewModel.STATE_CONFIRMED -> {
            textRes = R.string.txt_statusConfirmed
            background = Green100
            foreground = Green500
        }
        AppointmentViewModel.STATE_CANCELLED -> {
            textRes = R.string.txt_statusCancelled
            background = Neutral100
            foreground = Neutral500
        }
        AppointmentViewModel.STATE_COMPLETED -> {
            textRes = R.string.txt_statusCompleted
            background = Neutral100
            foreground = Neutral700
        }
        else -> {
            textRes = R.string.txt_statusProcessing
            background = Amber100
            foreground = Amber500
        }
    }
    Surface(shape = CircleShape, color = background) {
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.labelMedium,
            color = foreground,
            modifier = Modifier.padding(
                horizontal = EyeHelpSpacing.sm,
                vertical = EyeHelpSpacing.xxs,
            ),
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.txt_appointmentEmpty),
            style = MaterialTheme.typography.bodyMedium,
            color = Neutral400,
        )
    }
}
