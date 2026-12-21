package com.qjh.eyehelp.ui.screen.home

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.LeafGreen
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.SkyDark
import com.qjh.eyehelp.ui.theme.SkyDeep
import com.qjh.eyehelp.ui.theme.SoftPurple
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal500
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** 首页功能入口，点击后由界面层决定跳转目标 */
enum class HomeEntry {
    VISION_CENTER,          // 视光中心
    MEDICINE_PRESCRIPTION,  // 中药配伍
    CLOCK_IN,               // 护眼打卡
    VISION_STANDARD,        // 视力标准
    DATA_COLLECTION,        // 数据采集
    HEALTH_ASSESSMENT,      // 健康自评
    DATA_MONITORING,        // 数据监控
    APPOINTMENT,            // 在线预约
}

private const val BANNER_INTERVAL_MILLIS = 3000L

private val bannerImages = listOf(
    R.drawable.bg_article_text_1,
    R.drawable.bg_article_text_2,
    R.drawable.bg_article_text_3,
)

private val bannerTitles = listOf(
    R.string.txt_articleTitle_1,
    R.string.txt_articleTitle_2,
    R.string.txt_articleTitle_3,
)

/**
 * 首页：品牌标题栏 + 轮播 + 基础功能 + 自助功能 + 护眼资讯。
 * 只负责渲染，文章数据来自 ArticleListViewModel，跳转由 [HomeScreen] 的回调交给 Fragment。
 */
@Composable
fun HomeScreen(
    articles: List<Article>,
    onBannerClick: (Int) -> Unit,
    onMoreArticles: () -> Unit,
    onMessageClick: () -> Unit,
    onArticleClick: (Article) -> Unit,
    onEntryClick: (HomeEntry) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
        contentPadding = PaddingValues(bottom = EyeHelpSpacing.lg),
    ) {
        item { EyeHelpTopBar(title = stringResource(R.string.txt_homepage), onMessageClick = onMessageClick) }
        item { BannerSection(onBannerClick = onBannerClick) }
        item { BasicFunctionCard(onEntryClick = onEntryClick) }
        item { SelfHelpCard(onEntryClick = onEntryClick) }
        item {
            SectionHeader(
                title = stringResource(R.string.txt_eyeHelpArticle),
                onMoreClick = onMoreArticles,
            )
        }
        items(articles, key = { it.remoteId }) { article ->
            ArticleRow(article = article, onClick = { onArticleClick(article) })
        }
    }
}

/** 轮播：3 秒自动切换，底部标题条与圆点指示 */
@Composable
private fun BannerSection(onBannerClick: (Int) -> Unit) {
    val pagerState = rememberPagerState { bannerImages.size }

    LaunchedEffect(pagerState) {
        while (true) {
            delay(BANNER_INTERVAL_MILLIS)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % bannerImages.size)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
    ) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            Image(
                painter = painterResource(bannerImages[page]),
                contentDescription = stringResource(bannerTitles[page]),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onBannerClick(page) },
            )
        }
        // 底部渐变遮罩，保证标题可读
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color(0x99000000))),
                ),
        )
        Text(
            text = stringResource(bannerTitles[pagerState.currentPage]),
            color = Color.White,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = EyeHelpSpacing.md, end = EyeHelpSpacing.md, bottom = EyeHelpSpacing.xxs),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = EyeHelpSpacing.md, bottom = EyeHelpSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(bannerImages.size) { index ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (index == pagerState.currentPage) Color.White else Color(0x66FFFFFF)),
                )
            }
        }
    }
}

