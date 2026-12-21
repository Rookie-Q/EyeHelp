package com.qjh.eyehelp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White

/**
 * 居中数值选择弹窗：年龄等档位固定的字段用它替代键盘输入，
 * 列表可滚动、当前值默认滚到可视区中间，点选后再确认。
 */
@Composable
fun NumberPickerDialog(
    title: String,
    values: IntRange,
    selected: Int?,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    suffix: String = "",
) {
    val items = remember(values) { values.toList() }
    val initialIndex = remember(selected, items) {
        items.indexOf(selected).coerceAtLeast(0)
    }
    var picked by rememberSaveable { mutableIntStateOf(selected ?: items.first()) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    // 打开时把选中项滚到中间，用户一眼能看见当前值
    LaunchedEffect(Unit) {
        listState.scrollToItem((initialIndex - VISIBLE_NEIGHBOURS).coerceAtLeast(0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PICKER_HEIGHT),
            ) {
                items(items) { value ->
                    PickerRow(
                        text = value.toString() + suffix,
                        selected = value == picked,
                        onClick = { picked = value },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(picked) }) {
                Text(text = stringResource(R.string.picker_confirm))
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

/**
 * 居中选项弹窗：性别等少量固定选项用它，选中项同样高亮居中展示。
 */
@Composable
fun OptionPickerDialog(
    title: String,
    options: List<Pair<String, String>>,
    selectedKey: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var picked by rememberSaveable { mutableStateOf(selectedKey ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                options.forEach { (key, label) ->
                    PickerRow(
                        text = label,
                        selected = key == picked,
                        onClick = { picked = key },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(picked) },
                enabled = picked.isNotEmpty(),
            ) {
                Text(text = stringResource(R.string.picker_confirm))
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

/** 选择器里的一行：选中时整行青绿高亮，文字加粗 */
@Composable
private fun PickerRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(
                color = if (selected) Teal100 else White,
                shape = EyeHelpShapes.medium,
            )
            .clickable(onClick = onClick)
            .padding(vertical = EyeHelpSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Teal600 else Neutral900,
        )
    }
}

private val PICKER_HEIGHT = 260.dp

/** 打开时让选中项上方留出两行，视觉上落在中间 */
private const val VISIBLE_NEIGHBOURS = 2
