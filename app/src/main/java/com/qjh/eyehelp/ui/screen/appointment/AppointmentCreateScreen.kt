package com.qjh.eyehelp.ui.screen.appointment

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.components.EyeHelpPrimaryButton
import com.qjh.eyehelp.ui.components.EyeHelpTextField
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.Teal700
import com.qjh.eyehelp.ui.theme.White
import com.qjh.eyehelp.utils.DateTimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.Calendar

/** 预约信息里可选择的项，取值顺序与旧列表一致 */
private const val FIELD_LOCATION = 0
private const val FIELD_HOSPITAL = 1
private const val FIELD_PHYSICIAN = 2
private const val FIELD_TYPE = 3
private const val FIELD_CONTACT = 4
private const val FIELD_FAMILY = 5
private const val FIELD_DATE = 6
private const val FIELD_TIME = 7

/** 未打开任何选择器 */
private const val NO_FIELD = -1

/** 城市选择器的数据源，与旧城市选择控件同源 */
private const val CITY_DATA_ASSET = "china_city_data.json"

// 旧适配器里硬编码的候选项，服务端下发门店/医师后替换
private val HOSPITALS = listOf(
    "南京市第一医院",
    "南京市第二中医院",
    "南京市鼓楼医院",
    "南京市中西医结合医院",
    "南京医科大学第二附属医院",
    "江苏省人民医院",
    "江苏省中医院",
)
private val PHYSICIANS = listOf("张医生", "李医生", "王医生")
private val FAMILY_MEMBERS = listOf("李花", "张强", "张小强", "张小花")

/**
 * 新建预约：提交时间提示 + 预约须知 + 预约信息选择 + 备注 + 提交。
 * 选择项、日期时间校验与提交结果弹窗都在界面内完成，提交请求交给
 * [AppointmentCreateViewModel]，Activity 只负责提示与关闭页面。
 */