/** 基础功能：四个圆形图标入口 */
@Composable
private fun BasicFunctionCard(onEntryClick: (HomeEntry) -> Unit) {
    val entries = listOf(
        Triple(HomeEntry.VISION_CENTER, R.drawable.bg_vision_center, R.string.txt_visionCenter_newline),
        Triple(HomeEntry.MEDICINE_PRESCRIPTION, R.drawable.bg_medicine_prescription, R.string.txt_medicinePrescription_newline),
        Triple(HomeEntry.CLOCK_IN, R.drawable.bg_eyehelp_clock_in, R.string.txt_eyeHelpClockIn_newline),
        Triple(HomeEntry.VISION_STANDARD, R.drawable.bg_vision_standard, R.string.txt_visionStandard_newline),
    )
    EyeHelpSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            entries.forEach { (entry, icon, label) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onEntryClick(entry) },
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Teal100),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(icon),
                            contentDescription = stringResource(label),
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.bodySmall,
                        color = Neutral900,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }
    }
}

/** 自助功能：彩色大卡片入口 */
@Composable
private fun SelfHelpCard(onEntryClick: (HomeEntry) -> Unit) {
    val entries = listOf(
        SelfHelpEntry(HomeEntry.DATA_COLLECTION, SkyDeep, R.drawable.bg_data_collection, R.string.txt_dataCollection, R.string.abstract_dataCollection),
        SelfHelpEntry(HomeEntry.HEALTH_ASSESSMENT, SkyDark, R.drawable.bg_health_self_assessment, R.string.txt_healthSelfAssessment_newline, R.string.abstract_healthSelfAssessment),
        SelfHelpEntry(HomeEntry.DATA_MONITORING, LeafGreen, R.drawable.bg_data_monitoring, R.string.txt_dataMonitoring, R.string.abstract_dataMonitoring),
        SelfHelpEntry(HomeEntry.APPOINTMENT, SoftPurple, R.drawable.bg_online_booking, R.string.txt_onlineBooking, R.string.abstract_onlineBooking),
    )
    EyeHelpSectionCard(title = stringResource(R.string.txt_selfHelpFunction)) {
        Row(horizontalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm)) {
            entries.forEach { entry ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .height(98.dp)
                        .clip(EyeHelpShapes.medium)
                        .background(entry.color)
                        .clickable { onEntryClick(entry.entry) }
                        .padding(vertical = EyeHelpSpacing.sm),
                ) {
                    Image(
                        painter = painterResource(entry.icon),
                        contentDescription = stringResource(entry.title),
                        modifier = Modifier.size(36.dp),
                    )
                    Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                    Text(
                        text = stringResource(entry.title),
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Text(
                        text = stringResource(entry.description),
                        color = Color(0xCCFFFFFF),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private data class SelfHelpEntry(
    val entry: HomeEntry,
    val color: Color,
    val icon: Int,
    val title: Int,
    val description: Int,
)

/** 区块标题行：标题 + 右侧“更多” */
@Composable
private fun SectionHeader(title: String, onMoreClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Teal500),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        if (onMoreClick != null) {
            Text(
                text = stringResource(R.string.txt_more),
                style = MaterialTheme.typography.bodySmall,
                color = Neutral500,
                modifier = Modifier.clickable(onClick = onMoreClick),
            )
        }
    }
}

/** 文章行：缩略图 + 标题 + 摘要 */
@Composable
private fun ArticleRow(article: Article, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal)
            .clip(EyeHelpShapes.medium)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(article.imageId),
            contentDescription = article.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 96.dp, height = 64.dp)
                .clip(EyeHelpShapes.small),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral900,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
            Text(
                text = article.abstract,
                style = MaterialTheme.typography.bodySmall,
                color = Neutral400,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
}

/** 首页统一的白色卡片容器：圆角、内边距与间距按设计规范取值 */
@Composable
private fun EyeHelpSectionCard(
    title: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.md, vertical = EyeHelpSpacing.sm),
        shape = EyeHelpShapes.large,
        color = Color.White,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(EyeHelpSpacing.cardPadding)) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Neutral900,
                    modifier = Modifier.padding(bottom = EyeHelpSpacing.md),
                )
            }
            content()
        }
    }
}
