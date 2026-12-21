package com.qjh.eyehelp.ui.screen.personal

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.BuildConfig
import com.qjh.eyehelp.R
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.SkyDeep
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** 个人中心的功能入口，跳转由 Fragment 决定 */
enum class PersonalEntry {
    PROFILE,   // 个人信息
    FEEDBACK,  // 意见反馈
    SETTINGS,  // 系统设置
}

/**
 * 个人中心：渐变资料卡 + 功能列表。
 * 只负责渲染，资料数据由 PersonalViewModel 提供，头像选择与跳转交给 Fragment。
 */
@Composable
fun PersonalScreen(
    name: String,
    phone: String,
    avatarUrl: String?,
    onMessageClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onEditClick: () -> Unit,
    onEntryClick: (PersonalEntry) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50)
            .verticalScroll(rememberScrollState()),
    ) {
        EyeHelpTopBar(
            title = stringResource(R.string.txt_personal),
            onMessageClick = onMessageClick,
        )
        ProfileCard(
            name = name,
            phone = phone,
            avatarUrl = avatarUrl,
            onAvatarClick = onAvatarClick,
            onEditClick = onEditClick,
        )
        EntryListCard(onEntryClick = onEntryClick)
    }
}

/** 资料卡：青绿到蓝色渐变底，头像可点更换，右侧胶囊按钮进入编辑页 */
@Composable
private fun ProfileCard(
    name: String,
    phone: String,
    avatarUrl: String?,
    onAvatarClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.lg),
        shape = EyeHelpShapes.large,
        color = Color.Transparent,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Teal600, SkyDeep)))
                .padding(horizontal = EyeHelpSpacing.cardPadding, vertical = EyeHelpSpacing.xxl),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(White.copy(alpha = 0.28f))
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                AvatarImage(avatarUrl = avatarUrl, modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(EyeHelpSpacing.lg))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name.ifEmpty { stringResource(R.string.txt_username) },
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                Text(
                    text = phone,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Surface(
                shape = CircleShape,
                color = White.copy(alpha = 0.22f),
                modifier = Modifier.clickable(onClick = onEditClick),
            ) {
                Text(
                    text = stringResource(R.string.txt_edit),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(
                        horizontal = EyeHelpSpacing.md,
                        vertical = EyeHelpSpacing.xs,
                    ),
                )
            }
        }
    }
}

/** 功能列表：个人信息 / 意见反馈 / 系统设置 */
@Composable
private fun EntryListCard(onEntryClick: (PersonalEntry) -> Unit) {
    val entries = listOf(
        Triple(PersonalEntry.PROFILE, R.drawable.bg_edit_user_info, R.string.txt_personalInfo),
        Triple(PersonalEntry.FEEDBACK, R.drawable.bg_feedback, R.string.txt_feedback),
        Triple(PersonalEntry.SETTINGS, R.drawable.bg_system_setting, R.string.txt_systemSetting),
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.md, vertical = EyeHelpSpacing.sm),
        shape = EyeHelpShapes.large,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Column {
            entries.forEachIndexed { index, (entry, icon, label) ->
                EntryRow(
                    icon = icon,
                    label = label,
                    onClick = { onEntryClick(entry) },
                )
                if (index != entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 64.dp),
                        thickness = 1.dp,
                        color = Neutral100,
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryRow(icon: Int, label: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EyeHelpSpacing.cardPadding, vertical = EyeHelpSpacing.listItemVertical),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Teal100),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = stringResource(label),
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyLarge,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        Image(
            painter = painterResource(R.drawable.bg_more),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * 头像：服务端保存的是相对路径，拼上 API 地址后拉取解码，
 * 未设置或加载失败时回退到本地默认头像。
 */
@Composable
private fun AvatarImage(avatarUrl: String?, modifier: Modifier = Modifier) {
    var bitmap by remember(avatarUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(avatarUrl) {
        bitmap = if (avatarUrl.isNullOrEmpty()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                AvatarLoader.load(BuildConfig.API_BASE_URL + avatarUrl.removePrefix("/"))
                    ?.asImageBitmap()
            }
        }
    }

    val current = bitmap
    if (current != null) {
        Image(
            bitmap = current,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape),
        )
    } else {
        Image(
            painter = painterResource(R.drawable.bg_avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape),
        )
    }
}

/** 头像图片加载：OkHttp 拉取后解码，内存缓存避免每次进入页面重复下载 */
private object AvatarLoader {

    private val client = OkHttpClient()
    private val cache = HashMap<String, Bitmap>()

    fun load(url: String): Bitmap? {
        synchronized(cache) { cache[url] }?.let { return it }
        return runCatching {
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                // OkHttp 5 起 body 恒非空，失败响应为空体，解码失败返回 null
                val bytes = response.body.bytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()?.also { synchronized(cache) { cache[url] = it } }
    }
}