@Composable
fun AppointmentCreateScreen(
    isDataCollection: Boolean,
    submitTime: String,
    phone: String,
    state: AppointmentCreateViewModel.UiState,
    onBack: () -> Unit,
    onSubmit: (AppointmentCreateViewModel.Form) -> Unit,
    onSubmittedConfirm: () -> Unit,
    onSelectIncomplete: (String) -> Unit,
    onHint: (Int) -> Unit,
) {
    val context = LocalContext.current
    var location by rememberSaveable { mutableStateOf("") }
    var hospital by rememberSaveable { mutableStateOf("") }
    var physician by rememberSaveable { mutableStateOf("") }
    // 线下数据采集固定为检查预约，与旧版一致
    var type by rememberSaveable {
        mutableStateOf(if (isDataCollection) AppointmentViewModel.TYPE_CHECK else "")
    }
    var contactNumber by rememberSaveable { mutableStateOf("") }
    var familyMember by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf("") }
    var time by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var openedField by rememberSaveable { mutableIntStateOf(NO_FIELD) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(
                if (isDataCollection) {
                    R.string.txt_offlineDataCollection
                } else {
                    R.string.title_consultationAppointment
                },
            ),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            SubmitTimeBar(submitTime = submitTime)
            AppointmentTips()
            Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
            AppointmentSectionTitle(textRes = R.string.txt_appointmentInfo)
            Surface(color = White) {
                Column {
                    AppointmentFieldRow(
                        labelRes = R.string.txt_location,
                        value = location,
                        onClick = { openedField = FIELD_LOCATION },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_store_hospital,
                        value = hospital,
                        onClick = { openedField = FIELD_HOSPITAL },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_physician,
                        value = physician,
                        onClick = { openedField = FIELD_PHYSICIAN },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_type,
                        value = type,
                        // 线下数据采集不需要选择预约类型
                        onClick = if (isDataCollection) null else ({ openedField = FIELD_TYPE }),
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_contactNumber,
                        value = contactNumber,
                        onClick = {
                            // 旧版从登录信息里取一个可选号码，没有号码时不弹选择
                            if (phone.isNotBlank()) {
                                openedField = FIELD_CONTACT
                            }
                        },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_familyMember,
                        value = familyMember,
                        onClick = { openedField = FIELD_FAMILY },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_date,
                        value = date,
                        onClick = { pickDate(context, onHint) { date = it } },
                    )
                    FieldDivider()
                    AppointmentFieldRow(
                        labelRes = R.string.txt_time,
                        value = time,
                        onClick = { pickTime(context, onHint) { time = it } },
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = EyeHelpSpacing.cardPadding)) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                EyeHelpTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = stringResource(R.string.txt_note_colon),
                    imeAction = ImeAction.Done,
                    enabled = !state.submitting,
                )
            }
            Box(modifier = Modifier.padding(EyeHelpSpacing.screenHorizontal)) {
                val fieldLabels = listOf(
                    stringResource(R.string.txt_location),
                    stringResource(R.string.txt_store_hospital),
                    stringResource(R.string.txt_physician),
                    stringResource(R.string.txt_type),
                    stringResource(R.string.txt_contactNumber),
                    stringResource(R.string.txt_familyMember),
                    stringResource(R.string.txt_date),
                    stringResource(R.string.txt_time),
                )
                val fieldValues = listOf(
                    location,
                    hospital,
                    physician,
                    type,
                    contactNumber,
                    familyMember,
                    date,
                    time,
                )
                EyeHelpPrimaryButton(
                    text = stringResource(R.string.txt_submit),
                    loading = state.submitting,
                    onClick = {
                        val index = fieldValues.indexOfFirst { it.isBlank() }
                        if (index >= 0) {
                            onSelectIncomplete(fieldLabels[index])
                        } else {
                            onSubmit(
                                AppointmentCreateViewModel.Form(
                                    location = location,
                                    hospital = hospital,
                                    physician = physician,
                                    type = type,
                                    contactNumber = contactNumber,
                                    familyMember = familyMember,
                                    scheduledAtLocal = "$date $time:00",
                                    note = note.trim(),
                                ),
                            )
                        }
                    },
                )
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
        }
    }

    when (openedField) {
        FIELD_LOCATION -> CityPickerDialog(
            onDismiss = { openedField = NO_FIELD },
            onConfirm = {
                location = it
                openedField = NO_FIELD
            },
        )

        FIELD_HOSPITAL -> OptionPickerDialog(
            title = stringResource(R.string.txt_store_hospital),
            options = HOSPITALS,
            onDismiss = { openedField = NO_FIELD },
            onSelect = {
                hospital = it
                openedField = NO_FIELD
            },
        )

        FIELD_PHYSICIAN -> OptionPickerDialog(
            title = stringResource(R.string.txt_physician),
            options = PHYSICIANS,
            onDismiss = { openedField = NO_FIELD },
            onSelect = {
                physician = it
                openedField = NO_FIELD
            },
        )

        FIELD_TYPE -> OptionPickerDialog(
            title = stringResource(R.string.txt_type),
            options = listOf(AppointmentViewModel.TYPE_CHECK, AppointmentViewModel.TYPE_TRAIN),
            onDismiss = { openedField = NO_FIELD },
            onSelect = {
                type = it
                openedField = NO_FIELD
            },
        )

        FIELD_CONTACT -> OptionPickerDialog(
            title = stringResource(R.string.txt_contactNumber),
            options = listOf(phone),
            onDismiss = { openedField = NO_FIELD },
            onSelect = {
                contactNumber = it
                openedField = NO_FIELD
            },
        )

        FIELD_FAMILY -> OptionPickerDialog(
            title = stringResource(R.string.txt_familyMember),
            options = FAMILY_MEMBERS,
            onDismiss = { openedField = NO_FIELD },
            onSelect = {
                familyMember = it
                openedField = NO_FIELD
            },
        )
    }

    if (state.submitted) {
        AlertDialog(
            onDismissRequest = onSubmittedConfirm,
            title = { Text(text = stringResource(R.string.txt_feedbackSubmit_result)) },
            text = { Text(text = stringResource(R.string.txt_submitSuccessfully)) },
            confirmButton = {
                TextButton(onClick = onSubmittedConfirm) {
                    Text(text = stringResource(R.string.txt_ok))
                }
            },
            shape = EyeHelpShapes.large,
            containerColor = White,
        )
    }
}

/** 顶部提交时间条：提交时间 + 受理状态 */
@Composable
private fun SubmitTimeBar(submitTime: String) {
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
        Text(
            text = stringResource(R.string.txt_submitState),
            style = MaterialTheme.typography.bodyMedium,
            color = Red500,
        )
    }
}

/**
 * 预约信息行：必填星号 + 项名 + 已选值 + 箭头。
 * 传入的 onClick 为 null 表示该项不可选择（线下数据采集的预约类型）。
 */
@Composable
private fun AppointmentFieldRow(
    @StringRes labelRes: Int,
    value: String,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(
                horizontal = EyeHelpSpacing.cardPadding,
                vertical = EyeHelpSpacing.listItemVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.txt_required),
            style = MaterialTheme.typography.bodyMedium,
            color = Red500,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.xs))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
        Text(
            text = value.ifEmpty { stringResource(R.string.txt_select) },
            style = MaterialTheme.typography.bodyMedium,
            color = if (value.isEmpty()) Neutral400 else Teal600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (onClick != null) {
            Image(
                painter = painterResource(R.drawable.bg_more),
                contentDescription = stringResource(R.string.cd_openSubPage),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FieldDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = EyeHelpSpacing.cardPadding),
        thickness = 1.dp,
        color = Neutral100,
    )
}

