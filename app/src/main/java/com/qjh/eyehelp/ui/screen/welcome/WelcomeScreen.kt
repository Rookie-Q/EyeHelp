package com.qjh.eyehelp.ui.screen.welcome

import androidx.annotation.ColorRes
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R

/** 引导页单页配置：背景色、插图、标题与可选说明 */
private data class WelcomePage(
    @ColorRes val backgroundRes: Int,
    @DrawableRes val imageRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int = 0,
)

private val pages = listOf(
    WelcomePage(
        backgroundRes = R.color.colorPrimaryGreen,
        imageRes = R.mipmap.ic_eyehelp_logo,
        titleRes = R.string.app_name_translatable,
    ),
    WelcomePage(
        backgroundRes = R.color.colorDarkRed,
        imageRes = R.drawable.bg_eyehelp_management,
        titleRes = R.string.title_basicPage_eyehelpManagement,
        descriptionRes = R.string.description_basicPage_eyehelpManagement,
    ),
    WelcomePage(
        backgroundRes = R.color.colorDarkerBlue,
        imageRes = R.drawable.bg_vision_prevention_and_control,
        titleRes = R.string.title_basicPage_visionPreventionAndControl,
        descriptionRes = R.string.description_basicPage_visionPreventionAndControl,
    ),
)

/**
 * 欢迎引导页：三页整屏插画，底部圆点指示器与“跳过 / 开始使用”按钮。
 * 点击按钮即回调完成，是否记录首次安装由 LauncherActivity 决定。
 */
@Composable
fun WelcomeScreen(onComplete: () -> Unit) {
    val pagerState = rememberPagerState { pages.size }
    val lastPage = pagerState.currentPage == pages.lastIndex

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(state = pagerState) { index ->
            WelcomePageItem(page = pages[index])
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            pages.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(8.dp)
                        .background(
                            color = if (index == pagerState.currentPage) {
                                Color.White
                            } else {
                                Color.White.copy(alpha = 0.4f)
                            },
                            shape = CircleShape,
                        ),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.22f),
                modifier = Modifier.clickable(onClick = onComplete),
            ) {
                Text(
                    text = stringResource(
                        if (lastPage) R.string.txt_welcome_start else R.string.txt_welcome_skip,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }
    }
}

/** 单页引导：整屏背景色 + 居中插图 + 标题与说明 */
@Composable
private fun WelcomePageItem(page: WelcomePage) {
    val hasDescription = page.descriptionRes != 0
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(page.backgroundRes))
            .padding(start = 32.dp, end = 32.dp, top = 72.dp, bottom = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(page.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (hasDescription) 200.dp else 120.dp),
            )
        }
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 28.dp),
        )
        if (hasDescription) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(page.descriptionRes),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
