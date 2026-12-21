package com.qjh.eyehelp.ui.screen.message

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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Red500
import com.qjh.eyehelp.ui.theme.White

/**
 * 消息中心：标题栏 + 消息卡片列表 + 详情弹窗。
 * 点击未读消息会回调 [onMarkRead]，详情弹窗由界面自己维护。
 */
@Composable
fun MessageCenterScreen(
    messages: List<MessageCenterViewModel.MessageItem>,
    loaded: Boolean,
    onBack: () -> Unit,
    onMarkRead: (Long) -> Unit,
) {
    var openedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val opened = messages.firstOrNull { it.id == openedId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.title_messageCenter),
            onBack = onBack,
        )
        if (loaded && messages.isEmpty()) {
            EmptyState(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    horizontal = EyeHelpSpacing.lg,
                    vertical = EyeHelpSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
            ) {
                items(messages, key = { it.id }) { message ->
                    MessageCard(
                        message = message,
                        onClick = {
                            if (!message.read) {
                                onMarkRead(message.id)
                            }
                            openedId = message.id
                        },
                    )
                }
            }
        }
    }

    if (opened != null) {
        MessageDialog(
            message = opened,
            onDismiss = { openedId = null },
        )
    }
}

/** 消息卡片：应用头像 + 标题 + 时间 + 摘要，未读时右侧显示红点 */
@Composable
private fun MessageCard(message: MessageCenterViewModel.MessageItem, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.medium,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(EyeHelpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.bg_eyehelp_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = message.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Neutral900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                    Text(
                        text = message.time,
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral400,
                    )
                }
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!message.read) {
                Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Red500, CircleShape),
                )
            }
        }
    }
}

/** 消息详情弹窗：标题 + 正文 + 时间 */
@Composable
private fun MessageDialog(
    message: MessageCenterViewModel.MessageItem,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = message.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            Column {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral900,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
                Text(
                    text = message.time,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral400,
                )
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

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.txt_noMessage),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral400,
        )
    }
}