/** 单列选项弹窗：点击即选中并关闭，替代旧的滚轮选择控件 */
@Composable
private fun OptionPickerDialog(
    title: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column {
                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = Neutral100)
                    }
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Neutral900,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = EyeHelpSpacing.listItemVertical),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.txt_cancel))
            }
        },
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}

/** 省市区的三级联动节点 */
private data class CityNode(val name: String, val children: List<CityNode> = emptyList())

/**
 * 城市选择弹窗：三列联动选择省 / 市 / 区，数据沿用内置的城市数据文件，
 * 替代旧的第三方城市选择控件，不引入 AndroidView 包装。
 */
@Composable
private fun CityPickerDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var provinces by remember { mutableStateOf<List<CityNode>>(emptyList()) }
    var provinceIndex by rememberSaveable { mutableIntStateOf(-1) }
    var cityIndex by rememberSaveable { mutableIntStateOf(-1) }
    var districtIndex by rememberSaveable { mutableIntStateOf(-1) }

    LaunchedEffect(Unit) {
        provinces = withContext(Dispatchers.IO) { loadCities(context) }
    }

    val province = provinces.getOrNull(provinceIndex)
    val city = province?.children?.getOrNull(cityIndex)
    val district = city?.children?.getOrNull(districtIndex)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.txt_location)) },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
            ) {
                CityColumn(
                    names = provinces.map { it.name },
                    selectedIndex = provinceIndex,
                    modifier = Modifier.weight(1f),
                    onSelect = { index ->
                        provinceIndex = index
                        cityIndex = -1
                        districtIndex = -1
                    },
                )
                CityColumn(
                    names = province?.children?.map { it.name }.orEmpty(),
                    selectedIndex = cityIndex,
                    modifier = Modifier.weight(1f),
                    onSelect = { index ->
                        cityIndex = index
                        districtIndex = -1
                    },
                )
                CityColumn(
                    names = city?.children?.map { it.name }.orEmpty(),
                    selectedIndex = districtIndex,
                    modifier = Modifier.weight(1f),
                    onSelect = { index -> districtIndex = index },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm("${province?.name} ${city?.name} ${district?.name}") },
                enabled = province != null && city != null && district != null,
            ) {
                Text(text = stringResource(R.string.txt_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.txt_cancel))
            }
        },
        shape = EyeHelpShapes.large,
        containerColor = White,
    )
}

/** 城市选择的单列列表，选中项高亮 */
@Composable
private fun CityColumn(
    names: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit,
) {
    LazyColumn(modifier = modifier.fillMaxHeight()) {
        itemsIndexed(names) { index, name ->
            val selected = index == selectedIndex
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) Teal700 else Neutral700,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (selected) Teal100 else White)
                    .clickable { onSelect(index) }
                    .padding(horizontal = EyeHelpSpacing.sm, vertical = EyeHelpSpacing.sm),
            )
        }
    }
}

/** 读取内置城市数据，解析失败时返回空列表，弹窗内不展示任何城市 */
private fun loadCities(context: Context): List<CityNode> = runCatching {
    val json = context.assets.open(CITY_DATA_ASSET).bufferedReader().use { it.readText() }
    JSONArray(json).toCityNodes()
}.getOrDefault(emptyList())

/** 城市数据每一层都是 { id, name, cityList } 结构 */
private fun JSONArray?.toCityNodes(): List<CityNode> {
    val array = this ?: return emptyList()
    val nodes = ArrayList<CityNode>(array.length())
    for (index in 0 until array.length()) {
        val node = array.getJSONObject(index)
        nodes.add(
            CityNode(
                name = node.optString("name"),
                children = node.optJSONArray("cityList").toCityNodes(),
            ),
        )
    }
    return nodes
}

/** 预约日期需晚于当前时间 48 小时，与旧版校验一致 */
private fun pickDate(context: Context, onHint: (Int) -> Unit, onPicked: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, monthOfYear, dayOfMonth ->
            val picked = "$year-${monthOfYear + 1}-$dayOfMonth"
            val hours = DateTimeUtils.compareDate(picked)
            when {
                hours < 0L -> onHint(R.string.txt_dateWrong_late)
                hours < 48L -> onHint(R.string.txt_dateWrong_48)
                else -> onPicked(picked)
            }
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH),
    ).show()
}

/** 预约时间取 8:00–22:00，与旧版校验一致 */
private fun pickTime(context: Context, onHint: (Int) -> Unit, onPicked: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            if (hourOfDay <= 8 || hourOfDay >= 22) {
                onHint(R.string.txt_timeWrong_work)
            } else {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                onPicked(DateTimeUtils.getFormattedTime(calendar.time))
            }
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true,
    ).show()
}
